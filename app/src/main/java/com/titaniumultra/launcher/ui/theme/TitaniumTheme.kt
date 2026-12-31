package com.titaniumultra.launcher.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.R
import com.titaniumultra.launcher.data.AccentPreset
import com.titaniumultra.launcher.data.FontStylePreset
import com.titaniumultra.launcher.data.ThemeMode

data class TitaniumVisualTokens(
    val scrimBaseColor: Color,
    val cardSurface: Color,
    val cardSurfaceElevated: Color,
    val cardBorder: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val glassSurface: Color,
    val islandSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val auroraA: Color,
    val auroraB: Color,
    val auroraC: Color,
    val isCyberHud: Boolean = false,
    val displayFont: FontFamily = FontFamily.SansSerif
)

val LocalTitaniumTokens = staticCompositionLocalOf {
    TitaniumVisualTokens(
        scrimBaseColor = Color(0xFFF3F7FF),
        cardSurface = Color(0xCCFFFFFF),
        cardSurfaceElevated = Color(0xEBFFFFFF),
        cardBorder = Color(0x1F0F172A),
        glassBorderTop = Color(0xFFFFFFFF),
        glassBorderBottom = Color(0x262563EB),
        glassSurface = Color(0xF5F6F9FF),
        islandSurface = Color(0xF5FFFFFF),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        accent = Color(0xFF2563EB),
        accentSecondary = Color(0xFF0EA5E9),
        auroraA = Color(0xFFBFDBFE),
        auroraB = Color(0xFFE0E7FF),
        auroraC = Color(0xFFFCE7F3)
    )
}

private fun fontFamilyFor(preset: FontStylePreset): FontFamily = when (preset) {
    FontStylePreset.OUTFIT_HYPERION -> FontFamily(Font(R.font.outfit))
    FontStylePreset.SPACE_GROTESK -> FontFamily(Font(R.font.space_grotesk))
    FontStylePreset.ORBITRON_CYBER -> FontFamily(Font(R.font.orbitron))
    FontStylePreset.JETBRAINS_TECH -> FontFamily(Font(R.font.jetbrains_mono))
}

