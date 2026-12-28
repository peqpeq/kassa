package app.kody.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.kody.AppState
import app.kody.BackupTarget

@Composable
fun App(
    state: AppState,
    backupTarget: BackupTarget?,
    onUnlock: () -> Unit,
    onScan: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onPassword: (String) -> Unit,
    onCancelBackup: () -> Unit,
) {
    KassaTheme {
        Surface(Modifier.fillMaxSize()) {
            if (state.locked) {
                LockScreen(onUnlock)
            } else {
                ListScreen(state, onScan, onExport, onImport)
                Dialogs(state, backupTarget, onPassword, onCancelBackup)
            }
        }
    }
}
