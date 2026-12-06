package nl.davidengelen.redsquare

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.SystemClock
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import nl.davidengelen.redsquare.saito.AndroidBackendStore
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Real Activity/peer/MLS/store. The external driver kills each checkpoint PID. */
class SpacesDiscoveryJourneyTest {
    @get:Rule val ui = createEmptyComposeRule()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext.also {
        check(it.packageName == "nl.davidengelen.redsquare.dev" && Build.HARDWARE in listOf("ranchu", "goldfish"))
    }
    private val arguments get() = InstrumentationRegistry.getArguments()
    private val peerPort get() = requireNotNull(arguments.getString("spacesPeerPort")).toInt().also { check(it in 1024..65535) }
    private val controlPort get() = requireNotNull(arguments.getString("spacesControlPort")).toInt().also { check(it in 1024..65535) }
    private val device get() = UiDevice.getInstance(instrumentation)
    private val evidence get() = File(context.cacheDir, "spaces-discovery-evidence").apply { mkdirs() }
    private val checkpoint get() = File(context.cacheDir, "spaces-discovery-checkpoint.json")
    private fun intent(link: String? = null) = Intent(context, MainActivity::class.java)
        .putExtra("feedPeerUrl", "ws://127.0.0.1:$peerPort/wsopen")
        .putExtra("feedOfficialPeerUrl", "ws://127.0.0.1:$peerPort/wsopen")
        .putExtra("balanceApiUrl", "http://127.0.0.1:1/balance/").apply {
            if (link != null) { action = Intent.ACTION_VIEW; data = Uri.parse(link) }
        }
    private fun launch(link: String? = null) = ActivityScenario.launch<MainActivity>(intent(link))

    @Test fun publicDiscoveryReadsWithoutJoiningAndCheckpointsTheActualVisitorPixel() {
        val wallet = AndroidWalletStore(context).loadOrCreate()
        val fixtures = command("fixtures")
        launch().use { activity -> withFailureCapture({ capture("visitor-failure") }) {
            switchModule("Red Square", "Spaces")
            ui.onNodeWithText("Make room for your community").assertDoesNotExist()
            waitText("You haven’t joined any Spaces yet.")
            capture("01-my-spaces-b")
            waitUntil { ui.onNode(hasText("Create a Space") and hasClickAction() and isEnabled()).isDisplayed() }
            ui.onNode(hasText("Create a Space") and hasClickAction()).clickReady(15_000)
            ui.onNodeWithText("Space name").performTextInput("Navigation origin")
            closeKeyboard()
            ui.onNode(hasText("Create a Space") and hasClickAction() and hasAnyAncestor(isDialog())).clickReady()
            waitUntil { ui.onNode(hasSetTextAction() and isEnabled()).isDisplayed() }
            ui.onNode(hasSetTextAction()).performTextReplacement("Keep the chosen origin draft")
            closeKeyboard()
            waitUntil(20_000) { ui.onNode(hasContentDescription("Send message") and isEnabled()).isDisplayed() }
            ui.onNode(hasText("Back to your communities") and hasClickAction() and onScreen).clickReady()
            ui.onNode(hasText("Discover") and hasClickAction()).clickReady()
            waitText("Saito Builders")
            ui.onNodeWithText("Private Builders").assertDoesNotExist()
            ui.onNodeWithText("Independent Reading").assertDoesNotExist()
            capture("02-real-discovery")
            command("hold-public"); openRow("Saito Builders")
            waitUntil(5_000) { command("held-public").get("entered").asBoolean }
            ui.onNode(hasText("My Spaces") and hasClickAction()).clickReady()
            openRow("Navigation origin")
            ui.onNodeWithText("You haven’t joined any Spaces yet.").assertDoesNotExist()
            waitUntil(5_000) { ui.onNode(hasSetTextAction() and hasText("Keep the chosen origin draft")).isDisplayed() }
            command("release-public")
            // Send is disabled by the held operation. Its re-enablement proves
            // completion while the newly chosen route stays untouched.
            waitUntil(10_000) { ui.onNode(hasContentDescription("Send message") and isEnabled()).isDisplayed() }
            ui.onNode(hasText("Navigation origin") and onScreen).assertIsDisplayed()
            ui.onNode(hasSetTextAction() and hasText("Keep the chosen origin draft")).assertIsDisplayed()
            ui.onNodeWithText("Join this Space").assertDoesNotExist()
            capture("02a-late-public-read-keeps-new-navigation")
            ui.onNode(hasText("Back to your communities") and hasClickAction() and onScreen).clickReady()
            ui.onNode(hasText("Discover") and hasClickAction()).clickReady()
            openRow("Saito Builders")
            val original = hasText("Builders message 27")
            waitUntil {
                ui.onNode(original and onScreen).isDisplayed() ||
                    ui.onNode(hasText("Reply from independent member") and onScreen).isDisplayed()
            }
            history().performScrollToNode(original)
            waitText("Builders message 27")
            ui.onNode(hasText("Join this Space") and hasClickAction()).assertIsDisplayed()
            assertFalse(members(fixtures, "public").contains(wallet.publicKey))
            capture("03-public-reading-no-membership")
            reachPublicReadingCheckpoint(fixtures)
            val pixel = ui.onNodeWithText("Builders message 10").fetchSemanticsNode().boundsInRoot.top
            capture("04-public-visitor-pixel")
            switchModule("Spaces", "Red Square"); switchModule("Red Square", "Spaces")
            waitText("Builders message 10"); assertPixel("Builders message 10", pixel)
            activity.recreate()
            waitText("Builders message 10"); assertPixel("Builders message 10", pixel)
            assertFalse(members(fixtures, "public").contains(wallet.publicKey))
            capture("05-recreated-visitor-pixel")
            publishCheckpoint("visitor", fixtures, pixel)
        } }
    }

