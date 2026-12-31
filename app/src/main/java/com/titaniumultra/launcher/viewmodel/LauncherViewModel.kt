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
import com.titaniumultra.launcher.data.ClockStyle
import com.titaniumultra.launcher.data.DeviceTelemetry
import com.titaniumultra.launcher.data.FontStylePreset
import com.titaniumultra.launcher.data.GestureAction
import com.titaniumultra.launcher.data.GpuShaderMode
import com.titaniumultra.launcher.data.IconShapeStyle
import com.titaniumultra.launcher.data.IconTintMode
import com.titaniumultra.launcher.data.LauncherSettings
import com.titaniumultra.launcher.data.PomodoroState
import com.titaniumultra.launcher.data.QuickNote
import com.titaniumultra.launcher.data.SettingsRepository
import com.titaniumultra.launcher.data.SketchStroke
import com.titaniumultra.launcher.data.ThemeMode
import com.titaniumultra.launcher.data.UniversalSearchResult
import com.titaniumultra.launcher.data.WeatherSnapshot
import com.titaniumultra.launcher.engine.UniversalSearchEngine
import com.titaniumultra.launcher.engine.VaultCrypto
import com.titaniumultra.launcher.shizuku.ShizukuManager
import com.titaniumultra.launcher.shizuku.ShizukuState
import com.titaniumultra.launcher.system.AmbientTrack
import com.titaniumultra.launcher.system.DeviceTelemetryProvider
import com.titaniumultra.launcher.system.SpatialAudioEngine
import com.titaniumultra.launcher.system.TitaniumAccessibilityService
import com.titaniumultra.launcher.system.UiSoundEffect
import com.titaniumultra.launcher.system.UltraWallpaperItem
import com.titaniumultra.launcher.system.WallpaperGenerator
import com.titaniumultra.launcher.system.WallpaperPreset
import com.titaniumultra.launcher.system.WallpaperVaultRepository
import com.titaniumultra.launcher.system.WeatherService
import kotlinx.coroutines.Job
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
    data object ShizukuCenter : LauncherOverlay
    data object WallpaperGallery : LauncherOverlay
    data object LauncherLockPanel : LauncherOverlay
    data object PrivateVault : LauncherOverlay
    data object Settings : LauncherOverlay
}

