package com.titaniumultra.launcher.ui.screens

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
import com.titaniumultra.launcher.ui.components.DynamicTitaniumIsland
import com.titaniumultra.launcher.ui.components.GpuDynamicBackground
import com.titaniumultra.launcher.ui.components.HyperionHeroClock
import com.titaniumultra.launcher.ui.components.LiquidGlassCard
import com.titaniumultra.launcher.ui.components.LiveMusicSpectrumBars
import com.titaniumultra.launcher.ui.components.LiveTelemetryOscilloscope
import com.titaniumultra.launcher.ui.components.NeonArcGauge
import com.titaniumultra.launcher.ui.components.OledEdgeLightingOverlay
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherOverlay
import com.titaniumultra.launcher.viewmodel.LauncherUiState
import kotlinx.coroutines.delay
import java.util.Date
import java.util.Locale
import kotlin.math.abs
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

    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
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
        // 1. Android 15 AGSL GPU Fragment Shader + 3D Parallax
        GpuDynamicBackground(
            shaderMode = settings.gpuShaderMode,
            scrimAlpha = settings.wallpaperScrimAlpha,
            auroraEnabled = settings.enableAuroraBackground,
            parallaxTilt = parallaxTilt
        )

        // 1b. OLED Animated Edge Lighting
        OledEdgeLightingOverlay(
            enabled = settings.enableEdgeLighting,
            intensify = uiState.telemetry.isMusicPlaying || uiState.activeAmbientTrack != null || uiState.telemetry.isCharging || uiState.isSPenDetected
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusPadding + 8.dp, bottom = navPadding + 10.dp)
        ) {
            // 2. Dynamic Titanium Island
            if (settings.enableDynamicIsland) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DynamicTitaniumIsland(
                        telemetry = uiState.telemetry,
                        pomodoro = uiState.pomodoro,
                        shizukuReady = uiState.shizukuState.isReady,
                        isSPenDetected = uiState.isSPenDetected,
                        onMediaPlayPause = onMediaPlayPause,
                        onMediaPrev = onMediaPrev,
                        onMediaNext = onMediaNext,
                        onTogglePomodoro = onTogglePomodoro,
                        onToggleFlashlight = onToggleFlashlight,
                        onOpenShizuku = { onOpenOverlay(LauncherOverlay.ShizukuCenter) },
                        onOpenWifi = onOpenWifi,
                        onOpenVault = { onOpenOverlay(LauncherOverlay.PrivateVault) },
                        onOpenSPenNote = { onOpenOverlay(LauncherOverlay.SPenQuickNote) },
                        onOpenCamera = onOpenCamera
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // 3. 3-Page 120Hz Hyperion Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { page ->
                val pageOffset = abs((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                val scale = 1f - (pageOffset * 0.06f)
                val alpha = 1f - (pageOffset * 0.28f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                            translationX = parallaxTilt.x * 10f
                            translationY = parallaxTilt.y * 8f
                        }
                        .padding(horizontal = 18.dp)
                ) {
                    when (page) {
                        0 -> UltraCommandHubPage(
                            uiState = uiState,
                            appWidgetHost = appWidgetHost,
                            appWidgetManager = appWidgetManager,
                            onRequestAddWidget = onRequestAddWidget,
                            onRemoveHostedWidget = onRemoveHostedWidget,
                            onShizukuGameTurbo = onShizukuGameTurbo,
                            onToggleAmbient = onToggleAmbient,
                            onAmbientVolumeChange = onAmbientVolumeChange,
                            onOpenWallpaperGallery = { onOpenOverlay(LauncherOverlay.WallpaperGallery) },
                            onRefreshWeather = onRefreshWeather,
                            onToggleFlashlight = onToggleFlashlight,
                            onOpenShizuku = { onOpenOverlay(LauncherOverlay.ShizukuCenter) },
                            onOpenWifi = onOpenWifi,
                            onOpenBluetooth = onOpenBluetooth,
                            onOpenDisplay = onOpenDisplay,
                            onOpenVault = { onOpenOverlay(LauncherOverlay.PrivateVault) },
                            onOpenSPenNote = { onOpenOverlay(LauncherOverlay.SPenQuickNote) },
                            onOpenSettings = { onOpenOverlay(LauncherOverlay.Settings) }
                        )

                        1 -> FlagshipHeroPage(
                            uiState = uiState,
                            currentDate = currentDate,
                            onLaunchApp = onLaunchApp,
                            onLongPressApp = onLongPressApp,
                            onOpenClock = onOpenClock,
                            onRefreshWeather = onRefreshWeather,
                            onOpenCalendar = onOpenCalendar,
                            onOpenSPenNote = { onOpenOverlay(LauncherOverlay.SPenQuickNote) },
                            onOpenWallpaperGallery = { onOpenOverlay(LauncherOverlay.WallpaperGallery) },
                            onMediaPlayPause = onMediaPlayPause,
                            onMediaPrev = onMediaPrev,
                            onMediaNext = onMediaNext
                        )

                        2 -> SmartFoldersWorkspacePage(
                            uiState = uiState,
                            onLaunchApp = onLaunchApp,
                            onOpenFolderInDrawer = onOpenFolderInDrawer,
                            onOpenDrawer = { onOpenOverlay(LauncherOverlay.AppDrawer) },
                            onOpenWallpaperGallery = { onOpenOverlay(LauncherOverlay.WallpaperGallery) },
                            onOpenShizuku = { onOpenOverlay(LauncherOverlay.ShizukuCenter) },
                            onOpenVault = { onOpenOverlay(LauncherOverlay.PrivateVault) },
                            onOpenSettings = { onOpenOverlay(LauncherOverlay.Settings) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            PageIndicatorPill(currentPage = pagerState.currentPage, labels = listOf("HUB", "HYPERION", "CARPETAS"))
            Spacer(modifier = Modifier.height(8.dp))

            // 5. Search Pill + Luxury Liquid Glass Dock
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassCard(
                    cornerRadius = 999.dp,
                    modifier = Modifier.fillMaxWidth().height(46.dp).clickable { onOpenOverlay(LauncherOverlay.UniversalSearch) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Búsqueda", tint = tokens.accent, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Buscar · 100 usd a mxn · >shizuku · >turbo",
                            color = tokens.textSecondary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = tokens.accentSecondary, modifier = Modifier.size(16.dp))
                    }
                }

                LiquidGlassCard(cornerRadius = 28.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        uiState.dockApps.take(4).forEach { app ->
                            BouncyAppTile(
                                app = app,
                                iconSize = 48.dp,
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
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary)))
                                .clickable { onOpenOverlay(LauncherOverlay.AppDrawer) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Apps, contentDescription = "Cajón de apps", tint = Color.Black, modifier = Modifier.size(25.dp))
                        }
                    }
                }
            }
        }

        // 6. Floating Orbital S-Pen Orb Trigger
        AnimatedVisibility(
            visible = settings.showSPenPill,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
                .offset { IntOffset(0, (parallaxTilt.y * 16f).roundToInt()) }
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(tokens.accent.copy(alpha = if (uiState.isSPenDetected) 0.95f else 0.35f), tokens.islandSurface)))
                    .border(if (uiState.isSPenDetected) 2.dp else 1.2.dp, Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary)), CircleShape)
                    .clickable { onOpenOverlay(LauncherOverlay.SPenAirMenu) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Draw, contentDescription = "Air Command Orbital S-Pen", tint = if (uiState.isSPenDetected) Color.Black else tokens.accent, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun FlagshipHeroPage(
    uiState: LauncherUiState,
    currentDate: Date,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onOpenClock: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSPenNote: () -> Unit,
    onOpenWallpaperGallery: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val settings = uiState.settings
    var smartWidgetIdx by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Luxury 4-Style Hero Clock + Floating Weather Pill
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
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
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassCard(cornerRadius = 22.dp, modifier = Modifier.clickable { onRefreshWeather() }) {
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("${uiState.weather.temperatureC}°", color = tokens.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(uiState.weather.city, color = tokens.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                            Text("${uiState.weather.highC}° / ${uiState.weather.lowC}°", color = tokens.textSecondary, fontSize = 10.sp)
                        }
                    }
                    // Quick 4K Gallery pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(tokens.cardSurface)
                            .border(0.8.dp, tokens.cardBorder, RoundedCornerShape(14.dp))
                            .clickable { onOpenWallpaperGallery() }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("4K OLED", color = tokens.textPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Living Smart Widget Stack with 14-Bar Spectrum Visualizer
        LiquidGlassCard(cornerRadius = 24.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val stackTitles = listOf("ESPECTRO & MEDIA", "SMART GLANCE", "SNAPDRAGON LIVE")
                    Text(stackTitles[smartWidgetIdx], color = tokens.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Anterior", tint = tokens.textSecondary, modifier = Modifier.size(22.dp).clip(CircleShape).clickable { smartWidgetIdx = (smartWidgetIdx + 2) % 3 })
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Siguiente", tint = tokens.textSecondary, modifier = Modifier.size(22.dp).clip(CircleShape).clickable { smartWidgetIdx = (smartWidgetIdx + 1) % 3 })
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedContent(targetState = smartWidgetIdx, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "smartStackV4") { idx ->
                    when (idx) {
                        0 -> {
                            val audioActive = uiState.telemetry.isMusicPlaying || uiState.activeAmbientTrack != null
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = uiState.activeAmbientTrack?.title ?: if (uiState.telemetry.isMusicPlaying) "Audio en vivo" else "Hyperion Audio Deck",
                                        color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold
                                    )
                                    LiveMusicSpectrumBars(active = audioActive)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    SmallGlassIconBtn(Icons.Rounded.SkipPrevious, false, onMediaPrev)
                                    SmallGlassIconBtn(if (uiState.telemetry.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, true, onMediaPlayPause)
                                    SmallGlassIconBtn(Icons.Rounded.SkipNext, false, onMediaNext)
                                }
                            }
                        }

                        1 -> {
                            val pinnedNote = settings.notes.firstOrNull { it.pinned }?.text ?: settings.notes.firstOrNull()?.text
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { if (pinnedNote != null) onOpenSPenNote() else onOpenCalendar() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(tokens.accent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(if (pinnedNote != null) Icons.Rounded.Draw else Icons.Rounded.CalendarMonth, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pinnedNote ?: "${uiState.weather.conditionText} en ${uiState.weather.city}", color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(if (pinnedNote != null) "Nota S-Pen · Toca para abrir Studio" else "Sensación ${uiState.weather.feelsLikeC}° · Toca para Calendario", color = tokens.textSecondary, fontSize = 11.sp)
                                }
                            }
                        }

                        else -> {
                            val t = uiState.telemetry
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                MiniTelemetryStat("CPU", "${String.format(Locale.US, "%.2f", t.cpuPeakGhz)}G", "${t.cpuLoadPercent}% carga")
                                MiniTelemetryStat("ENERGÍA", "${t.batteryPercent}%", "${String.format(Locale.US, "%.1f", t.batteryWatts)}W · ${String.format(Locale.US, "%.1f", t.batteryTempC)}°")
                                MiniTelemetryStat("RED", "↓${t.netDownKbps.roundToInt()}K", "↑${t.netUpKbps.roundToInt()} KB/s")
                            }
                        }
                    }
                }
            }
        }

        // 4×2 Curated Liquid Glass App Grid
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("FAVORITAS", color = tokens.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                Text("← Hub & Game Turbo · Carpetas →", color = tokens.textSecondary.copy(alpha = 0.72f), fontSize = 10.sp)
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxWidth().height(194.dp),
                userScrollEnabled = false,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(uiState.favoriteApps.take(8), key = { it.componentKey }) { app ->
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
}

@Composable
private fun UltraCommandHubPage(
    uiState: LauncherUiState,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onRequestAddWidget: () -> Unit,
    onRemoveHostedWidget: (Int) -> Unit,
    onShizukuGameTurbo: () -> Unit,
    onToggleAmbient: (AmbientTrack) -> Unit,
    onAmbientVolumeChange: (Float) -> Unit,
    onOpenWallpaperGallery: () -> Unit,
    onRefreshWeather: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenShizuku: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenSPenNote: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val t = uiState.telemetry
    val shizuku = uiState.shizukuState

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("HYPERION COMMAND HUB", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, modifier = Modifier.padding(top = 6.dp, start = 4.dp))

        // Shizuku Modo Dios + 1-Tap Game Turbo Bar
        LiquidGlassCard(cornerRadius = 24.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenShizuku() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape)
                                .background(if (shizuku.isReady) Color(0xFF10B981).copy(alpha = 0.22f) else Color(0xFFF59E0B).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = if (shizuku.isReady) Color(0xFF10B981) else Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Apex Shizuku Modo Dios", color = tokens.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(shizuku.modeLabel, color = if (shizuku.isReady) Color(0xFF10B981) else Color(0xFFF59E0B), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = tokens.accent)
                }
                Button(
                    onClick = onShizukuGameTurbo,
                    colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Game Turbo S25 (120Hz + 0.5× + RAM Boost)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Neon Arc Gauges + Live CPU/RAM Dual Oscilloscope Graph
        LiquidGlassCard(cornerRadius = 26.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    NeonArcGauge(t.batteryPercent / 100f, "${t.batteryPercent}%", "BATERÍA", "${String.format(Locale.US, "%.1f", t.batteryWatts)}W · ${String.format(Locale.US, "%.1f", t.batteryTempC)}°", if (t.batteryPercent <= 20) Color(0xFFF43F5E) else tokens.accent, tokens.accentSecondary)
                    NeonArcGauge((t.ramUsedGb / t.ramTotalGb.coerceAtLeast(1f)), "${String.format(Locale.US, "%.1f", t.ramUsedGb)}G", "RAM", "de ${t.ramTotalGb.roundToInt()} GB", tokens.accentSecondary, tokens.accent)
                    NeonArcGauge((t.cpuLoadPercent / 100f), "${String.format(Locale.US, "%.1f", t.cpuPeakGhz)}G", "CPU", "↓${t.netDownKbps.roundToInt()}K ↑${t.netUpKbps.roundToInt()}K", Color(0xFF10B981), tokens.accent)
                }
                LiveTelemetryOscilloscope(cpuSamples = uiState.cpuHistory, ramSamples = uiState.ramHistory)
            }
        }

        // Ambient Focus Soundscape Mixer (48kHz Stereo Hi-Fi Audio!)
        LiquidGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("MEZCLADOR SONORO HI-FI 48kHz", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AmbientTrack.entries.take(2).forEach { track ->
                        val playing = uiState.activeAmbientTrack == track
                        HubActionTile(Modifier.weight(1f), Icons.Rounded.GraphicEq, track.title, playing) { onToggleAmbient(track) }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AmbientTrack.entries.drop(2).forEach { track ->
                        val playing = uiState.activeAmbientTrack == track
                        HubActionTile(Modifier.weight(1f), Icons.Rounded.GraphicEq, track.title, playing) { onToggleAmbient(track) }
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

        // 4K Gallery Quick Launch Card
        LiquidGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth().clickable { onOpenWallpaperGallery() }) {
            Row(modifier = Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Galería Ultra 4K OLED (16 Fondos)", color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Fondos de alta resolución integrados offline", color = tokens.textSecondary, fontSize = 11.sp)
                    }
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = tokens.accent)
            }
        }

        // Hardware Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HubActionTile(Modifier.weight(1f), if (t.isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff, "Linterna", t.isFlashlightOn, onToggleFlashlight)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Wifi, "Wi-Fi", false, onOpenWifi)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Bluetooth, "Bluetooth", false, onOpenBluetooth)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Speed, "120Hz", false, onOpenDisplay)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Lock, "Bóveda", false, onOpenVault)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Draw, "S-Pen", uiState.isSPenDetected, onOpenSPenNote)
        }

        // Real Android AppWidgetHost Container
        LiquidGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WIDGETS ANDROID NATIVOS", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(tokens.accent.copy(alpha = 0.2f))
                            .clickable { onRequestAddWidget() }.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Agregar", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (uiState.settings.hostedWidgetIds.isEmpty()) {
                    Text("Incrusta widgets reales de Samsung, Spotify, Calendario o WhatsApp.", color = tokens.textSecondary, fontSize = 11.sp)
                } else {
                    uiState.settings.hostedWidgetIds.forEach { widgetId ->
                        val info = remember(widgetId) { appWidgetManager.getAppWidgetInfo(widgetId) }
                        if (info != null) {
                            Box(modifier = Modifier.fillMaxWidth().height(155.dp).clip(RoundedCornerShape(18.dp)).background(Color.Black.copy(alpha = 0.3f))) {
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

        LiquidGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth().clickable { onOpenSettings() }) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Hyperion Ultra Studio v4", color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Relojes, Fuentes, Shaders AGSL, 4K OLED y Audio", color = tokens.textSecondary, fontSize = 11.sp)
                    }
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = tokens.textSecondary)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun SmartFoldersWorkspacePage(
    uiState: LauncherUiState,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenFolderInDrawer: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenWallpaperGallery: () -> Unit,
    onOpenShizuku: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val folders = uiState.settings.folders
    val byPkg = remember(uiState.visibleApps) { uiState.visibleApps.associateBy { it.packageName } }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CARPETAS INTELIGENTES", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("+ Gestionar", color = tokens.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { onOpenDrawer() })
        }

        if (folders.isEmpty()) {
            LiquidGlassCard(cornerRadius = 26.dp, elevated = true, modifier = Modifier.fillMaxWidth().clickable { onOpenDrawer() }) {
                Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(38.dp))
                    Text("Carpetas de Cristal Líquido", color = tokens.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Abre el Cajón Hyperion, toca + Carpeta y agrupa tus apps en tarjetas 2×2 interactivas.", color = tokens.textSecondary, fontSize = 12.sp)
                }
            }
        } else {
            folders.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { folder ->
                        SmartFolderCard(folder, folder.packageNames.mapNotNull { byPkg[it] }, uiState.settings.iconShape, uiState.settings.iconTintMode, onLaunchApp, { onOpenFolderInDrawer(folder.id) }, Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Wallpaper, "4K OLED", false, onOpenWallpaperGallery)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Security, "Shizuku", uiState.shizukuState.isReady, onOpenShizuku)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Lock, "Bóveda", false, onOpenVault)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Tune, "Studio", false, onOpenSettings)
        }
    }
}

