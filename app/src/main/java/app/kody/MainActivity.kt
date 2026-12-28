package app.kody

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.provider.DocumentsContract
import android.view.WindowManager
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.kody.ui.App
import app.kody.ui.Looks
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {
    private lateinit var state: AppState
    private var stoppedAt: Long? = null

    /** File chosen for backup or restore, waiting for its password. */
    private var backupTarget by mutableStateOf<Pair<Uri, Boolean>?>(null)

    private val scanner = registerForActivityResult(ScanContract()) { result ->
        result.contents?.let(state::offer)
    }
    private val exporter = registerForActivityResult(CreateDocument("application/octet-stream")) { uri ->
        uri?.let { backupTarget = it to true }
    }
    private val importer = registerForActivityResult(OpenDocument()) { uri ->
        uri?.let { backupTarget = it to false }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!BuildConfig.DEBUG) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        state = AppState(Vault(this), getSharedPreferences("vault", MODE_PRIVATE))
        Looks.load(this)
        if (savedInstanceState == null) handleLink(intent)
        setContent {
            // The system bars are outside Compose, so they follow the look by hand.
            val backdrop = Looks.current.backdrop.toArgb()
            SideEffect {
                window.statusBarColor = backdrop
                window.navigationBarColor = backdrop
            }
            App(
                state = state,
                backupTarget = backupTarget,
                onUnlock = ::unlock,
                onScan = ::scan,
                onExport = { exporter.launch("kassa-backup.bin") },
                onImport = { importer.launch(arrayOf("*/*")) },
                onPassword = ::runBackup,
                onCancelBackup = ::cancelBackup,
            )
        }
        unlock()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLink(intent)
    }

    override fun onStop() {
        super.onStop()
        stoppedAt = SystemClock.elapsedRealtime()
    }

    override fun onStart() {
        super.onStart()
        // A short grace period covers the file picker and quick app switches.
        val away = stoppedAt?.let { SystemClock.elapsedRealtime() - it } ?: return
        if (away > GRACE_MS && !state.locked) {
            state.locked = true
            unlock()
        }
    }

    private fun unlock() = Lock.unlock(this) { state.locked = false }

    private fun handleLink(intent: Intent) {
        intent.data?.takeIf { it.scheme == "otpauth" }?.let { state.offer(it.toString()) }
    }

    private fun scan() {
        scanner.launch(
            ScanOptions()
                .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                .setPrompt("Наведите камеру на QR-кодъ")
                .setBeepEnabled(false)
                .setOrientationLocked(false),
        )
    }

    /** The file picker has already created the export file, so an abandoned one is removed. */
    private fun discard(uri: Uri) {
        runCatching { DocumentsContract.deleteDocument(contentResolver, uri) }
    }

    private fun cancelBackup() {
        backupTarget?.let { (uri, export) -> if (export) discard(uri) }
        backupTarget = null
    }

    private fun runBackup(password: String) {
        val (uri, export) = backupTarget ?: return
        backupTarget = null
        val accounts = state.accounts
        state.message = "Подождите…"
        // Key derivation is deliberately slow, so it stays off the main thread.
        thread {
            val result = runCatching {
                if (export) {
                    val data = Backup.seal(AccountJson.encode(accounts), password)
                    contentResolver.openOutputStream(uri, "wt")!!.use { it.write(data) }
                    null
                } else {
                    val data = contentResolver.openInputStream(uri)!!.use { it.readBytes() }
                    AccountJson.decode(Backup.open(data, password)).onEach(Totp::validate)
                }
            }
            runOnUiThread {
                result
                    .onSuccess { restored ->
                        if (restored == null) state.backedUp()
                        state.message = if (restored == null) "Бэкапъ сохраненъ" else null
                        restored?.let { state.pending = Import(it, 0) }
                    }
                    .onFailure {
                        if (export) discard(uri)
                        state.message =
                            if (export) "Не удалось сохранить бэкапъ" else "Невѣрный пароль или это не бэкапъ"
                    }
            }
        }
    }

    private companion object {
        const val GRACE_MS = 30_000L
    }
}
