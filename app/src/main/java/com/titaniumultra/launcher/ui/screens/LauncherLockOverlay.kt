package com.titaniumultra.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.ui.components.LiquidGlassCard
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherUiState

@Composable
fun LauncherLockOverlay(
    uiState: LauncherUiState,
    onToggleLauncherLock: (Boolean) -> Unit,
    onToggleFreezeSamsung: (Boolean) -> Unit,
    onRequestRoleHome: () -> Unit,
    onSwitchBackToSamsung: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenShizuku: () -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val settings = uiState.settings
    val shizukuReady = uiState.shizukuState.isReady
    val isDefault = uiState.isCurrentlyDefaultHome

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.glassSurface)
            .padding(top = topPadding + 14.dp, bottom = bottomPadding + 14.dp, start = 20.dp, end = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (settings.launcherLockEnabled) Color(0xFF059669).copy(alpha = 0.16f) else tokens.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (settings.launcherLockEnabled) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = null,
                        tint = if (settings.launcherLockEnabled) Color(0xFF059669) else tokens.accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Launcher Fijo S25 Ultra", color = tokens.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Evita que cambie solo a Samsung One UI", color = tokens.textSecondary, fontSize = 12.sp)
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary)
            }
        }

        // Current Live Status Card
        LiquidGlassCard(cornerRadius = 24.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isDefault) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                        contentDescription = null,
                        tint = if (isDefault) Color(0xFF059669) else Color(0xFFEA580C),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isDefault) "Lumina Ultra es tu Launcher Principal" else "Samsung One UI sigue predeterminado",
                            color = tokens.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (settings.launcherLockEnabled) {
                                if (settings.launcherFreezeSamsungHome) "Bloqueo Total ACTIVO (One UI Home pausado)" else "Modo Fijo ACTIVO (protegido al presionar Inicio)"
                            } else {
                                "Modo Fijo desactivado — cambio libre permitido"
                            },
                            color = if (settings.launcherLockEnabled) Color(0xFF059669) else tokens.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                if (!isDefault) {
                    Button(
                        onClick = onRequestRoleHome,
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Establecer como Launcher Predeterminado", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Main Toggle: Poner Launcher Fijo ON/OFF
        LiquidGlassCard(cornerRadius = 24.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Poner Launcher Fijo", color = tokens.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Fija este launcher como principal para que el botón Inicio nunca regrese a Samsung. Desactívalo cuando quieras cambiar.",
                            color = tokens.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = settings.launcherLockEnabled,
                        onCheckedChange = onToggleLauncherLock
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(tokens.cardBorder))

                // Extreme Shizuku Lock Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bloqueo Total con Shizuku", color = tokens.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (shizukuReady) {
                                "Congela temporalmente Samsung One UI Home mientras Modo Fijo está activo y lo reactiva automáticamente al desactivarlo."
                            } else {
                                "Autoriza Shizuku para fijarlo por comando del sistema y congelar Samsung One UI Home."
                            },
                            color = tokens.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = settings.launcherFreezeSamsungHome,
                        enabled = shizukuReady,
                        onCheckedChange = onToggleFreezeSamsung
                    )
                }

                if (!shizukuReady) {
                    OutlinedButton(
                        onClick = onOpenShizuku,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Conectar Shizuku para Bloqueo Total", color = tokens.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Instant Safe Exit / Switch back to Samsung One UI
        LiquidGlassCard(cornerRadius = 24.dp, elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CAMBIAR DE LAUNCHER CUANDO QUIERAS", color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text(
                    "Si quieres volver al launcher original de Samsung One UI o probar otro, toca este botón: desactiva el Modo Fijo de forma segura, reactiva One UI Home y abre el selector.",
                    color = tokens.textSecondary,
                    fontSize = 12.sp
                )
                Button(
                    onClick = onSwitchBackToSamsung,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A), contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Desactivar Fijo y Volver a Samsung One UI", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenHomeSettings,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Abrir selector de Launcher de Android", color = tokens.textPrimary)
                }
            }
        }
    }
}
