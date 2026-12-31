package com.titaniumultra.launcher.ui.screens

import android.app.WallpaperManager
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.titaniumultra.launcher.system.UltraWallpaperItem
import com.titaniumultra.launcher.system.WallpaperVaultRepository
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens

@Composable
fun WallpaperGalleryOverlay(
    onApplyWallpaper: (UltraWallpaperItem, Int) -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalTitaniumTokens.current
    val categories = remember { listOf("Todos", "Titanio", "Cosmos", "Cyber", "Cristal", "OLED") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    var previewItem by remember { mutableStateOf<UltraWallpaperItem?>(null) }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "Todos") WallpaperVaultRepository.catalog
        else WallpaperVaultRepository.catalog.filter { it.category == selectedCategory }
    }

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
                Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Galería Ultra 4K OLED", color = tokens.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("16 fondos QHD+ (1440×3120) incluidos offline", color = tokens.textSecondary, fontSize = 11.sp)
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = tokens.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                val active = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (active) tokens.accent.copy(alpha = 0.24f) else tokens.cardSurface)
                        .border(if (active) 1.2.dp else 0.75.dp, if (active) tokens.accent else tokens.cardBorder, RoundedCornerShape(16.dp))
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(cat, color = if (active) tokens.textPrimary else tokens.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                WallpaperThumbCard(item = item, onClick = { previewItem = item })
            }
        }
    }

    previewItem?.let { item ->
        WallpaperApplyDialog(
            item = item,
            onApply = { flags ->
                onApplyWallpaper(item, flags)
                previewItem = null
            },
            onDismiss = { previewItem = null }
        )
    }
}

@Composable
private fun WallpaperThumbCard(item: UltraWallpaperItem, onClick: () -> Unit) {
    val context = LocalContext.current
    val tokens = LocalTitaniumTokens.current
    var bitmap by remember(item.id) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(item.id) {
        bitmap = WallpaperVaultRepository.loadThumbnail(context, item)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.54f)
            .clip(RoundedCornerShape(22.dp))
            .background(tokens.cardSurface)
            .border(1.dp, tokens.cardBorder, RoundedCornerShape(22.dp))
            .clickable { onClick() }
    ) {
        bitmap?.let { bmp ->
            Image(
                bitmap = bmp,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.85f))))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(item.category.uppercase(), color = tokens.accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text(item.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("QHD+ 1440×3120", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun WallpaperApplyDialog(
    item: UltraWallpaperItem,
    onApply: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalTitaniumTokens.current
    var bitmap by remember(item.id) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(item.id) {
        bitmap = WallpaperVaultRepository.loadThumbnail(context, item)
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(tokens.glassSurface)
                .border(1.dp, tokens.cardBorder, RoundedCornerShape(28.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black)
            ) {
                bitmap?.let {
                    Image(bitmap = it, contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
            }
            Text(item.title, color = tokens.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Resolución nativa QHD+ 1440×3120 OLED", color = tokens.textSecondary, fontSize = 11.sp)

            Button(
                onClick = { onApply(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK) },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Aplicar en Inicio y Bloqueo", fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onApply(WallpaperManager.FLAG_SYSTEM) },
                    colors = ButtonDefaults.buttonColors(containerColor = tokens.cardSurfaceElevated, contentColor = tokens.textPrimary),
                    modifier = Modifier.weight(1f)
                ) { Text("Solo Inicio", fontSize = 12.sp) }
                Button(
                    onClick = { onApply(WallpaperManager.FLAG_LOCK) },
                    colors = ButtonDefaults.buttonColors(containerColor = tokens.cardSurfaceElevated, contentColor = tokens.textPrimary),
                    modifier = Modifier.weight(1f)
                ) { Text("Solo Bloqueo", fontSize = 12.sp) }
            }
        }
    }
}
