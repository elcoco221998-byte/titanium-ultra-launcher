package com.titaniumultra.launcher.ui.screens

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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.data.AppFolder
import com.titaniumultra.launcher.data.GestureAction
import com.titaniumultra.launcher.system.rememberParallaxTilt
import com.titaniumultra.launcher.ui.components.AppIconView
import com.titaniumultra.launcher.ui.components.BouncyAppTile
import com.titaniumultra.launcher.ui.components.DynamicTitaniumIsland
import com.titaniumultra.launcher.ui.components.LiquidAuroraBackground
import com.titaniumultra.launcher.ui.components.LiquidGlassCard
import com.titaniumultra.launcher.ui.components.NeonArcGauge
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherOverlay
import com.titaniumultra.launcher.viewmodel.LauncherUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onOpenOverlay: (LauncherOverlay) -> Unit,
    onOpenFolderInDrawer: (String) -> Unit,
    onExecuteGesture: (GestureAction) -> Unit,
    onToggleFlashlight: () -> Unit,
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
                    onDragStart = {
                        verticalDragAccum = 0f
                        verticalGestureFired = false
                    },
                    onDragEnd = {
                        verticalDragAccum = 0f
                        verticalGestureFired = false
                    },
                    onDragCancel = {
                        verticalDragAccum = 0f
                        verticalGestureFired = false
                    },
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
        // 1. Live GPU Liquid Aurora + Gyroscope 3D Parallax Background
        LiquidAuroraBackground(
            scrimAlpha = settings.wallpaperScrimAlpha,
            auroraEnabled = settings.enableAuroraBackground,
            parallaxTilt = parallaxTilt
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusPadding + 8.dp, bottom = navPadding + 10.dp)
        ) {
            // 2. Dynamic Titanium Island under S25 Ultra punch-hole
            if (settings.enableDynamicIsland) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DynamicTitaniumIsland(
                        telemetry = uiState.telemetry,
                        isSPenDetected = uiState.isSPenDetected,
                        onMediaPlayPause = onMediaPlayPause,
                        onMediaPrev = onMediaPrev,
                        onMediaNext = onMediaNext,
                        onToggleFlashlight = onToggleFlashlight,
                        onOpenWifi = onOpenWifi,
                        onOpenBluetooth = onOpenBluetooth,
                        onOpenVault = { onOpenOverlay(LauncherOverlay.PrivateVault) },
                        onOpenSPenNote = { onOpenOverlay(LauncherOverlay.SPenQuickNote) },
                        onOpenCamera = onOpenCamera
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 3. 3-Page 120Hz Flagship Pager (Hub | Hero | Smart Folders)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val pageOffset = abs(
                    (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                ).coerceIn(0f, 1f)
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
                            onRefreshWeather = onRefreshWeather,
                            onToggleFlashlight = onToggleFlashlight,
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
                            onMediaPlayPause = onMediaPlayPause,
                            onMediaPrev = onMediaPrev,
                            onMediaNext = onMediaNext
                        )

                        2 -> SmartFoldersWorkspacePage(
                            uiState = uiState,
                            onLaunchApp = onLaunchApp,
                            onOpenFolderInDrawer = onOpenFolderInDrawer,
                            onOpenDrawer = { onOpenOverlay(LauncherOverlay.AppDrawer) },
                            onOpenVault = { onOpenOverlay(LauncherOverlay.PrivateVault) },
                            onOpenSettings = { onOpenOverlay(LauncherOverlay.Settings) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 4. Glowing Page Indicator Pill
            PageIndicatorPill(
                currentPage = pagerState.currentPage,
                labels = listOf("HUB", "INICIO", "CARPETAS")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 5. Universal Search Bar + Floating Liquid Glass Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Sleek Universal Search Pill
                LiquidGlassCard(
                    cornerRadius = 999.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clickable { onOpenOverlay(LauncherOverlay.UniversalSearch) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Búsqueda universal",
                            tint = tokens.accent,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Buscar apps · 250*1.16 · >linterna · >tema",
                            color = tokens.textSecondary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = tokens.accentSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Floating Liquid Glass Dock (4 Core Apps + Glowing Drawer Orb)
                LiquidGlassCard(
                    cornerRadius = 28.dp,
                    elevated = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        uiState.dockApps.take(4).forEach { app ->
                            BouncyAppTile(
                                app = app,
                                iconSize = 48.dp,
                                shapeStyle = settings.iconShape,
                                showLabel = false,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onLongPressApp(app) }
                            )
                        }
                        // Glowing App Drawer Orb
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary))
                                )
                                .clickable { onOpenOverlay(LauncherOverlay.AppDrawer) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = "Abrir cajón de aplicaciones",
                                tint = Color.Black,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Floating Orbital S-Pen Orb Trigger (Right edge thumb/stylus zone)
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
                    .background(
                        Brush.radialGradient(
                            listOf(
                                tokens.accent.copy(alpha = if (uiState.isSPenDetected) 0.95f else 0.35f),
                                tokens.islandSurface
                            )
                        )
                    )
                    .border(
                        width = if (uiState.isSPenDetected) 2.dp else 1.2.dp,
                        brush = Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary)),
                        shape = CircleShape
                    )
                    .clickable { onOpenOverlay(LauncherOverlay.SPenAirMenu) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Draw,
                    contentDescription = "Air Command Orbital S-Pen",
                    tint = if (uiState.isSPenDetected) Color.Black else tokens.accent,
                    modifier = Modifier.size(20.dp)
                )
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
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val settings = uiState.settings
    var smartWidgetIdx by remember { mutableIntStateOf(0) }

    val hourText = SimpleDateFormat(if (settings.use24HourClock) "HH" else "hh", Locale.getDefault()).format(currentDate)
    val minText = SimpleDateFormat("mm", Locale.getDefault()).format(currentDate)
    val secValue = Calendar.getInstance().apply { time = currentDate }.get(Calendar.SECOND)
    val dateLabel = SimpleDateFormat("EEE, d MMM", Locale("es", "ES")).format(currentDate).uppercase()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Editorial Kinetic Hero Clock + Weather Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.clickable { onOpenClock() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = hourText,
                        style = TextStyle(
                            color = tokens.textPrimary,
                            fontSize = 68.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-3).sp
                        )
                    )
                    Text(
                        text = ":",
                        style = TextStyle(
                            color = if (secValue % 2 == 0) tokens.accent else tokens.accent.copy(alpha = 0.35f),
                            fontSize = 60.sp,
                            fontWeight = FontWeight.Light
                        ),
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    Text(
                        text = minText,
                        style = TextStyle(
                            brush = Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary)),
                            fontSize = 68.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-3).sp
                        )
                    )
                }
                Text(
                    text = "$dateLabel  ·  GALAXY S25 ULTRA",
                    color = tokens.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp
                )
            }

            if (settings.showWeatherWidget) {
                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    modifier = Modifier.clickable { onRefreshWeather() }
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = tokens.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${uiState.weather.temperatureC}°",
                                color = tokens.textPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = uiState.weather.city,
                            color = tokens.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        Text(
                            text = "${uiState.weather.highC}° / ${uiState.weather.lowC}°",
                            color = tokens.textSecondary,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Interactive Smart Widget Stack (Glance / Media / Live Telemetry)
        LiquidGlassCard(
            cornerRadius = 24.dp,
            elevated = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val stackTitles = listOf("SMART GLANCE", "MEDIA DECK", "TELEMETRÍA S25")
                    Text(
                        text = stackTitles[smartWidgetIdx],
                        color = tokens.accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Anterior widget",
                            tint = tokens.textSecondary,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable { smartWidgetIdx = (smartWidgetIdx + 2) % 3 }
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Siguiente widget",
                            tint = tokens.textSecondary,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable { smartWidgetIdx = (smartWidgetIdx + 1) % 3 }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedContent(
                    targetState = smartWidgetIdx,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "smartStack"
                ) { idx ->
                    when (idx) {
                        0 -> {
                            val pinnedNote = settings.notes.firstOrNull { it.pinned }?.text
                                ?: settings.notes.firstOrNull()?.text
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { if (pinnedNote != null) onOpenSPenNote() else onOpenCalendar() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tokens.accent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (pinnedNote != null) Icons.Rounded.Draw else Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = tokens.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pinnedNote ?: "${uiState.weather.conditionText} en ${uiState.weather.city}",
                                        color = tokens.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (pinnedNote != null) "Nota fijada S-Pen · Toca para abrir Studio" else "Sensación ${uiState.weather.feelsLikeC}° · Toca para Calendario",
                                        color = tokens.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        1 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (uiState.telemetry.isMusicPlaying) "Audio en vivo" else "Listo para reproducir",
                                        color = tokens.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Control directo de Spotify / YouTube / Sistema",
                                        color = tokens.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    SmallGlassIconBtn(Icons.Rounded.SkipPrevious, false, onMediaPrev)
                                    SmallGlassIconBtn(
                                        if (uiState.telemetry.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        true,
                                        onMediaPlayPause
                                    )
                                    SmallGlassIconBtn(Icons.Rounded.SkipNext, false, onMediaNext)
                                }
                            }
                        }

                        else -> {
                            val t = uiState.telemetry
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MiniTelemetryStat("BATERÍA", "${t.batteryPercent}%", "${String.format(Locale.US, "%.1f", t.batteryTempC)}°C")
                                MiniTelemetryStat("RAM", "${String.format(Locale.US, "%.1f", t.ramUsedGb)} GB", "de ${t.ramTotalGb.roundToInt()} GB")
                                MiniTelemetryStat("DISCO", "${t.storageUsedGb.roundToInt()} GB", "de ${t.storageTotalGb.roundToInt()} GB")
                            }
                        }
                    }
                }
            }
        }

        // Floating 4×2 Flagship Liquid-Glass App Grid (NOT a boring text list!)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACCESO RÁPIDO",
                    color = tokens.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )
                Text(
                    text = "Desliza ← Hub · Carpetas →",
                    color = tokens.textSecondary.copy(alpha = 0.7f),
                    fontSize = 10.sp
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp),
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
    onRefreshWeather: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenSPenNote: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val t = uiState.telemetry
    val w = uiState.weather

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "ULTRA COMMAND HUB",
            color = tokens.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(top = 6.dp, start = 4.dp)
        )

        // Glowing Circular Neon Gauges Card
        LiquidGlassCard(cornerRadius = 26.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NeonArcGauge(
                    progress = t.batteryPercent / 100f,
                    valueText = "${t.batteryPercent}%",
                    label = "BATERÍA",
                    subLabel = "${String.format(Locale.US, "%.1f", t.batteryTempC)}°C",
                    accentColor = if (t.batteryPercent <= 20) Color(0xFFF43F5E) else tokens.accent,
                    secondaryColor = tokens.accentSecondary
                )
                NeonArcGauge(
                    progress = (t.ramUsedGb / t.ramTotalGb.coerceAtLeast(1f)),
                    valueText = "${String.format(Locale.US, "%.1f", t.ramUsedGb)}G",
                    label = "RAM",
                    subLabel = "de ${t.ramTotalGb.roundToInt()} GB",
                    accentColor = tokens.accentSecondary,
                    secondaryColor = tokens.accent
                )
                NeonArcGauge(
                    progress = (t.storageUsedGb / t.storageTotalGb.coerceAtLeast(1f)),
                    valueText = "${((t.storageUsedGb / t.storageTotalGb.coerceAtLeast(1f)) * 100).roundToInt()}%",
                    label = "DISCO",
                    subLabel = "${t.storageUsedGb.roundToInt()}/${t.storageTotalGb.roundToInt()}G",
                    accentColor = Color(0xFF10B981),
                    secondaryColor = tokens.accent
                )
            }
        }

        // Live Weather Hero Card
        LiquidGlassCard(
            cornerRadius = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onRefreshWeather() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(w.city.uppercase(), color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("${w.temperatureC}°C · ${w.conditionText}", color = tokens.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text("Sensación ${w.feelsLikeC}° · Máx ${w.highC}° / Mín ${w.lowC}° · ${w.updatedAtLabel}", color = tokens.textSecondary, fontSize = 11.sp)
                }
                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(34.dp))
            }
        }

        // Bento Hardware Quick Command Grid (2 rows × 3)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HubActionTile(
                modifier = Modifier.weight(1f),
                icon = if (t.isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                title = "Linterna",
                active = t.isFlashlightOn,
                onClick = onToggleFlashlight
            )
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Wifi, "Wi-Fi", false, onOpenWifi)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Bluetooth, "Bluetooth", false, onOpenBluetooth)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Speed, "120Hz", false, onOpenDisplay)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Lock, "Bóveda", false, onOpenVault)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Draw, "S-Pen", uiState.isSPenDetected, onOpenSPenNote)
        }

        // Customize Studio Shortcut Banner
        LiquidGlassCard(
            cornerRadius = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenSettings() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Estudio Titanium Ultra v2", color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Temas Liquid Glass, 3D Parallax, Aurora y Gestos", color = tokens.textSecondary, fontSize = 11.sp)
                    }
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = tokens.textSecondary)
            }
        }
    }
}

