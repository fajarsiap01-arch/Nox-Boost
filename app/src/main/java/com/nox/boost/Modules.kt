package com.nox.boost

data class BoostResult(val module: String, val output: String)

object Modules {
    private val sh = ShizukuHelper

    fun boostProcess(pkg: String): BoostResult {
        val cmd = """
            GAME_PID=${'$'}(pidof $pkg 2>/dev/null | awk '{print ${'$'}1}')
            if [ -n "${'$'}GAME_PID" ]; then
              renice -n -10 -p ${'$'}GAME_PID >/dev/null 2>&1
              echo "pid=${'$'}GAME_PID renice=-10"
            else
              echo "game tidak running: $pkg"
            fi
        """.trimIndent()
        return BoostResult("process", sh.exec(cmd))
    }

    fun trimMemory(): BoostResult {
        val cmd = """
            sync
            echo 3 > /proc/sys/vm/drop_caches 2>/dev/null || echo "skip drop_caches"
            am kill-all 2>/dev/null
            echo "memory trimmed"
        """.trimIndent()
        return BoostResult("memory", sh.exec(cmd))
    }

    fun cpuPerformance(): BoostResult {
        val cmd = """
            for g in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do
              echo performance > ${'$'}g 2>/dev/null
            done
            echo "governor -> performance"
        """.trimIndent()
        return BoostResult("cpu", sh.exec(cmd))
    }

    fun disableBloat(): BoostResult {
        val svcs = listOf(
            "com.samsung.android.bixby.agent",
            "com.samsung.android.game.gametools",
            "com.google.android.apps.maps",
            "com.facebook.katana",
            "com.instagram.android"
        )
        val cmd = svcs.joinToString("\n") { s ->
            "am force-stop $s 2>/dev/null; echo stopped $s"
        }
        return BoostResult("services", sh.exec(cmd))
    }

    fun networkBoost(): BoostResult {
        val cmd = """
            settings put global tcp_default_init_rwnd 60
            settings put global wifi_scan_always_enabled 0
            echo "network tuned"
        """.trimIndent()
        return BoostResult("network", sh.exec(cmd))
    }

    fun visualTrim(): BoostResult {
        val cmd = """
            settings put global window_animation_scale 0.5
            settings put global transition_animation_scale 0.5
            settings put global animator_duration_scale 0.5
            echo "animations 0.5x"
        """.trimIndent()
        return BoostResult("visual", sh.exec(cmd))
    }

    fun cleanTemp(): BoostResult {
        val cmd = """
            rm -rf /data/local/tmp/* 2>/dev/null
            rm -rf /sdcard/Android/data/*/cache/* 2>/dev/null
            echo "temp cleaned"
        """.trimIndent()
        return BoostResult("cleanup", sh.exec(cmd))
    }

    fun restore(): BoostResult {
        val cmd = """
            for g in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do
              echo schedutil > ${'$'}g 2>/dev/null || echo interactive > ${'$'}g 2>/dev/null
            done
            settings put global window_animation_scale 1.0
            settings put global transition_animation_scale 1.0
            settings put global animator_duration_scale 1.0
            echo "restored"
        """.trimIndent()
        return BoostResult("restore", sh.exec(cmd))
    }

    fun runAll(gamePkg: String): List<BoostResult> = listOf(
        boostProcess(gamePkg),
        trimMemory(),
        cpuPerformance(),
        disableBloat(),
        networkBoost(),
        visualTrim(),
        cleanTemp()
    )
}
