package com.titaniumultra.launcher.shizuku

import android.os.Process
import androidx.annotation.Keep
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * Runs inside Shizuku's privileged process (UID 2000 ADB or UID 0 Root) via Shizuku.bindUserService.
 * Executes user-initiated system tweaks (refresh rate, animation scale, app freezer, RAM boost, terminal).
 */
@Keep
class ApexShizukuUserService : IApexShellService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun getUid(): Int = Process.myUid()

    override fun execCommand(command: String?): String {
        val cmd = command?.trim().orEmpty()
        if (cmd.isEmpty()) return ""
        return try {
            val process = ProcessBuilder("sh", "-c", cmd)
                .redirectErrorStream(true)
                .start()
            val output = StringBuilder()
            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                var line: String?
                var lines = 0
                while (reader.readLine().also { line = it } != null && lines < 300) {
                    output.append(line).append('\n')
                    lines++
                }
            }
            process.waitFor(8, TimeUnit.SECONDS)
            output.toString().trim()
        } catch (e: Exception) {
            "ERROR: ${e.message}"
        }
    }
}
