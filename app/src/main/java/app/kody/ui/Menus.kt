package app.kody.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import app.kody.Account

@Composable
fun MainMenu(
    onManual: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onLooks: () -> Unit,
    onDismiss: () -> Unit,
) {
    Blank("КАССА", onDismiss) {
        MenuLine("Ввести ключъ вручную", onManual)
        MenuLine("Сохранить бэкапъ", onExport)
        MenuLine("Возстановить изъ бэкапа", onImport)
        MenuLine("Выбрать убранство", onLooks)
    }
}

@Composable
fun LookMenu(onDismiss: () -> Unit) {
    val context = LocalContext.current
    Blank("УБРАНСТВО", onDismiss) {
        Look.entries.forEach { look ->
            val mark = if (look == Looks.current) "◆ " else ""
            MenuLine(mark + look.title) { Looks.choose(context, look); onDismiss() }
        }
    }
}

/** What can be done with one ticket. */
@Composable
fun TicketMenu(account: Account, onEdit: () -> Unit, onRemove: () -> Unit, onDismiss: () -> Unit) {
    Blank(account.title.uppercase(), onDismiss) {
        MenuLine("Исправить надпись", onEdit)
        MenuLine("Погасить билетъ", onRemove)
    }
}
