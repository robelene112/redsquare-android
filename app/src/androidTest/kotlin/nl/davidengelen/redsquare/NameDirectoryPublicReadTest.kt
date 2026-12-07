package nl.davidengelen.redsquare

import androidx.test.platform.app.InstrumentationRegistry
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import nl.davidengelen.redsquare.saito.SaitoBackend
import nl.davidengelen.redsquare.saito.SaitoEnvelope
import nl.davidengelen.redsquare.saito.SaitoPeer
import nl.davidengelen.redsquare.saito.SaitoRegistry
import nl.davidengelen.redsquare.saito.SaitoWallet
import org.junit.Test

/** Separate read-only diagnosis of public registrar originals, never current ownership or release acceptance. */
class NameDirectoryPublicReadTest {
    @Test fun observeArchivedPublicRegistrarConfirmations() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        check(context.packageName == "nl.davidengelen.redsquare.dev")
        check(android.os.Build.HARDWARE in listOf("ranchu", "goldfish"))
        val reported = mapOf(
            "oT3f7KeqeeG6VRBVvWKJpDNtigRUMYXUgtu3ZjNrNUrZ" to "digirok@saito",
            "i6LwT9rFjrsNgExzLeSghGqjHhaNwwjeDrsLr2LkTUk8" to "CryptoKen@saito",
        )
        val folder = File(context.cacheDir, "name-directory-public-evidence").apply { mkdirs() }
        val observations = withContext(Dispatchers.IO) {
            SaitoBackend.entries.flatMap { backend ->
                reported.map { (key, name) -> async { observe(backend, key, name) } }
            }.awaitAll()
        }
        File(folder, "archive-read-only.json").writeText(JsonArray().apply { observations.forEach(::add) }.toString())
    }

    private suspend fun observe(backend: SaitoBackend, key: String, name: String): JsonObject {
        val registrar = SaitoRegistry.REGISTRAR
        val request = JsonObject().apply {
            addProperty("request", "archive")
            add("data", JsonObject().apply {
                addProperty("request", "load")
                addProperty("field1", "Email")
                addProperty("field2", registrar)
                addProperty("field3", key)
                addProperty("owner", "")
                addProperty("limit", 10)
                addProperty("tx_size_less_than", 16 * 1024)
                addProperty("created_earlier_than", System.currentTimeMillis())
            })
        }.toString().toByteArray(Charsets.UTF_8)
        return JsonObject().apply {
            addProperty("backend", backend.id)
            addProperty("reportedName", name)
            addProperty("readOnly", true)
            try {
                val raw = withTimeoutOrNull(12_000) {
                    SaitoPeer(SaitoWallet.create(), backend.peerUrl).use { it.requestArchive(request) }
                }
                if (raw == null) addProperty("outcome", "deadline") else {
                    check(raw.size <= 256 * 1024)
                    val rows = JsonParser.parseString(raw.toString(Charsets.UTF_8)).asJsonArray
                    check(rows.size() <= 10)
                    var registrarConfirmations = 0
                    for (row in rows) {
                        val original = runCatching { SaitoEnvelope.decode(row.asJsonObject.get("tx").asString) }.getOrNull()
                            ?: continue
                        if (original.author != registrar || key !in original.recipients) continue
                        val body = original.body
                        fun value(field: String) = body.get(field)?.takeIf { it.isJsonPrimitive }?.asString
                        if (value("module") != "Email" || value("origin") != "Registry" ||
                            value("identifier") != name || value("publickey") != key || value("signer") != registrar) continue
                        val signed = value("signed_message") ?: continue
                        val proof = value("signature") ?: continue
                        val bid = value("bid")?.takeIf { it.matches(Regex("[0-9]{1,16}")) } ?: continue
                        val prefix = name + key + bid
                        if (signed.startsWith(prefix) && signed.removePrefix(prefix).matches(Regex("[A-Fa-f0-9]{64}")) &&
                            runCatching { SaitoWallet.verify(signed.toByteArray(Charsets.UTF_8), proof, registrar) }.getOrDefault(false)) {
                            registrarConfirmations++
                        }
                    }
                    addProperty("outcome", "archive-response")
                    addProperty("rows", rows.size())
                    addProperty("signedRegistryMatches", registrarConfirmations)
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: Exception) { addProperty("outcome", failure.javaClass.simpleName) }
        }
    }
}