    @Test fun coldPublicReferenceReviewsRulesAndKeepsPerChannelDraftsAndMemberReturns() {
        val saved = readCheckpoint("visitor")
        val fixtures = command("fixtures")
        val link = fixtures.getAsJsonObject("public").get("link").asString
        command("hold-public")
        var primary: Throwable? = null
        try {
            launch(link).use { activity -> withFailureCapture({ capture("member-failure") }) {
                waitText("Builders message 10"); assertPixel("Builders message 10", saved.get("pixel").asFloat)
                val cached = command("observe-cached-public", JsonObject().apply {
                    addProperty("pid", Process.myPid()); addProperty("owner", saved.get("owner").asString)
                    addProperty("space", fixtures.getAsJsonObject("public").get("space").asString)
                })
                assertTrue(cached.get("publicReadBarrierArmed").asBoolean)
                evidence.resolve("cold-public-cache.json").writeText(cached.toString())
                capture("06-cold-public-reference-pixel")
                command("release-public")
                ui.onNode(hasText("Join this Space") and hasClickAction()).clickReady(15_000)
                waitText("Be kind. Share ideas, never private keys.", 5_000)
                val join = hasText("Join this Space") and hasClickAction() and hasAnyAncestor(isDialog())
                ui.onNode(join).assertIsNotEnabled()
                capture("06a-real-public-rules-before-consent")
                ui.onNodeWithText("I have read and accept these community rules").clickReady()
                ui.onNode(join).clickReady()
                waitUntil { members(fixtures, "public").contains(saved.get("owner").asString) }
                waitUntil { ui.onNode(hasSetTextAction() and isEnabled()).isDisplayed() }
                capture("07-reviewed-real-public-join")
                ui.onNode(hasSetTextAction()).performTextReplacement("General draft kept in its own channel")
                closeKeyboard()
                chooseChannel("workshop")
                ui.onNode(hasSetTextAction()).performTextReplacement("Workshop draft kept in its own channel")
                closeKeyboard()
                chooseChannel("general")
                waitUntil { ui.onNode(hasSetTextAction() and hasText("General draft kept in its own channel")).isDisplayed() }
                reachPublicReadingCheckpoint(fixtures)
                val pixel = ui.onNodeWithText("Builders message 10").fetchSemanticsNode().boundsInRoot.top
                // Preserve a real pre-existing Chat overlay before the external member route.
                switchModule("Spaces", "Red Square")
                ui.onNode(hasText("Chat") and hasClickAction()).clickReady()
                waitUntil(5_000) { ui.onNode(hasText("Chat") and !hasClickAction()).isDisplayed() }
                switchModule("Red Square", "Spaces")
                ui.onNode(hasText("Community information") and hasClickAction() and onScreen).clickReady()
                ui.onNode(hasText("Members") and hasClickAction()).performScrollTo().clickReady()
                waitText("Owner"); waitText("BuildersHost@saito")
                capture("08-real-members")
                ui.onNode(hasText("Owner") and hasClickAction()).clickReady()
                waitText("Profile")
                capture("09-member-profile")
                device.pressBack(); waitText("Members", 5_000)
                val memberChat = SemanticsMatcher("member private chat action") { node ->
                    node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.any { it.startsWith("Message ") } == true
                } and hasClickAction()
                ui.onNode(memberChat).clickReady()
                waitUntil { ui.onNodeWithContentDescription("Switch app: Red Square").isDisplayed() && ui.onNode(hasSetTextAction() and hasText("Message")).isDisplayed() }
                // First private-chat entry offers notification setup. Dismiss that
                // actual modal explicitly before exercising the route's Back action.
                waitText("Android notification alerts", 5_000)
                capture("10a-member-chat-notification-offer")
                ui.onNode(hasText("Not now") and hasClickAction() and hasAnyAncestor(isDialog())).clickReady()
                waitUntil(5_000) { ui.onAllNodesWithText("Android notification alerts").fetchSemanticsNodes().isEmpty() }
                capture("10-member-private-chat")
                device.pressBack(); waitText("Members", 5_000)
                device.pressBack()
                waitUntil(5_000) { ui.onNode(hasText("Community information") and hasAnyAncestor(isDialog())).isDisplayed() }
                ui.onNode(hasText("Close") and hasClickAction() and hasAnyAncestor(isDialog())).clickReady()
                waitText("Builders message 10"); assertPixel("Builders message 10", pixel)
                chooseChannel("workshop")
                waitUntil { ui.onNode(hasSetTextAction() and hasText("Workshop draft kept in its own channel")).isDisplayed() }
                chooseChannel("general")
                waitText("Builders message 10"); assertPixel("Builders message 10", pixel)
                capture("11-channel-drafts-and-pixel")
                publishCheckpoint("member", fixtures, pixel)
            } }
        } catch (failure: Throwable) { primary = failure; throw failure }
        finally { cleanupAfterTest(primary, { command("release-public") }) }
    }

