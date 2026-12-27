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
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java
            )
            method.isAccessible = true
            val p = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
            val out = p.inputStream.bufferedReader().readText()
            val err = p.errorStream.bufferedReader().readText()
            p.waitFor()
            (out + err).trim().ifEmpty { "ok" }
        } catch (e: Exception) {
            "err: ${e.message}"
        }
    }
}
