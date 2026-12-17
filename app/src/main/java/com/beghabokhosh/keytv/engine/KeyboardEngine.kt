package com.beghabokhosh.keytv.engine

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.beghabokhosh.keytv.layout.KeyAction
import com.beghabokhosh.keytv.layout.KeySpec
import com.beghabokhosh.keytv.layout.Language
import com.beghabokhosh.keytv.layout.Layer
import com.beghabokhosh.keytv.layout.LayoutDef
import com.beghabokhosh.keytv.layout.QuickChip
import com.beghabokhosh.keytv.layout.alphaLayout
import com.beghabokhosh.keytv.layout.layoutOf

/** Geometry constants shared by the engine and the renderer (web values). */
object DeckMetrics {
    const val ROW_PITCH = 0.91355f
    const val KEY_HEIGHT = 1.0389f
    const val DECK_PAD_X = 0.56f
    const val DECK_PAD_Y = 0.74f
    const val KEY_PAD = 0.28f // .kb padding left/top
    const val DECK_RADIUS = 0.42f
    const val PLATE_INSET_X = 0.2f
    const val PLATE_INSET_TOP = 0.2f
    const val PLATE_INSET_BOTTOM = 0.34f
}

enum class ShiftMode { OFF, ONCE, LOCKED }
enum class FocusArea { KEYS, CHIPS }
enum class DpadDir { UP, DOWN, LEFT, RIGHT }

/** A key placed at absolute deck coordinates, mirrored from web `PlacedKey`. */
data class PlacedKey(
    val spec: KeySpec,
    val x: Float,
    val y: Float,
    val cx: Float,
    val rowIdx: Int,
    val colIdx: Int,
) {
    val id: String get() = spec.id
}

/** Text buffer backend: the demo activity uses an in-memory buffer, the IME an InputConnection. */
interface TextSink {
    fun insert(text: String)
    fun backspace()
    fun cursorLeft()
    fun cursorRight()
    fun clear()
    fun currentText(): String
}

/** UI callbacks the engine fires; the activity forwards visuals to the deck view. */
interface EngineListener {
    /** Layout / focus / shift / layer / language changed — redraw everything. */
    fun onStateChanged()

    /** Timed key press highlight (D-Pad OK / physical keyboard). */
    fun onFlash(keyId: String, ms: Long)

    /** Pointer hold started. */
    fun onPress(keyId: String)

    /** Pointer hold ended (or layout switched). */
    fun onRelease(keyId: String)

    /** Every held key must be visually released at once. */
    fun onReleaseAll()

    /** Mechanical switch click, volume 0..1. */
    fun onSound(volume: Float)

    /** Search toast text, or null to clear it. */
    fun onToast(message: String?)
}

/**
 * Faithful port of the web app's keyboard state machine: language/layer/
 * shift, spatial D-Pad focus, direct pointer presses with auto-repeat and
 * physical-keyboard mapping.
 */
