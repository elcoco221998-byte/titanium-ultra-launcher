package com.titaniumultra.launcher.data

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.serialization.Serializable

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap? = null,
    val isSystemApp: Boolean = false,
    val launchCount: Int = 0
) {
    val componentKey: String get() = "$packageName/$activityName"
}

@Serializable
data class AppFolder(
    val id: String,
    val name: String,
    val packageNames: List<String> = emptyList(),
    val accentHex: Long = 0xFF7CC4FA
)

@Serializable
data class QuickNote(
    val id: String,
    val text: String,
    val createdAtMillis: Long,
    val pinned: Boolean = false
)

@Serializable
data class SketchPoint(
    val x: Float,
    val y: Float,
    val pressure: Float = 1f
)

@Serializable
data class SketchStroke(
    val points: List<SketchPoint>,
    val colorArgb: Long = 0xFFE6E9F0,
    val strokeWidth: Float = 5f
)

enum class ThemeMode(val displayName: String, val subtitle: String) {
    TITANIUM_OLED("Titanium OLED", "Negro puro OLED + reflejos titanio"),
    OBSIDIAN_SLATE("Obsidian Slate", "Gris espacial profundo y limpio"),
    MATERIAL_YOU("Material You", "Colores dinámicos de tu fondo"),
    EMERALD_CARBON("Emerald Carbon", "OLED negro + acento esmeralda"),
    PAPER_LIGHT("Minimal Light", "Modo claro de alto contraste")
}

enum class AccentPreset(val displayName: String, val colorHex: Long) {
    TITANIUM_SILVER("Titanio", 0xFFD8DEE9),
    ICE_BLUE("Azul Hielo", 0xFF7CC4FA),
    AMBER_GOLD("Oro Ámbar", 0xFFF5B971),
    EMERALD("Esmeralda", 0xFF4ADE80),
    CORAL("Coral Pro", 0xFFFB7185),
    VIOLET("Violeta", 0xFFA78BFA)
}

enum class IconShapeStyle(val displayName: String) {
    SQUIRCLE("Squircle S25"),
    CIRCLE("Círculo"),
    ROUNDED("Cuadrado Suave"),
    TEARDROP("Gota"),
    MINIMAL("Minimal")
}

enum class GestureAction(val displayName: String) {
    NONE("Ninguna"),
    OPEN_DRAWER("Abrir cajón de apps"),
    UNIVERSAL_SEARCH("Búsqueda universal"),
    LOCK_SCREEN("Bloquear pantalla"),
    NOTIFICATIONS("Bajar notificaciones"),
    QUICK_SETTINGS("Ajustes rápidos"),
    SPEN_NOTE("Nota rápida S-Pen"),
    SPEN_MENU("Menú flotante S-Pen"),
    PRIVATE_VAULT("Abrir Bóveda Privada"),
    TOGGLE_FLASHLIGHT("Encender/Apagar linterna"),
    OPEN_CAMERA("Abrir cámara")
}

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.TITANIUM_OLED,
    val accentPreset: AccentPreset = AccentPreset.ICE_BLUE,
    val wallpaperScrimAlpha: Float = 0.72f,
    val drawerColumns: Int = 4,
    val iconSizeDp: Int = 52,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val showAppLabels: Boolean = true,
    val use24HourClock: Boolean = false,
    val showTelemetryWidget: Boolean = true,
    val showWeatherWidget: Boolean = true,
    val showCalendarWidget: Boolean = true,
    val showQuickControls: Boolean = true,
    val showSPenPill: Boolean = true,
    val weatherCity: String = "Ciudad de México",
    val doubleTapAction: GestureAction = GestureAction.LOCK_SCREEN,
    val swipeDownAction: GestureAction = GestureAction.NOTIFICATIONS,
    val swipeLeftAction: GestureAction = GestureAction.SPEN_NOTE,
    val swipeRightAction: GestureAction = GestureAction.UNIVERSAL_SEARCH,
    val biometricVaultEnabled: Boolean = true,
    val vaultPinHash: String? = null,
    val vaultPinSalt: String? = null,
    val favoritePackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val folders: List<AppFolder> = emptyList(),
    val notes: List<QuickNote> = emptyList(),
    val sketchStrokes: List<SketchStroke> = emptyList(),
    val launchCounts: Map<String, Int> = emptyMap()
)

data class DeviceTelemetry(
    val batteryPercent: Int = 85,
    val isCharging: Boolean = false,
    val chargingLabel: String = "Descargando",
    val batteryTempC: Float = 30.5f,
    val ramUsedGb: Float = 5.2f,
    val ramTotalGb: Float = 12.0f,
    val storageUsedGb: Float = 118f,
    val storageTotalGb: Float = 512f,
    val isFlashlightOn: Boolean = false
)

data class WeatherSnapshot(
    val city: String = "Ciudad de México",
    val temperatureC: Int = 22,
    val feelsLikeC: Int = 21,
    val highC: Int = 25,
    val lowC: Int = 13,
    val conditionText: String = "Despejado",
    val weatherCode: Int = 0,
    val isLive: Boolean = false,
    val updatedAtLabel: String = "Sin conexión"
)

data class QuickCommand(
    val id: String,
    val trigger: String,
    val title: String,
    val subtitle: String
)

data class UniversalSearchResult(
    val query: String,
    val mathResult: String? = null,
    val matchingCommands: List<QuickCommand> = emptyList(),
    val matchingApps: List<AppEntry> = emptyList()
)
