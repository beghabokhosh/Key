package com.beghabokhosh.keyphone.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import com.beghabokhosh.keyphone.PhonePrefs
import com.beghabokhosh.keyphone.R
import com.beghabokhosh.keyphone.engine.FontStyles
import java.io.File

/**
 * Settings — mirrors the reference APKs' settings areas:
 *  - Hacker's Keyboard: input languages, view (appearance), feedback, actions
 *  - FontsType: keyboard layout, fancy font, custom background photo
 * Built with framework widgets only (no extra dependencies).
 */
class SettingsActivity : Activity() {

    private val PICK_IMAGE = 4101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PhonePrefs.get(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
            setBackgroundColor(Color.rgb(0x0B, 0x0B, 0x0E))
        }

        root.addView(header(getString(R.string.settings_title)))

        /* --- Languages (InputLanguageSelection) --- */
        root.addView(section(getString(R.string.section_languages)))
        val langGroup = RadioGroup(this)
        val langPref = prefs.getString(PhonePrefs.LANG, "en") ?: "en"
        langGroup.addView(radio(getString(R.string.opt_en), langPref == "en"))
        langGroup.addView(radio(getString(R.string.opt_fa), langPref == "fa"))
        langGroup.setOnCheckedChangeListener { _, checkedId ->
            prefs.edit().putString(PhonePrefs.LANG, if (checkedId == langGroup.getChildAt(1).id) "fa" else "en").apply()
        }
        root.addView(langGroup)

        /* --- Layout (KeyboardLayoutSettingActivity) --- */
        root.addView(section(getString(R.string.section_layout)))
        root.addView(label(getString(R.string.label_orientation)))
        val orientGroup = RadioGroup(this)
        val orientPref = prefs.getString(PhonePrefs.ORIENTATION, "auto") ?: "auto"
        orientGroup.addView(radio(getString(R.string.opt_auto), orientPref == "auto"))
        orientGroup.addView(radio(getString(R.string.opt_portrait), orientPref == "portrait"))
        orientGroup.addView(radio(getString(R.string.opt_landscape), orientPref == "landscape"))
        orientGroup.setOnCheckedChangeListener { _, checkedId ->
            val v = when (checkedId) {
                orientGroup.getChildAt(1).id -> "portrait"
                orientGroup.getChildAt(2).id -> "landscape"
                else -> "auto"
            }
            prefs.edit().putString(PhonePrefs.ORIENTATION, v).apply()
        }
        root.addView(orientGroup)

