package nl.davidengelen.redsquare

import android.content.Intent
import android.content.ContentValues
import android.app.Activity
import android.app.Instrumentation
import android.provider.MediaStore
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import org.hamcrest.CoreMatchers.anyOf
import com.google.gson.JsonParser
import nl.davidengelen.redsquare.saito.AndroidBackendStore
import nl.davidengelen.redsquare.saito.SaitoBackend
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File

class ImagePreviewTest {
    @get:Rule val ui = createEmptyComposeRule()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    @Before fun prepare() {
        check(context.packageName == "nl.davidengelen.redsquare.dev")
        check(android.os.Build.HARDWARE in listOf("ranchu", "goldfish"))
        AndroidBackendStore(context).save(SaitoBackend.OWNER)
        context.noBackupFilesDir.listFiles()?.filter { it.name.startsWith("postdraft.") }
            ?.forEach { check(it.delete()) }
    }

    @Test fun selectedImageAndTextSurviveSavingAndRecreationWithoutPublishing() {
        val fixture = instrumentation.context.assets.open("native-images-reference.json").bufferedReader()
            .use { JsonParser.parseReader(it).asJsonObject }
        val source = fixture.getAsJsonObject("images").get("red").asString
        val uri = requireNotNull(context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "redsquare-image-draft-reference.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        }))
        try {
            context.contentResolver.openOutputStream(uri)!!.use { output ->
                output.write(android.util.Base64.decode(source.substringAfter(','), android.util.Base64.NO_WRAP))
            }
            Intents.init()
            try {
                Intents.intending(anyOf(hasAction(Intent.ACTION_OPEN_DOCUMENT), hasAction(Intent.ACTION_GET_CONTENT),
                    hasAction("android.provider.action.PICK_IMAGES"), hasAction("androidx.activity.result.contract.action.PICK_IMAGES"),
                    hasAction("com.google.android.gms.provider.action.PICK_IMAGES")))
                    .respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, Intent().setData(uri)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)))
                val peer = ControlledFeedPeer("[${fixture.getAsJsonObject("ordinary")}]")
                peer.start().use { server ->
                    ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)
                        .putExtra("feedPeerUrl", "ws://127.0.0.1:${server.port}/wsopen")).use { scenario ->
                        try {
                            ui.waitUntil(20_000) { peer.requests.get() > 0 &&
                                ui.refreshableContentReady() }
                            ui.onNodeWithText("New post").performClick()
                            ui.waitUntil(10_000) { ui.onAllNodes(hasSetTextAction() and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
                            ui.onNode(hasSetTextAction()).performTextReplacement("Saved image draft")
                            ui.clickImagePicker()
                            ui.waitUntil(15_000) { ui.onAllNodesWithContentDescription("Image 1 of 1").fetchSemanticsNodes().isNotEmpty() }
                            ui.onNodeWithContentDescription("Image 1 of 1").performScrollTo().assertIsDisplayed()
                            ui.onNodeWithText("Save draft").performClick()
                            ui.waitUntil(10_000) { ui.onAllNodes(hasText("New post") and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
                            scenario.recreate()
                            ui.waitUntil(10_000) { ui.onAllNodes(hasText("New post") and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
                            ui.onNode(hasText("New post") and hasClickAction()).assertIsDisplayed().performClick()
                            ui.waitUntil(15_000) { ui.onAllNodesWithContentDescription("Image 1 of 1").fetchSemanticsNodes().isNotEmpty() }
                            ui.onNode(hasSetTextAction()).assert(hasText("Saved image draft"))
                            val bitmap = ui.onNodeWithContentDescription("Image 1 of 1").performScrollTo().assertIsDisplayed().captureToImage().asAndroidBitmap()
                            val pixel = bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
                            assertTrue(kotlin.math.abs(android.graphics.Color.red(pixel) - 220) <= 5)
                            assertTrue(kotlin.math.abs(android.graphics.Color.green(pixel) - 30) <= 5)
                            assertTrue(kotlin.math.abs(android.graphics.Color.blue(pixel) - 40) <= 5)
                            assertTrue(peer.transactions.isEmpty())
                            peer.assertHealthy()
                            capture("images-evidence/saved-draft.png")
                        } catch (failure: Throwable) {
                            capture("images-evidence/draft-failure.png")
                            throw failure
                        }
                    }
                }
            } finally { Intents.release() }
        } finally { context.contentResolver.delete(uri, null, null) }
    }

    @Test fun signedImagesDisplayInTheirOriginalOrderAndOpenAnImageViewer() {
        val fixture = instrumentation.context.assets.open("native-images-reference.json").bufferedReader()
            .use { JsonParser.parseReader(it).asJsonObject }
        val original = fixture.getAsJsonObject("ordinary")
        val peer = ControlledFeedPeer("[$original]")
        peer.start().use { server ->
            ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)
                .putExtra("feedPeerUrl", "ws://127.0.0.1:${server.port}/wsopen")).use {
                try {
                    ui.waitUntil(20_000) { peer.requests.get() > 0 &&
                        ui.refreshableContentReady() }
                    ui.onNode(hasVerticalScrollAction()).performScrollToNode(hasText("Signed image reference"))
                    ui.onNodeWithText("Signed image reference").assertIsDisplayed()
                    for ((index, expected) in listOf(0xffdc1e28.toInt(), 0xff143cdc.toInt()).withIndex()) {
                        val label = "Image ${index + 1} of 2"
                        ui.waitUntil(15_000) { ui.onAllNodes(hasContentDescription(label)).fetchSemanticsNodes().isNotEmpty() }
                        ui.onNode(hasVerticalScrollAction()).performScrollToNode(hasContentDescription(label))
                        val bitmap = ui.onNodeWithContentDescription(label).assertIsDisplayed().captureToImage().asAndroidBitmap()
                        assertEquals(expected, bitmap.getPixel(bitmap.width / 2, bitmap.height / 2))
                    }
                    ui.onNode(hasVerticalScrollAction()).performScrollToNode(hasContentDescription("Image 1 of 2"))
                    ui.onNodeWithContentDescription("Image 1 of 2").performClick()
                    ui.waitUntil(15_000) { ui.onAllNodesWithText("Close image").fetchSemanticsNodes().isNotEmpty() }
                    ui.onNodeWithText("Image 1 of 2").assertIsDisplayed()
                    capture("images-evidence/image-viewer.png")
                    ui.onNodeWithText("Close image").performClick()
                    ui.onNodeWithText("Signed image reference").assertExists()
                    assertTrue(peer.transactions.isEmpty())
                    peer.assertHealthy()
                } catch (failure: Throwable) {
                    capture("images-evidence/display-failure.png")
                    throw failure
                }
            }
        }
    }

