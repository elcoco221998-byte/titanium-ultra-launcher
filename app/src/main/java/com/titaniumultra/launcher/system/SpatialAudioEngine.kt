package com.titaniumultra.launcher.system

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

enum class UiSoundEffect(val assetFile: String) {
    TAP("sounds/ui_tap.wav"),
    TICK("sounds/ui_tick.wav"),
    ISLAND_CHIME("sounds/island_chime.wav"),
    ORBITAL_BLOOM("sounds/orbital_bloom.wav"),
    SHIZUKU_BOOST("sounds/shizuku_boost.wav"),
    VAULT_UNLOCK("sounds/vault_unlock.wav"),
    ZEN_GONG("sounds/zen_gong.wav")
}

enum class AmbientTrack(val id: String, val title: String, val subtitle: String, val assetFile: String) {
    RAIN_OLED("rain", "Lluvia OLED", "Lluvia nocturna suave", "audio/rain_oled.wav"),
    SPACE_432("space", "Espacio 432Hz", "Armónicos cósmicos profundos", "audio/space_432hz.wav"),
    FOCUS_ALPHA("alpha", "Binaural Alpha", "Ondas 10Hz de concentración", "audio/focus_alpha.wav"),
    NIGHT_BREEZE("breeze", "Brisa Nocturna", "Ruido marrón relajante", "audio/night_breeze.wav")
}

class SpatialAudioEngine(private val context: Context) {

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val loadedSounds = HashMap<UiSoundEffect, Int>()
    private var mediaPlayer: MediaPlayer? = null
    private var currentTrack: AmbientTrack? = null
    private var ambientVolume: Float = 0.55f

    init {
        UiSoundEffect.entries.forEach { effect ->
            runCatching {
                context.assets.openFd(effect.assetFile).use { afd ->
                    loadedSounds[effect] = soundPool.load(afd, 1)
                }
            }
        }
    }

    fun playSfx(effect: UiSoundEffect, enabled: Boolean, volume: Float = 0.35f) {
        if (!enabled) return
        val id = loadedSounds[effect] ?: return
        runCatching {
            soundPool.play(id, volume, volume, 1, 0, 1.0f)
        }
    }

    fun toggleAmbient(track: AmbientTrack): AmbientTrack? {
        if (currentTrack == track && mediaPlayer?.isPlaying == true) {
            stopAmbient()
            return null
        }
        stopAmbient()
        return runCatching {
            val afd = context.assets.openFd(track.assetFile)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                setVolume(ambientVolume, ambientVolume)
                prepare()
                start()
            }
            mediaPlayer = mp
            currentTrack = track
            track
        }.getOrNull()
    }

    fun setAmbientVolume(volume: Float) {
        ambientVolume = volume.coerceIn(0f, 1f)
        runCatching { mediaPlayer?.setVolume(ambientVolume, ambientVolume) }
    }

    fun stopAmbient() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        currentTrack = null
    }

    fun release() {
        stopAmbient()
        runCatching { soundPool.release() }
    }
}
