package dev.zeplaov.app.xposed

import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage

/**
 * Contract for an isolated runtime hook installed by [ZeplaoVEntry].
 */
interface HookModule {
    val name: String
    fun install(lpparam: XC_LoadPackage.LoadPackageParam)
}

object ZeplaoVLog {
    private const val TAG = "[ZeplaoV]"

    fun info(message: String) {
        XposedBridge.log("$TAG $message")
    }

    fun error(hookName: String, throwable: Throwable) {
        XposedBridge.log("$TAG [$hookName] failed: ${throwable.message}")
        XposedBridge.log(throwable)
    }
}
