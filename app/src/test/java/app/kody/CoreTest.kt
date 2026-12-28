package app.kody

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.Base64

class CoreTest {
    private fun account(seed: String, algorithm: String) =
        Account("", "", Base32.encode(seed.toByteArray()), algorithm, digits = 8)

    @Test
    fun rfc6238Vectors() {
        val sha1 = account("12345678901234567890", "SHA1")
        val sha256 = account("12345678901234567890123456789012", "SHA256")
        val sha512 = account("1234567890".repeat(6) + "1234", "SHA512")
        assertEquals("94287082", Totp.code(sha1, 59))
        assertEquals("46119246", Totp.code(sha256, 59))
        assertEquals("90693936", Totp.code(sha512, 59))
        assertEquals("07081804", Totp.code(sha1, 1111111109))
        assertEquals("65353130", Totp.code(sha1, 20000000000))
    }

    @Test
    fun parsesOtpauthLink() {
        val a = OtpUri.parse("otpauth://totp/GitHub:me+x@example.com?secret=jbsw%20y3dp").accounts.single()
        assertEquals("GitHub", a.issuer)
        assertEquals("me+x@example.com", a.name)
        assertEquals("JBSWY3DP", a.secret)
    }

    @Test
    fun parsesGoogleExport() {
        fun field(number: Int, bytes: ByteArray) =
            byteArrayOf((number shl 3 or 2).toByte(), bytes.size.toByte()) + bytes
        fun number(n: Int, value: Int) = byteArrayOf((n shl 3).toByte(), value.toByte())

        fun entry(type: Int) = field(
            1,
            field(1, "Hello!".toByteArray()) + field(2, "Site:bob".toByteArray()) +
                field(3, "Site".toByteArray()) + number(4, 1) + number(5, 1) + number(6, type),
        )
        val data = Base64.getEncoder().encodeToString(entry(2) + entry(1))
        val result = OtpUri.parse("otpauth-migration://offline?data=" + data.replace("=", "%3D"))

        assertEquals(1, result.skipped)
        assertEquals(Account("Site", "bob", Base32.encode("Hello!".toByteArray())), result.accounts.single())
    }

    @Test
    fun backupRoundTrip() {
        val sealed = Backup.seal("data".toByteArray(), "password")
        assertArrayEquals("data".toByteArray(), Backup.open(sealed, "password"))
        assertThrows(Exception::class.java) { Backup.open(sealed, "wrong") }
    }

    @Test
    fun movesWithinBounds() {
        val list = listOf("a", "b", "c")
        assertEquals(listOf("c", "a", "b"), list.moved(2, 0))
        assertEquals(listOf("b", "c", "a"), list.moved(0, 9))
        assertEquals(list, list.moved(-1, 0))
    }
}
