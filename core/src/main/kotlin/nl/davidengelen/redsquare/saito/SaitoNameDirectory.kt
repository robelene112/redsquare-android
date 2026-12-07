package nl.davidengelen.redsquare.saito

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.Strictness

/** Directory labels identify requested public keys; they are not registration-ownership proofs. */
object SaitoNameDirectory {
    class BatchError : IllegalArgumentException("Name directory returned an error")

    private val gson = GsonBuilder().setStrictness(Strictness.STRICT).create()
    private val identifierPattern = Regex("[A-Za-z0-9]{1,45}@saito")

    fun readMappings(response: String, requestedKeys: Collection<String>): Map<String, String> {
        require(requestedKeys.size in 1..50 && requestedKeys.toSet().size == requestedKeys.size)
        require(requestedKeys.all(SaitoWallet::isPublicKey))
        val entries = readEntries(response, browserCache = false)
        val requested = requestedKeys.toSet()
        return buildMap {
            entries.keySet().forEach { key -> if (key in requested) identifier(entries, key)?.let { put(key, it) } }
        }
    }

    /** The web Registry shares a bounded snapshot of display labels across clients. */
    fun readBrowserCache(response: String): Map<String, String> {
        val entries = readEntries(response, browserCache = true)
        val labels = buildMap {
            entries.keySet().forEach { key ->
                val name = identifier(entries, key)
                if (name != null && SaitoWallet.isPublicKey(key)) put(key, name)
            }
        }
        if (labels.isEmpty() && entries.get("err")?.asString == "no response") throw BatchError()
        return labels
    }

    private fun readEntries(response: String, browserCache: Boolean): JsonObject {
        require(response.toByteArray(Charsets.UTF_8).size <= 64 * 1024)
        val entries = requireNotNull(gson.fromJson(response, JsonObject::class.java))
        val error = entries.get("err")
        if (error != null) {
            val message = error.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString
            // The browser snapshot can hold the relay's missing-entry marker alongside valid mappings.
            if (message != "" && !(browserCache && message == "no response")) throw BatchError()
        }
        return entries
    }

    private fun identifier(entries: JsonObject, key: String): String? = entries.get(key)
        ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString?.takeIf(identifierPattern::matches)
}
