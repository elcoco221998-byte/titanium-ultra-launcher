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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.ui.components.AppIconView
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens
import com.titaniumultra.launcher.viewmodel.LauncherUiState

@Composable
fun UniversalSearchOverlay(
    uiState: LauncherUiState,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onExecuteCommand: (String) -> Unit,
    onWebSearch: (String, String) -> Unit,
    onCopyFeedback: (String) -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val clipboard = LocalClipboardManager.current
    val focusRequester = remember { FocusRequester() }
    val result = uiState.searchResult

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.union(WindowInsets.ime).asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.glassSurface)
            .padding(top = topPadding + 12.dp, bottom = bottomPadding + 10.dp, start = 18.dp, end = 18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Búsqueda Universal Pro",
                    color = tokens.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Apps · Calculadora · Comandos (>) · Web",
                    color = tokens.textSecondary,
                    fontSize = 12.sp
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Results area (anchored above bottom search bar for one-handed ergonomics)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Live Calculator Card
            if (result.mathResult != null) {
                item(key = "math_result") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(tokens.accent.copy(alpha = 0.16f))
                            .border(1.dp, tokens.accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            .clickable {
                                clipboard.setText(AnnotatedString(result.mathResult))
                                onCopyFeedback("Resultado copiado: ${result.mathResult}")
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = "Calculadora",
                            tint = tokens.accent,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${result.query} =",
                                color = tokens.textSecondary,
                                fontSize = 12.sp
                            )
                            Text(
                                text = result.mathResult,
                                color = tokens.textPrimary,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copiar",
                            tint = tokens.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 1b. Live Unit & Currency Converter Card
            if (result.unitConversion != null) {
                item(key = "unit_conversion") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(tokens.accentSecondary.copy(alpha = 0.18f))
                            .border(1.dp, tokens.accentSecondary.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                            .clickable {
                                clipboard.setText(AnnotatedString(result.unitConversion))
                                onCopyFeedback("Conversión copiada: ${result.unitConversion}")
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = "Conversor",
                            tint = tokens.accentSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "${result.query} =", color = tokens.textSecondary, fontSize = 12.sp)
                            Text(
                                text = result.unitConversion,
                                color = tokens.textPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copiar", tint = tokens.accentSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // 2. Quick Commands
            if (result.matchingCommands.isNotEmpty()) {
                item(key = "commands_header") {
                    Text(
                        text = "COMANDOS RÁPIDOS",
                        color = tokens.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp
                    )
                }
                items(result.matchingCommands, key = { "cmd_${it.id}" }) { cmd ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(tokens.cardSurface)
                            .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(14.dp))
                            .clickable { onExecuteCommand(cmd.id) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = null,
                            tint = tokens.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cmd.title,
                                color = tokens.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = cmd.subtitle,
                                color = tokens.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = cmd.trigger,
                            color = tokens.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 3. Matching Apps
            if (result.matchingApps.isNotEmpty()) {
                item(key = "apps_header") {
                    Text(
                        text = if (result.query.isBlank()) "APPS FRECUENTES" else "APLICACIONES",
                        color = tokens.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp
                    )
                }
                items(result.matchingApps, key = { "app_${it.componentKey}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(tokens.cardSurface)
                            .clickable { onLaunchApp(app) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconView(
                            app = app,
                            size = 40.dp,
                            shapeStyle = uiState.settings.iconShape
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                color = tokens.textPrimary,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = app.packageName,
                                color = tokens.textSecondary.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "•••",
                            color = tokens.textSecondary,
                            modifier = Modifier
                                .clickable { onLongPressApp(app) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 4. Web Search Shortcuts when query is non-empty
            if (result.query.isNotBlank() && !result.query.startsWith(">")) {
                item(key = "web_search") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "BUSCAR EN LA WEB",
                            color = tokens.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                WebChip("Google: \"${result.query}\"") { onWebSearch(result.query, "google") }
                            }
                            item {
                                WebChip("YouTube") { onWebSearch(result.query, "youtube") }
                            }
                            item {
                                WebChip("Play Store") { onWebSearch(result.query, "play") }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom Thumb-Zone Search Input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(27.dp))
                .background(tokens.cardSurface)
                .border(1.dp, tokens.accent.copy(alpha = 0.55f), RoundedCornerShape(27.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = tokens.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (uiState.searchQuery.isEmpty()) {
                    Text(
                        text = "Escribe app, operación (150*1.16) o >comando",
                        color = tokens.textSecondary,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = uiState.searchQuery,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = tokens.textPrimary, fontSize = 15.sp),
                    cursorBrush = SolidColor(tokens.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            val firstApp = result.matchingApps.firstOrNull()
                            val firstCmd = result.matchingCommands.firstOrNull()
                            when {
                                uiState.searchQuery.startsWith(">") && firstCmd != null -> onExecuteCommand(firstCmd.id)
                                firstApp != null -> onLaunchApp(firstApp)
                                uiState.searchQuery.isNotBlank() -> onWebSearch(uiState.searchQuery, "google")
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }
            if (uiState.searchQuery.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Limpiar",
                    tint = tokens.textSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

@Composable
private fun WebChip(label: String, onClick: () -> Unit) {
    val tokens = LocalTitaniumTokens.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(tokens.cardSurface)
            .border(0.75.dp, tokens.cardBorder, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Public,
            contentDescription = null,
            tint = tokens.accent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = tokens.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
