package com.titaniumultra.launcher.system

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class UltraWallpaperItem(
    val id: String,
    val title: String,
    val category: String,
    val fullAssetPath: String,
    val thumbAssetPath: String
)

object WallpaperVaultRepository {

    val catalog: List<UltraWallpaperItem> = listOf(
        UltraWallpaperItem("wp_01_quantum_nebula", "Perla Cielo", "Claros", "wallpapers/wp_01_quantum_nebula.png", "wallpapers/thumbs/wp_01_quantum_nebula.jpg"),
        UltraWallpaperItem("wp_02_titanium_silk", "Seda Blanca S25", "Claros", "wallpapers/wp_02_titanium_silk.png", "wallpapers/thumbs/wp_02_titanium_silk.jpg"),
        UltraWallpaperItem("wp_03_event_horizon", "Amanecer Coral", "Solar", "wallpapers/wp_03_event_horizon.png", "wallpapers/thumbs/wp_03_event_horizon.jpg"),
        UltraWallpaperItem("wp_04_cyber_tokyo", "Brisa Menta", "Pastel", "wallpapers/wp_04_cyber_tokyo.png", "wallpapers/thumbs/wp_04_cyber_tokyo.jpg"),
        UltraWallpaperItem("wp_05_prism_caustics", "Prisma Lavanda", "Pastel", "wallpapers/wp_05_prism_caustics.png", "wallpapers/thumbs/wp_05_prism_caustics.jpg"),
        UltraWallpaperItem("wp_06_desert_gold_s25", "Arena Solar S25", "Solar", "wallpapers/wp_06_desert_gold_s25.png", "wallpapers/thumbs/wp_06_desert_gold_s25.jpg"),
        UltraWallpaperItem("wp_07_aurora_borealis", "Aurora Clara", "Claros", "wallpapers/wp_07_aurora_borealis.png", "wallpapers/thumbs/wp_07_aurora_borealis.jpg"),
        UltraWallpaperItem("wp_08_obsidian_halo", "Nube Nacarada", "Claros", "wallpapers/wp_08_obsidian_halo.png", "wallpapers/thumbs/wp_08_obsidian_halo.jpg"),
        UltraWallpaperItem("wp_09_crimson_void", "Rosa Cuarzo", "Pastel", "wallpapers/wp_09_crimson_void.png", "wallpapers/thumbs/wp_09_crimson_void.jpg"),
        UltraWallpaperItem("wp_10_liquid_emerald", "Agua Esmeralda", "Pastel", "wallpapers/wp_10_liquid_emerald.png", "wallpapers/thumbs/wp_10_liquid_emerald.jpg"),
        UltraWallpaperItem("wp_11_cosmic_eclipse", "Zafiro Suave", "Claros", "wallpapers/wp_11_cosmic_eclipse.png", "wallpapers/thumbs/wp_11_cosmic_eclipse.jpg"),
        UltraWallpaperItem("wp_12_neon_synthwave", "Atardecer Pastel", "Solar", "wallpapers/wp_12_neon_synthwave.png", "wallpapers/thumbs/wp_12_neon_synthwave.jpg"),
        UltraWallpaperItem("wp_13_sapphire_ice", "Hielo Zafiro", "Cristal", "wallpapers/wp_13_sapphire_ice.png", "wallpapers/thumbs/wp_13_sapphire_ice.jpg"),
        UltraWallpaperItem("wp_14_molten_copper", "Cobre Dorado", "Solar", "wallpapers/wp_14_molten_copper.png", "wallpapers/thumbs/wp_14_molten_copper.jpg"),
        UltraWallpaperItem("wp_15_ultraviolet_mist", "Niebla Violeta", "Cristal", "wallpapers/wp_15_ultraviolet_mist.png", "wallpapers/thumbs/wp_15_ultraviolet_mist.jpg"),
        UltraWallpaperItem("wp_16_carbon_titanium", "Titanio Cristal", "Cristal", "wallpapers/wp_16_carbon_titanium.png", "wallpapers/thumbs/wp_16_carbon_titanium.jpg")
    )

    private val thumbCache = HashMap<String, ImageBitmap>()

    suspend fun loadThumbnail(context: Context, item: UltraWallpaperItem): ImageBitmap? = withContext(Dispatchers.IO) {
        thumbCache[item.id]?.let { return@withContext it }
        runCatching {
            context.assets.open(item.thumbAssetPath).use { input ->
                BitmapFactory.decodeStream(input)?.asImageBitmap()?.also { bmp ->
                    thumbCache[item.id] = bmp
                }
            }
        }.getOrNull()
    }

    suspend fun applyWallpaper(
        context: Context,
        item: UltraWallpaperItem,
        whichFlags: Int = WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val wm = WallpaperManager.getInstance(context)
            context.assets.open(item.fullAssetPath).use { stream ->
                wm.setStream(stream, null, true, whichFlags)
            }
            Unit
        }
    }
}
