package com.titaniumultra.launcher.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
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
    val isCyberHud: Boolean,
    val displayFont: FontFamily = FontFamily.SansSerif
)

val LocalTitaniumTokens = staticCompositionLocalOf {
    TitaniumVisualTokens(
        scrimBaseColor = Color(0xFF03050A),
        cardSurface = Color(0xA60F1624),
        cardSurfaceElevated = Color(0xCC151E30),
        cardBorder = Color(0x33FFFFFF),
        glassBorderTop = Color(0x52FFFFFF),
        glassBorderBottom = Color(0x14FFFFFF),
        glassSurface = Color(0xEB070A12),
        islandSurface = Color(0xF505070C),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8),
        accent = Color(0xFF38BDF8),
        accentSecondary = Color(0xFF818CF8),
        auroraA = Color(0xFF1D4ED8),
        auroraB = Color(0xFF0EA5E9),
        auroraC = Color(0xFF7C3AED),
        isCyberHud = false,
        displayFont = FontFamily.SansSerif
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

    val dynamicScheme = if (themeMode == ThemeMode.MATERIAL_YOU_GLASS && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context)
    } else null

    val baseTokens = when (themeMode) {
        ThemeMode.HYPER_NEON_CYBER -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFF020308),
            cardSurface = Color(0xB8080D18),
            cardSurfaceElevated = Color(0xDC0C1324),
            cardBorder = Color(0x4D22D3EE),
            glassBorderTop = Color(0x8822D3EE),
            glassBorderBottom = Color(0x44F43F5E),
            glassSurface = Color(0xF004060E),
            islandSurface = Color(0xFA03040A),
            textPrimary = Color(0xFFF0FDFA),
            textSecondary = Color(0xFF94A3B8),
            accent = presetAccent,
            accentSecondary = Color(0xFFF43F5E),
            auroraA = Color(0xFF06B6D4),
            auroraB = Color(0xFFEC4899),
            auroraC = Color(0xFF6366F1),
            isCyberHud = true
        )
        ThemeMode.SOLAR_GOLD_ULTRA -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFF090704),
            cardSurface = Color(0xB818130C),
            cardSurfaceElevated = Color(0xDC241C11),
            cardBorder = Color(0x40F59E0B),
            glassBorderTop = Color(0x70FDE68A),
            glassBorderBottom = Color(0x1FF59E0B),
            glassSurface = Color(0xF00D0A06),
            islandSurface = Color(0xFA080604),
            textPrimary = Color(0xFFFFFBEB),
            textSecondary = Color(0xFFD6C2A1),
            accent = Color(0xFFF59E0B),
            accentSecondary = Color(0xFFFB7185),
            auroraA = Color(0xFFD97706),
            auroraB = Color(0xFFEA580C),
            auroraC = Color(0xFF78350F),
            isCyberHud = false
        )
        ThemeMode.EMERALD_MATRIX -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFF020806),
            cardSurface = Color(0xB8081812),
            cardSurfaceElevated = Color(0xDC0D241C),
            cardBorder = Color(0x4010B981),
            glassBorderTop = Color(0x706EE7B7),
            glassBorderBottom = Color(0x1F059669),
            glassSurface = Color(0xF0040E0A),
            islandSurface = Color(0xFA020805),
            textPrimary = Color(0xFFECFDF5),
            textSecondary = Color(0xFF86EFAC),
            accent = Color(0xFF10B981),
            accentSecondary = Color(0xFF06B6D4),
            auroraA = Color(0xFF059669),
            auroraB = Color(0xFF0D9488),
            auroraC = Color(0xFF15803D),
            isCyberHud = false
        )
        ThemeMode.MATERIAL_YOU_GLASS -> {
            val primary = dynamicScheme?.primary ?: presetAccent
            val secondary = dynamicScheme?.tertiary ?: Color(0xFF818CF8)
            TitaniumVisualTokens(
                scrimBaseColor = Color(0xFF05070B),
                cardSurface = (dynamicScheme?.surfaceVariant ?: Color(0xFF141B29)).copy(alpha = 0.72f),
                cardSurfaceElevated = (dynamicScheme?.surfaceVariant ?: Color(0xFF1C2436)).copy(alpha = 0.88f),
                cardBorder = primary.copy(alpha = 0.34f),
                glassBorderTop = primary.copy(alpha = 0.62f),
                glassBorderBottom = secondary.copy(alpha = 0.22f),
                glassSurface = (dynamicScheme?.surface ?: Color(0xFF0B0F18)).copy(alpha = 0.94f),
                islandSurface = Color(0xF507090F),
                textPrimary = dynamicScheme?.onSurface ?: Color(0xFFF8FAFC),
                textSecondary = dynamicScheme?.onSurfaceVariant ?: Color(0xFF94A3B8),
                accent = primary,
                accentSecondary = secondary,
                auroraA = primary,
                auroraB = secondary,
                auroraC = dynamicScheme?.secondary ?: Color(0xFF3B82F6),
                isCyberHud = false
            )
        }
        ThemeMode.LIQUID_TITANIUM -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFF03050A),
            cardSurface = Color(0xAD0D1422),
            cardSurfaceElevated = Color(0xD4141E32),
            cardBorder = Color(0x36CBD5E1),
            glassBorderTop = Color(0x66FFFFFF),
            glassBorderBottom = Color(0x1A38BDF8),
            glassSurface = Color(0xED060A13),
            islandSurface = Color(0xFA04060B),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF94A3B8),
            accent = presetAccent,
            accentSecondary = Color(0xFF818CF8),
            auroraA = Color(0xFF1D4ED8),
            auroraB = Color(0xFF0EA5E9),
            auroraC = Color(0xFF7C3AED),
            isCyberHud = false
        )
    }

    val tokens = baseTokens.copy(displayFont = chosenFont)

    val typography = remember(chosenFont) {
        Typography(
            displayLarge = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.Bold, fontSize = 72.sp, letterSpacing = (-3.0).sp),
            headlineMedium = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.SemiBold, fontSize = 24.sp),
            titleMedium = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
            bodyMedium = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.Normal, fontSize = 14.sp),
            labelMedium = TextStyle(fontFamily = chosenFont, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        )
    }

    val colorScheme = dynamicScheme ?: darkColorScheme(
        primary = tokens.accent,
        secondary = tokens.accentSecondary,
        background = tokens.scrimBaseColor,
        surface = tokens.cardSurface,
        surfaceVariant = tokens.cardSurfaceElevated,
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
