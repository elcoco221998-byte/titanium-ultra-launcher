package com.titaniumultra.launcher.ui.screens

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.data.AppFolder
import com.titaniumultra.launcher.data.GestureAction
import com.titaniumultra.launcher.system.AmbientTrack
import com.titaniumultra.launcher.system.rememberParallaxTilt
import com.titaniumultra.launcher.ui.components.AppIconView
import com.titaniumultra.launcher.ui.components.BouncyAppTile
import com.titaniumultra.launcher.ui.components.GpuDynamicBackground
import com.titaniumultra.launcher.ui.components.HyperionHeroClock
import com.titaniumultra.launcher.ui.components.LiquidGlassCard
import com.titaniumultra.launcher.ui.components.LiveMusicSpectrumBars
import com.titaniumultra.launcher.ui.components.LiveTelemetryOscilloscope
import com.titaniumultra.launcher.ui.components.OledEdgeLightingOverlay
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherOverlay
import com.titaniumultra.launcher.viewmodel.LauncherUiState
import kotlinx.coroutines.delay
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onRequestAddWidget: () -> Unit,
    onRemoveHostedWidget: (Int) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onOpenOverlay: (LauncherOverlay) -> Unit,
    onOpenFolderInDrawer: (String) -> Unit,
    onExecuteGesture: (GestureAction) -> Unit,
    onToggleFlashlight: () -> Unit,
    onTogglePomodoro: () -> Unit,
    onShizukuGameTurbo: () -> Unit,
    onToggleAmbient: (AmbientTrack) -> Unit,
    onAmbientVolumeChange: (Float) -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenDisplay: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val settings = uiState.settings
    val parallaxTilt by rememberParallaxTilt(enabled = settings.enable3DParallax)

    var currentDate by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentDate = Date()
            delay(1_000L)
        }
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }
    var verticalGestureFired by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(settings.doubleTapAction) {
                detectTapGestures(
                    onDoubleTap = { onExecuteGesture(settings.doubleTapAction) },
                    onLongPress = { onOpenOverlay(LauncherOverlay.Settings) }
                )
            }
            .pointerInput(settings.swipeDownAction) {
                detectVerticalDragGestures(
                    onDragStart = { verticalDragAccum = 0f; verticalGestureFired = false },
                    onDragEnd = { verticalDragAccum = 0f; verticalGestureFired = false },
                    onDragCancel = { verticalDragAccum = 0f; verticalGestureFired = false },
                    onVerticalDrag = { _, dragAmount ->
                        if (verticalGestureFired) return@detectVerticalDragGestures
                        verticalDragAccum += dragAmount
                        if (verticalDragAccum < -95f) {
                            verticalGestureFired = true
                            onOpenOverlay(LauncherOverlay.AppDrawer)
                        } else if (verticalDragAccum > 105f) {
                            verticalGestureFired = true
                            onExecuteGesture(settings.swipeDownAction)
                        }
                    }
                )
            }
    ) {
        // 1. Bright Luminous Pearl / Daylight Silk Background
        GpuDynamicBackground(
            shaderMode = settings.gpuShaderMode,
            scrimAlpha = settings.wallpaperScrimAlpha,
            auroraEnabled = settings.enableAuroraBackground,
            parallaxTilt = parallaxTilt
        )

        OledEdgeLightingOverlay(
            enabled = settings.enableEdgeLighting,
            intensify = uiState.telemetry.isMusicPlaying || uiState.telemetry.isCharging
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusPadding + 10.dp, bottom = navPadding + 12.dp)
        ) {
            // 2. Clean Luminous Top Bar (Launcher Lock Pill + Quick Studio Orbs)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 1-Tap Launcher Lock Status Pill ("Fijo" / "Fijar Launcher")
                val locked = settings.launcherLockEnabled
                Row(
                    modifier = Modifier
                        .shadow(4.dp, CircleShape, ambientColor = Color(0x140F172A), spotColor = Color(0x1A0F172A))
                        .clip(CircleShape)
                        .background(if (locked) Color(0xFFECFDF5) else Color(0xEBFFFFFF))
                        .border(1.dp, if (locked) Color(0xFF10B981) else tokens.cardBorder, CircleShape)
                        .clickable { onOpenOverlay(LauncherOverlay.LauncherLockPanel) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = "Launcher Fijo",
                        tint = if (locked) Color(0xFF059669) else tokens.accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (locked) "Launcher Fijo" else "Fijar Launcher",
                        color = if (locked) Color(0xFF065F46) else tokens.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Clean Circular Frosted Action Orbs
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopCrystalOrb(Icons.Rounded.Wallpaper, "Fondos 4K", false) { onOpenOverlay(LauncherOverlay.WallpaperGallery) }
                    TopCrystalOrb(Icons.Rounded.Security, "Shizuku", uiState.shizukuState.isReady) { onOpenOverlay(LauncherOverlay.ShizukuCenter) }
                    TopCrystalOrb(Icons.Rounded.Tune, "Personalizar", false) { onOpenOverlay(LauncherOverlay.Settings) }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Clean 2-Page Swipeable Daylight Workspace
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                ) {
                    if (page == 0) {
                        LuminaMainHomePage(
                            uiState = uiState,
                            currentDate = currentDate,
                            onLaunchApp = onLaunchApp,
                            onLongPressApp = onLongPressApp,
                            onOpenClock = onOpenClock,
                            onRefreshWeather = onRefreshWeather,
                            onToggleFlashlight = onToggleFlashlight,
                            onTogglePomodoro = onTogglePomodoro,
                            onOpenSPenNote = { onOpenOverlay(LauncherOverlay.SPenQuickNote) },
                            onOpenVault = { onOpenOverlay(LauncherOverlay.PrivateVault) },
                            onOpenShizuku = { onOpenOverlay(LauncherOverlay.ShizukuCenter) },
                            onMediaPlayPause = onMediaPlayPause,
                            onMediaNext = onMediaNext
                        )
                    } else {
                        LuminaWidgetsAndFoldersPage(
                            uiState = uiState,
                            appWidgetHost = appWidgetHost,
                            appWidgetManager = appWidgetManager,
                            onRequestAddWidget = onRequestAddWidget,
                            onRemoveHostedWidget = onRemoveHostedWidget,
                            onLaunchApp = onLaunchApp,
                            onOpenFolderInDrawer = onOpenFolderInDrawer,
                            onOpenDrawer = { onOpenOverlay(LauncherOverlay.AppDrawer) },
                            onShizukuGameTurbo = onShizukuGameTurbo,
                            onToggleAmbient = onToggleAmbient,
                            onAmbientVolumeChange = onAmbientVolumeChange,
                            onOpenLauncherLock = { onOpenOverlay(LauncherOverlay.LauncherLockPanel) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Crisp Daylight Page Dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(2) { idx ->
                    val selected = pagerState.currentPage == idx
                    val w by animateDpAsState(if (selected) 24.dp else 7.dp, label = "pDot")
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(w)
                            .clip(CircleShape)
                            .background(if (selected) tokens.accent else tokens.textSecondary.copy(alpha = 0.3f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. Clean Floating Frosted Search Pill + Porcelain Floating Dock
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .shadow(6.dp, CircleShape, ambientColor = Color(0x140F172A), spotColor = Color(0x180F172A))
                        .clip(CircleShape)
                        .background(Color(0xEBFFFFFF))
                        .border(1.dp, Color.White, CircleShape)
                        .clickable { onOpenOverlay(LauncherOverlay.UniversalSearch) }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Buscar", tint = tokens.accent, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Buscar apps, calculadora, 100 usd a mxn...",
                        color = tokens.textSecondary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Floating Frosted White Porcelain Dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(30.dp), ambientColor = Color(0x1A0F172A), spotColor = Color(0x220F172A))
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0xF0FFFFFF))
                        .border(1.2.dp, Color.White, RoundedCornerShape(30.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    uiState.dockApps.take(4).forEach { app ->
                        BouncyAppTile(
                            app = app,
                            iconSize = 50.dp,
                            shapeStyle = settings.iconShape,
                            tintMode = settings.iconTintMode,
                            showLabel = false,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) }
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(6.dp, CircleShape, ambientColor = tokens.accent.copy(alpha = 0.35f), spotColor = tokens.accent.copy(alpha = 0.45f))
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary)))
                            .clickable { onOpenOverlay(LauncherOverlay.AppDrawer) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Apps, contentDescription = "Todas las apps", tint = Color.White, modifier = Modifier.size(25.dp))
                    }
                }
            }
        }

        // Clean Floating S-Pen Crystal Button
        AnimatedVisibility(
            visible = settings.showSPenPill,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .shadow(8.dp, CircleShape, ambientColor = Color(0x220F172A), spotColor = Color(0x2A0F172A))
                    .clip(CircleShape)
                    .background(if (uiState.isSPenDetected) tokens.accent else Color(0xF2FFFFFF))
                    .border(1.2.dp, if (uiState.isSPenDetected) Color.White else tokens.accent.copy(alpha = 0.35f), CircleShape)
                    .clickable { onOpenOverlay(LauncherOverlay.SPenAirMenu) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Draw,
                    contentDescription = "S-Pen Menú",
                    tint = if (uiState.isSPenDetected) Color.White else tokens.accent,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun LuminaMainHomePage(
    uiState: LauncherUiState,
    currentDate: Date,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onOpenClock: () -> Unit,
    onRefreshWeather: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onTogglePomodoro: () -> Unit,
    onOpenSPenNote: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenShizuku: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val settings = uiState.settings
    val t = uiState.telemetry

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Clean Airy Clock + Frosted Weather Pill
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HyperionHeroClock(
                date = currentDate,
                use24Hour = settings.use24HourClock,
                clockStyle = settings.clockStyle,
                onClick = onOpenClock,
                modifier = Modifier.weight(1f)
            )
            if (settings.showWeatherWidget) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x140F172A), spotColor = Color(0x1A0F172A))
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xE8FFFFFF))
                        .border(1.dp, Color.White, RoundedCornerShape(22.dp))
                        .clickable { onRefreshWeather() }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("${uiState.weather.temperatureC}°", color = tokens.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(uiState.weather.city, color = tokens.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text("${uiState.weather.highC}° / ${uiState.weather.lowC}°", color = tokens.textSecondary, fontSize = 10.sp)
                }
            }
        }

        // 2. Two Side-by-Side Clean Frosted Porcelain Bento Widgets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Frosted Card: Media + Focus Pomodoro
            Column(
                modifier = Modifier
                    .weight(1f)
                    .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x140F172A), spotColor = Color(0x1C0F172A))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xE6FFFFFF))
                    .border(1.dp, Color.White, RoundedCornerShape(24.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (uiState.pomodoro.isRunning) "⏱ ${uiState.pomodoro.formattedTime}" else "AUDIO",
                        color = tokens.accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.clickable { onTogglePomodoro() }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(tokens.accent).clickable { onMediaPlayPause() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(if (t.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(tokens.accent.copy(alpha = 0.12f)).clickable { onMediaNext() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                LiveMusicSpectrumBars(active = t.isMusicPlaying || uiState.activeAmbientTrack != null)
                Text(
                    text = uiState.activeAmbientTrack?.title ?: if (t.isMusicPlaying) "Reproduciendo" else "Toca ▶ o Pomodoro",
                    color = tokens.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right Frosted Card: S25 Ultra Pulse + 4 Clean Quick Icons
            Column(
                modifier = Modifier
                    .weight(1f)
                    .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x140F172A), spotColor = Color(0x1C0F172A))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xE6FFFFFF))
                    .border(1.dp, Color.White, RoundedCornerShape(24.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BatteryStd, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(15.dp))
                        Text("${t.batteryPercent}%", color = tokens.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("${String.format(Locale.US, "%.1f", t.ramUsedGb)}G RAM", color = tokens.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MiniCrystalBtn(if (t.isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff, t.isFlashlightOn, onToggleFlashlight)
                    MiniCrystalBtn(Icons.Rounded.Draw, uiState.isSPenDetected, onOpenSPenNote)
                    MiniCrystalBtn(Icons.Rounded.Lock, false, onOpenVault)
                    MiniCrystalBtn(Icons.Rounded.Security, uiState.shizukuState.isReady, onOpenShizuku)
                }
                Text(
                    text = "${String.format(Locale.US, "%.1f", t.cpuPeakGhz)} GHz · ${String.format(Locale.US, "%.1f", t.batteryTempC)}°C",
                    color = tokens.textSecondary,
                    fontSize = 10.sp
                )
            }
        }

        // 3. Clean 4×3 Flagship Home App Grid (12 Curated Icons!)
        val homeApps = remember(uiState.favoriteApps, uiState.visibleApps, uiState.dockApps) {
            val dockSet = uiState.dockApps.map { it.packageName }.toSet()
            val combined = (uiState.favoriteApps + uiState.visibleApps.filterNot { it.packageName in dockSet })
                .distinctBy { it.packageName }
                .take(12)
            combined
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth().height(278.dp),
            userScrollEnabled = false,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(homeApps, key = { it.componentKey }) { app ->
                BouncyAppTile(
                    app = app,
                    iconSize = settings.iconSizeDp.dp,
                    shapeStyle = settings.iconShape,
                    tintMode = settings.iconTintMode,
                    showLabel = settings.showAppLabels,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onLongPressApp(app) }
                )
            }
        }
    }
}

@Composable
private fun LuminaWidgetsAndFoldersPage(
    uiState: LauncherUiState,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onRequestAddWidget: () -> Unit,
    onRemoveHostedWidget: (Int) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenFolderInDrawer: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onShizukuGameTurbo: () -> Unit,
    onToggleAmbient: (AmbientTrack) -> Unit,
    onAmbientVolumeChange: (Float) -> Unit,
    onOpenLauncherLock: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val folders = uiState.settings.folders
    val byPkg = remember(uiState.visibleApps) { uiState.visibleApps.associateBy { it.packageName } }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Shizuku Game Turbo & Live Oscilloscope Card
        LiquidGlassCard(cornerRadius = 24.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("RENDIMIENTO S25 ULTRA", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text(
                        text = if (uiState.settings.launcherLockEnabled) "Launcher Fijo ✓" else "Configurar Fijo →",
                        color = if (uiState.settings.launcherLockEnabled) Color(0xFF059669) else tokens.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onOpenLauncherLock() }
                    )
                }
                LiveTelemetryOscilloscope(cpuSamples = uiState.cpuHistory, ramSamples = uiState.ramHistory)
                Button(
                    onClick = onShizukuGameTurbo,
                    colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Game Turbo Shizuku (120Hz + 0.5× + RAM)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Ambient Focus Soundscapes Card
        LiquidGlassCard(cornerRadius = 24.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SONIDOS AMBIENTE HI-FI 48kHz", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AmbientTrack.entries.take(2).forEach { track ->
                        AmbientPill(track.title, uiState.activeAmbientTrack == track, Modifier.weight(1f)) { onToggleAmbient(track) }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AmbientTrack.entries.drop(2).forEach { track ->
                        AmbientPill(track.title, uiState.activeAmbientTrack == track, Modifier.weight(1f)) { onToggleAmbient(track) }
                    }
                }
                if (uiState.activeAmbientTrack != null) {
                    Slider(
                        value = uiState.ambientVolume,
                        onValueChange = onAmbientVolumeChange,
                        valueRange = 0.05f..1f,
                        colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                    )
                }
            }
        }

        // Interactive Folders
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("TUS CARPETAS", color = tokens.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("+ Nueva", color = tokens.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onOpenDrawer() })
        }
        if (folders.isEmpty()) {
            LiquidGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth().clickable { onOpenDrawer() }) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Crea carpetas en el Cajón y aparecerán aquí en tarjetas limpias 2×2.", color = tokens.textSecondary, fontSize = 12.sp)
                }
            }
        } else {
            folders.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { folder ->
                        LuminaFolderCard(folder, folder.packageNames.mapNotNull { byPkg[it] }, uiState.settings.iconShape, uiState.settings.iconTintMode, onLaunchApp, { onOpenFolderInDrawer(folder.id) }, Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Native Android Widgets Host
        LiquidGlassCard(cornerRadius = 24.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WIDGETS ANDROID", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.clip(CircleShape).background(tokens.accent).clickable { onRequestAddWidget() }.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Agregar", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (uiState.settings.hostedWidgetIds.isEmpty()) {
                    Text("Añade cualquier widget de Samsung, Google, Spotify o WhatsApp.", color = tokens.textSecondary, fontSize = 12.sp)
                } else {
                    uiState.settings.hostedWidgetIds.forEach { widgetId ->
                        val info = remember(widgetId) { appWidgetManager.getAppWidgetInfo(widgetId) }
                        if (info != null) {
                            Box(modifier = Modifier.fillMaxWidth().height(155.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFFF1F5F9))) {
                                AndroidView(
                                    factory = { ctx ->
                                        FrameLayout(ctx).apply {
                                            val hostView = appWidgetHost.createView(ctx.applicationContext, widgetId, info)
                                            hostView.setAppWidget(widgetId, info)
                                            addView(hostView)
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize().padding(4.dp)
                                )
                                IconButton(onClick = { onRemoveHostedWidget(widgetId) }, modifier = Modifier.align(Alignment.TopEnd).size(26.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Quitar", tint = tokens.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun TopCrystalOrb(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = Modifier
            .size(34.dp)
            .shadow(4.dp, CircleShape, ambientColor = Color(0x140F172A), spotColor = Color(0x1A0F172A))
            .clip(CircleShape)
            .background(if (active) Color(0xFF059669) else Color(0xEBFFFFFF))
            .border(1.dp, Color.White, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = if (active) Color.White else tokens.textPrimary, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun MiniCrystalBtn(icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (active) tokens.accent else tokens.accent.copy(alpha = 0.11f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (active) Color.White else tokens.accent, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun AmbientPill(title: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) tokens.accent else Color(0xFFF1F5F9))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(title, color = if (active) Color.White else tokens.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun LuminaFolderCard(
    folder: AppFolder,
    apps: List<AppEntry>,
    iconShape: com.titaniumultra.launcher.data.IconShapeStyle,
    iconTintMode: com.titaniumultra.launcher.data.IconTintMode,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    LiquidGlassCard(cornerRadius = 24.dp, elevated = true, modifier = modifier.clickable { onOpenFolder() }) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Folder, contentDescription = null, tint = Color(folder.accentHex), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(folder.name, color = tokens.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (apps.isEmpty()) {
                Text("Vacía · Toca para abrir", color = tokens.textSecondary, fontSize = 11.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    apps.take(4).chunked(2).forEach { rowApps ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            rowApps.forEach { app ->
                                AppIconView(app = app, size = 44.dp, shapeStyle = iconShape, tintMode = iconTintMode, modifier = Modifier.clickable { onLaunchApp(app) })
                            }
                            if (rowApps.size == 1) Spacer(modifier = Modifier.size(44.dp))
                        }
                    }
                }
            }
        }
    }
}
