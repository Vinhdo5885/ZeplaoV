package dev.zeplaov.app.xposed.hooks

import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import dev.zeplaov.app.config.ClassMap
import dev.zeplaov.app.config.PrefsManager
import dev.zeplaov.app.xposed.ZeplaoVLog
import java.lang.reflect.Method

/**
 * Shared helper for installing version-specific blocking hooks declared in [ClassMap].
 * Safely handles primitive return types so short-circuiting never causes unboxing crashes.
 */
internal object ProtocolHookHelper {

    fun installBlockHooks(
        hookName: String,
        prefKey: String,
        targets: List<ClassMap.MethodTarget>,
        lpparam: XC_LoadPackage.LoadPackageParam
    ) {
        val configured = targets.filter { it.isConfigured }
        if (configured.isEmpty()) {
            ZeplaoVLog.info("[$hookName] skipped (no ClassMap targets configured)")
            return
        }

        var installedCount = 0
        for (target in configured) {
            runCatching {
                val clazz = XposedHelpers.findClass(target.className, lpparam.classLoader)
                val hooked = XposedBridge.hookAllMethods(
                    clazz,
                    target.methodName,
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            if (!PrefsManager.isEnabledInHook(prefKey)) return
                            param.result = defaultReturnValue(param.method as? Method)
                        }
                    }
                )
                installedCount += hooked.size
            }.onFailure { err ->
                ZeplaoVLog.error("$hookName:${target.className}#${target.methodName}", err)
            }
        }

        ZeplaoVLog.info("[$hookName] installed ($installedCount method hook(s))")
    }

    private fun defaultReturnValue(method: Method?): Any? {
        val returnType = method?.returnType ?: return null
        return when (returnType) {
            Void.TYPE -> null
            Boolean::class.javaPrimitiveType -> false
            Byte::class.javaPrimitiveType -> 0.toByte()
            Short::class.javaPrimitiveType -> 0.toShort()
            Int::class.javaPrimitiveType -> 0
            Long::class.javaPrimitiveType -> 0L
            Float::class.javaPrimitiveType -> 0f
            Double::class.javaPrimitiveType -> 0.0
            Char::class.javaPrimitiveType -> '\u0000'
            else -> null
        }
    }
}
