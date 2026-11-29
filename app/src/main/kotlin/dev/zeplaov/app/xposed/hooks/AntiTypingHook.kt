package dev.zeplaov.app.xposed.hooks

import de.robv.android.xposed.callbacks.XC_LoadPackage
import dev.zeplaov.app.config.ClassMap
import dev.zeplaov.app.config.PrefsManager
import dev.zeplaov.app.xposed.HookModule

/**
 * Suppresses outgoing typing indicators configured in [ClassMap.ClassMapData.antiTyping].
 */
class AntiTypingHook(private val classMap: ClassMap.ClassMapData) : HookModule {

    override val name: String = "AntiTyping"

    override fun install(lpparam: XC_LoadPackage.LoadPackageParam) {
        ProtocolHookHelper.installBlockHooks(
            hookName = name,
            prefKey = PrefsManager.KEY_ANTI_TYPING,
            targets = classMap.antiTyping,
            lpparam = lpparam
        )
    }
}
