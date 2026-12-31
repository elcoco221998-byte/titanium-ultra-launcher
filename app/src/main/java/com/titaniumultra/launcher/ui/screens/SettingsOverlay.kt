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
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AccentPreset
import com.titaniumultra.launcher.data.ClockStyle
import com.titaniumultra.launcher.data.FontStylePreset
import com.titaniumultra.launcher.data.GestureAction
import com.titaniumultra.launcher.data.GpuShaderMode
import com.titaniumultra.launcher.data.IconShapeStyle
import com.titaniumultra.launcher.data.IconTintMode
import com.titaniumultra.launcher.data.LauncherSettings
import com.titaniumultra.launcher.data.ThemeMode
import com.titaniumultra.launcher.system.TitaniumAccessibilityService
import com.titaniumultra.launcher.ui.components.LiquidGlassCard
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import kotlin.math.roundToInt

@Composable
fun SettingsOverlay(
    settings: LauncherSettings,
    shizukuReady: Boolean,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateGpuShader: (GpuShaderMode) -> Unit,
    onUpdateClockStyle: (ClockStyle) -> Unit,
    onUpdateFontStyle: (FontStylePreset) -> Unit,
    onUpdateIconTint: (IconTintMode) -> Unit,
    onUpdateAccent: (AccentPreset) -> Unit,
    onUpdateScrim: (Float) -> Unit,
    onUpdateDynamicEffects: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onUpdateColumns: (Int) -> Unit,
    onUpdateIconSize: (Int) -> Unit,
    onUpdateIconShape: (IconShapeStyle) -> Unit,
    onUpdateShowLabels: (Boolean) -> Unit,
    onUpdateUse24h: (Boolean) -> Unit,
    onUpdateWidgets: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onUpdateWeatherCity: (String) -> Unit,
    onUpdateGestures: (GestureAction?, GestureAction?, GestureAction?, GestureAction?) -> Unit,
    onUpdateBiometricVault: (Boolean) -> Unit,
    onOpenLauncherLock: () -> Unit,
    onOpenWallpaperGallery: () -> Unit,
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
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Lumina Crystal Studio", color = tokens.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Interfaz Clara · Launcher Fijo · Shizuku · 4K", color = tokens.textSecondary, fontSize = 11.sp)
                }
            }
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary) }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                SettingsCard(title = "LAUNCHER FIJO Y SHIZUKU S25 ULTRA") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenLauncherLock,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (settings.launcherLockEnabled) Color(0xFF059669) else tokens.accent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (settings.launcherLockEnabled) "Launcher Fijo ACTIVO (Toca para desactivar / cambiar)" else "Poner Launcher Fijo (No volver a Samsung)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = onOpenShizukuCenter,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (shizukuReady) Color(0xFF0D9488) else Color(0xFF0F172A),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (shizukuReady) "Shizuku Modo Dios ACTIVO" else "Conectar Shizuku Modo Dios", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onOpenWallpaperGallery,
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.accentSecondary, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Galería de Fondos 4K Claros (16 Fondos)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onOpenHomeSettings,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0), contentColor = tokens.textPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Elegir Launcher", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = onOpenAccessibilitySettings,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (accessibilityActive) Color(0xFFD1FAE5) else Color(0xFFE2E8F0),
                                    contentColor = tokens.textPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (accessibilityActive) "Gestos OK" else "Accesibilidad", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                SettingsCard(title = "TEMAS CLAROS CRISTAL Y ACENTOS") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) tokens.accent.copy(alpha = 0.14f) else Color(0xFFF8FAFC))
                                    .border(if (selected) 1.4.dp else 0.8.dp, if (selected) tokens.accent else tokens.cardBorder, RoundedCornerShape(14.dp))
                                    .clickable { onUpdateTheme(mode) }.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.displayName, color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
                                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(preset.colorHex))
                                        .border(if (selected) 2.5.dp else 1.dp, Color(0xFF0F172A), CircleShape)
                                        .clickable { onUpdateAccent(preset) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text("Transparencia del cristal sobre tu fondo: ${(settings.wallpaperScrimAlpha * 100).roundToInt()}%", color = tokens.textSecondary, fontSize = 12.sp)
                        Slider(value = settings.wallpaperScrimAlpha, onValueChange = onUpdateScrim, valueRange = 0f..1f, colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent))
                    }
                }
            }

            item {
                SettingsCard(title = "RELOJ, TIPOGRAFÍA Y FONDOS VIVOS GPU") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Estilo de reloj", color = tokens.textSecondary, fontSize = 12.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ClockStyle.entries) { st -> SelectableChip(st.displayName, settings.clockStyle == st) { onUpdateClockStyle(st) } }
                        }
                        Text("Tipografía", color = tokens.textSecondary, fontSize = 12.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(FontStylePreset.entries) { f -> SelectableChip(f.displayName, settings.fontStyle == f) { onUpdateFontStyle(f) } }
                        }
                        Text("Fondo vivo luminoso GPU", color = tokens.textSecondary, fontSize = 12.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(GpuShaderMode.entries) { s -> SelectableChip(s.displayName, settings.gpuShaderMode == s) { onUpdateGpuShader(s) } }
                        }
                        ToggleRow("Reloj formato 24 horas", settings.use24HourClock, onUpdateUse24h)
                    }
                }
            }

            item {
                SettingsCard(title = "EFECTOS, AUDIO Y CUADRÍCULA") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToggleRow("Sonidos Espaciales UI 48kHz", settings.enableUiSounds) { onUpdateDynamicEffects(null, null, null, null, null, it) }
                        ToggleRow("Parallax 3D suave con Giroscopio", settings.enable3DParallax) { onUpdateDynamicEffects(null, null, it, null, null, null) }
                        ToggleRow("Borde luminoso animado", settings.enableEdgeLighting) { onUpdateDynamicEffects(null, it, null, null, null, null) }
                        ToggleRow("Vibración Háptica Pro", settings.enableHaptics) { onUpdateDynamicEffects(null, null, null, null, it, null) }
                        Text("Columnas del cajón: ${settings.drawerColumns}", color = tokens.textPrimary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 4, 5, 6).forEach { cols -> SelectableChip("${cols}×", settings.drawerColumns == cols, Modifier.weight(1f)) { onUpdateColumns(cols) } }
                        }
                        Text("Forma de íconos", color = tokens.textPrimary, fontSize = 13.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IconShapeStyle.entries) { style -> SelectableChip(style.displayName, settings.iconShape == style) { onUpdateIconShape(style) } }
                        }
                        Text("Filtro de íconos", color = tokens.textPrimary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconTintMode.entries.forEach { tint -> SelectableChip(tint.displayName, settings.iconTintMode == tint, Modifier.weight(1f)) { onUpdateIconTint(tint) } }
                        }
                        Slider(value = settings.iconSizeDp.toFloat(), onValueChange = { onUpdateIconSize(it.roundToInt()) }, valueRange = 44f..64f, steps = 4, colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent))
                        ToggleRow("Mostrar nombres de apps", settings.showAppLabels, onUpdateShowLabels)
                    }
                }
            }

            item {
                SettingsCard(title = "CLIMA, GESTOS Y BÓVEDA PRIVADA") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = cityInput, onValueChange = { cityInput = it }, label = { Text("Ciudad del clima") }, leadingIcon = { Icon(Icons.Rounded.LocationCity, contentDescription = null) }, singleLine = true, modifier = Modifier.weight(1f))
                            Button(onClick = { onUpdateWeatherCity(cityInput) }, colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = Color.White)) { Text("Guardar") }
                        }
                        GestureSelectorRow("Doble toque en inicio", settings.doubleTapAction) { onUpdateGestures(it, null, null, null) }
                        GestureSelectorRow("Deslizar hacia abajo", settings.swipeDownAction) { onUpdateGestures(null, it, null, null) }
                        ToggleRow("Desbloqueo de Bóveda con Huella", settings.biometricVaultEnabled, onUpdateBiometricVault)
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
            Text(title, color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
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
        modifier = modifier.clip(RoundedCornerShape(14.dp))
            .background(if (selected) tokens.accent else Color(0xFFF1F5F9))
            .border(1.dp, if (selected) tokens.accent else tokens.cardBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }.padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) Color.White else tokens.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun GestureSelectorRow(title: String, current: GestureAction, onSelect: (GestureAction) -> Unit) {
    val tokens = LocalTitaniumTokens.current
    val options = GestureAction.entries
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFF8FAFC))
            .border(0.8.dp, tokens.cardBorder, RoundedCornerShape(12.dp))
            .clickable { onSelect(options[(options.indexOf(current) + 1) % options.size]) }.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = tokens.textPrimary, fontSize = 13.sp)
        Text(current.displayName, color = tokens.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
