package com.mikasa.music.ui.component

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.foundation.Canvas
import androidx.core.content.res.ResourcesCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.mikasa.music.R
import com.mikasa.music.constants.IrideBaseBorderWidth

internal val OfficialPlaylistIconTint = Color.White

internal data class PlaylistBadges(
    val icon: Painter,
    val wordmark: Painter? = null,
    val lightMask: ChartLightMask? = null,
)

// Downsample the same master used in About before drawing it at thumbnail scale.
// Retain the bitmap across tiles, not a separate large decode per country.
private val wordmarkCache = android.util.LruCache<Int, Bitmap>(2)
private val contrastCache = android.util.LruCache<Int, ChartLightMask>(96)

private fun wordmarkBitmap(resources: Resources): Bitmap? {
    val width = (MikasaFolio.PlaylistBadgeMaxSize.value * 3.55f * resources.displayMetrics.density).toInt().coerceAtLeast(1)
    wordmarkCache.get(width)?.let { return it }
    val raster = runCatching {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true; inSampleSize = 1 }
        BitmapFactory.decodeResource(resources, R.drawable.app_logo, options)
        if (options.outWidth > 0 && options.outHeight > 0) {
            options.inJustDecodeBounds = false
            while (options.outWidth / (options.inSampleSize * 2) >= width) options.inSampleSize *= 2
            val master = BitmapFactory.decodeResource(resources, R.drawable.app_logo, options)
            if (master != null && master.width > 0 && master.height > 0) {
                val height = (master.height * width.toFloat() / master.width).toInt().coerceAtLeast(1)
                return@runCatching Bitmap.createScaledBitmap(master, width, height, true)
            }
        }
        null
    }.getOrNull()
    if (raster != null) {
        wordmarkCache.put(width, raster)
        return raster
    }
    // app_logo is an XML VectorDrawable, which BitmapFactory.decodeResource returns null for; render via Drawable.
    val rendered = runCatching {
        val drawable = ResourcesCompat.getDrawable(resources, R.drawable.app_logo, null) ?: return@runCatching null
        val intrinsicWidth = drawable.intrinsicWidth.takeIf { it > 0 } ?: width
        val intrinsicHeight = drawable.intrinsicHeight.takeIf { it > 0 } ?: width
        val targetHeight = (intrinsicHeight * width.toFloat() / intrinsicWidth).toInt().coerceAtLeast(1)
        Bitmap.createBitmap(width, targetHeight, Bitmap.Config.ARGB_8888).also { bitmap ->
            val canvas = AndroidCanvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
        }
    }.getOrNull() ?: return null
    wordmarkCache.put(width, rendered)
    return rendered
}

internal class ChartLightMask(private val width: Int, private val height: Int, private val pixels: IntArray) {
    fun exceedsThreshold(cover: Rect, mark: Rect): Boolean {
        if (width <= 0 || height <= 0 || cover.width <= 0f || cover.height <= 0f) return false
        fun x(value: Float) = ((value - cover.left) * width / cover.width).roundToInt().coerceIn(0, width)
        fun y(value: Float) = ((value - cover.top) * height / cover.height).roundToInt().coerceIn(0, height)
        val columns = x(mark.left) until x(mark.right)
        val rows = y(mark.top) until y(mark.bottom)
        var white = 0
        for (row in rows) for (col in columns) if (pixels[row * width + col] != 0) white++
        return white * 10 > rows.count() * columns.count() * 3
    }
}

private fun isLightArtworkPixel(rgb: Int): Boolean {
    val r = rgb shr 16 and 255
    val g = rgb shr 8 and 255
    val b = rgb and 255
    val low = minOf(r, g, b)
    return low >= 205 && maxOf(r, g, b) - low <= 20
}

private fun chartContrast(resources: Resources, id: Int): ChartLightMask? {
    if (id == 0) return null
    contrastCache.get(id)?.let { return it }
    val bitmap = runCatching {
        BitmapFactory.decodeResource(resources, id, BitmapFactory.Options().apply { inSampleSize = 8 })
    }.getOrNull() ?: return null
    val width = bitmap.width
    val height = bitmap.height
    if (width <= 0 || height <= 0) {
        bitmap.recycle()
        return null
    }
    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
    bitmap.recycle()
    for (i in pixels.indices) {
        pixels[i] = if (isLightArtworkPixel(pixels[i])) -1 else 0
    }
    val contrast = ChartLightMask(width, height, pixels)
    contrastCache.put(id, contrast)
    return contrast
}

@Composable
internal fun rememberPlaylistBadges(chartCode: String?, branded: Boolean = false): PlaylistBadges {
    val icon = painterResource(R.drawable.playlist_play)
    val resources = LocalResources.current
    return remember(icon, resources, chartCode, branded) {
        if (chartCode == null && !branded) PlaylistBadges(icon) else {
            val mask = chartCode?.let { chartContrast(resources, chartArtworkResource(it)) }
            val wordmarkPainter = wordmarkBitmap(resources)?.let { BitmapPainter(it.asImageBitmap()) }
            PlaylistBadges(icon, wordmarkPainter, mask)
        }
    }
}

@Composable
internal fun PlaylistArtworkBadge(modifier: Modifier = Modifier, chartCode: String? = null) {
    val iconPainter = rememberPlaylistBadges(chartCode)
    Canvas(modifier) {
        drawPlaylistArtworkBadgeForCover(Rect(Offset.Zero, size), iconPainter)
    }
}

