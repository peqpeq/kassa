package app.kody

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Portable password-protected backup:
 * magic "KODY1", 16 byte salt, 12 byte IV, AES-256-GCM ciphertext of the account JSON.
 * The key is PBKDF2-HMAC-SHA256 of the password.
 */
object Backup {
    private val MAGIC = "KODY1".toByteArray()
    private const val SALT_SIZE = 16
    private const val IV_SIZE = 12
    private const val ITERATIONS = 600_000

    private fun cipher(mode: Int, password: String, salt: ByteArray, iv: ByteArray): Cipher {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256)
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
        }
    }

    fun seal(plain: ByteArray, password: String): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(SALT_SIZE).also(random::nextBytes)
        val iv = ByteArray(IV_SIZE).also(random::nextBytes)
        return MAGIC + salt + iv + cipher(Cipher.ENCRYPT_MODE, password, salt, iv).doFinal(plain)
    }

    /** Throws on a wrong password or a foreign or damaged file. */
    fun open(data: ByteArray, password: String): ByteArray {
        val header = MAGIC.size + SALT_SIZE + IV_SIZE
        require(data.size > header && data.copyOf(MAGIC.size).contentEquals(MAGIC)) { "Not a backup" }
        val salt = data.copyOfRange(MAGIC.size, MAGIC.size + SALT_SIZE)
        val iv = data.copyOfRange(MAGIC.size + SALT_SIZE, header)
        return cipher(Cipher.DECRYPT_MODE, password, salt, iv)
            .doFinal(data, header, data.size - header)
    }
}
