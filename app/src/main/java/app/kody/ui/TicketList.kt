package app.kody.ui

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import app.kody.Account
import app.kody.AppState
import app.kody.Clipboard
import kotlinx.coroutines.delay

/** Searchable, reorderable list of tickets with the notices above them. */
@Composable
fun TicketList(
    state: AppState,
    tearing: Account?,
    onTorn: (Account) -> Unit,
    onHold: (Account) -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by remember { mutableStateOf("") }
    var punched by remember { mutableStateOf<Pair<Account, Long>?>(null) }
    val now = rememberClock()
    val context = LocalContext.current
    val view = LocalView.current
    val listState = rememberLazyListState()
    val reorder = rememberReorder(listState)
    val slop = LocalViewConfiguration.current.touchSlop
    val shown = (reorder.draft ?: state.accounts).filter {
        it.issuer.contains(search, true) || it.name.contains(search, true)
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.broken) item {
            Notice("Не удалось прочитать хранилище. Файлъ не измѣненъ.")
        } else if (state.accounts.isEmpty()) item {
            Notice("Билетовъ пока нѣтъ.\nОтсканируйте QR-кодъ.")
        }
        if (state.accounts.size > SEARCH_FROM) item {
            Line(search, { search = it }, "Поискъ", color = Paper)
        }
        if (!state.broken && state.backupStale && state.accounts.isNotEmpty()) item {
            Reminder(onExport)
        }
        items(shown, key = { it.toString() }) { account ->
            val place = if (reorder.lifted == account) lifted(reorder) else Modifier.animateItem()
            Box(place) {
                Ticket(
                    account,
                    now,
                    punched = punched?.let { it.first == account && now < it.second } == true,
                    torn = tearing == account,
                    onTorn = { onTorn(account) },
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
                        onHold = onHold,
                        onDrop = state::reorder,
                    ),
                )
            }
        }
    }
}

/** Current time in milliseconds, refreshed often enough for the rings to move smoothly. */
@Composable
private fun rememberClock(): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(TICK_MS)
        }
    }
    return now
}

private fun lifted(reorder: Reorder) = Modifier.zIndex(1f).graphicsLayer {
    translationY = reorder.shift
    scaleX = 1.04f
    scaleY = 1.04f
    shadowElevation = 12.dp.toPx()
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


private const val TICK_MS = 50L
private const val SEARCH_FROM = 5
