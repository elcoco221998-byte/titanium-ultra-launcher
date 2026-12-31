package com.titaniumultra.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AccentPreset
import com.titaniumultra.launcher.data.GestureAction
import com.titaniumultra.launcher.data.GpuShaderMode
import com.titaniumultra.launcher.data.IconShapeStyle
import com.titaniumultra.launcher.data.IconTintMode
import com.titaniumultra.launcher.data.LauncherSettings
import com.titaniumultra.launcher.data.ThemeMode
import com.titaniumultra.launcher.system.TitaniumAccessibilityService
import com.titaniumultra.launcher.system.WallpaperPreset
import com.titaniumultra.launcher.ui.components.LiquidGlassCard
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import kotlin.math.roundToInt

@Composable
fun SettingsOverlay(
    settings: LauncherSettings,
    shizukuReady: Boolean,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateGpuShader: (GpuShaderMode) -> Unit,
    onUpdateIconTint: (IconTintMode) -> Unit,
    onUpdateAccent: (AccentPreset) -> Unit,
    onUpdateScrim: (Float) -> Unit,
    onUpdateDynamicEffects: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onUpdateColumns: (Int) -> Unit,
    onUpdateIconSize: (Int) -> Unit,
    onUpdateIconShape: (IconShapeStyle) -> Unit,
    onUpdateShowLabels: (Boolean) -> Unit,
    onUpdateUse24h: (Boolean) -> Unit,
    onUpdateWidgets: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onUpdateWeatherCity: (String) -> Unit,
    onUpdateGestures: (GestureAction?, GestureAction?, GestureAction?, GestureAction?) -> Unit,
    onUpdateBiometricVault: (Boolean) -> Unit,
    onApplyWallpaperPreset: (WallpaperPreset) -> Unit,
    onOpenShizukuCenter: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    var cityInput by remember(settings.weatherCity) { mutableStateOf(settings.weatherCity) }
    val accessibilityActive = TitaniumAccessibilityService.isConnected()

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.glassSurface)
            .padding(top = topPadding + 12.dp, bottom = bottomPadding + 12.dp, start = 18.dp, end = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Titanium Ultra Studio v3", color = tokens.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Apex Shizuku · AGSL GPU · Galaxy S25 Ultra", color = tokens.textSecondary, fontSize = 11.sp)
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SettingsCard(title = "S25 ULTRA · SHIZUKU Y ACTIVACIÓN") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenShizukuCenter,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (shizukuReady) Color(0xFF10B981) else tokens.accent,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (shizukuReady) "Apex Shizuku ACTIVO — Abrir Modo Dios" else "Configurar Shizuku Modo Dios",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onOpenHomeSettings,
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.cardSurfaceElevated, contentColor = tokens.textPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Launcher default", fontSize = 12.sp)
                            }
                            Button(
                                onClick = onOpenAccessibilitySettings,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (accessibilityActive) Color(0xFF065F46) else tokens.cardSurfaceElevated,
                                    contentColor = tokens.textPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (accessibilityActive) "Gestos OK" else "Accesibilidad", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Real Android 15 AGSL GPU Shaders
            item {
                SettingsCard(title = "SHADERS GPU AGSL (ADRENO 830 · 120FPS)") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GpuShaderMode.entries.forEach { shader ->
                            val selected = settings.gpuShaderMode == shader
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) tokens.accent.copy(alpha = 0.2f) else Color.Transparent)
                                    .border(if (selected) 1.2.dp else 0.75.dp, if (selected) tokens.accent else tokens.cardBorder, RoundedCornerShape(14.dp))
                                    .clickable { onUpdateGpuShader(shader) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(shader.displayName, color = tokens.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(shader.subtitle, color = tokens.textSecondary, fontSize = 11.sp)
                                }
                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = tokens.accent)
                            }
                        }
                    }
                }
            }

            item {
                SettingsCard(title = "MOTOR DINÁMICO 120Hz") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToggleRow("Edge Lighting OLED animado en bordes", settings.enableEdgeLighting) {
                            onUpdateDynamicEffects(null, it, null, null, null)
                        }
                        ToggleRow("Aurora Líquida (cuando Shader está en Off)", settings.enableAuroraBackground) {
                            onUpdateDynamicEffects(it, null, null, null, null)
                        }
                        ToggleRow("Parallax 3D con Giroscopio S25", settings.enable3DParallax) {
                            onUpdateDynamicEffects(null, null, it, null, null)
                        }
                        ToggleRow("Isla Dinámica (Media + Pomodoro + Shizuku)", settings.enableDynamicIsland) {
                            onUpdateDynamicEffects(null, null, null, it, null)
                        }
                        ToggleRow("Vibración Háptica Lineal Pro", settings.enableHaptics) {
                            onUpdateDynamicEffects(null, null, null, null, it)
                        }
                    }
                }
            }

            // Generative QHD+ Wallpaper Studio
            item {
                SettingsCard(title = "ESTUDIO DE FONDOS QHD+ (1440×3120)") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Genera y aplica un fondo OLED nativo directo a tu S25 Ultra:", color = tokens.textSecondary, fontSize = 11.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(WallpaperPreset.entries) { preset ->
                                Box(
                                    modifier = Modifier
                                        .width(120.dp)
                                        .height(82.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(preset.baseHex), Color(preset.accent1), Color(preset.accent2))
                                            )
                                        )
                                        .border(1.dp, tokens.cardBorder, RoundedCornerShape(16.dp))
                                        .clickable { onApplyWallpaperPreset(preset) }
                                        .padding(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(18.dp).align(Alignment.TopEnd))
                                    Text(
                                        text = preset.title,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SettingsCard(title = "TEMAS LIQUID GLASS & ACENTOS") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) tokens.accent.copy(alpha = 0.2f) else Color.Transparent)
                                    .border(if (selected) 1.2.dp else 0.75.dp, if (selected) tokens.accent else tokens.cardBorder, RoundedCornerShape(14.dp))
                                    .clickable { onUpdateTheme(mode) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.displayName, color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(mode.subtitle, color = tokens.textSecondary, fontSize = 11.sp)
                                }
                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = tokens.accent)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(AccentPreset.entries) { preset ->
                                val selected = settings.accentPreset == preset
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.colorHex))
                                        .border(if (selected) 2.5.dp else 1.dp, Color.White, CircleShape)
                                        .clickable { onUpdateAccent(preset) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text("Intensidad Shader / Oscuridad OLED: ${(settings.wallpaperScrimAlpha * 100).roundToInt()}%", color = tokens.textSecondary, fontSize = 12.sp)
                        Slider(
                            value = settings.wallpaperScrimAlpha,
                            onValueChange = onUpdateScrim,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                        )
                    }
                }
            }

            item {
                SettingsCard(title = "CUADRÍCULA, ÍCONOS Y FILTROS") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Columnas del cajón: ${settings.drawerColumns}", color = tokens.textPrimary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 4, 5, 6).forEach { cols ->
                                SelectableChip("${cols}×", settings.drawerColumns == cols, Modifier.weight(1f)) { onUpdateColumns(cols) }
                            }
                        }
                        Text("Filtro visual de íconos", color = tokens.textPrimary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconTintMode.entries.forEach { tint ->
                                SelectableChip(tint.displayName, settings.iconTintMode == tint, Modifier.weight(1f)) { onUpdateIconTint(tint) }
                            }
                        }
                        Text("Tamaño de íconos: ${settings.iconSizeDp}dp", color = tokens.textPrimary, fontSize = 13.sp)
                        Slider(
                            value = settings.iconSizeDp.toFloat(),
                            onValueChange = { onUpdateIconSize(it.roundToInt()) },
                            valueRange = 42f..64f,
                            steps = 5,
                            colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                        )
                        Text("Estilo de íconos", color = tokens.textPrimary, fontSize = 13.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IconShapeStyle.entries) { style ->
                                SelectableChip(style.displayName, settings.iconShape == style) { onUpdateIconShape(style) }
                            }
                        }
                        ToggleRow("Mostrar nombres de apps", settings.showAppLabels, onUpdateShowLabels)
                        ToggleRow("Reloj formato 24 horas", settings.use24HourClock, onUpdateUse24h)
                    }
                }
            }

            item {
                SettingsCard(title = "CLIMA, S-PEN, GESTOS Y BÓVEDA") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ToggleRow("Widget de Clima en vivo", settings.showWeatherWidget) { onUpdateWidgets(null, it, null, null, null) }
                        ToggleRow("Orbe flotante Air Command S-Pen", settings.showSPenPill) { onUpdateWidgets(null, null, null, null, it) }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cityInput,
                                onValueChange = { cityInput = it },
                                label = { Text("Ciudad del clima") },
                                leadingIcon = { Icon(Icons.Rounded.LocationCity, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onUpdateWeatherCity(cityInput) },
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = Color.Black)
                            ) { Text("Guardar") }
                        }
                        GestureSelectorRow("Doble toque en inicio", settings.doubleTapAction) { onUpdateGestures(it, null, null, null) }
                        GestureSelectorRow("Deslizar hacia abajo", settings.swipeDownAction) { onUpdateGestures(null, it, null, null) }
                        ToggleRow("Desbloqueo con Huella Ultrasónica", settings.biometricVaultEnabled, onUpdateBiometricVault)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    LiquidGlassCard(cornerRadius = 22.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = tokens.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SelectableChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) tokens.accent.copy(alpha = 0.24f) else Color.Transparent)
            .border(if (selected) 1.2.dp else 0.75.dp, if (selected) tokens.accent else tokens.cardBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) tokens.textPrimary else tokens.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun GestureSelectorRow(title: String, current: GestureAction, onSelect: (GestureAction) -> Unit) {
    val tokens = LocalTitaniumTokens.current
    val options = GestureAction.entries
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(12.dp))
            .clickable { onSelect(options[(options.indexOf(current) + 1) % options.size]) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = tokens.textPrimary, fontSize = 13.sp)
        Text(current.displayName, color = tokens.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
