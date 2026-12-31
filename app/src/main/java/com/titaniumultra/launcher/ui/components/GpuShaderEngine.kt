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

private const val SHADER_PEARL_SILK = """
    uniform float2 resolution;
    uniform float time;
    uniform float2 tilt;
    uniform float4 baseCol;
    uniform float4 colorA;
    uniform float4 colorB;
    uniform float4 colorC;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0));
        float2 p = uv * 2.0 - 1.0;
        p.x *= resolution.x / max(resolution.y, 1.0);
        p += tilt * 0.18;

        float t = time * 0.35;
        float w1 = sin(p.x * 2.2 + t + cos(p.y * 1.9 - t * 0.6)) * 0.5 + 0.5;
        float w2 = cos(p.y * 2.5 - t * 0.7 + sin(p.x * 1.8 + t * 0.5)) * 0.5 + 0.5;
        float w3 = sin((p.x - p.y) * 1.9 + t * 0.8) * 0.5 + 0.5;

        float3 col = baseCol.rgb;
        col = mix(col, colorA.rgb, smoothstep(0.25, 0.95, w1) * 0.52);
        col = mix(col, colorB.rgb, smoothstep(0.25, 0.95, w2) * 0.45);
        col = mix(col, colorC.rgb, smoothstep(0.35, 0.98, w3) * 0.30);
        return half4(col, 0.94);
    }
"""

private const val SHADER_MORNING_PRISM = """
    uniform float2 resolution;
    uniform float time;
    uniform float2 tilt;
    uniform float4 baseCol;
    uniform float4 colorA;
    uniform float4 colorB;
    uniform float4 colorC;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0));
        float2 p = uv * 2.0 - 1.0;
        p.x *= resolution.x / max(resolution.y, 1.0);
        p += tilt * 0.22;

        float t = time * 0.42;
        float d1 = exp(-length(p - float2(sin(t) * 0.45, cos(t * 0.7) * 0.5)) * 1.45);
        float d2 = exp(-length(p - float2(-cos(t * 0.8) * 0.5, sin(t * 0.6) * 0.4)) * 1.45);
        float d3 = exp(-length(p - float2(sin(t * 0.5) * 0.3, -0.55)) * 1.55);

        float3 col = baseCol.rgb;
        col = mix(col, colorA.rgb, clamp(d1 * 0.78, 0.0, 0.85));
        col = mix(col, colorB.rgb, clamp(d2 * 0.72, 0.0, 0.85));
        col = mix(col, colorC.rgb, clamp(d3 * 0.65, 0.0, 0.80));
        return half4(col, 0.94);
    }
"""

private const val SHADER_SKY_CLOUDS = """
    uniform float2 resolution;
    uniform float time;
    uniform float2 tilt;
    uniform float4 baseCol;
    uniform float4 colorA;
    uniform float4 colorB;
    uniform float4 colorC;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0));
        float2 p = uv * 2.0 - 1.0;
        p += tilt * 0.16;

        float t = time * 0.25;
        float band = sin(p.y * 3.0 + sin(p.x * 2.4 + t) * 0.9) * 0.5 + 0.5;
        float glow = smoothstep(1.3, 0.0, length(p - float2(0.0, -0.5)));

        float3 col = mix(baseCol.rgb, colorA.rgb, uv.y * 0.45);
        col = mix(col, float3(1.0, 1.0, 1.0), band * 0.48);
        col = mix(col, colorB.rgb, glow * 0.36);
        return half4(col, 0.94);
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
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            tokens.scrimBaseColor.copy(alpha = scrimAlpha),
                            tokens.auroraA.copy(alpha = scrimAlpha * 0.42f),
                            tokens.scrimBaseColor.copy(alpha = scrimAlpha)
                        )
                    )
                )
        )
        return
    }

    val shaderSource = when (shaderMode) {
        GpuShaderMode.PEARL_SILK -> SHADER_PEARL_SILK
        GpuShaderMode.MORNING_PRISM -> SHADER_MORNING_PRISM
        GpuShaderMode.SKY_CLOUDS -> SHADER_SKY_CLOUDS
        GpuShaderMode.OFF -> SHADER_PEARL_SILK
    }

    val runtimeShader = remember(shaderSource) {
        runCatching { RuntimeShader(shaderSource) }.getOrNull()
    }

    if (runtimeShader == null) {
        Box(modifier = modifier.fillMaxSize().background(tokens.scrimBaseColor.copy(alpha = scrimAlpha)))
        return
    }

    val infinite = rememberInfiniteTransition(label = "lightShaderTime")
    val timeSec by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 62.83185f,
        animationSpec = infiniteRepeatable(tween(62_832, easing = LinearEasing), RepeatMode.Restart),
        label = "tSec"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            runtimeShader.setFloatUniform("resolution", size.width, size.height)
            runtimeShader.setFloatUniform("time", timeSec)
            runtimeShader.setFloatUniform("tilt", parallaxTilt.x, parallaxTilt.y)
            runtimeShader.setFloatUniform("baseCol", tokens.scrimBaseColor.red, tokens.scrimBaseColor.green, tokens.scrimBaseColor.blue, 1f)
            runtimeShader.setFloatUniform("colorA", tokens.auroraA.red, tokens.auroraA.green, tokens.auroraA.blue, 1f)
            runtimeShader.setFloatUniform("colorB", tokens.auroraB.red, tokens.auroraB.green, tokens.auroraB.blue, 1f)
            runtimeShader.setFloatUniform("colorC", tokens.auroraC.red, tokens.auroraC.green, tokens.auroraC.blue, 1f)

            drawRect(
                brush = ShaderBrush(runtimeShader),
                alpha = scrimAlpha.coerceIn(0.18f, 0.96f)
            )
        }
    }
}

@Composable
fun OledEdgeLightingOverlay(
    enabled: Boolean,
    intensify: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val tokens = LocalTitaniumTokens.current
    val infinite = rememberInfiniteTransition(label = "edgeGlowLight")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(if (intensify) 3500 else 7000, easing = LinearEasing), RepeatMode.Restart),
        label = "edgeAngle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width * 0.5f + cos(angle) * size.width * 0.48f
        val cy = size.height * 0.5f + sin(angle) * size.height * 0.48f
        val brush = Brush.linearGradient(
            colors = listOf(
                tokens.accent.copy(alpha = if (intensify) 0.75f else 0.42f),
                tokens.accentSecondary.copy(alpha = if (intensify) 0.65f else 0.30f),
                Color.Transparent
            ),
            start = Offset(cx, cy),
            end = Offset(size.width - cx, size.height - cy)
        )
        drawRoundRect(
            brush = brush,
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
            style = Stroke(width = 3.dp.toPx())
        )
    }
}
