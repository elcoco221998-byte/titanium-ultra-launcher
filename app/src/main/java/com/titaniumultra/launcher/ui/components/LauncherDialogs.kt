package com.titaniumultra.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.data.AppFolder
import com.titaniumultra.launcher.data.IconShapeStyle
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens

@Composable
fun AppContextMenuDialog(
    app: AppEntry,
    isFavorite: Boolean,
    isHidden: Boolean,
    folders: List<AppFolder>,
    iconShape: IconShapeStyle,
    onToggleFavorite: () -> Unit,
    onToggleFolder: (String) -> Unit,
    onToggleHidden: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(tokens.glassSurface)
                .border(1.dp, tokens.cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconView(app = app, size = 44.dp, shapeStyle = iconShape)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.label, color = tokens.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(app.packageName, color = tokens.textSecondary, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            ContextActionRow(
                icon = Icons.Rounded.PushPin,
                label = if (isFavorite) "Quitar de favoritas en inicio" else "Fijar en favoritas de inicio",
                tint = tokens.accent,
                onClick = onToggleFavorite
            )

            ContextActionRow(
                icon = Icons.Rounded.Lock,
                label = if (isHidden) "Sacar de Bóveda Privada" else "Ocultar en Bóveda Privada",
                tint = tokens.accent,
                onClick = onToggleHidden
            )

            if (folders.isNotEmpty()) {
                Text(
                    text = "CARPETAS",
                    color = tokens.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                folders.forEach { folder ->
                    val inFolder = app.packageName in folder.packageNames
                    ContextActionRow(
                        icon = Icons.Rounded.Folder,
                        label = if (inFolder) "Quitar de \"${folder.name}\"" else "Agregar a \"${folder.name}\"",
                        tint = Color(folder.accentHex),
                        onClick = {
                            onToggleFolder(folder.id)
                            onDismiss()
                        }
                    )
                }
            }

            ContextActionRow(
                icon = Icons.Rounded.Info,
                label = "Información de la aplicación",
                tint = tokens.textPrimary,
                onClick = onAppInfo
            )

            if (!app.isSystemApp) {
                ContextActionRow(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Desinstalar",
                    tint = Color(0xFFFB7185),
                    onClick = onUninstall
                )
            }
        }
    }
}

@Composable
private fun ContextActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(tokens.cardSurface)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, color = tokens.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun AccessibilityPermissionDialog(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Activa Gestos Pro en tu S25 Ultra") },
        text = {
            Text(
                "Para bloquear la pantalla con doble toque o bajar el panel de notificaciones sin root, activa \"Titanium Ultra Gestos Pro\" en Ajustes → Accesibilidad → Aplicaciones instaladas."
            )
        },
        confirmButton = {
            Button(onClick = onOpenSettings) {
                Text("Ir a Accesibilidad")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Ahora no")
            }
        }
    )
}
