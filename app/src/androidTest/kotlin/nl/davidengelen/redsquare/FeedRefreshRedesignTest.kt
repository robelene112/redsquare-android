package nl.davidengelen.redsquare

import android.os.SystemClock
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.platform.app.InstrumentationRegistry
import com.google.gson.JsonParser
import nl.davidengelen.redsquare.saito.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

class FeedRefreshRedesignTest {
    @get:Rule val ui = createEmptyComposeRule()

    @Test fun readingDuringAPendingTopPullKeepsTheNewlyChosenPostAndPixel() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val initial = instrumentation.context.assets.open("native-feed-scroll-reference.json").reader().use {
            JsonParser.parseReader(it).asJsonObject.get("initialRows").toString()
        }
        val rows = AtomicReference(initial)
        val pending = AtomicBoolean(false)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val postReads = AtomicInteger()
        val quoteRequests = AtomicInteger()
        val firstQuoteStartedAt = AtomicLong()
        val quoteEntered = CountDownLatch(1)
        val releaseQuote = CountDownLatch(1)
        val manualQuoteEntered = CountDownLatch(1)
        val releaseManualQuote = CountDownLatch(1)
        lateinit var peer: ControlledFeedPeer
        withAppFrameFixture("read-during-refresh", "feed-refresh-evidence", initial, configurePeer = { peer = it },
            quoteArchiveResponse = { criteria ->
                if (criteria.has("created_earlier_than") && !criteria.has("field2") && !criteria.has("sig")) {
                    when (quoteRequests.incrementAndGet()) {
                        1 -> {
                            firstQuoteStartedAt.set(SystemClock.elapsedRealtime())
                            quoteEntered.countDown()
                            check(releaseQuote.await(15, TimeUnit.SECONDS))
                        }
                        2 -> {
                            manualQuoteEntered.countDown()
                            check(releaseManualQuote.await(15, TimeUnit.SECONDS))
                        }
                    }
                }
                "[]"
            }, archiveResponse = { criteria ->
            if (criteria.get("field1").asString == "RedSquare") {
                if (criteria.has("field4") && !criteria.has("sig")) {
                    postReads.incrementAndGet()
                    if (pending.get()) {
                        entered.countDown(); check(release.await(15, TimeUnit.SECONDS))
                    }
                }
                rows.get()
            } else "[]"
        }) {
            try {
                ui.waitUntil(15_000) { ui.onNodeWithText("Later").isDisplayed() }
                ui.onNodeWithText("Later").performClick()
                val posts = ui.onAllNodesWithText("Reference post", substring = true, useUnmergedTree = true)
                ui.waitUntil(10_000) {
                    quoteEntered.count == 0L && posts.fetchSemanticsNodes(atLeastOneRootRequired = false).indices.any { posts[it].isDisplayed() }
                }
                assertTrue("Refresh stays accessible while the displayed feed's background quote read is pending",
                    ui.refreshableContentReady())
                assertTrue("The background quote request is still inside its native client deadline",
                    SystemClock.elapsedRealtime() - firstQuoteStartedAt.get() < 8_000)
                ui.refreshKeepingReadingPosition()
                releaseQuote.countDown()
                ui.waitUntil(10_000) { manualQuoteEntered.count == 0L }
                assertFalse("The second Refresh action stays unavailable while the manual read is held",
                    ui.refreshableContentReady())
                ui.onNodeWithText("Feed updated.").assertDoesNotExist()
                val heldPostReads = postReads.get()
                ui.pullToRefresh("feed-post-list")
                captureNativeScreen(File(instrumentation.targetContext.cacheDir, "feed-refresh-evidence/held-manual-refresh.png"))
                releaseManualQuote.countDown()
                ui.waitUntil(15_000) { ui.refreshableContentReady() && ui.onNodeWithText("Feed updated.").isDisplayed() }
                assertEquals("A repeat pull cannot request the posts again", heldPostReads, postReads.get())
                assertEquals("The first manual quote request is the one that completes", 2, quoteRequests.get())
                ui.onNodeWithTag("feed-post-list").performScrollToIndex(0)
                val fresh = postingArchiveRow(SaitoTransaction.create(SaitoWallet.fromPrivateKey("0".repeat(63) + "1"),
                    RedSquarePosts.message("A new post while you read"), 1_700_000_100_000)) // Published unsafe fixture only.
                rows.set(com.google.gson.JsonArray().apply {
                    add(fresh); JsonParser.parseString(initial).asJsonArray.take(19).forEach { add(it) }
                }.toString())
                pending.set(true)
                ui.pullToRefresh("feed-post-list")
                ui.waitUntil(5_000) { entered.count == 0L }
                ui.onNodeWithTag("feed-post-list").performScrollToNode(hasText("Reference post 10"))
                ui.revealAppNavigation()
                val target = ui.onNodeWithText("Reference post 10", useUnmergedTree = true).assertIsDisplayed()
                val before = target.fetchSemanticsNode().boundsInRoot.top
                release.countDown()
                ui.waitUntil(15_000) { ui.onNodeWithText("Feed updated.").isDisplayed() && target.isDisplayed() }
                assertEquals("A completed pull must not override the reader's subsequent scroll", before,
                    target.fetchSemanticsNode().boundsInRoot.top, 1f)
                captureNativeScreen(File(instrumentation.targetContext.cacheDir, "feed-refresh-evidence/reading-during-pending-refresh.png"))
                assertRefreshFeedbackAtTop("reading-during-pending-refresh")
                ui.onNodeWithText("Feed updated.").assertIsDisplayed()
                target.performTouchInput { click(center) }
                ui.waitUntil(15_000) { ui.onNodeWithText("Conversation").isDisplayed() }
                captureNativeScreen(File(instrumentation.targetContext.cacheDir, "feed-refresh-evidence/post-opened-through-feedback.png"))
                ui.onNode(hasText("Back") and hasClickAction()).performClick()
                ui.waitUntil(15_000) { target.isDisplayed() && ui.refreshableContentReady() }
                ui.revealAppNavigation()
                assertEquals("Opening a post through refresh feedback must preserve its reading pixel", before,
                    target.fetchSemanticsNode().boundsInRoot.top, 1f)
                ui.waitUntil(5_000) { ui.refreshableContentReady() && !ui.onNodeWithText("Feed updated.").isDisplayed() }
                assertEquals("Dismissing refresh feedback must preserve the reading pixel", before,
                    target.fetchSemanticsNode().boundsInRoot.top, 1f)
                captureNativeScreen(File(instrumentation.targetContext.cacheDir, "feed-refresh-evidence/after-feedback-dismissed.png"))
                ui.onNodeWithTag("feed-post-list").performTouchInput { swipeUp() }
                ui.waitUntil(5_000) {
                    ui.onAllNodes(appNavigationRevealAction()).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
                }
                val viewport = ui.onNodeWithTag("feed-post-list").fetchSemanticsNode().boundsInRoot
                val reading = ui.onAllNodes(hasText("Reference post", substring = true), useUnmergedTree = true)
                    .fetchSemanticsNodes().first { it.boundsInRoot.top >= viewport.top && it.boundsInRoot.bottom <= viewport.bottom }
                val readingText = reading.config[SemanticsProperties.Text].single().text
                val collapsedTarget = ui.onNodeWithText(readingText, useUnmergedTree = true).assertIsDisplayed()
                val collapsedBefore = collapsedTarget.fetchSemanticsNode().boundsInRoot.top
                val requestsBefore = peer.requests.get()
                ui.refreshKeepingReadingPosition()
                ui.waitUntil(15_000) {
                    peer.requests.get() > requestsBefore && ui.refreshableContentReady() && ui.onNodeWithText("Feed updated.").isDisplayed()
                }
                assertEquals("Refresh feedback must not move the post while app navigation is collapsed", collapsedBefore,
                    collapsedTarget.fetchSemanticsNode().boundsInRoot.top, 1f)
                assertRefreshFeedbackAtTop("collapsed-reading")
                captureNativeScreen(File(instrumentation.targetContext.cacheDir, "feed-refresh-evidence/collapsed-reading.png"))
            } finally { releaseQuote.countDown(); releaseManualQuote.countDown(); release.countDown() }
        }
    }

    @Test fun physicalPullAnnouncesSuccessOnlyAfterAppliedResultsAndRetainsThemThroughAnOutage() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val initial = instrumentation.context.assets.open("native-feed-scroll-reference.json").reader().use {
            JsonParser.parseReader(it).asJsonObject.get("initialRows").toString()
        }
        val fresh = postingArchiveRow(SaitoTransaction.create(SaitoWallet.fromPrivateKey("0".repeat(63) + "1"),
            RedSquarePosts.message("Applied refresh row"), 1_700_000_100_000)) // Published unsafe fixture only.
        val rows = AtomicReference(initial)
        val gate = AtomicBoolean(false)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val quoteReads = AtomicInteger()
        val holdTabRefresh = AtomicBoolean(false)
        val tabRefreshEntered = CountDownLatch(1)
        val releaseTabRefresh = CountDownLatch(1)
        lateinit var peer: ControlledFeedPeer
        withAppFrameFixture("refresh-results", "feed-refresh-evidence", initial, configurePeer = { peer = it },
            quoteArchiveResponse = {
                if (it.has("created_earlier_than") && !it.has("field2") && !it.has("sig")) quoteReads.incrementAndGet()
                "[]"
            }, archiveResponse = { criteria ->
            if (criteria.get("field1").asString == "RedSquare") {
                if (criteria.has("field4") && !criteria.has("sig")) {
                    if (gate.get()) { entered.countDown(); check(release.await(15, TimeUnit.SECONDS)) }
                    if (holdTabRefresh.get()) { tabRefreshEntered.countDown(); check(releaseTabRefresh.await(15, TimeUnit.SECONDS)) }
                }
                rows.get()
            } else "[]"
        }) {
            try {
                ui.waitUntil(15_000) { ui.onNodeWithText("Later").isDisplayed() }
                ui.onNodeWithText("Later").performClick()
                ui.waitUntil(15_000) { ui.refreshableContentReady() }
                ui.onNodeWithTag("feed-post-list").performScrollToIndex(0)
                val updated = com.google.gson.JsonArray().apply {
                    add(fresh); JsonParser.parseString(initial).asJsonArray.take(19).forEach { add(it) }
                }
                rows.set(updated.toString()); gate.set(true)
                ui.pullToRefresh("feed-post-list")
                ui.waitUntil(5_000) { entered.count == 0L }
                ui.onNodeWithText("Feed updated.").assertDoesNotExist()
                ui.onNodeWithText("Applied refresh row").assertDoesNotExist()
                captureNativeScreen(File(context.cacheDir, "feed-refresh-evidence/request-pending.png"))
                release.countDown()
                ui.waitUntil(15_000) { ui.onNodeWithText("Applied refresh row").isDisplayed() && ui.onNodeWithText("Feed updated.").isDisplayed() }
                captureNativeScreen(File(context.cacheDir, "feed-refresh-evidence/results-applied.png"))
                assertRefreshFeedbackAtTop("results-applied")
                ui.waitUntil(5_000) { ui.refreshableContentReady() }
                peer.goOffline(); peer.rejectionDelayMillis = 2_000
                ui.pullToRefresh("feed-post-list")
                ui.waitUntil(20_000) { ui.onNodeWithText("Node unavailable").isDisplayed() && ui.refreshableContentReady() }
                ui.onNodeWithText("Feed updated.").assertDoesNotExist()
                ui.onNodeWithText("Applied refresh row").assertIsDisplayed()
                captureNativeScreen(File(context.cacheDir, "feed-refresh-evidence/cached-outage.png"))
                peer.rejectNewConnections = false
                ui.pullToRefresh("feed-post-list")
                ui.waitUntil(20_000) { ui.onNodeWithText("Feed updated.").isDisplayed() && ui.onNodeWithText("Applied refresh row").isDisplayed() }
                captureNativeScreen(File(context.cacheDir, "feed-refresh-evidence/recovered-results.png"))
                assertRefreshFeedbackAtTop("recovered-results")
                val following = ui.onNode(hasText("Following") and hasClickAction())
                val emptyFollowing = ui.onNodeWithText(context.getString(R.string.following_empty))
                following.performClick()
                ui.waitUntil(10_000) { emptyFollowing.isDisplayed() }
                ui.onNodeWithText("Feed updated.").assertDoesNotExist()

                val beforeSwitch = quoteReads.get()
                ui.onNode(hasText("All posts") and hasClickAction()).performClick()
                ui.waitUntil(15_000) { quoteReads.get() > beforeSwitch &&
                    ui.onNodeWithText("Applied refresh row").isDisplayed() && ui.refreshableContentReady() }
                holdTabRefresh.set(true)
                ui.refreshKeepingReadingPosition()
                ui.waitUntil(5_000) { tabRefreshEntered.count == 0L }
                following.performClick()
                ui.waitUntil(10_000) { emptyFollowing.isDisplayed() && ui.refreshableContentReady() }
                releaseTabRefresh.countDown()
                ui.onNodeWithText("Feed updated.").assertDoesNotExist()
                captureNativeScreen(File(context.cacheDir, "feed-refresh-evidence/switched-during-pending-refresh.png"))
            } finally { release.countDown(); releaseTabRefresh.countDown() }
        }
    }

    private fun assertRefreshFeedbackAtTop(label: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val viewport = ui.onNodeWithTag("feed-post-list").fetchSemanticsNode().boundsInRoot
        val tabs = ui.onNodeWithTag("feed-tabs").fetchSemanticsNode().boundsInRoot
        val feedback = ui.onNodeWithTag("feed-refresh-feedback").fetchSemanticsNode().boundsInRoot
        val notice = ui.onNodeWithText("Feed updated.").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        File(context.cacheDir, "feed-refresh-evidence/$label-feedback-position.json").writeText(
            com.google.gson.JsonObject().apply {
                addProperty("tabsBottom", tabs.bottom)
                addProperty("viewportTop", viewport.top); addProperty("viewportBottom", viewport.bottom)
                addProperty("feedbackTop", feedback.top); addProperty("feedbackBottom", feedback.bottom)
                addProperty("noticeTop", notice.top); addProperty("noticeBottom", notice.bottom)
            }.toString())
        assertEquals("Refresh feedback must attach directly below the tabs", tabs.bottom, feedback.top, 1f)
        assertEquals("Refresh feedback must attach to the viewport edge", viewport.top, feedback.top, 1f)
        assertTrue("Refresh text must fit inside its status strip",
            notice.top >= feedback.top && notice.bottom <= feedback.bottom)
    }
}
