package app.kody

import java.net.URI
import java.net.URLDecoder
import java.util.Base64

class Import(val accounts: List<Account>, val skipped: Int)

/** Parses otpauth:// links and Google Authenticator export QR codes. */
object OtpUri {
    fun parse(text: String): Import {
        val uri = URI(text.trim().replace(" ", "%20"))
        return when (uri.scheme?.lowercase()) {
            "otpauth" -> Import(listOf(parseSingle(uri)), 0)
            "otpauth-migration" -> parseMigration(uri)
            else -> throw IllegalArgumentException("Not an authenticator code")
        }
    }

    private fun query(uri: URI): Map<String, String> =
        uri.rawQuery.orEmpty().split('&').filter { '=' in it }.associate {
            // A literal plus must survive: it is common in Base64 and in e-mail labels.
            it.substringBefore('=') to
                URLDecoder.decode(it.substringAfter('=').replace("+", "%2B"), "UTF-8")
        }

    private fun parseSingle(uri: URI): Account {
        require(uri.host.equals("totp", ignoreCase = true)) { "Only time-based codes are supported" }
        val params = query(uri)
        val label = uri.path.orEmpty().removePrefix("/")
        val prefix = if (':' in label) label.substringBefore(':') else ""
        val account = Account(
            issuer = (params["issuer"] ?: prefix).trim(),
            name = label.substringAfter(':').trim(),
            secret = Base32.normalize(requireNotNull(params["secret"]) { "No secret" }),
            algorithm = params["algorithm"]?.uppercase() ?: "SHA1",
            digits = params["digits"]?.toInt() ?: 6,
            period = params["period"]?.toInt() ?: 30,
        )
        Totp.validate(account)
        return account
    }

    private fun parseMigration(uri: URI): Import {
        val data = Base64.getDecoder().decode(requireNotNull(query(uri)["data"]) { "No data" })
        val accounts = mutableListOf<Account>()
        var skipped = 0
        for (field in Proto(data).fields()) {
            if (field.number != 1 || field.bytes == null) continue
            val entry = Proto(field.bytes).fields().associateBy { it.number }
            fun text(n: Int) = entry[n]?.bytes?.decodeToString().orEmpty()
            val algorithm = when (entry[4]?.value) {
                null, 0L, 1L -> "SHA1"
                2L -> "SHA256"
                3L -> "SHA512"
                else -> null
            }
            val secret = entry[1]?.bytes
            // Type 2 is TOTP; counter-based entries are not supported.
            if (algorithm == null || secret == null || secret.isEmpty() || entry[6]?.value != 2L) {
                skipped++
                continue
            }
            val issuer = text(3)
            accounts += Account(
                issuer = issuer,
                name = text(2).removePrefix("$issuer:").trim(),
                secret = Base32.encode(secret),
                algorithm = algorithm,
                digits = if (entry[5]?.value == 2L) 8 else 6,
            )
        }
        return Import(accounts, skipped)
    }

    /** Just enough of the protobuf wire format: varints and length-delimited fields. */
    private class Proto(private val data: ByteArray) {
        class Field(val number: Int, val value: Long?, val bytes: ByteArray?)

        private var pos = 0

        private fun varint(): Long {
            var result = 0L
            var shift = 0
            while (true) {
                val b = data[pos++].toInt()
                result = result or ((b and 0x7f).toLong() shl shift)
                if (b and 0x80 == 0) return result
                shift += 7
            }
        }

        fun fields(): List<Field> {
            val result = mutableListOf<Field>()
            while (pos < data.size) {
                val tag = varint()
                val number = (tag shr 3).toInt()
                when ((tag and 7).toInt()) {
                    0 -> result += Field(number, varint(), null)
                    2 -> {
                        val length = varint().toInt()
                        result += Field(number, null, data.copyOfRange(pos, pos + length))
                        pos += length
                    }
                    else -> throw IllegalArgumentException("Unexpected field type")
                }
            }
            return result
        }
    }
}
