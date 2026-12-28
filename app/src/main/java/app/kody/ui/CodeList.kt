package app.kody.ui

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.PersistableBundle
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kody.Account
import app.kody.AppState
import kotlinx.coroutines.delay

@Composable
fun CodeList(state: AppState, onScan: () -> Unit, onExport: () -> Unit, onImport: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var search by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var choosing by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf<Account?>(null) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(50)
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth().padding(top = 10.dp)) {
            Text(
                "КАССА",
                style = press(28.sp, Gold, bold = true),
                letterSpacing = 8.sp,
                modifier = Modifier.align(Alignment.Center),
            )
            Text(
                "Еще",
                style = press(16.sp, Gold),
                modifier = Modifier.align(Alignment.CenterEnd).clickable { menu = true }.padding(8.dp),
            )
        }
        Ornament(Gold, Modifier.padding(vertical = 8.dp))

        val shown = state.accounts.filter {
            it.issuer.contains(search, true) || it.name.contains(search, true)
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.broken) item {
                Notice("Не удалось прочитать хранилище. Файлъ не измѣненъ.")
            } else if (state.accounts.isEmpty()) item {
                Notice("Билетовъ пока нѣтъ.\nОтсканируйте QR-кодъ.")
            }
            if (state.accounts.size > 5) item {
                Line(search, { search = it }, "Поискъ", color = Paper)
            }
            items(shown) { account ->
                Ticket(account, now, onClick = { copy(context, it) }, onLongClick = { removing = account })
            }
        }

        if (!state.broken) GoldButton("Сканировать QR", onScan)
    }

    if (menu) Blank("КАССА", { menu = false }) {
        MenuLine("Ввести ключъ вручную") { menu = false; adding = true }
        MenuLine("Сохранить бэкапъ") { menu = false; onExport() }
        MenuLine("Возстановить изъ бэкапа") { menu = false; onImport() }
        MenuLine("Выбрать убранство") { menu = false; choosing = true }
    }

    if (choosing) Blank("УБРАНСТВО", { choosing = false }) {
        Look.entries.forEach { look ->
            val mark = if (look == Looks.current) "◆ " else ""
            MenuLine(mark + look.title) { Looks.choose(context, look); choosing = false }
        }
    }

    if (adding) ManualDialog(state) { adding = false }

    removing?.let { account ->
        RemoveDialog(account, onRemove = { state.remove(account); removing = null }, onCancel = { removing = null })
    }
}

@Composable
private fun Notice(text: String) {
    Text(text, style = press(17.sp, Paper), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(24.dp))
}

@Composable
private fun MenuLine(text: String, onClick: () -> Unit) {
    Text(
        text,
        style = press(18.sp),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
    )
}

@Composable
private fun GoldButton(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(3.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .border(1.dp, Gold, shape)
            .padding(3.dp)
            .clip(shape)
            .background(Gold)
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = press(18.sp, Ink, bold = true))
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