class KeyboardEngine(
    private val sink: TextSink,
    var listener: EngineListener? = null,
) {
    var lang: Language = Language.EN
        private set
    var layer: Layer = Layer.ALPHA
        private set
    var shiftMode: ShiftMode = ShiftMode.OFF
        private set
    var focusArea: FocusArea = FocusArea.KEYS
        private set
    var focusRow: Int = 2
        private set
    var focusCol: Int = 4
        private set
    var focusChipIdx: Int = 0
        private set
    var preferredX: Float = 4.5f
        private set

    var layout: LayoutDef = alphaLayout(lang)
        private set
    var chips: List<QuickChip> = lang.chips
        private set
    var placedRows: List<List<PlacedKey>> = emptyList()
        private set
    var flatPlaced: List<PlacedKey> = emptyList()
        private set

    private var byCode: Map<String, PlacedKey> = emptyMap()
    private var byChar: Map<String, PlacedKey> = emptyMap()

    private var lastShiftTap = 0L
    private val handler = Handler(Looper.getMainLooper())
    private val initialRuns = HashMap<String, Runnable>()
    private val repeatRuns = HashMap<String, Runnable>()

    init {
        rebuild()
    }

    fun setLanguage(target: Language) {
        if (target == lang) return
        lang = target
        layer = Layer.ALPHA
        shiftMode = ShiftMode.OFF
        rebuild()
    }

    /** Flatten rows with exact (x, y, cx) coordinates — web useMemo port. */
    private fun rebuild() {
        layout = layoutOf(lang, layer)
        chips = lang.chips

        val rows = ArrayList<List<PlacedKey>>(layout.rows.size)
        val flat = ArrayList<PlacedKey>()
        val codeMap = LinkedHashMap<String, PlacedKey>()
        val charMap = LinkedHashMap<String, PlacedKey>()

        layout.rows.forEachIndexed { r, row ->
            var x = 0f
            val placed = ArrayList<PlacedKey>(row.size)
            row.forEachIndexed { c, spec ->
                val pk = PlacedKey(spec, x, r * DeckMetrics.ROW_PITCH, x + spec.w / 2f, r, c)
                placed.add(pk)
                flat.add(pk)
                if (spec.code != null && !codeMap.containsKey(spec.code)) codeMap[spec.code] = pk
                val ch = spec.char
                if (ch != null) {
                    val key = ch.lowercase()
                    if (!charMap.containsKey(key)) charMap[key] = pk
                }
                x += spec.w
            }
            rows.add(placed)
        }

        placedRows = rows
        flatPlaced = flat
        byCode = codeMap
        byChar = charMap

        // Clamp focus indices safely whenever language or layer changes.
        focusRow = focusRow.coerceIn(0, rows.size - 1)
        focusCol = focusCol.coerceIn(0, rows[focusRow].size - 1)
        focusChipIdx = focusChipIdx.coerceIn(0, chips.size - 1)

        cancelAllRepeats()
        listener?.onReleaseAll()
        listener?.onStateChanged()
    }

    private fun findClosestCol(row: List<PlacedKey>, targetX: Float): Int {
        var bestIdx = 0
        var bestDist = Float.MAX_VALUE
        row.forEachIndexed { idx, pk ->
            val inside = targetX >= pk.x && targetX <= pk.x + pk.spec.w
            val dist = if (inside) kotlin.math.abs(pk.cx - targetX) * 0.25f else kotlin.math.abs(pk.cx - targetX)
            if (dist < bestDist) {
                bestDist = dist
                bestIdx = idx
            }
        }
        return bestIdx
    }

    private fun chipIndexForPreferred(cols: Int): Int =
        chips.size.coerceAtLeast(1).let { len ->
            val raw = ((preferredX / cols) * len).toInt()
            raw.coerceIn(0, len - 1)
        }

    /** Spatial Android TV D-Pad navigation — exact moveFocus port. */
    fun moveFocus(dir: DpadDir) {
        listener?.onSound(0.24f)

        if (focusArea == FocusArea.CHIPS) {
            val len = chips.size
            if (len == 0) return
            when (dir) {
                DpadDir.LEFT -> {
                    focusChipIdx = (focusChipIdx - 1 + len) % len
                    preferredX = (focusChipIdx + 0.5f) / len * layout.cols
                }
                DpadDir.RIGHT -> {
                    focusChipIdx = (focusChipIdx + 1) % len
                    preferredX = (focusChipIdx + 0.5f) / len * layout.cols
                }
                DpadDir.DOWN -> {
                    focusArea = FocusArea.KEYS
                    focusRow = 0
                    focusCol = findClosestCol(placedRows[0], preferredX)
                }
                DpadDir.UP -> {
                    focusArea = FocusArea.KEYS
                    focusRow = placedRows.size - 1
                    focusCol = findClosestCol(placedRows[placedRows.size - 1], preferredX)
                }
            }
            listener?.onStateChanged()
            return
        }

        val curRow = focusRow.coerceIn(0, placedRows.size - 1)
        val row = placedRows[curRow]
        val curCol = focusCol.coerceIn(0, row.size - 1)

        when (dir) {
            DpadDir.LEFT -> {
                focusCol = (curCol - 1 + row.size) % row.size
                preferredX = row[focusCol].cx
            }
            DpadDir.RIGHT -> {
                focusCol = (curCol + 1) % row.size
                preferredX = row[focusCol].cx
            }
            DpadDir.UP -> {
                if (curRow == 0) {
                    focusArea = FocusArea.CHIPS
                    focusChipIdx = chipIndexForPreferred(layout.cols)
                } else {
                    val nextRow = curRow - 1
                    focusRow = nextRow
                    focusCol = findClosestCol(placedRows[nextRow], preferredX)
                }
            }
            DpadDir.DOWN -> {
                if (curRow == placedRows.size - 1) {
                    focusArea = FocusArea.CHIPS
                    focusChipIdx = chipIndexForPreferred(layout.cols)
                } else {
                    val nextRow = curRow + 1
                    focusRow = nextRow
                    focusCol = findClosestCol(placedRows[nextRow], preferredX)
                }
            }
        }
        listener?.onStateChanged()
    }

    /** OK / Select button on the Android TV remote — pressFocused port. */
    fun pressFocused() {
        listener?.onSound(0.8f)

        if (focusArea == FocusArea.CHIPS) {
            val chip = chips.getOrNull(focusChipIdx) ?: return
            sink.insert(chip.insert)
            return
        }

        val row = placedRows.getOrNull(focusRow.coerceIn(0, placedRows.size - 1)) ?: return
        val pk = row.getOrNull(focusCol.coerceIn(0, row.size - 1)) ?: return
        listener?.onFlash(pk.id, 150)
        executeKey(pk)
    }

    /** TV remote shortcut buttons (Back / Search / Lang / Sym / Clear). */
    fun triggerActionKey(action: KeyAction) {
        listener?.onSound(0.75f)
        val target = flatPlaced.firstOrNull { it.spec.action == action } ?: return
        listener?.onFlash(target.id, 150)
        executeKey(target)
    }

    fun executeKey(pk: PlacedKey, charOverride: String? = null) {
        val spec = pk.spec
        when (spec.action) {
            KeyAction.SHIFT -> {
                val now = SystemClock.uptimeMillis()
                shiftMode = when (shiftMode) {
                    ShiftMode.OFF -> {
                        lastShiftTap = now
                        ShiftMode.ONCE
                    }
                    ShiftMode.ONCE -> if (now - lastShiftTap < 420) ShiftMode.LOCKED else ShiftMode.OFF
                    ShiftMode.LOCKED -> ShiftMode.OFF
                }
                listener?.onStateChanged()
            }
            KeyAction.LANG -> {
                lang = lang.next()
                layer = Layer.ALPHA
                shiftMode = ShiftMode.OFF
                rebuild()
            }
            KeyAction.LAYER_SYM -> {
                layer = Layer.SYM
                shiftMode = ShiftMode.OFF
                rebuild()
            }
            KeyAction.LAYER_ALPHA -> {
                layer = Layer.ALPHA
                shiftMode = ShiftMode.OFF
                rebuild()
            }
            KeyAction.CLEAR -> {
                sink.clear()
                listener?.onToast(null)
            }
            KeyAction.SEARCH -> {
                val trimmed = sink.currentText().trim()
                val msg = if (trimmed.isEmpty()) lang.emptyQuery else trimmed
                listener?.onToast(lang.toastPrefix + msg)
            }
            KeyAction.BACKSPACE -> sink.backspace()
            KeyAction.CURSOR_LEFT -> sink.cursorLeft()
            KeyAction.CURSOR_RIGHT -> sink.cursorRight()
            KeyAction.SPACE -> sink.insert(" ")
            KeyAction.ZWNJ -> sink.insert("\u200C")
            null -> {
                val shifted = shiftMode != ShiftMode.OFF
                val out = charOverride ?: if (shifted) spec.shiftChar ?: spec.char else spec.char
                if (out != null) {
                    sink.insert(out)
                    if (shiftMode == ShiftMode.ONCE) {
                        shiftMode = ShiftMode.OFF
                        listener?.onStateChanged()
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Direct mouse / touch presses with hold-to-repeat (web pointer handlers)
    // -------------------------------------------------------------------------

    fun pressKeyDirect(pk: PlacedKey) {
        focusArea = FocusArea.KEYS
        focusRow = pk.rowIdx
        focusCol = pk.colIdx
        preferredX = pk.cx

        listener?.onPress(pk.id)
        listener?.onSound(0.76f)
        executeKey(pk)

        val action = pk.spec.action
        if (action != null && action in REPEATABLE) {
            stopRepeat(pk.id)
            val initial = Runnable {
                initialRuns.remove(pk.id)
                val rep = object : Runnable {
                    override fun run() {
                        listener?.onSound(0.5f)
                        executeKey(pk)
                        handler.postDelayed(this, 70L)
                    }
                }
                repeatRuns[pk.id] = rep
                handler.postDelayed(rep, 70L)
            }
            initialRuns[pk.id] = initial
            handler.postDelayed(initial, 420L)
        }
        listener?.onStateChanged()
    }

    fun releaseKeyDirect(keyId: String) {
        stopRepeat(keyId)
        listener?.onRelease(keyId)
    }

    private fun stopRepeat(keyId: String) {
        initialRuns.remove(keyId)?.let { handler.removeCallbacks(it) }
        repeatRuns.remove(keyId)?.let { handler.removeCallbacks(it) }
    }

    fun cancelAllRepeats() {
        initialRuns.values.forEach { handler.removeCallbacks(it) }
        repeatRuns.values.forEach { handler.removeCallbacks(it) }
        initialRuns.clear()
        repeatRuns.clear()
    }

    /** Quick-chip tap (web chip onClick: focus it, click sound, insert). */
    fun clickChip(index: Int) {
        val chip = chips.getOrNull(index) ?: return
        focusArea = FocusArea.CHIPS
        focusChipIdx = index
        listener?.onSound(0.75f)
        sink.insert(chip.insert)
        listener?.onStateChanged()
    }

    /**
     * Physical / Bluetooth keyboard: `code` mirrors web KeyboardEvent.code
     * ("KeyQ", "Digit1", …), `keyChar` is the printable character.
     */
    fun handlePhysical(code: String?, keyChar: String?): Boolean {
        val match = (code?.let { byCode[it] })
            ?: keyChar?.takeIf { it.length == 1 }?.let { byChar[it.lowercase()] }
            ?: return false

        focusArea = FocusArea.KEYS
        focusRow = match.rowIdx
        focusCol = match.colIdx
        preferredX = match.cx
        listener?.onFlash(match.id, 130)
        listener?.onSound(0.74f)
        val override = if (keyChar != null && keyChar.length == 1 && match.spec.action == null) keyChar else null
        executeKey(match, override)
        return true
    }

    fun focusedKey(): PlacedKey? {
        if (focusArea != FocusArea.KEYS) return null
        val row = placedRows.getOrNull(focusRow.coerceIn(0, placedRows.size - 1)) ?: return null
        return row.getOrNull(focusCol.coerceIn(0, row.size - 1))
    }

    companion object {
        private val REPEATABLE = setOf(KeyAction.BACKSPACE, KeyAction.CURSOR_LEFT, KeyAction.CURSOR_RIGHT)
    }
}
