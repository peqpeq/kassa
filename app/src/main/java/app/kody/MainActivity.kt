package app.kody

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import app.kody.ui.App
import app.kody.ui.Looks
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {
    private lateinit var state: AppState
    private var stoppedAt: Long? = null

    private var backupTarget by mutableStateOf<BackupTarget?>(null)
    private val files by lazy { BackupFiles(contentResolver) }

    private val scanner = registerForActivityResult(ScanContract()) { result ->
        result.contents?.let(state::offer)
    }
    private val exporter = registerForActivityResult(CreateDocument("application/octet-stream")) { uri ->
        uri?.let { backupTarget = BackupTarget(it, export = true) }
    }
    private val importer = registerForActivityResult(OpenDocument()) { uri ->
        uri?.let { backupTarget = BackupTarget(it, export = false) }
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

    private fun cancelBackup() {
        backupTarget?.let { if (it.export) files.discard(it.uri) }
        backupTarget = null
    }

    private fun runBackup(password: String) {
        val target = backupTarget ?: return
        backupTarget = null
        val accounts = state.accounts
        state.message = "Подождите…"
        thread {
            if (target.export) save(target.uri, accounts, password) else restore(target.uri, password)
        }
    }

    private fun save(uri: Uri, accounts: List<Account>, password: String) {
        val result = runCatching { files.write(uri, accounts, password) }
        if (result.isFailure) files.discard(uri)
        runOnUiThread {
            if (result.isSuccess) state.backedUp()
            state.message = if (result.isSuccess) "Бэкапъ сохраненъ" else "Не удалось сохранить бэкапъ"
        }
    }

    private fun restore(uri: Uri, password: String) {
        val result = runCatching { files.read(uri, password) }
        runOnUiThread {
            state.message = if (result.isSuccess) null else "Невѣрный пароль или это не бэкапъ"
            result.onSuccess { state.pending = Import(it, 0) }
        }
    }

    private companion object {
        const val GRACE_MS = 30_000L
    }
}
