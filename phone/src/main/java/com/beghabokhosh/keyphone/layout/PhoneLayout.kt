package com.beghabokhosh.keyphone.layout

/**
 * Phone keyboard model — 1:1 port of the reference zip's `src/layouts.ts`.
 * Geometry is expressed in "u" units (key widths); vertical rhythm uses
 * [ROW_PITCH] like the reference (row0 occupies one row, later rows advance
 * by ROW_PITCH * em).
 */

data class Look(
    val hue: Float,
    val saturate: Float,
    val brightness: Float,
    val text: String,
)

// The key sprite is purple (~265deg). hue-rotate = targetHue - 265.
val LIGHT = Look(0f, 0f, 1.5f, "#1d1d1f")
val DARK = Look(0f, 0f, 0.4f, "#f2f2f2")
val PURPLE = Look(0f, 1.1f, 1.05f, "#ffffff")
val GREEN = Look(225f, 1.4f, 1.2f, "#ffffff")
val RED = Look(100f, 1.3f, 1f, "#ffffff")
val ORANGE = Look(120f, 1.4f, 1.2f, "#ffffff")
val BLUE = Look(310f, 1.3f, 1.1f, "#ffffff")

enum class Lang { EN, FA }
enum class Layer { ALPHA, SYM1, SYM2 }
enum class Orientation { PORTRAIT, LANDSCAPE }

enum class KeyAction {
    CHAR, BACKSPACE, DELETE, ENTER, TAB, ESCAPE, SHIFT, CAPS, LANG,
    LAYER_SYM1, LAYER_SYM2, LAYER_ALPHA,
    LEFT, RIGHT, UP, DOWN, HOME, END, NOOP,
}

/** One physical key of the layout. */
data class KeyDef(
    val id: String,
    val physCode: String? = null, // physical KeyboardEvent.code mapping
    val label: String,
    val sub: String? = null,      // secondary shifted legend
    val char: String? = null,
    val shiftChar: String? = null,
    val isLetter: Boolean = false,
    val w: Float = 1f,            // width in u
    val look: Look = LIGHT,
    val fontSize: Float = 0.32f,  // in em (of the board font size)
    val action: KeyAction = KeyAction.CHAR,
)

/** One row of keys; [offsetU] shifts the row horizontally (centering). */
data class RowDef(
    val offsetU: Float = 0f,
    val keys: List<KeyDef>,
)

data class LayoutSpec(
    val cols: Int,
    val rows: List<RowDef>,
)

/* ------------------------------------------------------------------ */
/*  Geometry (native-sprite px per u — reference uses 180 px per em)  */
/* ------------------------------------------------------------------ */

object PhoneMetrics {
    /** px per u for the key sprite's natural size (reference: 180 CSS px per em). */
    const val PX_PER_EM = 180f
    /** Row pitch as a fraction of the row height (reference ROW_PITCH). */
    const val ROW_PITCH = 0.91355f
    /** Text center on the key top, as a fraction of key height. */
    const val TOP_CY_FRAC = 0.327f
    /** Base-line zone of the key top, as a fraction of key height. */
    const val BASE_CY_FRAC = 0.5721f
    /** How far pressed content sinks (reference: translate 0 0.145em). */
    const val PRESS_DY_EM = 0.145f
    /** Board margins, in u. */
    const val PAD_X = 0.14f
    const val PAD_Y = 0.14f
    const val TRAY_RX = 0.18f
    const val SOCKET_RX = 0.11f
}

/* Helpers (verbatim behaviour of the reference helpers) */

fun enLetter(ch: String): KeyDef = KeyDef(
    id = "en_$ch",
    physCode = "Key" + ch.uppercase(),
    label = ch.lowercase(),
    char = ch.lowercase(),
    shiftChar = ch.uppercase(),
    isLetter = true,
    look = LIGHT,
    fontSize = 0.34f,
    action = KeyAction.CHAR,
)

fun faLetter(
    id: String,
    ch: String,
    shiftCh: String? = null,
    physCode: String? = null,
    w: Float = 1f,
    fontSize: Float = 0.34f,
): KeyDef = KeyDef(
    id = "fa_$id",
    physCode = physCode,
    label = ch,
    sub = shiftCh,
    char = ch,
    shiftChar = shiftCh ?: ch,
    w = w,
    look = LIGHT,
    fontSize = fontSize,
    action = KeyAction.CHAR,
)

fun symKey(
    id: String,
    ch: String,
    sub: String? = null,
    physCode: String? = null,
    w: Float = 1f,
    look: Look = LIGHT,
    fontSize: Float = 0.28f,
): KeyDef = KeyDef(
    id = id,
    physCode = physCode,
    label = ch,
    sub = sub,
    char = ch,
    shiftChar = sub ?: ch,
    w = w,
    look = look,
    fontSize = fontSize,
    action = KeyAction.CHAR,
)

fun actKey(
    id: String,
    label: String,
    action: KeyAction,
    w: Float = 1f,
    look: Look = DARK,
    fontSize: Float = 0.24f,
    physCode: String? = null,
): KeyDef = KeyDef(
    id = id,
    physCode = physCode,
    label = label,
    w = w,
    look = look,
    fontSize = fontSize,
    action = action,
)
