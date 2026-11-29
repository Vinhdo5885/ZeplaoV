package dev.zeplaov.app.config

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Centralized mapping of obfuscated Zalo classes and methods for version-specific hooks.
 *
 * Supports dynamic JSON configuration stored in [PrefsManager] so users can import, export,
 * or edit class mappings directly in the app without rebuilding the APK.
 */
object ClassMap {

    data class MethodTarget(
        val className: String,
        val methodName: String,
        val description: String = ""
    ) {
        val isConfigured: Boolean
            get() = className.isNotBlank() && methodName.isNotBlank()
    }

    data class ClassMapData(
        val targetZaloVersion: String = "unconfigured",
        val antiSeen: List<MethodTarget> = emptyList(),
        val antiRecall: List<MethodTarget> = emptyList(),
        val ghostMode: List<MethodTarget> = emptyList(),
        val antiTyping: List<MethodTarget> = emptyList()
    ) {
        val configuredCount: Int
            get() = (antiSeen + antiRecall + ghostMode + antiTyping).count { it.isConfigured }

        val hasAnyTargets: Boolean
            get() = configuredCount > 0
    }

    /**
     * Default compiled-in fallback (empty by default).
     */
    val defaultData = ClassMapData()

    /**
     * Loads the active ClassMap inside the hooked Zalo process.
     */
    fun loadFromHookPrefs(): ClassMapData {
        val raw = PrefsManager.getClassMapJsonInHook()
        if (raw.isBlank()) return defaultData
        return parseJson(raw).getOrDefault(defaultData)
    }

    /**
     * Loads the active ClassMap inside the Settings UI process.
     */
    fun loadFromUiPrefs(prefs: SharedPreferences): ClassMapData {
        val raw = PrefsManager.getClassMapJson(prefs)
        if (raw.isBlank()) return defaultData
        return parseJson(raw).getOrDefault(defaultData)
    }

    /**
     * Parses and validates a ClassMap JSON string.
     */
    fun parseJson(raw: String): Result<ClassMapData> = runCatching {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return@runCatching defaultData

        val root = JSONObject(trimmed)
        val version = root.optString("targetZaloVersion", "custom").ifBlank { "custom" }

        ClassMapData(
            targetZaloVersion = version,
            antiSeen = parseTargetArray(root.optJSONArray("antiSeen")),
            antiRecall = parseTargetArray(root.optJSONArray("antiRecall")),
            ghostMode = parseTargetArray(root.optJSONArray("ghostMode")),
            antiTyping = parseTargetArray(root.optJSONArray("antiTyping"))
        )
    }

    /**
     * Serializes a [ClassMapData] instance into pretty-printed JSON.
     */
    fun toJson(data: ClassMapData): String {
        val root = JSONObject().apply {
            put("targetZaloVersion", data.targetZaloVersion)
            put("antiSeen", serializeTargetArray(data.antiSeen))
            put("antiRecall", serializeTargetArray(data.antiRecall))
            put("ghostMode", serializeTargetArray(data.ghostMode))
            put("antiTyping", serializeTargetArray(data.antiTyping))
        }
        return root.toString(2)
    }

    /**
     * Returns an editable JSON template for users starting a new Zalo version mapping.
     */
    fun sampleTemplateJson(): String {
        val sample = ClassMapData(
            targetZaloVersion = "26.09.01",
            antiSeen = listOf(
                MethodTarget(
                    className = "",
                    methodName = "",
                    description = "mark_read dispatcher"
                )
            ),
            antiRecall = listOf(
                MethodTarget(
                    className = "",
                    methodName = "",
                    description = "chat.undo handler"
                )
            ),
            ghostMode = listOf(
                MethodTarget(
                    className = "",
                    methodName = "",
                    description = "presence / isOnline update"
                )
            ),
            antiTyping = listOf(
                MethodTarget(
                    className = "",
                    methodName = "",
                    description = "typing indicator"
                )
            )
        )
        return toJson(sample)
    }

    private fun parseTargetArray(array: JSONArray?): List<MethodTarget> {
        if (array == null) return emptyList()
        val result = mutableListOf<MethodTarget>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            result.add(
                MethodTarget(
                    className = obj.optString("className", "").trim(),
                    methodName = obj.optString("methodName", "").trim(),
                    description = obj.optString("description", "").trim()
                )
            )
        }
        return result
    }

    private fun serializeTargetArray(targets: List<MethodTarget>): JSONArray {
        val array = JSONArray()
        for (target in targets) {
            val obj = JSONObject().apply {
                put("className", target.className)
                put("methodName", target.methodName)
                if (target.description.isNotBlank()) {
                    put("description", target.description)
                }
            }
            array.put(obj)
        }
        return array
    }
}
