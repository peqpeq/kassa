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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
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
                title = { Wordmark(28.sp) },
                actions = {
                    Box {
                        OutlinedButton(
                            onClick = { menu = true },
                            border = CardBorder,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.padding(end = 16.dp),
                        ) { Text("Ещё", color = Ink) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            fun close(action: () -> Unit) = { menu = false; action() }
                            DropdownMenuItem({ Text("Ввести ключ вручную") }, close { adding = true })
                            DropdownMenuItem({ Text("Сохранить бэкап") }, close(onExport))
                            DropdownMenuItem({ Text("Восстановить из бэкапа") }, close(onImport))
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (!state.broken) Button(
                onClick = onScan,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp).height(54.dp),
            ) { Text("Сканировать QR", style = MaterialTheme.typography.titleMedium) }
        },
    ) { padding ->
        val shown = state.accounts.filter {
            it.issuer.contains(search, true) || it.name.contains(search, true)
        }
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (state.broken) item {
                Text("Не удалось прочитать хранилище. Файл не изменён.", color = Warning)
            } else if (state.accounts.isEmpty()) item {
                Text("Пока пусто. Отсканируйте QR-код.", color = Muted)
            }
            if (state.accounts.size > 5) item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Поиск") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            items(shown) { account -> CodeCard(account, now) { removing = account } }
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
private fun CodeCard(account: Account, now: Long, onLongClick: () -> Unit) {
    val context = LocalContext.current
    val seconds = now / 1000
    val code = Totp.code(account, seconds)
    val left = account.period - seconds % account.period
    val accent = if (left <= 5) Warning else Accent
    val title = account.issuer.ifEmpty { account.name }
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(CardColor)
            .border(CardBorder, MaterialTheme.shapes.large)
            .combinedClickable(onClick = { copy(context, code) }, onLongClick = onLongClick)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(40.dp).background(AccentSoft, MaterialTheme.shapes.small),
            ) {
                Text(title.take(1).uppercase(), fontFamily = Display, fontWeight = FontWeight.Bold, color = Accent)
            }
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (account.issuer.isNotEmpty() && account.name.isNotEmpty()) Text(
                    account.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text("$left с", style = MaterialTheme.typography.bodySmall, color = if (left <= 5) Warning else Muted)
        }
        Text(
            code.chunked((code.length + 1) / 2).joinToString(" "),
            fontFamily = Display,
            fontWeight = FontWeight.Medium,
            fontSize = 40.sp,
            letterSpacing = 2.sp,
            color = if (left <= 5) Warning else Ink,
        )
        LinearProgressIndicator(
            progress = { left.toFloat() / account.period },
            color = accent,
            trackColor = Outline,
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
        )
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
