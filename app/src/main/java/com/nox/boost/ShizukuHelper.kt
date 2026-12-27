package com.nox.boost

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuHelper {
    const val REQ_CODE = 1001

    fun isBinderAlive(): Boolean = Shizuku.pingBinder()

    fun hasPermission(): Boolean {
        if (!isBinderAlive()) return false
        return Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }

    fun requestPermission() {
        if (isBinderAlive() && !hasPermission()) {
            Shizuku.requestPermission(REQ_CODE)
        }
    }

    fun exec(cmd: String): String {
        if (!isBinderAlive() || !hasPermission()) return "no shizuku perm"
        return try {
            val p = Shizuku.newProcess(arrayOf("sh", "-c", cmd), null, null)
            val out = p.inputStream.bufferedReader().readText()
            val err = p.errorStream.bufferedReader().readText()
            p.waitFor()
            (out + err).trim().ifEmpty { "ok" }
        } catch (e: Exception) {
            "err: ${e.message}"
        }
    }
}
