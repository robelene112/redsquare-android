package nl.davidengelen.redsquare

import android.content.ContextWrapper
import android.os.SystemClock
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File
import java.nio.file.Files
import java.security.KeyStore
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import nl.davidengelen.redsquare.registry.DirectoryNameStore
import nl.davidengelen.redsquare.registry.IdentityNameOrigin
import nl.davidengelen.redsquare.registry.NameDirectorySettings
import nl.davidengelen.redsquare.registry.RegistryBrowserCache
import nl.davidengelen.redsquare.registry.RegistryBrowserLabels
import nl.davidengelen.redsquare.registry.RegistryLookup
import nl.davidengelen.redsquare.registry.RegisteredNameStore
import nl.davidengelen.redsquare.saito.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Real native labels over owned, authenticated peers; no public writes or invented ownership proof. */
class NameDirectoryRecoveryTest {
    @get:Rule val ui = createEmptyComposeRule()

    @Test fun unansweredAuthorsCannotBlockAnotherAuthorsDirectoryName() = withAuthorViewport {
        recoverBatch(selectedNode = false)
    }

    @Test fun unansweredAuthorsCannotBlockASelectedNodeNameOrItsSignedProof() = withAuthorViewport {
        recoverBatch(selectedNode = true)
    }

    @Test fun aRejectedBatchCanRecoverAnUnaffectedDirectoryName() = withAuthorViewport {
        recoverBatch(selectedNode = false, rejectBatch = true)
    }

