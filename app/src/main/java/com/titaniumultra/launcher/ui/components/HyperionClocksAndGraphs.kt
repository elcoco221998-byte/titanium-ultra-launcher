package com.titaniumultra.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.ClockStyle
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HyperionHeroClock(
    date: Date,
    use24Hour: Boolean,
    clockStyle: ClockStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    val cal = Calendar.getInstance().apply { time = date }
    val hourText = SimpleDateFormat(if (use24Hour) "HH" else "hh", Locale.getDefault()).format(date)
    val minText = SimpleDateFormat("mm", Locale.getDefault()).format(date)
    val secText = SimpleDateFormat("ss", Locale.getDefault()).format(date)
    val dateLabel = SimpleDateFormat("EEE, d MMM", Locale("es", "ES")).format(date).uppercase()

    when (clockStyle) {
        ClockStyle.STACKED_EDITORIAL -> {
            Column(modifier = modifier.clickable { onClick() }) {
                Text(
                    text = hourText,
                    style = TextStyle(
                        color = tokens.textPrimary,
                        fontFamily = tokens.displayFont,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 68.sp,
                        letterSpacing = (-3.5).sp
                    )
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = minText,
                        style = TextStyle(
                            brush = Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary)),
                            fontFamily = tokens.displayFont,
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Light,
                            lineHeight = 68.sp,
                            letterSpacing = (-3.5).sp
                        )
                    )
                    Text(
                        text = secText,
                        color = tokens.accent.copy(alpha = 0.78f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$dateLabel · HYPERION S25",
                    color = tokens.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp
                )
            }
        }

        ClockStyle.ANALOG_CHRONO -> {
            Row(
                modifier = modifier.clickable { onClick() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(modifier = Modifier.size(124.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2f - 4.dp.toPx()

                        // Outer titanium bezel ring
                        drawCircle(
                            brush = Brush.sweepGradient(listOf(tokens.accent, tokens.accentSecondary, tokens.glassBorderTop, tokens.accent)),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 2.4.dp.toPx())
                        )
                        drawCircle(
                            color = tokens.islandSurface.copy(alpha = 0.85f),
                            radius = radius - 2.dp.toPx(),
                            center = center
                        )

                        // 60 precision chrono tick marks
                        for (i in 0 until 60) {
                            val angle = (i * 6.0 - 90.0) * (PI / 180.0)
                            val isMajor = i % 5 == 0
                            val innerR = radius - (if (isMajor) 12.dp.toPx() else 6.dp.toPx())
                            val outerR = radius - 4.dp.toPx()
                            drawLine(
                                color = if (isMajor) tokens.textPrimary.copy(alpha = 0.85f) else tokens.textSecondary.copy(alpha = 0.35f),
                                start = Offset(center.x + cos(angle).toFloat() * innerR, center.y + sin(angle).toFloat() * innerR),
                                end = Offset(center.x + cos(angle).toFloat() * outerR, center.y + sin(angle).toFloat() * outerR),
                                strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        val sec = cal.get(Calendar.SECOND).toFloat()
                        val min = cal.get(Calendar.MINUTE).toFloat() + sec / 60f
                        val hr = (cal.get(Calendar.HOUR) % 12).toFloat() + min / 60f

                        fun handEnd(deg: Double, lenRatio: Float): Offset {
                            val rad = (deg - 90.0) * (PI / 180.0)
                            return Offset(
                                center.x + cos(rad).toFloat() * radius * lenRatio,
                                center.y + sin(rad).toFloat() * radius * lenRatio
                            )
                        }

                        // Hour hand
                        drawLine(tokens.textPrimary, center, handEnd(hr * 30.0, 0.50f), strokeWidth = 3.8.dp.toPx(), cap = StrokeCap.Round)
                        // Minute hand
                        drawLine(tokens.accent, center, handEnd(min * 6.0, 0.72f), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        // Sweeping Second hand
                        drawLine(tokens.accentSecondary, center, handEnd(sec * 6.0, 0.80f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(tokens.accent, radius = 4.dp.toPx(), center = center)
                    }
                }
                Column {
                    Text(
                        text = "$hourText:$minText",
                        color = tokens.textPrimary,
                        fontFamily = tokens.displayFont,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(dateLabel, color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text("CHRONO TITANIUM", color = tokens.textSecondary, fontSize = 9.sp, letterSpacing = 1.4.sp)
                }
            }
        }

        ClockStyle.CYBER_HUD -> {
            Column(modifier = modifier.clickable { onClick() }) {
                Text(
                    text = "SYS // ${cal.get(Calendar.WEEK_OF_YEAR)}W · $dateLabel",
                    color = tokens.accent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$hourText:$minText",
                        style = TextStyle(
                            brush = Brush.horizontalGradient(listOf(tokens.textPrimary, tokens.accent)),
                            fontFamily = tokens.displayFont,
                            fontSize = 56.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    )
                    Text(
                        text = ":$secText",
                        color = tokens.accentSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(148.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(tokens.accent, tokens.accentSecondary, Color.Transparent)))
                )
            }
        }

        ClockStyle.SPLIT_GRADIENT -> {
            Column(modifier = modifier.clickable { onClick() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = hourText,
                        style = TextStyle(
                            color = tokens.textPrimary,
                            fontFamily = tokens.displayFont,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-2.5).sp
                        )
                    )
                    Text(
                        text = ":",
                        style = TextStyle(
                            color = if (cal.get(Calendar.SECOND) % 2 == 0) tokens.accent else tokens.accent.copy(alpha = 0.3f),
                            fontSize = 56.sp,
                            fontWeight = FontWeight.Light
                        ),
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    Text(
                        text = minText,
                        style = TextStyle(
                            brush = Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary)),
                            fontFamily = tokens.displayFont,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-2.5).sp
                        )
                    )
                }
                Text(
                    text = "$dateLabel  ·  GALAXY S25 ULTRA",
                    color = tokens.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                )
            }
        }
    }
}

/**
 * Real-time scrolling CPU & RAM dual-line glowing sparkline oscilloscope graph.
 */
@Composable
fun LiveTelemetryOscilloscope(
    cpuSamples: List<Float>,
    ramSamples: List<Float>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    Canvas(modifier = modifier.fillMaxWidth().height(74.dp)) {
        val w = size.width
        val h = size.height

        // Subtle horizontal reference grid
        for (i in 1..3) {
            val y = h * (i / 4f)
            drawLine(tokens.cardBorder.copy(alpha = 0.25f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        }

        fun drawSeries(samples: List<Float>, color: Color, fill: Boolean) {
            if (samples.size < 2) return
            val stepX = w / (samples.size - 1).coerceAtLeast(1)
            val linePath = Path()
            val fillPath = Path()
            samples.forEachIndexed { idx, value ->
                val x = idx * stepX
                val y = h - (value.coerceIn(0.05f, 1f) * (h - 8.dp.toPx())) - 4.dp.toPx()
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            if (fill) {
                fillPath.lineTo(w, h)
                fillPath.close()
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.26f), Color.Transparent))
                )
            }
            drawPath(
                path = linePath,
                color = color,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        drawSeries(ramSamples, tokens.accentSecondary, fill = false)
        drawSeries(cpuSamples, tokens.accent, fill = true)
    }
}

/**
 * 16-bar animated harmonic spectrum visualizer for Music & Ambient Focus Soundscapes.
 */
@Composable
fun LiveMusicSpectrumBars(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    val infinite = rememberInfiniteTransition(label = "spectrum16")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "specPhase"
    )

    Row(
        modifier = modifier.height(26.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        for (i in 0 until 14) {
            val wave = if (active) {
                0.28f + 0.72f * ((sin(phase * 2.0 + i * 0.75) * 0.5 + 0.5) * (cos(phase + i * 0.45) * 0.4 + 0.6)).toFloat()
            } else {
                0.18f + 0.14f * ((sin(i * 0.8) * 0.5 + 0.5).toFloat())
            }
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((26f * wave).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(tokens.accent, tokens.accentSecondary))
                    )
            )
        }
    }
}
