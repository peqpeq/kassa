package app.kody.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
    KassaTheme {
        Surface(Modifier.fillMaxSize()) {
            if (state.locked) {
                Column(verticalArrangement = Arrangement.Center, modifier = Modifier.padding(28.dp)) {
                    Sheet {
                        Text("КАССА", style = press(20.sp, bold = true), letterSpacing = 8.sp)
                        Ornament(modifier = Modifier.padding(vertical = 6.dp))
                        Text(
                            "ВХОДЪ",
                            style = press(46.sp, bold = true),
                            letterSpacing = 8.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                        Text("на одно лицо", style = press(16.sp))
                        Ornament(modifier = Modifier.padding(vertical = 10.dp))
                        Stamp("приложите палецъ", onClick = onUnlock)
                    }
                }
            } else {
                CodeList(state, onScan, onExport, onImport)
                Dialogs(state, backupTarget, onPassword, onCancelBackup)
            }
        }
    }
}