@Composable
private fun SmartFolderCard(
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
                Text(folder.name, color = tokens.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

@Composable
private fun HubActionTile(modifier: Modifier, icon: ImageVector, title: String, active: Boolean, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    LiquidGlassCard(cornerRadius = 20.dp, elevated = active, modifier = modifier.clickable { onClick() }) {
        Column(
            modifier = Modifier.fillMaxWidth().background(if (active) tokens.accent.copy(alpha = 0.22f) else Color.Transparent).padding(vertical = 13.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = title, tint = if (active) tokens.accent else tokens.textPrimary, modifier = Modifier.size(21.dp))
            Text(title, color = if (active) tokens.accent else tokens.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun MiniTelemetryStat(label: String, value: String, sub: String) {
    val tokens = LocalTitaniumTokens.current
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, color = tokens.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = tokens.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(sub, color = tokens.accent, fontSize = 10.sp)
    }
}

@Composable
private fun SmallGlassIconBtn(icon: ImageVector, primary: Boolean, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = Modifier.size(if (primary) 38.dp else 32.dp).clip(CircleShape)
            .background(if (primary) tokens.accent else tokens.cardSurface).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (primary) Color.Black else tokens.textPrimary, modifier = Modifier.size(if (primary) 20.dp else 17.dp))
    }
}

@Composable
private fun PageIndicatorPill(currentPage: Int, labels: List<String>) {
    val tokens = LocalTitaniumTokens.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        labels.forEachIndexed { idx, _ ->
            val selected = idx == currentPage
            val width by animateDpAsState(if (selected) 24.dp else 7.dp, label = "dotW")
            Box(
                modifier = Modifier.padding(horizontal = 3.dp).height(6.dp).width(width).clip(CircleShape)
                    .background(if (selected) tokens.accent else tokens.textSecondary.copy(alpha = 0.35f))
            )
        }
    }
}
