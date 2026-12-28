package app.kody.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kody.Account
import app.kody.AppState
import app.kody.Base32
import app.kody.Totp

private val Green = androidx.compose.ui.graphics.Color(0xFF27500A)

@Composable
private fun Answers(content: @Composable () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
    ) { content() }
}

@Composable
private fun Body(text: String) {
    Text(text, style = press(16.sp), textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 3.dp))
}

@Composable
fun Dialogs(
    state: AppState,
    backupTarget: Pair<Uri, Boolean>?,
    onPassword: (String) -> Unit,
    onCancelBackup: () -> Unit,
) {
    state.pending?.let { pending ->
        Blank("ДОБАВИТЬ: ${pending.accounts.size}?", { state.pending = null }) {
            pending.accounts.forEach { account ->
                Body(listOf(account.issuer, account.name).filter { it.isNotEmpty() }.joinToString(" · "))
            }
            if (pending.skipped > 0) Body("Не поддерживаются и пропущены: ${pending.skipped}")
            Answers {
                Stamp("отмѣна") { state.pending = null }
                Stamp("добавить", Green) { state.add(pending.accounts); state.pending = null }
            }
        }
    }

    backupTarget?.let { (_, export) -> PasswordDialog(export, onPassword, onCancelBackup) }

    state.message?.let {
        Blank("ИЗВѢЩЕНІЕ", { state.message = null }) {
            Body(it)
            Stamp("принято", Green) { state.message = null }
        }
    }
}

@Composable
private fun PasswordDialog(export: Boolean, onPassword: (String) -> Unit, onCancel: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var repeated by remember { mutableStateOf("") }
    val valid = if (export) password.length >= 8 && password == repeated else password.isNotEmpty()
    Blank("КАМЕРА ХРАНЕНІЯ", onCancel) {
        Line(
            password, { password = it },
            if (export) "Пароль, не короче 8 знаковъ" else "Пароль отъ бэкапа",
            transformation = PasswordVisualTransformation(),
        )
        if (export) Line(repeated, { repeated = it }, "Еще разъ", transformation = PasswordVisualTransformation())
        Answers {
            Stamp("отмѣна", onClick = onCancel)
            Stamp(if (export) "сдать" else "выдать", Green, enabled = valid) { onPassword(password) }
        }
    }
}

@Composable
fun ManualDialog(state: AppState, onClose: () -> Unit) {
    var issuer by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    val account = Account(issuer.trim(), name.trim(), Base32.normalize(secret))
    val valid = (issuer.isNotBlank() || name.isNotBlank()) && runCatching { Totp.validate(account) }.isSuccess
    Blank("БЛАНКЪ", onClose) {
        Line(issuer, { issuer = it }, "Сервисъ")
        Line(name, { name = it }, "Аккаунтъ")
        Line(secret, { secret = it }, "Секретный ключъ")
        Answers {
            Stamp("отмѣна", onClick = onClose)
            Stamp("выдать", Green, enabled = valid) { state.add(listOf(account)); onClose() }
        }
    }
}

@Composable
fun EditDialog(account: Account, state: AppState, onClose: () -> Unit) {
    var issuer by remember { mutableStateOf(account.issuer) }
    var name by remember { mutableStateOf(account.name) }
    Blank("ПОПРАВКА", onClose) {
        Line(issuer, { issuer = it }, "Сервисъ")
        Line(name, { name = it }, "Аккаунтъ")
        Answers {
            Stamp("отмѣна", onClick = onClose)
            Stamp("исправить", Green, enabled = issuer.isNotBlank() || name.isNotBlank()) {
                state.replace(account, account.copy(issuer = issuer.trim(), name = name.trim()))
                onClose()
            }
        }
    }
}

@Composable
fun RemoveDialog(account: Account, onRemove: () -> Unit, onCancel: () -> Unit) {
    Blank("ПОГАСИТЬ?", onCancel) {
        Body(listOf(account.issuer, account.name).filter { it.isNotEmpty() }.joinToString(" · "))
        Body("Билетъ будетъ удаленъ. Сначала отключите 2FA на сайтѣ или убѣдитесь, что есть другой способъ входа.")
        Answers {
            Stamp("отмѣна", onClick = onCancel)
            Stamp("погасить", onClick = onRemove)
        }
    }
}
