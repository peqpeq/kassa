package app.kody.ui

import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
import app.kody.Clipboard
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.zIndex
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
    var actions by remember { mutableStateOf<Account?>(null) }
    var editing by remember { mutableStateOf<Account?>(null) }
    var tearing by remember { mutableStateOf<Account?>(null) }
    var punched by remember { mutableStateOf<Pair<Account, Long>?>(null) }
    val view = LocalView.current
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

        val listState = rememberLazyListState()
        val reorder = rememberReorder(listState)
        val slop = LocalViewConfiguration.current.touchSlop
        val shown = (reorder.draft ?: state.accounts).filter {
            it.issuer.contains(search, true) || it.name.contains(search, true)
        }
        LazyColumn(
            state = listState,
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
            if (!state.broken && state.backupStale && state.accounts.isNotEmpty()) item {
                Reminder(onExport)
            }
            items(shown, key = { it.toString() }) { account ->
                val place = if (reorder.lifted == account) {
                    Modifier.zIndex(1f).graphicsLayer {
                        translationY = reorder.shift
                        scaleX = 1.04f
                        scaleY = 1.04f
                        shadowElevation = 12.dp.toPx()
                    }
                } else {
                    Modifier.animateItem()
                }
                Box(place) { Ticket(
                    account,
                    now,
                    punched = punched?.let { it.first == account && now < it.second } == true,
                    torn = tearing == account,
                    onTorn = { state.remove(account); tearing = null },
                    onClick = { code ->
                        Clipboard.copy(context, code)
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        punched = account to now + Clipboard.LIFETIME_MS
                    },
                    gesture = reorder.gesture(
                        account,
                        // A search shows only part of the list, so it cannot be rearranged then.
                        accounts = { if (search.isEmpty()) state.accounts else emptyList() },
                        slop = slop,
                        onLift = { view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) },
                        onHold = { actions = it },
                        onDrop = { if (it.isNotEmpty()) state.reorder(it) },
                    ),
                ) }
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

    actions?.let { account ->
        Blank(account.issuer.ifEmpty { account.name }.uppercase(), { actions = null }) {
            MenuLine("Исправить надпись") { actions = null; editing = account }
            MenuLine("Погасить билетъ") { actions = null; removing = account }
        }
    }

    editing?.let { account -> EditDialog(account, state) { editing = null } }

    removing?.let { account ->
        RemoveDialog(
            account,
            onRemove = {
                view.performHapticFeedback(HapticFeedbackConstants.REJECT)
                tearing = account
                removing = null
            },
            onCancel = { removing = null },
        )
    }
}

@Composable
private fun Reminder(onExport: () -> Unit) {
    Text(
        "Не всѣ билеты сданы въ камеру храненія.\nСдѣлать бэкапъ",
        style = press(15.sp, Gold),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Gold, RoundedCornerShape(3.dp))
            .clickable(onClick = onExport)
            .padding(10.dp),
    )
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
