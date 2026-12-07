package nl.davidengelen.redsquare

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.google.gson.JsonObject
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import nl.davidengelen.redsquare.saito.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Real native labels over owned, authenticated peers; no public writes or invented ownership proof. */
class NameDirectoryCacheTest {
    @get:Rule val ui = createEmptyComposeRule()

    @Test fun aDirectoryNameSurvivesRecreationWhileItsProviderIsUnavailable() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val author = SaitoWallet.create()
        val name = "SavedAlice@saito"
        val refreshedName = "RefreshedAlice@saito"
        val row = postingArchiveRow(SaitoTransaction.create(author,
            RedSquarePosts.message("A real signed post with a directory display name"), 1_700_000_000_000L))
        val liveName = AtomicReference<String?>(name)
        val observedOutage = AtomicBoolean(false)
        val directory = ControlledFeedPeer("[]", registryResponse = { criteria ->
            check(criteria.get("request").asString == "registry query")
            val current = liveName.get()
            if (current == null) {
                observedOutage.set(true)
                """{"err":"temporarily unavailable"}"""
            } else JsonObject().apply {
                if (criteria.getAsJsonArray("keys").any { it.asString == author.publicKey })
                    addProperty(author.publicKey, current)
            }.toString()
        }, archiveResponse = { error("A name directory must never receive content requests") })
        directory.start().use { server ->
            withAppFrameFixture("directory-cache", "name-directory-cache-evidence", feedRows = "[$row]",
                registryResponse = { "{}" }, nameDirectoryPeerUrl = "ws://127.0.0.1:${server.port}/wsopen") { activity ->
                ui.waitUntil(15_000) { ui.onNodeWithText("Later").isDisplayed() }
                ui.onNodeWithText("Later").performClick()
                val authorAction = hasText(name) and hasContentDescription("View profile for $name")
                ui.waitUntil(20_000) { ui.onAllNodes(authorAction).fetchSemanticsNodes().isNotEmpty() }
                liveName.set(null)
                activity.recreate()
                ui.waitUntil(15_000) { ui.onAllNodes(authorAction).fetchSemanticsNodes().isNotEmpty() }
                ui.onNode(authorAction).assertIsDisplayed().performClick()
                ui.waitUntil(10_000) { ui.onNodeWithText("Profile").isDisplayed() }
                ui.inspectProfileIdentity(author.publicKey) {
                    onNodeWithText(author.publicKey, useUnmergedTree = true).assertIsDisplayed()
                    onNode(hasText(name) and hasAnySibling(hasText(author.publicKey)), useUnmergedTree = true).assertIsDisplayed()
                    onNodeWithText("Saved name from the Saito name directory.").assertIsDisplayed()
                    captureNativeScreen(File(context.cacheDir, "name-directory-cache-evidence/saved-profile-name.png"))
                    waitUntil(5_000) { observedOutage.get() }
                    liveName.set(refreshedName)
                    val liveInDialog = onNode(hasText(refreshedName) and hasAnySibling(hasText(author.publicKey)),
                        useUnmergedTree = true)
                    waitUntil(5_000) { liveInDialog.isDisplayed() }
                    onNodeWithText("Display name from the Saito name directory.").assertIsDisplayed()
                    onNodeWithText("Saved name from the Saito name directory.").assertDoesNotExist()
                }
                assertEquals(SaitoBackend.OWNER, AndroidBackendStore(context).load())
                assertTrue(directory.registryQueries.any { it.getAsJsonArray("keys").any { key -> key.asString == author.publicKey } })
                assertTrue(directory.transactions.isEmpty())
                directory.assertHealthy()
            }
        }
    }
}
