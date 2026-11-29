package dev.zeplaov.app.xposed.hooks

import de.robv.android.xposed.callbacks.XC_LoadPackage
import dev.zeplaov.app.config.ClassMap
import dev.zeplaov.app.config.PrefsManager
import dev.zeplaov.app.xposed.HookModule

/**
 * Suppresses outgoing presence / online status updates configured in [ClassMap.ClassMapData.ghostMode].
 */
class GhostModeHook(private val classMap: ClassMap.ClassMapData) : HookModule {

    override val name: String = "GhostMode"

    override fun install(lpparam: XC_LoadPackage.LoadPackageParam) {
        ProtocolHookHelper.installBlockHooks(
            hookName = name,
            prefKey = PrefsManager.KEY_GHOST_MODE,
            targets = classMap.ghostMode,
            lpparam = lpparam
        )
    }
}
