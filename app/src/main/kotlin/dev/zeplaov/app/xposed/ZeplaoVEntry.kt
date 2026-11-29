package dev.zeplaov.app.xposed

import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.callbacks.XC_LoadPackage
import dev.zeplaov.app.config.ClassMap
import dev.zeplaov.app.xposed.hooks.AntiRecallHook
import dev.zeplaov.app.xposed.hooks.AntiSeenHook
import dev.zeplaov.app.xposed.hooks.AntiTypingHook
import dev.zeplaov.app.xposed.hooks.CopyBypassHook
import dev.zeplaov.app.xposed.hooks.GhostModeHook
import dev.zeplaov.app.xposed.hooks.ScreenshotBypassHook

/**
 * Main Xposed/LSPosed entry point for ZeplaoV.
 *
 * Loads the dynamic [ClassMap] from shared preferences once per Zalo launch and installs
 * each [HookModule] independently inside a defensive `runCatching` boundary.
 */
class ZeplaoVEntry : IXposedHookLoadPackage {

    companion object {
        const val TARGET_PACKAGE = "com.zing.zalo"
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != TARGET_PACKAGE) return

        val classMap = ClassMap.loadFromHookPrefs()
        ZeplaoVLog.info(
            "Loaded into ${lpparam.packageName} (process=${lpparam.processName}, " +
                "classMap=${classMap.targetZaloVersion}, targets=${classMap.configuredCount})"
        )

        val hooks: List<HookModule> = listOf(
            // Framework-level hooks (stable across Zalo versions)
            ScreenshotBypassHook(),
            CopyBypassHook(),
            // Version-specific protocol hooks (loaded dynamically from JSON ClassMap)
            AntiSeenHook(classMap),
            AntiRecallHook(classMap),
            GhostModeHook(classMap),
            AntiTypingHook(classMap)
        )

        for (hook in hooks) {
            runCatching {
                hook.install(lpparam)
            }.onFailure { err ->
                ZeplaoVLog.error(hook.name, err)
            }
        }
    }
}