        /* --- Feedback (PrefScreenFeedback) --- */
        root.addView(section(getString(R.string.section_feedback)))
        val soundSwitch = Switch(this).apply {
            text = getString(R.string.label_sound)
            setTextColor(Color.rgb(0xE6, 0xE6, 0xE6))
            isChecked = prefs.getBoolean(PhonePrefs.SOUND_ON, true)
            setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean(PhonePrefs.SOUND_ON, v).apply() }
        }
        root.addView(soundSwitch)
        val volLabel = label("")
        val vol = seekBar(
            prefs.getInt(PhonePrefs.SOUND_VOL, 80), 0, 100,
        ) { progress, _ ->
            prefs.edit().putInt(PhonePrefs.SOUND_VOL, progress).apply()
            volLabel.text = getString(R.string.label_volume) + " " + getString(R.string.value_percent, progress)
        }
        volLabel.text = getString(R.string.label_volume) + " " + getString(R.string.value_percent, prefs.getInt(PhonePrefs.SOUND_VOL, 80))
        root.addView(volLabel)
        root.addView(vol)

        val vibSwitch = Switch(this).apply {
            text = getString(R.string.label_vibrate)
            setTextColor(Color.rgb(0xE6, 0xE6, 0xE6))
            isChecked = prefs.getBoolean(PhonePrefs.VIBRATE_ON, true)
            setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean(PhonePrefs.VIBRATE_ON, v).apply() }
        }
        root.addView(vibSwitch)
        val vibLabel = label("")
        val vib = seekBar(
            prefs.getInt(PhonePrefs.VIBRATE_MS, 8), 5, 40,
        ) { progress, _ ->
            prefs.edit().putInt(PhonePrefs.VIBRATE_MS, progress).apply()
            vibLabel.text = getString(R.string.label_vibrate_ms) + " " + getString(R.string.value_ms, progress)
        }
        vibLabel.text = getString(R.string.label_vibrate_ms) + " " + getString(R.string.value_ms, prefs.getInt(PhonePrefs.VIBRATE_MS, 8))
        root.addView(vibLabel)
        root.addView(vib)

        /* --- Appearance (PrefScreenView + PhotoCrop background) --- */
        root.addView(section(getString(R.string.section_appearance)))
        val scaleLabel = label("")
        val scale = seekBar(
            prefs.getInt(PhonePrefs.KEY_SCALE, 100), 85, 115,
        ) { progress, _ ->
            prefs.edit().putInt(PhonePrefs.KEY_SCALE, progress).apply()
            scaleLabel.text = getString(R.string.label_key_scale) + " " + getString(R.string.value_percent, progress)
        }
        scaleLabel.text = getString(R.string.label_key_scale) + " " + getString(R.string.value_percent, prefs.getInt(PhonePrefs.KEY_SCALE, 100))
        root.addView(scaleLabel)
        root.addView(scale)

        root.addView(label(getString(R.string.label_bg)))
        val bgRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val pickBtn = Button(this).apply {
            text = getString(R.string.bg_pick)
            setOnClickListener {
                val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
                startActivityForResult(intent, PICK_IMAGE)
            }
        }
        val clearBgBtn = Button(this).apply {
            text = getString(R.string.bg_none)
            setOnClickListener {
                prefs.edit().putString(PhonePrefs.BG_PATH, "").apply()
                Toast.makeText(this@SettingsActivity, R.string.bg_none, Toast.LENGTH_SHORT).show()
            }
        }
        bgRow.addView(pickBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bgRow.addView(clearBgBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(bgRow)

        /* --- Fonts (FontsType) --- */
        root.addView(section(getString(R.string.section_fonts)))
        val fontGroup = RadioGroup(this)
        val fontNames = arrayOf(
            R.string.font_normal, R.string.font_bold, R.string.font_italic, R.string.font_bold_italic,
            R.string.font_mono, R.string.font_double, R.string.font_script, R.string.font_fraktur,
            R.string.font_fullwidth, R.string.font_smallcaps, R.string.font_upside, R.string.font_circled,
        )
        val fontPref = prefs.getInt(PhonePrefs.FONT, FontStyles.NORMAL)
        fontNames.forEachIndexed { i, res ->
            fontGroup.addView(radio(getString(res), i == fontPref))
        }
        fontGroup.setOnCheckedChangeListener { _, checkedId ->
            for (i in 0 until fontGroup.childCount) {
                if (fontGroup.getChildAt(i).id == checkedId) {
                    prefs.edit().putInt(PhonePrefs.FONT, i).apply()
                    return@setOnCheckedChangeListener
                }
            }
        }
        root.addView(fontGroup)

        val back = Button(this).apply {
            text = getString(R.string.settings_done)
            setOnClickListener { finish() }
        }
        root.addView(back, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(20)
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PICK_IMAGE || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            val dest = File(filesDir, "kb_background.jpg")
            contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            PhonePrefs.get(this).edit().putString(PhonePrefs.BG_PATH, dest.absolutePath).apply()
            Toast.makeText(this, R.string.bg_pick, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, R.string.bg_none, Toast.LENGTH_SHORT).show()
        }
    }

    private fun header(text: String) = TextView(this).apply {
        this.text = text
        textSize = 20f
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, 0, 0, dp(8))
    }

    private fun section(text: String) = TextView(this).apply {
        this.text = text
        textSize = 14f
        setTextColor(Color.rgb(0x34, 0xD3, 0x99))
        setPadding(0, dp(16), 0, dp(4))
    }

    private fun label(text: String) = TextView(this).apply {
        this.text = text
        textSize = 14f
        setTextColor(Color.rgb(0xCC, 0xCC, 0xCC))
        setPadding(0, dp(6), 0, dp(2))
    }

    private fun radio(text: String, checked: Boolean) = RadioButton(this).apply {
        this.text = text
        id = View.generateViewId() // RadioGroup needs distinct ids to report selection
        isChecked = checked
        setTextColor(Color.rgb(0xE6, 0xE6, 0xE6))
        setPadding(dp(4), dp(2), dp(4), dp(2))
    }

    private fun seekBar(value: Int, min: Int, max: Int, onChange: (Int, Boolean) -> Unit): SeekBar =
        SeekBar(this).apply {
            this.max = max - min
            progress = (value - min).coerceIn(0, max - min)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    onChange(progress + min, fromUser)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) = Unit
                override fun onStopTrackingTouch(sb: SeekBar?) = Unit
            })
        }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
