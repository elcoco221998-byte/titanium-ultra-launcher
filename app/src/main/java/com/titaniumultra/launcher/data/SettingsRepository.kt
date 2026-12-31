package com.titaniumultra.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.titaniumultra.launcher.engine.VaultCrypto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lumina_crystal_launcher_v5_prefs"
)

class SettingsRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode_v5")
        val GPU_SHADER = stringPreferencesKey("gpu_shader_v5")
        val CLOCK_STYLE = stringPreferencesKey("clock_style_v5")
        val FONT_STYLE = stringPreferencesKey("font_style_v5")
        val ICON_TINT = stringPreferencesKey("icon_tint_v5")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset_v5")
        val WALLPAPER_SCRIM = floatPreferencesKey("wallpaper_scrim_v5")
        val ENABLE_AURORA = booleanPreferencesKey("enable_aurora")
        val ENABLE_EDGE_LIGHTING = booleanPreferencesKey("enable_edge_lighting_v5")
        val ENABLE_PARALLAX = booleanPreferencesKey("enable_parallax")
        val ENABLE_DYNAMIC_ISLAND = booleanPreferencesKey("enable_dynamic_island_v5")
        val ENABLE_HAPTICS = booleanPreferencesKey("enable_haptics")
        val ENABLE_UI_SOUNDS = booleanPreferencesKey("enable_ui_sounds_v5")
        val LAUNCHER_LOCK_ENABLED = booleanPreferencesKey("launcher_lock_enabled")
        val LAUNCHER_FREEZE_SAMSUNG = booleanPreferencesKey("launcher_freeze_samsung")
        val DRAWER_COLUMNS = intPreferencesKey("drawer_columns")
        val ICON_SIZE_DP = intPreferencesKey("icon_size_dp_v5")
        val ICON_SHAPE = stringPreferencesKey("icon_shape_v5")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val SHOW_TELEMETRY = booleanPreferencesKey("show_telemetry")
        val SHOW_WEATHER = booleanPreferencesKey("show_weather")
        val SHOW_CALENDAR = booleanPreferencesKey("show_calendar")
        val SHOW_QUICK_CONTROLS = booleanPreferencesKey("show_quick_controls")
        val SHOW_SPEN_PILL = booleanPreferencesKey("show_spen_pill")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val DOUBLE_TAP = stringPreferencesKey("gesture_double_tap")
        val SWIPE_DOWN = stringPreferencesKey("gesture_swipe_down")
        val SWIPE_LEFT = stringPreferencesKey("gesture_swipe_left")
        val SWIPE_RIGHT = stringPreferencesKey("gesture_swipe_right")
        val BIOMETRIC_VAULT = booleanPreferencesKey("biometric_vault")
        val VAULT_PIN_HASH = stringPreferencesKey("vault_pin_hash")
        val VAULT_PIN_SALT = stringPreferencesKey("vault_pin_salt")
        val FAVORITES_JSON = stringPreferencesKey("favorites_json")
        val HIDDEN_JSON = stringPreferencesKey("hidden_json")
        val FOLDERS_JSON = stringPreferencesKey("folders_json")
        val NOTES_JSON = stringPreferencesKey("notes_json")
        val SKETCH_JSON = stringPreferencesKey("sketch_json")
        val LAUNCH_COUNTS_JSON = stringPreferencesKey("launch_counts_json")
        val WIDGET_IDS_JSON = stringPreferencesKey("widget_ids_json")
    }

    val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data.map { prefs ->
        LauncherSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.LUMINA_PEARL,
            gpuShaderMode = prefs[Keys.GPU_SHADER]?.let { runCatching { GpuShaderMode.valueOf(it) }.getOrNull() }
                ?: GpuShaderMode.PEARL_SILK,
            clockStyle = prefs[Keys.CLOCK_STYLE]?.let { runCatching { ClockStyle.valueOf(it) }.getOrNull() }
                ?: ClockStyle.SPLIT_GRADIENT,
            fontStyle = prefs[Keys.FONT_STYLE]?.let { runCatching { FontStylePreset.valueOf(it) }.getOrNull() }
                ?: FontStylePreset.OUTFIT_HYPERION,
            iconTintMode = prefs[Keys.ICON_TINT]?.let { runCatching { IconTintMode.valueOf(it) }.getOrNull() }
                ?: IconTintMode.ORIGINAL,
            accentPreset = prefs[Keys.ACCENT_PRESET]?.let { runCatching { AccentPreset.valueOf(it) }.getOrNull() }
                ?: AccentPreset.ROYAL_BLUE,
            wallpaperScrimAlpha = prefs[Keys.WALLPAPER_SCRIM] ?: 0.72f,
            enableAuroraBackground = prefs[Keys.ENABLE_AURORA] ?: true,
            enableEdgeLighting = prefs[Keys.ENABLE_EDGE_LIGHTING] ?: false,
            enable3DParallax = prefs[Keys.ENABLE_PARALLAX] ?: true,
            enableDynamicIsland = prefs[Keys.ENABLE_DYNAMIC_ISLAND] ?: false,
            enableHaptics = prefs[Keys.ENABLE_HAPTICS] ?: true,
            enableUiSounds = prefs[Keys.ENABLE_UI_SOUNDS] ?: true,
            launcherLockEnabled = prefs[Keys.LAUNCHER_LOCK_ENABLED] ?: false,
            launcherFreezeSamsungHome = prefs[Keys.LAUNCHER_FREEZE_SAMSUNG] ?: false,
            drawerColumns = (prefs[Keys.DRAWER_COLUMNS] ?: 4).coerceIn(3, 6),
            iconSizeDp = (prefs[Keys.ICON_SIZE_DP] ?: 56).coerceIn(42, 66),
            iconShape = prefs[Keys.ICON_SHAPE]?.let { runCatching { IconShapeStyle.valueOf(it) }.getOrNull() }
                ?: IconShapeStyle.SQUIRCLE,
            showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: true,
            use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
            showTelemetryWidget = prefs[Keys.SHOW_TELEMETRY] ?: true,
            showWeatherWidget = prefs[Keys.SHOW_WEATHER] ?: true,
            showCalendarWidget = prefs[Keys.SHOW_CALENDAR] ?: true,
            showQuickControls = prefs[Keys.SHOW_QUICK_CONTROLS] ?: true,
            showSPenPill = prefs[Keys.SHOW_SPEN_PILL] ?: true,
            weatherCity = prefs[Keys.WEATHER_CITY] ?: "Ciudad de México",
            doubleTapAction = prefs[Keys.DOUBLE_TAP]?.let { runCatching { GestureAction.valueOf(it) }.getOrNull() }
                ?: GestureAction.LOCK_SCREEN,
            swipeDownAction = prefs[Keys.SWIPE_DOWN]?.let { runCatching { GestureAction.valueOf(it) }.getOrNull() }
                ?: GestureAction.NOTIFICATIONS,
            swipeLeftAction = prefs[Keys.SWIPE_LEFT]?.let { runCatching { GestureAction.valueOf(it) }.getOrNull() }
                ?: GestureAction.NONE,
            swipeRightAction = prefs[Keys.SWIPE_RIGHT]?.let { runCatching { GestureAction.valueOf(it) }.getOrNull() }
                ?: GestureAction.NONE,
            biometricVaultEnabled = prefs[Keys.BIOMETRIC_VAULT] ?: true,
            vaultPinHash = prefs[Keys.VAULT_PIN_HASH],
            vaultPinSalt = prefs[Keys.VAULT_PIN_SALT],
            favoritePackages = decodeOrDefault(prefs[Keys.FAVORITES_JSON], emptyList()),
            hiddenPackages = decodeOrDefault(prefs[Keys.HIDDEN_JSON], emptyList<String>()).toSet(),
            folders = decodeOrDefault(prefs[Keys.FOLDERS_JSON], emptyList()),
            notes = decodeOrDefault(prefs[Keys.NOTES_JSON], emptyList()),
            sketchStrokes = decodeOrDefault(prefs[Keys.SKETCH_JSON], emptyList()),
            launchCounts = decodeOrDefault(prefs[Keys.LAUNCH_COUNTS_JSON], emptyMap()),
            hostedWidgetIds = decodeOrDefault(prefs[Keys.WIDGET_IDS_JSON], emptyList())
        )
    }

    private inline fun <reified T> decodeOrDefault(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { json.decodeFromString<T>(raw) }.getOrDefault(fallback)
    }

    suspend fun updateThemeMode(mode: ThemeMode) { context.launcherDataStore.edit { it[Keys.THEME_MODE] = mode.name } }
    suspend fun updateGpuShaderMode(mode: GpuShaderMode) { context.launcherDataStore.edit { it[Keys.GPU_SHADER] = mode.name } }
    suspend fun updateClockStyle(style: ClockStyle) { context.launcherDataStore.edit { it[Keys.CLOCK_STYLE] = style.name } }
    suspend fun updateFontStyle(style: FontStylePreset) { context.launcherDataStore.edit { it[Keys.FONT_STYLE] = style.name } }
    suspend fun updateIconTintMode(mode: IconTintMode) { context.launcherDataStore.edit { it[Keys.ICON_TINT] = mode.name } }
    suspend fun updateAccentPreset(preset: AccentPreset) { context.launcherDataStore.edit { it[Keys.ACCENT_PRESET] = preset.name } }
    suspend fun updateWallpaperScrim(alpha: Float) { context.launcherDataStore.edit { it[Keys.WALLPAPER_SCRIM] = alpha.coerceIn(0f, 1f) } }

    suspend fun updateLauncherLock(enabled: Boolean, freezeSamsung: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.LAUNCHER_LOCK_ENABLED] = enabled
            prefs[Keys.LAUNCHER_FREEZE_SAMSUNG] = freezeSamsung
        }
    }

    suspend fun updateDynamicEffects(
        aurora: Boolean? = null,
        edgeLighting: Boolean? = null,
        parallax: Boolean? = null,
        dynamicIsland: Boolean? = null,
        haptics: Boolean? = null,
        uiSounds: Boolean? = null
    ) {
        context.launcherDataStore.edit { prefs ->
            aurora?.let { prefs[Keys.ENABLE_AURORA] = it }
            edgeLighting?.let { prefs[Keys.ENABLE_EDGE_LIGHTING] = it }
            parallax?.let { prefs[Keys.ENABLE_PARALLAX] = it }
            dynamicIsland?.let { prefs[Keys.ENABLE_DYNAMIC_ISLAND] = it }
            haptics?.let { prefs[Keys.ENABLE_HAPTICS] = it }
            uiSounds?.let { prefs[Keys.ENABLE_UI_SOUNDS] = it }
        }
    }

    suspend fun updateDrawerColumns(columns: Int) { context.launcherDataStore.edit { it[Keys.DRAWER_COLUMNS] = columns.coerceIn(3, 6) } }
    suspend fun updateIconSizeDp(sizeDp: Int) { context.launcherDataStore.edit { it[Keys.ICON_SIZE_DP] = sizeDp.coerceIn(42, 66) } }
    suspend fun updateIconShape(shape: IconShapeStyle) { context.launcherDataStore.edit { it[Keys.ICON_SHAPE] = shape.name } }
    suspend fun updateShowAppLabels(show: Boolean) { context.launcherDataStore.edit { it[Keys.SHOW_APP_LABELS] = show } }
    suspend fun updateUse24HourClock(use24h: Boolean) { context.launcherDataStore.edit { it[Keys.USE_24H_CLOCK] = use24h } }

    suspend fun updateWidgetVisibility(
        telemetry: Boolean? = null,
        weather: Boolean? = null,
        calendar: Boolean? = null,
        quickControls: Boolean? = null,
        sPenPill: Boolean? = null
    ) {
        context.launcherDataStore.edit { prefs ->
            telemetry?.let { prefs[Keys.SHOW_TELEMETRY] = it }
            weather?.let { prefs[Keys.SHOW_WEATHER] = it }
            calendar?.let { prefs[Keys.SHOW_CALENDAR] = it }
            quickControls?.let { prefs[Keys.SHOW_QUICK_CONTROLS] = it }
            sPenPill?.let { prefs[Keys.SHOW_SPEN_PILL] = it }
        }
    }

    suspend fun updateWeatherCity(city: String) { context.launcherDataStore.edit { it[Keys.WEATHER_CITY] = city.trim().ifEmpty { "Ciudad de México" } } }

    suspend fun updateGestures(
        doubleTap: GestureAction? = null,
        swipeDown: GestureAction? = null,
        swipeLeft: GestureAction? = null,
        swipeRight: GestureAction? = null
    ) {
        context.launcherDataStore.edit { prefs ->
            doubleTap?.let { prefs[Keys.DOUBLE_TAP] = it.name }
            swipeDown?.let { prefs[Keys.SWIPE_DOWN] = it.name }
            swipeLeft?.let { prefs[Keys.SWIPE_LEFT] = it.name }
            swipeRight?.let { prefs[Keys.SWIPE_RIGHT] = it.name }
        }
    }

    suspend fun updateBiometricVaultEnabled(enabled: Boolean) { context.launcherDataStore.edit { it[Keys.BIOMETRIC_VAULT] = enabled } }

    suspend fun setVaultPin(pin: String) {
        val salt = VaultCrypto.generateSalt()
        val hash = VaultCrypto.hashPin(pin, salt)
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.VAULT_PIN_SALT] = salt
            prefs[Keys.VAULT_PIN_HASH] = hash
        }
    }

    suspend fun saveFavorites(packages: List<String>) { context.launcherDataStore.edit { it[Keys.FAVORITES_JSON] = json.encodeToString(packages.distinct()) } }
    suspend fun saveHiddenPackages(packages: Set<String>) { context.launcherDataStore.edit { it[Keys.HIDDEN_JSON] = json.encodeToString(packages.toList()) } }
    suspend fun saveFolders(folders: List<AppFolder>) { context.launcherDataStore.edit { it[Keys.FOLDERS_JSON] = json.encodeToString(folders) } }
    suspend fun saveNotes(notes: List<QuickNote>) { context.launcherDataStore.edit { it[Keys.NOTES_JSON] = json.encodeToString(notes) } }
    suspend fun saveSketchStrokes(strokes: List<SketchStroke>) { context.launcherDataStore.edit { it[Keys.SKETCH_JSON] = json.encodeToString(strokes) } }
    suspend fun saveHostedWidgetIds(ids: List<Int>) { context.launcherDataStore.edit { it[Keys.WIDGET_IDS_JSON] = json.encodeToString(ids.distinct()) } }

    suspend fun incrementLaunchCount(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeOrDefault(prefs[Keys.LAUNCH_COUNTS_JSON], emptyMap<String, Int>()).toMutableMap()
            current[packageName] = (current[packageName] ?: 0) + 1
            prefs[Keys.LAUNCH_COUNTS_JSON] = json.encodeToString(current)
        }
    }
}
