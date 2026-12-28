package app.kody

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** UI state backed by the vault. */
class AppState(private val vault: Vault) {
    private val loaded = runCatching { vault.load() }

    /** True when the vault file exists but cannot be read; nothing may be written then. */
    val broken = loaded.isFailure

    var accounts by mutableStateOf(loaded.getOrDefault(emptyList()))
        private set

    var locked by mutableStateOf(true)

    /** Accounts waiting for the user to confirm adding them. */
    var pending by mutableStateOf<Import?>(null)

    var message by mutableStateOf<String?>(null)

    private fun update(list: List<Account>) {
        if (broken) return
        runCatching { vault.save(list) }
            .onSuccess { accounts = list }
            .onFailure { message = "Не удалось сохранить" }
    }

    fun add(new: List<Account>) =
        update((accounts + new).distinct().sortedBy { (it.issuer + it.name).lowercase() })

    fun remove(account: Account) = update(accounts - account)

    fun offer(text: String) {
        runCatching { OtpUri.parse(text) }
            .onSuccess { pending = it }
            .onFailure { message = "Это не кодъ для аутентификатора" }
    }
}