    @Test fun coldMemberReturnCreatesAndReviewsInvitationsAndReadsUnlistedLinks() {
        val saved = readCheckpoint("member")
        val fixtures = command("fixtures")
        launch().use { activity -> withFailureCapture({ capture("final-failure") }) {
            switchModule("Red Square", "Spaces")
            waitText("YOUR COMMUNITIES")
            openRow("Saito Builders")
            waitUntil { ui.onNode(hasSetTextAction() and hasText("General draft kept in its own channel")).isDisplayed() }
            waitText("Builders message 10"); assertPixel("Builders message 10", saved.get("pixel").asFloat)
            chooseChannel("workshop")
            waitUntil { ui.onNode(hasSetTextAction() and hasText("Workshop draft kept in its own channel")).isDisplayed() }
            capture("12-cold-member-drafts")
            // Drop one real callback. This same account worker must resume
            // after its unchanged12-second peer deadline, without a restart.
            command("drop-next-read")
            waitUntil(15_000) { command("read-recovery").has("dropped") }
            var recovery = JsonObject()
            waitUntil(15_000) {
                recovery = command("read-recovery")
                recovery.has("resumed")
            }
            assertNotEquals(recovery.get("dropped").asString, recovery.get("resumed").asString)
            assertEquals(saved.get("owner").asString, recovery.get("author").asString)
            recovery.addProperty("pid", Process.myPid())
            evidence.resolve("peer-read-recovery.json").writeText(recovery.toString())
            capture("12a-peer-read-deadline-recovered")
            // A current public selection must not dismiss another invitation's review/error.
            openLink(activity, fixtures.getAsJsonObject("private").get("link").asString)
            waitText("Private Builders")
            val join = hasText("Join community") and hasClickAction() and hasAnyAncestor(isDialog())
            ui.onNode(join).assertIsNotEnabled()
            capture("13-private-rules-preview")
            ui.onNode(hasText("Use another invitation") and hasClickAction()).performScrollTo().clickReady()
            waitUntil(5_000) { ui.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).isDisplayed() }
            val fresh = command("fresh-expiring-invitation").get("link").asString
            ui.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextReplacement(fresh)
            ui.onNode(hasText("View invitation") and hasClickAction()).clickReady()
            waitText("Short Invitation")
            ui.onNode(join).assertIsEnabled()
            command("expire")
            ui.onNode(join).clickReady()
            waitText("This invitation has expired. Create a new one to invite people.")
            ui.onNode(join).assertIsNotEnabled()
            assertTrue(saved.get("owner").asString !in members(fixtures, "expiring"))
            capture("13a-invitation-expired-during-review")
            ui.onNode(hasText("Use another invitation") and hasClickAction()).performScrollTo().clickReady()
            waitUntil(5_000) { ui.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).isDisplayed() }
            ui.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextReplacement(fixtures.getAsJsonObject("expiring").get("link").asString)
            ui.onNode(hasText("View invitation") and hasClickAction()).clickReady()
            waitText("This invitation has expired. Create a new one to invite people.")
            capture("14-expired-invitation-over-public-selection")
            command("reset-clock")
            ui.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextReplacement(fixtures.getAsJsonObject("private").get("link").asString)
            ui.onNode(hasText("View invitation") and hasClickAction()).clickReady()
            waitUntil { ui.onAllNodesWithText("Respect this private room.").fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Respect this private room.").performScrollTo().assertIsDisplayed()
            ui.onNodeWithText("I have read and accept these community rules").performScrollTo().clickReady()
            ui.onNode(join).clickReady()
            waitUntil { members(fixtures, "private").contains(saved.get("owner").asString) }
            waitUntil { ui.onNode(hasSetTextAction() and isEnabled()).isDisplayed() }
            capture("15-private-real-join")
            command("revoke-private")
            chooseChannel("design", waitForInventory = true)
            ui.onNode(hasSetTextAction()).performTextReplacement("Private child survives invitation revocation")
            closeKeyboard()
            waitUntil { ui.onNode(hasContentDescription("Send message") and isEnabled()).isDisplayed() }
            ui.onNodeWithContentDescription("Send message").clickReady()
            waitText("Private child survives invitation revocation")
            var receivedChild = JsonObject()
            waitUntil(20_000) {
                val received = command("channel-received", JsonObject().apply {
                    addProperty("space", fixtures.getAsJsonObject("private").get("space").asString); addProperty("channel", "design")
                }).getAsJsonArray("received").map { it.asJsonObject }.filter {
                    it.get("text").asString == "Private child survives invitation revocation" && it.get("author").asString == saved.get("owner").asString
                }
                if (received.size == 1) receivedChild = received.single()
                received.size == 1
            }
            assertTrue(receivedChild.get("id").asString.matches(Regex("[0-9a-f]{128}")))
            evidence.resolve("private-child-received.json").writeText(receivedChild.toString())
            capture("16-private-child-after-revocation")
            openLink(activity, fixtures.getAsJsonObject("nonchat").get("link").asString)
            waitText("Open Reading Room")
            ui.onNode(hasText("Join this Space") and hasClickAction()).assertIsDisplayed().clickReady(15_000)
            waitUntil { members(fixtures, "nonchat").contains(saved.get("owner").asString) }
            capture("17-nonchat-public-join")
            openLink(activity, fixtures.getAsJsonObject("unlisted").get("link").asString)
            waitText("Independent Reading")
            ui.onNode(hasText("Join this Space") and hasClickAction()).assertIsDisplayed()
            assertFalse(members(fixtures, "unlisted").contains(saved.get("owner").asString))
            capture("18-unlisted-permanent-public-link")
            ui.onNode(hasText("Back to your communities") and hasClickAction() and onScreen).clickReady()
            overview().performScrollToNode(hasText("Create a Space") and hasClickAction())
            ui.onNode(hasText("Create a Space") and hasClickAction()).clickReady(15_000)
            ui.onNodeWithText("Space name").performTextInput("Native Created Space")
            closeKeyboard()
            ui.onNode(hasText("Public Space") and hasClickAction()).performScrollTo().clickReady()
            capture("19-real-editable-creation")
            ui.onNode(hasText("Create a Space") and hasClickAction() and hasAnyAncestor(isDialog())).clickReady()
            waitText("Native Created Space")
            waitUntil { ui.onNode(hasSetTextAction() and isEnabled()).isDisplayed() }
            ui.onAllNodesWithText("Access to this community is unavailable. Your saved writing is preserved.").assertCountEquals(0)
            ui.onNodeWithContentDescription("Switch Space or channel").clickReady()
            waitForDrawerItem("resources")
            drawerList().performScrollToNode(hasText("resources"))
            ui.onNodeWithText("resources").assertIsDisplayed()
            drawerList().performScrollToNode(hasText("reading room"))
            ui.onNodeWithText("reading room").assertIsDisplayed()
            capture("20-created-starters-drawer-b")
            device.pressBack()
            waitUntil(5_000) { !ui.onNode(SemanticsMatcher.expectValue(
                androidx.compose.ui.semantics.SemanticsProperties.PaneTitle, "Space and channel navigation")).isDisplayed() }
            ui.onNodeWithContentDescription("Switch app: Spaces").assertIsDisplayed()
            ui.onNode(hasText("Community information") and hasClickAction() and onScreen).clickReady()
            waitUntil(5_000) { ui.onNode(hasText("Community information") and hasAnyAncestor(isDialog())).isDisplayed() }
            val discoverable = ui.onNode(hasContentDescription("Discoverable") and isToggleable() and hasAnyAncestor(isDialog()))
            discoverable.performScrollTo().assertIsOn().clickReady()
            waitUntil(20_000) { command("directory").getAsJsonArray("names").none { it.asString == "Native Created Space" } }
            capture("20a-owner-unlisted-community")
            discoverable.assertIsOff().clickReady()
            waitUntil(20_000) { command("directory").getAsJsonArray("names").any { it.asString == "Native Created Space" } }
            capture("20b-owner-listed-community")
            ui.onNode(hasText("Members") and hasClickAction()).performScrollTo().clickReady()
            waitText("Owner")
            capture("21-created-owner-role")
            evidence.resolve("completed.json").writeText(JsonObject().apply {
                addProperty("pid", Process.myPid()); addProperty("owner", saved.get("owner").asString)
                addProperty("ordinaryBetaChanged", false); addProperty("productionNodeActivated", false)
            }.toString())
        } }
    }

    @Test fun compactLargeTypeKeepsRealCommunityAndCreationControlsReachable() {
        launch().use { withFailureCapture({ capture("compact-failure") }) {
            switchModule("Red Square", "Spaces")
            assertEquals(2f, context.resources.configuration.fontScale, .01f)
            assertTrue(context.resources.configuration.screenWidthDp in 320..360)
            waitText("YOUR COMMUNITIES")
            capture("22-compact-large-type-overview")
            openRow("Native Created Space")
            ui.onNodeWithContentDescription("Switch Space or channel").clickReady()
            waitForDrawerItem("resources")
            drawerList().performScrollToNode(hasText("resources"))
            ui.onNodeWithText("resources").assertIsDisplayed()
            capture("23-compact-large-type-drawer-b")
            device.pressBack()
            ui.onNode(hasText("Community information") and hasClickAction() and onScreen).clickReady()
            ui.onNode(hasText("Members") and hasClickAction()).performScrollTo().clickReady()
            waitText("Owner", 5_000)
            capture("24-compact-large-type-members")
            device.pressBack()
            ui.onNode(hasText("Close") and hasClickAction() and hasAnyAncestor(isDialog())).performScrollTo().clickReady()
            ui.onNode(hasText("Back to your communities") and hasClickAction() and onScreen).clickReady()
            overview().performScrollToNode(hasText("Create a Space") and hasClickAction())
            ui.onNode(hasText("Create a Space") and hasClickAction()).clickReady(15_000)
            ui.onNodeWithText("Space name").performScrollTo().assertIsDisplayed()
            capture("25-compact-large-type-creation")
            ui.onNode(hasText("Public Space") and hasClickAction()).performScrollTo().assertIsDisplayed()
            capture("26-compact-large-type-privacy")
            device.pressBack()
            evidence.resolve("compact-completed.json").writeText(JsonObject().apply {
                addProperty("pid", Process.myPid()); addProperty("fontScale", context.resources.configuration.fontScale)
                addProperty("screenWidthDp", context.resources.configuration.screenWidthDp)
            }.toString())
        } }
    }

    private fun drawerList() = ui.onNode(hasScrollToNodeAction() and hasAnyAncestor(
        SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.PaneTitle, "Space and channel navigation")))
    private fun overview() = ui.onNode(hasScrollToNodeAction() and SemanticsMatcher("on-screen overview") {
        it.boundsInRoot.left >= 0f && it.boundsInRoot.right > 0f && it.boundsInRoot.top >= 0f
    })
    private fun publishCheckpoint(phase: String, fixtures: JsonObject, pixel: Float): Nothing {
        val value = JsonObject().apply {
            addProperty("phase", phase); addProperty("pid", Process.myPid()); addProperty("pixel", pixel)
            addProperty("owner", AndroidWalletStore(context).loadExisting().publicKey)
            addProperty("backend", AndroidBackendStore(context).load().id); add("fixtures", fixtures)
        }
        evidence.resolve("checkpoint-$phase.json").writeText(value.toString())
        val temporary = File(context.cacheDir, "spaces-discovery-checkpoint.tmp")
        temporary.writeText(value.toString()); check(temporary.renameTo(checkpoint))
        while (true) SystemClock.sleep(250)
    }
    private fun readCheckpoint(phase: String): JsonObject = JsonParser.parseString(checkpoint.readText()).asJsonObject.also {
        assertEquals(phase, it.get("phase").asString); assertNotEquals(it.get("pid").asInt, Process.myPid())
        assertEquals(it.get("owner").asString, AndroidWalletStore(context).loadExisting().publicKey)
        assertEquals(it.get("backend").asString, AndroidBackendStore(context).load().id)
    }
    private fun members(fixtures: JsonObject, key: String): Set<String> = command("membership", JsonObject().apply {
        addProperty("space", fixtures.getAsJsonObject(key).get("space").asString)
    }).getAsJsonArray("members").map { it.asString }.toSet()
    private fun openLink(activity: ActivityScenario<MainActivity>, link: String) = activity.onActivity {
        it.startActivity(intent(link).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP))
    }
    private fun chooseChannel(name: String, waitForInventory: Boolean = false) {
        ui.onNodeWithContentDescription("Switch Space or channel").clickReady()
        if (waitForInventory) waitForDrawerItem(name)
        drawerList().performScrollToNode(hasText(name) and hasClickAction())
        ui.onNode(hasText(name) and hasClickAction()).clickReady()
        waitUntil { ui.onNode(hasSetTextAction() and isEnabled()).isDisplayed() }
    }
    private fun waitForDrawerItem(name: String) {
        // Keep the real list ending visible as confirmed rows arrive. The
        // existing Back row is always present; no failed assertion is retried.
        waitUntil {
            drawerList().performScrollToNode(hasText("Back to your communities") and hasClickAction())
            ui.onNode(hasText(name) and hasClickAction()).isDisplayed()
        }
    }
    private fun history() = ui.onNode(hasScrollToNodeAction() and SemanticsMatcher("on-screen message history") {
        it.boundsInRoot.left >= 0f && it.boundsInRoot.top >= 0f && it.boundsInRoot.bottom > 0f
    })
    private fun openRow(name: String) {
        val row = hasContentDescription("Open $name") and hasClickAction()
        overview().performScrollToNode(row)
        waitUntil { ui.onNode(row and onScreen).isDisplayed() }
        ui.onNode(row and onScreen).clickReady()
    }
    private fun reachPublicReadingCheckpoint(fixtures: JsonObject) {
        val text = "Builders message 10"
        val id = command("channel-received", JsonObject().apply {
            addProperty("space", fixtures.getAsJsonObject("public").get("space").asString)
            addProperty("channel", "general")
        }).getAsJsonArray("received").map { it.asJsonObject }.single { it.get("text").asString == text }.get("id").asString
        val list = history()
        list.performTouchInput { swipeDown(startY = height * .20f, endY = height * .80f, durationMillis = 400) }
        list.performScrollToKey(id)
        waitText(text)
    }
    private fun assertPixel(text: String, expected: Float) = assertEquals("Actual native return retains the message pixel", expected,
        ui.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.top, 1f)
    private fun switchModule(current: String, next: String) {
        val reveal = appNavigationRevealAction()
        val revealedHosts = mutableSetOf<Int>()
        val selector = ui.onNode(hasContentDescription("Switch app: $current") and isEnabled())
        var previousBounds: androidx.compose.ui.geometry.Rect? = null
        waitUntil {
            val host = ui.onAllNodes(reveal).fetchSemanticsNodes(atLeastOneRootRequired = false).singleOrNull()
            if (host != null && revealedHosts.add(host.id)) ui.revealAppNavigation()
            val visible = host == null && selector.isDisplayed() &&
                (current != "Red Square" || ui.onNodeWithText("Home").isDisplayed())
            val bounds = if (visible) selector.fetchSemanticsNode().boundsInRoot else null
            val settled = bounds != null && bounds == previousBounds
            previousBounds = bounds
            settled
        }
        selector.performTouchInput { click() }
        val target = hasText(next) and hasClickAction() and hasAnyAncestor(isPopup() or isDialog())
        waitUntil(5_000) { ui.onAllNodes(target).fetchSemanticsNodes().size == 1 }
        ui.onNode(target).performScrollTo().clickReady()
        waitUntil { ui.onNodeWithContentDescription("Switch app: $next").isDisplayed() }
    }
    private fun closeKeyboard() { ui.waitForIdle(); androidx.test.espresso.Espresso.closeSoftKeyboard() }
    private val onScreen get() = SemanticsMatcher("on-screen actual route") {
        it.boundsInRoot.left >= 0f && it.boundsInRoot.right > 0f && it.boundsInRoot.top >= 0f && it.boundsInRoot.bottom > 0f
    }
    private fun SemanticsNodeInteraction.clickReady(timeoutMillis: Long = 5_000) {
        ui.waitUntil(timeoutMillis) {
            isDisplayed() && !fetchSemanticsNode().config.contains(androidx.compose.ui.semantics.SemanticsProperties.Disabled)
        }
        assertIsEnabled().performClick()
    }
    private fun waitText(text: String, timeoutMillis: Long = 15_000) = waitUntil(timeoutMillis) { ui.onNode(hasText(text) and onScreen).isDisplayed() }
    private fun waitUntil(timeoutMillis: Long = 15_000, condition: () -> Boolean) = ui.waitUntil(timeoutMillis, condition)
    private fun capture(name: String) = captureNativeScreen(File(evidence, "$name.png"))
    private fun command(action: String, body: JsonObject = JsonObject()): JsonObject {
        val connection = URL("http://127.0.0.1:$controlPort/$action").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"; connection.doOutput = true
            connection.connectTimeout = 5_000; connection.readTimeout = 5_000
            connection.outputStream.use { it.write(body.toString().toByteArray()) }
            assertEquals("Owned fixture command failed", 200, connection.responseCode)
            return connection.inputStream.bufferedReader().use { JsonParser.parseReader(it).asJsonObject }
        } finally { connection.disconnect() }
    }
}
