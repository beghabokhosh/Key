package com.beghabokhosh.keytv.layout

import kotlin.math.abs

/**
 * Port of `src/layouts.ts` from the reference web app
 * ("3d-mechanical-keyboard-android-tv") to Kotlin.
 *
 * Every constant (palette, widths, font sizes, key ids) matches the web
 * source one-to-one so the Android TV renderer can reproduce it exactly.
 */

/** Physical keycap sprite widths, identical to the web `KeyKind` union. */
enum class KeyKind { K1, K1_25, K1_5, K1_75, K2, K2_25, K3_75, K4, K6_25 }

/** Hue / saturation / brightness triple applied to the sprite via CSS-like filter. */
data class KeyColor(val h: Float, val s: Float, val b: Float, val light: Boolean = false)

/** Every action the web app's `TvKeyAction` union supports. */
enum class KeyAction {
    SHIFT, BACKSPACE, SEARCH, CLEAR, SPACE, ZWNJ, LANG, LAYER_ALPHA, LAYER_SYM, CURSOR_LEFT, CURSOR_RIGHT
}

data class KeySpec(
    val id: String,
    val label: String,
    val sub: String? = null,
    val char: String? = null,
    val shiftChar: String? = null,
    val action: KeyAction? = null,
    val code: String? = null,
    val w: Float = 1f,
    val kind: KeyKind,
    val color: KeyColor = LIGHT,
    val fs: Float? = null,
)

data class LayoutDef(val cols: Int, val rows: List<List<KeySpec>>) {
    init {
        require(rows.isNotEmpty()) { "layout must contain at least one row" }
        rows.forEachIndexed { index, row ->
            val sum = row.fold(0f) { acc, key -> acc + key.w }
            require(abs(sum - cols) < 0.001f) {
                "row $index of layout sums to $sum, expected $cols"
            }
        }
        val ids = rows.flatten().map { it.id }
        val dupes = ids.groupBy { it }.filterValues { it.size > 1 }.keys
        require(dupes.isEmpty()) { "duplicate key ids: $dupes" }
    }
}

data class QuickChip(val id: String, val label: String, val insert: String)

enum class Layer { ALPHA, SYM }

// ---------------------------------------------------------------------------
// Exact same sculpted 3D studio keycap palette as the desktop & mobile web
// ---------------------------------------------------------------------------
val LIGHT = KeyColor(h = 0f, s = 0f, b = 1.56f, light = true)
val DARK = KeyColor(h = 0f, s = 0f, b = 0.42f)
val RED = KeyColor(h = 98f, s = 2.0f, b = 1.24f)
val ORANGE = KeyColor(h = 120f, s = 2.25f, b = 1.28f)
val GREEN = KeyColor(h = 215f, s = 2.2f, b = 1.1f)
val BLUE = KeyColor(h = 318f, s = 1.85f, b = 1.22f)
val PURPLE = KeyColor(h = 0f, s = 1.28f, b = 1.12f)

fun widthToKind(w: Float): KeyKind = when {
    abs(w - 1f) < 0.01f -> KeyKind.K1
    abs(w - 1.25f) < 0.01f -> KeyKind.K1_25
    abs(w - 1.5f) < 0.01f -> KeyKind.K1_5
    abs(w - 1.75f) < 0.01f -> KeyKind.K1_75
    abs(w - 2f) < 0.01f -> KeyKind.K2
    abs(w - 2.25f) < 0.01f -> KeyKind.K2_25
    abs(w - 3.75f) < 0.01f -> KeyKind.K3_75
    abs(w - 4f) < 0.01f -> KeyKind.K4
    else -> KeyKind.K6_25
}

/** Kotlin twin of the web `k()` factory. */
fun k(
    id: String,
    label: String,
    sub: String? = null,
    char: String? = null,
    shiftChar: String? = null,
    action: KeyAction? = null,
    code: String? = null,
    w: Float = 1f,
    color: KeyColor = LIGHT,
    fs: Float? = null,
): KeySpec = KeySpec(
    id = id,
    label = label,
    sub = sub,
    char = char,
    shiftChar = shiftChar,
    action = action,
    code = code,
    w = w,
    kind = widthToKind(w),
    color = color,
    fs = fs,
)

/** English letter key: main = lowercase, sub/shift = uppercase (web `enLetter`). */
fun enLetter(ch: String, code: String): KeySpec = k(
    "tv_en_$ch", ch,
    char = ch,
    shiftChar = ch.uppercase(),
    code = code,
    fs = 0.34f,
)

/** Persian letter key: sub doubles as the shift output (web `faLetter`). */
fun faLetter(id: String, ch: String, sub: String? = null, code: String? = null): KeySpec = k(
    "tv_fa_$id", ch,
    sub = sub,
    char = ch,
    shiftChar = sub ?: ch,
    code = code,
    fs = 0.36f,
)
