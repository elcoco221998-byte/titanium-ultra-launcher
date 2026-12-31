package com.titaniumultra.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.DeviceTelemetry
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 120fps GPU-accelerated Liquid Aurora Mesh + subtle Cyber HUD grid that shifts smoothly
 * with the S25 Ultra gyroscope 3D parallax tilt.
 */
@Composable
fun LiquidAuroraBackground(
    scrimAlpha: Float,
    auroraEnabled: Boolean,
    parallaxTilt: Offset,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    val infinite = rememberInfiniteTransition(label = "auroraFlow")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Wallpaper dimming layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(tokens.scrimBaseColor.copy(alpha = scrimAlpha))
        )

        if (auroraEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val px = parallaxTilt.x * 58f
                val py = parallaxTilt.y * 58f

                // Orb 1 — Top-left liquid glow
                val c1 = Offset(
                    x = w * (0.22f + 0.16f * cos(phase)) + px,
                    y = h * (0.18f + 0.08f * sin(phase)) + py
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.auroraA.copy(alpha = 0.36f), Color.Transparent),
                        center = c1,
                        radius = w * 0.78f * pulse
                    ),
                    radius = w * 0.78f * pulse,
                    center = c1
                )

                // Orb 2 — Mid-right plasma sweep
                val c2 = Offset(
                    x = w * (0.82f + 0.14f * sin(phase * 1.2f)) - px * 0.8f,
                    y = h * (0.48f + 0.12f * cos(phase)) + py * 0.7f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.auroraB.copy(alpha = 0.30f), Color.Transparent),
                        center = c2,
                        radius = w * 0.74f
                    ),
                    radius = w * 0.74f,
                    center = c2
                )

                // Orb 3 — Bottom dock halo
                val c3 = Offset(
                    x = w * (0.45f + 0.18f * cos(phase * 0.8f + 1.4f)) + px * 0.6f,
                    y = h * (0.88f + 0.05f * sin(phase)) - py * 0.6f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.auroraC.copy(alpha = 0.28f), Color.Transparent),
                        center = c3,
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = c3
                )

                // Tactical nano-grid for Hyper Neon HUD theme
                if (tokens.isCyberHud) {
                    val step = 76f
                    val gridColor = tokens.accent.copy(alpha = 0.07f)
                    var gx = (px * 0.4f) % step
                    while (gx < w) {
                        drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                        gx += step
                    }
                    var gy = (py * 0.4f) % step
                    while (gy < h) {
                        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                        gy += step
                    }
                }
            }
        }
    }
}

/**
 * VisionOS / One UI 8 style Liquid Glass card with specular gradient rim and subtle sheen.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevated: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = Brush.linearGradient(
        colors = if (elevated) {
            listOf(tokens.cardSurfaceElevated, tokens.cardSurface)
        } else {
            listOf(tokens.cardSurface.copy(alpha = 0.90f), tokens.cardSurface.copy(alpha = 0.72f))
        }
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(tokens.glassBorderTop, tokens.cardBorder, tokens.glassBorderBottom)
    )

    Box(
        modifier = modifier
            .then(
                if (elevated) Modifier.clip(shape) else Modifier.clip(shape)
            )
            .background(bgBrush)
            .border(1.dp, rimBrush, shape),
        content = content
    )
}

/**
 * Interactive Dynamic Titanium Island positioned cleanly under the S25 Ultra punch-hole camera.
 * Tapping morphs smoothly with spring physics into a full live Media + Hardware Control Capsule.
 */
