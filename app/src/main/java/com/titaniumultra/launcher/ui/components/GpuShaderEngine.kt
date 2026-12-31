package com.titaniumultra.launcher.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.titaniumultra.launcher.data.GpuShaderMode
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SHADER_QUANTUM_AURORA = """
    uniform float2 resolution;
    uniform float time;
    uniform float2 tilt;
    uniform float4 colorA;
    uniform float4 colorB;
    uniform float4 colorC;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0));
        float2 p = uv * 2.0 - 1.0;
        p.x *= resolution.x / max(resolution.y, 1.0);
        p += tilt * 0.22;

        float t = time * 0.45;
        float w1 = sin(p.x * 2.4 + t + cos(p.y * 2.1 - t * 0.7));
        float w2 = cos(p.y * 2.8 - t * 0.9 + sin(p.x * 1.9 + t * 0.6));
        float w3 = sin((p.x + p.y) * 2.2 + t * 1.1);
        float blend1 = smoothstep(-0.8, 0.9, w1 * 0.6 + w2 * 0.4);
        float blend2 = smoothstep(-0.7, 0.95, w2 * 0.5 + w3 * 0.5);

        float3 col = float3(0.015, 0.02, 0.045);
        col += colorA.rgb * blend1 * 0.42;
        col += colorB.rgb * blend2 * 0.36;
        col += colorC.rgb * smoothstep(0.2, 1.0, sin(length(p) * 3.0 - t * 1.3)) * 0.24;

        float vignette = smoothstep(1.55, 0.15, length(p));
        col *= (0.45 + 0.55 * vignette);
        return half4(col, 0.88);
    }
"""

private const val SHADER_CYBER_VORONOI = """
    uniform float2 resolution;
    uniform float time;
    uniform float2 tilt;
    uniform float4 colorA;
    uniform float4 colorB;
    uniform float4 colorC;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0));
        float2 p = (uv * 2.0 - 1.0);
        p.x *= resolution.x / max(resolution.y, 1.0);
        p += tilt * 0.18;

        float t = time * 0.7;
        float gridX = abs(fract(p.x * 5.0 + sin(p.y * 2.0 + t) * 0.08) - 0.5);
        float gridY = abs(fract(p.y * 5.0 + cos(p.x * 2.0 - t) * 0.08) - 0.5);
        float lines = smoothstep(0.47, 0.5, max(gridX, gridY));

        float pulse = smoothstep(0.15, 0.98, sin(length(p) * 5.5 - t * 2.4) * 0.5 + 0.5);
        float scan = smoothstep(0.92, 1.0, sin(uv.y * 18.0 - t * 3.0));

        float3 col = float3(0.01, 0.015, 0.035);
        col += colorA.rgb * lines * (0.28 + 0.45 * pulse);
        col += colorB.rgb * scan * 0.22;
        col += colorC.rgb * exp(-length(p) * 1.4) * 0.35;
        return half4(col, 0.90);
    }
"""

private const val SHADER_SOLAR_TITANIUM = """
    uniform float2 resolution;
    uniform float time;
    uniform float2 tilt;
    uniform float4 colorA;
    uniform float4 colorB;
    uniform float4 colorC;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0));
        float2 p = uv * 2.0 - 1.0;
        p.x *= resolution.x / max(resolution.y, 1.0);
        p += tilt * 0.25;

        float t = time * 0.4;
        float r = length(p);
        float wave = sin(p.x * 3.5 + sin(p.y * 3.0 + t)) * cos(p.y * 2.6 - t * 0.8);
        float ribbon = smoothstep(0.1, 0.92, abs(wave));
        float sheen = exp(-abs(p.x + p.y * 0.7 - sin(t) * 0.6) * 3.2);

        float3 col = float3(0.03, 0.022, 0.015);
        col += colorA.rgb * ribbon * 0.38;
        col += colorB.rgb * sheen * 0.44;
        col += colorC.rgb * smoothstep(1.2, 0.0, r) * 0.22;
        return half4(col, 0.88);
    }
"""

