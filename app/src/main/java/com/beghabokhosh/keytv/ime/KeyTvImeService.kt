package com.beghabokhosh.keytv.ime

import android.content.Context
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.FrameLayout
import com.beghabokhosh.keytv.engine.ClickSound
import com.beghabokhosh.keytv.engine.DpadDir
import com.beghabokhosh.keytv.engine.EngineListener
import com.beghabokhosh.keytv.engine.KeyboardEngine
import com.beghabokhosh.keytv.engine.TextSink
import com.beghabokhosh.keytv.layout.KeyAction
import com.beghabokhosh.keytv.layout.Language
import com.beghabokhosh.keytv.ui.KeyboardDeckView

/**
 * Real Android IME: the same 3D mechanical deck becomes the system keyboard
 * for Android TV — enabled in Settings → Languages & input → On-screen
 * keyboard. Text operations go through the current [InputConnection].
 */
class KeyTvImeService : InputMethodService(), EngineListener {

    private var engine: KeyboardEngine? = null
    private var sound: ClickSound? = null
    private var deck: KeyboardDeckView? = null

    private fun currentIc(): InputConnection? = getCurrentInputConnection()

    private val sink = object : TextSink {
        override fun insert(text: String) {
            currentIc()?.commitText(text, 1)
        }

        override fun backspace() {
            val ic = currentIc() ?: return
            val selection = ic.getSelectedText(0)
            if (!selection.isNullOrEmpty()) {
                ic.commitText("", 1)
            } else {
                ic.deleteSurroundingText(1, 0)
            }
        }

        override fun cursorLeft() = sendDirection(KeyEvent.KEYCODE_DPAD_LEFT)

        override fun cursorRight() = sendDirection(KeyEvent.KEYCODE_DPAD_RIGHT)

        override fun clear() {
            val ic = currentIc() ?: return
            val before = ic.getTextBeforeCursor(65536, 0)?.length ?: 0
            val after = ic.getTextAfterCursor(65536, 0)?.length ?: 0
            if (before + after > 0) ic.deleteSurroundingText(before, after)
        }

        override fun currentText(): String {
            val ic = currentIc() ?: return ""
            val before = ic.getTextBeforeCursor(65536, 0)?.toString() ?: ""
            val after = ic.getTextAfterCursor(65536, 0)?.toString() ?: ""
            return before + after
        }
    }

    private fun sendDirection(keycode: Int) {
        val ic = currentIc() ?: return
        val downTime = SystemClock.uptimeMillis()
        ic.sendKeyEvent(KeyEvent(downTime, downTime, KeyEvent.ACTION_DOWN, keycode, 0))
        ic.sendKeyEvent(KeyEvent(downTime, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, keycode, 0))
    }

    override fun onCreate() {
        super.onCreate()
        sound = ClickSound(this)
    }

    override fun onCreateInputView(): View {
        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#07080d"))
        }

        val keyboardDeck = KeyboardDeckView(this)
        deck = keyboardDeck

        val engine = KeyboardEngine(sink)
        engine.listener = this
        this.engine = engine

        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = prefs.getString(PREF_LANG, Language.EN.id)?.let { Language.fromId(it) } ?: Language.EN
        engine.setLanguage(saved)
        keyboardDeck.engine = engine

        // Fixed comfortable height so the deck always has room inside the IME window.
        val displayHeight = resources.displayMetrics.heightPixels
        val deckHeight = (displayHeight * 0.44f).toInt()
        root.addView(
            keyboardDeck,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, deckHeight).apply {
                gravity = android.view.Gravity.CENTER
            },
        )
        return root
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        deck?.onEngineChanged()
    }

    // -------------------------------------------------------------------------
    // Hardware keyboard while the IME is open
    // -------------------------------------------------------------------------

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val eng = engine ?: return super.onKeyDown(keyCode, event)
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> {
                eng.moveFocus(DpadDir.UP)
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                eng.moveFocus(DpadDir.DOWN)
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                eng.moveFocus(DpadDir.LEFT)
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                eng.moveFocus(DpadDir.RIGHT)
                return true
            }
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_DPAD_CENTER,
            -> {
                eng.pressFocused()
                return true
            }
            KeyEvent.KEYCODE_TAB -> {
                eng.triggerActionKey(KeyAction.LANG)
                return true
            }
            KeyEvent.KEYCODE_DEL -> {
                eng.triggerActionKey(KeyAction.BACKSPACE)
                return true
            }
            else -> {
                val code = when {
                    keyCode in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z ->
                        "Key" + ('A'.code + (keyCode - KeyEvent.KEYCODE_A)).toChar()
                    keyCode in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 ->
                        "Digit" + (keyCode - KeyEvent.KEYCODE_0)
                    keyCode == KeyEvent.KEYCODE_SPACE -> "Space"
                    else -> null
                }
                val ch = event?.unicodeChar
                    ?.takeIf { it >= 33 }
                    ?.let { runCatching { String(Character.toChars(it)) }.getOrNull() }
                if ((code != null || ch != null) && eng.handlePhysical(code, ch)) return true
                return super.onKeyDown(keyCode, event)
            }
        }
    }

    // -------------------------------------------------------------------------
    // EngineListener
    // -------------------------------------------------------------------------

    override fun onStateChanged() {
        deck?.onEngineChanged()
        val eng = engine ?: return
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getString(PREF_LANG, null) != eng.lang.id) {
            prefs.edit().putString(PREF_LANG, eng.lang.id).apply()
        }
    }

    override fun onFlash(keyId: String, ms: Long) = deck?.flash(keyId, ms) ?: Unit

    override fun onPress(keyId: String) = deck?.press(keyId) ?: Unit

    override fun onRelease(keyId: String) = deck?.release(keyId) ?: Unit

    override fun onReleaseAll() = deck?.clearPressVisuals() ?: Unit

    override fun onSound(volume: Float) = sound?.play(volume) ?: Unit

    override fun onToast(message: String?) {
        if (message == null) return
        // Search key pressed in the IME → hand the query to the editor.
        val ic = currentIc() ?: return
        val handled = ic.performEditorAction(EditorInfo.IME_ACTION_SEARCH)
        if (!handled) {
            val downTime = SystemClock.uptimeMillis()
            ic.sendKeyEvent(KeyEvent(downTime, downTime, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER, 0))
            ic.sendKeyEvent(KeyEvent(downTime, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER, 0))
        }
    }

    override fun onDestroy() {
        engine?.cancelAllRepeats()
        sound?.release()
        sound = null
        super.onDestroy()
    }

    companion object {
        private const val PREFS = "keytv_prefs"
        private const val PREF_LANG = "lang"
    }
}
