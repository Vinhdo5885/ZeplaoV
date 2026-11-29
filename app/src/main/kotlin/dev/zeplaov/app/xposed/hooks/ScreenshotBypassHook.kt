package dev.zeplaov.app.xposed.hooks

import android.view.SurfaceView
import android.view.Window
import android.view.WindowManager
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import dev.zeplaov.app.config.PrefsManager
import dev.zeplaov.app.xposed.HookModule
import dev.zeplaov.app.xposed.ZeplaoVLog

/**
 * Framework-level hook that strips WindowManager.LayoutParams.FLAG_SECURE
 * from Zalo windows and SurfaceViews when enabled.
 */
class ScreenshotBypassHook : HookModule {

    override val name: String = "ScreenshotBypass"

    override fun install(lpparam: XC_LoadPackage.LoadPackageParam) {
        XposedHelpers.findAndHookMethod(
            Window::class.java,
            "setFlags",
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    if (!PrefsManager.isEnabledInHook(PrefsManager.KEY_SCREENSHOT_BYPASS)) return
                    val flags = param.args[0] as Int
                    val mask = param.args[1] as Int
                    param.args[0] = flags and WindowManager.LayoutParams.FLAG_SECURE.inv()
                    param.args[1] = mask and WindowManager.LayoutParams.FLAG_SECURE.inv()
                }
            }
        )

        XposedHelpers.findAndHookMethod(
            Window::class.java,
            "addFlags",
            Int::class.javaPrimitiveType,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    if (!PrefsManager.isEnabledInHook(PrefsManager.KEY_SCREENSHOT_BYPASS)) return
                    val flags = param.args[0] as Int
                    param.args[0] = flags and WindowManager.LayoutParams.FLAG_SECURE.inv()
                }
            }
        )

        XposedHelpers.findAndHookMethod(
            SurfaceView::class.java,
            "setSecure",
            Boolean::class.javaPrimitiveType,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    if (!PrefsManager.isEnabledInHook(PrefsManager.KEY_SCREENSHOT_BYPASS)) return
                    param.args[0] = false
                }
            }
        )

        ZeplaoVLog.info("[$name] installed (framework-level)")
    }
}
