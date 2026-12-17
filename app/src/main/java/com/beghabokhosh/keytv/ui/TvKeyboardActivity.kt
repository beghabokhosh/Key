package com.beghabokhosh.keytv.ui

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.LinearLayout
import android.widget.TextView
import com.beghabokhosh.keytv.R
import com.beghabokhosh.keytv.engine.ClickSound
import com.beghabokhosh.keytv.engine.DpadDir
import com.beghabokhosh.keytv.engine.EngineListener
import com.beghabokhosh.keytv.engine.KeyboardEngine
import com.beghabokhosh.keytv.engine.TextSink
import com.beghabokhosh.keytv.layout.KeyAction
import com.beghabokhosh.keytv.layout.Language
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Full-screen Android TV experience — a1:1 port of the web app's
 * `tv-stage--fullscreen` state: leanback status row, 10-foot search bar,
 * quick chips + search toast, and the 3D mechanical keyboard deck driven by
 * the remote D-Pad (plus touch and hardware keyboards).
 */
class TvKeyboardActivity : Activity(), EngineListener {

    private lateinit var engine: KeyboardEngine
    private lateinit var sound: ClickSound
    private lateinit var deck: KeyboardDeckView
    private lateinit var searchBar: SearchBarView
    private lateinit var chipsRow: LinearLayout
    private lateinit var toastView: TextView
    private lateinit var hintView: TextView
    private lateinit var badgeLang: TextView
    private lateinit var clockView: TextView

    private lateinit var prefs: SharedPreferences
    private var lastChipLang: Language? = null
    private val handler = Handler(Looper.getMainLooper())
    private var toastTimer: Runnable? = null
    private var clockTimer: Runnable? = null
    private var copiedTimer: Runnable? = null
    private var copiedActive = false
    private val clockFormat = SimpleDateFormat("HH:mm", Locale.US)

    /** In-memory editor buffer — the web `editor` state. */
    private inner class BufferSink : TextSink {
        var text: String = ""
            private set
        var caret: Int = 0
            private set

        override fun insert(textIn: String) {
            text = text.substring(0, caret) + textIn + text.substring(caret)
            caret += textIn.length
            push()
        }

        override fun backspace() {
            if (caret == 0) return
            text = text.substring(0, caret - 1) + text.substring(caret)
            caret -= 1
            push()
        }

        override fun cursorLeft() {
            caret = (caret - 1).coerceAtLeast(0)
            push()
        }

        override fun cursorRight() {
            caret = (caret + 1).coerceAtMost(text.length)
            push()
        }

        override fun clear() {
            text = ""
            caret = 0
            push()
        }

        override fun currentText(): String = text

        private fun push() {
            searchBar.text = text
            searchBar.caret = caret
        }
    }

    private lateinit var sink: BufferSink

    // -------------------------------------------------------------------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterImmersiveMode()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContentView(R.layout.activity_tv_keyboard)

        deck = findViewById(R.id.deck)
        searchBar = findViewById(R.id.searchBar)
        chipsRow = findViewById(R.id.chipsRow)
        toastView = findViewById(R.id.toastView)
        hintView = findViewById(R.id.hintView)
        badgeLang = findViewById(R.id.badgeLang)
        clockView = findViewById(R.id.clockView)

        prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        sound = ClickSound(this)
        sink = BufferSink()

        engine = KeyboardEngine(sink)
        engine.listener = this
        deck.engine = engine

