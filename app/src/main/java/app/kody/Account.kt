package app.kody

/** One TOTP entry. [secret] is Base32 without padding. */
data class Account(
    val issuer: String,
    val name: String,
    val secret: String,
    val algorithm: String = "SHA1",
    val digits: Int = 6,
    val period: Int = 30,
) {
    /** The service, or the account name when the service is unknown. */
    val title get() = issuer.ifEmpty { name }

    /** Service and account together, for lists and confirmations. */
    val label get() = listOf(issuer, name).filter { it.isNotEmpty() }.joinToString(" · ")
}

/** A copy with the item at [from] moved to [to]; both are kept inside the list. */
fun <T> List<T>.moved(from: Int, to: Int): List<T> {
    if (from !in indices) return this
    val result = toMutableList()
    val item = result.removeAt(from)
    result.add(to.coerceIn(0, result.size), item)
    return result
}