    @Test fun visibleSnapshotIsOnlyALabelUntilTheTargetedReadAndSignedProofArrive() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val reference = instrumentation.context.assets.open("native-registry-reference.json").bufferedReader().use {
            JsonParser.parseReader(it).asJsonObject
        }
        val archive = instrumentation.context.assets.open("native-feed-reference.json").bufferedReader().use {
            JsonParser.parseReader(it).asJsonObject.getAsJsonObject("archiveRow")
        }
        val author = archive.get("field2").asString
        val rows = reference.getAsJsonArray("rows")
        val verified = rows.first().asJsonObject.get("identifier").asString
        val snapshot = "BrowserDisplay7@saito"
        val answerTargetedRead = CountDownLatch(1)
        val executor = Executors.newFixedThreadPool(2)
        lateinit var peer: ControlledFeedPeer
        val proof = RegisteredNameStore(context, author, reference.get("registrar").asString)
        val evidence = File(context.cacheDir, "name-directory-recovery-evidence")
        try {
            withAppFrameFixture("snapshot-then-proof", evidence.name, feedRows = "[$archive]",
                registryBrowserCacheFixture = true,
                configurePeer = { peer = it; it.registryResponseExecutor = executor },
                registryResponse = { request ->
                    when (request.get("request").asString) {
                        "cached keys" -> JsonObject().apply { addProperty(author, snapshot) }.toString()
                        "registry query" -> {
                            check(answerTargetedRead.await(11, TimeUnit.SECONDS))
                            JsonObject().apply {
                                if (request.getAsJsonArray("keys").any { it.asString == author }) addProperty(author, verified)
                            }.toString()
                        }
                        "registry namecheck" -> {
                            assertEquals(verified, request.get("identifier").asString)
                            rows.toString()
                        }
                        else -> error("Unexpected Registry request")
                    }
                }) {
                try {
                    ui.waitUntil(15_000) { ui.onNodeWithText("Later").isDisplayed() }
                    ui.onNodeWithText("Later").performClick()
                    val displayed = ui.onNode(hasText(snapshot) and hasContentDescription("View profile for $snapshot"))
                    ui.waitUntil(8_000) { displayed.isDisplayed() }
                    assertEquals(1, peer.registryQueries.count { it.get("request").asString == "cached keys" })
                    assertTrue(peer.registryQueries.none { it.get("request").asString == "registry namecheck" })
                    assertNull(proof.load())
                    captureNativeScreen(evidence.resolve("browser-display-before-proof.png"))
                } finally { answerTargetedRead.countDown() }
                val confirmed = ui.onNode(hasText(verified) and hasContentDescription("View profile for $verified"))
                ui.waitUntil(10_000) { confirmed.isDisplayed() && proof.load()?.name?.publicKey == author }
                assertEquals(verified, proof.load()?.name?.identifier)
                assertEquals(SaitoBackend.OWNER, proof.load()?.backend)
                assertEquals(listOf(verified), peer.registryQueries.filter {
                    it.get("request").asString == "registry namecheck"
                }.map { it.get("identifier").asString })
                captureNativeScreen(evidence.resolve("targeted-registry-proof.png"))
            }
        } finally {
            answerTargetedRead.countDown()
            executor.shutdownNow()
        }
    }

    @Test fun webRegistryCacheResolvesAuthorsWithoutAReverseLookupReply() = runBlocking {
        val first = SaitoWallet.create().publicKey
        val second = SaitoWallet.create().publicKey
        val other = SaitoWallet.create().publicKey
        val snapshots = mutableListOf<RegistryBrowserLabels>()
        val elapsed = AtomicLong()
        val snapshotOverride = AtomicReference<String?>(null)
        val peerFixture = browserCachePeer(first to "CachedAlice@saito", second to "CachedBob@saito", other to "Other@saito",
            cachedOverride = snapshotOverride::get,
            live = { JsonObject().apply { addProperty(first, "RefreshedAlice@saito") }.toString() })
        peerFixture.start().use { server ->
            SaitoPeer(SaitoWallet.create(), "ws://127.0.0.1:${server.port}/wsopen").use { peer ->
                val lookup = RegistryLookup(peer, SaitoRegistry.REGISTRAR)
                val cache = RegistryBrowserCache(elapsed::get)
                withTimeout(6_000) {
                    val bothKnown = CompletableDeferred<Map<String, String>>()
                    val oneKnown = CompletableDeferred<Map<String, String>>()
                    val both = launch {
                        lookup.authorHints(listOf(first, second), cache, onBrowser = { snapshots.add(it); bothKnown.complete(it.names) })
                    }
                    val one = launch {
                        lookup.authorHints(listOf(first), cache, onBrowser = { snapshots.add(it); oneKnown.complete(it.names) })
                    }
                    try {
                        assertEquals(mapOf(first to "CachedAlice@saito", second to "CachedBob@saito"), bothKnown.await())
                        assertEquals(mapOf(first to "CachedAlice@saito"), oneKnown.await())
                    } finally {
                        both.cancelAndJoin()
                        one.cancelAndJoin()
                    }
                    peerFixture.withholdRegistryReply = null
                    val refreshed = lookup.authorHints(listOf(first), cache)
                    assertEquals(mapOf(first to "RefreshedAlice@saito"), refreshed)
                }
                assertEquals(1, peerFixture.registryQueries.count { it.get("request").asString == "cached keys" })
                snapshotOverride.set("""{"err":"no response"}""")
                elapsed.addAndGet(5 * 60_000L + 1)
                var retained: RegistryBrowserLabels? = null
                try {
                    lookup.authorHints(listOf(second), cache, onBrowser = { retained = it })
                    fail("Retained labels should still schedule a retry after the failed refresh")
                } catch (_: java.io.IOException) {
                    assertEquals(mapOf(second to "CachedBob@saito"), retained?.names)
                }
                assertEquals(snapshots.first().checkedAt, retained?.checkedAt)
                assertTrue(retained?.retainedAfterFailure == true)

                val absent = SaitoWallet.create().publicKey
                var partialLive = emptyMap<String, String>()
                try {
                    lookup.authorHints(listOf(first, absent), cache, onLive = { partialLive = it })
                    fail("A partial live reply should not defer unknown authors for five minutes")
                } catch (_: java.io.IOException) {
                    assertEquals(mapOf(first to "RefreshedAlice@saito"), partialLive)
                }

                snapshotOverride.set("{}")
                elapsed.addAndGet(15_001)
                assertTrue(lookup.authorHints(listOf(second), cache).isEmpty())
            }
            assertEquals(3, peerFixture.registryQueries.count { it.get("request").asString == "cached keys" })
            assertTrue(peerFixture.transactions.isEmpty())
            peerFixture.assertHealthy()
        }
        assertEquals(2, snapshots.size)
        assertEquals(1, snapshots.map { it.checkedAt }.distinct().size)
        assertTrue(snapshots.none { it.retainedAfterFailure })
        assertSnapshotDoesNotReplacePersistedLiveLabel(first, second, snapshots.first { second in it.names })
    }

    @Test fun aPartialWebCacheCanPublishWhileAnUnrelatedReverseLookupIsPending() = runBlocking {
        val known = SaitoWallet.create().publicKey
        val missing = SaitoWallet.create().publicKey
        val peerFixture = browserCachePeer(known to "CachedAlice@saito")
        peerFixture.start().use { server ->
            SaitoPeer(SaitoWallet.create(), "ws://127.0.0.1:${server.port}/wsopen").use { peer ->
                val partial = CompletableDeferred<Map<String, String>>()
                val lookup = RegistryLookup(peer, SaitoRegistry.REGISTRAR)
                val pending = async {
                    lookup.authorHints(listOf(known, missing), RegistryBrowserCache(), onBrowser = { partial.complete(it.names) })
                }
                try {
                    assertEquals(mapOf(known to "CachedAlice@saito"), withTimeout(6_000) { partial.await() })
                    assertFalse(pending.isCompleted)
                } finally {
                    pending.cancelAndJoin()
                }
            }
            assertTrue(peerFixture.transactions.isEmpty())
            peerFixture.assertHealthy()
        }
    }

    private fun assertSnapshotDoesNotReplacePersistedLiveLabel(first: String, second: String, snapshot: RegistryBrowserLabels) =
        synchronized(SaitoLocalState.lock) {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val keyAlias = "redsquare.displaynames.v1"
            val keystore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val hadKey = keystore.containsAlias(keyAlias)
            val scratch = Files.createTempDirectory(context.cacheDir.toPath(), "registry-label-order").toFile()
            val isolated = object : ContextWrapper(context) { override fun getNoBackupFilesDir(): File = scratch }
            val origin = IdentityNameOrigin.DIRECTORY
            val owner = SaitoWallet.create().publicKey
            fun store() = DirectoryNameStore(isolated, owner, SaitoBackend.OWNER, SaitoRegistry.REGISTRAR,
                SaitoBackend.OFFICIAL.peerUrl, origin)
            var primary: Throwable? = null
            try {
                val live = DirectoryNameStore.Saved(first, "LiveAlice@saito", origin, snapshot.checkedAt - 1)
                store().save(listOf(live))
                val fallback = snapshot.names.map { (key, name) ->
                    DirectoryNameStore.Saved(key, name, origin, snapshot.checkedAt, browserSnapshot = true)
                }
                store().save(fallback)
                assertEquals(mapOf(first to live, second to fallback.single { it.key == second }), store().load().associateBy { it.key })
            } catch (failure: Throwable) { primary = failure; throw failure }
            finally {
                cleanupAfterTest(primary, { check(scratch.deleteRecursively()) }, {
                    if (!hadKey) keystore.deleteEntry(keyAlias)
                    check(keystore.containsAlias(keyAlias) == hadKey)
                })
            }
        }

    private fun browserCachePeer(vararg entries: Pair<String, String>, cachedOverride: () -> String? = { null },
        live: () -> String = { "{}" }): ControlledFeedPeer {
        return ControlledFeedPeer("[]", registryResponse = { request ->
            when (request.get("request").asString) {
                "cached keys" -> cachedOverride() ?: JsonObject().apply {
                    addProperty("err", "no response")
                    entries.forEach { (key, name) -> addProperty(key, name) }
                }.toString()
                "registry query" -> live()
                else -> error("Unexpected Registry request")
            }
        }, archiveResponse = { error("A name directory must never receive content requests") }).apply {
            withholdRegistryReply = { it.get("request").asString == "registry query" }
        }
    }

    private fun withAuthorViewport(block: () -> Unit) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        check(instrumentation.targetContext.packageName == "nl.davidengelen.redsquare.dev" &&
            android.os.Build.HARDWARE in listOf("ranchu", "goldfish"))
        val device = UiDevice.getInstance(instrumentation)
        val originalSize = device.executeShellCommand("wm size").trim()
        val originalDensity = device.executeShellCommand("wm density").trim()
        val size = Regex("Override size: ([0-9]+x[0-9]+)").find(originalSize)?.groupValues?.get(1) ?: "reset"
        val density = Regex("Override density: ([0-9]+)").find(originalDensity)?.groupValues?.get(1) ?: "reset"
        var primary: Throwable? = null
        try {
            // All three author rows must enter the visible feed together before the first read.
            device.executeShellCommand("wm density 160")
            device.executeShellCommand("wm size 320x900")
            check(device.executeShellCommand("wm size").lineSequence().any { it.trim() == "Override size: 320x900" })
            block()
        } catch (failure: Throwable) { primary = failure; throw failure }
        finally {
            cleanupAfterTest(primary,
                { device.executeShellCommand("wm size $size")
                    check(device.executeShellCommand("wm size").trim() == originalSize) },
                { device.executeShellCommand("wm density $density")
                    check(device.executeShellCommand("wm density").trim() == originalDensity) })
        }
    }

    private fun recoverBatch(selectedNode: Boolean, rejectBatch: Boolean = false) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        fun asset(name: String) = instrumentation.context.assets.open(name).bufferedReader().use {
            JsonParser.parseReader(it).asJsonObject
        }
        val reference = asset("native-registry-reference.json")
        val proof = reference.getAsJsonArray("rows")
        val responsiveRow = asset("native-feed-reference.json").getAsJsonObject("archiveRow")
        val responsive = responsiveRow.get("field2").asString
        val name = proof.first().asJsonObject.get("identifier").asString
        val silent = List(2) { SaitoWallet.create() }
        val silentKeys = silent.map { it.publicKey }.toSet()
        val allAuthors = silentKeys + responsive
        val silentRows = silent.mapIndexed { index, author ->
            postingArchiveRow(SaitoTransaction.create(author, RedSquarePosts.message("Waiting for a name"),
                responsiveRow.get("created_at").asLong + (index + 1) * 1000L))
        }
        val initialBatchAt = AtomicLong(0)
        val individualReads = ConcurrentHashMap<String, Long>()
        val withhold: (JsonObject) -> Boolean = { criteria ->
            val keys = criteria.getAsJsonArray("keys")?.map { it.asString }?.toSet().orEmpty()
            val now = SystemClock.elapsedRealtime()
            if (keys.containsAll(allAuthors)) initialBatchAt.compareAndSet(0, now)
            val singleKey = keys.singleOrNull()
            if (initialBatchAt.get() > 0 && singleKey != null && singleKey in allAuthors)
                individualReads.putIfAbsent(singleKey, now)
            !rejectBatch && keys.any { it in silentKeys }
        }
        val answer: (JsonObject) -> String = { criteria ->
            if (criteria.get("request").asString == "registry namecheck") {
                assertEquals(name, criteria.get("identifier").asString)
                proof.toString()
            } else JsonObject().apply {
                val keys = criteria.getAsJsonArray("keys").map { it.asString }
                if (rejectBatch && keys.any { it in silentKeys }) addProperty("err", "Lookup unavailable")
                else if (responsive in keys) addProperty(responsive, name)
            }.toString()
        }
        val directory = ControlledFeedPeer("[]", registryResponse = answer,
            archiveResponse = { error("A name directory must never receive content requests") })
        directory.withholdRegistryReply = withhold
        directory.start().use { server ->
            lateinit var feed: ControlledFeedPeer
            val source = when {
                selectedNode -> "selected"
                rejectBatch -> "directory-rejected"
                else -> "directory"
            }
            withAppFrameFixture("$source-batch-recovery", "name-directory-recovery-evidence",
                feedRows = (silentRows + responsiveRow).joinToString(prefix = "[", postfix = "]"),
                configurePeer = { peer ->
                    feed = peer
                    if (selectedNode) peer.withholdRegistryReply = withhold
                },
                registryResponse = if (selectedNode) answer else { _ -> "{}" },
                nameDirectoryPeerUrl = if (selectedNode) null else "ws://127.0.0.1:${server.port}/wsopen") {
                withFailureCapture({
                    fun observe(peer: ControlledFeedPeer) = JsonObject().apply {
                        addProperty("connections", peer.connectionAttempts.get())
                        addProperty("authenticated", peer.clientKeys.size)
                        add("requests", JsonArray().apply {
                            peer.registryQueries.forEach { query ->
                                add(JsonObject().apply {
                                    addProperty("request", query.get("request")?.asString)
                                    val keys = query.getAsJsonArray("keys")?.map { it.asString }.orEmpty()
                                    addProperty("silentAuthors", keys.count { it in silentKeys })
                                    addProperty("responsiveAuthor", responsive in keys)
                                    addProperty("totalAuthors", keys.size)
                                })
                            }
                        })
                    }
                    val observations = JsonObject().apply {
                        addProperty("separateDirectoryEnabled", NameDirectorySettings(context).enabled())
                        add("feedPeer", observe(feed))
                        add("directoryPeer", observe(directory))
                    }
                    File(context.cacheDir, "name-directory-recovery-evidence/$source-registry-requests.json")
                        .writeText(observations.toString())
                }) {
                    ui.waitUntil(15_000) { ui.onNodeWithText("Later").isDisplayed() }
                    ui.onNodeWithText("Later").performClick()
                    ui.waitUntil(10_000) { initialBatchAt.get() > 0 }
                    ui.waitUntil(21_000) { individualReads.keys.containsAll(allAuthors) }
                    assertTrue("Both silent and responsive callbacks must be in flight without serial timeouts",
                        allAuthors.all { individualReads.getValue(it) - initialBatchAt.get() < 21_000 })
                    val author = hasText(name) and hasContentDescription("View profile for $name")
                    ui.waitUntil(10_000) { ui.onAllNodes(author).fetchSemanticsNodes().isNotEmpty() }
                    ui.onNode(author).performScrollTo().assertIsDisplayed()
                    if (selectedNode) {
                        val store = RegisteredNameStore(context, responsive, reference.get("registrar").asString)
                        ui.waitUntil(10_000) { store.load()?.name?.publicKey == responsive }
                        assertEquals(name, store.load()?.name?.identifier)
                    } else {
                        assertTrue(directory.transactions.isEmpty())
                        directory.assertHealthy()
                    }
                    captureNativeScreen(File(context.cacheDir, "name-directory-recovery-evidence/$source-name-after-timeout.png"))
                }
            }
        }
    }

    @Test fun aTransientDirectoryFailureRecoversWhileTheSamePostRemainsVisible() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val author = SaitoWallet.create()
        val name = "RecoveredAlice@saito"
        val row = postingArchiveRow(SaitoTransaction.create(author,
            RedSquarePosts.message("A real signed post with a directory display name"), 1_700_000_000_000L))
        val attempts = java.util.concurrent.atomic.AtomicInteger()
        val directory = ControlledFeedPeer("[]", registryResponse = { criteria ->
            check(criteria.get("request").asString == "registry query")
            if (attempts.incrementAndGet() <= 2) """{"err":"temporarily unavailable"}""" else
            JsonObject().apply {
                if (criteria.getAsJsonArray("keys").any { it.asString == author.publicKey })
                    addProperty(author.publicKey, name)
            }.toString()
        }, archiveResponse = { error("A name directory must never receive content requests") })
        directory.start().use { server ->
            withAppFrameFixture("directory-recovery", "name-directory-recovery-evidence", feedRows = "[$row]",
                registryResponse = { "{}" }, nameDirectoryPeerUrl = "ws://127.0.0.1:${server.port}/wsopen") {
                ui.waitUntil(15_000) { ui.onNodeWithText("Later").isDisplayed() }
                ui.onNodeWithText("Later").performClick()
                val authorAction = hasText(name) and hasContentDescription("View profile for $name")
                ui.waitUntil(20_000) { ui.onAllNodes(authorAction).fetchSemanticsNodes().isNotEmpty() }
                ui.onNode(authorAction).assertIsDisplayed().performClick()
                ui.waitUntil(10_000) { ui.onNodeWithText("Profile").isDisplayed() }
                ui.inspectProfileIdentity(author.publicKey) {
                    onNodeWithText(author.publicKey, useUnmergedTree = true).assertIsDisplayed()
                    onNode(hasText(name) and hasAnySibling(hasText(author.publicKey)), useUnmergedTree = true).assertIsDisplayed()
                    captureNativeScreen(File(context.cacheDir, "name-directory-recovery-evidence/recovered-profile-name.png"))
                }
                assertTrue("A transient read failure must retry without navigation", attempts.get() >= 3)
                assertEquals(SaitoBackend.OWNER, AndroidBackendStore(context).load())
                assertTrue(directory.registryQueries.any { it.getAsJsonArray("keys").any { key -> key.asString == author.publicKey } })
                assertTrue(directory.transactions.isEmpty())
                directory.assertHealthy()
            }
        }
    }
}