@Composable
private fun SmartFoldersWorkspacePage(
    uiState: LauncherUiState,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenFolderInDrawer: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val folders = uiState.settings.folders
    val byPkg = remember(uiState.visibleApps) { uiState.visibleApps.associateBy { it.packageName } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "CARPETAS INTELIGENTES",
                color = tokens.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "+ Gestionar",
                color = tokens.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onOpenDrawer() }
            )
        }

        if (folders.isEmpty()) {
            LiquidGlassCard(
                cornerRadius = 26.dp,
                elevated = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDrawer() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(38.dp))
                    Text("Crea tus carpetas de Cristal Líquido", color = tokens.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Abre el Cajón de Apps, toca + Carpeta y mantén pulsada cualquier app para agruparla aquí en tarjetas interactivas 2×2.",
                        color = tokens.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            val chunked = folders.chunked(2)
            chunked.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { folder ->
                        SmartFolderCard(
                            folder = folder,
                            apps = folder.packageNames.mapNotNull { byPkg[it] },
                            iconShape = uiState.settings.iconShape,
                            onLaunchApp = onLaunchApp,
                            onOpenFolder = { onOpenFolderInDrawer(folder.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Private Vault + Studio Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Lock, "Bóveda Privada", false, onOpenVault)
            HubActionTile(Modifier.weight(1f), Icons.Rounded.Tune, "Personalizar", false, onOpenSettings)
        }
    }
}

@Composable
private fun SmartFolderCard(
    folder: AppFolder,
    apps: List<AppEntry>,
    iconShape: com.titaniumultra.launcher.data.IconShapeStyle,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    val folderAccent = Color(folder.accentHex)

    LiquidGlassCard(
        cornerRadius = 24.dp,
        elevated = true,
        modifier = modifier.clickable { onOpenFolder() }
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Folder, contentDescription = null, tint = folderAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = folder.name,
                    color = tokens.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (apps.isEmpty()) {
                Text("Vacía · Toca para abrir", color = tokens.textSecondary, fontSize = 11.sp)
            } else {
                val preview = apps.take(4)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    preview.chunked(2).forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowApps.forEach { app ->
                                AppIconView(
                                    app = app,
                                    size = 44.dp,
                                    shapeStyle = iconShape,
                                    modifier = Modifier.clickable { onLaunchApp(app) }
                                )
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
private fun HubActionTile(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    LiquidGlassCard(
        cornerRadius = 20.dp,
        elevated = active,
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (active) tokens.accent.copy(alpha = 0.2f) else Color.Transparent)
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) tokens.accent else tokens.textPrimary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                color = if (active) tokens.accent else tokens.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MiniTelemetryStat(label: String, value: String, sub: String) {
    val tokens = LocalTitaniumTokens.current
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, color = tokens.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = tokens.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(sub, color = tokens.accent, fontSize = 10.sp)
    }
}

@Composable
private fun SmallGlassIconBtn(icon: ImageVector, primary: Boolean, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = Modifier
            .size(if (primary) 38.dp else 32.dp)
            .clip(CircleShape)
            .background(if (primary) tokens.accent else tokens.cardSurface)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (primary) Color.Black else tokens.textPrimary,
            modifier = Modifier.size(if (primary) 20.dp else 17.dp)
        )
    }
}

@Composable
private fun PageIndicatorPill(currentPage: Int, labels: List<String>) {
    val tokens = LocalTitaniumTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { idx, _ ->
            val selected = idx == currentPage
            val width by animateDpAsState(if (selected) 24.dp else 7.dp, label = "dotW")
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(if (selected) tokens.accent else tokens.textSecondary.copy(alpha = 0.35f))
            )
        }
    }
}
