package nl.davidengelen.redsquare.ui

import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.ceil

private data class IconRasterKey(val vector: ImageVector, val pixels: IntSize)

private val strokeIconRasters = object : LruCache<IconRasterKey, ImageBitmap>(512 * 1024) {
    override fun sizeOf(key: IconRasterKey, value: ImageBitmap): Int = value.width * value.height * 4
}

/** Retain small antialiased icon rasters across recomposition and window recreation. */
@Composable
internal fun rememberCachedStrokeIcon(@DrawableRes resource: Int): Painter {
    val vector = ImageVector.vectorResource(resource)
    val density = LocalDensity.current
    val painter = remember(vector, density) {
        val root = vector.root
        val shape = root.singleOrNull() as? VectorPath ?: return@remember null
        val stroke = shape.stroke as? SolidColor ?: return@remember null
        if (root.rotation != 0f || root.scaleX != 1f || root.scaleY != 1f ||
            root.translationX != 0f || root.translationY != 0f || root.clipPathData.isNotEmpty() ||
            (shape.fill != null && (shape.fill as? SolidColor)?.value != Color.Transparent) ||
            shape.trimPathStart != 0f || shape.trimPathEnd != 1f || shape.trimPathOffset != 0f ||
            vector.tintColor != Color.Unspecified) return@remember null
        val intrinsic = with(density) { Size(vector.defaultWidth.toPx(), vector.defaultHeight.toPx()) }
        val path = PathParser().addPathNodes(shape.pathData).toPath()
        val style = Stroke(shape.strokeLineWidth, shape.strokeLineMiter, shape.strokeLineCap, shape.strokeLineJoin)
        CachedStrokeIcon(vector, intrinsic, path, style, stroke.value, shape.strokeAlpha)
    }
    return painter ?: painterResource(resource)
}

private class CachedStrokeIcon(
    private val vector: ImageVector,
    override val intrinsicSize: Size,
    private val path: Path,
    private val stroke: Stroke,
    private val strokeColor: Color,
    private val strokeAlpha: Float,
) : Painter() {
    private var alpha = 1f
    private var tint: ColorFilter? = null

    override fun applyAlpha(alpha: Float): Boolean {
        this.alpha = alpha
        return true
    }

    override fun applyColorFilter(colorFilter: ColorFilter?): Boolean {
        tint = colorFilter
        return true
    }

    override fun DrawScope.onDraw() {
        if (size.isEmpty()) return
        val pixels = IntSize(ceil(size.width).toInt(), ceil(size.height).toInt())
        val key = IconRasterKey(vector, pixels)
        // Software rasterization keeps smooth edges. Let the renderer upload
        // the cached bitmap on demand rather than enqueuing eager preuploads.
        val image = strokeIconRasters[key] ?: ImageBitmap(pixels.width, pixels.height).also { bitmap ->
            val bounds = Size(pixels.width.toFloat(), pixels.height.toFloat())
            CanvasDrawScope().draw(this, LayoutDirection.Ltr, Canvas(bitmap), bounds) {
                scale(size.width / vector.viewportWidth, size.height / vector.viewportHeight, Offset.Zero) {
                    drawPath(path, strokeColor, strokeAlpha, style = stroke)
                }
            }
            strokeIconRasters.put(key, bitmap)
        }
        if (vector.autoMirror && layoutDirection == LayoutDirection.Rtl) {
            val right = size.width
            withTransform({
                translate(left = right)
                scale(-1f, 1f, Offset.Zero)
            }) { drawImage(image, alpha = alpha, colorFilter = tint) }
        } else drawImage(image, alpha = alpha, colorFilter = tint)
    }
}
