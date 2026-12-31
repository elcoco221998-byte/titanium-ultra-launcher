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
        UltraWallpaperItem("wp_01_quantum_nebula", "Quantum Nebula", "Cosmos", "wallpapers/wp_01_quantum_nebula.png", "wallpapers/thumbs/wp_01_quantum_nebula.jpg"),
        UltraWallpaperItem("wp_02_titanium_silk", "Titanium Silk S25", "Titanio", "wallpapers/wp_02_titanium_silk.png", "wallpapers/thumbs/wp_02_titanium_silk.jpg"),
        UltraWallpaperItem("wp_03_event_horizon", "Event Horizon", "Cosmos", "wallpapers/wp_03_event_horizon.png", "wallpapers/thumbs/wp_03_event_horizon.jpg"),
        UltraWallpaperItem("wp_04_cyber_tokyo", "Cyber Tokyo HUD", "Cyber", "wallpapers/wp_04_cyber_tokyo.png", "wallpapers/thumbs/wp_04_cyber_tokyo.jpg"),
        UltraWallpaperItem("wp_05_prism_caustics", "Liquid Prism", "Cristal", "wallpapers/wp_05_prism_caustics.png", "wallpapers/thumbs/wp_05_prism_caustics.jpg"),
        UltraWallpaperItem("wp_06_desert_gold_s25", "Desert Gold S25", "Titanio", "wallpapers/wp_06_desert_gold_s25.png", "wallpapers/thumbs/wp_06_desert_gold_s25.jpg"),
        UltraWallpaperItem("wp_07_aurora_borealis", "Aurora Borealis", "OLED", "wallpapers/wp_07_aurora_borealis.png", "wallpapers/thumbs/wp_07_aurora_borealis.jpg"),
        UltraWallpaperItem("wp_08_obsidian_halo", "Obsidian Halo", "Titanio", "wallpapers/wp_08_obsidian_halo.png", "wallpapers/thumbs/wp_08_obsidian_halo.jpg"),
        UltraWallpaperItem("wp_09_crimson_void", "Crimson Void", "OLED", "wallpapers/wp_09_crimson_void.png", "wallpapers/thumbs/wp_09_crimson_void.jpg"),
        UltraWallpaperItem("wp_10_liquid_emerald", "Liquid Emerald", "Cristal", "wallpapers/wp_10_liquid_emerald.png", "wallpapers/thumbs/wp_10_liquid_emerald.jpg"),
        UltraWallpaperItem("wp_11_cosmic_eclipse", "Cosmic Eclipse", "Cosmos", "wallpapers/wp_11_cosmic_eclipse.png", "wallpapers/thumbs/wp_11_cosmic_eclipse.jpg"),
        UltraWallpaperItem("wp_12_neon_synthwave", "Neon Synthwave", "Cyber", "wallpapers/wp_12_neon_synthwave.png", "wallpapers/thumbs/wp_12_neon_synthwave.jpg"),
        UltraWallpaperItem("wp_13_sapphire_ice", "Sapphire Ice", "Cristal", "wallpapers/wp_13_sapphire_ice.png", "wallpapers/thumbs/wp_13_sapphire_ice.jpg"),
        UltraWallpaperItem("wp_14_molten_copper", "Molten Copper", "Titanio", "wallpapers/wp_14_molten_copper.png", "wallpapers/thumbs/wp_14_molten_copper.jpg"),
        UltraWallpaperItem("wp_15_ultraviolet_mist", "Ultraviolet Mist", "OLED", "wallpapers/wp_15_ultraviolet_mist.png", "wallpapers/thumbs/wp_15_ultraviolet_mist.jpg"),
        UltraWallpaperItem("wp_16_carbon_titanium", "Carbon Monolith", "Titanio", "wallpapers/wp_16_carbon_titanium.png", "wallpapers/thumbs/wp_16_carbon_titanium.jpg")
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
