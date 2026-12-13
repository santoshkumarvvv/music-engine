package com.metrolist.innertube.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import android.text.Layout
import androidx.core.content.FileProvider
import com.metrolist.innertube.ui.component.LyricsBackgroundStyle
import java.io.File
import java.io.FileOutputStream

object ComposeToImage {
    suspend fun createLyricsImage(
        @Suppress("UNUSED_PARAMETER") context: Context,
        @Suppress("UNUSED_PARAMETER") coverArtUrl: String?,
        songTitle: String,
        artistName: String,
        lyrics: String,
        width: Int,
        height: Int,
        backgroundColor: Int? = null,
        @Suppress("UNUSED_PARAMETER") backgroundStyle: LyricsBackgroundStyle = LyricsBackgroundStyle.SOLID,
        textColor: Int? = null,
        @Suppress("UNUSED_PARAMETER") secondaryTextColor: Int? = null,
        @Suppress("UNUSED_PARAMETER") lyricsAlignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
    ): Bitmap {
        val w = width.coerceIn(360, 1080)
        val h = height.coerceIn(360, 1920)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(backgroundColor ?: 0xFF000000.toInt())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor ?: 0xFFFFFFFF.toInt()
            textSize = 42f
        }
        canvas.drawText(songTitle, 48f, 120f, paint)
        paint.textSize = 30f
        canvas.drawText(artistName, 48f, 170f, paint)
        var y = 260f
        lyrics.lines().take(12).forEach { line ->
            canvas.drawText(line, 48f, y, paint)
            y += 56f
        }
        return bmp
    }

    fun saveBitmapAsFile(context: Context, bitmap: Bitmap, fileName: String): Uri {
        val file = File(context.cacheDir, "$fileName.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
