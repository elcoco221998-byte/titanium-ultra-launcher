package com.titaniumultra.launcher.viewmodel

import android.app.Application
import android.content.BroadcastReceiver
import android.net.Uri
import android.provider.Settings
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.titaniumultra.launcher.data.AccentPreset
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.data.AppFolder
import com.titaniumultra.launcher.data.AppRepository
import com.titaniumultra.launcher.data.DeviceTelemetry
import com.titaniumultra.launcher.data.GestureAction
import com.titaniumultra.launcher.data.IconShapeStyle
import com.titaniumultra.launcher.data.LauncherSettings
import com.titaniumultra.launcher.data.QuickNote
import com.titaniumultra.launcher.data.SettingsRepository
import com.titaniumultra.launcher.data.SketchStroke
import com.titaniumultra.launcher.data.ThemeMode
import com.titaniumultra.launcher.data.UniversalSearchResult
import com.titaniumultra.launcher.data.WeatherSnapshot
import com.titaniumultra.launcher.engine.UniversalSearchEngine
import com.titaniumultra.launcher.engine.VaultCrypto
import com.titaniumultra.launcher.system.DeviceTelemetryProvider
import com.titaniumultra.launcher.system.TitaniumAccessibilityService
import com.titaniumultra.launcher.system.WeatherService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface LauncherOverlay {
    data object None : LauncherOverlay
    data object AppDrawer : LauncherOverlay
    data object UniversalSearch : LauncherOverlay
    data object SPenAirMenu : LauncherOverlay
    data object SPenQuickNote : LauncherOverlay
    data object PrivateVault : LauncherOverlay
    data object Settings : LauncherOverlay
}

