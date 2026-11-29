package dev.zeplaov.app.config

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import de.robv.android.xposed.XSharedPreferences
import dev.zeplaov.app.BuildConfig

/**
 * Manages module preferences across two contexts:
 * 1. Inside the ZeplaoV settings UI (writes via MODE_WORLD_READABLE under LSPosed).
 * 2. Inside the hooked Zalo process (reads via XSharedPreferences with live reload).
 */
object PrefsManager {

    const val PREFS_NAME = "zeplaov_prefs"

    const val KEY_SCREENSHOT_BYPASS = "screenshot_bypass"
    const val KEY_COPY_BYPASS = "copy_bypass"
    const val KEY_ANTI_SEEN = "anti_seen"
    const val KEY_ANTI_RECALL = "anti_recall"
    const val KEY_GHOST_MODE = "ghost_mode"
    const val KEY_ANTI_TYPING = "anti_typing"
    const val KEY_CLASS_MAP_JSON = "class_map_json"

    private val xPrefs: XSharedPreferences by lazy {
        XSharedPreferences(BuildConfig.APPLICATION_ID, PREFS_NAME).apply {
            makeWorldReadable()
        }
    }

    /**
     * Opens SharedPreferences from the UI process.
     * Returns Pair(prefs, isLsposedPrefsActive).
     */
    @SuppressLint("WorldReadableFiles")
    @Suppress("DEPRECATION")
    fun openUiPrefs(context: Context): Pair<SharedPreferences, Boolean> {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE)
            prefs to true
        } catch (_: SecurityException) {
            val fallback = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            fallback to false
        }
    }

    /**
     * Reads a boolean toggle from inside the hooked target process.
     */
    fun isEnabledInHook(key: String, defaultValue: Boolean = false): Boolean {
        return try {
            xPrefs.reload()
            xPrefs.getBoolean(key, defaultValue)
        } catch (_: Throwable) {
            defaultValue
        }
    }

    /**
     * Reads the dynamic ClassMap JSON string from inside the hooked target process.
     */
    fun getClassMapJsonInHook(): String {
        return try {
            xPrefs.reload()
            xPrefs.getString(KEY_CLASS_MAP_JSON, "") ?: ""
        } catch (_: Throwable) {
            ""
        }
    }

    fun getClassMapJson(prefs: SharedPreferences): String {
        return prefs.getString(KEY_CLASS_MAP_JSON, "") ?: ""
    }

    fun saveClassMapJson(prefs: SharedPreferences, json: String) {
        prefs.edit().putString(KEY_CLASS_MAP_JSON, json).apply()
    }
}
