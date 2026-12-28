package app.kody.ui

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import app.kody.Account
import app.kody.AppState
import app.kody.Base32
import app.kody.Totp

@Composable
fun Dialogs(
    state: AppState,
    backupTarget: Pair<Uri, Boolean>?,
    onPassword: (String) -> Unit,
    onCancelBackup: () -> Unit,
) {
    state.pending?.let { pending ->
        AlertDialog(
            onDismissRequest = { state.pending = null },
            title = { Text("Добавить: ${pending.accounts.size}?") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    pending.accounts.forEach { Text("${it.issuer} ${it.name}") }
                    if (pending.skipped > 0) Text("Не поддерживаются и пропущены: ${pending.skipped}")
                }
            },
            confirmButton = {
                TextButton(onClick = { state.add(pending.accounts); state.pending = null }) { Text("Добавить") }
            },
            dismissButton = { TextButton(onClick = { state.pending = null }) { Text("Отмена") } },
        )
    }

    backupTarget?.let { (_, export) -> PasswordDialog(export, onPassword, onCancelBackup) }

    state.message?.let {
        AlertDialog(
            onDismissRequest = { state.message = null },
            text = { Text(it) },
            confirmButton = { TextButton(onClick = { state.message = null }) { Text("OK") } },
        )
    }
}

@Composable
private fun PasswordDialog(export: Boolean, onPassword: (String) -> Unit, onCancel: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var repeated by remember { mutableStateOf("") }
    val valid = if (export) password.length >= 8 && password == repeated else password.isNotEmpty()
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (export) "Пароль для бэкапа" else "Пароль от бэкапа") },
        text = {
            Column {
                OutlinedTextField(
                    password, { password = it },
                    label = { Text(if (export) "Не короче 8 символов" else "Пароль") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                if (export) OutlinedTextField(
                    repeated, { repeated = it },
                    label = { Text("Ещё раз") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onPassword(password) }, enabled = valid) { Text("OK") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Отмена") } },
    )
}

@Composable
fun ManualDialog(state: AppState, onClose: () -> Unit) {
    var issuer by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    val account = Account(issuer.trim(), name.trim(), Base32.normalize(secret))
    val valid = (issuer.isNotBlank() || name.isNotBlank()) && runCatching { Totp.validate(account) }.isSuccess
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Новый ключ") },
        text = {
            Column {
                OutlinedTextField(issuer, { issuer = it }, label = { Text("Сервис") }, singleLine = true)
                OutlinedTextField(name, { name = it }, label = { Text("Аккаунт") }, singleLine = true)
                OutlinedTextField(secret, { secret = it }, label = { Text("Секретный ключ") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = { state.add(listOf(account)); onClose() }, enabled = valid) { Text("Добавить") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Отмена") } },
    )
}
