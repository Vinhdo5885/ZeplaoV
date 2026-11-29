package dev.zeplaov.app.xposed.hooks

import de.robv.android.xposed.callbacks.XC_LoadPackage
import dev.zeplaov.app.config.ClassMap
import dev.zeplaov.app.config.PrefsManager
import dev.zeplaov.app.xposed.HookModule

/**
 * Blocks incoming message recall (`chat.undo`) handlers configured in [ClassMap.ClassMapData.antiRecall].
 */
class AntiRecallHook(private val classMap: ClassMap.ClassMapData) : HookModule {

    override val name: String = "AntiRecall"

    override fun install(lpparam: XC_LoadPackage.LoadPackageParam) {
        ProtocolHookHelper.installBlockHooks(
            hookName = name,
            prefKey = PrefsManager.KEY_ANTI_RECALL,
            targets = classMap.antiRecall,
            lpparam = lpparam
        )
    }
}
