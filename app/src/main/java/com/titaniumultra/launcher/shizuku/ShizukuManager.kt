package com.titaniumultra.launcher.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.titaniumultra.launcher.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TerminalEntry(
    val command: String,
    val output: String,
    val timestamp: String
)

data class ShizukuState(
    val isShizukuInstalled: Boolean = false,
    val isBinderAlive: Boolean = false,
    val hasPermission: Boolean = false,
    val isServiceBound: Boolean = false,
    val privilegedUid: Int = -1,
    val frozenPackages: Set<String> = emptySet(),
    val terminalHistory: List<TerminalEntry> = emptyList(),
    val lastStatusMessage: String = "Esperando conexión con Shizuku"
) {
    val isReady: Boolean get() = isBinderAlive && hasPermission && isServiceBound
    val modeLabel: String
        get() = when {
            !isShizukuInstalled -> "Shizuku no instalado"
            !isBinderAlive -> "Servicio Shizuku detenido"
            !hasPermission -> "Permiso pendiente"
            !isServiceBound -> "Conectando servicio..."
            privilegedUid == 0 -> "ROOT ACTIVO (UID 0)"
            privilegedUid == 2000 -> "ADB SHIZUKU ACTIVO (UID 2000)"
            else -> "SHIZUKU ACTIVO (UID $privilegedUid)"
        }
}

class ShizukuManager(private val context: Context) {

    companion object {
        const val REQUEST_CODE_SHIZUKU = 2501
    }

    private val _state = MutableStateFlow(ShizukuState())
    val state: StateFlow<ShizukuState> = _state.asStateFlow()

    @Volatile
    private var shellService: IApexShellService? = null

    private val userServiceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(context.packageName, ApexShizukuUserService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("apex_shizuku")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            if (binder != null && binder.pingBinder()) {
                val svc = IApexShellService.Stub.asInterface(binder)
                shellService = svc
                val uid = runCatching { svc.uid }.getOrDefault(-1)
                _state.update {
                    it.copy(
                        isServiceBound = true,
                        privilegedUid = uid,
                        lastStatusMessage = "Apex Shizuku conectado (UID $uid)"
                    )
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            shellService = null
            _state.update {
                it.copy(
                    isServiceBound = false,
                    privilegedUid = -1,
                    lastStatusMessage = "Servicio Shizuku desconectado"
                )
            }
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshState()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shellService = null
        _state.update {
            it.copy(
                isBinderAlive = false,
                isServiceBound = false,
                privilegedUid = -1,
                lastStatusMessage = "Shizuku detenido. Ábrelo y activa el servicio."
            )
        }
    }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE_SHIZUKU) {
            val granted = grantResult == PackageManager.PERMISSION_GRANTED
            _state.update {
                it.copy(
                    hasPermission = granted,
                    lastStatusMessage = if (granted) "Permiso Shizuku concedido" else "Permiso Shizuku denegado"
                )
            }
            if (granted) bindUserService()
        }
    }

    fun initialize() {
        runCatching {
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
            Shizuku.addBinderDeadListener(binderDeadListener)
            Shizuku.addRequestPermissionResultListener(permissionListener)
        }
        refreshState()
    }

    fun release() {
        runCatching {
            Shizuku.removeBinderReceivedListener(binderReceivedListener)
            Shizuku.removeBinderDeadListener(binderDeadListener)
            Shizuku.removeRequestPermissionResultListener(permissionListener)
            if (shellService != null) {
                Shizuku.unbindUserService(userServiceArgs, serviceConnection, true)
            }
        }
        shellService = null
    }

    fun refreshState() {
        val installed = runCatching {
            context.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
            true
        }.getOrDefault(false)

        val alive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        val granted = if (alive) {
            runCatching {
                !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            }.getOrDefault(false)
        } else false

        _state.update {
            it.copy(
                isShizukuInstalled = installed,
                isBinderAlive = alive,
                hasPermission = granted,
                lastStatusMessage = when {
                    !installed -> "Instala Shizuku desde Play Store o GitHub para desbloquear Modo Dios"
                    !alive -> "Abre la app Shizuku e inicia el servicio (Depuración inalámbrica)"
                    !granted -> "Toca \"Autorizar Shizuku\" para dar permisos elevados"
                    it.isServiceBound -> "Apex Shizuku listo"
                    else -> "Conectando servicio privilegiado..."
                }
            )
        }

        if (alive && granted && shellService == null) {
            bindUserService()
        }
    }

    fun requestPermission() {
        refreshState()
        val s = _state.value
        if (!s.isBinderAlive) return
        if (s.hasPermission) {
            bindUserService()
            return
        }
        runCatching {
            if (!Shizuku.isPreV11()) {
                Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
            }
        }
    }

    private fun bindUserService() {
        runCatching {
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
        }.onFailure { err ->
            _state.update { it.copy(lastStatusMessage = "Error al vincular Shizuku: ${err.message}") }
        }
    }

