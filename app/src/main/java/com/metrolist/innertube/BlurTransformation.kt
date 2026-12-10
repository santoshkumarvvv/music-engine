package com.metrolist.innertube

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import coil.size.Size
import coil.transform.Transformation
import kotlin.math.max
import kotlin.math.min

class BlurTransformation(
    private val radius: Int = 18,
    private val downscale: Int = 6,
) : Transformation {

    override val cacheKey: String = "BlurTransformation-$radius-$downscale"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val scaledW = max(1, input.width / downscale)
        val scaledH = max(1, input.height / downscale)
        val bitmap = Bitmap.createBitmap(scaledW, scaledH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(input, null, Rect(0, 0, scaledW, scaledH), paint)

        fastBoxBlur(bitmap, radius.coerceIn(2, 25))
        return bitmap
    }

    private fun fastBoxBlur(bitmap: Bitmap, r: Int) {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val temp = IntArray(w * h)

        repeat(2) {
            for (y in 0 until h) {
                var rSum = 0
                var gSum = 0
                var bSum = 0
                val rowOffset = y * w
                for (i in -r..r) {
                    val p = pixels[rowOffset + min(w - 1, max(0, i))]
                    rSum += (p shr 16) and 0xFF
                    gSum += (p shr 8) and 0xFF
                    bSum += p and 0xFF
                }
                val div = 2 * r + 1
                for (x in 0 until w) {
                    temp[rowOffset + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                    val addIdx = min(w - 1, x + r + 1)
                    val subIdx = max(0, x - r)
                    val pAdd = pixels[rowOffset + addIdx]
                    val pSub = pixels[rowOffset + subIdx]
                    rSum += ((pAdd shr 16) and 0xFF) - ((pSub shr 16) and 0xFF)
                    gSum += ((pAdd shr 8) and 0xFF) - ((pSub shr 8) and 0xFF)
                    bSum += (pAdd and 0xFF) - (pSub and 0xFF)
                }
            }
            for (x in 0 until w) {
                var rSum = 0
                var gSum = 0
                var bSum = 0
                for (i in -r..r) {
                    val p = temp[min(h - 1, max(0, i)) * w + x]
                    rSum += (p shr 16) and 0xFF
                    gSum += (p shr 8) and 0xFF
                    bSum += p and 0xFF
                }
                val div = 2 * r + 1
                for (y in 0 until h) {
                    pixels[y * w + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                    val addY = min(h - 1, y + r + 1)
                    val subY = max(0, y - r)
                    val pAdd = temp[addY * w + x]
                    val pSub = temp[subY * w + x]
                    rSum += ((pAdd shr 16) and 0xFF) - ((pSub shr 16) and 0xFF)
                    gSum += ((pAdd shr 8) and 0xFF) - ((pSub shr 8) and 0xFF)
                    bSum += (pAdd and 0xFF) - (pSub and 0xFF)
                }
            }
        }
        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }
}
