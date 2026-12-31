package com.titaniumultra.launcher.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.QuickNote
import com.titaniumultra.launcher.data.SketchPoint
import com.titaniumultra.launcher.data.SketchStroke
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherOverlay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class OrbitalAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit
)

/**
 * True Radial Circular Fan S-Pen Air Command Menu that blooms smoothly out from the right edge
 * with spring physics!
 */
@Composable
fun SPenAirCommandOverlay(
    isSPenDetected: Boolean,
    onSelectOverlay: (LauncherOverlay) -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    var bloomed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { bloomed = true }

    val progress by animateFloatAsState(
        targetValue = if (bloomed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.66f,
            stiffness = Spring.StiffnessLow
        ),
        label = "orbitalBloom"
    )

    val actions = remember {
        listOf(
            OrbitalAction(Icons.Rounded.Brush, "S-Pen Studio") { onSelectOverlay(LauncherOverlay.SPenQuickNote) },
            OrbitalAction(Icons.Rounded.AutoAwesome, "Shizuku Pro") { onSelectOverlay(LauncherOverlay.ShizukuCenter) },
            OrbitalAction(Icons.Rounded.Search, "Buscar") { onSelectOverlay(LauncherOverlay.UniversalSearch) },
            OrbitalAction(Icons.Rounded.Lock, "Bóveda") { onSelectOverlay(LauncherOverlay.PrivateVault) },
            OrbitalAction(Icons.Rounded.FlashlightOn, "Linterna") {
                onToggleFlashlight()
                onClose()
            },
            OrbitalAction(Icons.Rounded.CameraAlt, "200MP") {
                onOpenCamera()
                onClose()
            },
            OrbitalAction(Icons.Rounded.Tune, "Studio v3") { onSelectOverlay(LauncherOverlay.Settings) }
        )
    }

    val radiusPx = with(LocalDensity.current) { 154.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f * progress))
            .clickable { onClose() }
    ) {
        // Subtle glowing orbital arc ring
        Canvas(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(340.dp)
                .offset(x = 150.dp)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(tokens.accent.copy(alpha = 0.14f * progress), Color.Transparent)
                ),
                radius = radiusPx * 1.15f * progress
            )
            drawCircle(
                color = tokens.accent.copy(alpha = 0.28f * progress),
                radius = radiusPx * progress,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        // Orbiting Action Bubbles arranged cleanly from 112° to 248° (left semicircle fan)
        val startDeg = 112.0
        val endDeg = 248.0
        actions.forEachIndexed { idx, action ->
            val fraction = idx.toDouble() / (actions.size - 1).coerceAtLeast(1)
            val angleRad = (startDeg + (endDeg - startDeg) * fraction) * (PI / 180.0)
            val dx = (cos(angleRad) * radiusPx * progress).roundToInt()
            val dy = (sin(angleRad) * radiusPx * progress).roundToInt()

            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 26.dp)
                    .offset { IntOffset(dx, dy) }
                    .scale(0.55f + 0.45f * progress)
                    .alpha(progress)
                    .clickable { action.onClick() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = action.label,
                    color = tokens.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(tokens.islandSurface)
                        .border(0.8.dp, tokens.cardBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(tokens.cardSurfaceElevated, tokens.islandSurface))
                        )
                        .border(
                            1.3.dp,
                            Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(action.icon, contentDescription = action.label, tint = tokens.accent, modifier = Modifier.size(22.dp))
                }
            }
        }

        // Center Anchor Close Orb
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary)))
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar Air Command", tint = Color.Black, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isSPenDetected) "S-PEN LIVE" else "AIR ORBIT",
                color = tokens.accent,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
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
    var selectedTab by remember { mutableIntStateOf(0) }
    var newNoteText by remember { mutableStateOf("") }

    val strokes = remember(savedStrokes) { mutableStateListOf<SketchStroke>().apply { addAll(savedStrokes) } }
    val activeStrokePoints = remember { mutableStateListOf<SketchPoint>() }
    var selectedInkColor by remember { mutableLongStateOf(0xFF1E3A8AL) }
    var brushWidth by remember { mutableFloatStateOf(5.5f) }
    var neonGlowEnabled by remember { mutableStateOf(false) }

    val inkPalette = listOf(0xFF0F172AL, 0xFF1D4ED8L, 0xFFDC2626L, 0xFF059669L, 0xFFD97706L, 0xFF7C3AEDL)

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.union(WindowInsets.ime).asPaddingValues().calculateBottomPadding()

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
                Icon(Icons.Rounded.Draw, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Cuaderno S-Pen Lumina",
                        color = tokens.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Papel digital limpio + notas rápidas",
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

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioTabPill("Cuaderno S-Pen", Icons.Rounded.Brush, selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
            StudioTabPill("Notas (${notes.size})", Icons.Rounded.EditNote, selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedTab == 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    inkPalette.forEach { hex ->
                        val selected = selectedInkColor == hex
                        Box(
                            modifier = Modifier
                                .size(26.dp)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { neonGlowEnabled = !neonGlowEnabled }) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = "Resaltador",
                            tint = if (neonGlowEnabled) tokens.accent else tokens.textSecondary
                        )
                    }
                    IconButton(onClick = {
                        if (strokes.isNotEmpty()) {
                            strokes.removeAt(strokes.lastIndex)
                            onSaveStrokes(strokes.toList())
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Deshacer", tint = tokens.textPrimary)
                    }
                    IconButton(onClick = {
                        strokes.clear()
                        onSaveStrokes(emptyList())
                    }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Limpiar", tint = tokens.textSecondary)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Trazo", color = tokens.textSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = brushWidth,
                    onValueChange = { brushWidth = it },
                    valueRange = 3f..16f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFFCFDFE))
                    .border(1.dp, tokens.cardBorder, RoundedCornerShape(24.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(selectedInkColor, brushWidth, neonGlowEnabled) {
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
                                                strokeWidth = brushWidth,
                                                glow = neonGlowEnabled
                                            )
                                        )
                                        onSaveStrokes(strokes.toList())
                                    }
                                    activeStrokePoints.clear()
                                },
                                onDragCancel = { activeStrokePoints.clear() }
                            )
                        }
                ) {
                    fun drawSmoothStroke(points: List<SketchPoint>, color: Color, width: Float, glow: Boolean) {
                        if (points.size < 2) return
                        val path = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                val prev = points[i - 1]
                                val curr = points[i]
                                quadraticTo(
                                    prev.x,
                                    prev.y,
                                    (prev.x + curr.x) / 2f,
                                    (prev.y + curr.y) / 2f
                                )
                            }
                        }
                        if (glow) {
                            drawPath(
                                path = path,
                                color = color.copy(alpha = 0.24f),
                                style = Stroke(width = width * 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    strokes.forEach { stroke ->
                        drawSmoothStroke(stroke.points, Color(stroke.colorArgb), stroke.strokeWidth, stroke.glow)
                    }
                    if (activeStrokePoints.size >= 2) {
                        drawSmoothStroke(activeStrokePoints, Color(selectedInkColor), brushWidth, neonGlowEnabled)
                    }
                }

                if (strokes.isEmpty() && activeStrokePoints.isEmpty()) {
                    Text(
                        text = "Dibuja en neón con tu S-Pen aquí...",
                        color = tokens.textSecondary.copy(alpha = 0.5f),
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                        Text(note.text, color = tokens.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onTogglePinNote(note.id) }, modifier = Modifier.size(34.dp)) {
                            Icon(
                                Icons.Rounded.PushPin,
                                contentDescription = "Fijar",
                                tint = if (note.pinned) tokens.accent else tokens.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar", tint = tokens.textSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(tokens.cardSurface)
                    .border(1.dp, tokens.accent.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (newNoteText.isEmpty()) {
                        Text("Escribe una nota para fijar en el inicio...", color = tokens.textSecondary, fontSize = 14.sp)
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
private fun StudioTabPill(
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
            .background(if (selected) tokens.accent.copy(alpha = 0.22f) else tokens.cardSurface)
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
        Icon(icon, contentDescription = null, tint = if (selected) tokens.accent else tokens.textSecondary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, color = if (selected) tokens.accent else tokens.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
