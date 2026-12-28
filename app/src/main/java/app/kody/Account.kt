package app.kody

/** One TOTP entry. [secret] is Base32 without padding. */
data class Account(
    val issuer: String,
    val name: String,
    val secret: String,
    val algorithm: String = "SHA1",
    val digits: Int = 6,
    val period: Int = 30,
)
