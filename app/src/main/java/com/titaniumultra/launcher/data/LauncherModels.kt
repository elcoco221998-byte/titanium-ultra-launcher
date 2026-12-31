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
    val accentHex: Long = 0xFF38BDF8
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
    val colorArgb: Long = 0xFF38BDF8,
    val strokeWidth: Float = 6f,
    val glow: Boolean = true
)

enum class ThemeMode(val displayName: String, val subtitle: String) {
    LIQUID_TITANIUM("Liquid Titanium", "Cristal líquido OLED + aurora azul cobalto"),
    HYPER_NEON_CYBER("Hyper Neon HUD", "Cibernético OLED + neón cian y magenta"),
    SOLAR_GOLD_ULTRA("Titanium Gold S25", "Titanio dorado ámbar + cristal champán"),
    EMERALD_MATRIX("Plasma Esmeralda", "Onda plasma esmeralda sobre OLED puro"),
    MATERIAL_YOU_GLASS("Material You Glass", "Cristal prismático con colores de tu fondo")
}

enum class GpuShaderMode(val displayName: String, val subtitle: String) {
    QUANTUM_AURORA("Quantum Fluid GPU", "Shader AGSL de fluido cuántico 120fps"),
    CYBER_VORONOI("Cyber Matrix GPU", "Shader AGSL de pulsos holográficos"),
    SOLAR_TITANIUM("Molten Titanium GPU", "Shader AGSL de metal líquido dorado"),
    BLACKHOLE_COSMOS("Event Horizon GPU", "Shader AGSL de agujero negro OLED"),
    OFF("Fondo nativo / Aurora Canvas", "Usa tu wallpaper con velo OLED")
}

enum class IconTintMode(val displayName: String) {
    ORIGINAL("Originales"),
    MONOCHROME_TITANIUM("Titanio Mono"),
    ACCENT_GLASS("Cristal Acento")
}

enum class AccentPreset(val displayName: String, val colorHex: Long) {
    ELECTRIC_CYAN("Cian Eléctrico", 0xFF38BDF8),
    TITANIUM_SILVER("Titanio Puro", 0xFFE2E8F0),
    SOLAR_GOLD("Titanio Oro", 0xFFF59E0B),
    NEON_EMERALD("Plasma Verde", 0xFF10B981),
    HYPER_MAGENTA("Neón Fucsia", 0xFFF43F5E),
    QUANTUM_VIOLET("Violeta Cuántico", 0xFFA855F7)
}

enum class IconShapeStyle(val displayName: String) {
    SQUIRCLE("Squircle S25"),
    GLASS_TILE("Cristal Pro"),
    CIRCLE("Orbe Circular"),
    NEON_RIM("Borde Neón"),
    TEARDROP("Gota Dinámica")
}

enum class GestureAction(val displayName: String) {
    NONE("Ninguna"),
    OPEN_DRAWER("Abrir cajón de apps"),
    UNIVERSAL_SEARCH("Búsqueda universal"),
    LOCK_SCREEN("Bloquear pantalla"),
    NOTIFICATIONS("Bajar notificaciones"),
    QUICK_SETTINGS("Ajustes rápidos"),
    SPEN_NOTE("S-Pen Studio"),
    SPEN_MENU("Órbita Air Command"),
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
    STACKED_EDITORIAL("Editorial Gigante"),
    ANALOG_CHRONO("Cronógrafo Titanio"),
    SPLIT_GRADIENT("Split Degradado"),
    CYBER_HUD("Cyber HUD")
}

enum class FontStylePreset(val displayName: String) {
    OUTFIT_HYPERION("Outfit Hyperion"),
    SPACE_GROTESK("Space Grotesk"),
    ORBITRON_CYBER("Orbitron Futura"),
    JETBRAINS_TECH("JetBrains Tech")
}

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.LIQUID_TITANIUM,
    val gpuShaderMode: GpuShaderMode = GpuShaderMode.QUANTUM_AURORA,
    val clockStyle: ClockStyle = ClockStyle.STACKED_EDITORIAL,
    val fontStyle: FontStylePreset = FontStylePreset.OUTFIT_HYPERION,
    val iconTintMode: IconTintMode = IconTintMode.ORIGINAL,
    val accentPreset: AccentPreset = AccentPreset.ELECTRIC_CYAN,
    val wallpaperScrimAlpha: Float = 0.62f,
    val enableAuroraBackground: Boolean = true,
    val enableEdgeLighting: Boolean = true,
    val enable3DParallax: Boolean = true,
    val enableDynamicIsland: Boolean = true,
    val enableHaptics: Boolean = true,
    val enableUiSounds: Boolean = true,
    val drawerColumns: Int = 4,
    val iconSizeDp: Int = 54,
    val iconShape: IconShapeStyle = IconShapeStyle.GLASS_TILE,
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
