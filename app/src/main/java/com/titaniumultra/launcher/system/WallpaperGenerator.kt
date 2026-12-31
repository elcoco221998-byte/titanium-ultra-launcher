package com.titaniumultra.launcher.system

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

enum class WallpaperPreset(
    val title: String,
    val subtitle: String,
    val baseHex: Int,
    val accent1: Int,
    val accent2: Int,
    val accent3: Int
) {
    TITANIUM_NEBULA("Titanium Quantum", "Azul cobalto y titanio OLED", 0xFF03060D.toInt(), 0xFF1D4ED8.toInt(), 0xFF0EA5E9.toInt(), 0xFF7C3AED.toInt()),
    DESERT_GOLD("S25 Desert Gold", "Titanio dorado líquido", 0xFF0B0804.toInt(), 0xFFD97706.toInt(), 0xFFF59E0B.toInt(), 0xFF9A3412.toInt()),
    CYBER_PRISM("Hyper Cyber Neon", "Cian eléctrico + magenta", 0xFF03040A.toInt(), 0xFF06B6D4.toInt(), 0xFFEC4899.toInt(), 0xFF6366F1.toInt()),
    EMERALD_ABYSS("Emerald Plasma", "OLED negro + plasma verde", 0xFF020805.toInt(), 0xFF10B981.toInt(), 0xFF0D9488.toInt(), 0xFF047857.toInt()),
    OBSIDIAN_MINIMAL("Obsidian Carbon", "Minimalismo titanio puro", 0xFF000000.toInt(), 0xFF334155.toInt(), 0xFF64748B.toInt(), 0xFF1E293B.toInt())
}

object WallpaperGenerator {

    suspend fun applyProceduralWallpaper(context: Context, preset: WallpaperPreset): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val width = 1440
            val height = 3120
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(preset.baseHex, Color.BLACK, preset.baseHex),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            fun drawOrb(cx: Float, cy: Float, radius: Float, color: Int, alpha: Int) {
                val c = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(cx, cy, radius, c, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                }
                canvas.drawCircle(cx, cy, radius, paint)
            }

            drawOrb(width * 0.2f, height * 0.22f, width * 0.92f, preset.accent1, 175)
            drawOrb(width * 0.84f, height * 0.48f, width * 0.88f, preset.accent2, 165)
            drawOrb(width * 0.38f, height * 0.82f, width * 0.95f, preset.accent3, 150)

            // Precision titanium geometric wave lines
            val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = Color.argb(42, 255, 255, 255)
            }
            for (i in 0 until 14) {
                val baseY = height * (0.28f + i * 0.035f)
                var prevX = 0f
                var prevY = baseY
                for (step in 1..48) {
                    val x = (step / 48f) * width
                    val y = baseY + sin(step * 0.28 + i * 0.45).toFloat() * 78f + cos(step * 0.14).toFloat() * 34f
                    canvas.drawLine(prevX, prevY, x, y, wavePaint)
                    prevX = x
                    prevY = y
                }
            }

            val wm = WallpaperManager.getInstance(context)
            wm.setBitmap(bmp)
            bmp.recycle()
        }
    }
}
