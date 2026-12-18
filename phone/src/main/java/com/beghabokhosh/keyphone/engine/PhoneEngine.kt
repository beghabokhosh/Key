package com.beghabokhosh.keyphone.engine

import android.os.Handler
import android.os.Looper
import com.beghabokhosh.keyphone.layout.Lang
import com.beghabokhosh.keyphone.layout.Layer
import com.beghabokhosh.keyphone.layout.KeyAction
import com.beghabokhosh.keyphone.layout.KeyDef
import com.beghabokhosh.keyphone.layout.Orientation
import com.beghabokhosh.keyphone.layout.PhoneBoard
import com.beghabokhosh.keyphone.layout.PlacedKey
import com.beghabokhosh.keyphone.layout.computeBoard

/**
 * The phone keyboard state machine — direct port of the reference zip's
 * `App.tsx` behaviour: language/layer/shift/caps state, key press/release,
 * hold-to-repeat (380 ms delay → 68 ms interval), physical/Bluetooth
 * keyboard handling (Alt+Shift language toggle, XOR shift semantics,
 * per-language char override), and key click + vibration hooks.
 */

enum class ShiftMode { OFF, ONCE, LOCKED }

/** Where key output goes: the demo terminal editor, or the system IME. */
interface PhoneOutput {
    fun commit(text: String)
    fun backspace()
    fun deleteForward()
    fun keyEvent(keyCode: Int, metaState: Int = 0)
    fun enter()
    fun vibrate()
}

/** Sound hook (real impl wraps [ClickSound]; tests pass a no-op). */
fun interface ClickPlayer {
    fun play(volume: Float)
}

/** Repeat scheduling (real impl uses the main-looper Handler; tests fake it). */
interface RepeatScheduler {
    fun scheduleOnce(delayMs: Long, task: () -> Unit)
    fun scheduleRepeating(intervalMs: Long, task: () -> Unit)
    fun cancel()
}

class HandlerRepeatScheduler : RepeatScheduler {
    private val handler = Handler(Looper.getMainLooper())
    private var once: Runnable? = null
    private var repeating: Runnable? = null

    override fun scheduleOnce(delayMs: Long, task: () -> Unit) {
        val r = Runnable {
            once = null
            task()
        }
        once = r
        handler.postDelayed(r, delayMs)
    }

    override fun scheduleRepeating(intervalMs: Long, task: () -> Unit) {
        val r = object : Runnable {
            override fun run() {
                task()
                handler.postDelayed(this, intervalMs)
            }
        }
        repeating = r
        handler.postDelayed(r, intervalMs)
    }

    override fun cancel() {
        once?.let(handler::removeCallbacks)
        repeating?.let(handler::removeCallbacks)
        once = null
        repeating = null
    }
}

