package app.kody.ui

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.PersistableBundle
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import app.kody.Account
import app.kody.AppState
import app.kody.Totp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeList(state: AppState, onScan: () -> Unit, onExport: () -> Unit, onImport: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var search by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf<Account?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(500)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Коды") },
                actions = {
                    TextButton(onClick = { menu = true }) { Text("Ещё") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        fun close(action: () -> Unit) = { menu = false; action() }
                        DropdownMenuItem({ Text("Ввести ключ вручную") }, close { adding = true })
                        DropdownMenuItem({ Text("Сохранить бэкап") }, close(onExport))
                        DropdownMenuItem({ Text("Восстановить из бэкапа") }, close(onImport))
                    }
                },
            )
        },
        floatingActionButton = {
            if (!state.broken) ExtendedFloatingActionButton(onClick = onScan) { Text("Сканировать QR") }
        },
    ) { padding ->
        val shown = state.accounts.filter {
            it.issuer.contains(search, true) || it.name.contains(search, true)
        }
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(bottom = 96.dp)) {
            if (state.broken) item {
                Text("Не удалось прочитать хранилище. Файл не изменён.", Modifier.padding(16.dp))
            } else if (state.accounts.isEmpty()) item {
                Text("Пока пусто. Отсканируйте QR-код.", Modifier.padding(16.dp))
            }
            if (state.accounts.size > 5) item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Поиск") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
            }
            items(shown) { account -> CodeRow(account, now) { removing = account } }
        }
    }

    if (adding) ManualDialog(state) { adding = false }

    removing?.let { account ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text("Удалить ${account.issuer.ifEmpty { account.name }}?") },
            text = { Text("Сначала отключите 2FA на сайте или убедитесь, что есть другой способ входа.") },
            confirmButton = {
                TextButton(onClick = { state.remove(account); removing = null }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Отмена") } },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CodeRow(account: Account, now: Long, onLongClick: () -> Unit) {
    val context = LocalContext.current
    val seconds = now / 1000
    val code = Totp.code(account, seconds)
    val left = account.period - seconds % account.period
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = { copy(context, code) }, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                listOf(account.issuer, account.name).filter { it.isNotEmpty() }.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                code.chunked((code.length + 1) / 2).joinToString(" "),
                style = MaterialTheme.typography.displaySmall,
                fontFamily = FontFamily.Monospace,
                color = if (left <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }
        CircularProgressIndicator(progress = { left.toFloat() / account.period })
    }
}

private fun copy(context: Context, code: String) {
    val clip = ClipData.newPlainText("code", code)
    // Keeps the code out of the clipboard preview on Android 13 and newer.
    clip.description.extras = PersistableBundle().apply {
        putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
    }
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
    Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
}
