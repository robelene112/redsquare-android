package nl.davidengelen.redsquare

import android.app.Activity
import android.app.Instrumentation
import android.app.NotificationManager
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.SystemClock
import android.view.KeyEvent
import android.view.Window
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import nl.davidengelen.redsquare.saito.AndroidBackendStore
import nl.davidengelen.redsquare.saito.SaitoBackend
import nl.davidengelen.redsquare.saito.SaitoPeer
import nl.davidengelen.redsquare.saito.SaitoWallet
import nl.davidengelen.redsquare.spaces.AndroidSpaceClientStore
import nl.davidengelen.redsquare.spaces.SpaceClient
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.Clock

private const val PUBLIC_BETA_REVIEW_PAGE = "https://davidengelen.nl/redsquare/"

class SpacesCatchUpJourneyTest {
    @get:Rule val ui = createEmptyComposeRule()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val device get() = UiDevice.getInstance(instrumentation)
    private val context get() = instrumentation.targetContext.also {
        check(it.packageName == "nl.davidengelen.redsquare.dev" && Build.HARDWARE in setOf("ranchu", "goldfish"))
    }
    private val evidence get() = File(context.cacheDir, "spaces-catch-up-evidence").apply { mkdirs() }

    @Test fun longRegisteredOwnerAndUnreadActivityStayReachableInLandscape() {
        prepareWallet(request("config"))
        val fixture = request("compact-reading")
        val name = "ProtocolArchiveCoordinatorOfTheCommunity@saito"
        val role = context.getString(R.string.spaces_role_owner)
        val community = ui.onNode(hasContentDescription("Open Compact reading proof") and hasClickAction())
        val badge = ui.onNodeWithContentDescription("Unread activity", useUnmergedTree = true)
        launch(fixture.get("link").asString).use {
            withFailureCapture({ capture("landscape-identity-failure") }) {
                waitText("An initial compact message")
                click("Community information")
                click("Members")
                val list = ui.onNodeWithTag("spaces-member-list")
                ui.waitUntil(20_000) {
                    runCatching { list.performScrollToNode(hasText(name)).isDisplayed() }.getOrDefault(false)
                }
                ui.onNodeWithText(name).assertIsDisplayed()
                ui.onNodeWithText(role).assertIsDisplayed()
                capture("landscape-long-identity-and-role")
                device.pressBack()
                ui.waitUntil(8_000) { ui.onNode(isDialog()).isDisplayed() }
                device.pressBack()
                ui.waitUntil(8_000) { ui.onAllNodes(isDialog()).fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty() }
                val switcher = ui.onNodeWithContentDescription("Switch Space or channel")
                ui.waitUntil(8_000) { switcher.isDisplayed() }
                switcher.performTouchInput { click() }
                val pane = SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, context.getString(R.string.spaces_navigation_panel))
                val drawer = ui.onNode(hasScrollToNodeAction() and hasAnyAncestor(pane))
                val back = hasText(context.getString(R.string.spaces_back)) and hasClickAction() and hasAnyAncestor(pane)
                ui.waitUntil(8_000) { drawer.isDisplayed() }
                drawer.performScrollToNode(back)
                ui.onNode(back).assertIsDisplayed().performTouchInput { click() }
                ui.waitUntil(8_000) { !drawer.isDisplayed() && community.isDisplayed() }
                ui.waitUntil(15_000) { !badge.isDisplayed() }
                val delivered = request("compact-reading-latest")
                ui.waitUntil(20_000) { badge.isDisplayed() }
                capture("landscape-community-unread-badge")
                community.assertIsDisplayed().performTouchInput { click() }
                waitText(delivered.get("text").asString)
                File(evidence, "landscape-unread-original.json").writeText(delivered.toString())
            }
        }
    }

    @Test fun ordinaryMemberCanEditAThreadDraftAndReplyToAnAnnouncement() {
        val fixture = request("announcement")
        prepareWallet(fixture)
        val draft = "A first reply from a member"
        val reply = "A corrected reply from a member"
        val channelNote = context.getString(R.string.spaces_announcements_read_only)
        val switcher = ui.onNodeWithContentDescription("Switch Space or channel")
        val send = ui.onNodeWithContentDescription(context.getString(R.string.spaces_send))
        val editor = ui.onNode(hasSetTextAction() and isEnabled())
        val back = ui.onNode(hasText(context.getString(R.string.spaces_back_to_channel)) and hasClickAction())
        launch(fixture.get("link").asString).use {
            withFailureCapture({ capture("announcement-viewport-failure") }) {
                ui.waitUntil(20_000) { switcher.isDisplayed() }
                switcher.performTouchInput { click() }
                click("Announcements")
                waitText("An announcement from the owner")
                waitText(channelNote)
                editor.performTextReplacement("Saved channel draft")
                send.assertIsNotEnabled()
                capture("announcement-member-channel")
                click("Reply")
                ui.waitUntil(10_000) { editor.isDisplayed() }
                editor.performTouchInput { click() }
                editor.performTextReplacement(draft)
                ui.waitUntil(8_000) { focusedWindowImeBottom() > 0 }
                send.assertIsEnabled()
                capture("announcement-reply-with-ime")
                Espresso.closeSoftKeyboard()
                ui.waitUntil(10_000) { back.isDisplayed() }
                back.performClick()
                waitText(channelNote)
                editor.assertEditableTextEquals("Saved channel draft")
                send.assertIsNotEnabled()
                click("Reply")
                ui.waitUntil(10_000) { editor.isDisplayed() }
                editor.assertEditableTextEquals(draft)
                editor.performTextReplacement(reply)
                Espresso.closeSoftKeyboard()
                send.assertIsEnabled().performTouchInput { click() }
                waitText(reply)
                var accepted = JsonObject()
                ui.waitUntil(15_000) {
                    accepted = request("announcement-reply")
                    accepted.get("onlyMemberReply").asBoolean
                }
                assertTrue(accepted.get("onlyOwnerAnnouncement").asBoolean)
                val published = ui.onNode(hasTestTag("spaces-message") and
                    hasAnyDescendant(hasText(reply)))
                val stillPending = hasText(context.getString(R.string.spaces_unconfirmed))
                ui.waitUntil(10_000) { published.isDisplayed() &&
                    ui.onAllNodes(stillPending).fetchSemanticsNodes().isEmpty() }
                capture("announcement-confirmed-thread")
                File(evidence, "announcement-reply.json").writeText(accepted.toString())
            }
        }
    }

    @Test fun searchAndOpenRealSystemNotification() {
        val config = request("config")
        prepareWallet(config)
        launch(config.get("link").asString).use { scenario ->
            withFailureCapture({ capture("search-and-activity-failure") }) {
                waitText("Separate proof conversation")
                click("Community information")
                click("Search this Space")
                val field = ui.onNode(hasSetTextAction() and hasText("Search saved history"))
                ui.waitUntil(12_000) { field.isDisplayed() }
                field.performTouchInput { click() }
                field.performTextReplacement("Needle")
                field.assertTextContains("Needle")
                val shortLandscape = InstrumentationRegistry.getArguments().getString("spacesRouteViewport") == "V08"
                if (shortLandscape) {
                    ui.waitUntil(8_000) { focusedWindowImeBottom() > 0 }
                    field.assertIsDisplayed()
                    val searchField = field.fetchSemanticsNode()
                    assertTrue("The whole search field remains above the real keyboard",
                        searchField.boundsInRoot.height >= searchField.size.height - 1f)
                    capture("search-with-ime")
                    fun awaitOrientation(orientation: Int) = ui.waitUntil(10_000) {
                        var actual = 0
                        scenario.onActivity { actual = it.resources.configuration.orientation }
                        actual == orientation
                    }
                    var portraitFailure: Throwable? = null
                    try {
                        device.setOrientationNatural()
                        awaitOrientation(android.content.res.Configuration.ORIENTATION_PORTRAIT)
                        field.assertIsFocused().assertTextContains("Needle")
                    } catch (failure: Throwable) {
                        portraitFailure = failure
                        throw failure
                    } finally {
                        cleanupAfterTest(portraitFailure, {
                            device.setOrientationLeft()
                            awaitOrientation(android.content.res.Configuration.ORIENTATION_LANDSCAPE)
                        })
                    }
                    field.assertIsFocused().assertTextContains("Needle")
                }
                Espresso.closeSoftKeyboard()
                if (shortLandscape) ui.waitUntil(8_000) { focusedWindowImeBottom() == 0 }
                click("All available channels")
                ui.onNodeWithText("Restricted proof channel").assertDoesNotExist()
                click("General", popup = true)
                click("All content types")
                click("Messages", popup = true)
                ui.onNodeWithText("Needle that must stay private").assertDoesNotExist()
                val results = ui.onNodeWithTag("spaces-search-list")
                ui.waitUntil(18_000) {
                    runCatching { results.performScrollToNode(hasText("First proof Needle")).isDisplayed() }.getOrDefault(false)
                }
                capture("search-filtered")
                request("hold-destination")
                click("First proof Needle")
                val pendingSearchRead = awaitHeldDestination()
                scenario.recreate()
                val retry = hasText(context.getString(R.string.spaces_retry)) and hasClickAction() and isEnabled()
                ui.waitUntil(10_000) { ui.onNode(retry).isDisplayed() }
                capture("search-recreated-retry")
                request("release-destination")
                ui.onNode(retry).performClick()
                ui.waitUntil(25_000) {
                    ui.onNode(hasTestTag("spaces-message") and hasAnyDescendant(hasText("First proof Needle"))).isDisplayed()
                }
                click("Back to search")
                ui.waitUntil(25_000) { results.isDisplayed() }
                results.performScrollToIndex(0)
                waitText("Search saved history")
                field.assertTextContains("Needle")
                click("Activity")
                assertEquals(2, request("initial").get("delivered").asInt)
                val replies = hasText("replied to your message", substring = true) and hasClickAction()
                val notifications = context.getSystemService(NotificationManager::class.java)
                fun postedGroups() = notifications.activeNotifications.filter { it.tag?.startsWith("spaces:") == true }
                val list = ui.onNode(hasScrollToIndexAction())
                fun groupKeys() = postedGroups().map { it.tag.substringAfterLast(':') }
                fun visibleIndex(key: String) = list.fetchSemanticsNode().config.getOrNull(SemanticsProperties.IndexForKey)?.invoke(key) ?: -1
                if (shortLandscape) {
                    ui.waitUntil(25_000) { groupKeys().let { it.size == 2 && it.all { key -> visibleIndex(key) >= 0 } } }
                    groupKeys().forEach { key ->
                        list.performScrollToKey(key)
                        ui.waitUntil(5_000) { ui.onAllNodes(replies).fetchSemanticsNodes().isNotEmpty() }
                    }
                } else ui.waitUntil(25_000) { ui.onAllNodes(replies).fetchSemanticsNodes().size == 2 }
                ui.waitUntil(15_000) { postedGroups().size == 2 }
                val initialGroups = groupKeys().toSet()
                postedGroups().forEach {
                    notifications.cancel(it.tag, it.id)
                }
                val observed = request("latest")
                observed.addProperty("heldSearchReadBeforeRecreation", pendingSearchRead)
                val grouped = hasText("and 1 more replied to your message", substring = true) and hasClickAction()
                if (shortLandscape) {
                    // Android may post the notification before the Activity list finishes projecting it.
                    var displayedGroup: String? = null
                    ui.waitUntil(25_000) {
                        val key = groupKeys().singleOrNull()
                        if (key == null || key !in initialGroups || visibleIndex(key) < 0) return@waitUntil false
                        if (ui.onNode(grouped).isDisplayed()) {
                            displayedGroup = key
                            true
                        } else {
                            list.performScrollToKey(key)
                            false
                        }
                    }
                    val recent = checkNotNull(displayedGroup)
                    val older = (initialGroups - recent).single()
                    val otherPosition = visibleIndex(older)
                    assertTrue("New activity moves the same group above the other conversation",
                        otherPosition >= 0 && visibleIndex(recent) < otherPosition)
                    list.performScrollToKey(older)
                    ui.onNode(replies and !grouped).assertIsDisplayed()
                    list.performScrollToKey(recent)
                    ui.onNode(grouped).assertIsDisplayed()
                } else {
                    ui.waitUntil(25_000) {
                        ui.onNode(grouped).isDisplayed() && ui.onAllNodes(replies).fetchSemanticsNodes().size == 2
                    }
                    val recent = ui.onNode(grouped).fetchSemanticsNode().boundsInRoot.top
                    val older = ui.onNode(replies and !grouped).fetchSemanticsNode().boundsInRoot.top
                    assertTrue("New activity moves the same group above the other conversation", recent < older)
                }
                capture("activity-bubbled")
                ui.waitUntil(15_000) { notifications.activeNotifications.count { it.tag?.startsWith("spaces:") == true } == 1 }
                device.openNotification()
                val notification = device.wait(Until.findObject(By.text("You have new Space activity.")), 12_000)
                assertNotNull("Actually posted Android notification must appear in the shade", notification)
                capture("notification-shade")
                notification.click()
                waitForWholeMessage("Latest exact proof reply", fromSystemWindow = true)
                waitText("First proof Needle")
                ui.onNodeWithText("Unrelated proof reply").assertDoesNotExist()
                val activityBack = context.getString(R.string.spaces_activity_back)
                val channelBack = context.getString(R.string.spaces_back_to_channel)
                if (shortLandscape) {
                    val controls = listOf(
                        hasText(activityBack) and hasClickAction(),
                        hasContentDescription(context.getString(R.string.spaces_switch_channel)) and hasClickAction(),
                        hasText(channelBack) and hasClickAction(),
                        hasText(context.getString(R.string.spaces_information)) and hasClickAction(),
                    )
                    val bounds = controls.map { control ->
                        ui.onNode(control).assertIsDisplayed()
                        assertTarget(control)
                    }
                    assertTrue("Inline thread touch targets are ordered and distinct: $bounds",
                        bounds.zipWithNext().all { (left, right) -> left.right <= right.left })
                }
                capture("notification-exact-reply")
                if (shortLandscape) ui.onNode(hasText(activityBack) and hasClickAction()).performTouchInput { click() }
                else click(activityBack)
                ui.waitUntil(15_000) { ui.onNode(grouped).isDisplayed() }
                assertNotEquals("Unread", ui.onNode(grouped).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription))

                request("hold-destination")
                ui.onNode(grouped).performClick()
                observed.addProperty("heldActivityReadBeforeRecreation", awaitHeldDestination())
                scenario.recreate()
                ui.waitUntil(10_000) { ui.onNode(retry).isDisplayed() }
                capture("activity-recreated-retry")
                request("release-destination")
                ui.onNode(retry).performClick()
                waitForWholeMessage("Latest exact proof reply")
                click("Back to Activity")
                ui.waitUntil(15_000) { ui.onNode(grouped).isDisplayed() }

                click("My Spaces")
                val community = ui.onNode(hasContentDescription("Open Catch up proof Space") and
                    SemanticsMatcher("on-screen community") {
                        it.boundsInRoot.right > 0f && it.boundsInRoot.left >= 0f && it.boundsInRoot.bottom > 0f
                    })
                ui.waitUntil(15_000) { community.isDisplayed() }
                community.performClick()
                waitText("Separate proof conversation")
                val separateThread = ui.onNode(hasText("1 reply") and hasClickAction() and
                    hasAnyAncestor(hasTestTag("spaces-message") and hasAnyDescendant(hasText("Separate proof conversation"))))
                ui.waitUntil(15_000) {
                    separateThread.isDisplayed() || runCatching { separateThread.performScrollTo().isDisplayed() }.getOrDefault(false)
                }
                separateThread.performClick()
                waitForWholeMessage("Unrelated proof reply")
                val link = observed.get("link").asString
                request("hold-destination")
                openWarmLink(link)
                observed.addProperty("heldWarmReadBeforeRecreation", awaitHeldDestination())
                scenario.recreate()
                request("release-destination")
                waitForWholeMessage("Latest exact proof reply")
                scenario.recreate()
                waitForWholeMessage("Latest exact proof reply")
                device.executeShellCommand("input keyevent KEYCODE_BACK")
                waitForWholeMessage("Unrelated proof reply")
                ui.onNodeWithText("Latest exact proof reply").assertDoesNotExist()
                capture("warm-recreated-return-origin")

                request("hold-destination")
                openWarmLink(link)
                observed.addProperty("heldWarmReadBeforeBack", awaitHeldDestination())
                request("hold-recreated-destination")
                scenario.recreate()
                val dismissedRead = awaitHeldDestination()
                observed.addProperty("heldRestoredWarmReadBeforeBack", dismissedRead)
                val heldReply = request("held-destination")
                assertEquals(dismissedRead, heldReply.get("id").asString)
                val cancelledCallback = heldReply.get("index").asInt
                SaitoPeer.watchOwnedProofCallback(cancelledCallback)
                val opening = By.text(context.getString(R.string.spaces_destination_opening))
                ui.waitUntil(8_000) { device.findObject(opening) != null }
                ui.mainClock.autoAdvance = false
                try {
                    instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                    ui.waitUntil(2_500) { SaitoPeer.cancelledOwnedProofCallback(cancelledCallback) }
                    // The exit animation cannot advance while the independently held response arrives.
                    assertTrue(request("release-destination").get("released").asBoolean)
                    ui.waitUntil(10_000) { SaitoPeer.discardedOwnedProofCallback(cancelledCallback) }
                } finally { ui.mainClock.autoAdvance = true }
                ui.waitUntil(10_000) {
                    !ui.onNodeWithText(context.getString(R.string.spaces_destination_opening)).isDisplayed()
                }
                observed.addProperty("discardedWarmReadAfterBack", dismissedRead)
                waitForWholeMessage("Unrelated proof reply")
                ui.onNodeWithText("Latest exact proof reply").assertDoesNotExist()
                scenario.recreate()
                waitForWholeMessage("Unrelated proof reply")
                ui.onNodeWithText("Latest exact proof reply").assertDoesNotExist()
                capture("warm-dismissed-recreated-origin")

                request("hold-destination")
                openWarmLink(link)
                observed.addProperty("heldWarmReadBeforeChannelReturn", awaitHeldDestination())
                assertTrue(request("release-destination").get("released").asBoolean)
                waitForWholeMessage("Latest exact proof reply")
                if (shortLandscape) ui.onNode(hasText(channelBack) and hasClickAction()).performTouchInput { click() }
                else click(channelBack)
                waitText("Separate proof conversation")
                ui.onNodeWithText(channelBack).assertDoesNotExist()
                scenario.recreate()
                waitText("Separate proof conversation")
                ui.onNodeWithText(channelBack).assertDoesNotExist()
                ui.onNodeWithText("Latest exact proof reply").assertDoesNotExist()
                capture("explicit-channel-return-restored")
                save("notification-result", observed)
            }
        }
    }

    @Test fun visibleSearchDiscardsRevokedPrivateDataBeforeAnUnrelatedReply() {
        val config = request("config")
        prepareWallet(config)
        var armed = false
        var released = false
        var primary: Throwable? = null
        try {
            val otherSpace = request("search-other-community")
            launch(otherSpace.get("link").asString).use { waitText("Other Space discussion") }
            launch(config.get("link").asString).use {
                withFailureCapture({ capture("search-revocation-failure") }) {
                    val privateChannel = "Temporary search channel"
                    val privateMessage = "Temporary authorized Needle"
                    waitText("Separate proof conversation")
                    val target = request("search-channel").get("channel").asString
                    ui.waitUntil(25_000) { request("search-admit").get("ready").asBoolean }
                    val switcher = ui.onNode(hasContentDescription("Switch Space or channel") and hasClickAction())
                    val drawer = ui.onNode(hasScrollToNodeAction() and hasAnyAncestor(SemanticsMatcher.expectValue(
                        SemanticsProperties.PaneTitle, context.getString(R.string.spaces_navigation_panel))))
                    fun openChannel(name: String) {
                        ui.waitUntil(12_000) { switcher.isDisplayed() }
                        switcher.performClick()
                        val row = hasText(name) and hasClickAction()
                        ui.waitUntil(12_000) {
                            drawer.isDisplayed() && runCatching {
                                drawer.performScrollToNode(row)
                                ui.onNode(row).isDisplayed()
                            }.getOrDefault(false)
                        }
                        click(name)
                    }
                    openChannel(privateChannel)
                    waitText(privateMessage)
                    openChannel("General")
                    waitText("Separate proof conversation")
                    click("Community information")
                    click("Search this Space")
                    val field = ui.onNode(hasSetTextAction() and hasText("Search saved history"))
                    ui.waitUntil(12_000) { field.isDisplayed() }
                    field.performTouchInput { click() }
                    field.performTextReplacement("Needle")
                    Espresso.closeSoftKeyboard()
                    click("All available channels")
                    val privateOption = ui.onNode(hasText(privateChannel) and hasAnyAncestor(isPopup()))
                    ui.waitUntil(12_000) { privateOption.isDisplayed() }
                    click(privateChannel, popup = true)
                    val results = ui.onNodeWithTag("spaces-search-list")
                    fun scrollToResult(text: String): Boolean = runCatching {
                        results.performScrollToNode(hasText(text))
                        ui.onNodeWithText(text).isDisplayed()
                    }.getOrDefault(false)
                    // At the compact font scale, the filters can fill the first viewport.
                    ui.waitUntil(25_000) { scrollToResult(privateMessage) }
                    capture("search-before-revocation")

                    val backgroundSpace = otherSpace.get("space").asString.take(10)
                    val backgroundChange = "access changed $backgroundSpace revision="
                    fun observations() = device.executeShellCommand("logcat -d -s SpacesAccount138:D '*:S'").lineSequence()
                    val earlierRoles = observations().count { backgroundChange in it }
                    val earlierSearchReads = observations().count { "search read " in it }
                    val backgroundRole = request("search-change-other")
                    assertEquals("MEMBER", backgroundRole.get("role").asString)
                    ui.waitUntil(25_000) {
                        ui.onNodeWithText(privateMessage).assertIsDisplayed()
                        observations().filter { backgroundChange in it }.drop(earlierRoles).any()
                    }
                    ui.onNodeWithText(privateMessage).assertIsDisplayed()
                    val selectedFilter = hasText(privateChannel) and hasClickAction() and
                        SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
                    results.performScrollToNode(selectedFilter)
                    ui.onNode(selectedFilter).assertIsDisplayed()
                    ui.waitUntil(5_000) { scrollToResult(privateMessage) }
                    assertEquals("An unrelated Space change restarted this Search", earlierSearchReads,
                        observations().count { "search read " in it })
                    capture("search-retained-during-other-space-role")
                    File(evidence, "search-other-space-role.json").writeText(backgroundRole.toString())

                    armed = true
                    val revoked = request("search-revoke")
                    assertEquals(target, revoked.get("channel").asString)
                    var held: String? = null
                    ui.waitUntil(15_000) {
                        held = request("search-held").get("id")?.takeUnless { it.isJsonNull }?.asString
                        held != null
                    }
                    val read = requireNotNull(held)
                    ui.waitUntil(6_000) {
                        scrollToResult("First proof Needle") && !ui.onNodeWithText(privateMessage).isDisplayed()
                    }
                    assertFalse("The revoked result can still be scrolled into view", scrollToResult(privateMessage))
                    ui.onNodeWithText(privateMessage).assertDoesNotExist()
                    results.performScrollToIndex(0)
                    click("All available channels")
                    ui.onNode(hasText("General") and hasAnyAncestor(isPopup())).assertIsDisplayed()
                    privateOption.assertDoesNotExist()
                    assertEquals(read, request("search-held").get("id").asString)
                    capture("search-revoked-during-held-reply")
                    device.pressBack()
                    released = request("search-release").get("released").asBoolean
                    assertTrue(released)
                    ui.waitUntil(10_000) {
                        device.executeShellCommand("logcat -d -s SpacesAccount138:D '*:S'").lineSequence()
                            .dropWhile { "request=${read.take(10)} returnedMs=" !in it }
                            .drop(1).any { it.endsWith("refresh projected") }
                    }
                    ui.waitUntil(25_000) { scrollToResult("First proof Needle") }
                    assertFalse("The delayed reply restored the revoked result", scrollToResult(privateMessage))
                    ui.onNodeWithText(privateMessage).assertDoesNotExist()
                    results.performScrollToIndex(0)
                    click("All available channels")
                    ui.onNode(hasText("General") and hasAnyAncestor(isPopup())).assertIsDisplayed()
                    privateOption.assertDoesNotExist()
                    device.pressBack()
                    revoked.addProperty("heldRead", read)
                    File(evidence, "search-revocation-result.json").writeText(revoked.toString())
                }
            }
            verifyVisibleAuthorDiscovery()
        } catch (failure: Throwable) { primary = failure; throw failure }
        finally { cleanupAfterTest(primary, { if (armed && !released) request("search-release") }) }
    }

    private fun verifyVisibleAuthorDiscovery() {
        val scenario = request("author-viewport")
        val index = scenario.get("markerIndex").asInt
        val markerText = "Viewport proof message $index"
        val marker = ui.onNodeWithText(markerText)
        val list = ui.onNode(hasScrollToIndexAction() and hasAnyDescendant(hasTestTag("spaces-message")))
        launch(scenario.get("link").asString).use {
            withFailureCapture({ capture("author-viewport-failure") }) {
                waitText("Viewport proof message 13")
                list.performTouchInput { swipeDown(startY = height * .20f, endY = height * .80f, durationMillis = 400) }
                val latest = context.getString(R.string.spaces_latest_messages)
                ui.waitUntil(10_000) { ui.onNode(hasText(latest) and hasClickAction()).isDisplayed() }
                list.performScrollToIndex(index + 2)
                val neighbor = ui.onNodeWithText("Viewport proof message ${index + 1}")
                // Scroll toward the unseen marker, stopping with its next neighbor visible.
                repeat(4) {
                    if (!neighbor.isDisplayed()) list.performTouchInput {
                        swipeDown(startY = centerY, endY = centerY + height * .16f, durationMillis = 525)
                    }
                }
                // The large-text viewport can have too little drag distance to reveal another row.
                if (!neighbor.isDisplayed()) list.performScrollToIndex(index + 1)
                neighbor.assertIsDisplayed()
                assertFalse(marker.isDisplayed())
                val observeUntil = android.os.SystemClock.uptimeMillis() + 1_000
                ui.waitUntil(4_000) { android.os.SystemClock.uptimeMillis() >= observeUntil }
                neighbor.assertIsDisplayed()
                assertFalse(marker.isDisplayed())
                val hidden = request("author-queries")
                assertEquals("An offscreen author must not load an avatar", 0, hidden.get("profile").asInt)
                assertEquals("An offscreen author must not resolve a name", 0, hidden.get("registry").asInt)
                capture("author-still-offscreen")
                list.performScrollToIndex(index)
                ui.waitUntil(10_000) { marker.isDisplayed() }
                var shown = JsonObject()
                ui.waitUntil(12_000) {
                    shown = request("author-queries")
                    shown.get("profile").asInt > 0 && shown.get("registry").asInt > 0
                }
                marker.assertIsDisplayed()
                capture("author-in-viewport")
                val duplicate = if (android.os.Build.VERSION.SDK_INT == 29) {
                    // The original row can still show its author even if its
                    // message text moves below the viewport.
                    val originalRow = ui.onNode(hasTestTag("spaces-message") and hasAnyDescendant(hasText(markerText)))
                    val second = ui.onNodeWithText("Viewport proof message ${index - 1}")
                    assertFalse(second.isDisplayed())
                    val settleUntil = android.os.SystemClock.uptimeMillis() + 1_000
                    ui.waitUntil(4_000) { android.os.SystemClock.uptimeMillis() >= settleUntil }
                    val before = request("author-queries")
                    list.performScrollToIndex(index - 1)
                    ui.waitUntil(8_000) { second.isDisplayed() && originalRow.isDisplayed() }
                    val duplicateUntil = android.os.SystemClock.uptimeMillis() + 1_000
                    ui.waitUntil(4_000) { android.os.SystemClock.uptimeMillis() >= duplicateUntil }
                    second.assertIsDisplayed()
                    originalRow.assertIsDisplayed()
                    val after = request("author-queries")
                    capture("author-two-visible-rows")
                    assertEquals("Visible rows of one author share the active Registry lookup",
                        before.get("registry").asInt, after.get("registry").asInt)
                    JsonObject().apply { add("before", before); add("after", after) }
                } else null
                File(evidence, "author-viewport-result.json").writeText(JsonObject().apply {
                    add("offscreen", hidden)
                    add("visible", shown)
                    duplicate?.let { add("duplicateAuthor", it) }
                }.toString())
            }
        }
    }

    @Test fun receivesSignedHistoryAndDelayedMediaWhileNativelyScrolling() {
        prepareWallet(request("config"))
        val config = request("motion-start")
        launch(config.get("link").asString).use { activity ->
            withFailureCapture({ capture("motion-cross-failure") }) {
                val latest = "Scrolling proof message 23"
                val message = ui.onNodeWithText(latest)
                waitText(latest)
                ui.waitUntil(5_000) { request("motion-held").get("held").asBoolean }
                val row = hasTestTag("spaces-message") and hasAnyDescendant(hasText(latest))
                ui.onNode(hasContentDescription("Generated profile picture") and hasAnyAncestor(row)).assertIsDisplayed()
                val geometryBefore = message.getUnclippedBoundsInRoot()
                val history = ui.onNode(hasScrollToIndexAction() and hasAnyDescendant(row))
                val listBounds = history.fetchSemanticsNode().boundsInWindow
                val record = File(evidence, "motion-cross.mp4")
                var accepted: JsonObject? = null
                val touchReceipt = JsonObject()
                val latestButton = ui.onNodeWithText(context.getString(R.string.spaces_latest_messages))
                val signedPictures = ui.onAllNodes(hasContentDescription("Profile picture") and
                    hasAnyAncestor(hasTestTag("spaces-message")))
                fun profilePictureShown() = signedPictures.fetchSemanticsNodes().any { !it.boundsInRoot.isEmpty }
                fun visibleBodies() = ui.onAllNodes(hasText("Scrolling proof message ", substring = true), useUnmergedTree = true)
                    .fetchSemanticsNodes().filterNot { it.boundsInRoot.isEmpty }.associateBy({ node ->
                        node.config[SemanticsProperties.Text].single().text
                    }, { it.positionInRoot.y to it.size.height })
                capture("motion-cross-before")
                val frames = recordNativeCheckpointTransition(activity, record, recordingSeconds = 8) {
                    val from = listBounds.top + listBounds.height * .20f
                    val to = listBounds.bottom - 15f
                    assertTrue("The physical gesture needs space to scroll", to - from > listBounds.height * .35f)
                    val down = SystemClock.uptimeMillis()
                    fun inject(action: Int, y: Float) {
                        val event = android.view.MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, listBounds.center.x, y, 0)
                        try {
                            event.source = android.view.InputDevice.SOURCE_TOUCHSCREEN
                            assertTrue(instrumentation.uiAutomation.injectInputEvent(event, true))
                        } finally { event.recycle() }
                    }
                    inject(android.view.MotionEvent.ACTION_DOWN, from)
                    touchReceipt.addProperty("touchDownNs", SystemClock.elapsedRealtimeNanos())
                    var position = from
                    var primary: Throwable? = null
                    try {
                        for (step in 1..16) {
                            position = from + (to - from) * step / 16
                            inject(android.view.MotionEvent.ACTION_MOVE, position)
                            if (step == 6) {
                                // Hold the finger at a known position while both remote changes arrive.
                                // At this point no further touch displacement can explain a jump.
                                ui.waitUntil(1_500) { latestButton.isDisplayed() }
                                assertFalse(profilePictureShown())
                                val before = visibleBodies()
                                assertTrue("At least two known messages must remain visible for the crossing", before.size >= 2)
                                touchReceipt.addProperty("lastMotionBeforeArrivalNs", SystemClock.elapsedRealtimeNanos())
                                val receipt = request("motion-deliver").also { accepted = it }
                                val id = receipt.get("accepted").asString
                                val text = receipt.get("text").asString
                                val author = receipt.get("author").asString
                                assertTrue(id.matches(Regex("[0-9a-f]{128}")))
                                readSavedSpaces(config.get("service").asString) { client ->
                                    val space = config.get("space").asString
                                    val channel = config.get("channel").asString
                                    ui.waitUntil(5_500) {
                                        val received = client.message(space, id, channel)
                                        received?.position != null && !received.pending && received.text == text &&
                                            received.author == author && profilePictureShown()
                                    }
                                }
                                touchReceipt.addProperty("arrivalsObservedNs", SystemClock.elapsedRealtimeNanos())
                                touchReceipt.addProperty("nativeAcceptedRecord", id)
                                val after = visibleBodies()
                                val common = before.keys intersect after.keys
                                assertTrue("The signed arrivals keep neighboring messages in view", common.size >= 2)
                                val positions = JsonObject()
                                for (id in common) {
                                    val (oldTop, oldHeight) = before.getValue(id)
                                    val (newTop, newHeight) = after.getValue(id)
                                    assertEquals("The held gesture keeps the vertical reading offset for $id", oldTop, newTop, 2f)
                                    assertEquals("The signed picture keeps the height for $id", oldHeight, newHeight)
                                    positions.add(id, JsonObject().apply {
                                        addProperty("beforeTopPx", oldTop)
                                        addProperty("afterTopPx", newTop)
                                        addProperty("heightPx", newHeight)
                                    })
                                }
                                touchReceipt.add("positions", positions)
                            }
                            SystemClock.sleep(24)
                        }
                    } catch (failure: Throwable) { primary = failure; throw failure }
                    finally {
                        cleanupAfterTest(primary, {
                            inject(android.view.MotionEvent.ACTION_UP, position)
                            touchReceipt.addProperty("touchUpNs", SystemClock.elapsedRealtimeNanos())
                        })
                    }
                    val signed = requireNotNull(accepted)
                    assertFalse(ui.onNodeWithText(signed.get("text").asString).isDisplayed())
                }
                capture("motion-cross-reading")
                click(context.getString(R.string.spaces_latest_messages))
                waitText(requireNotNull(accepted).get("text").asString)
                waitText(latest)
                val after = message.getUnclippedBoundsInRoot()
                assertEquals("The signed picture keeps the existing body height", geometryBefore.bottom - geometryBefore.top,
                    after.bottom - after.top)
                assertEquals(geometryBefore.left, after.left)
                ui.onNode(hasContentDescription("Profile picture") and hasAnyAncestor(row)).assertIsDisplayed()
                capture("motion-cross-after")
                frames.add("independentReceipt", accepted)
                frames.add("touchReceipt", touchReceipt)
                File(evidence, "motion-cross.json").writeText(frames.toString())
            }
        }
    }

    @Test fun coldExactLinkAndRestrictedLink() {
        val config = request("config")
        val prior = JsonParser.parseString(File(evidence, "notification-result.json").readText()).asJsonObject
        val observed = request("observe")
        assertNotEquals(prior.get("pid").asInt, Process.myPid())
        assertEquals(prior.get("reply").asString, observed.get("reply").asString)
        assertEquals(config.get("nativeWallet").asString, AndroidWalletStore(context).loadExisting().publicKey)
        val link = observed.get("link").asString
        fun assertExactReply() {
            waitForWholeMessage("Latest exact proof reply")
            waitText("First proof Needle")
            ui.onNodeWithText("Unrelated proof reply").assertDoesNotExist()
        }
        request("hold-destination")
        launch(link).use {
            withFailureCapture({ capture("cold-exact-failure") }) {
                val held = awaitHeldDestination()
                assertTrue(device.pressHome())
                assertTrue(device.wait(Until.gone(By.pkg(context.packageName).depth(0)), 5_000))
                assertTrue(request("release-destination").get("released").asBoolean)
                device.executeShellCommand("am start -W --activity-single-top -n ${context.packageName}/${MainActivity::class.java.name}")
                assertExactReply()
                ui.onNodeWithText(context.getString(R.string.spaces_destination_saved)).assertDoesNotExist()
                ui.onNodeWithText("Showing saved history.", substring = true).assertDoesNotExist()
                observed.addProperty("heldReadResumedAfterHome", held)
                capture("cold-exact-reply")
            }
        }
        val owner = config.get("nativeWallet").asString
        request("hold-destination")
        launch(link, owner, SaitoBackend.OWNER).use { scenario ->
            withFailureCapture({ capture("recreated-exact-failure") }) {
                observed.addProperty("heldReadBeforeRecreation", awaitHeldDestination())
                var originalActivity = 0
                scenario.onActivity { originalActivity = System.identityHashCode(it) }
                scenario.recreate()
                scenario.onActivity { assertNotEquals(originalActivity, System.identityHashCode(it)) }
                request("release-destination")
                assertExactReply()
                capture("recreated-exact-reply")
            }
        }
        request("hold-destination")
        launch(link).use {
            withFailureCapture({ capture("dismissed-exact-failure") }) {
                observed.addProperty("heldReadBeforeBack", awaitHeldDestination())
                device.executeShellCommand("input keyevent KEYCODE_BACK")
                waitText("All posts")
                request("release-destination")
                ui.revealAppNavigation()
                val switch = ui.onNodeWithContentDescription("Switch app: Red Square")
                ui.waitUntil(10_000) { switch.isDisplayed() && ui.onNodeWithText("Home").isDisplayed() }
                switch.performTouchInput { click() }
                val spaces = ui.onNode(hasText("Spaces") and hasClickAction() and hasAnyAncestor(isPopup() or isDialog()))
                ui.waitUntil(5_000) { spaces.isDisplayed() }
                spaces.performClick()
                waitText("My Spaces")
                ui.onNodeWithText("Latest exact proof reply").assertDoesNotExist()
                capture("dismissed-exact-module-return")
            }
        }
        launch(config.get("privateLink").asString).use {
            withFailureCapture({ capture("restricted-link-failure") }) {
                waitText("Access to this community is unavailable. Your saved writing is preserved.")
                ui.onNodeWithText("Needle that must stay private").assertDoesNotExist()
                ui.onNodeWithText("Restricted proof channel").assertDoesNotExist()
                capture("restricted-link")
            }
        }
        val otherWallet = SaitoWallet.fromPrivateKey("0".repeat(63) + "5").publicKey
        for ((owner, node) in listOf(otherWallet to SaitoBackend.OWNER, config.get("nativeWallet").asString to SaitoBackend.OFFICIAL)) {
            launch(observed.get("link").asString, owner, node).use {
                withFailureCapture({ capture("wrong-scope-failure") }) {
                    waitText("All posts")
                    ui.onNodeWithText("Latest exact proof reply").assertDoesNotExist()
                }
            }
        }
        save("cold-result", observed)
    }

    @Test fun talkBackReadsTheOptionBControlUnreadReplyAndComposer() {
        val config = request("config")
        prepareWallet(config)
        val observations = evidence.resolve("talkback").apply { mkdir() }
        NativeTalkBackObservation(observations).observe {
            launch(config.get("link").asString).use {
                withFailureCapture({ captureNativeScreen(observations.resolve("route-failure.png")) }) {
                    waitText("Separate proof conversation")
                    val switcher = "Switch Space or channel"
                    assertTarget(hasContentDescription(switcher) and hasClickAction())
                    waitForInitialAppFocus()
                    focusAndHear("option-b", switcher, observations)
                    assertTrue(actionNode(switcher).performAction(AccessibilityNodeInfo.ACTION_CLICK))
                    waitText("Your communities")
                    device.pressBack()
                    ui.waitUntil(12_000) { !ui.onNodeWithText("Your communities").isDisplayed() }

                    click("Activity")
                    assertEquals(2, request("initial").get("delivered").asInt)
                    request("latest")
                    val group = hasText("and 1 more replied to your message", substring = true) and hasClickAction()
                    ui.waitUntil(25_000) { ui.onNode(group).isDisplayed() }
                    assertTarget(group)
                    // Let TalkBack finish restoring focus to the Activity tab before moving to the card.
                    waitForInitialAppFocus()
                    val summary = "and 1 more replied to your message"
                    fun findGroup(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                        if (node.isVisibleToUser && node.text?.contains(summary) == true) {
                            return generateSequence(node) { it.parent }.firstOrNull { it.isVisibleToUser && it.isClickable }
                        }
                        return (0 until node.childCount).firstNotNullOfOrNull { node.getChild(it)?.let(::findGroup) }
                    }
                    val target = requireNotNull(appRoots(automation).firstNotNullOfOrNull(::findGroup))
                    target.performAction(AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS)
                    device.executeShellCommand("logcat -c")
                    assertTrue(target.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS))
                    captureFocusedSpeech("unread-reply-group", summary, observations, target, completionTimeoutMillis = 25_000)
                    waitFor(10_000) { completedFragments(device, "Unread").isNotEmpty() }
                    observations.resolve("unread-state-speech.txt").writeText(speechLog(device))
                    assertTrue(target.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                    waitForWholeMessage("Latest exact proof reply")
                    waitText("First proof Needle")
                    val field = "Reply in this thread"
                    assertTarget(hasText(field) and hasSetTextAction())
                    focusAndHear("thread-composer", field, observations, textLabel = true)
                }
            }
        }
    }

    @Test fun captureOptionBAndTheComposerInAnActualViewport() {
        val viewportId = stringArgument("spacesVisualId")
        require(viewportId.matches(Regex("V(0[1-9]|1[0-4])")))
        val expectedFont = stringArgument("spacesVisualFont").toFloat()
        val expectedLandscape = stringArgument("spacesVisualOrientation") == "landscape"
        val expectedDark = stringArgument("spacesVisualTheme") == "dark"
        val useKeyboard = stringArgument("spacesVisualIme") == "open"
        val observations = evidence.resolve(viewportId).apply { mkdir() }
        val config = request("config")
        prepareWallet(config)
        val previewManifest = if (viewportId in setOf("V01", "V02", "V03"))
            "http://127.0.0.1:${argument("spacesControlPort")}/latest.json" else null
        launch(config.get("link").asString, previewManifest = previewManifest).use { activity ->
            withFailureCapture({ captureNativeScreen(observations.resolve("failure.png")) }) {
                val checked = JsonObject()
                val orientation = if (expectedLandscape) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
                ui.waitUntil(8_000) {
                    var matches = false
                    activity.onActivity { matches = it.resources.configuration.orientation == orientation }
                    matches
                }
                activity.onActivity { native ->
                    val actual = native.resources.configuration
                    assertEquals(expectedFont, actual.fontScale, 0.01f)
                    assertEquals(320, actual.densityDpi)
                    assertEquals(orientation, actual.orientation)
                    assertEquals(expectedDark, actual.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
                    checked.addProperty("widthDp", actual.screenWidthDp)
                    checked.addProperty("heightDp", actual.screenHeightDp)
                    checked.addProperty("fontScale", actual.fontScale)
                    checked.addProperty("landscape", expectedLandscape)
                    checked.addProperty("night", expectedDark)
                }
                fun observeInsets(expectedIme: Boolean, stage: String) {
                    ui.waitUntil(10_000) {
                        var matches = false
                        activity.onActivity { native ->
                            val insets = ViewCompat.getRootWindowInsets(native.window.decorView) ?: return@onActivity
                            matches = insets.isVisible(WindowInsetsCompat.Type.ime()) == expectedIme
                            if (matches) for ((label, type) in listOf("ime" to WindowInsetsCompat.Type.ime(),
                                "navigation" to WindowInsetsCompat.Type.navigationBars(), "status" to WindowInsetsCompat.Type.statusBars())) {
                                val bounds = insets.getInsets(type)
                                checked.add("$stage-$label", JsonObject().apply {
                                    addProperty("left", bounds.left); addProperty("top", bounds.top)
                                    addProperty("right", bounds.right); addProperty("bottom", bounds.bottom)
                                })
                            }
                        }
                        matches
                    }
                }
                observeInsets(false, "initial")
                val switcher = hasContentDescription("Switch Space or channel") and hasClickAction()
                val button = ui.onNode(switcher)
                val acceptedMessage = "Separate proof conversation"
                val wholeMessage = wholeMessageInViewport(acceptedMessage)
                try {
                    ui.waitUntil(25_000) {
                        button.isDisplayed() && button.fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription) == "General" &&
                            wholeMessage()
                    }
                } catch (failure: androidx.compose.ui.test.ComposeTimeoutException) {
                    val body = ui.onNodeWithText(acceptedMessage)
                    val viewport = ui.onNode(hasScrollToIndexAction() and hasAnyDescendant(hasText(acceptedMessage)))
                    cleanupAfterTest(failure, {
                        observations.resolve("reading-bounds.txt").writeText(listOf(button, body, viewport).joinToString("\n") { node ->
                            runCatching { "displayed=${node.isDisplayed()} bounds=${node.getUnclippedBoundsInRoot()}" }
                                .getOrElse { it.message.orEmpty() }
                        })
                    })
                    throw failure
                }
                assertTarget(switcher)
                assertTarget(hasText("Back to your communities") and hasClickAction() and
                    !hasAnyAncestor(hasScrollToNodeAction()))
                assertTarget(hasText("Community information") and hasClickAction())
                assertTarget(hasText("My Spaces") and hasClickAction())
                if (previewManifest != null) {
                    checkCompactBetaUpdate()
                    checked.addProperty("compactBetaReviewPage", PUBLIC_BETA_REVIEW_PAGE)
                    if (viewportId == "V01") {
                        val switchApps = context.getString(R.string.switch_app, context.getString(R.string.spaces_title))
                        val bounds = ui.onNodeWithContentDescription(switchApps).getUnclippedBoundsInRoot()
                        val height = bounds.bottom - bounds.top
                        assertTrue("The narrow module selector fits a single line: $height", height <= 64.dp)
                    }
                }
                if (viewportId == "V01" || expectedLandscape &&
                    checked.get("heightDp").asInt <= nl.davidengelen.redsquare.spaces.SHORT_SPACES_WINDOW_DP) {
                    val details = hasText(context.getString(R.string.connection_details)) and hasClickAction()
                    val message = ui.onNodeWithText(acceptedMessage)
                    val readingBounds = message.getUnclippedBoundsInRoot()
                    assertTarget(details)
                    ui.onNode(details).performTouchInput { click() }
                    val dialog = ui.onNode(hasText(context.getString(R.string.connection_details)) and hasAnyAncestor(isDialog()))
                    ui.waitUntil(8_000) { dialog.isDisplayed() }
                    ui.onNode(hasText(context.getString(R.string.done)) and hasClickAction() and hasAnyAncestor(isDialog()))
                        .performTouchInput { click() }
                    ui.waitUntil(8_000) { !dialog.isDisplayed() && wholeMessage() }
                    assertEquals(readingBounds, message.getUnclippedBoundsInRoot())
                    checked.addProperty("returnedFromConnectionDetails", true)
                }
                val stableBounds = button.getUnclippedBoundsInRoot()
                val switcherDescription = By.desc("Switch Space or channel")
                // Advance Compose's test clock while the native dialog relinquishes its window.
                ui.waitUntil(8_000) { device.hasObject(switcherDescription) && device.hasObject(By.text(acceptedMessage)) }
                captureNativeScreen(observations.resolve("channel.png"))
                device.dumpWindowHierarchy(observations.resolve("channel.xml"))
                checked.addProperty("visibleChannelMessage", acceptedMessage)
                val readingBounds = ui.onNodeWithText(acceptedMessage).getUnclippedBoundsInRoot()
                requireNotNull(device.findObject(switcherDescription)).click()
                waitText("Your communities")
                val drawerClose = hasText(context.getString(R.string.spaces_navigation_close)) and hasClickAction()
                val drawerPanel = ui.onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle,
                    context.getString(R.string.spaces_navigation_panel)), useUnmergedTree = true)
                val openPanel = drawerPanel.getUnclippedBoundsInRoot()
                assertTarget(drawerClose)
                captureNativeScreen(observations.resolve("drawer.png"))
                observeSystemDrawerBack(activity, observations) {
                    !ui.onNodeWithText("Your communities").isDisplayed() && button.isDisplayed() && wholeMessage()
                }
                assertEquals(stableBounds, button.getUnclippedBoundsInRoot())
                assertEquals(readingBounds, ui.onNodeWithText(acceptedMessage).getUnclippedBoundsInRoot())
                if (viewportId == "V04" || viewportId == "V05") {
                    ui.mainClock.autoAdvance = false
                    try {
                        button.performTouchInput { click() }
                        var entering = false
                        for (frame in 1..12) {
                            ui.mainClock.advanceTimeByFrame()
                            val bounds = drawerPanel.getUnclippedBoundsInRoot()
                            if (bounds.right > 8.dp && bounds.left < openPanel.left - 8.dp) {
                                entering = true
                                checked.addProperty("drawerEnteringVisibleRightDp", bounds.right.value)
                                break
                            }
                        }
                        assertTrue("The rendered drawer must enter only partway before Back", entering)
                        captureEnteringDrawer(observations)
                        instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                    } finally { ui.mainClock.autoAdvance = true }
                    ui.waitUntil(12_000) {
                        !ui.onNodeWithText("Your communities").isDisplayed() && button.isDisplayed()
                    }
                    assertEquals(stableBounds, button.getUnclippedBoundsInRoot())
                    checked.addProperty("interruptedDrawerOpening", true)

                    val middle = device.displayHeight / 2
                    assertTrue(device.swipe(device.displayWidth / 8, middle, device.displayWidth * 7 / 8, middle, 35))
                    waitText("Your communities")
                    captureNativeScreen(observations.resolve("drawer-opened-by-swipe.png"))
                    ui.onNode(drawerClose).performTouchInput { click() }
                    ui.waitUntil(12_000) {
                        !ui.onNodeWithText("Your communities").isDisplayed() && button.isDisplayed()
                    }
                    assertEquals(stableBounds, button.getUnclippedBoundsInRoot())
                    checked.addProperty("drawerSwipe", true)
                }
                val composer = ui.onNode(hasSetTextAction())
                composer.assertIsDisplayed()
                if (useKeyboard) {
                    composer.performTouchInput { click() }
                    observeInsets(true, "keyboard")
                    val draft = "Viewport $viewportId draft"
                    assertEquals("", composer.fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
                    composer.performTextInput(draft)
                    composer.assertIsDisplayed().assertHeightIsAtLeast(48.dp).assertTextContains(draft)
                    ui.waitUntil(5_000) { savedViewportDraft(config) == draft }
                    assertTarget(hasSetTextAction())
                    captureNativeScreen(observations.resolve("composer-ime.png"))
                    composer.performTextClearance()
                    ui.waitUntil(5_000) { savedViewportDraft(config).isEmpty() }
                    checked.addProperty("storedDraftCleared", true)
                    Espresso.closeSoftKeyboard()
                    observeInsets(false, "dismissed")
                    ui.waitUntil(12_000) { button.isDisplayed() }
                    assertEquals(stableBounds, button.getUnclippedBoundsInRoot())
                }
                observations.resolve("native-configuration.json").writeText(checked.toString())
            }
        }
        if (viewportId == "V01" || viewportId == "V02") proveLatestReadingInCompactConversation(observations)
    }

    private fun proveLatestReadingInCompactConversation(observations: File) {
        val configured = request("compact-reading")
        launch(configured.get("link").asString).use {
            withFailureCapture({ captureNativeScreen(observations.resolve("compact-reading-failure.png")) }) {
                waitForWholeMessage("An initial compact message")
                val latest = request("compact-reading-latest")
                val message = latest.get("text").asString
                waitForWholeMessage(message)
                captureNativeScreen(observations.resolve("compact-reading-arrival.png"))

                val history = ui.onNode(hasScrollToIndexAction() and hasAnyDescendant(hasText(message)))
                history.performTouchInput { swipeDown(durationMillis = 350) }
                val latestMessages = ui.onNode(hasText(context.getString(R.string.spaces_latest_messages)) and hasClickAction())
                ui.waitUntil(8_000) { latestMessages.isDisplayed() }
                latestMessages.performTouchInput { click() }
                waitForWholeMessage(message)
                captureNativeScreen(observations.resolve("compact-reading-return.png"))
                latest.addProperty("returnedToWholeBody", true)
                observations.resolve("compact-reading.json").writeText(latest.toString())
            }
        }
    }

    private fun assertTarget(control: SemanticsMatcher): Rect {
        val bounds = ui.onNode(control).fetchSemanticsNode().touchBoundsInRoot
        val minimum = context.resources.displayMetrics.density * 48f
        assertTrue("Touch target must be at least 48dp in both directions: $bounds",
            bounds.width + .5f >= minimum && bounds.height + .5f >= minimum)
        return bounds
    }

    private fun checkCompactBetaUpdate() {
        val update = hasText(context.getString(R.string.preview_update_available)) and hasClickAction()
        ui.waitUntil(10_000) { ui.onNode(update).isDisplayed() }
        assertTarget(update)
        assertTarget(hasText(context.getString(R.string.connection_details)) and hasClickAction())
        assertTarget(hasContentDescription(context.getString(R.string.account)) and hasClickAction())
        val switchApps = context.getString(R.string.switch_app, context.getString(R.string.spaces_title))
        assertTarget(hasContentDescription(switchApps) and hasClickAction())
        Intents.init()
        try {
            Intents.intending(hasAction(Intent.ACTION_VIEW)).respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))
            ui.onNode(update).performTouchInput { click() }
            ui.waitUntil(10_000) { Intents.getIntents().any { it.action == Intent.ACTION_VIEW } }
            val opened = Intents.getIntents().filter { it.action == Intent.ACTION_VIEW }
            assertEquals(1, opened.size)
            assertEquals(PUBLIC_BETA_REVIEW_PAGE, opened.single().dataString)
        } finally { Intents.release() }
    }

    private fun savedViewportDraft(config: JsonObject): String = readSavedSpaces(config.get("service").asString) {
        it.draft(config.get("space").asString, config.get("channel").asString)
    }

    private fun <T> readSavedSpaces(service: String, read: (SpaceClient) -> T): T {
        val wallet = AndroidWalletStore(context).loadExisting()
        val peer = "ws://127.0.0.1:${argument("spacesPeerPort")}/wsopen"
        return AndroidSpaceClientStore(context, wallet.publicKey, "${SaitoBackend.OWNER}:$peer", service).use { store ->
            check(store.hasStorage())
            read(SpaceClient(wallet, SaitoBackend.OWNER.webUrl, service, store, Clock.systemUTC()) {
                error("Saved Spaces evidence uses only this device's store")
            })
        }
    }

    private fun captureEnteringDrawer(observations: File) {
        val closed = requireNotNull(BitmapFactory.decodeFile(observations.resolve("channel.png").path))
        val open = requireNotNull(BitmapFactory.decodeFile(observations.resolve("drawer.png").path))
        try {
            // This column lies inside the first visible part of the panel and outside its row text.
            val x = 4
            val samples = (2..4).map { closed.height * it / 6 }
                .filter { y -> closed.getPixel(x, y) != open.getPixel(x, y) }
            assertTrue("Open and closed drawer captures must contain distinct pixels", samples.isNotEmpty())
            ui.waitUntil(3_000) {
                val frame = instrumentation.uiAutomation.takeScreenshot() ?: return@waitUntil false
                try {
                    val drawn = samples.any { y -> frame.getPixel(x, y) == open.getPixel(x, y) }
                    if (drawn) observations.resolve("drawer-interrupted-before-back.png").outputStream().use {
                        check(frame.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                    drawn
                } finally { frame.recycle() }
            }
        } finally { closed.recycle(); open.recycle() }
    }

    private fun observeSystemDrawerBack(activity: ActivityScenario<MainActivity>, observations: File, closed: () -> Boolean) {
        val events = StringBuilder()
        var callback: Window.Callback? = null
        var originalActivity: MainActivity? = null
        fun currentWindowIsFocused(): Boolean {
            var focused = false
            activity.onActivity { native ->
                check(originalActivity == null || originalActivity === native)
                originalActivity = native
                focused = native.hasWindowFocus()
            }
            return focused
        }
        if (!currentWindowIsFocused()) {
            val windows = device.executeShellCommand("dumpsys window")
            events.appendLine(windows.lineSequence().filter { "mCurrentFocus" in it || "mFocusedApp" in it }.joinToString("\n"))
            events.appendLine(device.executeShellCommand("am start -W --activity-single-top " +
                "-n ${context.packageName}/${MainActivity::class.java.name}"))
            // Sending a real key requires the original Activity to own focus.
            // Viewport configuration changes can leave the emulator's system window focused.
        }
        activity.onActivity { native ->
            events.appendLine("focus=${native.hasWindowFocus()} enabled=${native.onBackPressedDispatcher.hasEnabledCallbacks()}")
            val original = native.window.callback
            callback = original
            native.window.callback = object : Window.Callback by original {
                override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                    val handled = original.dispatchKeyEvent(event)
                    if (event.keyCode == KeyEvent.KEYCODE_BACK) events.appendLine("back action=${event.action} handled=$handled")
                    return handled
                }
            }
        }
        var failure: Throwable? = null
        try {
            ui.waitUntil(8_000) { currentWindowIsFocused() }
            Espresso.pressBack()
            ui.waitUntil(12_000, closed)
        } catch (problem: Throwable) {
            failure = problem
            withFailureCapture({
                captureNativeScreen(observations.resolve("before-dispatcher-diagnostic.png"))
                activity.onActivity { it.onBackPressedDispatcher.onBackPressed() }
                ui.waitForIdle()
                events.appendLine("closedAfterDispatcher=${closed()}")
                captureNativeScreen(observations.resolve("after-dispatcher-diagnostic.png"))
            }) { throw problem }
        } finally {
            cleanupAfterTest(failure,
                { activity.onActivity { native -> callback?.let { native.window.callback = it } } },
                { observations.resolve("native-back-dispatch.txt").writeText(events.toString()) })
        }
    }

    private fun prepareWallet(config: JsonObject) {
        val wallet = SaitoWallet.fromPrivateKey("0".repeat(63) + "4")
        assertEquals(config.get("nativeWallet").asString, wallet.publicKey)
        val store = AndroidWalletStore(context)
        val previous = store.loadOrCreate()
        if (previous.publicKey != wallet.publicKey) store.replace(previous, wallet)
        AndroidBackendStore(context).save(SaitoBackend.OWNER)
    }

    private fun save(name: String, observed: JsonObject) {
        File(evidence, "$name.json").writeText(JsonObject().apply {
            addProperty("pid", Process.myPid())
            addProperty("reply", observed.get("reply").asString)
            addProperty("root", observed.get("root").asString)
            addProperty("privateDenied", observed.get("privateDenied").asBoolean)
            for (field in listOf("heldSearchReadBeforeRecreation", "heldActivityReadBeforeRecreation", "heldReadResumedAfterHome", "heldReadBeforeRecreation", "heldReadBeforeBack",
                "heldWarmReadBeforeRecreation", "heldWarmReadBeforeBack", "heldRestoredWarmReadBeforeBack", "discardedWarmReadAfterBack",
                "heldWarmReadBeforeChannelReturn"))
                observed.get(field)?.let { add(field, it) }
        }.toString())
    }

    private fun awaitHeldDestination(): String {
        var held: String? = null
        var failure: Throwable? = null
        try {
            ui.waitUntil(10_000) {
                held = request("held-destination").get("id")?.takeUnless { it.isJsonNull }?.asString
                held != null && ui.onNodeWithText(context.getString(R.string.spaces_destination_opening)).isDisplayed()
            }
        } catch (problem: Throwable) {
            failure = problem
            throw problem
        } finally {
            cleanupAfterTest(failure, { File(evidence, "held-destination-observations.txt").appendText("held=$held\n") })
        }
        return requireNotNull(held)
    }

    private fun openWarmLink(link: String) {
        check(link.matches(Regex("saito://spaces/target#[A-Za-z0-9_-]+")))
        // UiAutomation dispatches arguments directly. Quotation marks would
        // become part of the URI instead of escaping the checked Base64 token.
        val delivery = device.executeShellCommand("am start -W --activity-single-top -a android.intent.action.VIEW -d $link " +
            "-n ${context.packageName}/${MainActivity::class.java.name}")
        File(evidence, "warm-activity-delivery.txt").appendText(delivery + "\n")
        assertTrue("Android should deliver the shared link to the running Activity: $delivery",
            delivery.contains("delivered to currently running top-most instance"))
    }

    private fun launch(link: String, owner: String? = null, backend: SaitoBackend? = null,
        previewManifest: String? = null): ActivityScenario<MainActivity> {
        val peer = "ws://127.0.0.1:${argument("spacesPeerPort")}/wsopen"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link)).setPackage(context.packageName)
            .putExtra("feedPeerUrl", peer).putExtra("feedOfficialPeerUrl", peer)
            .putExtra("balanceApiUrl", "http://127.0.0.1:1/balance/")
        if (previewManifest != null) intent.putExtra("reviewManifestUrl", previewManifest)
        if (owner != null && backend != null) {
            intent.putExtra("spacesNotificationOwner", owner)
            intent.putExtra("spacesNotificationBackend", backend.id)
        }
        return ActivityScenario.launch(intent)
    }

    private fun click(label: String, popup: Boolean = false) {
        val enabled = hasText(label) and hasClickAction() and isEnabled()
        val target = ui.onNode(if (popup) enabled and hasAnyAncestor(isPopup()) else enabled)
        ui.waitUntil(12_000) {
            target.isDisplayed() || runCatching { target.performScrollTo().isDisplayed() }.getOrDefault(false)
        }
        target.performClick()
    }

    private fun waitForWholeMessage(label: String, fromSystemWindow: Boolean = false) {
        val wholeMessage = wholeMessageInViewport(label)
        ui.waitUntil(25_000) {
            try {
                wholeMessage()
            } catch (failure: IllegalStateException) {
                // SystemUI can release focus before the activity registers its resumed Compose root.
                if (!fromSystemWindow || failure.message?.startsWith("No compose hierarchies found in the app.") != true)
                    throw failure
                false
            }
        }
    }

    private fun wholeMessageInViewport(label: String): () -> Boolean {
        val messageText = hasText(label)
        val body = ui.onNode(messageText)
        val list = ui.onNode(hasScrollToIndexAction() and hasAnyDescendant(messageText))
        return {
            if (!body.isDisplayed() || !list.isDisplayed()) false else {
                val message = body.getUnclippedBoundsInRoot()
                val viewport = list.getUnclippedBoundsInRoot()
                message.top >= viewport.top - 1.dp && message.bottom <= viewport.bottom + 1.dp
            }
        }
    }

    private fun waitText(label: String) = ui.waitUntil(25_000) {
        val node = ui.onNodeWithText(label)
        node.isDisplayed() || runCatching { node.performScrollTo().isDisplayed() }.getOrDefault(false)
    }

    private fun request(path: String): JsonObject {
        val connection = URL("http://127.0.0.1:${argument("spacesControlPort")}/catch-up-$path")
            .openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 5_000
            connection.readTimeout = 8_000
            connection.outputStream.use { it.write("{}".toByteArray()) }
            check(connection.responseCode == 200) { "Owned catch-up fixture $path returned HTTP ${connection.responseCode}" }
            return connection.inputStream.use { JsonParser.parseReader(it.reader()).asJsonObject }
        } finally { connection.disconnect() }
    }

    private fun stringArgument(name: String) = requireNotNull(InstrumentationRegistry.getArguments().getString(name))

    private fun argument(name: String) = stringArgument(name).toInt()
        .also { require(it in 1024..65535) }

    private fun capture(name: String) = captureNativeScreen(File(evidence, "$name.png"))
}
