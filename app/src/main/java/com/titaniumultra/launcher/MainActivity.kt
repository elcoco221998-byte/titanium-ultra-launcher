package com.titaniumultra.launcher

import android.app.Activity
import android.app.role.RoleManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.titaniumultra.launcher.system.BiometricHelper
import com.titaniumultra.launcher.system.UiSoundEffect
import com.titaniumultra.launcher.ui.components.AccessibilityPermissionDialog
import com.titaniumultra.launcher.ui.components.AppContextMenuDialog
import com.titaniumultra.launcher.ui.screens.AppDrawerOverlay
import com.titaniumultra.launcher.ui.screens.HomeScreen
import com.titaniumultra.launcher.ui.screens.LauncherLockOverlay
import com.titaniumultra.launcher.ui.screens.PrivateVaultOverlay
import com.titaniumultra.launcher.ui.screens.SPenAirCommandOverlay
import com.titaniumultra.launcher.ui.screens.SPenQuickNoteOverlay
import com.titaniumultra.launcher.ui.screens.SettingsOverlay
import com.titaniumultra.launcher.ui.screens.ShizukuControlCenterOverlay
import com.titaniumultra.launcher.ui.screens.UniversalSearchOverlay
import com.titaniumultra.launcher.ui.screens.WallpaperGalleryOverlay
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.ui.theme.TitaniumUltraTheme
import com.titaniumultra.launcher.viewmodel.LauncherOverlay
import com.titaniumultra.launcher.viewmodel.LauncherViewModel

class MainActivity : FragmentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private lateinit var appWidgetManager: AppWidgetManager
    private lateinit var appWidgetHost: AppWidgetHost
    private var pendingWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    private val roleHomeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.checkDefaultHomeStatus()
    }

    private val configureWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val widgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId) ?: pendingWidgetId
        if (result.resultCode == Activity.RESULT_OK && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            viewModel.addHostedWidgetId(widgetId)
        } else if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            appWidgetHost.deleteAppWidgetId(widgetId)
        }
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    }

    private val pickWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val widgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId) ?: pendingWidgetId
        if (result.resultCode == Activity.RESULT_OK && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            val info = appWidgetManager.getAppWidgetInfo(widgetId)
            if (info?.configure != null) {
                val cfgIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                    component = info.configure
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                }
                runCatching { configureWidgetLauncher.launch(cfgIntent) }.onFailure {
                    viewModel.addHostedWidgetId(widgetId)
                }
            } else {
                viewModel.addHostedWidgetId(widgetId)
            }
        } else if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            appWidgetHost.deleteAppWidgetId(widgetId)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Bright Light status & navigation bars with crisp dark icons
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        appWidgetManager = AppWidgetManager.getInstance(applicationContext)
        appWidgetHost = AppWidgetHost(applicationContext, APPWIDGET_HOST_ID)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            TitaniumUltraTheme(
                themeMode = uiState.settings.themeMode,
                accentPreset = uiState.settings.accentPreset,
                fontStyle = uiState.settings.fontStyle
            ) {
                TitaniumLauncherRoot(
                    activity = this,
                    viewModel = viewModel,
                    appWidgetHost = appWidgetHost,
                    appWidgetManager = appWidgetManager,
                    onRequestRoleHome = ::requestHomeRole,
                    onRequestAddWidget = ::launchWidgetPicker,
                    onRemoveHostedWidget = { id ->
                        appWidgetHost.deleteAppWidgetId(id)
                        viewModel.removeHostedWidgetId(id)
                    }
                )
            }
        }
    }

    private fun requestHomeRole() {
        val rm = getSystemService(RoleManager::class.java)
        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
            runCatching {
                roleHomeLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
            }.onFailure {
                viewModel.openHomeLauncherSettings()
            }
        } else {
            viewModel.openHomeLauncherSettings()
        }
    }

    private fun launchWidgetPicker() {
        val allocatedId = appWidgetHost.allocateAppWidgetId()
        pendingWidgetId = allocatedId
        val pickIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, allocatedId)
        }
        runCatching { pickWidgetLauncher.launch(pickIntent) }.onFailure {
            appWidgetHost.deleteAppWidgetId(allocatedId)
            viewModel.showBanner("No se pudo abrir el selector de widgets")
        }
    }

    override fun onStart() {
        super.onStart()
        runCatching { appWidgetHost.startListening() }
    }

    override fun onStop() {
        super.onStop()
        runCatching { appWidgetHost.stopListening() }
    }

    override fun onResume() {
        super.onResume()
        viewModel.reloadApps()
        viewModel.refreshShizuku()
        viewModel.enforceLockOnResumeIfEnabled()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        val isStylus = (0 until ev.pointerCount).any { idx ->
            val type = ev.getToolType(idx)
            type == MotionEvent.TOOL_TYPE_STYLUS || type == MotionEvent.TOOL_TYPE_ERASER
        }
        viewModel.onSPenDetected(isStylus)
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        val isStylusHover = (0 until ev.pointerCount).any { idx ->
            val type = ev.getToolType(idx)
            type == MotionEvent.TOOL_TYPE_STYLUS || type == MotionEvent.TOOL_TYPE_ERASER
        }
        if (isStylusHover) viewModel.onSPenDetected(true)
        return super.dispatchGenericMotionEvent(ev)
    }

    companion object {
        private const val APPWIDGET_HOST_ID = 2505
    }
}