    suspend fun exec(command: String, recordInTerminal: Boolean = true): Result<String> = withContext(Dispatchers.IO) {
        val svc = shellService
        if (svc == null) {
            refreshState()
            return@withContext Result.failure(IllegalStateException("Shizuku no está conectado"))
        }
        val result = runCatching { svc.execCommand(command).orEmpty() }
        if (recordInTerminal) {
            val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            val output = result.getOrElse { "ERROR: ${it.message}" }.ifEmpty { "(OK sin salida)" }
            _state.update { st ->
                st.copy(
                    terminalHistory = (st.terminalHistory + TerminalEntry(command, output, time)).takeLast(40),
                    lastStatusMessage = if (result.isSuccess) "Comando ejecutado" else "Error en comando"
                )
            }
        }
        result
    }

    fun clearTerminal() {
        _state.update { it.copy(terminalHistory = emptyList()) }
    }

    suspend fun refreshFrozenPackages() {
        val res = exec("pm list packages -d", recordInTerminal = false)
        res.onSuccess { out ->
            val pkgs = out.lines()
                .map { it.removePrefix("package:").trim() }
                .filter { it.isNotEmpty() }
                .toSet()
            _state.update { it.copy(frozenPackages = pkgs) }
        }
    }

    suspend fun freezeApp(packageName: String): Result<String> {
        val res = exec("pm disable-user --user 0 $packageName")
        if (res.isSuccess) refreshFrozenPackages()
        return res
    }

    suspend fun unfreezeApp(packageName: String): Result<String> {
        val res = exec("pm enable $packageName")
        if (res.isSuccess) refreshFrozenPackages()
        return res
    }

    suspend fun forceStopApp(packageName: String): Result<String> = exec("am force-stop $packageName")

    suspend fun turboRamBoost(): Result<String> = exec("am kill-all && pm trim-caches 512M && echo 'RAM Boost completado'")

    suspend fun setRefreshRate(mode: String): Result<String> {
        val cmd = when (mode) {
            "120hz" -> "settings put system peak_refresh_rate 120.0 && settings put system min_refresh_rate 120.0 && echo '120Hz fijo activado'"
            "60hz" -> "settings put system peak_refresh_rate 60.0 && settings put system min_refresh_rate 60.0 && echo '60Hz ahorro activado'"
            else -> "settings put system peak_refresh_rate 120.0 && settings put system min_refresh_rate 24.0 && echo '120Hz adaptativo activado'"
        }
        return exec(cmd)
    }

    suspend fun setAnimationScale(scale: Float): Result<String> {
        val s = String.format(Locale.US, "%.2f", scale)
        return exec(
            "settings put global window_animation_scale $s && " +
                "settings put global transition_animation_scale $s && " +
                "settings put global animator_duration_scale $s && echo 'Animaciones a ${s}x'"
        )
    }

    suspend fun setDensity(dpi: Int?): Result<String> {
        return if (dpi == null) {
            exec("wm density reset && echo 'DPI restaurado de fábrica'")
        } else {
            exec("wm density $dpi && echo 'DPI ajustado a $dpi'")
        }
    }

    suspend fun captureScreenshot(): Result<String> {
        val name = "TitaniumUltra_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.png"
        return exec("mkdir -p /sdcard/Pictures/TitaniumUltra && screencap -p /sdcard/Pictures/TitaniumUltra/$name && echo 'Guardada en Pictures/TitaniumUltra/$name'")
    }

    suspend fun forceDoze(): Result<String> = exec("dumpsys deviceidle force-idle && echo 'Doze profundo activado'")

    suspend fun lockScreenViaShizuku(): Boolean = exec("input keyevent 223", recordInTerminal = false).isSuccess
    suspend fun expandNotificationsViaShizuku(): Boolean = exec("cmd statusbar expand-notifications", recordInTerminal = false).isSuccess
    suspend fun expandQuickSettingsViaShizuku(): Boolean = exec("cmd statusbar expand-settings", recordInTerminal = false).isSuccess

    /**
     * Locks Titanium Ultra as the permanent Android HOME role holder via Shizuku.
     * When freezeSamsungHome=true, also disables Samsung One UI Home so the system cannot revert.
     */
    suspend fun lockAsDefaultLauncher(freezeSamsungHome: Boolean): Result<String> {
        val pkg = context.packageName
        val baseCmd = "cmd role add-role-holder android.app.role.HOME $pkg && " +
            "cmd package set-home-activity $pkg/.MainActivity"
        val fullCmd = if (freezeSamsungHome) {
            "$baseCmd && pm disable-user --user 0 com.sec.android.app.launcher && echo 'Launcher FIJO + One UI Home congelado'"
        } else {
            "$baseCmd && echo 'Launcher FIJO como principal'"
        }
        val res = exec(fullCmd)
        if (res.isSuccess) refreshFrozenPackages()
        return res
    }

    /**
     * Safely unlocks default launcher lock and re-enables Samsung One UI Home so user can switch anytime.
     */
    suspend fun unlockDefaultLauncher(restoreSamsungNow: Boolean): Result<String> {
        val cmd = if (restoreSamsungNow) {
            "pm enable com.sec.android.app.launcher ; " +
                "cmd role add-role-holder android.app.role.HOME com.sec.android.app.launcher ; " +
                "echo 'Modo fijo desactivado y Samsung One UI restaurado'"
        } else {
            "pm enable com.sec.android.app.launcher ; echo 'Modo fijo desactivado (ya puedes cambiar de launcher)'"
        }
        val res = exec(cmd)
        if (res.isSuccess) refreshFrozenPackages()
        return res
    }
}
