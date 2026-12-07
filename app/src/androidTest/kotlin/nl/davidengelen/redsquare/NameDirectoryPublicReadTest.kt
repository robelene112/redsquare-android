package nl.davidengelen.redsquare

import androidx.test.platform.app.InstrumentationRegistry
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import nl.davidengelen.redsquare.saito.SaitoBackend
import nl.davidengelen.redsquare.saito.SaitoNameDirectory
import nl.davidengelen.redsquare.saito.SaitoPeer
import nl.davidengelen.redsquare.saito.SaitoWallet
import org.junit.Test

/** Separate read-only callback diagnosis. This does not replace the required public acceptance case. */
class NameDirectoryPublicReadTest {
    @Test fun observeLateRegistryResponsesForReportedPublicKeys() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        check(context.packageName == "nl.davidengelen.redsquare.dev")
        check(android.os.Build.HARDWARE in listOf("ranchu", "goldfish"))
        val keys = listOf("oT3f7KeqeeG6VRBVvWKJpDNtigRUMYXUgtu3ZjNrNUrZ", "i6LwT9rFjrsNgExzLeSghGqjHhaNwwjeDrsLr2LkTUk8")
        val folder = File(context.cacheDir, "name-directory-public-evidence").apply { mkdirs() }
        val endpoints = mapOf("official" to SaitoBackend.OFFICIAL.peerUrl, "saitoverse-comparison" to "wss://saitoverse.com/wsopen")
        val result = withContext(Dispatchers.IO) {
            endpoints.flatMap { (label, endpoint) ->
                listOf("batch" to keys, "first" to keys.take(1), "second" to keys.takeLast(1), "browser" to keys).map { (read, requested) ->
                    async { observe(label, endpoint, read, requested) }
                }
            }.awaitAll()
        }
        File(folder, "late-read-only.json").writeText(JsonArray().apply { result.forEach(::add) }.toString())
    }

    private suspend fun observe(label: String, endpoint: String, read: String, keys: List<String>): JsonObject {
        val browser = read == "browser"
        val data = JsonObject().apply {
            addProperty("request", if (browser) "cached keys" else "registry query")
            if (!browser) add("keys", JsonArray().apply { keys.forEach(::add) })
        }
        val payload = JsonObject().apply {
            addProperty("request", if (browser) "registry" else "registry query")
            add("data", data)
        }.toString().toByteArray(Charsets.UTF_8)
        val started = android.os.SystemClock.elapsedRealtime()
        return JsonObject().apply {
            addProperty("backend", label)
            addProperty("request", read)
            addProperty("readOnly", true)
            try {
                val raw = withTimeoutOrNull(12_000) {
                    SaitoPeer(SaitoWallet.create(), endpoint).use { it.requestRegistryNamecheck(payload) }
                }
                if (raw == null) addProperty("outcome", "deadline") else {
                    val body = raw.toString(Charsets.UTF_8)
                    val found = if (browser) SaitoNameDirectory.readBrowserCache(body).filterKeys(keys::contains)
                        else SaitoNameDirectory.readMappings(body, keys)
                    addProperty("outcome", "callback")
                    addProperty("bytes", raw.size)
                    add("labels", JsonObject().apply { found.forEach { (key, name) -> addProperty(key, name) } })
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: Exception) { addProperty("outcome", failure.javaClass.simpleName) }
            addProperty("elapsedMs", android.os.SystemClock.elapsedRealtime() - started)
        }
    }
}