internal fun Modifier.playlistArtworkBadge(iconPainter: PlaylistBadges): Modifier = drawWithContent {
    drawContent()
    drawPlaylistArtworkBadgeForCover(Rect(Offset.Zero, size), iconPainter)
}

internal fun playlistBadgeSize(side: Dp): Dp = (side * 0.12f)
    .coerceIn(MikasaFolio.PlaylistBadgeMinSize, MikasaFolio.PlaylistBadgeMaxSize)
    .coerceAtMost(side * 0.4f)

/** Artwork, borders and badges use the same cover bounds throughout collection transitions. */
internal fun DrawScope.drawPlaylistArtworkBadgeForCover(
    coverBounds: Rect,
    iconPainter: PlaylistBadges?,
    visualScale: Float = 1f,
    brandAlpha: Float = 1f,
) {
    val badges = iconPainter ?: return
    if (coverBounds.isEmpty) return
    if (visualScale != 1f) {
        val bounds = Rect(coverBounds.topLeft, coverBounds.size * visualScale)
        scale(1f / visualScale, pivot = coverBounds.topLeft) {
            drawPlaylistArtworkBadgeForCover(bounds, badges, brandAlpha = brandAlpha)
        }
        return
    }
    val markAlpha = if (badges.wordmark != null) brandAlpha.coerceIn(0f, 1f) else 1f
    val coverSide = coverBounds.size.minDimension
    val iconSize = playlistBadgeSize(coverSide.toDp()).toPx()
    val border = maxOf(IrideBaseBorderWidth.toPx(), collectionArtworkBorderWidthPx(coverBounds.size))
    // Use the live cover bounds so margins ease back to their full size during expansion.
    val t = ((coverSide - 104.dp.toPx()) / 120.dp.toPx()).coerceIn(0f, 1f)
    val expanded = t * t * (3f - 2f * t)
    val inset = (MikasaFolio.PlaylistBadgeInset.toPx() * expanded + border).coerceAtMost(coverSide * 0.2f)
    val topLeft = Offset(
        x = coverBounds.right - inset - iconSize,
        y = coverBounds.bottom - inset - iconSize,
    )
    badges.wordmark?.let { wordmark ->
        val intrinsicWidth = wordmark.intrinsicSize.width
        val intrinsicHeight = wordmark.intrinsicSize.height
        if (intrinsicWidth.isFinite() && intrinsicHeight.isFinite() && intrinsicWidth > 0f && intrinsicHeight > 0f) {
            val rawWidth = (iconSize * 3.55f).coerceAtMost(coverSide * 0.46f)
            val height = (rawWidth * intrinsicHeight / intrinsicWidth).coerceAtMost(iconSize * 1.35f)
            val width = height * intrinsicWidth / intrinsicHeight
            // Align the wordmark with the animated playlist glyph margins.
            val horizontal = inset + iconSize * (0.075f + 0.05f * expanded)
            val vertical = inset + iconSize * (0.10f + 0.17f * expanded)
            val origin = Offset(coverBounds.right - horizontal - width, coverBounds.top + vertical)
            if (markAlpha > 0f) {
                drawChartMark(wordmark, origin, Size(width, height), coverBounds, badges.lightMask, markAlpha)
            }
            drawChartMark(badges.icon, topLeft, Size(iconSize, iconSize), coverBounds, badges.lightMask, 1f, OfficialPlaylistIconTint)
            return
        }
    }
    val painter = badges.icon
    val badgeBounds = Size(iconSize, iconSize)
    drawPlaylistHalo(painter, topLeft, badgeBounds, MikasaFolio.PlaylistBadgeHaloAlpha * markAlpha)
    drawBadgeIcon(
        painter = painter,
        topLeft = topLeft,
        size = badgeBounds,
        color = Color.White.copy(alpha = MikasaFolio.PlaylistBadgeWhiteAlpha * markAlpha),
    )
}

private fun DrawScope.drawChartMark(
    painter: Painter,
    origin: Offset,
    bounds: Size,
    cover: Rect,
    mask: ChartLightMask?,
    alpha: Float,
    color: Color = Color.White,
) {
    val needsContrast = mask?.exceedsThreshold(cover, Rect(origin, bounds)) == true
    if (mask == null || needsContrast) {
        drawPlaylistHalo(painter, origin, bounds, MikasaFolio.PlaylistBadgeHaloAlpha * alpha)
    }
    drawBadgeIcon(painter, origin, bounds, color.copy(alpha = alpha))
}

private fun DrawScope.drawPlaylistHalo(
    painter: Painter,
    topLeft: Offset,
    size: Size,
    alpha: Float,
) {
    val radius = MikasaFolio.PlaylistBadgeHaloRadius.toPx()
    val diagonal = radius * 0.7071f
    val offsets = listOf(
        Offset(-radius, 0f),
        Offset(radius, 0f),
        Offset(0f, -radius),
        Offset(0f, radius),
        Offset(-diagonal, -diagonal),
        Offset(diagonal, -diagonal),
        Offset(-diagonal, diagonal),
        Offset(diagonal, diagonal),
    )
    val passAlpha = alpha / offsets.size
    offsets.forEach { offset ->
        drawBadgeIcon(painter, topLeft + offset, size, Color.Black.copy(alpha = passAlpha))
    }
}

private fun DrawScope.drawBadgeIcon(
    painter: Painter,
    topLeft: Offset,
    size: Size,
    color: Color,
) {
    withTransform({ translate(topLeft.x, topLeft.y) }) {
        with(painter) {
            draw(
                size = size,
                colorFilter = ColorFilter.tint(color),
            )
        }
    }
}