private const val SHADER_BLACKHOLE_COSMOS = """
    uniform float2 resolution;
    uniform float time;
    uniform float2 tilt;
    uniform float4 colorA;
    uniform float4 colorB;
    uniform float4 colorC;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0));
        float2 p = uv * 2.0 - 1.0;
        p.x *= resolution.x / max(resolution.y, 1.0);
        p += tilt * 0.20;

        float r = max(length(p), 0.001);
        float angle = atan(p.y, p.x);
        float t = time * 0.65;

        float ring = exp(-pow((r - 0.42) * 7.5, 2.0));
        float spiral = sin(angle * 3.0 + 4.5 / (r + 0.18) - t * 2.2) * 0.5 + 0.5;
        float horizon = smoothstep(0.24, 0.34, r);

        float3 col = float3(0.0, 0.0, 0.008);
        col += colorA.rgb * ring * (0.55 + 0.45 * spiral);
        col += colorB.rgb * exp(-r * 2.2) * spiral * 0.42;
        col += colorC.rgb * smoothstep(0.95, 0.3, r) * 0.18;
        col *= horizon;
        return half4(col, 0.92);
    }
"""

@Composable
fun GpuDynamicBackground(
    shaderMode: GpuShaderMode,
    scrimAlpha: Float,
    auroraEnabled: Boolean,
    parallaxTilt: Offset,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current

    if (shaderMode == GpuShaderMode.OFF || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        LiquidAuroraBackground(
            scrimAlpha = scrimAlpha,
            auroraEnabled = auroraEnabled,
            parallaxTilt = parallaxTilt,
            modifier = modifier
        )
        return
    }

    val shaderSource = when (shaderMode) {
        GpuShaderMode.QUANTUM_AURORA -> SHADER_QUANTUM_AURORA
        GpuShaderMode.CYBER_VORONOI -> SHADER_CYBER_VORONOI
        GpuShaderMode.SOLAR_TITANIUM -> SHADER_SOLAR_TITANIUM
        GpuShaderMode.BLACKHOLE_COSMOS -> SHADER_BLACKHOLE_COSMOS
        GpuShaderMode.OFF -> SHADER_QUANTUM_AURORA
    }

    val runtimeShader = remember(shaderSource) {
        runCatching { RuntimeShader(shaderSource) }.getOrNull()
    }

    if (runtimeShader == null) {
        LiquidAuroraBackground(scrimAlpha, auroraEnabled, parallaxTilt, modifier)
        return
    }

    val infinite = rememberInfiniteTransition(label = "gpuShaderTime")
    val timeSec by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 62.83185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 62_832, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tSec"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Wallpaper visibility layer underneath
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(tokens.scrimBaseColor.copy(alpha = (scrimAlpha * 0.65f).coerceIn(0f, 1f)))
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            runtimeShader.setFloatUniform("resolution", size.width, size.height)
            runtimeShader.setFloatUniform("time", timeSec)
            runtimeShader.setFloatUniform("tilt", parallaxTilt.x, parallaxTilt.y)
            runtimeShader.setFloatUniform("colorA", tokens.auroraA.red, tokens.auroraA.green, tokens.auroraA.blue, 1f)
            runtimeShader.setFloatUniform("colorB", tokens.auroraB.red, tokens.auroraB.green, tokens.auroraB.blue, 1f)
            runtimeShader.setFloatUniform("colorC", tokens.auroraC.red, tokens.auroraC.green, tokens.auroraC.blue, 1f)

            drawRect(
                brush = ShaderBrush(runtimeShader),
                alpha = scrimAlpha.coerceIn(0.25f, 0.96f)
            )
        }
    }
}

/**
 * Animated OLED Edge Lighting halo hugging the Galaxy S25 Ultra screen perimeter.
 */
@Composable
fun OledEdgeLightingOverlay(
    enabled: Boolean,
    intensify: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val tokens = LocalTitaniumTokens.current
    val infinite = rememberInfiniteTransition(label = "edgeGlow")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (intensify) 3200 else 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "edgeAngle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width * 0.5f + cos(angle) * size.width * 0.48f
        val cy = size.height * 0.5f + sin(angle) * size.height * 0.48f
        val brush = Brush.linearGradient(
            colors = listOf(
                tokens.accent.copy(alpha = if (intensify) 0.9f else 0.5f),
                tokens.accentSecondary.copy(alpha = if (intensify) 0.85f else 0.35f),
                Color.Transparent,
                tokens.accent.copy(alpha = if (intensify) 0.7f else 0.28f)
            ),
            start = Offset(cx, cy),
            end = Offset(size.width - cx, size.height - cy)
        )
        drawRoundRect(
            brush = brush,
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
            style = Stroke(width = if (intensify) 3.5.dp.toPx() else 2.2.dp.toPx())
        )
    }
}
