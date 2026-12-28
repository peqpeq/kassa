package app.kody

import java.nio.ByteBuffer
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** RFC 6238 code generation. */
object Totp {
    fun code(account: Account, epochSeconds: Long): String {
        val mac = Mac.getInstance("Hmac${account.algorithm}")
        mac.init(SecretKeySpec(Base32.decode(account.secret), mac.algorithm))
        val hash = mac.doFinal(ByteBuffer.allocate(8).putLong(epochSeconds / account.period).array())
        val offset = hash.last().toInt() and 0x0f
        val binary = ByteBuffer.wrap(hash, offset, 4).int and 0x7fffffff
        var modulus = 1L
        repeat(account.digits) { modulus *= 10 }
        return (binary % modulus).toString().padStart(account.digits, '0')
    }

    /** Throws if the account cannot produce codes. */
    fun validate(account: Account) {
        require(account.algorithm in setOf("SHA1", "SHA256", "SHA512")) { "Unknown algorithm" }
        require(account.digits in 6..8) { "Unsupported code length" }
        require(account.period in 5..300) { "Unsupported period" }
        code(account, 0)
    }
}
