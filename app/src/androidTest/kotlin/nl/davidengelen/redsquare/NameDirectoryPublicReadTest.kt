package nl.davidengelen.redsquare

import androidx.test.platform.app.InstrumentationRegistry
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import nl.davidengelen.redsquare.registry.RegistryBrowserCache
import nl.davidengelen.redsquare.registry.RegistryLookup
import nl.davidengelen.redsquare.saito.*
import org.junit.Assert.*
import org.junit.Test

/** Read-only public comparison for the exact two identities reported by the owner. */
class NameDirectoryPublicReadTest {
    @Test fun approvedNodesExposeTheReportedPublicNamesWithoutRegisteringOrChangingIdentity() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        check(context.packageName == "nl.davidengelen.redsquare.dev")
        check(android.os.Build.HARDWARE in listOf("ranchu", "goldfish"))
        val expected = mapOf(
            "oT3f7KeqeeG6VRBVvWKJpDNtigRUMYXUgtu3ZjNrNUrZ" to "digirok@saito",
            "i6LwT9rFjrsNgExzLeSghGqjHhaNwwjeDrsLr2LkTUk8" to "CryptoKen@saito",
        )
        val folder = File(context.cacheDir, "name-directory-public-evidence").apply { mkdirs() }
        val observations = JsonArray()
        var activeBackend: SaitoBackend? = null
        var stage = "prepare"
        var started = android.os.SystemClock.elapsedRealtime()
        try {
            for (backend in SaitoBackend.entries) {
                activeBackend = backend
                stage = "connect and authenticate"
                started = android.os.SystemClock.elapsedRealtime()
                val names = withContext(Dispatchers.IO) {
                    withTimeout(12_000) {
                        SaitoPeer(SaitoWallet.create(), backend.peerUrl).use { peer ->
                            peer.authenticate()
                            stage = "await Registry query callback"
                            val lookup = RegistryLookup(peer, SaitoRegistry.REGISTRAR)
                            if (backend != SaitoBackend.OFFICIAL) return@use lookup.hints(expected.keys)
                            var browser = emptyMap<String, String>()
                            var targeted = emptyMap<String, String>()
                            val displayed = CompletableDeferred<Map<String, String>>()
                            fun reportCompleteRead() {
                                val names = browser + targeted
                                if (names.keys == expected.keys) displayed.complete(names)
                            }
                            val read = launch {
                                val names = lookup.authorHints(expected.keys, RegistryBrowserCache(),
                                    onBrowser = { browser = it.names; reportCompleteRead() },
                                    onLive = { targeted = it; reportCompleteRead() })
                                displayed.complete(names)
                            }
                            try { displayed.await() } finally { read.cancelAndJoin() }
                        }
                    }
                }
                stage = "assert public names"
                observations.add(JsonObject().apply {
                    addProperty("backend", backend.id); addProperty("checkedAt", System.currentTimeMillis())
                    addProperty("readOnly", true); addProperty("ownershipVerified", false)
                    add("displayNames", JsonObject().apply { names.forEach { (key, name) -> addProperty(key, name) } })
                })
                if (backend == SaitoBackend.OFFICIAL)
                    assertEquals("The public directory must resolve both reported accounts", expected, names)
                // An empty owner-node index is the reproduced provider limitation, not fabricated data.
                assertTrue(names.keys.all { it in expected })
            }
        } finally {
            File(folder, "readiness.json").writeText(observations.toString())
            File(folder, "last-stage.json").writeText(JsonObject().apply {
                addProperty("backend", activeBackend?.id)
                addProperty("stage", stage)
                addProperty("readOnly", true)
                addProperty("elapsedMs", android.os.SystemClock.elapsedRealtime() - started)
            }.toString())
        }
    }
}
