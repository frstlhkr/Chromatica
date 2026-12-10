package com.chromatica.studio

import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.roundToInt

object ColorEngine {
    val harmonies = listOf("Analogous", "Complementary", "Triadic", "Split-complementary", "Monochromatic")

    fun parseHex(input: String): Color? = try {
        val clean = input.trim().removePrefix("#")
        if (clean.length != 6 && clean.length != 8) null else Color(AndroidColor.parseColor("#$clean"))
    } catch (_: IllegalArgumentException) { null }

    fun hex(color: Color): String = "#%06X".format(color.toArgb() and 0xFFFFFF)

    fun palette(base: Color, harmony: String): List<Color> {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(base.toArgb(), hsv)
        val offsets = when (harmony) {
            "Complementary" -> listOf(-24f, 0f, 180f, 204f, 0f)
            "Triadic" -> listOf(0f, 120f, 240f, 60f, 180f)
            "Split-complementary" -> listOf(0f, 150f, 210f, 30f, 330f)
            "Monochromatic" -> listOf(0f, 0f, 0f, 0f, 0f)
            else -> listOf(-48f, -24f, 0f, 24f, 48f)
        }
        return offsets.mapIndexed { index, offset ->
            val h = ((hsv[0] + offset) % 360f + 360f) % 360f
            val s = if (harmony == "Monochromatic") (0.22f + index * 0.17f).coerceAtMost(0.9f) else hsv[1]
            val v = if (harmony == "Monochromatic") (0.98f - index * 0.15f).coerceAtLeast(0.3f) else (hsv[2] * (1f - (index % 2) * 0.06f)).coerceIn(0.28f, 1f)
            Color(AndroidColor.HSVToColor(floatArrayOf(h, s, v)))
        }
    }

    fun contrastText(background: Color): Color {
        val luminance = luminance(background)
        val white = 1.05 / (luminance + 0.05)
        val black = (luminance + 0.05) / 0.05
        return if (white >= black) Color.White else Color.Black
    }

    fun contrastRatio(a: Color, b: Color): Double {
        val l1 = luminance(a)
        val l2 = luminance(b)
        return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
    }

    private fun luminance(color: Color): Double {
        val c = color.toArgb()
        fun channel(value: Int): Double {
            val x = value / 255.0
            return if (x <= 0.04045) x / 12.92 else Math.pow((x + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(AndroidColor.red(c)) +
            0.7152 * channel(AndroidColor.green(c)) +
            0.0722 * channel(AndroidColor.blue(c))
    }

    fun rgb(color: Color): String {
        val c = color.toArgb()
        return "rgb(${AndroidColor.red(c)}, ${AndroidColor.green(c)}, ${AndroidColor.blue(c)})"
    }

    fun hsl(color: Color): String {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(color.toArgb(), hsv)
        val lightness = hsv[2] * (1f - hsv[1] / 2f)
        val saturation = if (lightness == 0f || lightness == 1f) 0f else (hsv[2] - lightness) / minOf(lightness, 1f - lightness)
        return "hsl(${hsv[0].roundToInt()}, ${(saturation * 100).roundToInt()}%, ${(lightness * 100).roundToInt()}%)"
    }

    fun cssGradient(colors: List<Color>, angle: Int): String =
        "linear-gradient(${angle}deg, ${colors.joinToString(", ") { hex(it) }})"

    fun export(colors: List<Color>, format: String, angle: Int = 135): String {
        val hexes = colors.map(::hex)
        return when (format) {
            "CSS" -> ":root {\n" + hexes.mapIndexed { i, value -> "  --color-${i + 1}: $value;" }.joinToString("\n") +
                "\n}\n\n.preview { background: ${cssGradient(colors, angle)}; }"
            "JSON" -> "{\n  \"colors\": [\n" + hexes.joinToString(",\n") { "    \"$it\"" } + "\n  ],\n  \"gradient\": \"${cssGradient(colors, angle)}\"\n}"
            "SVG" -> "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"800\" height=\"160\" viewBox=\"0 0 800 160\">\n" +
                colors.mapIndexed { i, c -> "<rect x=${i * (800 / colors.size)} y=\"0\" width=${800 / colors.size + 1} height=\"160\" fill=\"${hex(c)}\"/>" }.joinToString("\n") +
                "\n</svg>"
            "RGB" -> colors.joinToString("\n") { "${hex(it)}  ${rgb(it)}" }
            "HSL" -> colors.joinToString("\n") { "${hex(it)}  ${hsl(it)}" }
            else -> hexes.joinToString("\n")
        }
    }

    fun simulate(color: Color, type: String): Color {
        val c = color.toArgb()
        val r = AndroidColor.red(c).toDouble()
        val g = AndroidColor.green(c).toDouble()
        val b = AndroidColor.blue(c).toDouble()
        val matrix = when (type) {
            "Protanopia" -> arrayOf(doubleArrayOf(0.567, 0.433, 0.0), doubleArrayOf(0.558, 0.442, 0.0), doubleArrayOf(0.0, 0.242, 0.758))
            "Deuteranopia" -> arrayOf(doubleArrayOf(0.625, 0.375, 0.0), doubleArrayOf(0.7, 0.3, 0.0), doubleArrayOf(0.0, 0.3, 0.7))
            else -> arrayOf(doubleArrayOf(0.95, 0.05, 0.0), doubleArrayOf(0.0, 0.433, 0.567), doubleArrayOf(0.0, 0.475, 0.525))
        }
        return Color(AndroidColor.rgb(
            (matrix[0][0] * r + matrix[0][1] * g + matrix[0][2] * b).roundToInt().coerceIn(0, 255),
            (matrix[1][0] * r + matrix[1][1] * g + matrix[1][2] * b).roundToInt().coerceIn(0, 255),
            (matrix[2][0] * r + matrix[2][1] * g + matrix[2][2] * b).roundToInt().coerceIn(0, 255)
        ))
    }

    fun blend(a: Color, b: Color, fraction: Float): Color = Color(
        AndroidColor.rgb(
            (AndroidColor.red(a.toArgb()) * (1f - fraction) + AndroidColor.red(b.toArgb()) * fraction).roundToInt(),
            (AndroidColor.green(a.toArgb()) * (1f - fraction) + AndroidColor.green(b.toArgb()) * fraction).roundToInt(),
            (AndroidColor.blue(a.toArgb()) * (1f - fraction) + AndroidColor.blue(b.toArgb()) * fraction).roundToInt()
        )
    )
}