@Composable
fun TitaniumUltraTheme(
    themeMode: ThemeMode,
    accentPreset: AccentPreset,
    fontStyle: FontStylePreset = FontStylePreset.OUTFIT_HYPERION,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val presetAccent = Color(accentPreset.colorHex)
    val chosenFont = remember(fontStyle) { fontFamilyFor(fontStyle) }

    val dynamicScheme = if (themeMode == ThemeMode.MATERIAL_YOU_LIGHT && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicLightColorScheme(context)
    } else null

    val baseTokens = when (themeMode) {
        ThemeMode.SKY_DAYLIGHT -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFFEFF8FF),
            cardSurface = Color(0xCCFFFFFF),
            cardSurfaceElevated = Color(0xF0FFFFFF),
            cardBorder = Color(0x220284C7),
            glassBorderTop = Color(0xFFFFFFFF),
            glassBorderBottom = Color(0x330EA5E9),
            glassSurface = Color(0xF5F0F9FF),
            islandSurface = Color(0xF7FFFFFF),
            textPrimary = Color(0xFF0C1E35),
            textSecondary = Color(0xFF476282),
            accent = presetAccent,
            accentSecondary = Color(0xFF38BDF8),
            auroraA = Color(0xFFBAE6FD),
            auroraB = Color(0xFFE0F2FE),
            auroraC = Color(0xFFC7D2FE)
        )
        ThemeMode.SUNRISE_CORAL -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFFFFF8F3),
            cardSurface = Color(0xD4FFFFFF),
            cardSurfaceElevated = Color(0xF2FFFFFF),
            cardBorder = Color(0x24EA580C),
            glassBorderTop = Color(0xFFFFFFFF),
            glassBorderBottom = Color(0x33FB923C),
            glassSurface = Color(0xF5FFF7F0),
            islandSurface = Color(0xF7FFFFFF),
            textPrimary = Color(0xFF27150C),
            textSecondary = Color(0xFF785745),
            accent = Color(0xFFEA580C),
            accentSecondary = Color(0xFFF43F5E),
            auroraA = Color(0xFFFED7AA),
            auroraB = Color(0xFFFECDD3),
            auroraC = Color(0xFFFEF08A)
        )
        ThemeMode.MINT_BREEZE -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFFF0FDF8),
            cardSurface = Color(0xD4FFFFFF),
            cardSurfaceElevated = Color(0xF2FFFFFF),
            cardBorder = Color(0x24059669),
            glassBorderTop = Color(0xFFFFFFFF),
            glassBorderBottom = Color(0x3310B981),
            glassSurface = Color(0xF5ECFDF5),
            islandSurface = Color(0xF7FFFFFF),
            textPrimary = Color(0xFF06281E),
            textSecondary = Color(0xFF3F6A5D),
            accent = Color(0xFF059669),
            accentSecondary = Color(0xFF0EA5E9),
            auroraA = Color(0xFFA7F3D0),
            auroraB = Color(0xFFBAE6FD),
            auroraC = Color(0xFFD9F99D)
        )
        ThemeMode.LAVENDER_SILK -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFFF8F5FF),
            cardSurface = Color(0xD4FFFFFF),
            cardSurfaceElevated = Color(0xF2FFFFFF),
            cardBorder = Color(0x247C3AED),
            glassBorderTop = Color(0xFFFFFFFF),
            glassBorderBottom = Color(0x33A78BFA),
            glassSurface = Color(0xF5F5F3FF),
            islandSurface = Color(0xF7FFFFFF),
            textPrimary = Color(0xFF1E1038),
            textSecondary = Color(0xFF5B4B7A),
            accent = Color(0xFF7C3AED),
            accentSecondary = Color(0xFFEC4899),
            auroraA = Color(0xFFDDD6FE),
            auroraB = Color(0xFFFBCFE8),
            auroraC = Color(0xFFBFDBFE)
        )
        ThemeMode.MATERIAL_YOU_LIGHT -> {
            val primary = dynamicScheme?.primary ?: presetAccent
            val secondary = dynamicScheme?.tertiary ?: Color(0xFF0EA5E9)
            TitaniumVisualTokens(
                scrimBaseColor = dynamicScheme?.background ?: Color(0xFFF6F8FC),
                cardSurface = (dynamicScheme?.surface ?: Color.White).copy(alpha = 0.84f),
                cardSurfaceElevated = (dynamicScheme?.surface ?: Color.White).copy(alpha = 0.94f),
                cardBorder = primary.copy(alpha = 0.22f),
                glassBorderTop = Color.White,
                glassBorderBottom = primary.copy(alpha = 0.22f),
                glassSurface = (dynamicScheme?.background ?: Color(0xFFF6F8FC)).copy(alpha = 0.96f),
                islandSurface = Color(0xF7FFFFFF),
                textPrimary = dynamicScheme?.onSurface ?: Color(0xFF0F172A),
                textSecondary = dynamicScheme?.onSurfaceVariant ?: Color(0xFF475569),
                accent = primary,
                accentSecondary = secondary,
                auroraA = dynamicScheme?.primaryContainer ?: Color(0xFFDBEAFE),
                auroraB = dynamicScheme?.secondaryContainer ?: Color(0xFFE0E7FF),
                auroraC = dynamicScheme?.tertiaryContainer ?: Color(0xFFFCE7F3)
            )
        }
        ThemeMode.LUMINA_PEARL -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFFF5F8FF),
            cardSurface = Color(0xD6FFFFFF),
            cardSurfaceElevated = Color(0xF2FFFFFF),
            cardBorder = Color(0x1F0F172A),
            glassBorderTop = Color(0xFFFFFFFF),
            glassBorderBottom = Color(0x282563EB),
            glassSurface = Color(0xF7F4F7FC),
            islandSurface = Color(0xF7FFFFFF),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            accent = presetAccent,
            accentSecondary = Color(0xFF0EA5E9),
            auroraA = Color(0xFFBFDBFE),
            auroraB = Color(0xFFE9D5FF),
            auroraC = Color(0xFFFDE68A)
        )
    }

    val tokens = baseTokens.copy(displayFont = chosenFont)

    val typography = remember(chosenFont) {
        Typography(
            displayLarge = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.Bold, fontSize = 68.sp, letterSpacing = (-2.5).sp),
            headlineMedium = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.SemiBold, fontSize = 24.sp),
            titleMedium = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
            bodyMedium = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.Normal, fontSize = 14.sp),
            labelMedium = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        )
    }

    val colorScheme = dynamicScheme ?: lightColorScheme(
        primary = tokens.accent,
        secondary = tokens.accentSecondary,
        background = tokens.scrimBaseColor,
        surface = Color.White,
        surfaceVariant = Color(0xFFEEF2F8),
        onPrimary = Color.White,
        onBackground = tokens.textPrimary,
        onSurface = tokens.textPrimary,
        onSurfaceVariant = tokens.textSecondary
    )

    CompositionLocalProvider(LocalTitaniumTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
