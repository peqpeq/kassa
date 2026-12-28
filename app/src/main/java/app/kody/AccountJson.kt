package app.kody

import org.json.JSONArray
import org.json.JSONObject

object AccountJson {
    fun encode(accounts: List<Account>): ByteArray =
        JSONArray(accounts.map {
            JSONObject()
                .put("issuer", it.issuer)
                .put("name", it.name)
                .put("secret", it.secret)
                .put("algorithm", it.algorithm)
                .put("digits", it.digits)
                .put("period", it.period)
        }).toString().toByteArray()

    fun decode(data: ByteArray): List<Account> {
        val array = JSONArray(data.decodeToString())
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            Account(
                o.getString("issuer"),
                o.getString("name"),
                o.getString("secret"),
                o.getString("algorithm"),
                o.getInt("digits"),
                o.getInt("period"),
            )
        }
    }
}