data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val allApps: List<AppEntry> = emptyList(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val cpuHistory: List<Float> = listOf(0.22f, 0.25f, 0.28f, 0.24f, 0.30f, 0.26f),
    val ramHistory: List<Float> = listOf(0.45f, 0.45f, 0.46f, 0.46f, 0.45f, 0.46f),
    val weather: WeatherSnapshot = WeatherSnapshot(),
    val shizukuState: ShizukuState = ShizukuState(),
    val pomodoro: PomodoroState = PomodoroState(),
    val activeAmbientTrack: AmbientTrack? = null,
    val ambientVolume: Float = 0.55f,
    val isCurrentlyDefaultHome: Boolean = false,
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
    private val shizukuManager = ShizukuManager(application)
    private val audioEngine = SpatialAudioEngine(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var packageReceiver: BroadcastReceiver? = null
    private var lastLoadedWeatherCity: String? = null
    private var pomodoroJob: Job? = null

    init {
        shizukuManager.initialize()
        observeShizuku()
        observeSettings()
        startTelemetryLoop()
        packageReceiver = appRepo.registerPackageChangeReceiver { reloadApps() }
    }

    override fun onCleared() {
        super.onCleared()
        shizukuManager.release()
        audioEngine.release()
        pomodoroJob?.cancel()
        packageReceiver?.let { runCatching { getApplication<Application>().unregisterReceiver(it) } }
    }

    private fun observeShizuku() {
        viewModelScope.launch {
            shizukuManager.state.collectLatest { st ->
                _uiState.update { it.copy(shizukuState = st) }
            }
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
                if (_uiState.value.allApps.isEmpty()) reloadApps()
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
                val snap = telemetryProvider.readTelemetry()
                val cpuNorm = (snap.cpuLoadPercent / 100f).coerceIn(0.05f, 1f)
                val ramNorm = (snap.ramUsedGb / snap.ramTotalGb.coerceAtLeast(1f)).coerceIn(0.05f, 1f)
                _uiState.update { st ->
                    st.copy(
                        telemetry = snap,
                        cpuHistory = (st.cpuHistory + cpuNorm).takeLast(24),
                        ramHistory = (st.ramHistory + ramNorm).takeLast(24)
                    )
                }
                delay(2200L)
            }
        }
    }

    fun haptic(heavy: Boolean = false) {
        if (_uiState.value.settings.enableHaptics) {
            telemetryProvider.performHaptic(heavy)
        }
    }

    fun playSound(effect: UiSoundEffect) {
        audioEngine.playSfx(effect, _uiState.value.settings.enableUiSounds)
    }

    // --- Ambient Focus Soundscapes ---
    fun toggleAmbientTrack(track: AmbientTrack) {
        haptic(false)
        playSound(UiSoundEffect.ISLAND_CHIME)
        val active = audioEngine.toggleAmbient(track)
        _uiState.update { it.copy(activeAmbientTrack = active) }
        showBanner(if (active != null) "Sonido ambiente: ${active.title}" else "Sonido ambiente detenido")
    }

    fun setAmbientVolume(vol: Float) {
        audioEngine.setAmbientVolume(vol)
        _uiState.update { it.copy(ambientVolume = vol) }
    }

    // --- 4K Bundled Wallpaper Gallery ---
    fun applyBundledWallpaper(item: UltraWallpaperItem, flags: Int) = viewModelScope.launch {
        haptic(true)
        playSound(UiSoundEffect.ISLAND_CHIME)
        showBanner("Aplicando ${item.title}...")
        val res = WallpaperVaultRepository.applyWallpaper(getApplication(), item, flags)
        showBanner(if (res.isSuccess) "Fondo 4K \"${item.title}\" aplicado" else "No se pudo aplicar el fondo")
    }

    // --- Live Focus Pomodoro ---
    fun togglePomodoro() {
        haptic(true)
        playSound(UiSoundEffect.ISLAND_CHIME)
        val current = _uiState.value.pomodoro
        if (current.isRunning) {
            pomodoroJob?.cancel()
            _uiState.update { it.copy(pomodoro = current.copy(isRunning = false)) }
            showBanner("Enfoque pausado")
        } else {
            _uiState.update { it.copy(pomodoro = current.copy(isRunning = true)) }
            pomodoroJob?.cancel()
            pomodoroJob = viewModelScope.launch {
                while (isActive && _uiState.value.pomodoro.remainingSeconds > 0) {
                    delay(1000L)
                    _uiState.update { st ->
                        val nextSec = (st.pomodoro.remainingSeconds - 1).coerceAtLeast(0)
                        st.copy(pomodoro = st.pomodoro.copy(remainingSeconds = nextSec, isRunning = nextSec > 0))
                    }
                }
                if (_uiState.value.pomodoro.remainingSeconds == 0) {
                    haptic(true)
                    playSound(UiSoundEffect.ZEN_GONG)
                    showBanner("¡Sesión de enfoque completada!")
                }
            }
            showBanner("Pomodoro activo en Isla Dinámica")
        }
    }

    // --- Shizuku God-Mode + Game Turbo ---
    fun refreshShizuku() {
        shizukuManager.refreshState()
        if (_uiState.value.shizukuState.isReady) {
            viewModelScope.launch { shizukuManager.refreshFrozenPackages() }
        }
    }

    fun requestShizukuPermission() {
        haptic(true)
        playSound(UiSoundEffect.SHIZUKU_BOOST)
        shizukuManager.requestPermission()
    }

    fun openShizukuApp() = telemetryProvider.openShizukuApp()

    fun checkDefaultHomeStatus(): Boolean {
        val app = getApplication<Application>()
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
            addCategory(android.content.Intent.CATEGORY_HOME)
        }
        val resolved = app.packageManager.resolveActivity(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        val isSelf = resolved?.activityInfo?.packageName == app.packageName
        _uiState.update { it.copy(isCurrentlyDefaultHome = isSelf) }
        return isSelf
    }

    fun enforceLockOnResumeIfEnabled() {
        val isSelf = checkDefaultHomeStatus()
        val settings = _uiState.value.settings
        if (settings.launcherLockEnabled && !isSelf && _uiState.value.shizukuState.isReady) {
            viewModelScope.launch {
                shizukuManager.lockAsDefaultLauncher(settings.launcherFreezeSamsungHome)
                checkDefaultHomeStatus()
            }
        }
    }

    fun setLauncherLock(enabled: Boolean, onNeedSystemRoleDialog: () -> Unit) = viewModelScope.launch {
        haptic(true)
        playSound(if (enabled) UiSoundEffect.SHIZUKU_BOOST else UiSoundEffect.TAP)
        val freeze = if (enabled) _uiState.value.settings.launcherFreezeSamsungHome else false
        settingsRepo.updateLauncherLock(enabled, freeze)

        if (enabled) {
            if (_uiState.value.shizukuState.isReady) {
                val res = shizukuManager.lockAsDefaultLauncher(freeze)
                checkDefaultHomeStatus()
                showBanner(res.getOrElse { "Activa el launcher como predeterminado" })
            } else {
                onNeedSystemRoleDialog()
                showBanner("Selecciona Lumina Ultra como app de inicio fija")
            }
        } else {
            if (_uiState.value.shizukuState.isReady) {
                val res = shizukuManager.unlockDefaultLauncher(restoreSamsungNow = false)
                showBanner(res.getOrElse { "Modo Fijo desactivado" })
            } else {
                showBanner("Modo Fijo desactivado: ya puedes cambiar de launcher")
            }
            checkDefaultHomeStatus()
        }
    }

    fun setFreezeSamsungHome(freeze: Boolean) = viewModelScope.launch {
        haptic(true)
        val lockEnabled = if (freeze) true else _uiState.value.settings.launcherLockEnabled
        settingsRepo.updateLauncherLock(lockEnabled, freeze)
        if (_uiState.value.shizukuState.isReady) {
            if (freeze) {
                val res = shizukuManager.lockAsDefaultLauncher(freezeSamsungHome = true)
                showBanner(res.getOrElse { "No se pudo congelar One UI Home" })
            } else {
                val res = shizukuManager.unlockDefaultLauncher(restoreSamsungNow = false)
                if (lockEnabled) shizukuManager.lockAsDefaultLauncher(freezeSamsungHome = false)
                showBanner(res.getOrElse { "One UI Home reactivado" })
            }
            checkDefaultHomeStatus()
        } else {
            showBanner("Autoriza Shizuku para usar Bloqueo Total")
        }
    }

    fun switchBackToSamsungLauncher() = viewModelScope.launch {
        haptic(true)
        playSound(UiSoundEffect.TAP)
        settingsRepo.updateLauncherLock(enabled = false, freezeSamsung = false)
        if (_uiState.value.shizukuState.isReady) {
            shizukuManager.unlockDefaultLauncher(restoreSamsungNow = true)
        }
        checkDefaultHomeStatus()
        closeOverlays()
        telemetryProvider.openHomeLauncherSettings()
        showBanner("Modo Fijo desactivado · Elige Samsung One UI")
    }

    fun shizukuGameTurbo() = viewModelScope.launch {
        haptic(true)
        playSound(UiSoundEffect.SHIZUKU_BOOST)
        val res = shizukuManager.exec(
            "settings put system peak_refresh_rate 120.0 && " +
                "settings put system min_refresh_rate 120.0 && " +
                "settings put global window_animation_scale 0.5 && " +
                "settings put global transition_animation_scale 0.5 && " +
                "settings put global animator_duration_scale 0.5 && " +
                "am kill-all && pm trim-caches 512M && echo 'GAME TURBO S25 ACTIVADO (120Hz + 0.5x + RAM)'"
        )
        showBanner(res.getOrElse { "Autoriza Shizuku para activar Game Turbo" })
    }

    fun shizukuSetRefreshRate(mode: String) = viewModelScope.launch {
        haptic(true); playSound(UiSoundEffect.SHIZUKU_BOOST)
        val res = shizukuManager.setRefreshRate(mode)
        showBanner(res.getOrElse { "Activa y autoriza Shizuku primero" })
    }

    fun shizukuSetAnimScale(scale: Float) = viewModelScope.launch {
        haptic(true); playSound(UiSoundEffect.TAP)
        val res = shizukuManager.setAnimationScale(scale)
        showBanner(res.getOrElse { "Activa y autoriza Shizuku primero" })
    }

    fun shizukuSetDensity(dpi: Int?) = viewModelScope.launch {
        haptic(true); playSound(UiSoundEffect.TAP)
        val res = shizukuManager.setDensity(dpi)
        showBanner(res.getOrElse { "Activa y autoriza Shizuku primero" })
    }

    fun shizukuRamBoost() = viewModelScope.launch {
        haptic(true); playSound(UiSoundEffect.SHIZUKU_BOOST)
        val res = shizukuManager.turboRamBoost()
        showBanner(res.getOrElse { "Activa y autoriza Shizuku primero" })
    }

    fun shizukuCaptureScreenshot() = viewModelScope.launch {
        haptic(true)
        closeOverlays()
        delay(280L)
        val res = shizukuManager.captureScreenshot()
        showBanner(res.getOrElse { "Activa y autoriza Shizuku primero" })
    }

    fun shizukuForceDoze() = viewModelScope.launch {
        haptic(true); playSound(UiSoundEffect.SHIZUKU_BOOST)
        val res = shizukuManager.forceDoze()
        showBanner(res.getOrElse { "Activa y autoriza Shizuku primero" })
    }

    fun shizukuFreezeApp(packageName: String) = viewModelScope.launch {
        haptic(true); playSound(UiSoundEffect.SHIZUKU_BOOST)
        val res = shizukuManager.freezeApp(packageName)
        dismissAppContextMenu()
        if (res.isSuccess) {
            reloadApps()
            showBanner("App congelada vía Shizuku")
        } else showBanner("Autoriza Shizuku para congelar apps")
    }

    fun shizukuUnfreezeApp(packageName: String) = viewModelScope.launch {
        haptic(false); playSound(UiSoundEffect.TAP)
        val res = shizukuManager.unfreezeApp(packageName)
        if (res.isSuccess) {
            reloadApps()
            showBanner("App descongelada")
        } else showBanner("Error al descongelar")
    }

    fun shizukuForceStopApp(packageName: String) = viewModelScope.launch {
        haptic(true); playSound(UiSoundEffect.TAP)
        val res = shizukuManager.forceStopApp(packageName)
        dismissAppContextMenu()
        showBanner(if (res.isSuccess) "Proceso detenido vía Shizuku" else "Autoriza Shizuku primero")
    }

    fun shizukuExecCommand(cmd: String) = viewModelScope.launch {
        haptic(false); playSound(UiSoundEffect.TICK)
        val res = shizukuManager.exec(cmd)
        if (res.isFailure) showBanner("Conecta Shizuku para ejecutar comandos")
    }

    fun shizukuClearTerminal() = shizukuManager.clearTerminal()

    fun applyWallpaperPreset(preset: WallpaperPreset) = viewModelScope.launch {
        haptic(true); playSound(UiSoundEffect.ISLAND_CHIME)
        showBanner("Generando fondo QHD+ ${preset.title}...")
        val res = WallpaperGenerator.applyProceduralWallpaper(getApplication(), preset)
        showBanner(if (res.isSuccess) "Fondo ${preset.title} aplicado" else "No se pudo aplicar el fondo")
    }

    fun addHostedWidgetId(widgetId: Int) = viewModelScope.launch {
        settingsRepo.saveHostedWidgetIds((_uiState.value.settings.hostedWidgetIds + widgetId).distinct())
        showBanner("Widget Android agregado al Hub")
    }

    fun removeHostedWidgetId(widgetId: Int) = viewModelScope.launch {
        settingsRepo.saveHostedWidgetIds(_uiState.value.settings.hostedWidgetIds.filterNot { it == widgetId })
        showBanner("Widget eliminado")
    }

    fun mediaPlayPause() {
        haptic(true); playSound(UiSoundEffect.TAP)
        telemetryProvider.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        _uiState.update { it.copy(telemetry = it.telemetry.copy(isMusicPlaying = !it.telemetry.isMusicPlaying)) }
    }

    fun mediaNext() {
        haptic(false); playSound(UiSoundEffect.TICK)
        telemetryProvider.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        showBanner("Siguiente pista")
    }

    fun mediaPrevious() {
        haptic(false); playSound(UiSoundEffect.TICK)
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
        when (overlay) {
            LauncherOverlay.SPenAirMenu -> playSound(UiSoundEffect.ORBITAL_BLOOM)
            LauncherOverlay.ShizukuCenter -> { playSound(UiSoundEffect.SHIZUKU_BOOST); refreshShizuku() }
            else -> playSound(UiSoundEffect.TAP)
        }
        _uiState.update { state ->
            val shouldLockVault = overlay != LauncherOverlay.PrivateVault
            state.copy(
                activeOverlay = overlay,
                isVaultUnlocked = if (shouldLockVault) false else state.isVaultUnlocked,
                searchQuery = if (overlay == LauncherOverlay.UniversalSearch) "" else state.searchQuery,
                searchResult = if (overlay == LauncherOverlay.UniversalSearch) {
                    UniversalSearchEngine.search("", state.visibleApps)
                } else state.searchResult,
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
        if (_uiState.value.isSPenDetected != detected) _uiState.update { it.copy(isSPenDetected = detected) }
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
        haptic(false); playSound(UiSoundEffect.TAP)
        val launched = appRepo.launchApp(app)
        if (launched) {
            viewModelScope.launch { settingsRepo.incrementLaunchCount(app.packageName) }
            closeOverlays()
        } else showBanner("No se pudo abrir ${app.label}")
    }

    fun openAppContextMenu(app: AppEntry) {
        haptic(true); playSound(UiSoundEffect.TICK)
        _uiState.update { it.copy(selectedAppForMenu = app) }
    }

    fun dismissAppContextMenu() { _uiState.update { it.copy(selectedAppForMenu = null) } }

    fun toggleFavorite(packageName: String) {
        viewModelScope.launch {
            val current = _uiState.value.favoriteApps.map { it.packageName }.toMutableList()
            val added = if (packageName in current) { current.remove(packageName); false } else { current.add(packageName); true }
            settingsRepo.saveFavorites(current)
            dismissAppContextMenu()
            showBanner(if (added) "Fijada en inicio" else "Quitada de inicio")
        }
    }

    fun toggleHiddenInVault(packageName: String) {
        viewModelScope.launch {
            val hidden = _uiState.value.settings.hiddenPackages.toMutableSet()
            val nowHidden = if (packageName in hidden) { hidden.remove(packageName); false } else { hidden.add(packageName); true }
            settingsRepo.saveHiddenPackages(hidden)
            if (nowHidden) settingsRepo.saveFavorites(_uiState.value.settings.favoritePackages.filterNot { it == packageName })
            dismissAppContextMenu()
            showBanner(if (nowHidden) "App oculta en Bóveda Privada" else "App restaurada al cajón")
        }
    }

    fun openAppInfo(packageName: String) { dismissAppContextMenu(); appRepo.openAppInfo(packageName) }
    fun uninstallApp(packageName: String) { dismissAppContextMenu(); appRepo.uninstallApp(packageName) }
    fun openFolder(folderId: String?) { _uiState.update { it.copy(openedFolderId = folderId) } }

    fun createFolder(name: String, accentHex: Long) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val folder = AppFolder(UUID.randomUUID().toString(), trimmed, emptyList(), accentHex)
            settingsRepo.saveFolders(_uiState.value.settings.folders + folder)
            showBanner("Carpeta \"$trimmed\" creada")
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            settingsRepo.saveFolders(_uiState.value.settings.folders.filterNot { it.id == folderId })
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
            settingsRepo.saveNotes(listOf(QuickNote(UUID.randomUUID().toString(), trimmed, System.currentTimeMillis())) + _uiState.value.settings.notes)
        }
    }

    fun deleteQuickNote(noteId: String) = viewModelScope.launch {
        settingsRepo.saveNotes(_uiState.value.settings.notes.filterNot { it.id == noteId })
    }

    fun togglePinNote(noteId: String) = viewModelScope.launch {
        settingsRepo.saveNotes(_uiState.value.settings.notes.map { if (it.id == noteId) it.copy(pinned = !it.pinned) else it }.sortedByDescending { it.pinned })
    }

    fun saveSketchStrokes(strokes: List<SketchStroke>) = viewModelScope.launch { settingsRepo.saveSketchStrokes(strokes) }

    fun markVaultUnlocked() {
        playSound(UiSoundEffect.VAULT_UNLOCK)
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
        viewModelScope.launch { settingsRepo.setVaultPin(pin); showBanner("PIN guardado") }
    }

    fun setBiometricVaultEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepo.updateBiometricVaultEnabled(enabled) }

    fun toggleFlashlight() {
        haptic(true); playSound(UiSoundEffect.TAP)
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
    fun openHomeLauncherSettings() = telemetryProvider.openHomeLauncherSettings()
    fun openAccessibilitySettings() { _uiState.update { it.copy(showAccessibilityPrompt = false) }; telemetryProvider.openAccessibilitySettings() }
    fun dismissAccessibilityPrompt() { _uiState.update { it.copy(showAccessibilityPrompt = false) } }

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
        if (action != GestureAction.NONE) { haptic(false); playSound(UiSoundEffect.TICK) }
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.OPEN_DRAWER -> openOverlay(LauncherOverlay.AppDrawer)
            GestureAction.UNIVERSAL_SEARCH -> openOverlay(LauncherOverlay.UniversalSearch)
            GestureAction.SPEN_NOTE -> openOverlay(LauncherOverlay.SPenQuickNote)
            GestureAction.SPEN_MENU -> openOverlay(LauncherOverlay.SPenAirMenu)
            GestureAction.SHIZUKU_CENTER -> openOverlay(LauncherOverlay.ShizukuCenter)
            GestureAction.PRIVATE_VAULT -> openOverlay(LauncherOverlay.PrivateVault)
            GestureAction.TOGGLE_FLASHLIGHT -> toggleFlashlight()
            GestureAction.OPEN_CAMERA -> openCamera()
            GestureAction.LOCK_SCREEN -> {
                viewModelScope.launch {
                    val ok = _uiState.value.shizukuState.isReady && shizukuManager.lockScreenViaShizuku()
                    if (!ok && !TitaniumAccessibilityService.lockScreen()) _uiState.update { it.copy(showAccessibilityPrompt = true) }
                }
            }
            GestureAction.NOTIFICATIONS -> {
                viewModelScope.launch {
                    val ok = _uiState.value.shizukuState.isReady && shizukuManager.expandNotificationsViaShizuku()
                    if (!ok && !TitaniumAccessibilityService.openNotifications()) _uiState.update { it.copy(showAccessibilityPrompt = true) }
                }
            }
            GestureAction.QUICK_SETTINGS -> {
                viewModelScope.launch {
                    val ok = _uiState.value.shizukuState.isReady && shizukuManager.expandQuickSettingsViaShizuku()
                    if (!ok && !TitaniumAccessibilityService.openQuickSettings()) _uiState.update { it.copy(showAccessibilityPrompt = true) }
                }
            }
        }
    }

    fun executeQuickCommand(commandId: String) {
        when (commandId) {
            "shizuku" -> openOverlay(LauncherOverlay.ShizukuCenter)
            "ramboost" -> { closeOverlays(); shizukuRamBoost() }
            "hz120" -> { closeOverlays(); shizukuSetRefreshRate("120hz") }
            "hz60" -> { closeOverlays(); shizukuSetRefreshRate("60hz") }
            "turbo" -> { closeOverlays(); shizukuGameTurbo() }
            "screenshot" -> shizukuCaptureScreenshot()
            "focus" -> { closeOverlays(); togglePomodoro() }
            "flashlight" -> toggleFlashlight()
            "vault" -> openOverlay(LauncherOverlay.PrivateVault)
            "spen_note" -> openOverlay(LauncherOverlay.SPenQuickNote)
            "settings" -> openOverlay(LauncherOverlay.Settings)
            "wifi" -> { closeOverlays(); openWifiSettings() }
            "bluetooth" -> { closeOverlays(); openBluetoothSettings() }
            "display" -> { closeOverlays(); openDisplaySettings() }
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
    fun updateGpuShaderMode(mode: GpuShaderMode) = viewModelScope.launch { settingsRepo.updateGpuShaderMode(mode) }
    fun updateClockStyle(style: ClockStyle) = viewModelScope.launch { settingsRepo.updateClockStyle(style) }
    fun updateFontStyle(style: FontStylePreset) = viewModelScope.launch { settingsRepo.updateFontStyle(style) }
    fun updateIconTintMode(mode: IconTintMode) = viewModelScope.launch { settingsRepo.updateIconTintMode(mode) }
    fun updateAccentPreset(preset: AccentPreset) = viewModelScope.launch { settingsRepo.updateAccentPreset(preset) }
    fun updateWallpaperScrim(alpha: Float) = viewModelScope.launch { settingsRepo.updateWallpaperScrim(alpha) }

    fun updateDynamicEffects(
        aurora: Boolean? = null,
        edgeLighting: Boolean? = null,
        parallax: Boolean? = null,
        dynamicIsland: Boolean? = null,
        haptics: Boolean? = null,
        uiSounds: Boolean? = null
    ) = viewModelScope.launch {
        settingsRepo.updateDynamicEffects(aurora, edgeLighting, parallax, dynamicIsland, haptics, uiSounds)
    }

    fun updateDrawerColumns(cols: Int) = viewModelScope.launch { settingsRepo.updateDrawerColumns(cols) }
    fun updateIconSizeDp(dp: Int) = viewModelScope.launch { settingsRepo.updateIconSizeDp(dp) }
    fun updateIconShape(shape: IconShapeStyle) = viewModelScope.launch { settingsRepo.updateIconShape(shape) }
    fun updateShowAppLabels(show: Boolean) = viewModelScope.launch { settingsRepo.updateShowAppLabels(show) }
    fun updateUse24HourClock(use24h: Boolean) = viewModelScope.launch { settingsRepo.updateUse24HourClock(use24h) }
    fun updateWeatherCity(city: String) = viewModelScope.launch { settingsRepo.updateWeatherCity(city) }
    fun updateWidgetVisibility(telemetry: Boolean? = null, weather: Boolean? = null, calendar: Boolean? = null, quickControls: Boolean? = null, sPenPill: Boolean? = null) =
        viewModelScope.launch { settingsRepo.updateWidgetVisibility(telemetry, weather, calendar, quickControls, sPenPill) }
    fun updateGestures(doubleTap: GestureAction? = null, swipeDown: GestureAction? = null, swipeLeft: GestureAction? = null, swipeRight: GestureAction? = null) =
        viewModelScope.launch { settingsRepo.updateGestures(doubleTap, swipeDown, swipeLeft, swipeRight) }

    fun showBanner(message: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(statusBanner = message) }
            delay(2300L)
            _uiState.update { if (it.statusBanner == message) it.copy(statusBanner = null) else it }
        }
    }
}
