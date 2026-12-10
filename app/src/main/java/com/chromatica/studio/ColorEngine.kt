package com.chromatica.studio

import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

object ColorEngine {
    val harmonies = listOf("Analogous", "Complementary", "Triadic", "Split", "Monochrome")

    fun parseHex(input: String): Color? {
        return try {
            val clean = input.trim().removePrefix("#")
            if (clean.length != 6 && clean.length != 8) null
            else Color(AndroidColor.parseColor("#$clean"))
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    fun hex(color: Color): String = "#%06X".format(color.toArgb() and 0xFFFFFF)

    fun palette(base: Color, harmony: String): List<Color> {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(base.toArgb(), hsv)
        val offsets = when (harmony) {
            "Complementary" -> listOf(-30f, 0f, 180f, 210f)
            "Triadic" -> listOf(0f, 120f, 240f, 60f)
            "Split" -> listOf(0f, 150f, 210f, 300f)
            "Monochrome" -> listOf(0f, 0f, 0f, 0f)
            else -> listOf(-45f, -22f, 0f, 22f, 45f)
        }
        return offsets.mapIndexed { index, offset ->
            val h = ((hsv[0] + offset) % 360f + 360f) % 360f
            val s = if (harmony == "Monochrome") (0.28f + index * 0.16f).coerceAtMost(0.92f) else hsv[1]
            val v = if (harmony == "Monochrome") (0.98f - index * 0.16f).coerceAtLeast(0.34f) else (hsv[2] * (1f - (index % 2) * 0.08f)).coerceIn(0.35f, 1f)
            Color(AndroidColor.HSVToColor(floatArrayOf(h, s, v)))
        }
    }

    fun contrastText(background: Color): Color {
        val c = background.toArgb()
        fun channel(value: Int): Double {
            val x = value / 255.0
            return if (x <= 0.04045) x / 12.92 else Math.pow((x + 0.055) / 1.055, 2.4)
        }
        val luminance = 0.2126 * channel(AndroidColor.red(c)) +
            0.7152 * channel(AndroidColor.green(c)) +
            0.0722 * channel(AndroidColor.blue(c))
        val whiteContrast = 1.05 / (luminance + 0.05)
        val blackContrast = (luminance + 0.05) / 0.05
        return if (whiteContrast >= blackContrast) Color.White else Color.Black
    }

    fun contrastRatio(a: Color, b: Color): Double {
        fun luminance(color: Color): Double {
            val c = color.toArgb()
            fun channel(value: Int): Double {
                val x = value / 255.0
                return if (x <= 0.04045) x / 12.92 else Math.pow((x + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * channel(AndroidColor.red(c)) +
                0.7152 * channel(AndroidColor.green(c)) +
                0.0722 * channel(AndroidColor.blue(c))
        }
        val l1 = luminance(a)
        val l2 = luminance(b)
        return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
    }
}