    @Test fun systemImagePickerReturnsAnOwnedSyntheticImageToTheDraft() {
        instrumentation.runOnMainSync {
            val picker = nl.davidengelen.redsquare.feed.PostImagePickerState(androidx.lifecycle.SavedStateHandle())
            picker.launch("original-draft") {}
            picker.receive(listOf(android.net.Uri.parse("content://owned-fixture/image")))
            val returned = requireNotNull(picker.selection)
            assertFalse(picker.consume("another-draft", returned))
            assertSame(returned, picker.selection)
            assertTrue(picker.consume("original-draft", returned))
            assertNull(picker.selection)
        }
        val fixture = instrumentation.context.assets.open("native-images-reference.json").bufferedReader()
            .use { JsonParser.parseReader(it).asJsonObject }
        val name = "redsquare-system-picker-reference.png"
        val uri = requireNotNull(context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.WIDTH, 12)
            put(MediaStore.Images.Media.HEIGHT, 8)
            put(MediaStore.Images.Media.DATE_TAKEN, 1_700_000_080_000L)
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }))
        withImageFixtureCleanup({
            val device = androidx.test.uiautomator.UiDevice.getInstance(instrumentation)
            val cleanup = listOf<() -> Unit>(
                { cleanupSyntheticImages(context.contentResolver, listOf(uri)) },
                { if (device.currentPackageName in listOf("com.android.documentsui", "com.google.android.providers.media.module",
                        "com.android.providers.media.module", "com.google.android.photopicker")) device.pressBack() },
                { device.setOrientationNatural() },
                { device.unfreezeRotation() },
            )
            var failure: Throwable? = null
            cleanup.forEach { action ->
                try { action() }
                catch (problem: Throwable) {
                    val previous = failure
                    if (previous == null) failure = problem else previous.addSuppressed(problem)
                }
            }
            failure?.let { throw it }
        }) {
            context.contentResolver.openOutputStream(uri)!!.use { output ->
                output.write(android.util.Base64.decode(fixture.getAsJsonObject("images").get("green").asString.substringAfter(','), android.util.Base64.NO_WRAP))
            }
            context.contentResolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
            val peer = ControlledFeedPeer("[${fixture.getAsJsonObject("ordinary")}]")
            peer.start().use { server ->
                ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)
                    .putExtra("feedPeerUrl", "ws://127.0.0.1:${server.port}/wsopen")).use { scenario ->
                    try {
                        var originalActivity = 0
                        scenario.onActivity { originalActivity = System.identityHashCode(it) }
                        ui.waitUntil(20_000) { peer.requests.get() > 0 &&
                            ui.refreshableContentReady() }
                        ui.onNodeWithText("New post").performClick()
                        ui.waitUntil(10_000) { ui.onAllNodes(hasText("Add images") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
                        ui.onNode(hasSetTextAction()).performTextReplacement("Keep picker selection across rotation")
                        ui.clickImagePicker()
                        val device = androidx.test.uiautomator.UiDevice.getInstance(instrumentation)
                        ui.waitUntil(15_000) { device.currentPackageName in listOf("com.android.documentsui",
                            "com.google.android.photopicker", "com.google.android.providers.media.module", "com.android.providers.media.module") }
                        val externalPackage = requireNotNull(device.currentPackageName)
                        // Rotate the actual external window. The stopped composer must recreate
                        // and still receive its owned result, rather than launching a second picker.
                        device.setOrientationLeft()
                        if (android.os.Build.VERSION.SDK_INT < 33) {
                            requireNotNull(device.wait(androidx.test.uiautomator.Until.findObject(androidx.test.uiautomator.By.desc("Show roots")), 10_000)).click()
                            device.waitForIdle(1_000)
                            device.dumpWindowHierarchy(File(context.cacheDir, "images-evidence/system-picker-drawer.xml").apply { parentFile?.mkdirs() })
                            val title = androidx.test.uiautomator.By.text(ImageTestDocumentsProvider.TITLE)
                            val drawerTitle = androidx.test.uiautomator.By.text(ImageTestDocumentsProvider.TITLE)
                                .hasAncestor(androidx.test.uiautomator.By.res("com.android.documentsui", "roots_list"))
                            val selectedRoot = androidx.test.uiautomator.By.res("com.android.documentsui", "toolbar")
                                .hasDescendant(title)
                            val deadline = android.os.SystemClock.uptimeMillis() + 10_000
                            while (!device.hasObject(selectedRoot) && android.os.SystemClock.uptimeMillis() < deadline) {
                                try { device.findObject(drawerTitle)?.click() }
                                catch (_: androidx.test.uiautomator.StaleObjectException) { /* Reacquire after transition. */ }
                                device.wait(androidx.test.uiautomator.Until.hasObject(selectedRoot), 1_000)
                            }
                            assertTrue(device.wait(androidx.test.uiautomator.Until.hasObject(androidx.test.uiautomator.By.res("com.android.documentsui", "toolbar")
                                .hasDescendant(androidx.test.uiautomator.By.text(ImageTestDocumentsProvider.TITLE))), 10_000))
                        }
                        val selector = if (android.os.Build.VERSION.SDK_INT < 33) androidx.test.uiautomator.By.descStartsWith("$name,")
                            else androidx.test.uiautomator.By.descStartsWith("Photo taken on ")
                        // The Google picker's first-use notice fills its landscape grid.
                        // Dismiss only that external package's observed control before selection.
                        val imageDeadline = android.os.SystemClock.uptimeMillis() + 15_000
                        var file: androidx.test.uiautomator.UiObject2? = null
                        while (file == null && android.os.SystemClock.uptimeMillis() < imageDeadline) {
                            if (android.os.Build.VERSION.SDK_INT >= 33) {
                                try {
                                    device.findObject(androidx.test.uiautomator.By.text("Dismiss").pkg(externalPackage))?.click()
                                } catch (_: androidx.test.uiautomator.StaleObjectException) { /* Reacquire after rotation. */ }
                            }
                            file = device.wait(androidx.test.uiautomator.Until.findObject(selector),
                                minOf(1_000L, maxOf(1L, imageDeadline - android.os.SystemClock.uptimeMillis())))
                        }
                        capture("images-evidence/system-picker.png")
                        val xml = File(context.cacheDir, "images-evidence/system-picker.xml")
                        device.dumpWindowHierarchy(xml)
                        assertNotNull("Synthetic image should be visible in the system picker", file)
                        assertEquals(1, device.findObjects(selector).size)
                        val pickerPackage = file!!.applicationPackage
                        file.click()
                        capture("images-evidence/system-picker-selected.png")
                        device.dumpWindowHierarchy(File(context.cacheDir, "images-evidence/system-picker-selected.xml"))
                        val confirm = if (android.os.Build.VERSION.SDK_INT < 33) androidx.test.uiautomator.By.text("OPEN").enabled(true).pkg(pickerPackage)
                            else androidx.test.uiautomator.By.text(java.util.regex.Pattern.compile("(?:Add(?: \\(\\d+\\))?|Done)"))
                                .enabled(true).pkg(pickerPackage)
                        // Legacy document providers can finish immediately when the sole file is tapped.
                        val returnedOrConfirmed = android.os.SystemClock.uptimeMillis() + 10_000
                        fun pickerClosed() = !device.hasObject(androidx.test.uiautomator.By.pkg(pickerPackage)) &&
                            device.hasObject(androidx.test.uiautomator.By.pkg(context.packageName))
                        val dragHandle = androidx.test.uiautomator.By.desc("Drag handle").pkg(pickerPackage)
                        var expandedPicker = false
                        while (!device.hasObject(confirm) && !pickerClosed() &&
                            android.os.SystemClock.uptimeMillis() < returnedOrConfirmed) {
                            if (android.os.Build.VERSION.SDK_INT >= 33 && !expandedPicker) {
                                val bounds = try { device.findObject(dragHandle)?.visibleBounds }
                                    catch (_: androidx.test.uiautomator.StaleObjectException) { null }
                                if (bounds != null && bounds.centerY() > device.displayHeight / 5) {
                                    // The half-height Google picker can clip its confirmation after rotation.
                                    device.swipe(bounds.centerX(), bounds.centerY(), bounds.centerX(), device.displayHeight / 12, 12)
                                    expandedPicker = true
                                }
                            }
                            device.waitForIdle(250)
                        }
                        if (device.hasObject(confirm)) {
                            capture("images-evidence/system-picker-confirmation.png")
                            requireNotNull(device.findObject(confirm)).click()
                        }
                        else assertTrue("Picker should return to the app", pickerClosed())
                        ui.waitUntil(20_000) { ui.onAllNodesWithContentDescription("Image 1 of 1").fetchSemanticsNodes().isNotEmpty() &&
                            ui.onAllNodes(hasText("Remove image 1") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
                        scenario.onActivity { assertNotEquals("Composer should recreate during rotation", originalActivity, System.identityHashCode(it)) }
                        // The prepared result is durable in the recreated landscape composer.
                        // Header/layout polish is #35; inspect actual pixels back in portrait.
                        device.setOrientationNatural()
                        ui.waitUntil(20_000) {
                            if (context.resources.configuration.orientation != android.content.res.Configuration.ORIENTATION_PORTRAIT) false
                            else try {
                                ui.onAllNodes(hasSetTextAction() and isEnabled()).fetchSemanticsNodes().isNotEmpty() &&
                                    ui.onNodeWithContentDescription("Image 1 of 1").performScrollTo().isDisplayed()
                            } catch (_: AssertionError) { false }
                        }
                        val bitmap = ui.onNodeWithContentDescription("Image 1 of 1").performScrollTo().assertIsDisplayed().captureToImage().asAndroidBitmap()
                        val pixel = bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
                        assertTrue(kotlin.math.abs(android.graphics.Color.red(pixel) - 30) <= 5)
                        assertTrue(kotlin.math.abs(android.graphics.Color.green(pixel) - 190) <= 5)
                        assertTrue(kotlin.math.abs(android.graphics.Color.blue(pixel) - 70) <= 5)
                        ui.onNode(hasSetTextAction()).assertEditableTextEquals("Keep picker selection across rotation")
                        ui.onNode(hasText("Send") and isEnabled()).assertIsDisplayed()
                        assertTrue(peer.transactions.isEmpty())
                        peer.assertHealthy()
                        capture("images-evidence/system-picker-draft.png")
                    } catch (failure: Throwable) {
                        try {
                            scenario.onActivity { current ->
                                val owner = AndroidWalletStore(context).loadExisting().publicKey
                                val memory = androidx.lifecycle.ViewModelProvider(current)[
                                    "post:$owner:${SaitoBackend.OWNER.id}::quote::recovery:",
                                    nl.davidengelen.redsquare.feed.PostComposerMemory::class.java]
                                val selected = memory.imagePreparation.pending
                                val result = selected?.result
                                val picker = current.postImagePicker
                                val diagnostic = com.google.gson.JsonObject().apply {
                                    addProperty("lifecycle", current.lifecycle.currentState.name)
                                    addProperty("orientation", current.resources.configuration.orientation)
                                    addProperty("expectedTextMatches", memory.text == "Keep picker selection across rotation")
                                    addProperty("pickerAwaitingResult", picker.pickingFor.value != null)
                                    addProperty("pickerReturnedUris", picker.selection?.uris?.size ?: 0)
                                    addProperty("selectedUris", selected?.uris?.size ?: 0)
                                    addProperty("preparing", memory.imagePreparation.preparing)
                                    addProperty("failed", memory.imagePreparation.failed)
                                    addProperty("readStarted", result != null)
                                    addProperty("readActive", result?.isActive)
                                    addProperty("readCompleted", result?.isCompleted)
                                    addProperty("readCancelled", result?.isCancelled)
                                    addProperty("draftMutexLocked", memory.writes.isLocked)
                                    addProperty("retainedImages", memory.images?.size ?: 0)
                                }
                                File(context.cacheDir, "images-evidence/system-picker-failure-state.json")
                                    .apply { parentFile?.mkdirs(); writeText(diagnostic.toString()) }
                            }
                            capture("images-evidence/system-picker-failure.png")
                            androidx.test.uiautomator.UiDevice.getInstance(instrumentation)
                                .dumpWindowHierarchy(File(context.cacheDir, "images-evidence/system-picker-failure.xml"))
                        } catch (captureFailure: Throwable) { failure.addSuppressed(captureFailure) }
                        throw failure
                    }
                }
            }
        }
    }

    private fun capture(name: String) {
        val file = File(context.cacheDir, name).apply { parentFile?.mkdirs() }
        check(androidx.test.uiautomator.UiDevice.getInstance(instrumentation).takeScreenshot(file))
    }
}
