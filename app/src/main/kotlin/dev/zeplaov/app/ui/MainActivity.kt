package dev.zeplaov.app.ui

import android.content.SharedPreferences
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import dev.zeplaov.app.BuildConfig
import dev.zeplaov.app.R
import dev.zeplaov.app.config.ClassMap
import dev.zeplaov.app.config.PrefsManager

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    private val importJsonLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            importClassMapFromUri(uri)
        }
    }

    private val exportJsonLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            exportClassMapToUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val (openedPrefs, isLsposedActive) = PrefsManager.openUiPrefs(this)
        prefs = openedPrefs

        bindStatusBanner(isLsposedActive)
        refreshClassMapStatus()

        bindToggle(R.id.switch_screenshot_bypass, PrefsManager.KEY_SCREENSHOT_BYPASS)
        bindToggle(R.id.switch_copy_bypass, PrefsManager.KEY_COPY_BYPASS)
        bindToggle(R.id.switch_anti_seen, PrefsManager.KEY_ANTI_SEEN)
        bindToggle(R.id.switch_anti_recall, PrefsManager.KEY_ANTI_RECALL)
        bindToggle(R.id.switch_ghost_mode, PrefsManager.KEY_GHOST_MODE)
        bindToggle(R.id.switch_anti_typing, PrefsManager.KEY_ANTI_TYPING)

        findViewById<MaterialButton>(R.id.btn_edit_classmap).setOnClickListener {
            showClassMapEditorDialog()
        }
        findViewById<MaterialButton>(R.id.btn_import_classmap).setOnClickListener {
            importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
        }
        findViewById<MaterialButton>(R.id.btn_export_classmap).setOnClickListener {
            exportJsonLauncher.launch("zeplaov-classmap.json")
        }
        findViewById<MaterialButton>(R.id.btn_clear_classmap).setOnClickListener {
            PrefsManager.saveClassMapJson(prefs, "")
            refreshClassMapStatus()
            toast(getString(R.string.classmap_cleared))
        }

        findViewById<TextView>(R.id.tv_version).text =
            getString(R.string.version_format, BuildConfig.VERSION_NAME)
    }

    private fun bindStatusBanner(isLsposedActive: Boolean) {
        val card = findViewById<MaterialCardView>(R.id.card_status)
        val title = findViewById<TextView>(R.id.tv_status_title)
        val subtitle = findViewById<TextView>(R.id.tv_status_subtitle)

        if (isLsposedActive) {
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.status_active_bg))
            title.text = getString(R.string.status_active_title)
            subtitle.text = getString(R.string.status_active_subtitle)
        } else {
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.status_inactive_bg))
            title.text = getString(R.string.status_inactive_title)
            subtitle.text = getString(R.string.status_inactive_subtitle)
        }
    }

    private fun refreshClassMapStatus() {
        val tvClassMap = findViewById<TextView>(R.id.tv_classmap_status)
        val data = ClassMap.loadFromUiPrefs(prefs)
        tvClassMap.text = if (data.hasAnyTargets) {
            getString(
                R.string.classmap_configured,
                data.configuredCount,
                data.targetZaloVersion
            )
        } else {
            getString(R.string.classmap_unconfigured)
        }
    }

    private fun showClassMapEditorDialog() {
        val currentRaw = PrefsManager.getClassMapJson(prefs)
            .ifBlank { ClassMap.sampleTemplateJson() }

        val density = resources.displayMetrics.density
        val pad = (16 * density).toInt()

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, 0)
        }

        val input = EditText(this).apply {
            setText(currentRaw)
            typeface = Typeface.MONOSPACE
            textSize = 12f
            minLines = 12
            maxLines = 20
            isHorizontalScrollBarEnabled = true
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        }

        val errorView = TextView(this).apply {
            setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.holo_red_dark))
            textSize = 12f
            setPadding(0, (8 * density).toInt(), 0, 0)
        }

        container.addView(input)
        container.addView(errorView)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_classmap_title)
            .setView(container)
            .setPositiveButton(R.string.action_save, null)
            .setNeutralButton(R.string.action_load_template, null)
            .setNegativeButton(R.string.action_cancel, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val raw = input.text.toString()
                val parsed = ClassMap.parseJson(raw)
                parsed.onSuccess { data ->
                    val normalized = if (raw.isBlank()) "" else ClassMap.toJson(data)
                    PrefsManager.saveClassMapJson(prefs, normalized)
                    refreshClassMapStatus()
                    toast(getString(R.string.classmap_saved_restart_hint))
                    dialog.dismiss()
                }.onFailure { err ->
                    errorView.text = getString(
                        R.string.classmap_invalid_json,
                        err.message ?: "Syntax error"
                    )
                }
            }

            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                input.setText(ClassMap.sampleTemplateJson())
                errorView.text = ""
            }
        }

        dialog.show()
    }

    private fun importClassMapFromUri(uri: Uri) {
        runCatching {
            val raw = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Cannot open input stream")
            val parsed = ClassMap.parseJson(raw).getOrThrow()
            PrefsManager.saveClassMapJson(prefs, ClassMap.toJson(parsed))
            refreshClassMapStatus()
            toast(
                getString(
                    R.string.classmap_import_success,
                    parsed.configuredCount,
                    parsed.targetZaloVersion
                )
            )
        }.onFailure { err ->
            toast(getString(R.string.classmap_invalid_json, err.message ?: "Unknown error"))
        }
    }

    private fun exportClassMapToUri(uri: Uri) {
        runCatching {
            val content = PrefsManager.getClassMapJson(prefs)
                .ifBlank { ClassMap.sampleTemplateJson() }
            contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(content) }
                ?: error("Cannot open output stream")
            toast(getString(R.string.classmap_export_success))
        }.onFailure { err ->
            toast(getString(R.string.classmap_export_failed, err.message ?: "Unknown error"))
        }
    }

    private fun bindToggle(viewId: Int, prefKey: String) {
        val toggle = findViewById<MaterialSwitch>(viewId)
        toggle.isChecked = prefs.getBoolean(prefKey, false)
        toggle.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(prefKey, isChecked).apply()
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