class PhoneEngine(
    private val output: PhoneOutput,
    private val click: ClickPlayer,
    private val scheduler: RepeatScheduler = HandlerRepeatScheduler(),
) {

    var orientation: Orientation = Orientation.PORTRAIT
        private set
    var lang: Lang = Lang.EN
        private set
    var layer: Layer = Layer.ALPHA
        private set
    var shiftMode: ShiftMode = ShiftMode.OFF
        private set
    var physShift: Boolean = false
        private set

    /** Settings (from the Settings screen / IME prefs). */
    var soundOn: Boolean = true
    var volume: Float = 0.8f
    var vibrateOn: Boolean = true
    var fontStyle: Int = FontStyles.NORMAL

    var board: PhoneBoard = computeBoard(orientation, lang, layer)
        private set

    /** Keys currently held down (multi-touch aware; used by the view). */
    val pressedKeys: MutableSet<String> = linkedSetOf()

    /** Fired whenever state that affects rendering changes. */
    var onChange: (() -> Unit)? = null

    private val activePointers = HashMap<Int, String>()
    private var lastShiftTapAt = 0L

    /** XOR semantics, exactly like the reference zip. */
    fun effectiveShift(): Boolean = physShift != (shiftMode != ShiftMode.OFF)

    private fun rebuildBoard() {
        board = computeBoard(orientation, lang, layer)
    }

    private fun notifyChanged() {
        onChange?.invoke()
    }

    /* ------------------------------------------------------------- */
    /*  State setters                                                 */
    /* ------------------------------------------------------------- */

    fun setOrientation(value: Orientation) {
        if (value == orientation) return
        orientation = value
        // Reference toggleOrientation: clear pressed state + stop repeats.
        // The layer persists (landscape falls back to the shared sym layer).
        scheduler.cancel()
        pressedKeys.clear()
        rebuildBoard()
        notifyChanged()
    }

    fun setLang(value: Lang) {
        if (value == lang) return
        lang = value
        layer = Layer.ALPHA
        shiftMode = ShiftMode.OFF
        rebuildBoard()
        notifyChanged()
    }

    /* ------------------------------------------------------------- */
    /*  Key execution (reference: executeKey)                         */
    /* ------------------------------------------------------------- */

    fun executeKey(
        def: KeyDef,
        repeat: Boolean = false,
        charOverride: String? = null,
        physShiftOverride: Boolean? = null,
    ) {
        if (!repeat) {
            if (soundOn) click.play(volume)
            if (vibrateOn) output.vibrate()
        }

        when (def.action) {
            KeyAction.LANG -> {
                lang = if (lang == Lang.EN) Lang.FA else Lang.EN
                layer = Layer.ALPHA
                shiftMode = ShiftMode.OFF
                rebuildBoard()
                notifyChanged()
                return
            }
            KeyAction.LAYER_SYM1 -> {
                layer = Layer.SYM1
                shiftMode = ShiftMode.OFF
                rebuildBoard()
                notifyChanged()
                return
            }
            KeyAction.LAYER_SYM2 -> {
                layer = Layer.SYM2
                shiftMode = ShiftMode.OFF
                rebuildBoard()
                notifyChanged()
                return
            }
            KeyAction.LAYER_ALPHA -> {
                layer = Layer.ALPHA
                rebuildBoard()
                notifyChanged()
                return
            }
            KeyAction.CAPS -> {
                shiftMode = if (shiftMode == ShiftMode.LOCKED) ShiftMode.OFF else ShiftMode.LOCKED
                notifyChanged()
                return
            }
            KeyAction.SHIFT -> {
                if (repeat) return
                val now = System.currentTimeMillis()
                shiftMode = if (orientation == Orientation.PORTRAIT) {
                    when {
                        shiftMode == ShiftMode.LOCKED -> ShiftMode.OFF
                        shiftMode == ShiftMode.ONCE && now - lastShiftTapAt < 400 ->
                            ShiftMode.LOCKED
                        shiftMode == ShiftMode.OFF -> ShiftMode.ONCE
                        else -> ShiftMode.OFF
                    }
                } else {
                    // Landscape tap toggles one-shot shift.
                    if (shiftMode == ShiftMode.OFF) ShiftMode.ONCE else ShiftMode.OFF
                }
                lastShiftTapAt = now
                notifyChanged()
                return
            }
            else -> Unit
        }

        val phys = physShiftOverride ?: physShift
        val shifted = phys != (shiftMode != ShiftMode.OFF) // XOR, like the reference
        when (def.action) {
            KeyAction.CHAR -> {
                val ch = charOverride
                    ?: if (shifted && def.shiftChar != null) def.shiftChar else def.char ?: ""
                if (ch.isNotEmpty()) output.commit(FontStyles.apply(fontStyle, ch))
                // Auto-release one-shot shift after typing a character (Gboard-style).
                if (shiftMode == ShiftMode.ONCE) {
                    shiftMode = ShiftMode.OFF
                    notifyChanged()
                }
            }
            KeyAction.BACKSPACE -> output.backspace()
            KeyAction.DELETE -> output.deleteForward()
            KeyAction.ENTER -> output.enter()
            KeyAction.TAB -> output.keyEvent(android.view.KeyEvent.KEYCODE_TAB)
            KeyAction.ESCAPE -> output.keyEvent(android.view.KeyEvent.KEYCODE_ESCAPE)
            KeyAction.LEFT -> output.keyEvent(android.view.KeyEvent.KEYCODE_DPAD_LEFT)
            KeyAction.RIGHT -> output.keyEvent(android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
            KeyAction.UP -> output.keyEvent(android.view.KeyEvent.KEYCODE_DPAD_UP)
            KeyAction.DOWN -> output.keyEvent(android.view.KeyEvent.KEYCODE_DPAD_DOWN)
            KeyAction.HOME -> output.keyEvent(android.view.KeyEvent.KEYCODE_MOVE_HOME)
            KeyAction.END -> output.keyEvent(android.view.KeyEvent.KEYCODE_MOVE_END)
            else -> Unit // NOOP and friends: nothing (reference applyEditorAction default)
        }
        notifyChanged()
    }

    /* ------------------------------------------------------------- */
    /*  Pointer (touch) handling — reference: pressKeyPointer/release */
    /* ------------------------------------------------------------- */

    fun press(pointerId: Int, def: PlacedKey) {
        activePointers[pointerId] = def.def.id
        pressedKeys.add(def.def.id)
        executeKey(def.def)

        if (def.def.action in REPEATABLE) {
            scheduler.cancel()
            scheduler.scheduleOnce(REPEAT_DELAY_MS) {
                // Reference passes repeat:false (clicks every tick); we mark
                // repeats so long-presses don't machine-gun click/vibration.
                scheduler.scheduleRepeating(REPEAT_INTERVAL_MS) {
                    executeKey(def.def, repeat = true)
                }
            }
        }
        notifyChanged()
    }

    fun release(pointerId: Int) {
        val keyId = activePointers.remove(pointerId) ?: return
        scheduler.cancel()
        // Only unpress if no other finger is holding the same key.
        if (!activePointers.containsValue(keyId)) {
            pressedKeys.remove(keyId)
        }
        notifyChanged()
    }

    fun releaseAll() {
        activePointers.clear()
        pressedKeys.clear()
        physShift = false
        scheduler.cancel()
        notifyChanged()
    }

    /* ------------------------------------------------------------- */
    /*  Physical / Bluetooth keyboard — reference: keydown/keyup      */
    /* ------------------------------------------------------------- */

    /**
     * @param name zip-style physical code ("KeyA", "ShiftLeft", …)
     * @param unicodeChar Android's event.unicodeChar (0 when none)
     * @param metaState event.metaState
     * @param repeat true for hardware key-repeat events
     * @return true when the key was consumed
     */
    fun handlePhysicalKeyDown(
        name: String,
        unicodeChar: Int,
        metaState: Int,
        repeat: Boolean,
    ): Boolean {
        val alt = metaState and android.view.KeyEvent.META_ALT_ON != 0
        val shiftMeta = metaState and android.view.KeyEvent.META_SHIFT_ON != 0
        val ctrl = metaState and android.view.KeyEvent.META_CTRL_ON != 0
        val meta = metaState and android.view.KeyEvent.META_META_ON != 0

        // Alt+Shift toggles EN / فارسی (reference shortcut).
        if ((alt && name.startsWith("Shift")) || (shiftMeta && name.startsWith("Alt"))) {
            lang = if (lang == Lang.EN) Lang.FA else Lang.EN
            layer = Layer.ALPHA
            shiftMode = ShiftMode.OFF
            rebuildBoard()
            notifyChanged()
            return true
        }

        if (name == "ShiftLeft" || name == "ShiftRight") {
            physShift = true
            notifyChanged()
        }

        val def = board.byPhysCode[name] ?: return false
        val isMod = name.startsWith("Control") || name.startsWith("Alt") ||
            name.startsWith("Meta") || name.startsWith("Shift") ||
            name == "CapsLock"
        if (!isMod && (ctrl || meta || alt)) return false

        if (!repeat) pressedKeys.add(def.def.id)

        // Persian mode types the keycap glyph; English mode respects the
        // exact key the hardware reported (reference charOverride).
        val charOverride =
            if (lang == Lang.EN && def.def.action == KeyAction.CHAR &&
                unicodeChar in 1..0xFFFF &&
                !(unicodeChar in 0xD800..0xDFFF)
            ) {
                unicodeChar.toChar().toString()
            } else {
                null
            }

        // Avoid double-toggling shift on physical hold.
        if (def.def.action == KeyAction.SHIFT) {
            if (!repeat && soundOn) click.play(volume)
            if (!repeat && vibrateOn) output.vibrate()
            notifyChanged()
            return true
        }

        executeKey(def.def, repeat = repeat, charOverride = charOverride, physShiftOverride = shiftMeta)
        return true
    }

    fun handlePhysicalKeyUp(name: String): Boolean {
        if (name == "ShiftLeft" || name == "ShiftRight") {
            physShift = false
            notifyChanged()
        }
        val def = board.byPhysCode[name] ?: return false
        pressedKeys.remove(def.def.id)
        notifyChanged()
        return true
    }

    fun destroy() {
        scheduler.cancel()
    }

    companion object {
        val REPEATABLE: Set<KeyAction> = setOf(
            KeyAction.BACKSPACE,
            KeyAction.DELETE,
            KeyAction.LEFT,
            KeyAction.RIGHT,
            KeyAction.UP,
            KeyAction.DOWN,
        )

        /** Reference timings: 380 ms delay, then every 68 ms. */
        const val REPEAT_DELAY_MS = 380L
        const val REPEAT_INTERVAL_MS = 68L

        /** Android keycode → zip physical code (US layout, like the browser). */
        fun keyName(keyCode: Int): String? = when (keyCode) {
            in android.view.KeyEvent.KEYCODE_A..android.view.KeyEvent.KEYCODE_Z ->
                "Key" + ('A'.code + (keyCode - android.view.KeyEvent.KEYCODE_A)).toChar()
            in android.view.KeyEvent.KEYCODE_0..android.view.KeyEvent.KEYCODE_9 ->
                "Digit" + (keyCode - android.view.KeyEvent.KEYCODE_0)
            android.view.KeyEvent.KEYCODE_SPACE -> "Space"
            android.view.KeyEvent.KEYCODE_DEL -> "Backspace"
            android.view.KeyEvent.KEYCODE_FORWARD_DEL -> "Delete"
            android.view.KeyEvent.KEYCODE_ENTER,
            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER,
            -> "Enter"
            android.view.KeyEvent.KEYCODE_TAB -> "Tab"
            android.view.KeyEvent.KEYCODE_ESCAPE -> "Escape"
            android.view.KeyEvent.KEYCODE_SHIFT_LEFT -> "ShiftLeft"
            android.view.KeyEvent.KEYCODE_SHIFT_RIGHT -> "ShiftRight"
            android.view.KeyEvent.KEYCODE_CTRL_LEFT -> "ControlLeft"
            android.view.KeyEvent.KEYCODE_CTRL_RIGHT -> "ControlRight"
            android.view.KeyEvent.KEYCODE_ALT_LEFT -> "AltLeft"
            android.view.KeyEvent.KEYCODE_ALT_RIGHT -> "AltRight"
            android.view.KeyEvent.KEYCODE_META_LEFT -> "MetaLeft"
            android.view.KeyEvent.KEYCODE_META_RIGHT -> "MetaRight"
            android.view.KeyEvent.KEYCODE_CAPS_LOCK -> "CapsLock"
            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> "ArrowLeft"
            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> "ArrowRight"
            android.view.KeyEvent.KEYCODE_DPAD_UP -> "ArrowUp"
            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> "ArrowDown"
            android.view.KeyEvent.KEYCODE_MOVE_HOME -> "Home"
            android.view.KeyEvent.KEYCODE_MOVE_END -> "End"
            android.view.KeyEvent.KEYCODE_COMMA -> "Comma"
            android.view.KeyEvent.KEYCODE_PERIOD -> "Period"
            android.view.KeyEvent.KEYCODE_SLASH -> "Slash"
            android.view.KeyEvent.KEYCODE_SEMICOLON -> "Semicolon"
            android.view.KeyEvent.KEYCODE_APOSTROPHE -> "Quote"
            android.view.KeyEvent.KEYCODE_BACKSLASH -> "Backslash"
            android.view.KeyEvent.KEYCODE_LEFT_BRACKET -> "BracketLeft"
            android.view.KeyEvent.KEYCODE_RIGHT_BRACKET -> "BracketRight"
            android.view.KeyEvent.KEYCODE_GRAVE -> "Backquote"
            android.view.KeyEvent.KEYCODE_MINUS -> "Minus"
            android.view.KeyEvent.KEYCODE_EQUALS -> "Equal"
            else -> null
        }
    }
}
