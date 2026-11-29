package dev.zeplaov.app.xposed.hooks

import de.robv.android.xposed.callbacks.XC_LoadPackage
import dev.zeplaov.app.config.ClassMap
import dev.zeplaov.app.config.PrefsManager
import dev.zeplaov.app.xposed.HookModule

/**
 * Suppresses outgoing read-receipt (`mark_read`) calls configured in [ClassMap.ClassMapData.antiSeen].
 */
class AntiSeenHook(private val classMap: ClassMap.ClassMapData) : HookModule {

    override val name: String = "AntiSeen"

    override fun install(lpparam: XC_LoadPackage.LoadPackageParam) {
        ProtocolHookHelper.installBlockHooks(
            hookName = name,
            prefKey = PrefsManager.KEY_ANTI_SEEN,
            targets = classMap.antiSeen,
            lpparam = lpparam
        )
    }
}
