package nl.davidengelen.redsquare.registry

import android.os.SystemClock
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield
import nl.davidengelen.redsquare.saito.SaitoRegisteredName
import nl.davidengelen.redsquare.saito.SaitoPeer
import nl.davidengelen.redsquare.saito.SaitoNameDirectory
import nl.davidengelen.redsquare.saito.SaitoRegistry
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

/** Hints locate records; only the registrar-signed namecheck establishes ownership. */
internal class RegistryLookup(private val peer: SaitoPeer, private val registrar: String) {
    suspend fun namecheck(identifier: String): SaitoRegisteredName? {
        val text = response(JsonObject().apply {
            addProperty("request", "registry namecheck"); addProperty("identifier", identifier)
        }, awaitRegistrar = true)
        // An eager caller can enqueue the request before yielding ownership work to its dispatcher.
        yield()
        return SaitoRegistry.readNamecheck(text, identifier, registrar)
    }

    suspend fun hints(publicKeys: Collection<String>): Map<String, String> {
        require(publicKeys.size in 1..50 && publicKeys.toSet().size == publicKeys.size)
        val text = response(JsonObject().apply {
            addProperty("request", "registry query")
            add("keys", JsonArray().apply { publicKeys.forEach { add(it) } })
        })
        return SaitoNameDirectory.readMappings(text, publicKeys)
    }

    suspend fun authorHints(publicKeys: Collection<String>, cache: RegistryBrowserCache?,
        onPartialCache: suspend (Map<String, String>) -> Unit = {}): Map<String, String> {
        if (cache == null) return hints(publicKeys)
        require(publicKeys.size in 1..50 && publicKeys.toSet().size == publicKeys.size)
        return coroutineScope {
            val live = async {
                try { Result.success(hints(publicKeys)) }
                catch (failure: Exception) {
                    currentCoroutineContext().ensureActive()
                    Result.failure(failure)
                }
            }
            val browser = async {
                cache.labelsFor(publicKeys) {
                    SaitoNameDirectory.readBrowserCache(response(JsonObject().apply {
                        addProperty("request", "cached keys")
                    }, request = "registry"))
                }
            }
            select {
                live.onAwait { result ->
                    val names = result.getOrNull()
                    if (names?.size == publicKeys.size) {
                        browser.cancel()
                        names
                    } else {
                        val cached = browser.await()
                        if (result.isFailure && cached.size != publicKeys.size) {
                            if (cached.isNotEmpty()) onPartialCache(cached)
                            result.getOrThrow()
                        }
                        cached + names.orEmpty()
                    }
                }
                browser.onAwait { cached ->
                    if (cached.size == publicKeys.size) {
                        live.cancel()
                        cached
                    } else {
                        // Visible named authors can update while an unrelated lookup is still outstanding.
                        if (cached.isNotEmpty()) onPartialCache(cached)
                        cached + live.await().getOrThrow()
                    }
                }
            }
        }
    }

    private suspend fun response(data: JsonObject, awaitRegistrar: Boolean = false, request: String = "registry query"): String {
        val query = JsonObject().apply { addProperty("request", request); add("data", data) }
        val message = query.toString().toByteArray(Charsets.UTF_8)
        val response = if (awaitRegistrar) peer.requestRegistryNamecheck(message) else peer.request(message)
        require(response.size <= 64 * 1024)
        return Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(response)).toString()
    }
}

/** One display-label snapshot per active Registry provider. Only requested names leave this cache. */
internal class RegistryBrowserCache {
    private val lock = Mutex()
    private var names: Map<String, String> = emptyMap()
    private var refreshAfter = 0L

    suspend fun labelsFor(publicKeys: Collection<String>, fetch: suspend () -> Map<String, String>): Map<String, String> {
        val snapshot = lock.withLock {
            if (SystemClock.elapsedRealtime() >= refreshAfter) {
                val latest = try { withTimeoutOrNull(5_000) { fetch() } }
                catch (_: Exception) {
                    currentCoroutineContext().ensureActive()
                    null
                }
                names = latest.orEmpty()
                refreshAfter = SystemClock.elapsedRealtime() + if (names.isEmpty()) 15_000 else 5 * 60_000
            }
            names
        }
        return buildMap {
            publicKeys.forEach { key -> snapshot[key]?.let { put(key, it) } }
        }
    }
}
