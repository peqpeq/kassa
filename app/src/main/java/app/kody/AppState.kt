package app.kody

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

private const val STALE = "backupStale"

/** UI state backed by the vault. */
class AppState(private val vault: Vault, private val prefs: SharedPreferences) {
    private val loaded = runCatching { vault.load() }

    /** True when the vault file exists but cannot be read; nothing may be written then. */
    val broken = loaded.isFailure

    var accounts by mutableStateOf(loaded.getOrDefault(emptyList()))
        private set

    /** True while some accounts are not in any backup made from this phone. */
    var backupStale by mutableStateOf(prefs.getBoolean(STALE, true))
        private set

    var locked by mutableStateOf(true)

    /** Accounts waiting for the user to confirm adding them. */
    var pending by mutableStateOf<Import?>(null)

    var message by mutableStateOf<String?>(null)

    private fun update(list: List<Account>): Boolean {
        if (broken) return false
        return runCatching { vault.save(list) }
            .onSuccess { accounts = list }
            .onFailure { message = "Не удалось сохранить" }
            .isSuccess
    }

    private fun markStale(stale: Boolean) {
        backupStale = stale
        prefs.edit().putBoolean(STALE, stale).apply()
    }

    fun backedUp() = markStale(false)

    fun add(new: List<Account>) {
        val list = (accounts + new).distinct()
        if (list != accounts && update(list)) markStale(true)
    }

    fun replace(old: Account, new: Account) {
        if (old != new && update(accounts.map { if (it == old) new else it }.distinct())) markStale(true)
    }

    fun move(account: Account, to: Int) {
        update(accounts.moved(accounts.indexOf(account), to))
    }

    fun remove(account: Account) {
        update(accounts - account)
    }

    fun offer(text: String) {
        runCatching { OtpUri.parse(text) }
            .onSuccess { pending = it }
            .onFailure { message = "Это не кодъ для аутентификатора" }
    }
}