data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val allApps: List<AppEntry> = emptyList(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val weather: WeatherSnapshot = WeatherSnapshot(),
    val activeOverlay: LauncherOverlay = LauncherOverlay.None,
    val searchQuery: String = "",
    val searchResult: UniversalSearchResult = UniversalSearchResult(""),
    val isVaultUnlocked: Boolean = false,
    val isSPenDetected: Boolean = false,
    val selectedAppForMenu: AppEntry? = null,
    val openedFolderId: String? = null,
    val showAccessibilityPrompt: Boolean = false,
    val statusBanner: String? = null,
    val isLoadingApps: Boolean = true
) {
    val visibleApps: List<AppEntry>
        get() = allApps.filterNot { it.packageName in settings.hiddenPackages }

    val hiddenApps: List<AppEntry>
        get() = allApps.filter { it.packageName in settings.hiddenPackages }

    val dockApps: List<AppEntry>
        get() {
            val hints = listOf("dialer", "phone", "whatsapp", "messaging", "chrome", "browser", "camera")
            val picked = mutableListOf<AppEntry>()
            for (hint in hints) {
                val match = visibleApps.firstOrNull { app ->
                    app.packageName.lowercase().contains(hint) && picked.none { it.packageName == app.packageName }
                }
                if (match != null) picked.add(match)
                if (picked.size >= 4) break
            }
            if (picked.size < 4) {
                for (app in visibleApps) {
                    if (picked.none { it.packageName == app.packageName }) picked.add(app)
                    if (picked.size >= 4) break
                }
            }
            return picked
        }

    val favoriteApps: List<AppEntry>
        get() {
            val byPkg = visibleApps.associateBy { it.packageName }
            val pinned = settings.favoritePackages.mapNotNull { byPkg[it] }
            if (pinned.isNotEmpty()) return pinned
            val dockPkgs = dockApps.map { it.packageName }.toSet()
            val priorityHints = listOf(
                "gallery", "spotify", "youtube", "instagram", "notes", "gmail",
                "maps", "settings", "calendar", "play", "vending", "tiktok", "telegram", "clock"
            )
            val picked = mutableListOf<AppEntry>()
            for (hint in priorityHints) {
                val match = visibleApps.firstOrNull { app ->
                    app.packageName !in dockPkgs &&
                        app.packageName.lowercase().contains(hint) &&
                        picked.none { it.packageName == app.packageName }
                }
                if (match != null) picked.add(match)
                if (picked.size >= 8) break
            }
            if (picked.size < 8) {
                for (app in visibleApps) {
                    if (app.packageName !in dockPkgs && picked.none { it.packageName == app.packageName }) {
                        picked.add(app)
                    }
                    if (picked.size >= 8) break
                }
            }
            return picked
        }
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val appRepo = AppRepository(application)
    private val telemetryProvider = DeviceTelemetryProvider(application)
    private val weatherService = WeatherService()

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var packageReceiver: BroadcastReceiver? = null
    private var lastLoadedWeatherCity: String? = null

    init {
        observeSettings()
        startTelemetryLoop()
        packageReceiver = appRepo.registerPackageChangeReceiver {
            reloadApps()
        }
    }

    override fun onCleared() {
        super.onCleared()
        packageReceiver?.let {
            runCatching { getApplication<Application>().unregisterReceiver(it) }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepo.settingsFlow.collectLatest { settings ->
                _uiState.update { state ->
                    val updatedApps = state.allApps.map { app ->
                        app.copy(launchCount = settings.launchCounts[app.packageName] ?: 0)
                    }
                    val visible = updatedApps.filterNot { it.packageName in settings.hiddenPackages }
                    state.copy(
                        settings = settings,
                        allApps = updatedApps,
                        searchResult = UniversalSearchEngine.search(state.searchQuery, visible)
                    )
                }
                if (_uiState.value.allApps.isEmpty()) {
                    reloadApps()
                }
                if (lastLoadedWeatherCity != settings.weatherCity) {
                    lastLoadedWeatherCity = settings.weatherCity
                    refreshWeather(settings.weatherCity)
                }
            }
        }
    }

    fun reloadApps() {
        viewModelScope.launch {
            val counts = _uiState.value.settings.launchCounts
            val loaded = appRepo.loadInstalledApps(counts)
            _uiState.update { state ->
                val visible = loaded.filterNot { it.packageName in state.settings.hiddenPackages }
                state.copy(
                    allApps = loaded,
                    isLoadingApps = false,
                    searchResult = UniversalSearchEngine.search(state.searchQuery, visible)
                )
            }
        }
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (isActive) {
                val snapshot = telemetryProvider.readTelemetry()
                _uiState.update { it.copy(telemetry = snapshot) }
                delay(3500L)
            }
        }
    }

    fun haptic(heavy: Boolean = false) {
        if (_uiState.value.settings.enableHaptics) {
            telemetryProvider.performHaptic(heavy)
        }
    }

    fun mediaPlayPause() {
        haptic(true)
        telemetryProvider.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        _uiState.update { it.copy(telemetry = it.telemetry.copy(isMusicPlaying = !it.telemetry.isMusicPlaying)) }
    }

    fun mediaNext() {
        haptic(false)
        telemetryProvider.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        showBanner("Siguiente pista")
    }

    fun mediaPrevious() {
        haptic(false)
        telemetryProvider.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        showBanner("Pista anterior")
    }

    fun refreshWeather(city: String = _uiState.value.settings.weatherCity) {
        viewModelScope.launch {
            val weather = weatherService.fetchWeatherForCity(city)
            _uiState.update { it.copy(weather = weather) }
        }
    }

    fun openOverlay(overlay: LauncherOverlay) {
        haptic(false)
        _uiState.update { state ->
            val shouldLockVault = overlay != LauncherOverlay.PrivateVault
            state.copy(
                activeOverlay = overlay,
                isVaultUnlocked = if (shouldLockVault) false else state.isVaultUnlocked,
                searchQuery = if (overlay == LauncherOverlay.UniversalSearch) "" else state.searchQuery,
                searchResult = if (overlay == LauncherOverlay.UniversalSearch) {
                    UniversalSearchEngine.search("", state.visibleApps)
                } else {
                    state.searchResult
                },
                openedFolderId = null
            )
        }
    }

    fun closeOverlays() {
        _uiState.update {
            it.copy(
                activeOverlay = LauncherOverlay.None,
                isVaultUnlocked = false,
                selectedAppForMenu = null,
                openedFolderId = null,
                searchQuery = ""
            )
        }
    }

    fun onSPenDetected(detected: Boolean) {
        if (_uiState.value.isSPenDetected != detected) {
            _uiState.update { it.copy(isSPenDetected = detected) }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                searchResult = UniversalSearchEngine.search(query, state.visibleApps)
            )
        }
    }

    fun launchApp(app: AppEntry) {
        haptic(false)
        val launched = appRepo.launchApp(app)
        if (launched) {
            viewModelScope.launch {
                settingsRepo.incrementLaunchCount(app.packageName)
            }
            closeOverlays()
        } else {
            showBanner("No se pudo abrir ${app.label}")
        }
    }

    fun openAppContextMenu(app: AppEntry) {
        haptic(true)
        _uiState.update { it.copy(selectedAppForMenu = app) }
    }

    fun dismissAppContextMenu() {
        _uiState.update { it.copy(selectedAppForMenu = null) }
    }

    fun toggleFavorite(packageName: String) {
        viewModelScope.launch {
            val current = _uiState.value.favoriteApps.map { it.packageName }.toMutableList()
            val added = if (packageName in current) {
                current.remove(packageName)
                false
            } else {
                current.add(packageName)
                true
            }
            settingsRepo.saveFavorites(current)
            dismissAppContextMenu()
            showBanner(if (added) "Fijada en inicio" else "Quitada de inicio")
        }
    }

    fun toggleHiddenInVault(packageName: String) {
        viewModelScope.launch {
            val hidden = _uiState.value.settings.hiddenPackages.toMutableSet()
            val nowHidden = if (packageName in hidden) {
                hidden.remove(packageName)
                false
            } else {
                hidden.add(packageName)
                true
            }
            settingsRepo.saveHiddenPackages(hidden)
            if (nowHidden) {
                val favs = _uiState.value.settings.favoritePackages.filterNot { it == packageName }
                settingsRepo.saveFavorites(favs)
            }
            dismissAppContextMenu()
            showBanner(if (nowHidden) "App oculta en Bóveda Privada" else "App restaurada al cajón")
        }
    }

    fun openAppInfo(packageName: String) {
        dismissAppContextMenu()
        appRepo.openAppInfo(packageName)
    }

    fun uninstallApp(packageName: String) {
        dismissAppContextMenu()
        appRepo.uninstallApp(packageName)
    }

    fun openFolder(folderId: String?) {
        _uiState.update { it.copy(openedFolderId = folderId) }
    }

    fun createFolder(name: String, accentHex: Long) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val folder = AppFolder(
                id = UUID.randomUUID().toString(),
                name = trimmed,
                packageNames = emptyList(),
                accentHex = accentHex
            )
            settingsRepo.saveFolders(_uiState.value.settings.folders + folder)
            showBanner("Carpeta \"$trimmed\" creada")
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.settings.folders.filterNot { it.id == folderId }
            settingsRepo.saveFolders(updated)
            if (_uiState.value.openedFolderId == folderId) openFolder(null)
            showBanner("Carpeta eliminada")
        }
    }

    fun toggleAppInFolder(folderId: String, packageName: String) {
        viewModelScope.launch {
            val updated = _uiState.value.settings.folders.map { folder ->
                if (folder.id == folderId) {
                    val list = folder.packageNames.toMutableList()
                    if (packageName in list) list.remove(packageName) else list.add(packageName)
                    folder.copy(packageNames = list)
                } else folder
            }
            settingsRepo.saveFolders(updated)
        }
    }

    fun addQuickNote(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val note = QuickNote(
                id = UUID.randomUUID().toString(),
                text = trimmed,
                createdAtMillis = System.currentTimeMillis()
            )
            settingsRepo.saveNotes(listOf(note) + _uiState.value.settings.notes)
        }
    }

    fun deleteQuickNote(noteId: String) {
        viewModelScope.launch {
            settingsRepo.saveNotes(_uiState.value.settings.notes.filterNot { it.id == noteId })
        }
    }

    fun togglePinNote(noteId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.settings.notes.map {
                if (it.id == noteId) it.copy(pinned = !it.pinned) else it
            }.sortedByDescending { it.pinned }
            settingsRepo.saveNotes(updated)
        }
    }

    fun saveSketchStrokes(strokes: List<SketchStroke>) {
        viewModelScope.launch {
            settingsRepo.saveSketchStrokes(strokes)
        }
    }

    fun markVaultUnlocked() {
        _uiState.update { it.copy(isVaultUnlocked = true) }
    }

    fun verifyVaultPin(pin: String): Boolean {
        val s = _uiState.value.settings
        val ok = VaultCrypto.verifyPin(pin, s.vaultPinSalt, s.vaultPinHash)
        if (ok) markVaultUnlocked()
        return ok
    }

    fun setVaultPin(pin: String) {
        if (pin.length < 4) return
        viewModelScope.launch {
            settingsRepo.setVaultPin(pin)
            showBanner("PIN de Bóveda Privada guardado")
        }
    }

    fun setBiometricVaultEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.updateBiometricVaultEnabled(enabled)
        }
    }

    fun toggleFlashlight() {
        haptic(true)
        val isOn = telemetryProvider.toggleFlashlight()
        _uiState.update { it.copy(telemetry = it.telemetry.copy(isFlashlightOn = isOn)) }
        showBanner(if (isOn) "Linterna LED encendida" else "Linterna apagada")
    }

    fun openCalendar() = telemetryProvider.openCalendar()
    fun openClock() = telemetryProvider.openClock()
    fun openCamera() = telemetryProvider.openCamera()
    fun openWifiSettings() = telemetryProvider.openSystemSettings(Settings.ACTION_WIFI_SETTINGS)
    fun openBluetoothSettings() = telemetryProvider.openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
    fun openDisplaySettings() = telemetryProvider.openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS)
    fun openBatterySettings() = telemetryProvider.openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
    fun openHomeLauncherSettings() = telemetryProvider.openHomeLauncherSettings()
    fun openAccessibilitySettings() {
        _uiState.update { it.copy(showAccessibilityPrompt = false) }
        telemetryProvider.openAccessibilitySettings()
    }

    fun dismissAccessibilityPrompt() {
        _uiState.update { it.copy(showAccessibilityPrompt = false) }
    }

    fun openWebSearch(query: String, engine: String = "google") {
        val encoded = Uri.encode(query)
        val url = when (engine) {
            "youtube" -> "https://www.youtube.com/results?search_query=$encoded"
            "play" -> "https://play.google.com/store/search?q=$encoded&c=apps"
            else -> "https://www.google.com/search?q=$encoded"
        }
        telemetryProvider.openWebUrl(url)
        closeOverlays()
    }

    fun executeGesture(action: GestureAction) {
        if (action != GestureAction.NONE) haptic(false)
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.OPEN_DRAWER -> openOverlay(LauncherOverlay.AppDrawer)
            GestureAction.UNIVERSAL_SEARCH -> openOverlay(LauncherOverlay.UniversalSearch)
            GestureAction.SPEN_NOTE -> openOverlay(LauncherOverlay.SPenQuickNote)
            GestureAction.SPEN_MENU -> openOverlay(LauncherOverlay.SPenAirMenu)
            GestureAction.PRIVATE_VAULT -> openOverlay(LauncherOverlay.PrivateVault)
            GestureAction.TOGGLE_FLASHLIGHT -> toggleFlashlight()
            GestureAction.OPEN_CAMERA -> openCamera()
            GestureAction.LOCK_SCREEN -> {
                if (!TitaniumAccessibilityService.lockScreen()) {
                    _uiState.update { it.copy(showAccessibilityPrompt = true) }
                }
            }
            GestureAction.NOTIFICATIONS -> {
                if (!TitaniumAccessibilityService.openNotifications()) {
                    _uiState.update { it.copy(showAccessibilityPrompt = true) }
                }
            }
            GestureAction.QUICK_SETTINGS -> {
                if (!TitaniumAccessibilityService.openQuickSettings()) {
                    _uiState.update { it.copy(showAccessibilityPrompt = true) }
                }
            }
        }
    }

    fun executeQuickCommand(commandId: String) {
        when (commandId) {
            "flashlight" -> toggleFlashlight()
            "vault" -> openOverlay(LauncherOverlay.PrivateVault)
            "spen_note" -> openOverlay(LauncherOverlay.SPenQuickNote)
            "settings" -> openOverlay(LauncherOverlay.Settings)
            "wifi" -> {
                closeOverlays()
                openWifiSettings()
            }
            "bluetooth" -> {
                closeOverlays()
                openBluetoothSettings()
            }
            "display" -> {
                closeOverlays()
                openDisplaySettings()
            }
            "battery" -> {
                closeOverlays()
                openBatterySettings()
            }
            "theme_cycle" -> {
                val modes = ThemeMode.entries
                val next = modes[(modes.indexOf(_uiState.value.settings.themeMode) + 1) % modes.size]
                updateThemeMode(next)
                showBanner("Tema: ${next.displayName}")
            }
            "lock" -> executeGesture(GestureAction.LOCK_SCREEN)
        }
    }

    fun updateThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepo.updateThemeMode(mode) }
    fun updateAccentPreset(preset: AccentPreset) = viewModelScope.launch { settingsRepo.updateAccentPreset(preset) }
    fun updateWallpaperScrim(alpha: Float) = viewModelScope.launch { settingsRepo.updateWallpaperScrim(alpha) }

    fun updateDynamicEffects(
        aurora: Boolean? = null,
        parallax: Boolean? = null,
        dynamicIsland: Boolean? = null,
        haptics: Boolean? = null
    ) = viewModelScope.launch {
        settingsRepo.updateDynamicEffects(aurora, parallax, dynamicIsland, haptics)
    }

    fun updateDrawerColumns(cols: Int) = viewModelScope.launch { settingsRepo.updateDrawerColumns(cols) }
    fun updateIconSizeDp(dp: Int) = viewModelScope.launch { settingsRepo.updateIconSizeDp(dp) }
    fun updateIconShape(shape: IconShapeStyle) = viewModelScope.launch { settingsRepo.updateIconShape(shape) }
    fun updateShowAppLabels(show: Boolean) = viewModelScope.launch { settingsRepo.updateShowAppLabels(show) }
    fun updateUse24HourClock(use24h: Boolean) = viewModelScope.launch { settingsRepo.updateUse24HourClock(use24h) }
    fun updateWeatherCity(city: String) = viewModelScope.launch { settingsRepo.updateWeatherCity(city) }

    fun updateWidgetVisibility(
        telemetry: Boolean? = null,
        weather: Boolean? = null,
        calendar: Boolean? = null,
        quickControls: Boolean? = null,
        sPenPill: Boolean? = null
    ) = viewModelScope.launch {
        settingsRepo.updateWidgetVisibility(telemetry, weather, calendar, quickControls, sPenPill)
    }

    fun updateGestures(
        doubleTap: GestureAction? = null,
        swipeDown: GestureAction? = null,
        swipeLeft: GestureAction? = null,
        swipeRight: GestureAction? = null
    ) = viewModelScope.launch {
        settingsRepo.updateGestures(doubleTap, swipeDown, swipeLeft, swipeRight)
    }

    fun showBanner(message: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(statusBanner = message) }
            delay(2200L)
            _uiState.update { if (it.statusBanner == message) it.copy(statusBanner = null) else it }
        }
    }
}
