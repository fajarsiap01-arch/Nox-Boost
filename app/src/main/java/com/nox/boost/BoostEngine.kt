package com.nox.boost

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object BoostEngine {
    suspend fun run(gamePkg: String): List<BoostResult> = withContext(Dispatchers.IO) {
        if (!ShizukuHelper.isBinderAlive() || !ShizukuHelper.hasPermission())
            return@withContext listOf(BoostResult("shizuku", "izin belum diberikan"))
        Modules.runAll(gamePkg)
    }

    suspend fun restore(): BoostResult = withContext(Dispatchers.IO) {
        if (!ShizukuHelper.isBinderAlive() || !ShizukuHelper.hasPermission())
            return@withContext BoostResult("shizuku", "izin belum diberikan")
        Modules.restore()
    }
}
