package com.beghabokhosh.keyphone.ime

import android.content.Context
import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.beghabokhosh.keyphone.PhonePrefs
import com.beghabokhosh.keyphone.engine.ClickSound
import com.beghabokhosh.keyphone.engine.FontStyles
import com.beghabokhosh.keyphone.engine.PhoneEngine
import com.beghabokhosh.keyphone.engine.PhoneOutput
import com.beghabokhosh.keyphone.layout.Lang
import com.beghabokhosh.keyphone.layout.Orientation
import com.beghabokhosh.keyphone.ui.PhoneBoardView

/**
 * The system IME (Hacker's Keyboard's LatinIME role): the same 3D
 * mechanical board becomes the on-screen keyboard. Output goes through
 * the current [InputConnection]; hardware keys are routed through
 * [PhoneEngine.handlePhysicalKeyDown].
 */
class PhoneImeService : InputMethodService() {

    private var engine: PhoneEngine? = null
    private var sound: ClickSound? = null
    private var board: PhoneBoardView? = null

    private val output = object : PhoneOutput {
        private fun ic(): InputConnection? = currentInputConnection

        override fun commit(text: String) {
            ic()?.commitText(text, 1)
        }

        override fun backspace() {
            val conn = ic() ?: return
            val selection = conn.getSelectedText(0)
            if (!selection.isNullOrEmpty()) {
                conn.commitText("", 1) // replace the selection with nothing
            } else {
                conn.deleteSurroundingTextInCodePoints(1, 0)
            }
        }

        override fun deleteForward() {
            val conn = ic() ?: return
            val selection = conn.getSelectedText(0)
            if (!selection.isNullOrEmpty()) {
                conn.commitText("", 1)
            } else {
                conn.deleteSurroundingTextInCodePoints(0, 1)
            }
        }

        override fun keyEvent(keyCode: Int, metaState: Int) {
            val conn = ic() ?: return
            val down = SystemClock.uptimeMillis()
            conn.sendKeyEvent(KeyEvent(down, down, KeyEvent.ACTION_DOWN, keyCode, 0, metaState))
            conn.sendKeyEvent(KeyEvent(down, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, keyCode, 0, metaState))
        }

        override fun enter() {
            val conn = ic() ?: return
            val ei = currentInputEditorInfo
            val action = (ei?.imeOptions ?: EditorInfo.IME_ACTION_NONE) and EditorInfo.IME_MASK_ACTION
            if (ei != null && action != EditorInfo.IME_ACTION_UNSPECIFIED && action != EditorInfo.IME_ACTION_NONE) {
                if (conn.performEditorAction(ei.actionId)) return
            }
            keyEvent(KeyEvent.KEYCODE_ENTER, 0)
        }

        override fun vibrate() {
            PhonePrefs.vibrate(this@PhoneImeService)
        }
    }

    override fun onCreate() {
        super.onCreate()
        sound = ClickSound(this)
        val engine = PhoneEngine(output, { volume -> sound?.play(volume) })
        applyPrefs(engine)
        this.engine = engine
    }

    override fun onCreateInputView(): View {
        val view = PhoneBoardView(this)
        val prefs = PhonePrefs.get(this)
        view.scaleFactor = prefs.getInt(PhonePrefs.KEY_SCALE, 100) / 100f
        val bgPath = prefs.getString(PhonePrefs.BG_PATH, "") ?: ""
        if (bgPath.isNotEmpty()) {
            view.backgroundPhoto = PhoneBoardView.loadBitmapOrNull(this, bgPath)
        }
        view.maxHeightPx = 0 // system IME height bounds us
        engine?.let {
            view.engine = it
            it.onChange = { view.onEngineChanged() }
        }
        board = view
        return view
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        val eng = engine ?: return
        applyPrefs(eng)
        // Language subtypes: pick the layout from the chosen subtype.
        applySubtypeLang(currentSubtype())
        board?.onEngineChanged()
    }

    override fun onCurrentInputMethodSubtypeChanged(newSubtype: android.view.inputmethod.InputMethodSubtype?) {
        super.onCurrentInputMethodSubtypeChanged(newSubtype)
        applySubtypeLang(newSubtype)
    }

    private fun currentSubtype(): android.view.inputmethod.InputMethodSubtype? = try {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.currentInputMethodSubtype
    } catch (_: Exception) {
        null
    }

    private fun applySubtypeLang(subtype: android.view.inputmethod.InputMethodSubtype?) {
        val eng = engine ?: return
        val locale = subtype?.locale ?: return
        if (locale.startsWith("fa")) {
            eng.setLang(Lang.FA)
        } else if (locale.startsWith("en")) {
            eng.setLang(Lang.EN)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val eng = engine ?: return
        if (PhonePrefs.get(this).getString(PhonePrefs.ORIENTATION, "auto") == "auto") {
            val o = if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                Orientation.LANDSCAPE
            } else {
                Orientation.PORTRAIT
            }
            eng.setOrientation(o)
        }
    }

    override fun onWindowHidden() {
        engine?.releaseAll()
        super.onWindowHidden()
    }

    private fun applyPrefs(eng: PhoneEngine) {
        val prefs = PhonePrefs.get(this)
        eng.soundOn = prefs.getBoolean(PhonePrefs.SOUND_ON, true)
        eng.volume = prefs.getInt(PhonePrefs.SOUND_VOL, 80) / 100f
        eng.vibrateOn = prefs.getBoolean(PhonePrefs.VIBRATE_ON, true)
        eng.fontStyle = prefs.getInt(PhonePrefs.FONT, FontStyles.NORMAL)
        if (prefs.getString(PhonePrefs.ORIENTATION, "auto") == "portrait") {
            eng.setOrientation(Orientation.PORTRAIT)
        } else if (prefs.getString(PhonePrefs.ORIENTATION, "auto") == "landscape") {
            eng.setOrientation(Orientation.LANDSCAPE)
        }
    }

    /* Hardware keyboard while the IME is open (reference keydown/keyup). */

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val eng = engine ?: return super.onKeyDown(keyCode, event)
        val name = PhoneEngine.keyName(keyCode) ?: return super.onKeyDown(keyCode, event)
        val repeat = (event?.repeatCount ?: 0) > 0
        if (eng.handlePhysicalKeyDown(name, event?.unicodeChar ?: 0, event?.metaState ?: 0, repeat)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        val eng = engine ?: return super.onKeyUp(keyCode, event)
        val name = PhoneEngine.keyName(keyCode) ?: return super.onKeyUp(keyCode, event)
        if (eng.handlePhysicalKeyUp(name)) return true
        return super.onKeyUp(keyCode, event)
    }

    override fun onDestroy() {
        engine?.destroy()
        sound?.release()
        sound = null
        super.onDestroy()
    }
}
