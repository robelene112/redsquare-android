package nl.davidengelen.redsquare.spaces

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.SystemClock
import android.os.Trace
import android.util.Log
import android.view.FrameMetrics
import android.view.View
import android.view.ViewTreeObserver
import android.view.Window
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.InspectorInfo
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/** Read only by the owned, opt-in profileable fixture build. */
internal object SpacesScaleMeasurement {
    private data class Input(val message: String, val emoji: String, val uptimeNanos: Long)
    private data class Reaction(val sequence: Int, val message: String, val emoji: String, val selected: Boolean,
        val input: Long, val handler: Long, val feedbackRegistered: AtomicBoolean = AtomicBoolean())
    private val sequence = AtomicInteger()
    private val input = AtomicReference<Input?>()
    private val pending = AtomicReference<Reaction?>()
    private const val tag = "SpacesScaleProof"
    private val hotRecord = Regex("""^General • Benchmark Space 001 • record (\d+)\.""")
    private const val anchorAction = "nl.davidengelen.redsquare.performance.OBSERVE_ANCHOR"
    private val visibleRows = mutableMapOf<Int, AnchorRow>()
    private var anchorProbe: AnchorProbe? = null
    private var frameCensus: FrameCensus? = null
    private var viewportNode: ViewportNode? = null
    private val watchedReply = AtomicReference<String?>()
    private val scrollObserver = object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            anchorProbe?.let { if (it.record == 0) it.scrollDisplacement += consumed.y.toDouble() }
            return Offset.Zero
        }
    }
    fun viewportModifier(list: LazyListState): Modifier = Modifier.nestedScroll(scrollObserver).then(ViewportElement(list))

    private data class ViewportElement(val list: LazyListState) : ModifierNodeElement<ViewportNode>() {
        override fun create() = ViewportNode(list)
        override fun update(node: ViewportNode) { node.list = list }
        override fun InspectorInfo.inspectableProperties() { name = "spacesProofViewport" }
    }

    private class ViewportNode(var list: LazyListState) : Modifier.Node(), DrawModifierNode {
        override fun onAttach() { viewportNode = this }
        override fun onDetach() { if (viewportNode === this) viewportNode = null }
        override fun ContentDrawScope.draw() {
            drawContent()
            anchorProbe?.viewportDrawn(list)
        }
    }

    class AnchorRow(val key: String, val record: Int) {
        var coordinates: LayoutCoordinates? = null
    }

    fun anchorRow(key: String, body: String?): AnchorRow? =
        body?.let(hotRecord::find)?.groupValues?.get(1)?.toIntOrNull()?.let { AnchorRow(key, it) }

    fun attachAnchorRow(row: AnchorRow) { visibleRows[row.record] = row }

    fun detachAnchorRow(row: AnchorRow) { if (visibleRows[row.record] === row) visibleRows.remove(row.record) }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.BAKLAVA)
    @SuppressLint("WrongConstant") // FrameMetrics exposes the token but omits it from the metric IntDef.
    private class FrameCensus(val window: Window) {
        private val thread = HandlerThread("SpacesFrameCensus").apply { start() }
        private val handler = Handler(thread.looper)
        private val rows = ArrayList<String>()
        private var dropped = 0
        private var overflow = 0
        private val listener = Window.OnFrameMetricsAvailableListener { _, metrics, skipped ->
            dropped += skipped
            if (rows.size < 16_384) {
                rows.add("${metrics.getMetric(FrameMetrics.FRAME_TIMELINE_VSYNC_ID)}," +
                    "${metrics.getMetric(FrameMetrics.INTENDED_VSYNC_TIMESTAMP)}," +
                    "${metrics.getMetric(FrameMetrics.DEADLINE)}," +
                    "${metrics.getMetric(FrameMetrics.TOTAL_DURATION)}," +
                    "${metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME)}")
            } else overflow++
        }

        init { window.addOnFrameMetricsAvailableListener(listener, handler) }

        fun stop(report: Boolean) {
            window.removeOnFrameMetricsAvailableListener(listener)
            handler.post {
                if (report) {
                    Log.i("SpacesFrameCensus", "begin ${rows.size} $dropped $overflow")
                    rows.chunked(20).forEach { Log.i("SpacesFrameCensus", "rows ${it.joinToString(";")}") }
                    Log.i("SpacesFrameCensus", "end")
                }
                thread.quitSafely()
            }
        }
    }

    fun stopFrameCensus(window: Window, report: Boolean = false) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return
        val active = frameCensus?.takeIf { it.window === window } ?: return
        frameCensus = null
        active.stop(report)
    }

    private class AnchorProbe(val trial: Int, val record: Int, private val window: Window) : ViewTreeObserver.OnPreDrawListener {
        private class DrawnGeometry(var value: String? = null, var drawingTimeMs: Long = 0)
        val view: View = window.decorView
        private var sequence = 0
        private var currentDraw: DrawnGeometry? = null
        var checkpoint = false
        var scrollDisplacement = 0.0
        private val observeRenderMetrics = record == 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA
        private val metricsListener = Window.OnFrameMetricsAvailableListener { _, metrics, dropped ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) logRenderMetrics(metrics, dropped)
        }

        fun attach() {
            view.viewTreeObserver.addOnPreDrawListener(this)
            if (observeRenderMetrics) {
                window.addOnFrameMetricsAvailableListener(metricsListener, Handler(Looper.getMainLooper()))
            }
        }

        fun detach() {
            view.viewTreeObserver.removeOnPreDrawListener(this)
            if (observeRenderMetrics) window.removeOnFrameMetricsAvailableListener(metricsListener)
        }

        @androidx.annotation.RequiresApi(Build.VERSION_CODES.BAKLAVA)
        @SuppressLint("WrongConstant") // The public API constant is valid even when omitted by the metric IntDef.
        private fun logRenderMetrics(metrics: FrameMetrics, dropped: Int) {
            val token = metrics.getMetric(FrameMetrics.FRAME_TIMELINE_VSYNC_ID)
            val intended = metrics.getMetric(FrameMetrics.INTENDED_VSYNC_TIMESTAMP)
            val vsync = metrics.getMetric(FrameMetrics.VSYNC_TIMESTAMP)
            Log.i(tag, "scroll-render-metrics $trial $token $intended $vsync $dropped")
        }

        private fun scrollGeometry(list: LazyListState): String {
            // A prefetched or retained item can keep attached coordinates from its
            // last placement after scrolling out of this frame's visible list.
            val visibleKeys = list.layoutInfo.visibleItemsInfo.mapTo(mutableSetOf()) { it.key }
            val positions = visibleRows.values.mapNotNull { row ->
                row.coordinates?.takeIf { row.key in visibleKeys && bounds(row) != null }
                    ?.let { row.record to it.positionInWindow().y }
            }.sortedBy { it.second }
            return "$scrollDisplacement " + positions.joinToString(",") { "${it.first}:${it.second}" }.ifEmpty { "missing" }
        }

        fun viewportDrawn(list: LazyListState) {
            // Lazy placement can finish within Compose's drawing pass after
            // ViewRoot's pre-draw callback. Sample the positions actually drawn.
            val draw = currentDraw ?: return
            draw.value = if (record == 0) scrollGeometry(list) else visibleRows[record]?.let(::bounds)
                ?.let { "${it.left} ${it.top} ${it.right} ${it.bottom}" } ?: "missing"
            if (observeRenderMetrics) draw.drawingTimeMs = view.drawingTime
        }

        override fun onPreDraw(): Boolean {
            val observer = view.viewTreeObserver
            if (!view.isHardwareAccelerated || !observer.isAlive || !view.isShown) return true
            val frame = ++sequence
            // A synchronous marker is nested in the Choreographer frame that
            // measured these bounds, so the host can join its exact vsync ID.
            Trace.beginSection("SpacesAnchor $trial $frame")
            try {
                val mode = if (record == 0) "scroll-frame" else "anchor-frame"
                val missing = if (record == 0) "$scrollDisplacement missing" else "missing"
                val draw = DrawnGeometry()
                currentDraw = draw
                // Never attribute the previous frame's geometry to this draw.
                viewportNode?.invalidateDraw()
                val started = SystemClock.elapsedRealtimeNanos()
                val last = checkpoint
                checkpoint = false
                observer.registerFrameCommitCallback {
                    val geometry = draw.value ?: missing
                    Log.i(tag, "$mode $trial $frame $started ${SystemClock.elapsedRealtimeNanos()} $last $geometry")
                    if (draw.drawingTimeMs > 0) Log.i(tag, "scroll-geometry-clock-ms $trial $frame ${draw.drawingTimeMs}")
                }
            } finally {
                Trace.endSection()
            }
            return true
        }

        private fun bounds(row: AnchorRow) = row.coordinates?.takeIf { it.isAttached }?.boundsInWindow()
            ?.takeUnless { it.isEmpty }
    }

    fun anchorIntent(intent: Intent, window: Window): Boolean {
        if (intent.action != anchorAction) return false
        val view = window.decorView
        when (intent.getStringExtra("operation")) {
            "arm" -> {
                val trial = intent.getIntExtra("trial", -1)
                val record = intent.getIntExtra("record", -1)
                if (trial in 0..5 && record in 1..10_000 || trial == 6 && record == 0) {
                    stopAnchorProbe(view)
                    AnchorProbe(trial, record, window).also {
                        anchorProbe = it
                        it.attach()
                    }
                    view.invalidate()
                }
            }
            "receipt" -> intent.getStringExtra("reply")?.takeIf { it.length == 128 }
                ?.let(watchedReply::set)
            "checkpoint" -> anchorProbe?.takeIf { it.view === view }?.let { it.checkpoint = true; view.invalidate() }
            "stop" -> stopAnchorProbe(view)
            "start-frame-census" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
                check(frameCensus == null)
                frameCensus = FrameCensus(window)
            }
            "stop-frame-census" -> stopFrameCensus(window, report = true)
        }
        return true
    }

    fun stopAnchorProbe(view: View) {
        val probe = anchorProbe?.takeIf { it.view === view } ?: return
        probe.detach()
        watchedReply.set(null)
        anchorProbe = null
    }

    fun expectedReply(): String? = watchedReply.get()

    fun projectedReply(id: String) {
        if (watchedReply.compareAndSet(id, null)) Log.i(tag, "reply-projected ${SystemClock.elapsedRealtimeNanos()} $id")
    }

    fun inputObserver(message: String, emoji: String): Modifier = Modifier.pointerInput(message, emoji) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val released = waitForUpOrCancellation(PointerEventPass.Initial) ?: return@awaitEachGesture
            // Android stamps ACTION_UP before Compose handles the gesture.
            input.set(Input(message, emoji, released.uptimeMillis * 1_000_000L))
        }
    }

    fun reactionPressed(message: SpaceClient.Message, emoji: String) {
        val touch = input.getAndSet(null)?.takeIf { it.message == message.id && it.emoji == emoji } ?: return
        val wasSelected = message.reactions.any { it.emoji == emoji && it.selected }
        val event = Reaction(sequence.incrementAndGet(), message.id, emoji, !wasSelected, touch.uptimeNanos, System.nanoTime())
        if (!pending.compareAndSet(null, event)) {
            Log.i(tag, "reaction-overlap ${event.sequence}")
            return
        }
        Trace.beginAsyncSection("Spaces fixture reaction", event.sequence)
        Log.i(tag, "reaction-tap ${event.sequence} ${event.input} ${event.handler}")
    }

    fun reactionDrawn(message: SpaceClient.Message, view: View) {
        val event = pending.get() ?: return
        if (message.id != event.message || !view.isHardwareAccelerated || !view.viewTreeObserver.isAlive ||
            message.reactions.any { it.emoji == event.emoji && it.selected } != event.selected) return
        if (!pending.compareAndSet(event, null)) return
        registerFeedback(event, view, "selected")
        view.viewTreeObserver.registerFrameCommitCallback {
            val drawnAt = System.nanoTime()
            Trace.endAsyncSection("Spaces fixture reaction", event.sequence)
            Log.i(tag, "reaction-frame ${event.sequence} ${event.input} ${event.handler} $drawnAt")
        }
    }

    fun reactionPendingDrawn(message: String, emoji: String, view: View) {
        val event = pending.get()?.takeIf { it.message == message && it.emoji == emoji } ?: return
        registerFeedback(event, view, "saving")
    }

    private fun registerFeedback(event: Reaction, view: View, state: String) {
        if (!view.isShown || !view.isHardwareAccelerated || !view.viewTreeObserver.isAlive ||
            !event.feedbackRegistered.compareAndSet(false, true)) return
        view.viewTreeObserver.registerFrameCommitCallback {
            Log.i(tag, "reaction-feedback-frame ${event.sequence} ${event.input} ${event.handler} ${System.nanoTime()} $state")
        }
    }

    fun visible(visible: Boolean, ticker: Boolean, accountInstance: Int, activeJobs: Int, subscribers: Int) {
        Log.i(tag, "foreground ${SystemClock.elapsedRealtimeNanos()} $visible $ticker $accountInstance $activeJobs $subscribers")
    }

    fun idle(accountInstance: Int, activeJobs: Int, subscribers: Int) {
        Log.i(tag, "idle ${SystemClock.elapsedRealtimeNanos()} $accountInstance $activeJobs $subscribers")
    }

    fun received(request: String) {
        Log.i(tag, "received ${SystemClock.elapsedRealtimeNanos()} $request")
    }

    fun scrolling(moving: Boolean) {
        Log.i(tag, "user-scroll ${SystemClock.elapsedRealtimeNanos()} $moving")
    }
}
