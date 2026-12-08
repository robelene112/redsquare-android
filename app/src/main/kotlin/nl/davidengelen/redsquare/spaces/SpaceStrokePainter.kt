package nl.davidengelen.redsquare.spaces

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.LayoutDirection

/** Draw the conversation's single-stroke icons without creating a raster texture. */
@Composable
internal fun rememberSpaceStrokePainter(@DrawableRes resource: Int): Painter {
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
        SpaceStrokePainter(intrinsic, Size(vector.viewportWidth, vector.viewportHeight), path, style,
            stroke.value, shape.strokeAlpha, vector.autoMirror)
    }
    return painter ?: painterResource(resource)
}

private class SpaceStrokePainter(
    override val intrinsicSize: Size,
    private val viewport: Size,
    private val path: Path,
    private val stroke: Stroke,
    private val strokeColor: Color,
    private val strokeAlpha: Float,
    private val autoMirror: Boolean,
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
        val ratioX = size.width / viewport.width
        val ratioY = size.height / viewport.height
        val mirrored = autoMirror && layoutDirection == LayoutDirection.Rtl
        val right = size.width
        clipRect {
            withTransform({
                if (mirrored) translate(left = right)
                scale(if (mirrored) -ratioX else ratioX, ratioY, Offset.Zero)
            }) {
                drawPath(path, strokeColor, alpha * strokeAlpha, style = stroke, colorFilter = tint)
            }
        }
    }
}