@Composable
private fun TitaniumLauncherRoot(
    activity: FragmentActivity,
    viewModel: LauncherViewModel,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onRequestRoleHome: () -> Unit,
    onRequestAddWidget: () -> Unit,
    onRemoveHostedWidget: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tokens = LocalTitaniumTokens.current
    val canUseBiometric = BiometricHelper.canAuthenticate(activity)

    BackHandler(enabled = true) {
        when {
            uiState.selectedAppForMenu != null -> viewModel.dismissAppContextMenu()
            uiState.openedFolderId != null -> viewModel.openFolder(null)
            uiState.activeOverlay != LauncherOverlay.None -> viewModel.closeOverlays()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HomeScreen(
            uiState = uiState,
            appWidgetHost = appWidgetHost,
            appWidgetManager = appWidgetManager,
            onRequestAddWidget = onRequestAddWidget,
            onRemoveHostedWidget = onRemoveHostedWidget,
            onLaunchApp = viewModel::launchApp,
            onLongPressApp = viewModel::openAppContextMenu,
            onOpenOverlay = viewModel::openOverlay,
            onOpenFolderInDrawer = { folderId ->
                viewModel.openOverlay(LauncherOverlay.AppDrawer)
                viewModel.openFolder(folderId)
            },
            onExecuteGesture = viewModel::executeGesture,
            onToggleFlashlight = viewModel::toggleFlashlight,
            onTogglePomodoro = viewModel::togglePomodoro,
            onShizukuGameTurbo = viewModel::shizukuGameTurbo,
            onToggleAmbient = viewModel::toggleAmbientTrack,
            onAmbientVolumeChange = viewModel::setAmbientVolume,
            onRefreshWeather = { viewModel.refreshWeather() },
            onOpenCalendar = viewModel::openCalendar,
            onOpenClock = viewModel::openClock,
            onOpenCamera = viewModel::openCamera,
            onOpenWifi = viewModel::openWifiSettings,
            onOpenBluetooth = viewModel::openBluetoothSettings,
            onOpenDisplay = viewModel::openDisplaySettings,
            onMediaPlayPause = viewModel::mediaPlayPause,
            onMediaPrev = viewModel::mediaPrevious,
            onMediaNext = viewModel::mediaNext
        )

        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.AppDrawer,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
        ) {
            AppDrawerOverlay(
                uiState = uiState,
                onLaunchApp = viewModel::launchApp,
                onLongPressApp = viewModel::openAppContextMenu,
                onCreateFolder = viewModel::createFolder,
                onDeleteFolder = viewModel::deleteFolder,
                onOpenFolder = viewModel::openFolder,
                onOpenVault = { viewModel.openOverlay(LauncherOverlay.PrivateVault) },
                onOpenSettings = { viewModel.openOverlay(LauncherOverlay.Settings) },
                onScrubTick = { viewModel.haptic(false); viewModel.playSound(UiSoundEffect.TICK) },
                onClose = viewModel::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.UniversalSearch,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            UniversalSearchOverlay(
                uiState = uiState,
                onQueryChange = viewModel::updateSearchQuery,
                onLaunchApp = viewModel::launchApp,
                onLongPressApp = viewModel::openAppContextMenu,
                onExecuteCommand = viewModel::executeQuickCommand,
                onWebSearch = viewModel::openWebSearch,
                onCopyFeedback = viewModel::showBanner,
                onClose = viewModel::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.SPenAirMenu,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            SPenAirCommandOverlay(
                isSPenDetected = uiState.isSPenDetected,
                onSelectOverlay = viewModel::openOverlay,
                onToggleFlashlight = viewModel::toggleFlashlight,
                onOpenCamera = viewModel::openCamera,
                onClose = viewModel::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.SPenQuickNote,
            enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
        ) {
            SPenQuickNoteOverlay(
                notes = uiState.settings.notes,
                savedStrokes = uiState.settings.sketchStrokes,
                onAddNote = viewModel::addQuickNote,
                onDeleteNote = viewModel::deleteQuickNote,
                onTogglePinNote = viewModel::togglePinNote,
                onSaveStrokes = viewModel::saveSketchStrokes,
                onClose = viewModel::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.ShizukuCenter,
            enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
        ) {
            ShizukuControlCenterOverlay(
                uiState = uiState,
                onRequestPermission = viewModel::requestShizukuPermission,
                onOpenShizukuApp = viewModel::openShizukuApp,
                onRefreshState = viewModel::refreshShizuku,
                onSetRefreshRate = viewModel::shizukuSetRefreshRate,
                onSetAnimScale = viewModel::shizukuSetAnimScale,
                onSetDensity = viewModel::shizukuSetDensity,
                onRamBoost = viewModel::shizukuRamBoost,
                onCaptureScreenshot = viewModel::shizukuCaptureScreenshot,
                onForceDoze = viewModel::shizukuForceDoze,
                onFreezeApp = viewModel::shizukuFreezeApp,
                onUnfreezeApp = viewModel::shizukuUnfreezeApp,
                onForceStopApp = viewModel::shizukuForceStopApp,
                onExecCommand = viewModel::shizukuExecCommand,
                onClearTerminal = viewModel::shizukuClearTerminal,
                onClose = viewModel::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.WallpaperGallery,
            enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
        ) {
            WallpaperGalleryOverlay(
                onApplyWallpaper = viewModel::applyBundledWallpaper,
                onClose = viewModel::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.LauncherLockPanel,
            enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
        ) {
            LauncherLockOverlay(
                uiState = uiState,
                onToggleLauncherLock = { enabled -> viewModel.setLauncherLock(enabled, onRequestRoleHome) },
                onToggleFreezeSamsung = viewModel::setFreezeSamsungHome,
                onRequestRoleHome = onRequestRoleHome,
                onSwitchBackToSamsung = viewModel::switchBackToSamsungLauncher,
                onOpenHomeSettings = viewModel::openHomeLauncherSettings,
                onOpenShizuku = { viewModel.openOverlay(LauncherOverlay.ShizukuCenter) },
                onClose = viewModel::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.PrivateVault,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            PrivateVaultOverlay(
                uiState = uiState,
                canUseBiometric = canUseBiometric,
                onRequestBiometricUnlock = {
                    BiometricHelper.promptVaultUnlock(
                        activity = activity,
                        onSuccess = viewModel::markVaultUnlocked,
                        onError = { /* Fallback to PIN */ }
                    )
                },
                onVerifyPin = viewModel::verifyVaultPin,
                onSetPin = viewModel::setVaultPin,
                onUnlockDirectly = viewModel::markVaultUnlocked,
                onLaunchApp = viewModel::launchApp,
                onUnhideApp = viewModel::toggleHiddenInVault,
                onClose = viewModel::closeOverlays
            )
        }

        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.Settings,
            enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
        ) {
            SettingsOverlay(
                settings = uiState.settings,
                shizukuReady = uiState.shizukuState.isReady,
                onUpdateTheme = viewModel::updateThemeMode,
                onUpdateGpuShader = viewModel::updateGpuShaderMode,
                onUpdateClockStyle = viewModel::updateClockStyle,
                onUpdateFontStyle = viewModel::updateFontStyle,
                onUpdateIconTint = viewModel::updateIconTintMode,
                onUpdateAccent = viewModel::updateAccentPreset,
                onUpdateScrim = viewModel::updateWallpaperScrim,
                onUpdateDynamicEffects = viewModel::updateDynamicEffects,
                onUpdateColumns = viewModel::updateDrawerColumns,
                onUpdateIconSize = viewModel::updateIconSizeDp,
                onUpdateIconShape = viewModel::updateIconShape,
                onUpdateShowLabels = viewModel::updateShowAppLabels,
                onUpdateUse24h = viewModel::updateUse24HourClock,
                onUpdateWidgets = viewModel::updateWidgetVisibility,
                onUpdateWeatherCity = viewModel::updateWeatherCity,
                onUpdateGestures = viewModel::updateGestures,
                onUpdateBiometricVault = viewModel::setBiometricVaultEnabled,
                onOpenLauncherLock = { viewModel.openOverlay(LauncherOverlay.LauncherLockPanel) },
                onOpenWallpaperGallery = { viewModel.openOverlay(LauncherOverlay.WallpaperGallery) },
                onOpenShizukuCenter = { viewModel.openOverlay(LauncherOverlay.ShizukuCenter) },
                onOpenHomeSettings = viewModel::openHomeLauncherSettings,
                onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                onClose = viewModel::closeOverlays
            )
        }

        uiState.selectedAppForMenu?.let { selectedApp ->
            AppContextMenuDialog(
                app = selectedApp,
                isFavorite = uiState.favoriteApps.any { it.packageName == selectedApp.packageName },
                isHidden = selectedApp.packageName in uiState.settings.hiddenPackages,
                shizukuReady = uiState.shizukuState.isReady,
                folders = uiState.settings.folders,
                iconShape = uiState.settings.iconShape,
                iconTintMode = uiState.settings.iconTintMode,
                onToggleFavorite = { viewModel.toggleFavorite(selectedApp.packageName) },
                onToggleFolder = { folderId -> viewModel.toggleAppInFolder(folderId, selectedApp.packageName) },
                onToggleHidden = { viewModel.toggleHiddenInVault(selectedApp.packageName) },
                onFreezeViaShizuku = { viewModel.shizukuFreezeApp(selectedApp.packageName) },
                onForceStopViaShizuku = { viewModel.shizukuForceStopApp(selectedApp.packageName) },
                onAppInfo = { viewModel.openAppInfo(selectedApp.packageName) },
                onUninstall = { viewModel.uninstallApp(selectedApp.packageName) },
                onDismiss = viewModel::dismissAppContextMenu
            )
        }

        if (uiState.showAccessibilityPrompt) {
            AccessibilityPermissionDialog(
                onOpenSettings = viewModel::openAccessibilitySettings,
                onDismiss = viewModel::dismissAccessibilityPrompt
            )
        }

        AnimatedVisibility(
            visible = uiState.statusBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 56.dp)
        ) {
            uiState.statusBanner?.let { msg ->
                Text(
                    text = msg,
                    color = tokens.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(tokens.islandSurface)
                        .border(1.dp, tokens.accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
