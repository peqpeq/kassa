package app.kody.ui

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kody.Account
import app.kody.AppState

/** The dialog opened over the list, if any. */
private sealed interface Overlay {
    data object Menu : Overlay
    data object Looks : Overlay
    data object Manual : Overlay
    class Actions(val account: Account) : Overlay
    class Edit(val account: Account) : Overlay
    class Remove(val account: Account) : Overlay
}

@Composable
fun ListScreen(state: AppState, onScan: () -> Unit, onExport: () -> Unit, onImport: () -> Unit) {
    var overlay by remember { mutableStateOf<Overlay?>(null) }
    var tearing by remember { mutableStateOf<Account?>(null) }
    val view = LocalView.current
    val close = { overlay = null }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 16.dp)) {
        Header(onMenu = { overlay = Overlay.Menu })
        TicketList(
            state,
            tearing = tearing,
            onTorn = { state.remove(it); tearing = null },
            onHold = { overlay = Overlay.Actions(it) },
            onExport = onExport,
            modifier = Modifier.weight(1f),
        )
        if (!state.broken) GoldButton("Сканировать QR", onScan)
    }

    when (val open = overlay) {
        null -> Unit
        Overlay.Menu -> MainMenu(
            onManual = { overlay = Overlay.Manual },
            onExport = { close(); onExport() },
            onImport = { close(); onImport() },
            onLooks = { overlay = Overlay.Looks },
            onDismiss = close,
        )
        Overlay.Looks -> LookMenu(close)
        Overlay.Manual -> ManualDialog(state, close)
        is Overlay.Actions -> TicketMenu(
            open.account,
            onEdit = { overlay = Overlay.Edit(open.account) },
            onRemove = { overlay = Overlay.Remove(open.account) },
            onDismiss = close,
        )
        is Overlay.Edit -> EditDialog(open.account, state, close)
        is Overlay.Remove -> RemoveDialog(
            open.account,
            onRemove = {
                view.performHapticFeedback(HapticFeedbackConstants.REJECT)
                tearing = open.account
                close()
            },
            onCancel = close,
        )
    }
}

@Composable
private fun Header(onMenu: () -> Unit) {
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
            modifier = Modifier.align(Alignment.CenterEnd).clickable(onClick = onMenu).padding(8.dp),
        )
    }
    Ornament(Gold, Modifier.padding(vertical = 8.dp))
}
