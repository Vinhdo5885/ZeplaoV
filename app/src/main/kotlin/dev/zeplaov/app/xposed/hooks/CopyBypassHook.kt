package dev.zeplaov.app.xposed.hooks

import android.view.ActionMode
import android.widget.TextView
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import dev.zeplaov.app.config.PrefsManager
import dev.zeplaov.app.xposed.HookModule
import dev.zeplaov.app.xposed.ZeplaoVLog

/**
 * Framework-level hook that clears restrictive custom selection ActionMode callbacks
 * on TextViews so standard Android copy/select actions remain available.
 */
class CopyBypassHook : HookModule {

    override val name: String = "CopyBypass"

    override fun install(lpparam: XC_LoadPackage.LoadPackageParam) {
        XposedHelpers.findAndHookMethod(
            TextView::class.java,
            "setCustomSelectionActionModeCallback",
            ActionMode.Callback::class.java,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    if (!PrefsManager.isEnabledInHook(PrefsManager.KEY_COPY_BYPASS)) return
                    param.args[0] = null
                }
            }
        )

        XposedHelpers.findAndHookMethod(
            TextView::class.java,
            "setTextIsSelectable",
            Boolean::class.javaPrimitiveType,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    if (!PrefsManager.isEnabledInHook(PrefsManager.KEY_COPY_BYPASS)) return
                    if (param.args[0] == false) {
                        param.args[0] = true
                    }
                }
            }
        )

        ZeplaoVLog.info("[$name] installed (framework-level)")
    }
}