        searchBar.onCopy = {
            if (sink.text.isNotEmpty()) {
                try {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("keytv", sink.text))
                } catch (_: Exception) {
                    // Clipboard can be unavailable on some TV builds; ignore like the web.
                }
                searchBar.copyLabel = engine.lang.copiedLabel
                copiedActive = true
                copiedTimer?.let { handler.removeCallbacks(it) }
                copiedTimer = Runnable {
                    copiedActive = false
                    searchBar.copyLabel = engine.lang.copyLabel
                }
                handler.postDelayed(copiedTimer!!, 1400)
            }
        }
        searchBar.onClear = {
            engine.triggerActionKey(KeyAction.CLEAR)
        }

        rebuildChips()

        val saved = prefs.getString(PREF_LANG, Language.EN.id)?.let { Language.fromId(it) } ?: Language.EN
        engine.setLanguage(saved)
        updateChrome()
        startClock()
    }

    private fun enterImmersiveMode() {
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.systemBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }
    }

    private fun startClock() {
        clockTimer?.let { handler.removeCallbacks(it) }
        val tick = object : Runnable {
            override fun run() {
                clockView.text = clockFormat.format(Date())
                handler.postDelayed(this, 30_000)
            }
        }
        clockTimer = tick
        tick.run()
    }

    // -------------------------------------------------------------------------
    // Chrome (status badges, placeholder, hint) per language
    // -------------------------------------------------------------------------

    private fun updateChrome() {
        val lang = engine.lang
        badgeLang.text = lang.badge
        hintView.text = lang.hint
        searchBar.placeholder = lang.placeholder
        searchBar.copyLabel = if (copiedActive) lang.copiedLabel else lang.copyLabel
    }

    private fun rebuildChips() {
        chipsRow.removeAllViews()
        lastChipLang = engine.lang
        val density = resources.displayMetrics.density
        engine.chips.forEachIndexed { index, _ ->
            val chip = TextView(this).apply {
                textSize = 11.5f
                setTextColor(Color.parseColor("#cbd5e1"))
                background = GlowPillDrawable(false)
                val padH = (9.9f * density).roundToInt()
                val padV = (4.5f * density).roundToInt()
                setPadding(padH, padV, padH, padV)
                isAllCaps = false
                setOnClickListener { engine.clickChip(index) }
            }
            chipsRow.addView(chip)
        }
        refreshChipFocus()
    }

    private fun refreshChipFocus() {
        val focused = engine.focusArea == com.beghabokhosh.keytv.engine.FocusArea.CHIPS
        for (i in 0 until chipsRow.childCount) {
            val chip = chipsRow.getChildAt(i) as TextView
            val isActive = focused && i == engine.focusChipIdx
            chip.background = GlowPillDrawable(isActive)
            chip.setTextColor(if (isActive) Color.parseColor("#09090b") else Color.parseColor("#cbd5e1"))
            val scale = if (isActive) 1.07f else 1f
            chip.animate().scaleX(scale).scaleY(scale).setDuration(140).start()
        }
    }

    private fun showToast(message: String?) {
        toastTimer?.let { handler.removeCallbacks(it) }
        if (message == null) {
            toastView.visibility = View.GONE
            hintView.visibility = View.VISIBLE
            return
        }
        toastView.text = message
        toastView.visibility = View.VISIBLE
        hintView.visibility = View.GONE
        val hide = Runnable {
            toastView.visibility = View.GONE
            hintView.visibility = View.VISIBLE
        }
        toastTimer = hide
        handler.postDelayed(hide, 3600)
    }

    // -------------------------------------------------------------------------
    // EngineListener — sound, visuals, toast
    // -------------------------------------------------------------------------

    override fun onStateChanged() {
        deck.onEngineChanged()
        updateChrome()
        if (engine.lang != lastChipLang) {
            rebuildChips()
        } else {
            refreshChipFocus()
        }
        if (prefs.getString(PREF_LANG, null) != engine.lang.id) {
            prefs.edit().putString(PREF_LANG, engine.lang.id).apply()
        }
    }

    override fun onFlash(keyId: String, ms: Long) = deck.flash(keyId, ms)

    override fun onPress(keyId: String) = deck.press(keyId)

    override fun onRelease(keyId: String) = deck.release(keyId)

    override fun onReleaseAll() = deck.clearPressVisuals()

    override fun onSound(volume: Float) = sound.play(volume)

    override fun onToast(message: String?) = showToast(message)

    // -------------------------------------------------------------------------
    // Remote D-Pad + hardware keyboard
    // -------------------------------------------------------------------------

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> {
                engine.moveFocus(DpadDir.UP)
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                engine.moveFocus(DpadDir.DOWN)
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                engine.moveFocus(DpadDir.LEFT)
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                engine.moveFocus(DpadDir.RIGHT)
                return true
            }
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_DPAD_CENTER,
            -> {
                engine.pressFocused()
                return true
            }
            KeyEvent.KEYCODE_BACK -> {
                // Web maps Esc → backspace; on TV the remote Back deletes while
                // there is text and exits the app once the field is empty.
                if (sink.text.isNotEmpty()) {
                    engine.triggerActionKey(KeyAction.BACKSPACE)
                    return true
                }
                return super.onKeyDown(keyCode, event)
            }
            KeyEvent.KEYCODE_TAB -> {
                engine.triggerActionKey(KeyAction.LANG)
                return true
            }
            KeyEvent.KEYCODE_DEL -> {
                engine.triggerActionKey(KeyAction.BACKSPACE)
                return true
            }
            else -> {
                val code = webCode(keyCode)
                val ch = event?.unicodeChar
                    ?.takeIf { it >= 33 }
                    ?.let { runCatching { String(Character.toChars(it)) }.getOrNull() }
                if ((code != null || ch != null) && engine.handlePhysical(code, ch)) return true
                return super.onKeyDown(keyCode, event)
            }
        }
    }

    /** Android keycodes → web KeyboardEvent.code strings. */
    private fun webCode(keyCode: Int): String? = when {
        keyCode in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z ->
            "Key" + ('A'.code + (keyCode - KeyEvent.KEYCODE_A)).toChar()
        keyCode in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 ->
            "Digit" + (keyCode - KeyEvent.KEYCODE_0)
        keyCode == KeyEvent.KEYCODE_SPACE -> "Space"
        keyCode == KeyEvent.KEYCODE_DEL -> "Backspace"
        keyCode == KeyEvent.KEYCODE_COMMA -> "Comma"
        keyCode == KeyEvent.KEYCODE_PERIOD -> "Period"
        keyCode == KeyEvent.KEYCODE_MINUS -> "Minus"
        keyCode == KeyEvent.KEYCODE_SLASH -> "Slash"
        keyCode == KeyEvent.KEYCODE_SHIFT_LEFT || keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT -> "ShiftLeft"
        keyCode == KeyEvent.KEYCODE_LEFT_BRACKET -> "BracketLeft"
        keyCode == KeyEvent.KEYCODE_RIGHT_BRACKET -> "BracketRight"
        keyCode == KeyEvent.KEYCODE_SEMICOLON -> "Semicolon"
        keyCode == KeyEvent.KEYCODE_APOSTROPHE -> "Quote"
        keyCode == KeyEvent.KEYCODE_BACKSLASH -> "Backslash"
        else -> null
    }

    // -------------------------------------------------------------------------

    override fun onPause() {
        super.onPause()
        clockTimer?.let { handler.removeCallbacks(it) }
    }

    override fun onResume() {
        super.onResume()
        startClock()
    }

    override fun onDestroy() {
        toastTimer?.let { handler.removeCallbacks(it) }
        copiedTimer?.let { handler.removeCallbacks(it) }
        clockTimer?.let { handler.removeCallbacks(it) }
        engine.cancelAllRepeats()
        sound.release()
        super.onDestroy()
    }

    companion object {
        private const val PREFS = "keytv_prefs"
        private const val PREF_LANG = "lang"
    }
}

/** Localized copy/pill labels (the web hardcodes Persian; we follow the language). */
private val Language.copyLabel: String
    get() = when (this) {
        Language.FA, Language.UR -> "کپی"
        Language.AR -> "نسخ"
        Language.HI -> "कॉपी"
        else -> "Copy"
    }

private val Language.copiedLabel: String
    get() = when (this) {
        Language.FA, Language.UR -> "کپی شد"
        Language.AR -> "تم النسخ"
        Language.HI -> "कॉपी हो गया"
        else -> "Copied"
    }
