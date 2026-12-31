package com.titaniumultra.launcher.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.TrafficStats
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import com.titaniumultra.launcher.data.DeviceTelemetry
import java.io.File
import kotlin.math.abs

class DeviceTelemetryProvider(private val context: Context) {

    private var flashlightOn = false
    private var torchCameraId: String? = null
    private var lastRxBytes: Long = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
    private var lastTxBytes: Long = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
    private var lastTrafficTs: Long = SystemClock.elapsedRealtime()

    fun readTelemetry(): DeviceTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 88

        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) ?: 300
        val tempC = tempTenths / 10f
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 3900) ?: 3900

        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val currentUa = runCatching { bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0 }.getOrDefault(0)
        // Normalize microamps vs milliamps across Samsung kernels
        val currentMa = if (abs(currentUa) > 10_000) currentUa / 1000 else currentUa
        val watts = (abs(currentMa) * (voltageMv / 1000f)) / 1000f

        val chargingLabel = when {
            status == BatteryManager.BATTERY_STATUS_FULL -> "Carga completa"
            isCharging && plugged == BatteryManager.BATTERY_PLUGGED_AC -> "Carga Súper Rápida"
            isCharging && plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Carga Inalámbrica"
            isCharging -> "Cargando USB"
            else -> "En batería"
        }

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024f * 1024f * 1024f)
        val availRamGb = memInfo.availMem / (1024f * 1024f * 1024f)
        val usedRamGb = (totalRamGb - availRamGb).coerceAtLeast(0f)

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorageGb = (stat.blockCountLong * stat.blockSizeLong) / (1024f * 1024f * 1024f)
        val freeStorageGb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024f * 1024f * 1024f)
        val usedStorageGb = (totalStorageGb - freeStorageGb).coerceAtLeast(0f)

        // Live Snapdragon CPU core frequencies
        val (peakGhz, cpuLoad) = readCpuMetrics()

        // Live Network Download / Upload speed (KB/s)
        val now = SystemClock.elapsedRealtime()
        val rxNow = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        val txNow = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
        val elapsedSec = ((now - lastTrafficTs).coerceAtLeast(500L)) / 1000f
        val downKbps = ((rxNow - lastRxBytes).coerceAtLeast(0L) / 1024f) / elapsedSec
        val upKbps = ((txNow - lastTxBytes).coerceAtLeast(0L) / 1024f) / elapsedSec
        lastRxBytes = rxNow
        lastTxBytes = txNow
        lastTrafficTs = now

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val musicActive = runCatching { audioManager?.isMusicActive == true }.getOrDefault(false)

        return DeviceTelemetry(
            batteryPercent = percent,
            isCharging = isCharging,
            chargingLabel = chargingLabel,
            batteryTempC = tempC,
            batteryWatts = watts,
            batteryCurrentMa = currentMa,
            ramUsedGb = usedRamGb,
            ramTotalGb = totalRamGb,
            storageUsedGb = usedStorageGb,
            storageTotalGb = totalStorageGb,
            cpuPeakGhz = peakGhz,
            cpuLoadPercent = cpuLoad,
            netDownKbps = downKbps,
            netUpKbps = upKbps,
            isFlashlightOn = flashlightOn,
            isMusicPlaying = musicActive
        )
    }

    private fun readCpuMetrics(): Pair<Float, Int> {
        var maxKhz = 0L
        var sumRatio = 0f
        var count = 0
        for (core in 0..7) {
            val curFile = File("/sys/devices/system/cpu/cpu$core/cpufreq/scaling_cur_freq")
            val maxFile = File("/sys/devices/system/cpu/cpu$core/cpufreq/cpuinfo_max_freq")
            val cur = runCatching { curFile.readText().trim().toLong() }.getOrNull() ?: continue
            val max = runCatching { maxFile.readText().trim().toLong() }.getOrNull()?.coerceAtLeast(1L) ?: 3_500_000L
            if (cur > maxKhz) maxKhz = cur
            sumRatio += (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
            count++
        }
        return if (count > 0) {
            val peak = (maxKhz / 1_000_000f).coerceIn(0.4f, 4.8f)
            val load = ((sumRatio / count) * 100f).toInt().coerceIn(5, 100)
            peak to load
        } else {
            2.45f to 22
        }
    }

    fun dispatchMediaKey(keyCode: Int) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val now = SystemClock.uptimeMillis()
        runCatching {
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    fun performHaptic(heavy: Boolean = false) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(
                VibrationEffect.createPredefined(
                    if (heavy) VibrationEffect.EFFECT_CLICK else VibrationEffect.EFFECT_TICK
                )
            )
        }
    }

    fun toggleFlashlight(): Boolean {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            if (torchCameraId == null) {
                torchCameraId = cameraManager.cameraIdList.firstOrNull { id ->
                    val chars = cameraManager.getCameraCharacteristics(id)
                    chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                        chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                } ?: cameraManager.cameraIdList.firstOrNull()
            }
            val id = torchCameraId ?: return false
            flashlightOn = !flashlightOn
            cameraManager.setTorchMode(id, flashlightOn)
            flashlightOn
        } catch (_: Exception) {
            flashlightOn = false
            false
        }
    }

    fun openSystemSettings(action: String) {
        val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }

    fun openAccessibilitySettings() = openSystemSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    fun openHomeLauncherSettings() = openSystemSettings(Settings.ACTION_HOME_SETTINGS)

    fun openShizukuApp() {
        val launch = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launch) }
        } else {
            openWebUrl("https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api")
        }
    }

    fun openCamera() {
        runCatching {
            context.startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun openCalendar() {
        val uri = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    fun openClock() {
        runCatching { context.startActivity(Intent("android.intent.action.SHOW_ALARMS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    fun openWebUrl(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}
