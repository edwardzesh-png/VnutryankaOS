package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import com.example.data.model.colorToHex
import kotlin.math.roundToInt

/**
 * Extracts a harmonious Primary + Accent + subtle tonal Tint from user wallpapers
 * (custom photo files or procedural V.nutryanka.oS wallpaper patterns) for Material You / Monet styling.
 */
data class MonetPaletteResult(
    val primaryHex: String,
    val accentHex: String,
    val tintHex: String
)

object WallpaperMonetExtractor {

    fun extractFromBitmap(bitmap: Bitmap): MonetPaletteResult {
        val scaled = Bitmap.createScaledBitmap(bitmap, 36, 36, true)
        val bucketCounts = IntArray(12)
        val bucketSatSum = FloatArray(12)
        val bucketValSum = FloatArray(12)
        val bucketHueSum = FloatArray(12)
        val hsv = FloatArray(3)

        var avgR = 0L
        var avgG = 0L
        var avgB = 0L
        var totalPx = 0

        for (y in 0 until scaled.height) {
            for (x in 0 until scaled.width) {
                val argb = scaled.getPixel(x, y)
                val r = Color.red(argb)
                val g = Color.green(argb)
                val b = Color.blue(argb)
                avgR += r
                avgG += g
                avgB += b
                totalPx++

                Color.RGBToHSV(r, g, b, hsv)
                val hue = hsv[0]
                val sat = hsv[1]
                val value = hsv[2]
                // Skip near-black/near-white neutral pixels when selecting vibrant pigment buckets
                if (value in 0.14f..0.94f && sat >= 0.16f) {
                    val bucket = ((hue / 30f).toInt()).coerceIn(0, 11)
                    val weight = (1f + sat * 2f).roundToInt()
                    bucketCounts[bucket] += weight
                    bucketSatSum[bucket] += sat * weight
                    bucketValSum[bucket] += value * weight
                    bucketHueSum[bucket] += hue * weight
                }
            }
        }

        val sortedBuckets = (0 until 12).filter { bucketCounts[it] > 0 }
            .sortedByDescending { bucketCounts[it] }

        if (sortedBuckets.isEmpty() || totalPx == 0) {
            val fallbackR = ((avgR / maxOf(1, totalPx)).toInt()).coerceIn(32, 210)
            val fallbackG = ((avgG / maxOf(1, totalPx)).toInt()).coerceIn(32, 210)
            val fallbackB = ((avgB / maxOf(1, totalPx)).toInt()).coerceIn(32, 210)
            val primaryInt = Color.rgb(fallbackR, fallbackG, fallbackB)
            val primaryCompose = androidx.compose.ui.graphics.Color(primaryInt)
            return MonetPaletteResult(
                primaryHex = colorToHex(primaryCompose),
                accentHex = "#A6262E",
                tintHex = colorToHex(primaryCompose)
            )
        }

        val top = sortedBuckets.first()
        val pHue = bucketHueSum[top] / bucketCounts[top]
        val pSat = (bucketSatSum[top] / bucketCounts[top]).coerceIn(0.32f, 0.78f)
        val pVal = (bucketValSum[top] / bucketCounts[top]).coerceIn(0.30f, 0.72f)
        val primaryInt = Color.HSVToColor(floatArrayOf(pHue, pSat, pVal))

        val second = sortedBuckets.firstOrNull { kotlin.math.abs(it - top) >= 2 } ?: ((top + 5) % 12)
        val aHue = if (bucketCounts[second] > 0) bucketHueSum[second] / bucketCounts[second] else (pHue + 150f) % 360f
        val aSat = if (bucketCounts[second] > 0) (bucketSatSum[second] / bucketCounts[second]).coerceIn(0.40f, 0.86f) else 0.62f
        val aVal = if (bucketCounts[second] > 0) (bucketValSum[second] / bucketCounts[second]).coerceIn(0.38f, 0.78f) else 0.64f
        val accentInt = Color.HSVToColor(floatArrayOf(aHue, aSat, aVal))

        val tintInt = Color.HSVToColor(floatArrayOf(pHue, (pSat * 0.45f).coerceIn(0.18f, 0.45f), 0.72f))

        return MonetPaletteResult(
            primaryHex = colorToHex(androidx.compose.ui.graphics.Color(primaryInt)),
            accentHex = colorToHex(androidx.compose.ui.graphics.Color(accentInt)),
            tintHex = colorToHex(androidx.compose.ui.graphics.Color(tintInt))
        )
    }

    fun extractFromWallpaperStyle(
        wallpaperStyle: String,
        fallbackPrimary: String = "#2B3440",
        fallbackAccent: String = "#A6262E"
    ): MonetPaletteResult = when (wallpaperStyle) {
        "StampInk" -> MonetPaletteResult("#2B3440", "#A6262E", "#5A6577")
        "CrimsonBalloons" -> MonetPaletteResult("#8C1D24", "#D97706", "#B33942")
        "AtelierStarfield" -> MonetPaletteResult("#4C3D6B", "#8E5A72", "#6E5A94")
        "KineticGrid" -> MonetPaletteResult("#1E3A5F", "#0F766E", "#3B6C9E")
        "PaperGrain" -> MonetPaletteResult("#5C4D42", "#B8532A", "#8A7566")
        "SpotlightStage" -> MonetPaletteResult("#6A3D4C", "#A88B4A", "#8F5A6A")
        "DarkMatteSubstrate" -> MonetPaletteResult("#334155", "#9E2A33", "#4F607A")
        "SlateSpeckleSubstrate" -> MonetPaletteResult("#3E4A59", "#3B6E5C", "#5B6D82")
        else -> MonetPaletteResult(fallbackPrimary, fallbackAccent, fallbackAccent)
    }
}