@Composable
fun DynamicTitaniumIsland(
    telemetry: DeviceTelemetry,
    pomodoro: com.titaniumultra.launcher.data.PomodoroState,
    shizukuReady: Boolean,
    isSPenDetected: Boolean,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit,
    onTogglePomodoro: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenShizuku: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenSPenNote: () -> Unit,
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    var expanded by remember { mutableStateOf(false) }

    val eqTransition = rememberInfiniteTransition(label = "islandEq")
    val bar1 by eqTransition.animateFloat(
        initialValue = 4f, targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1"
    )
    val bar2 by eqTransition.animateFloat(
        initialValue = 12f, targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse), label = "b2"
    )
    val bar3 by eqTransition.animateFloat(
        initialValue = 6f, targetValue = 15f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "b3"
    )

    val shape = RoundedCornerShape(if (expanded) 28.dp else 999.dp)
    val borderBrush = Brush.horizontalGradient(
        listOf(
            if (shizukuReady) Color(0xFF10B981) else tokens.accent.copy(alpha = 0.75f),
            tokens.accentSecondary.copy(alpha = 0.7f)
        )
    )

    Column(
        modifier = modifier
            .clip(shape)
            .background(tokens.islandSurface)
            .border(1.1.dp, borderBrush, shape)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.74f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .clickable { expanded = !expanded }
            .padding(
                horizontal = if (expanded) 16.dp else 14.dp,
                vertical = if (expanded) 14.dp else 7.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Compact always-visible capsule header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.height(16.dp)
            ) {
                listOf(bar1, bar2, bar3).forEach { h ->
                    val actualH = if (telemetry.isMusicPlaying || pomodoro.isRunning) h else (h * 0.45f)
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(actualH.dp)
                            .clip(CircleShape)
                            .background(if (pomodoro.isRunning) Color(0xFFF59E0B) else tokens.accent)
                    )
                }
            }

            Text(
                text = when {
                    pomodoro.isRunning -> "ENFOQUE ${pomodoro.formattedTime}"
                    isSPenDetected -> "S-PEN ULTRA"
                    shizukuReady -> "SHIZUKU APEX"
                    else -> "S25 ULTRA"
                },
                color = if (pomodoro.isRunning) Color(0xFFF59E0B) else tokens.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = if (telemetry.batteryPercent <= 20) Color(0xFFF43F5E) else tokens.accent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${telemetry.batteryPercent}%",
                    color = tokens.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Media Deck + Focus Pomodoro Trigger
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(tokens.cardSurface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (telemetry.isMusicPlaying) "Audio en vivo" else "Control Multimedia",
                            color = tokens.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${String.format(java.util.Locale.US, "%.1f", telemetry.cpuPeakGhz)} GHz · ${String.format(java.util.Locale.US, "%.1f", telemetry.batteryTempC)}°C · ${String.format(java.util.Locale.US, "%.1f", telemetry.batteryWatts)}W",
                            color = tokens.textSecondary,
                            fontSize = 10.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        IslandCircleBtn(Icons.Rounded.SkipPrevious, false, onMediaPrev)
                        IslandCircleBtn(
                            if (telemetry.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            true,
                            onMediaPlayPause
                        )
                        IslandCircleBtn(Icons.Rounded.SkipNext, false, onMediaNext)
                    }
                }

                // Focus Pomodoro Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(tokens.cardSurface)
                        .clickable { onTogglePomodoro() }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (pomodoro.isRunning) "⏱ Enfoque activo: ${pomodoro.formattedTime}" else "⏱ Iniciar Pomodoro (${pomodoro.formattedTime})",
                        color = if (pomodoro.isRunning) Color(0xFFF59E0B) else tokens.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (pomodoro.isRunning) "Pausar" else "Iniciar",
                        color = tokens.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Quick Orbs Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IslandQuickOrb(
                        icon = if (telemetry.isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = "Flash",
                        active = telemetry.isFlashlightOn,
                        onClick = onToggleFlashlight
                    )
                    IslandQuickOrb(Icons.Rounded.Bolt, "Shizuku", shizukuReady) {
                        expanded = false
                        onOpenShizuku()
                    }
                    IslandQuickOrb(Icons.Rounded.Wifi, "Wi-Fi", false, onOpenWifi)
                    IslandQuickOrb(Icons.Rounded.Draw, "S-Pen", isSPenDetected) {
                        expanded = false
                        onOpenSPenNote()
                    }
                    IslandQuickOrb(Icons.Rounded.Lock, "Bóveda", false) {
                        expanded = false
                        onOpenVault()
                    }
                    IslandQuickOrb(Icons.Rounded.CameraAlt, "200MP", false) {
                        expanded = false
                        onOpenCamera()
                    }
                }
            }
        }
    }
}

@Composable
private fun IslandCircleBtn(icon: ImageVector, primary: Boolean, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = Modifier
            .size(if (primary) 36.dp else 30.dp)
            .clip(CircleShape)
            .background(if (primary) tokens.accent else tokens.cardSurfaceElevated)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (primary) Color.Black else tokens.textPrimary,
            modifier = Modifier.size(if (primary) 20.dp else 17.dp)
        )
    }
}

@Composable
private fun IslandQuickOrb(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (active) tokens.accent else tokens.cardSurface)
                .border(0.8.dp, if (active) tokens.accent else tokens.cardBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.Black else tokens.textPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = tokens.textSecondary, fontSize = 10.sp)
    }
}

/**
 * Glowing circular Neon Arc Gauge for the Command Hub Bento dashboard.
 */
@Composable
fun NeonArcGauge(
    progress: Float,
    valueText: String,
    label: String,
    subLabel: String,
    accentColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    val clamped = progress.coerceIn(0f, 1f)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(84.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val strokeWidth = 8.dp.toPx()
                val arcSize = Size(size.width, size.height)
                drawArc(
                    color = tokens.cardBorder.copy(alpha = 0.28f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(accentColor, secondaryColor, accentColor)),
                    startAngle = 135f,
                    sweepAngle = 270f * clamped,
                    useCenter = false,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = valueText,
                    color = tokens.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = label,
                    color = tokens.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Text(
            text = subLabel,
            color = tokens.textSecondary,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}
