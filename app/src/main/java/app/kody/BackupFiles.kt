package app.kody

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract

/** A file picked in the system dialog, waiting for the password. */
data class BackupTarget(val uri: Uri, val export: Boolean)

/** Reads and writes backup files. Slow on purpose (key derivation): call off the main thread. */
class BackupFiles(private val resolver: ContentResolver) {
    fun write(uri: Uri, accounts: List<Account>, password: String) {
        val data = Backup.seal(AccountJson.encode(accounts), password)
        resolver.openOutputStream(uri, "wt")!!.use { it.write(data) }
    }

    fun read(uri: Uri, password: String): List<Account> {
        val data = resolver.openInputStream(uri)!!.use { it.readBytes() }
        return AccountJson.decode(Backup.open(data, password)).onEach(Totp::validate)
    }

    /** The picker has already created an export file, so an abandoned one is removed. */
    fun discard(uri: Uri) {
        runCatching { DocumentsContract.deleteDocument(resolver, uri) }
    }
}
