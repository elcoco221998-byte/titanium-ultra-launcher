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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.ui.components.AppIconView
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherUiState

@Composable
fun PrivateVaultOverlay(
    uiState: LauncherUiState,
    canUseBiometric: Boolean,
    onRequestBiometricUnlock: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onSetPin: (String) -> Unit,
    onUnlockDirectly: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onUnhideApp: (String) -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val settings = uiState.settings
    val hasPin = !settings.vaultPinHash.isNullOrBlank()
    val requiresLock = hasPin || (settings.biometricVaultEnabled && canUseBiometric)

    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var isCreatingPin by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isVaultUnlocked, requiresLock) {
        if (!uiState.isVaultUnlocked) {
            if (!requiresLock) {
                onUnlockDirectly()
            } else if (settings.biometricVaultEnabled && canUseBiometric) {
                onRequestBiometricUnlock()
            }
        }
    }

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.glassSurface)
            .padding(top = topPadding + 14.dp, bottom = bottomPadding + 14.dp, start = 20.dp, end = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (uiState.isVaultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = tokens.accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Bóveda Privada",
                        color = tokens.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (uiState.isVaultUnlocked) "${uiState.hiddenApps.size} apps ocultas" else "Protegida con biometría / PIN",
                        color = tokens.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!uiState.isVaultUnlocked || isCreatingPin) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isCreatingPin) "Crea un PIN de 4 dígitos" else "Desbloquea la Bóveda",
                    color = tokens.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = pinError ?: if (isCreatingPin) "Se cifra localmente con SHA-256" else "Ingresa tu PIN o usa tu huella ultrasónica",
                    color = if (pinError != null) Color(0xFFFB7185) else tokens.textSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))

                // PIN Dots
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    repeat(4) { idx ->
                        val filled = idx < pinInput.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (filled) tokens.accent else Color.Transparent)
                                .border(1.5.dp, if (filled) tokens.accent else tokens.cardBorder, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Numeric keypad
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("BIO", "0", "DEL")
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            row.forEach { key ->
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(tokens.cardSurface)
                                        .border(0.8.dp, tokens.cardBorder, CircleShape)
                                        .clickable {
                                            pinError = null
                                            when (key) {
                                                "BIO" -> if (canUseBiometric && !isCreatingPin) onRequestBiometricUnlock()
                                                "DEL" -> if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                                                else -> if (pinInput.length < 4) {
                                                    pinInput += key
                                                    if (pinInput.length == 4) {
                                                        if (isCreatingPin) {
                                                            onSetPin(pinInput)
                                                            pinInput = ""
                                                            isCreatingPin = false
                                                        } else if (hasPin) {
                                                            val ok = onVerifyPin(pinInput)
                                                            if (!ok) {
                                                                pinError = "PIN incorrecto. Intenta de nuevo."
                                                            }
                                                            pinInput = ""
                                                        } else {
                                                            pinInput = ""
                                                            pinError = "Usa tu huella o crea un PIN primero."
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    when (key) {
                                        "BIO" -> Icon(
                                            Icons.Rounded.Fingerprint,
                                            contentDescription = "Huella",
                                            tint = if (canUseBiometric && !isCreatingPin) tokens.accent else tokens.textSecondary.copy(alpha = 0.3f),
                                            modifier = Modifier.size(28.dp)
                                        )
                                        "DEL" -> Icon(
                                            Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Borrar",
                                            tint = tokens.textSecondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        else -> Text(
                                            text = key,
                                            color = tokens.textPrimary,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Light
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isCreatingPin) {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(onClick = {
                        isCreatingPin = false
                        pinInput = ""
                    }) {
                        Text("Cancelar", color = tokens.textPrimary)
                    }
                }
            }
        } else {
            // Unlocked Vault Contents
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { isCreatingPin = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accent.copy(alpha = 0.2f),
                        contentColor = tokens.accent
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (hasPin) "Cambiar PIN" else "Configurar PIN", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.hiddenApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tu bóveda está vacía.\nMantén pulsada cualquier app en el inicio o en el cajón y elige \"Ocultar en Bóveda\".",
                        color = tokens.textSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.hiddenApps, key = { it.componentKey }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(tokens.cardSurface)
                                .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(16.dp))
                                .clickable { onLaunchApp(app) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconView(app = app, size = 42.dp, shapeStyle = settings.iconShape)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = app.label,
                                color = tokens.textPrimary,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onUnhideApp(app.packageName) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = "Restaurar app",
                                    tint = tokens.accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
