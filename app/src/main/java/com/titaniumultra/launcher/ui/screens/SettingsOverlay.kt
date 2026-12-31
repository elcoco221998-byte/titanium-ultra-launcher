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
import androidx.compose.material.icons.rounded.Tune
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
import com.titaniumultra.launcher.data.GestureAction
import com.titaniumultra.launcher.data.IconShapeStyle
import com.titaniumultra.launcher.data.LauncherSettings
import com.titaniumultra.launcher.data.ThemeMode
import com.titaniumultra.launcher.system.TitaniumAccessibilityService
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import kotlin.math.roundToInt

@Composable
fun SettingsOverlay(
    settings: LauncherSettings,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateAccent: (AccentPreset) -> Unit,
    onUpdateScrim: (Float) -> Unit,
    onUpdateColumns: (Int) -> Unit,
    onUpdateIconSize: (Int) -> Unit,
    onUpdateIconShape: (IconShapeStyle) -> Unit,
    onUpdateShowLabels: (Boolean) -> Unit,
    onUpdateUse24h: (Boolean) -> Unit,
    onUpdateWidgets: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onUpdateWeatherCity: (String) -> Unit,
    onUpdateGestures: (GestureAction?, GestureAction?, GestureAction?, GestureAction?) -> Unit,
    onUpdateBiometricVault: (Boolean) -> Unit,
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
                    Text(
                        text = "Personalización Extrema",
                        color = tokens.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Titanium Ultra · Galaxy S25 Ultra Edition",
                        color = tokens.textSecondary,
                        fontSize = 11.sp
                    )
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
            // Quick S25 Ultra Activation CTA
            item {
                SettingsCard(title = "ACTIVACIÓN EN S25 ULTRA") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenHomeSettings,
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = Color.Black),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Launcher default", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onOpenAccessibilitySettings,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (accessibilityActive) Color(0xFF14532D) else tokens.cardSurface,
                                contentColor = tokens.textPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (accessibilityActive) "Gestos OK" else "Activar gestos", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Themes & Material You
            item {
                SettingsCard(title = "TEMA Y MATERIAL YOU") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) tokens.accent.copy(alpha = 0.18f) else Color.Transparent)
                                    .border(
                                        width = if (selected) 1.dp else 0.75.dp,
                                        color = if (selected) tokens.accent else tokens.cardBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onUpdateTheme(mode) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.displayName, color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    Text(mode.subtitle, color = tokens.textSecondary, fontSize = 11.sp)
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = tokens.accent)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Color de acento", color = tokens.textSecondary, fontSize = 12.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(AccentPreset.entries) { preset ->
                                val selected = settings.accentPreset == preset
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.colorHex))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) tokens.textPrimary else tokens.cardBorder,
                                            shape = CircleShape
                                        )
                                        .clickable { onUpdateAccent(preset) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Oscuridad del fondo OLED: ${(settings.wallpaperScrimAlpha * 100).roundToInt()}%",
                            color = tokens.textSecondary,
                            fontSize = 12.sp
                        )
                        Slider(
                            value = settings.wallpaperScrimAlpha,
                            onValueChange = onUpdateScrim,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                        )
                    }
                }
            }

            // Grid & Icons
            item {
                SettingsCard(title = "CUADRÍCULA E ÍCONOS") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Columnas del cajón: ${settings.drawerColumns}", color = tokens.textPrimary, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 4, 5, 6).forEach { cols ->
                                SelectableChip(
                                    label = "${cols}×",
                                    selected = settings.drawerColumns == cols,
                                    modifier = Modifier.weight(1f)
                                ) { onUpdateColumns(cols) }
                            }
                        }

                        Text("Tamaño de íconos: ${settings.iconSizeDp}dp", color = tokens.textPrimary, fontSize = 13.sp)
                        Slider(
                            value = settings.iconSizeDp.toFloat(),
                            onValueChange = { onUpdateIconSize(it.roundToInt()) },
                            valueRange = 40f..64f,
                            steps = 5,
                            colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                        )

                        Text("Forma de íconos", color = tokens.textPrimary, fontSize = 13.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IconShapeStyle.entries) { style ->
                                SelectableChip(
                                    label = style.displayName,
                                    selected = settings.iconShape == style
                                ) { onUpdateIconShape(style) }
                            }
                        }

                        ToggleRow("Mostrar nombres de apps", settings.showAppLabels, onUpdateShowLabels)
                        ToggleRow("Reloj formato 24 horas", settings.use24HourClock, onUpdateUse24h)
                    }
                }
            }

            // Pro Widgets & Weather City
            item {
                SettingsCard(title = "WIDGETS PRO Y S-PEN") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToggleRow("Telemetría S25 Ultra (Batería/RAM/Disco)", settings.showTelemetryWidget) {
                            onUpdateWidgets(it, null, null, null, null)
                        }
                        ToggleRow("Widget de Clima en vivo", settings.showWeatherWidget) {
                            onUpdateWidgets(null, it, null, null, null)
                        }
                        ToggleRow("Calendario compacto y Nota fijada", settings.showCalendarWidget) {
                            onUpdateWidgets(null, null, it, null, null)
                        }
                        ToggleRow("Barra de accesos rápidos (Flash/Bóveda)", settings.showQuickControls) {
                            onUpdateWidgets(null, null, null, it, null)
                        }
                        ToggleRow("Píldora flotante S-Pen Air Command", settings.showSPenPill) {
                            onUpdateWidgets(null, null, null, null, it)
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                            ) {
                                Text("Guardar")
                            }
                        }
                    }
                }
            }

            // Gestures
            item {
                SettingsCard(title = "GESTOS AVANZADOS") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GestureSelectorRow("Doble toque en inicio", settings.doubleTapAction) {
                            onUpdateGestures(it, null, null, null)
                        }
                        GestureSelectorRow("Deslizar hacia abajo", settings.swipeDownAction) {
                            onUpdateGestures(null, it, null, null)
                        }
                        GestureSelectorRow("Deslizar a la izquierda", settings.swipeLeftAction) {
                            onUpdateGestures(null, null, it, null)
                        }
                        GestureSelectorRow("Deslizar a la derecha", settings.swipeRightAction) {
                            onUpdateGestures(null, null, null, it)
                        }
                    }
                }
            }

            // Private Vault
            item {
                SettingsCard(title = "SEGURIDAD BÓVEDA PRIVADA") {
                    ToggleRow("Desbloqueo con Huella Ultrasónica / Biometría", settings.biometricVaultEnabled) {
                        onUpdateBiometricVault(it)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(tokens.cardSurface)
            .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            color = tokens.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        content()
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = tokens.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) tokens.accent.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.75.dp,
                color = if (selected) tokens.accent else tokens.cardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) tokens.textPrimary else tokens.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun GestureSelectorRow(
    title: String,
    current: GestureAction,
    onSelect: (GestureAction) -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val options = GestureAction.entries
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(12.dp))
            .clickable {
                val next = options[(options.indexOf(current) + 1) % options.size]
                onSelect(next)
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = tokens.textPrimary, fontSize = 13.sp)
        Text(current.displayName, color = tokens.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
