package app.kody.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kody.AppState

@Composable
fun App(
    state: AppState,
    backupTarget: Pair<Uri, Boolean>?,
    onUnlock: () -> Unit,
    onScan: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onPassword: (String) -> Unit,
    onCancelBackup: () -> Unit,
) {
    KodyTheme {
        Surface(Modifier.fillMaxSize()) {
            if (state.locked) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Wordmark(56.sp)
                    Button(onClick = onUnlock) { Text("Разблокировать") }
                }
            } else {
                CodeList(state, onScan, onExport, onImport)
                Dialogs(state, backupTarget, onPassword, onCancelBackup)
            }
        }
    }
}
