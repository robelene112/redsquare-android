package nl.davidengelen.redsquare.feed

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas as BitmapCanvas
import android.graphics.Paint
import android.graphics.Shader
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import nl.davidengelen.redsquare.R
import nl.davidengelen.redsquare.saito.SaitoIdenticon

private val generatedIdenticons = object : LruCache<String, SaitoIdenticon>(128) {
    override fun create(key: String): SaitoIdenticon = SaitoIdenticon.forAddress(key)
}

private inline fun SaitoIdenticon.drawCells(width: Float, height: Float, draw: (Float, Float, Float, Float) -> Unit) {
    val cellWidth = width / 5
    val cellHeight = height / 5
    // The fill and outline share an opaque color, so fill their joined bounds.
    val edge = width * 0.0025f
    cells.forEachIndexed { index, filled ->
        if (filled) draw(index % 5 * cellWidth - edge, index / 5 * cellHeight - edge,
            cellWidth + 2 * edge, cellHeight + 2 * edge)
    }
}

private data class RoundedIdenticon(val author: String, val width: Int, val height: Int)

private val roundedIdenticons = object : LruCache<RoundedIdenticon, Bitmap>(1024 * 1024) {
    override fun sizeOf(key: RoundedIdenticon, value: Bitmap): Int = value.allocationByteCount
}

private fun renderRoundedIdenticon(key: RoundedIdenticon): Bitmap {
    val (author, width, height) = key
    val identicon = requireNotNull(generatedIdenticons[author])
    val cells = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    try {
        val canvas = BitmapCanvas(cells)
        canvas.drawColor(SaitoIdenticon.BACKGROUND)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = identicon.foreground }
        identicon.drawCells(width.toFloat(), height.toFloat()) { left, top, cellWidth, cellHeight ->
            canvas.drawRect(left, top, left + cellWidth, top + cellHeight, paint)
        }
        // Bake the transparent corners once so rows can reuse the same pixels.
        paint.shader = BitmapShader(cells, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val rounded = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        rounded.density = Bitmap.DENSITY_NONE
        val radius = minOf(width, height) / 2f
        BitmapCanvas(rounded).drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(), radius, radius, paint)
        return rounded
    } finally {
        cells.recycle()
    }
}

@Composable
internal fun GeneratedProfilePicture(author: String, modifier: Modifier, circular: Boolean = false) {
    val label = stringResource(R.string.profile_generated_picture)
    val described = modifier.semantics { contentDescription = label }
    if (circular) {
        var pixels by remember { mutableStateOf(IntSize.Zero) }
        val key = if (pixels.width > 0 && pixels.height > 0) RoundedIdenticon(author, pixels.width, pixels.height) else null
        var picture by remember(key) { mutableStateOf(key?.let { roundedIdenticons[it]?.asImageBitmap() }) }
        if (key != null && picture == null) {
            LaunchedEffect(key) {
                picture = withContext(Dispatchers.Default) {
                    val bitmap = roundedIdenticons[key] ?: renderRoundedIdenticon(key).also { roundedIdenticons.put(key, it) }
                    bitmap.asImageBitmap()
                }
            }
        }
        Canvas(described.onSizeChanged { pixels = it }) {
            // A recycled row can draw its cached image on the very first frame,
            // before the measured size reaches composition to start a cache miss.
            val current = picture ?: roundedIdenticons[RoundedIdenticon(author, size.width.toInt(), size.height.toInt())]
                ?.asImageBitmap()
            if (current == null) drawCircle(Color(SaitoIdenticon.BACKGROUND)) else drawImage(current)
        }
        return
    }
    val identicon = remember(author) { requireNotNull(generatedIdenticons[author]) }
    Canvas(described) {
        drawRect(Color(SaitoIdenticon.BACKGROUND))
        val foreground = Color(identicon.foreground)
        identicon.drawCells(size.width, size.height) { left, top, cellWidth, cellHeight ->
            drawRect(foreground, Offset(left, top), Size(cellWidth, cellHeight))
        }
    }
}
