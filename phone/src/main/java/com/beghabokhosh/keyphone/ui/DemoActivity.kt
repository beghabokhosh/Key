package com.beghabokhosh.keyphone.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.beghabokhosh.keyphone.PhonePrefs
import com.beghabokhosh.keyphone.R
import com.beghabokhosh.keyphone.engine.ClickSound
import com.beghabokhosh.keyphone.engine.DemoOutput
import com.beghabokhosh.keyphone.engine.FontStyles
import com.beghabokhosh.keyphone.engine.PhoneEngine
import com.beghabokhosh.keyphone.layout.Lang
import com.beghabokhosh.keyphone.layout.Orientation

/**
 * Launcher screen — the reference zip's native phone view: terminal
 * display + chips (lang / rotate / copy / clear / settings) above the
 * docked 3D mechanical keyboard. First run opens the setup wizard.
 */
class DemoActivity : Activity() {

    private lateinit var engine: PhoneEngine
    private lateinit var demoOutput: DemoOutput
    private lateinit var board: PhoneBoardView
    private lateinit var terminal: TerminalView
    private var sound: ClickSound? = null
    private var bgBitmap: android.graphics.Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_demo)

        sound = ClickSound(this)
        demoOutput = DemoOutput { PhonePrefs.vibrate(this) }
        engine = PhoneEngine(demoOutput, { volume -> sound?.play(volume) })

        board = findViewById(R.id.board)
        terminal = findViewById(R.id.terminal)
        board.engine = engine
        terminal.output = demoOutput

        engine.onChange = {
            board.onEngineChanged()
            terminal.invalidate()
            updateChips()
        }

        // Board height budget = reference dockMaxH (48% portrait / 72% landscape).
        val root = findViewById<View>(R.id.demo_root)
        root.addOnLayoutChangeListener { v, _, top, _, bottom, _, _, _, _ ->
            val screenH = bottom - top
            val frac = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.72f else 0.48f
            val maxH = (screenH * frac).toInt()
            if (board.maxHeightPx != maxH) {
                board.maxHeightPx = maxH
                board.requestLayout()
            }
        }

        findViewById<TextView>(R.id.chip_lang).setOnClickListener {
            engine.setLang(if (engine.lang == Lang.EN) Lang.FA else Lang.EN)
        }
        findViewById<TextView>(R.id.chip_rotate).setOnClickListener {
            engine.setOrientation(
                if (engine.orientation == Orientation.PORTRAIT) Orientation.LANDSCAPE else Orientation.PORTRAIT,
            )
        }
        findViewById<TextView>(R.id.chip_copy).setOnClickListener { copyAll() }
        findViewById<TextView>(R.id.chip_clear).setOnClickListener {
            demoOutput.clear()
            terminal.invalidate()
        }
        findViewById<TextView>(R.id.chip_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        applyPrefs()

        if (!PhonePrefs.get(this).getBoolean(PhonePrefs.WIZARD_DONE, false)) {
            startActivity(Intent(this, WizardActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        applyPrefs()
        updateChips()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (PhonePrefs.get(this).getString(PhonePrefs.ORIENTATION, "auto") == "auto") {
            val o = if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                Orientation.LANDSCAPE
            } else {
                Orientation.PORTRAIT
            }
            engine.setOrientation(o)
        }
    }

    private fun applyPrefs() {
        val prefs = PhonePrefs.get(this)
        engine.soundOn = prefs.getBoolean(PhonePrefs.SOUND_ON, true)
        engine.volume = prefs.getInt(PhonePrefs.SOUND_VOL, 80) / 100f
        engine.vibrateOn = prefs.getBoolean(PhonePrefs.VIBRATE_ON, true)
        engine.fontStyle = prefs.getInt(PhonePrefs.FONT, FontStyles.NORMAL)
        board.scaleFactor = prefs.getInt(PhonePrefs.KEY_SCALE, 100) / 100f

        val lang = if (prefs.getString(PhonePrefs.LANG, "en") == "fa") Lang.FA else Lang.EN
        if (engine.lang != lang) engine.setLang(lang)

        when (prefs.getString(PhonePrefs.ORIENTATION, "auto")) {
            "portrait" -> engine.setOrientation(Orientation.PORTRAIT)
            "landscape" -> engine.setOrientation(Orientation.LANDSCAPE)
            else -> {
                val o = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                    Orientation.LANDSCAPE
                } else {
                    Orientation.PORTRAIT
                }
                engine.setOrientation(o)
            }
        }
        terminal.lang = engine.lang

        val bgPath = prefs.getString(PhonePrefs.BG_PATH, "") ?: ""
        val wantBg = bgPath.isNotEmpty()
        if (wantBg && (bgBitmap == null || board.backgroundPhoto == null)) {
            bgBitmap = PhoneBoardView.loadBitmapOrNull(this, bgPath)
            board.backgroundPhoto = bgBitmap
        } else if (!wantBg && board.backgroundPhoto != null) {
            board.backgroundPhoto = null
            bgBitmap = null
        }
        board.invalidate()
    }

    private fun updateChips() {
        terminal.lang = engine.lang
        findViewById<TextView>(R.id.chip_lang).text =
            getString(if (engine.lang == Lang.FA) R.string.chip_lang_fa else R.string.chip_lang)
        findViewById<TextView>(R.id.chip_rotate).text =
            getString(if (engine.orientation == Orientation.PORTRAIT) R.string.chip_rotate_to_land else R.string.chip_rotate_to_port)
    }

    private fun copyAll() {
        val text = demoOutput.editor.text
        if (text.isEmpty()) {
            Toast.makeText(this, R.string.empty_nothing_to_copy, Toast.LENGTH_SHORT).show()
            return
        }
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("keyboard", text))
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
    }

    /* Hardware / Bluetooth keyboard while the demo is open (reference keydown). */

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val name = PhoneEngine.keyName(keyCode) ?: return super.onKeyDown(keyCode, event)
        val repeat = (event?.repeatCount ?: 0) > 0
        if (engine.handlePhysicalKeyDown(name, event?.unicodeChar ?: 0, event?.metaState ?: 0, repeat)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        val name = PhoneEngine.keyName(keyCode) ?: return super.onKeyUp(keyCode, event)
        if (engine.handlePhysicalKeyUp(name)) return true
        return super.onKeyUp(keyCode, event)
    }

    override fun onDestroy() {
        engine.destroy()
        sound?.release()
        sound = null
        super.onDestroy()
    }
}
