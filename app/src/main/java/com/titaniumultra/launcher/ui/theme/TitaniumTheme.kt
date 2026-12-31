package com.titaniumultra.launcher.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AccentPreset
import com.titaniumultra.launcher.data.ThemeMode

data class TitaniumVisualTokens(
    val scrimBaseColor: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val glassSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val isLight: Boolean
)

val LocalTitaniumTokens = staticCompositionLocalOf {
    TitaniumVisualTokens(
        scrimBaseColor = Color(0xFF000000),
        cardSurface = Color(0xB312141A),
        cardBorder = Color(0x2EFFFFFF),
        glassSurface = Color(0xD9101319),
        textPrimary = Color(0xFFF3F5FA),
        textSecondary = Color(0xFFA0A8B8),
        accent = Color(0xFF7CC4FA),
        isLight = false
    )
}

private val TitaniumTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraLight,
        fontSize = 64.sp,
        letterSpacing = (-2.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 26.sp,
        letterSpacing = (-0.5).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.15.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun TitaniumUltraTheme(
    themeMode: ThemeMode,
    accentPreset: AccentPreset,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val presetAccent = Color(accentPreset.colorHex)

    val colorScheme = when (themeMode) {
        ThemeMode.MATERIAL_YOU -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(context)
            } else {
                darkColorScheme(primary = presetAccent)
            }
        }
        ThemeMode.PAPER_LIGHT -> lightColorScheme(
            primary = Color(0xFF1A56DB),
            background = Color(0xFFF6F7FA),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFECEFF4),
            onBackground = Color(0xFF0E1117),
            onSurface = Color(0xFF0E1117),
            onSurfaceVariant = Color(0xFF4C566A)
        )
        ThemeMode.OBSIDIAN_SLATE -> darkColorScheme(
            primary = presetAccent,
            background = Color(0xFF0D1117),
            surface = Color(0xFF161B22),
            surfaceVariant = Color(0xFF21262D),
            onBackground = Color(0xFFF0F6FC),
            onSurface = Color(0xFFF0F6FC),
            onSurfaceVariant = Color(0xFF8B949E)
        )
        ThemeMode.EMERALD_CARBON -> darkColorScheme(
            primary = Color(0xFF4ADE80),
            background = Color(0xFF000000),
            surface = Color(0xFF0A120E),
            surfaceVariant = Color(0xFF121F18),
            onBackground = Color(0xFFECFDF5),
            onSurface = Color(0xFFECFDF5),
            onSurfaceVariant = Color(0xFF86EFAC)
        )
        ThemeMode.TITANIUM_OLED -> darkColorScheme(
            primary = presetAccent,
            background = Color(0xFF000000),
            surface = Color(0xFF0E1015),
            surfaceVariant = Color(0xFF181C24),
            onBackground = Color(0xFFF3F5FA),
            onSurface = Color(0xFFF3F5FA),
            onSurfaceVariant = Color(0xFF9AA3B5)
        )
    }

    val effectiveAccent = when (themeMode) {
        ThemeMode.MATERIAL_YOU -> colorScheme.primary
        ThemeMode.EMERALD_CARBON -> Color(0xFF4ADE80)
        else -> presetAccent
    }

    val tokens = when (themeMode) {
        ThemeMode.PAPER_LIGHT -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFFF4F6FA),
            cardSurface = Color(0xE6FFFFFF),
            cardBorder = Color(0x1F0F172A),
            glassSurface = Color(0xF2F8FAFC),
            textPrimary = Color(0xFF0E1117),
            textSecondary = Color(0xFF526074),
            accent = effectiveAccent,
            isLight = true
        )
        ThemeMode.OBSIDIAN_SLATE -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFF0B0F17),
            cardSurface = Color(0xCC161B26),
            cardBorder = Color(0x29D8DEE9),
            glassSurface = Color(0xE6111622),
            textPrimary = Color(0xFFF0F4FA),
            textSecondary = Color(0xFF9AA6BA),
            accent = effectiveAccent,
            isLight = false
        )
        ThemeMode.EMERALD_CARBON -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFF000000),
            cardSurface = Color(0xCC0A130F),
            cardBorder = Color(0x334ADE80),
            glassSurface = Color(0xEB070E0B),
            textPrimary = Color(0xFFF0FDF4),
            textSecondary = Color(0xFF95B8A5),
            accent = effectiveAccent,
            isLight = false
        )
        ThemeMode.MATERIAL_YOU -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFF07090D),
            cardSurface = colorScheme.surfaceVariant.copy(alpha = 0.78f),
            cardBorder = colorScheme.primary.copy(alpha = 0.28f),
            glassSurface = colorScheme.surface.copy(alpha = 0.92f),
            textPrimary = colorScheme.onSurface,
            textSecondary = colorScheme.onSurfaceVariant,
            accent = effectiveAccent,
            isLight = false
        )
        ThemeMode.TITANIUM_OLED -> TitaniumVisualTokens(
            scrimBaseColor = Color(0xFF000000),
            cardSurface = Color(0xCC111319),
            cardBorder = Color(0x29E2E8F0),
            glassSurface = Color(0xEB0A0C10),
            textPrimary = Color(0xFFF5F7FB),
            textSecondary = Color(0xFF9BA4B5),
            accent = effectiveAccent,
            isLight = false
        )
    }

    CompositionLocalProvider(LocalTitaniumTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TitaniumTypography,
            content = content
        )
    }
}
