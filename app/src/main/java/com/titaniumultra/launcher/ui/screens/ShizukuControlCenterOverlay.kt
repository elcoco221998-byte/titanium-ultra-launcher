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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.shizuku.ShizukuState
import com.titaniumultra.launcher.ui.components.AppIconView
import com.titaniumultra.launcher.ui.components.LiquidGlassCard
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherUiState

@Composable
fun ShizukuControlCenterOverlay(
    uiState: LauncherUiState,
    onRequestPermission: () -> Unit,
    onOpenShizukuApp: () -> Unit,
    onRefreshState: () -> Unit,
    onSetRefreshRate: (String) -> Unit,
    onSetAnimScale: (Float) -> Unit,
    onSetDensity: (Int?) -> Unit,
    onRamBoost: () -> Unit,
    onCaptureScreenshot: () -> Unit,
    onForceDoze: () -> Unit,
    onFreezeApp: (String) -> Unit,
    onUnfreezeApp: (String) -> Unit,
    onForceStopApp: (String) -> Unit,
    onExecCommand: (String) -> Unit,
    onClearTerminal: () -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val shizuku: ShizukuState = uiState.shizukuState
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Sistema Pro, 1 = App Freezer, 2 = Terminal ADB
    var freezerFilter by remember { mutableStateOf("") }
    var terminalInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        onRefreshState()
    }

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.union(WindowInsets.ime).asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.glassSurface)
            .padding(top = topPadding + 12.dp, bottom = bottomPadding + 12.dp, start = 18.dp, end = 18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (shizuku.isReady) Color(0xFF10B981).copy(alpha = 0.22f) else tokens.accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = if (shizuku.isReady) Color(0xFF10B981) else tokens.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Apex Shizuku Pro",
                        color = tokens.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = shizuku.modeLabel,
                        color = if (shizuku.isReady) Color(0xFF10B981) else Color(0xFFF59E0B),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Row {
                IconButton(onClick = onRefreshState) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar Shizuku", tint = tokens.accent)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Connection / Authorization Banner when Shizuku isn't fully ready
        if (!shizuku.isReady) {
            LiquidGlassCard(cornerRadius = 20.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = shizuku.lastStatusMessage,
                        color = tokens.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onRequestPermission,
                            enabled = shizuku.isBinderAlive,
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = Color.Black),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Autorizar Shizuku", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onOpenShizukuApp,
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.cardSurfaceElevated, contentColor = tokens.textPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (shizuku.isShizukuInstalled) "Abrir Shizuku" else "Instalar Shizuku", fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 3 Mode Tabs
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ShizukuTabPill("Sistema Pro", activeTab == 0, Modifier.weight(1f)) { activeTab = 0 }
            ShizukuTabPill("App Freezer", activeTab == 1, Modifier.weight(1f)) { activeTab = 1 }
            ShizukuTabPill("Terminal ADB", activeTab == 2, Modifier.weight(1f)) { activeTab = 2 }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (activeTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    item {
                        LiquidGlassCard(cornerRadius = 22.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("PANTALLA S25 ULTRA — TASA DE REFRESCO", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ActionChipBtn("120Hz Fijo", Modifier.weight(1f)) { onSetRefreshRate("120hz") }
                                    ActionChipBtn("Adaptativo", Modifier.weight(1f)) { onSetRefreshRate("adaptive") }
                                    ActionChipBtn("60Hz Ahorro", Modifier.weight(1f)) { onSetRefreshRate("60hz") }
                                }
                            }
                        }
                    }

                    item {
                        LiquidGlassCard(cornerRadius = 22.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ESCALA DE ANIMACIONES DEL SISTEMA", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ActionChipBtn("0×", Modifier.weight(1f)) { onSetAnimScale(0f) }
                                    ActionChipBtn("0.25×", Modifier.weight(1f)) { onSetAnimScale(0.25f) }
                                    ActionChipBtn("0.5× Pro", Modifier.weight(1f)) { onSetAnimScale(0.5f) }
                                    ActionChipBtn("1.0×", Modifier.weight(1f)) { onSetAnimScale(1.0f) }
                                }
                            }
                        }
                    }

                    item {
                        LiquidGlassCard(cornerRadius = 22.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("DENSIDAD DPI EN VIVO (WM DENSITY)", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ActionChipBtn("450 Pro", Modifier.weight(1f)) { onSetDensity(450) }
                                    ActionChipBtn("500 Ultra", Modifier.weight(1f)) { onSetDensity(500) }
                                    ActionChipBtn("Restaurar", Modifier.weight(1f)) { onSetDensity(null) }
                                }
                            }
                        }
                    }

                    item {
                        LiquidGlassCard(cornerRadius = 22.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("HERRAMIENTAS PRIVILEGIADAS SHIZUKU", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onRamBoost,
                                        colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = Color.Black),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("RAM Boost", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = onCaptureScreenshot,
                                        colors = ButtonDefaults.buttonColors(containerColor = tokens.cardSurfaceElevated, contentColor = tokens.textPrimary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Screenshot, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Captura", fontSize = 12.sp)
                                    }
                                }
                                ActionChipBtn("Forzar Modo Doze Profundo (Batería Extrema)", Modifier.fillMaxWidth(), onForceDoze)
                            }
                        }
                    }
                }
            }

            1 -> {
                // App Freezer / Debloater
                LiquidGlassCard(cornerRadius = 999.dp, modifier = Modifier.fillMaxWidth().height(46.dp)) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AcUnit, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (freezerFilter.isEmpty()) {
                                Text("Filtrar app para congelar o forzar cierre...", color = tokens.textSecondary, fontSize = 13.sp)
                            }
                            BasicTextField(
                                value = freezerFilter,
                                onValueChange = { freezerFilter = it },
                                singleLine = true,
                                textStyle = TextStyle(color = tokens.textPrimary, fontSize = 14.sp),
                                cursorBrush = SolidColor(tokens.accent),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                val filteredApps: List<AppEntry> = remember(uiState.allApps, freezerFilter) {
                    val q = freezerFilter.trim().lowercase()
                    if (q.isEmpty()) uiState.allApps else uiState.allApps.filter {
                        it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (shizuku.frozenPackages.isNotEmpty()) {
                        item {
                            Text(
                                text = "CONGELADAS (${shizuku.frozenPackages.size})",
                                color = Color(0xFF38BDF8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(shizuku.frozenPackages.toList(), key = { "frozen_$it" }) { pkg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF0C2338))
                                    .border(0.8.dp, Color(0xFF38BDF8).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AcUnit, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(pkg, color = tokens.textPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(
                                    text = "Activar",
                                    color = Color(0xFF10B981),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { onUnfreezeApp(pkg) }.padding(6.dp)
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "APPS ACTIVAS (${filteredApps.size})",
                            color = tokens.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(filteredApps, key = { "act_${it.componentKey}" }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(tokens.cardSurface)
                                .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconView(app = app, size = 38.dp, shapeStyle = uiState.settings.iconShape, tintMode = uiState.settings.iconTintMode)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label, color = tokens.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(app.packageName, color = tokens.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { onForceStopApp(app.packageName) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.StopCircle, contentDescription = "Forzar cierre", tint = Color(0xFFF59E0B), modifier = Modifier.size(19.dp))
                            }
                            IconButton(onClick = { onFreezeApp(app.packageName) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.AcUnit, contentDescription = "Congelar app", tint = Color(0xFF38BDF8), modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }

            else -> {
                // Live ADB Shizuku Terminal
                val presets = listOf(
                    "getprop ro.product.model",
                    "dumpsys battery | head -n 14",
                    "wm size && wm density",
                    "uptime",
                    "pm list packages -3 | head -n 20"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets) { cmd ->
                        Text(
                            text = cmd.substringBefore(" "),
                            color = tokens.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(tokens.cardSurface)
                                .border(0.8.dp, tokens.cardBorder, RoundedCornerShape(12.dp))
                                .clickable { onExecCommand(cmd) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF030509))
                        .border(1.dp, tokens.cardBorder, RoundedCornerShape(18.dp))
                        .padding(12.dp)
                ) {
                    if (shizuku.terminalHistory.isEmpty()) {
                        Text(
                            text = "apex@s25ultra:~$ Listo para comandos Shizuku (UID ${if (shizuku.privilegedUid >= 0) shizuku.privilegedUid else 2000})\nToca un comando rápido arriba o escribe abajo.",
                            color = Color(0xFF64748B),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(shizuku.terminalHistory) { entry ->
                                Column {
                                    Text(
                                        text = "[${entry.timestamp}] $ ${entry.command}",
                                        color = tokens.accent,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = entry.output,
                                        color = Color(0xFFE2E8F0),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    if (shizuku.terminalHistory.isNotEmpty()) {
                        IconButton(
                            onClick = onClearTerminal,
                            modifier = Modifier.align(Alignment.TopEnd).size(30.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Limpiar consola", tint = tokens.textSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(tokens.cardSurface)
                        .border(1.dp, tokens.accent.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (terminalInput.isEmpty()) {
                            Text("Ejecutar comando shell Shizuku...", color = tokens.textSecondary, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                        }
                        BasicTextField(
                            value = terminalInput,
                            onValueChange = { terminalInput = it },
                            singleLine = true,
                            textStyle = TextStyle(color = tokens.textPrimary, fontSize = 13.sp, fontFamily = FontFamily.Monospace),
                            cursorBrush = SolidColor(tokens.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    IconButton(
                        onClick = {
                            if (terminalInput.isNotBlank()) {
                                onExecCommand(terminalInput)
                                terminalInput = ""
                            }
                        },
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(tokens.accent)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Ejecutar", tint = Color.Black, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ShizukuTabPill(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) tokens.accent.copy(alpha = 0.24f) else tokens.cardSurface)
            .border(if (selected) 1.2.dp else 0.75.dp, if (selected) tokens.accent else tokens.cardBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) tokens.textPrimary else tokens.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ActionChipBtn(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(tokens.cardSurface)
            .border(0.9.dp, tokens.cardBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = tokens.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
