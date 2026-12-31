package com.titaniumultra.launcher.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AccentPreset
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.ui.components.BouncyAppTile
import com.titaniumultra.launcher.ui.components.LiquidGlassCard
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherUiState
import kotlinx.coroutines.launch

@Composable
fun AppDrawerOverlay(
    uiState: LauncherUiState,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onCreateFolder: (String, Long) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onOpenFolder: (String?) -> Unit,
    onOpenVault: () -> Unit,
    onOpenSettings: () -> Unit,
    onScrubTick: () -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val settings = uiState.settings
    val scope = rememberCoroutineScope()
    val gridState = rememberLazyGridState()

    var filterQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(com.titaniumultra.launcher.engine.SmartAppCategory.ALL) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var railHeightPx by remember { mutableStateOf(1) }

    val openedFolder = settings.folders.firstOrNull { it.id == uiState.openedFolderId }

    val displayedApps = remember(uiState.visibleApps, filterQuery, openedFolder, selectedCategory) {
        val base = when {
            openedFolder != null -> uiState.visibleApps.filter { it.packageName in openedFolder.packageNames }
            selectedCategory != com.titaniumultra.launcher.engine.SmartAppCategory.ALL ->
                uiState.visibleApps.filter { com.titaniumultra.launcher.engine.AppCategorizer.categorize(it) == selectedCategory }
            else -> uiState.visibleApps
        }
        val q = filterQuery.trim().lowercase()
        if (q.isEmpty()) base else base.filter { it.label.lowercase().contains(q) }
    }

    val alphabet = remember { ('A'..'Z').toList() }

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.union(WindowInsets.ime).asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.glassSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPadding + 10.dp, bottom = bottomPadding + 10.dp, start = 16.dp, end = 12.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = openedFolder?.name ?: "Cajón Hyperion",
                        color = tokens.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (openedFolder != null) {
                            "${displayedApps.size} apps en carpeta"
                        } else {
                            "${displayedApps.size} apps · ${selectedCategory.displayName} · ${settings.drawerColumns}×"
                        },
                        color = tokens.textSecondary,
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (openedFolder != null) {
                        IconButton(onClick = { onDeleteFolder(openedFolder.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar carpeta", tint = Color(0xFFF43F5E))
                        }
                        IconButton(onClick = { onOpenFolder(null) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Salir de carpeta", tint = tokens.textPrimary)
                        }
                    } else {
                        IconButton(onClick = { showCreateFolderDialog = true }) {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = "Nueva carpeta", tint = tokens.accent)
                        }
                        IconButton(onClick = onOpenVault) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Bóveda Privada", tint = tokens.textSecondary)
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Rounded.Tune, contentDescription = "Personalizar", tint = tokens.textSecondary)
                        }
                        IconButton(onClick = onClose) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary)
                        }
                    }
                }
            }

            // Smart Categories + User Folders filter strip
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(com.titaniumultra.launcher.engine.SmartAppCategory.entries) { cat ->
                    val isSel = openedFolder == null && selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isSel) tokens.accent.copy(alpha = 0.24f) else tokens.cardSurface)
                            .border(if (isSel) 1.dp else 0.75.dp, if (isSel) tokens.accent else tokens.cardBorder, RoundedCornerShape(18.dp))
                            .clickable {
                                onOpenFolder(null)
                                selectedCategory = cat
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(cat.displayName, color = if (isSel) tokens.textPrimary else tokens.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                items(settings.folders, key = { it.id }) { folder ->
                    DrawerFolderChip(
                        label = "${folder.name} (${folder.packageNames.size})",
                        accent = Color(folder.accentHex),
                        selected = openedFolder?.id == folder.id
                    ) { onOpenFolder(folder.id) }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Grid + Kinetic A-Z Scrubber Rail
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (displayedApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (openedFolder != null) {
                                "Carpeta vacía.\nVuelve a \"Todas\", mantén pulsada una app y agrégala a \"${openedFolder.name}\"."
                            } else {
                                "No se encontraron apps para \"$filterQuery\""
                            },
                            color = tokens.textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(settings.drawerColumns.coerceIn(3, 6)),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(displayedApps, key = { it.componentKey }) { app ->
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

                // Right-edge Kinetic A-Z Fast Scrubber Rail
                if (filterQuery.isEmpty() && displayedApps.size > 10) {
                    Column(
                        modifier = Modifier
                            .width(24.dp)
                            .fillMaxHeight()
                            .padding(vertical = 6.dp)
                            .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
                            .pointerInput(displayedApps) {
                                fun jumpToY(y: Float) {
                                    val idx = ((y / railHeightPx) * alphabet.size).toInt().coerceIn(0, alphabet.lastIndex)
                                    val letter = alphabet[idx]
                                    if (activeLetter != letter) {
                                        activeLetter = letter
                                        onScrubTick()
                                        val targetIdx = displayedApps.indexOfFirst {
                                            it.label.trim().uppercase().firstOrNull()?.let { ch -> ch >= letter } == true
                                        }
                                        if (targetIdx >= 0) {
                                            scope.launch { gridState.scrollToItem(targetIdx) }
                                        }
                                    }
                                }
                                detectVerticalDragGestures(
                                    onDragStart = { offset -> jumpToY(offset.y) },
                                    onVerticalDrag = { change, _ -> jumpToY(change.position.y) },
                                    onDragEnd = { activeLetter = null },
                                    onDragCancel = { activeLetter = null }
                                )
                            },
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        alphabet.forEach { ch ->
                            val highlighted = activeLetter == ch
                            Text(
                                text = ch.toString(),
                                color = if (highlighted) tokens.accent else tokens.textSecondary.copy(alpha = 0.65f),
                                fontSize = if (highlighted) 12.sp else 9.sp,
                                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Thumb-Zone Liquid Glass Search Bar
            LiquidGlassCard(
                cornerRadius = 999.dp,
                elevated = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (filterQuery.isEmpty()) {
                            Text(
                                text = if (openedFolder != null) "Buscar en ${openedFolder.name}..." else "Buscar en tu cajón de apps...",
                                color = tokens.textSecondary,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = filterQuery,
                            onValueChange = { filterQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = tokens.textPrimary, fontSize = 15.sp),
                            cursorBrush = SolidColor(tokens.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (filterQuery.isNotEmpty()) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Limpiar",
                            tint = tokens.textSecondary,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { filterQuery = "" }
                        )
                    }
                }
            }
        }

        // Glowing Floating Magnifier Bubble during A-Z Scrubbing
        AnimatedVisibility(
            visible = activeLetter != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            activeLetter?.let { ch ->
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ch.toString(),
                        color = Color.Black,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }

    if (showCreateFolderDialog) {
        CreateFolderDialog(
            onDismiss = { showCreateFolderDialog = false },
            onCreate = { name, colorHex ->
                onCreateFolder(name, colorHex)
                showCreateFolderDialog = false
            }
        )
    }
}

@Composable
private fun DrawerFolderChip(label: String, accent: Color, selected: Boolean, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) accent.copy(alpha = 0.24f) else tokens.cardSurface)
            .border(
                width = if (selected) 1.dp else 0.75.dp,
                color = if (selected) accent else tokens.cardBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, color = if (selected) tokens.textPrimary else tokens.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CreateFolderDialog(onDismiss: () -> Unit, onCreate: (String, Long) -> Unit) {
    var name by remember { mutableStateOf("") }
    var selectedHex by remember { mutableLongStateOf(AccentPreset.ELECTRIC_CYAN.colorHex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva carpeta inteligente") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre (ej. Juegos, Finanzas, IA)") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AccentPreset.entries.forEach { preset ->
                        val isSelected = selectedHex == preset.colorHex
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(preset.colorHex))
                                .border(if (isSelected) 2.5.dp else 0.dp, Color.White, CircleShape)
                                .clickable { selectedHex = preset.colorHex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name, selectedHex) },
                enabled = name.isNotBlank()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
