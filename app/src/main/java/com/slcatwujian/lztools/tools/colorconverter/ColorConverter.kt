package com.slcatwujian.lztools.tools.colorconverter

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.*

data class HslColor(
    val h: Float,
    val s: Float,
    val l: Float,
    val a: Float = 1f
)

data class RgbColor(
    val r: Int,
    val g: Int,
    val b: Int,
    val a: Float = 1f
)

object ColorConverter {
    
    fun hexToRgb(hex: String): RgbColor? {
        val cleanHex = hex.replace("#", "")
        
        return when (cleanHex.length) {
            3 -> {
                val r = cleanHex.substring(0, 1).repeat(2).toIntOrNull(16) ?: return null
                val g = cleanHex.substring(1, 2).repeat(2).toIntOrNull(16) ?: return null
                val b = cleanHex.substring(2, 3).repeat(2).toIntOrNull(16) ?: return null
                RgbColor(r, g, b)
            }
            6 -> {
                val r = cleanHex.substring(0, 2).toIntOrNull(16) ?: return null
                val g = cleanHex.substring(2, 4).toIntOrNull(16) ?: return null
                val b = cleanHex.substring(4, 6).toIntOrNull(16) ?: return null
                RgbColor(r, g, b)
            }
            8 -> {
                val a = cleanHex.substring(0, 2).toIntOrNull(16) ?: return null
                val r = cleanHex.substring(2, 4).toIntOrNull(16) ?: return null
                val g = cleanHex.substring(4, 6).toIntOrNull(16) ?: return null
                val b = cleanHex.substring(6, 8).toIntOrNull(16) ?: return null
                RgbColor(r, g, b, a / 255f)
            }
            else -> null
        }
    }
    
    fun rgbToHex(rgb: RgbColor): String {
        return if (rgb.a < 1f) {
            String.format("#%02X%02X%02X%02X", 
                (rgb.a * 255).toInt(),
                rgb.r, 
                rgb.g, 
                rgb.b
            )
        } else {
            String.format("#%02X%02X%02X", rgb.r, rgb.g, rgb.b)
        }
    }
    
    fun rgbToHsl(rgb: RgbColor): HslColor {
        val r = rgb.r / 255f
        val g = rgb.g / 255f
        val b = rgb.b / 255f
        
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val diff = max - min
        
        val l = (max + min) / 2
        
        if (diff == 0f) {
            return HslColor(0f, 0f, l, rgb.a)
        }
        
        val s = if (l > 0.5f) {
            diff / (2 - max - min)
        } else {
            diff / (max + min)
        }
        
        val h = when (max) {
            r -> ((g - b) / diff + if (g < b) 6 else 0) / 6
            g -> ((b - r) / diff + 2) / 6
            b -> ((r - g) / diff + 4) / 6
            else -> 0f
        }
        
        return HslColor(h * 360, s, l, rgb.a)
    }
    
    fun hslToRgb(hsl: HslColor): RgbColor {
        val h = hsl.h / 360f
        val s = hsl.s
        val l = hsl.l
        
        if (s == 0f) {
            val gray = (l * 255).roundToInt()
            return RgbColor(gray, gray, gray, hsl.a)
        }
        
        val q = if (l < 0.5f) l * (1 + s) else l + s - l * s
        val p = 2 * l - q
        
        val r = hueToRgb(p, q, h + 1f / 3f)
        val g = hueToRgb(p, q, h)
        val b = hueToRgb(p, q, h - 1f / 3f)
        
        return RgbColor(
            (r * 255).roundToInt(),
            (g * 255).roundToInt(),
            (b * 255).roundToInt(),
            hsl.a
        )
    }
    
    private fun hueToRgb(p: Float, q: Float, t: Float): Float {
        var hue = t
        if (hue < 0) hue += 1
        if (hue > 1) hue -= 1
        
        return when {
            hue < 1f / 6f -> p + (q - p) * 6f * hue
            hue < 1f / 2f -> q
            hue < 2f / 3f -> p + (q - p) * (2f / 3f - hue) * 6f
            else -> p
        }
    }
    
    fun hexToHsl(hex: String): HslColor? {
        val rgb = hexToRgb(hex) ?: return null
        return rgbToHsl(rgb)
    }
    
    fun hslToHex(hsl: HslColor): String {
        val rgb = hslToRgb(hsl)
        return rgbToHex(rgb)
    }
    
    fun rgbToComposeColor(rgb: RgbColor): Color {
        return Color(rgb.r, rgb.g, rgb.b, (rgb.a * 255).toInt())
    }
    
    fun composeColorToRgb(color: Color): RgbColor {
        val argb = color.toArgb()
        return RgbColor(
            r = (argb shr 16) and 0xFF,
            g = (argb shr 8) and 0xFF,
            b = argb and 0xFF,
            a = ((argb shr 24) and 0xFF) / 255f
        )
    }
    
    fun isValidHex(hex: String): Boolean {
        val cleanHex = hex.replace("#", "")
        return cleanHex.matches(Regex("^[0-9A-Fa-f]{3}$|^[0-9A-Fa-f]{6}$|^[0-9A-Fa-f]{8}$"))
    }
    
    fun normalizeHex(hex: String): String {
        val cleanHex = hex.replace("#", "").uppercase()
        return if (cleanHex.length == 3) {
            "#${cleanHex[0]}${cleanHex[0]}${cleanHex[1]}${cleanHex[1]}${cleanHex[2]}${cleanHex[2]}"
        } else {
            "#$cleanHex"
        }
    }
}