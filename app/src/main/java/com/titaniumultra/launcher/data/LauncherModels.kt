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
    val accentHex: Long = 0xFF2563EB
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
    val colorArgb: Long = 0xFF1E40AF,
    val strokeWidth: Float = 6f,
    val glow: Boolean = false
)

enum class ThemeMode(val displayName: String, val subtitle: String) {
    LUMINA_PEARL("Perla Cristal", "Blanco luminoso nacarado + azul cristal"),
    SKY_DAYLIGHT("Cielo S25", "Celeste cristalino limpio y refrescante"),
    SUNRISE_CORAL("Amanecer Coral", "Crema cálido solar + acento coral"),
    MINT_BREEZE("Brisa Menta", "Blanco hielo fresco + verde menta"),
    LAVENDER_SILK("Seda Lavanda", "Porcelana lila suave + violeta cristal"),
    MATERIAL_YOU_LIGHT("Material You Claro", "Colores claros dinámicos de tu fondo")
}

enum class GpuShaderMode(val displayName: String, val subtitle: String) {
    PEARL_SILK("Seda Perla GPU", "Ondas claras de cristal líquido 120fps"),
    MORNING_PRISM("Prisma Solar GPU", "Reflejos pastel luminosos con giroscopio"),
    SKY_CLOUDS("Cielo Vivo GPU", "Nubes suaves celestes en movimiento"),
    OFF("Fondo de pantalla limpio", "Muestra tu wallpaper directo con cristal")
}

enum class IconTintMode(val displayName: String) {
    ORIGINAL("Colores reales"),
    SOFT_PASTEL("Cristal suave"),
    MONOCHROME_INK("Tinta limpia")
}

enum class AccentPreset(val displayName: String, val colorHex: Long) {
    ROYAL_BLUE("Azul Cristal", 0xFF2563EB),
    SKY_AZURE("Cielo S25", 0xFF0284C7),
    SUNSET_CORAL("Coral Solar", 0xFFEA580C),
    FRESH_MINT("Menta Pro", 0xFF059669),
    ROYAL_VIOLET("Lavanda Pro", 0xFF7C3AED),
    ROSE_QUARTZ("Rosa Cuarzo", 0xFFE11D48)
}

enum class IconShapeStyle(val displayName: String) {
    SQUIRCLE("Squircle S25"),
    GLASS_TILE("Cristal Blanco"),
    CIRCLE("Círculo"),
    ROUNDED("Cuadrado Suave"),
    TEARDROP("Gota")
}

enum class GestureAction(val displayName: String) {
    NONE("Ninguna"),
    OPEN_DRAWER("Abrir cajón de apps"),
    UNIVERSAL_SEARCH("Búsqueda universal"),
    LOCK_SCREEN("Bloquear pantalla"),
    NOTIFICATIONS("Bajar notificaciones"),
    QUICK_SETTINGS("Ajustes rápidos"),
    SPEN_NOTE("Cuaderno S-Pen"),
    SPEN_MENU("Menú rápido S-Pen"),
    SHIZUKU_CENTER("Centro Shizuku Pro"),
    PRIVATE_VAULT("Abrir Bóveda Privada"),
    TOGGLE_FLASHLIGHT("Encender/Apagar linterna"),
    OPEN_CAMERA("Abrir cámara")
}

data class PomodoroState(
    val isRunning: Boolean = false,
    val remainingSeconds: Int = 25 * 60,
    val totalSeconds: Int = 25 * 60,
    val label: String = "Enfoque Pro"
) {
    val formattedTime: String
        get() = String.format(java.util.Locale.US, "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60)
}

enum class ClockStyle(val displayName: String) {
    STACKED_EDITORIAL("Limpio Editorial"),
    ANALOG_CHRONO("Reloj Analógico"),
    SPLIT_GRADIENT("Horizontal Claro"),
    MINIMAL_PILL("Compacto Pro")
}

enum class FontStylePreset(val displayName: String) {
    OUTFIT_HYPERION("Outfit Lumina"),
    SPACE_GROTESK("Space Grotesk"),
    ORBITRON_CYBER("Orbitron"),
    JETBRAINS_TECH("JetBrains Mono")
}

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.LUMINA_PEARL,
    val gpuShaderMode: GpuShaderMode = GpuShaderMode.PEARL_SILK,
    val clockStyle: ClockStyle = ClockStyle.SPLIT_GRADIENT,
    val fontStyle: FontStylePreset = FontStylePreset.OUTFIT_HYPERION,
    val iconTintMode: IconTintMode = IconTintMode.ORIGINAL,
    val accentPreset: AccentPreset = AccentPreset.ROYAL_BLUE,
    val wallpaperScrimAlpha: Float = 0.72f,
    val enableAuroraBackground: Boolean = true,
    val enableEdgeLighting: Boolean = false,
    val enable3DParallax: Boolean = true,
    val enableDynamicIsland: Boolean = false,
    val enableHaptics: Boolean = true,
    val enableUiSounds: Boolean = true,
    val launcherLockEnabled: Boolean = false,
    val launcherFreezeSamsungHome: Boolean = false,
    val drawerColumns: Int = 4,
    val iconSizeDp: Int = 56,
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
    val swipeLeftAction: GestureAction = GestureAction.NONE,
    val swipeRightAction: GestureAction = GestureAction.NONE,
    val biometricVaultEnabled: Boolean = true,
    val vaultPinHash: String? = null,
    val vaultPinSalt: String? = null,
    val favoritePackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val folders: List<AppFolder> = emptyList(),
    val notes: List<QuickNote> = emptyList(),
    val sketchStrokes: List<SketchStroke> = emptyList(),
    val launchCounts: Map<String, Int> = emptyMap(),
    val hostedWidgetIds: List<Int> = emptyList()
)

data class DeviceTelemetry(
    val batteryPercent: Int = 88,
    val isCharging: Boolean = false,
    val chargingLabel: String = "En batería",
    val batteryTempC: Float = 30.2f,
    val batteryWatts: Float = 0f,
    val batteryCurrentMa: Int = 0,
    val ramUsedGb: Float = 5.4f,
    val ramTotalGb: Float = 12.0f,
    val storageUsedGb: Float = 128f,
    val storageTotalGb: Float = 512f,
    val cpuPeakGhz: Float = 2.4f,
    val cpuLoadPercent: Int = 24,
    val netDownKbps: Float = 0f,
    val netUpKbps: Float = 0f,
    val isFlashlightOn: Boolean = false,
    val isMusicPlaying: Boolean = false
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
    val unitConversion: String? = null,
    val matchingCommands: List<QuickCommand> = emptyList(),
    val matchingApps: List<AppEntry> = emptyList()
)
