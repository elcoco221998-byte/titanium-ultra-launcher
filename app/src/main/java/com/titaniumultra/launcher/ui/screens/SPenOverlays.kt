package com.titaniumultra.launcher.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.QuickNote
import com.titaniumultra.launcher.data.SketchPoint
import com.titaniumultra.launcher.data.SketchStroke
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherOverlay

@Composable
fun SPenAirCommandOverlay(
    isSPenDetected: Boolean,
    onSelectOverlay: (LauncherOverlay) -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable { onClose() },
        contentAlignment = Alignment.CenterEnd
    ) {
        Column(
            modifier = Modifier
                .padding(end = 20.dp)
                .width(260.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(tokens.glassSurface)
                .border(1.dp, tokens.accent.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Draw,
                        contentDescription = null,
                        tint = tokens.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Air Command Ultra",
                            color = tokens.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isSPenDetected) "S-Pen conectado" else "Accesos rápidos S25 Ultra",
                            color = tokens.accent,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary)
                }
            }

            AirCommandActionRow(Icons.Rounded.Brush, "Nota y Dibujo S-Pen", "Lienzo táctil + notas rápidas") {
                onSelectOverlay(LauncherOverlay.SPenQuickNote)
            }
            AirCommandActionRow(Icons.Rounded.Search, "Búsqueda Universal", "Apps, calculadora y comandos") {
                onSelectOverlay(LauncherOverlay.UniversalSearch)
            }
            AirCommandActionRow(Icons.Rounded.Calculate, "Calculadora Rápida", "Evalúa expresiones al instante") {
                onSelectOverlay(LauncherOverlay.UniversalSearch)
            }
            AirCommandActionRow(Icons.Rounded.Lock, "Bóveda Privada", "Apps ocultas con huella") {
                onSelectOverlay(LauncherOverlay.PrivateVault)
            }
            AirCommandActionRow(Icons.Rounded.FlashlightOn, "Linterna LED", "Encender / apagar flash") {
                onToggleFlashlight()
                onClose()
            }
            AirCommandActionRow(Icons.Rounded.CameraAlt, "Cámara 200MP", "Abrir cámara inmediatamente") {
                onOpenCamera()
                onClose()
            }
            AirCommandActionRow(Icons.Rounded.Tune, "Personalizar Pro", "Temas, gestos y cuadrícula") {
                onSelectOverlay(LauncherOverlay.Settings)
            }
        }
    }
}

@Composable
private fun AirCommandActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(tokens.cardSurface)
            .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(tokens.accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, color = tokens.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = tokens.textSecondary, fontSize = 10.sp)
        }
    }
}

