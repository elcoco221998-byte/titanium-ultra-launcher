package com.titaniumultra.launcher.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.data.DeviceTelemetry
import com.titaniumultra.launcher.data.GestureAction
import com.titaniumultra.launcher.data.WeatherSnapshot
import com.titaniumultra.launcher.ui.components.AppIconView
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherOverlay
import com.titaniumultra.launcher.viewmodel.LauncherUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onOpenOverlay: (LauncherOverlay) -> Unit,
    onExecuteGesture: (GestureAction) -> Unit,
    onToggleFlashlight: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val settings = uiState.settings
    var currentDate by remember { mutableStateOf(Date()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentDate = Date()
            delay(15_000L)
        }
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    var gestureFired by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.scrimBaseColor.copy(alpha = settings.wallpaperScrimAlpha))
            .pointerInput(settings.doubleTapAction) {
                detectTapGestures(
                    onDoubleTap = { onExecuteGesture(settings.doubleTapAction) },
                    onLongPress = { onOpenOverlay(LauncherOverlay.Settings) }
                )
            }
            .pointerInput(settings.swipeDownAction, settings.swipeLeftAction, settings.swipeRightAction) {
                detectDragGestures(
                    onDragStart = {
                        dragAccumX = 0f
                        dragAccumY = 0f
                        gestureFired = false
                    },
                    onDragEnd = {
                        dragAccumX = 0f
                        dragAccumY = 0f
                        gestureFired = false
                    },
                    onDragCancel = {
                        dragAccumX = 0f
                        dragAccumY = 0f
                        gestureFired = false
                    },
                    onDrag = { _, dragAmount ->
                        if (gestureFired) return@detectDragGestures
                        dragAccumX += dragAmount.x
                        dragAccumY += dragAmount.y
                        val threshold = 95f
                        if (abs(dragAccumY) > abs(dragAccumX) && abs(dragAccumY) > threshold) {
                            gestureFired = true
                            if (dragAccumY < 0f) {
                                onOpenOverlay(LauncherOverlay.AppDrawer)
                            } else {
                                onExecuteGesture(settings.swipeDownAction)
                            }
                        } else if (abs(dragAccumX) > abs(dragAccumY) && abs(dragAccumX) > threshold * 1.2f) {
                            gestureFired = true
                            if (dragAccumX < 0f) {
                                onExecuteGesture(settings.swipeLeftAction)
                            } else {
                                onExecuteGesture(settings.swipeRightAction)
                            }
                        }
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = statusPadding + 16.dp,
                    bottom = navPadding + 14.dp,
                    start = 22.dp,
                    end = 22.dp
                )
        ) {
            // 1. Minimalist Hero Clock + Date + Live Weather
            MinimalHeroHeader(
                date = currentDate,
                use24Hour = settings.use24HourClock,
                showWeather = settings.showWeatherWidget,
                weather = uiState.weather,
                isSPenDetected = uiState.isSPenDetected,
                onClickClock = onOpenClock,
                onClickWeather = onRefreshWeather
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Modular Pro Widgets (Telemetry + Calendar + Quick Toggles)
            if (settings.showTelemetryWidget) {
                S25TelemetryCard(telemetry = uiState.telemetry)
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (settings.showCalendarWidget) {
                CompactCalendarWidget(
                    date = currentDate,
                    pinnedNote = settings.notes.firstOrNull { it.pinned }?.text
                        ?: settings.notes.firstOrNull()?.text,
                    onOpenCalendar = onOpenCalendar,
                    onOpenNotes = { onOpenOverlay(LauncherOverlay.SPenQuickNote) }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (settings.showQuickControls) {
                QuickControlsStrip(
                    isFlashlightOn = uiState.telemetry.isFlashlightOn,
                    onToggleFlashlight = onToggleFlashlight,
                    onOpenSPenNote = { onOpenOverlay(LauncherOverlay.SPenQuickNote) },
                    onOpenVault = { onOpenOverlay(LauncherOverlay.PrivateVault) },
                    onOpenCamera = onOpenCamera,
                    onOpenSettings = { onOpenOverlay(LauncherOverlay.Settings) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 3. Niagara-Inspired One-Handed Favorites List (Thumb-Reach Zone)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "FAVORITAS",
                    color = tokens.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp
                )
                Text(
                    text = "Mantén pulsado para opciones",
                    color = tokens.textSecondary.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(uiState.favoriteApps, key = { it.componentKey }) { app ->
                    NiagaraFavoriteRow(
                        app = app,
                        iconSizeDp = (settings.iconSizeDp - 8).coerceIn(36, 52),
                        shapeStyle = settings.iconShape,
                        showLabel = settings.showAppLabels,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(app) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. Bottom Thumb-Zone Universal Search Bar + Classic Grid Drawer Button
            BottomThumbDock(
                onOpenSearch = { onOpenOverlay(LauncherOverlay.UniversalSearch) },
                onOpenDrawer = { onOpenOverlay(LauncherOverlay.AppDrawer) }
            )
        }

        // Floating S-Pen Air Command Edge Pill (Right Thumb / Stylus Zone)
        AnimatedVisibility(
            visible = settings.showSPenPill,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
        ) {
            val pillBorder = if (uiState.isSPenDetected) tokens.accent else tokens.cardBorder
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 10.dp, bottomEnd = 10.dp))
                    .background(tokens.glassSurface)
                    .border(if (uiState.isSPenDetected) 1.5.dp else 0.8.dp, pillBorder, RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 10.dp, bottomEnd = 10.dp))
                    .clickable { onOpenOverlay(LauncherOverlay.SPenAirMenu) }
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Draw,
                        contentDescription = "Menú S-Pen",
                        tint = tokens.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "S",
                        color = tokens.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalHeroHeader(
    date: Date,
    use24Hour: Boolean,
    showWeather: Boolean,
    weather: WeatherSnapshot,
    isSPenDetected: Boolean,
    onClickClock: () -> Unit,
    onClickWeather: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val timePattern = if (use24Hour) "HH:mm" else "h:mm"
    val timeText = SimpleDateFormat(timePattern, Locale.getDefault()).format(date)
    val amPm = if (use24Hour) "" else SimpleDateFormat("a", Locale.getDefault()).format(date).uppercase()
    val dateText = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES")).format(date)
        .replaceFirstChar { it.uppercase() }

    val hour = Calendar.getInstance().apply { time = date }.get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 5..11 -> "Buenos días · S25 Ultra"
        in 12..18 -> "Buenas tardes · S25 Ultra"
        else -> "Buenas noches · S25 Ultra"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.clickable { onClickClock() }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = greeting,
                    color = tokens.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.6.sp
                )
                if (isSPenDetected) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "S-PEN ACTIVO",
                        color = tokens.accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(tokens.accent.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = timeText,
                    color = tokens.textPrimary,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (-2.5).sp
                )
                if (amPm.isNotEmpty()) {
                    Text(
                        text = amPm,
                        color = tokens.textSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 6.dp, bottom = 12.dp)
                    )
                }
            }
            Text(
                text = dateText,
                color = tokens.textSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
        }

        if (showWeather) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(tokens.cardSurface)
                    .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(16.dp))
                    .clickable { onClickWeather() }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = "Clima",
                        tint = tokens.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${weather.temperatureC}°",
                        color = tokens.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Light
                    )
                }
                Text(
                    text = weather.city,
                    color = tokens.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${weather.conditionText} · ${weather.highC}°/${weather.lowC}°",
                    color = tokens.textSecondary,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun S25TelemetryCard(telemetry: DeviceTelemetry) {
    val tokens = LocalTitaniumTokens.current
    val ramProgress = (telemetry.ramUsedGb / telemetry.ramTotalGb.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val storageProgress = (telemetry.storageUsedGb / telemetry.storageTotalGb.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val batteryProgress = (telemetry.batteryPercent / 100f).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(tokens.cardSurface)
            .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TelemetryMetricColumn(
            modifier = Modifier.weight(1f),
            icon = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
            title = "${telemetry.batteryPercent}%",
            subtitle = "${String.format(Locale.US, "%.1f", telemetry.batteryTempC)}°C · ${if (telemetry.isCharging) "Cargando" else "Batería"}",
            progress = batteryProgress,
            accent = if (telemetry.batteryPercent <= 20) Color(0xFFFB7185) else tokens.accent
        )
        TelemetryMetricColumn(
            modifier = Modifier.weight(1f),
            icon = Icons.Rounded.Memory,
            title = "${String.format(Locale.US, "%.1f", telemetry.ramUsedGb)} GB",
            subtitle = "RAM de ${String.format(Locale.US, "%.0f", telemetry.ramTotalGb)} GB",
            progress = ramProgress,
            accent = tokens.accent
        )
        TelemetryMetricColumn(
            modifier = Modifier.weight(1f),
            icon = Icons.Rounded.Storage,
            title = "${telemetry.storageUsedGb.toInt()} GB",
            subtitle = "de ${telemetry.storageTotalGb.toInt()} GB",
            progress = storageProgress,
            accent = tokens.accent
        )
    }
}

@Composable
private fun TelemetryMetricColumn(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    progress: Float,
    accent: Color
) {
    val tokens = LocalTitaniumTokens.current
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                color = tokens.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = tokens.textSecondary,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape),
            color = accent,
            trackColor = tokens.cardBorder
        )
    }
}

@Composable
private fun CompactCalendarWidget(
    date: Date,
    pinnedNote: String?,
    onOpenCalendar: () -> Unit,
    onOpenNotes: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val cal = Calendar.getInstance().apply { time = date }
    val dayProgress = ((cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)) / 1440f).coerceIn(0f, 1f)
    val weekOfYear = cal.get(Calendar.WEEK_OF_YEAR)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(tokens.cardSurface)
            .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(16.dp))
            .clickable { if (pinnedNote != null) onOpenNotes() else onOpenCalendar() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.CalendarMonth,
            contentDescription = "Agenda",
            tint = tokens.accent,
            modifier = Modifier
                .size(20.dp)
                .clickable { onOpenCalendar() }
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = pinnedNote ?: "Semana $weekOfYear · Día ${(dayProgress * 100).toInt()}% completado",
                color = tokens.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (pinnedNote != null) "Nota rápida S-Pen · Toca para editar" else "Toca para abrir Calendario",
                color = tokens.textSecondary,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun QuickControlsStrip(
    isFlashlightOn: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenSPenNote: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickTogglePill(
            modifier = Modifier.weight(1f),
            icon = if (isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
            label = "Flash",
            active = isFlashlightOn,
            onClick = onToggleFlashlight
        )
        QuickTogglePill(
            modifier = Modifier.weight(1f),
            icon = Icons.Rounded.EditNote,
            label = "Nota",
            active = false,
            onClick = onOpenSPenNote
        )
        QuickTogglePill(
            modifier = Modifier.weight(1f),
            icon = Icons.Rounded.Lock,
            label = "Bóveda",
            active = false,
            onClick = onOpenVault
        )
        QuickTogglePill(
            modifier = Modifier.weight(1f),
            icon = Icons.Rounded.CameraAlt,
            label = "Cámara",
            active = false,
            onClick = onOpenCamera
        )
        QuickTogglePill(
            modifier = Modifier.weight(1f),
            icon = Icons.Rounded.Tune,
            label = "Pro",
            active = false,
            onClick = onOpenSettings
        )
    }
}

@Composable
private fun QuickTogglePill(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) tokens.accent.copy(alpha = 0.22f) else tokens.cardSurface)
            .border(
                width = 0.75.dp,
                color = if (active) tokens.accent else tokens.cardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) tokens.accent else tokens.textPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = if (active) tokens.accent else tokens.textSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NiagaraFavoriteRow(
    app: AppEntry,
    iconSizeDp: Int,
    shapeStyle: com.titaniumultra.launcher.data.IconShapeStyle,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(tokens.cardSurface.copy(alpha = 0.65f), Color.Transparent)
                )
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconView(
            app = app,
            size = iconSizeDp.dp,
            shapeStyle = shapeStyle
        )
        if (showLabel) {
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = app.label,
                color = tokens.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomThumbDock(
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(tokens.glassSurface)
                .border(0.9.dp, tokens.cardBorder, RoundedCornerShape(26.dp))
                .clickable { onOpenSearch() }
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Búsqueda universal",
                tint = tokens.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Buscar apps, 24*7, >linterna...",
                color = tokens.textSecondary,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(tokens.glassSurface)
                .border(0.9.dp, tokens.accent.copy(alpha = 0.45f), CircleShape)
                .clickable { onOpenDrawer() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = "Cajón de aplicaciones",
                tint = tokens.accent,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