@Composable
fun SPenQuickNoteOverlay(
    notes: List<QuickNote>,
    savedStrokes: List<SketchStroke>,
    onAddNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onTogglePinNote: (String) -> Unit,
    onSaveStrokes: (List<SketchStroke>) -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = S-Pen Canvas, 1 = Notas de texto
    var newNoteText by remember { mutableStateOf("") }

    val strokes = remember(savedStrokes) { mutableStateListOf<SketchStroke>().apply { addAll(savedStrokes) } }
    val activeStrokePoints = remember { mutableStateListOf<SketchPoint>() }
    var selectedInkColor by remember { mutableLongStateOf(0xFFE6E9F0) }

    val inkPalette = listOf(0xFFE6E9F0L, 0xFF7CC4FAL, 0xFF4ADE80L, 0xFFF5B971L, 0xFFFB7185L)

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
                Icon(Icons.Rounded.Draw, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "S-Pen Studio Rápido",
                        color = tokens.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Dibujo libre OLED y notas fijadas al inicio",
                        color = tokens.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
            IconButton(onClick = {
                onSaveStrokes(strokes.toList())
                onClose()
            }) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Mode switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModeTabPill("Lienzo S-Pen", Icons.Rounded.Brush, selectedTab == 0, Modifier.weight(1f)) {
                selectedTab = 0
            }
            ModeTabPill("Notas (${notes.size})", Icons.Rounded.EditNote, selectedTab == 1, Modifier.weight(1f)) {
                selectedTab = 1
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            // Ink controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    inkPalette.forEach { hex ->
                        val selected = selectedInkColor == hex
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) tokens.accent else tokens.cardBorder,
                                    shape = CircleShape
                                )
                                .clickable { selectedInkColor = hex }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            if (strokes.isNotEmpty()) {
                                strokes.removeAt(strokes.lastIndex)
                                onSaveStrokes(strokes.toList())
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.Undo, contentDescription = "Deshacer", tint = tokens.textPrimary)
                    }
                    IconButton(
                        onClick = {
                            strokes.clear()
                            onSaveStrokes(emptyList())
                        }
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Borrar lienzo", tint = tokens.textSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Freehand S-Pen / Touch Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF07090D))
                    .border(1.dp, tokens.cardBorder, RoundedCornerShape(22.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(selectedInkColor) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    activeStrokePoints.clear()
                                    activeStrokePoints.add(SketchPoint(offset.x, offset.y, 1f))
                                },
                                onDrag = { change, _ ->
                                    val pressure = change.pressure.coerceIn(0.4f, 1.8f)
                                    activeStrokePoints.add(SketchPoint(change.position.x, change.position.y, pressure))
                                    change.consume()
                                },
                                onDragEnd = {
                                    if (activeStrokePoints.size >= 2) {
                                        strokes.add(
                                            SketchStroke(
                                                points = activeStrokePoints.toList(),
                                                colorArgb = selectedInkColor,
                                                strokeWidth = 5.5f
                                            )
                                        )
                                        onSaveStrokes(strokes.toList())
                                    }
                                    activeStrokePoints.clear()
                                },
                                onDragCancel = {
                                    activeStrokePoints.clear()
                                }
                            )
                        }
                ) {
                    fun drawSmoothStroke(points: List<SketchPoint>, color: Color, width: Float) {
                        if (points.size < 2) return
                        val path = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                val prev = points[i - 1]
                                val curr = points[i]
                                quadraticBezierTo(
                                    prev.x,
                                    prev.y,
                                    (prev.x + curr.x) / 2f,
                                    (prev.y + curr.y) / 2f
                                )
                            }
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    strokes.forEach { stroke ->
                        drawSmoothStroke(stroke.points, Color(stroke.colorArgb), stroke.strokeWidth)
                    }
                    if (activeStrokePoints.size >= 2) {
                        drawSmoothStroke(activeStrokePoints, Color(selectedInkColor), 5.5f)
                    }
                }

                if (strokes.isEmpty() && activeStrokePoints.isEmpty()) {
                    Text(
                        text = "Escribe o dibuja con tu S-Pen aquí...",
                        color = tokens.textSecondary.copy(alpha = 0.5f),
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        } else {
            // Quick text notes list + bottom composer
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (notes.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Agrega una nota rápida y fíjala en tu pantalla de inicio.",
                                color = tokens.textSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
                items(notes, key = { it.id }) { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(tokens.cardSurface)
                            .border(
                                width = if (note.pinned) 1.dp else 0.75.dp,
                                color = if (note.pinned) tokens.accent else tokens.cardBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = note.text,
                            color = tokens.textPrimary,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onTogglePinNote(note.id) }, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Fijar en inicio",
                                tint = if (note.pinned) tokens.accent else tokens.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Eliminar",
                                tint = tokens.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(tokens.cardSurface)
                    .border(1.dp, tokens.accent.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (newNoteText.isEmpty()) {
                        Text("Nueva nota rápida...", color = tokens.textSecondary, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = newNoteText,
                        onValueChange = { newNoteText = it },
                        textStyle = TextStyle(color = tokens.textPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(tokens.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                IconButton(
                    onClick = {
                        if (newNoteText.isNotBlank()) {
                            onAddNote(newNoteText)
                            newNoteText = ""
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(tokens.accent)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Guardar nota", tint = Color.Black)
                }
            }
        }
    }
}

@Composable
private fun ModeTabPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) tokens.accent.copy(alpha = 0.2f) else tokens.cardSurface)
            .border(
                width = if (selected) 1.dp else 0.75.dp,
                color = if (selected) tokens.accent else tokens.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) tokens.accent else tokens.textSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (selected) tokens.accent else tokens.textSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
