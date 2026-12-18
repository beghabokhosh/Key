package com.beghabokhosh.keyphone.layout

/**
 * All phone keyboard layouts — faithful port of the reference zip's
 * `src/layouts.ts` (portrait EN/FA × 3 layers, landscape EN/FA alpha,
 * landscape symbol layer for both languages).
 */

/* ================================================================== */
/*  1. PORTRAIT ENGLISH (Standard Android 10u x 5 rows)               */
/* ================================================================== */

private val PORTRAIT_EN_ALPHA = LayoutSpec(
    cols = 10,
    rows = listOf(
        RowDef(
            keys = listOf(
                symKey("d1", "1", "!", "Digit1", 1f, LIGHT, 0.27f),
                symKey("d2", "2", "@", "Digit2", 1f, LIGHT, 0.27f),
                symKey("d3", "3", "#", "Digit3", 1f, LIGHT, 0.27f),
                symKey("d4", "4", "$", "Digit4", 1f, LIGHT, 0.27f),
                symKey("d5", "5", "%", "Digit5", 1f, LIGHT, 0.27f),
                symKey("d6", "6", "^", "Digit6", 1f, LIGHT, 0.27f),
                symKey("d7", "7", "&", "Digit7", 1f, LIGHT, 0.27f),
                symKey("d8", "8", "*", "Digit8", 1f, LIGHT, 0.27f),
                symKey("d9", "9", "(", "Digit9", 1f, LIGHT, 0.27f),
                symKey("d0", "0", ")", "Digit0", 1f, LIGHT, 0.27f),
            ),
        ),
        RowDef(keys = "qwertyuiop".map { enLetter(it.toString()) }),
        RowDef(offsetU = 0.5f, keys = "asdfghjkl".map { enLetter(it.toString()) }),
        RowDef(
            keys = listOf(
                actKey("shift_p", "⇧", KeyAction.SHIFT, 1.5f, DARK, 0.36f, "ShiftLeft"),
            ) + "zxcvbnm".map { enLetter(it.toString()) } + listOf(
                actKey("bksp_p", "⌫", KeyAction.BACKSPACE, 1.5f, ORANGE, 0.34f, "Backspace"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("sym_p", "?123", KeyAction.LAYER_SYM1, 1.5f, DARK, 0.25f),
                actKey("lang_p", "🌐", KeyAction.LANG, 1.25f, BLUE, 0.32f),
                symKey("comma_p", ",", null, "Comma", 1f, LIGHT, 0.34f),
                KeyDef(
                    id = "space_p",
                    physCode = "Space",
                    label = "English",
                    char = " ",
                    shiftChar = " ",
                    w = 3.75f,
                    look = PURPLE,
                    fontSize = 0.26f,
                    action = KeyAction.CHAR,
                ),
                symKey("dot_p", ".", null, "Period", 1f, LIGHT, 0.34f),
                actKey("enter_p", "↵", KeyAction.ENTER, 1.5f, GREEN, 0.38f, "Enter"),
            ),
        ),
    ),
)

private val PORTRAIT_EN_SYM1 = LayoutSpec(
    cols = 10,
    rows = listOf(
        RowDef(
            keys = "1234567890".map { symKey("s1_$it", it.toString(), null, "Digit$it", 1f, LIGHT, 0.3f) },
        ),
        RowDef(
            keys = listOf(
                symKey("s1_at", "@"), symKey("s1_hash", "#"), symKey("s1_dlr", "$"),
                symKey("s1_und", "_"), symKey("s1_amp", "&"), symKey("s1_min", "-"),
                symKey("s1_pls", "+"), symKey("s1_lp", "("), symKey("s1_rp", ")"),
                symKey("s1_sl", "/"),
            ),
        ),
        RowDef(
            offsetU = 0.5f,
            keys = listOf(
                symKey("s1_ast", "*"), symKey("s1_dq", "\""), symKey("s1_sq", "'"),
                symKey("s1_col", ":"), symKey("s1_sc", ";"), symKey("s1_exc", "!"),
                symKey("s1_q", "?"), symKey("s1_pct", "%"), symKey("s1_eq", "="),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("to_sym2", "=\\<", KeyAction.LAYER_SYM2, 1.5f, DARK, 0.24f),
                symKey("s1_tilde", "~"), symKey("s1_bt", "`"), symKey("s1_pipe", "|"),
                symKey("s1_lb", "["), symKey("s1_rb", "]"),
                symKey("s1_lc", "{"), symKey("s1_rc", "}"),
                actKey("bksp_s1", "⌫", KeyAction.BACKSPACE, 1.5f, ORANGE, 0.34f, "Backspace"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("to_abc1", "ABC", KeyAction.LAYER_ALPHA, 1.5f, DARK, 0.25f),
                actKey("lang_s1", "🌐", KeyAction.LANG, 1.25f, BLUE, 0.32f),
                symKey("s1_com", ",", null, "Comma", 1f, LIGHT, 0.34f),
                KeyDef(
                    id = "space_s1", physCode = "Space", label = "space",
                    char = " ", shiftChar = " ", w = 3.75f, look = PURPLE,
                    fontSize = 0.26f, action = KeyAction.CHAR,
                ),
                symKey("s1_dot", ".", null, "Period", 1f, LIGHT, 0.34f),
                actKey("enter_s1", "↵", KeyAction.ENTER, 1.5f, GREEN, 0.38f, "Enter"),
            ),
        ),
    ),
)

private val PORTRAIT_EN_SYM2 = LayoutSpec(
    cols = 10,
    rows = listOf(
        RowDef(
            keys = listOf(
                symKey("s2_eur", "€"), symKey("s2_gbp", "£"), symKey("s2_yen", "¥"),
                symKey("s2_irr", "﷼"), symKey("s2_car", "^"), symKey("s2_deg", "°"),
                symKey("s2_bul", "•"), symKey("s2_div", "÷"), symKey("s2_mul", "×"),
                symKey("s2_pm", "±"),
            ),
        ),
        RowDef(
            keys = listOf(
                symKey("s2_lt", "<"), symKey("s2_gt", ">"), symKey("s2_laq", "«"),
                symKey("s2_raq", "»"), symKey("s2_bsl", "\\"), symKey("s2_cpy", "©"),
                symKey("s2_reg", "®"), symKey("s2_tm", "™"), symKey("s2_chk", "✓"),
                symKey("s2_sec", "§"),
            ),
        ),
        RowDef(
            offsetU = 0.5f,
            keys = listOf(
                symKey("s2_l1", "←"), symKey("s2_l2", "↑"), symKey("s2_l3", "↓"),
                symKey("s2_l4", "→"), symKey("s2_em", "—"), symKey("s2_el", "…"),
                symKey("s2_inf", "∞"), symKey("s2_neq", "≠"), symKey("s2_apx", "≈"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("to_sym1", "?123", KeyAction.LAYER_SYM1, 1.5f, DARK, 0.24f),
                symKey("s2_a1", "😀", null, null, 1f, LIGHT, 0.34f),
                symKey("s2_a2", "👍", null, null, 1f, LIGHT, 0.34f),
                symKey("s2_a3", "🔥", null, null, 1f, LIGHT, 0.34f),
                symKey("s2_a4", "❤️", null, null, 1f, LIGHT, 0.34f),
                symKey("s2_a5", "✨", null, null, 1f, LIGHT, 0.34f),
                symKey("s2_a6", "🎉", null, null, 1f, LIGHT, 0.34f),
                symKey("s2_a7", "⌨️", null, null, 1f, LIGHT, 0.34f),
                actKey("bksp_s2", "⌫", KeyAction.BACKSPACE, 1.5f, ORANGE, 0.34f, "Backspace"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("to_abc2", "ABC", KeyAction.LAYER_ALPHA, 1.5f, DARK, 0.25f),
                actKey("lang_s2", "🌐", KeyAction.LANG, 1.25f, BLUE, 0.32f),
                symKey("s2_com", ",", null, "Comma", 1f, LIGHT, 0.34f),
                KeyDef(
                    id = "space_s2", physCode = "Space", label = "space",
                    char = " ", shiftChar = " ", w = 3.75f, look = PURPLE,
                    fontSize = 0.26f, action = KeyAction.CHAR,
                ),
                symKey("s2_dot", ".", null, "Period", 1f, LIGHT, 0.34f),
                actKey("enter_s2", "↵", KeyAction.ENTER, 1.5f, GREEN, 0.38f, "Enter"),
            ),
        ),
    ),
)

/* ================================================================== */
/*  2. PORTRAIT PERSIAN (Standard Android FA 12u x 5 rows)            */
/* ================================================================== */

private val PORTRAIT_FA_ALPHA = LayoutSpec(
    cols = 12,
    rows = listOf(
        RowDef(
            keys = listOf(
                symKey("fa_min", "-", "_", "Minus", 1f, LIGHT, 0.28f),
                symKey("fa_1", "۱", "!", "Digit1", 1f, LIGHT, 0.29f),
                symKey("fa_2", "۲", "@", "Digit2", 1f, LIGHT, 0.29f),
                symKey("fa_3", "۳", "#", "Digit3", 1f, LIGHT, 0.29f),
                symKey("fa_4", "۴", "﷼", "Digit4", 1f, LIGHT, 0.29f),
                symKey("fa_5", "۵", "٪", "Digit5", 1f, LIGHT, 0.29f),
                symKey("fa_6", "۶", "×", "Digit6", 1f, LIGHT, 0.29f),
                symKey("fa_7", "۷", "،", "Digit7", 1f, LIGHT, 0.29f),
                symKey("fa_8", "۸", "*", "Digit8", 1f, LIGHT, 0.29f),
                symKey("fa_9", "۹", ")", "Digit9", 1f, LIGHT, 0.29f),
                symKey("fa_0", "۰", "(", "Digit0", 1f, LIGHT, 0.29f),
                symKey("fa_qmark", "؟", "!", "Slash", 1f, LIGHT, 0.3f),
            ),
        ),
        RowDef(
            keys = listOf(
                faLetter("zad", "ض", "ً", "KeyQ"),
                faLetter("sad", "ص", "ٌ", "KeyW"),
                faLetter("se", "ث", "ٍ", "KeyE"),
                faLetter("qaf", "ق", "﷼", "KeyR"),
                faLetter("fe", "ف", "؛", "KeyT"),
                faLetter("qeyn", "غ", "،", "KeyY"),
                faLetter("eyn", "ع", "«", "KeyU"),
                faLetter("he", "ه", "»", "KeyI"),
                faLetter("khe", "خ", "]", "KeyO"),
                faLetter("ha", "ح", "[", "KeyP"),
                faLetter("jim", "ج", "}", "BracketLeft"),
                faLetter("che", "چ", "{", "BracketRight"),
            ),
        ),
        RowDef(
            offsetU = 0.5f,
            keys = listOf(
                faLetter("shin", "ش", "َ", "KeyA"),
                faLetter("sin", "س", "ُ", "KeyS"),
                faLetter("ye", "ی", "ئ", "KeyD"),
                faLetter("be", "ب", "ِ", "KeyF"),
                faLetter("lam", "ل", "ّ", "KeyG"),
                faLetter("alef", "ا", "آ", "KeyH"),
                faLetter("te", "ت", "أ", "KeyJ"),
                faLetter("nun", "ن", "إ", "KeyK"),
                faLetter("mim", "م", "ء", "KeyL"),
                faLetter("kaf", "ک", ":", "Semicolon"),
                faLetter("gaf", "گ", "؛", "Quote"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("shift_fa_p", "⇧", KeyAction.SHIFT, 1.5f, DARK, 0.36f, "ShiftLeft"),
                faLetter("za", "ظ", "ك", "KeyZ"),
                faLetter("ta", "ط", "ـ", "KeyX"),
                faLetter("ze", "ز", "ژ", "KeyC"),
                faLetter("zhe", "ژ", "ؤ", "KeyV"),
                faLetter("re", "ر", "ؤ", "KeyB"),
                faLetter("zal", "ذ", "ة", "KeyN"),
                faLetter("dal", "د", "ي", "KeyM"),
                faLetter("pe", "پ", "«", "Backslash"),
                faLetter("vav", "و", "ؤ", "Comma"),
                actKey("bksp_fa_p", "⌫", KeyAction.BACKSPACE, 1.5f, ORANGE, 0.34f, "Backspace"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("sym_fa_p", "۱۲۳", KeyAction.LAYER_SYM1, 1.75f, DARK, 0.27f),
                actKey("lang_fa_p", "🌐", KeyAction.LANG, 1.25f, BLUE, 0.32f),
                KeyDef(
                    id = "zwnj_fa_p", label = "ف‌ن",
                    char = "\u200C", shiftChar = "\u200C",
                    w = 1f, look = DARK, fontSize = 0.23f, action = KeyAction.CHAR,
                ),
                KeyDef(
                    id = "space_fa_p", physCode = "Space", label = "فارسی",
                    char = " ", shiftChar = " ", w = 4f, look = PURPLE,
                    fontSize = 0.28f, action = KeyAction.CHAR,
                ),
                symKey("fa_com", "،", null, null, 1f, LIGHT, 0.36f),
                symKey("fa_dot", ".", null, "Period", 1f, LIGHT, 0.36f),
                actKey("enter_fa_p", "↵", KeyAction.ENTER, 2f, GREEN, 0.38f, "Enter"),
            ),
        ),
    ),
)

private val PORTRAIT_FA_SYM1 = LayoutSpec(
    cols = 12,
    rows = listOf(
        RowDef(
            keys = listOf(symKey("fs1_min", "-")) +
                "۱۲۳۴۵۶۷۸۹۰".mapIndexed { i, d ->
                    symKey("fs1_d$i", d.toString(), null, "Digit${(i + 1) % 10}", 1f, LIGHT, 0.3f)
                } +
                listOf(symKey("fs1_eq", "=")),
        ),
        RowDef(
            keys = listOf(
                symKey("fs1_at", "@"), symKey("fs1_hash", "#"), symKey("fs1_irr", "﷼"),
                symKey("fs1_pct", "٪"), symKey("fs1_und", "_"), symKey("fs1_amp", "&"),
                symKey("fs1_pls", "+"), symKey("fs1_lp", ")"), symKey("fs1_rp", "("),
                symKey("fs1_sl", "/"), symKey("fs1_laq", "«"), symKey("fs1_raq", "»"),
            ),
        ),
        RowDef(
            offsetU = 0.5f,
            keys = listOf(
                symKey("fs1_ast", "*"), symKey("fs1_dq", "\""), symKey("fs1_sq", "'"),
                symKey("fs1_col", ":"), symKey("fs1_fsc", "؛"), symKey("fs1_exc", "!"),
                symKey("fs1_fq", "؟"), symKey("fs1_mul", "×"), symKey("fs1_div", "÷"),
                symKey("fs1_rb", "]"), symKey("fs1_lb", "["),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("to_fsym2", "=\\<", KeyAction.LAYER_SYM2, 1.5f, DARK, 0.24f),
                symKey("fs1_dia1", "َ", null, null, 1f, LIGHT, 0.38f),
                symKey("fs1_dia2", "ُ", null, null, 1f, LIGHT, 0.38f),
                symKey("fs1_dia3", "ِ", null, null, 1f, LIGHT, 0.38f),
                symKey("fs1_dia4", "ّ", null, null, 1f, LIGHT, 0.38f),
                symKey("fs1_dia5", "ً", null, null, 1f, LIGHT, 0.38f),
                symKey("fs1_dia6", "آ", null, null, 1f, LIGHT, 0.34f),
                symKey("fs1_dia7", "ئ", null, null, 1f, LIGHT, 0.34f),
                symKey("fs1_dia8", "ؤ", null, null, 1f, LIGHT, 0.34f),
                symKey("fs1_dia9", "ء", null, null, 1f, LIGHT, 0.34f),
                actKey("bksp_fs1", "⌫", KeyAction.BACKSPACE, 1.5f, ORANGE, 0.34f, "Backspace"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("to_fa_abc1", "ابج", KeyAction.LAYER_ALPHA, 1.75f, DARK, 0.27f),
                actKey("lang_fs1", "🌐", KeyAction.LANG, 1.25f, BLUE, 0.32f),
                KeyDef(
                    id = "zwnj_fs1", label = "ف‌ن",
                    char = "\u200C", shiftChar = "\u200C",
                    w = 1f, look = DARK, fontSize = 0.23f, action = KeyAction.CHAR,
                ),
                KeyDef(
                    id = "space_fs1", physCode = "Space", label = "فاصله",
                    char = " ", shiftChar = " ", w = 4f, look = PURPLE,
                    fontSize = 0.28f, action = KeyAction.CHAR,
                ),
                symKey("fs1_com", "،", null, null, 1f, LIGHT, 0.36f),
                symKey("fs1_dot", ".", null, "Period", 1f, LIGHT, 0.36f),
                actKey("enter_fs1", "↵", KeyAction.ENTER, 2f, GREEN, 0.38f, "Enter"),
            ),
        ),
    ),
)

private val PORTRAIT_FA_SYM2 = LayoutSpec(
    cols = 12,
    rows = listOf(
        RowDef(
            keys = listOf(
                symKey("fs2_0", "€"), symKey("fs2_1", "$"), symKey("fs2_2", "£"),
                symKey("fs2_3", "¥"), symKey("fs2_4", "^"), symKey("fs2_5", "°"),
                symKey("fs2_6", "•"), symKey("fs2_7", "~"), symKey("fs2_8", "|"),
                symKey("fs2_9", "\\"), symKey("fs2_10", "{"), symKey("fs2_11", "}"),
            ),
        ),
        RowDef(
            keys = listOf(
                symKey("fs2_a0", "<"), symKey("fs2_a1", ">"), symKey("fs2_a2", "±"),
                symKey("fs2_a3", "≠"), symKey("fs2_a4", "≈"), symKey("fs2_a5", "∞"),
                symKey("fs2_a6", "—"), symKey("fs2_a7", "…"), symKey("fs2_a8", "©"),
                symKey("fs2_a9", "®"), symKey("fs2_a10", "™"), symKey("fs2_a11", "✓"),
            ),
        ),
        RowDef(
            offsetU = 0.5f,
            keys = listOf(
                symKey("fs2_e0", "😀", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e1", "😂", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e2", "❤️", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e3", "🔥", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e4", "👍", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e5", "🙏", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e6", "✨", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e7", "🎉", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e8", "⌨️", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e9", "🚀", null, null, 1f, LIGHT, 0.34f),
                symKey("fs2_e10", "🌹", null, null, 1f, LIGHT, 0.34f),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("to_fsym1", "۱۲۳", KeyAction.LAYER_SYM1, 1.5f, DARK, 0.25f),
            ) + "123456789".map { symKey("fs2_en$it", it.toString(), null, null, 1f, LIGHT, 0.3f) } +
                listOf(actKey("bksp_fs2", "⌫", KeyAction.BACKSPACE, 1.5f, ORANGE, 0.34f, "Backspace")),
        ),
        RowDef(
            keys = listOf(
                actKey("to_fa_abc2", "ابج", KeyAction.LAYER_ALPHA, 1.75f, DARK, 0.27f),
                actKey("lang_fs2", "🌐", KeyAction.LANG, 1.25f, BLUE, 0.32f),
                symKey("fs2_en0", "0", null, null, 1f, LIGHT, 0.3f),
                KeyDef(
                    id = "space_fs2", physCode = "Space", label = "فاصله",
                    char = " ", shiftChar = " ", w = 4f, look = PURPLE,
                    fontSize = 0.28f, action = KeyAction.CHAR,
                ),
                symKey("fs2_com", "،", null, null, 1f, LIGHT, 0.36f),
                symKey("fs2_dot", ".", null, "Period", 1f, LIGHT, 0.36f),
                actKey("enter_fs2", "↵", KeyAction.ENTER, 2f, GREEN, 0.38f, "Enter"),
            ),
        ),
    ),
)

/* ================================================================== */
/*  3. LANDSCAPE ENGLISH (Rotated Wide 16u x 5 rows, Inverted-T!)     */
/* ================================================================== */

private val LANDSCAPE_EN_ALPHA = LayoutSpec(
    cols = 16,
    rows = listOf(
        RowDef(
            keys = listOf(
                actKey("l_esc", "esc", KeyAction.ESCAPE, 1f, RED, 0.22f, "Escape"),
                symKey("l_bq", "`", "~", "Backquote", 1f, LIGHT, 0.25f),
                symKey("l_1", "1", "!", "Digit1", 1f, LIGHT, 0.25f),
                symKey("l_2", "2", "@", "Digit2", 1f, LIGHT, 0.25f),
                symKey("l_3", "3", "#", "Digit3", 1f, LIGHT, 0.25f),
                symKey("l_4", "4", "$", "Digit4", 1f, LIGHT, 0.25f),
                symKey("l_5", "5", "%", "Digit5", 1f, LIGHT, 0.25f),
                symKey("l_6", "6", "^", "Digit6", 1f, LIGHT, 0.25f),
                symKey("l_7", "7", "&", "Digit7", 1f, LIGHT, 0.25f),
                symKey("l_8", "8", "*", "Digit8", 1f, LIGHT, 0.25f),
                symKey("l_9", "9", "(", "Digit9", 1f, LIGHT, 0.25f),
                symKey("l_0", "0", ")", "Digit0", 1f, LIGHT, 0.25f),
                symKey("l_min", "-", "_", "Minus", 1f, LIGHT, 0.25f),
                symKey("l_eq", "=", "+", "Equal", 1f, LIGHT, 0.25f),
                actKey("l_bksp", "⌫ back", KeyAction.BACKSPACE, 2f, ORANGE, 0.24f, "Backspace"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("l_tab", "tab", KeyAction.TAB, 1.5f, DARK, 0.23f, "Tab"),
            ) + "qwertyuiop".map { enLetter(it.toString()).copy(fontSize = 0.3f) } + listOf(
                symKey("l_lb", "[", "{", "BracketLeft", 1f, LIGHT, 0.25f),
                symKey("l_rb", "]", "}", "BracketRight", 1f, LIGHT, 0.25f),
                symKey("l_bs", "\\", "|", "Backslash", 1.5f, LIGHT, 0.25f),
                actKey("l_del", "del", KeyAction.DELETE, 1f, DARK, 0.21f, "Delete"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("l_caps", "caps", KeyAction.CAPS, 1.75f, DARK, 0.22f, "CapsLock"),
            ) + "asdfghjkl".map { enLetter(it.toString()).copy(fontSize = 0.3f) } + listOf(
                symKey("l_sc", ";", ":", "Semicolon", 1f, LIGHT, 0.25f),
                symKey("l_qt", "'", "\"", "Quote", 1f, LIGHT, 0.25f),
                actKey("l_ent", "enter", KeyAction.ENTER, 2.25f, GREEN, 0.25f, "Enter"),
                actKey("l_home", "home", KeyAction.HOME, 1f, DARK, 0.19f, "Home"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("l_shl", "shift", KeyAction.SHIFT, 2.25f, DARK, 0.24f, "ShiftLeft"),
            ) + "zxcvbnm".map { enLetter(it.toString()).copy(fontSize = 0.3f) } + listOf(
                symKey("l_cm", ",", "<", "Comma", 1f, LIGHT, 0.25f),
                symKey("l_pd", ".", ">", "Period", 1f, LIGHT, 0.25f),
                symKey("l_sl", "/", "?", "Slash", 1f, LIGHT, 0.25f),
                actKey("l_shr", "shift", KeyAction.SHIFT, 1.75f, DARK, 0.23f, "ShiftRight"),
                actKey("l_up", "↑", KeyAction.UP, 1f, BLUE, 0.34f, "ArrowUp"),
                actKey("l_end", "end", KeyAction.END, 1f, DARK, 0.2f, "End"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("l_sym", "?123", KeyAction.LAYER_SYM1, 1.25f, DARK, 0.22f),
                actKey("l_lang", "🌐", KeyAction.LANG, 1.25f, BLUE, 0.29f),
                actKey("l_ctrl1", "ctrl", KeyAction.NOOP, 1.25f, DARK, 0.22f, "ControlLeft"),
                KeyDef(
                    id = "l_space", physCode = "Space", label = "English",
                    char = " ", shiftChar = " ", w = 6.25f, look = PURPLE,
                    fontSize = 0.26f, action = KeyAction.CHAR,
                ),
                actKey("l_alt", "alt", KeyAction.NOOP, 1f, DARK, 0.21f, "AltRight"),
                actKey("l_fn", "fn", KeyAction.NOOP, 1f, DARK, 0.21f),
                actKey("l_ctrl2", "ctrl", KeyAction.NOOP, 1f, DARK, 0.2f, "ControlRight"),
                actKey("l_left", "←", KeyAction.LEFT, 1f, BLUE, 0.34f, "ArrowLeft"),
                actKey("l_down", "↓", KeyAction.DOWN, 1f, BLUE, 0.34f, "ArrowDown"),
                actKey("l_right", "→", KeyAction.RIGHT, 1f, BLUE, 0.34f, "ArrowRight"),
            ),
        ),
    ),
)

/* ================================================================== */
/*  4. LANDSCAPE PERSIAN (Rotated Full ISIRI 9147 16u x 5 rows!)      */
/* ================================================================== */

private val LANDSCAPE_FA_ALPHA = LayoutSpec(
    cols = 16,
    rows = listOf(
        RowDef(
            keys = listOf(
                actKey("lf_esc", "esc", KeyAction.ESCAPE, 1f, RED, 0.22f, "Escape"),
                symKey("lf_div", "÷", "×", "Backquote", 1f, LIGHT, 0.27f),
                symKey("lf_1", "۱", "!", "Digit1", 1f, LIGHT, 0.26f),
                symKey("lf_2", "۲", "٬", "Digit2", 1f, LIGHT, 0.26f),
                symKey("lf_3", "۳", "٫", "Digit3", 1f, LIGHT, 0.26f),
                symKey("lf_4", "۴", "﷼", "Digit4", 1f, LIGHT, 0.26f),
                symKey("lf_5", "۵", "٪", "Digit5", 1f, LIGHT, 0.26f),
                symKey("lf_6", "۶", "×", "Digit6", 1f, LIGHT, 0.26f),
                symKey("lf_7", "۷", "،", "Digit7", 1f, LIGHT, 0.26f),
                symKey("lf_8", "۸", "*", "Digit8", 1f, LIGHT, 0.26f),
                symKey("lf_9", "۹", ")", "Digit9", 1f, LIGHT, 0.26f),
                symKey("lf_0", "۰", "(", "Digit0", 1f, LIGHT, 0.26f),
                symKey("lf_min", "-", "_", "Minus", 1f, LIGHT, 0.26f),
                symKey("lf_eq", "=", "+", "Equal", 1f, LIGHT, 0.26f),
                actKey("lf_bksp", "⌫ back", KeyAction.BACKSPACE, 2f, ORANGE, 0.24f, "Backspace"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("lf_tab", "tab", KeyAction.TAB, 1.5f, DARK, 0.23f, "Tab"),
                faLetter("lq", "ض", "ً", "KeyQ", 1f, 0.3f),
                faLetter("lw", "ص", "ٌ", "KeyW", 1f, 0.3f),
                faLetter("le", "ث", "ٍ", "KeyE", 1f, 0.3f),
                faLetter("lr", "ق", "﷼", "KeyR", 1f, 0.3f),
                faLetter("lt", "ف", "؛", "KeyT", 1f, 0.3f),
                faLetter("ly", "غ", "،", "KeyY", 1f, 0.3f),
                faLetter("lu", "ع", "«", "KeyU", 1f, 0.3f),
                faLetter("li", "ه", "»", "KeyI", 1f, 0.3f),
                faLetter("lo", "خ", "]", "KeyO", 1f, 0.3f),
                faLetter("lp", "ح", "[", "KeyP", 1f, 0.3f),
                faLetter("lj", "ج", "}", "BracketLeft", 1f, 0.3f),
                faLetter("lc", "چ", "{", "BracketRight", 1f, 0.3f),
                faLetter("lpe", "پ", "|", "Backslash", 1.5f, 0.3f),
                actKey("lf_del", "del", KeyAction.DELETE, 1f, DARK, 0.21f, "Delete"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("lf_caps", "caps", KeyAction.CAPS, 1.75f, DARK, 0.22f, "CapsLock"),
                faLetter("la", "ش", "َ", "KeyA", 1f, 0.3f),
                faLetter("ls", "س", "ُ", "KeyS", 1f, 0.3f),
                faLetter("ld", "ی", "ئ", "KeyD", 1f, 0.3f),
                faLetter("lf", "ب", "ِ", "KeyF", 1f, 0.3f),
                faLetter("lg", "ل", "ّ", "KeyG", 1f, 0.3f),
                faLetter("lh", "ا", "آ", "KeyH", 1f, 0.3f),
                faLetter("lj2", "ت", "أ", "KeyJ", 1f, 0.3f),
                faLetter("lk", "ن", "إ", "KeyK", 1f, 0.3f),
                faLetter("ll", "م", "ء", "KeyL", 1f, 0.3f),
                faLetter("lsc", "ک", ":", "Semicolon", 1f, 0.3f),
                faLetter("lqt", "گ", "؛", "Quote", 1f, 0.3f),
                actKey("lf_ent", "enter", KeyAction.ENTER, 2.25f, GREEN, 0.25f, "Enter"),
                actKey("lf_home", "home", KeyAction.HOME, 1f, DARK, 0.19f, "Home"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("lf_shl", "shift", KeyAction.SHIFT, 2.25f, DARK, 0.24f, "ShiftLeft"),
                faLetter("lz", "ظ", "ك", "KeyZ", 1f, 0.3f),
                faLetter("lx", "ط", "ـ", "KeyX", 1f, 0.3f),
                faLetter("lc2", "ز", "ژ", "KeyC", 1f, 0.3f),
                faLetter("lzh", "ژ", "ؤ", "KeyV", 1f, 0.3f),
                faLetter("lb", "ر", "ؤ", "KeyB", 1f, 0.3f),
                faLetter("ln", "ذ", "ة", "KeyN", 1f, 0.3f),
                faLetter("lm", "د", "ي", "KeyM", 1f, 0.3f),
                faLetter("lyh", "ئ", "ء", "Comma", 1f, 0.3f),
                faLetter("lv", "و", "ؤ", "Period", 1f, 0.3f),
                symKey("lf_dot", ".", "؟", "Slash", 1f, LIGHT, 0.28f),
                actKey("lf_shr", "shift", KeyAction.SHIFT, 1.75f, DARK, 0.23f, "ShiftRight"),
                actKey("lf_up", "↑", KeyAction.UP, 1f, BLUE, 0.34f, "ArrowUp"),
                actKey("lf_end", "end", KeyAction.END, 1f, DARK, 0.2f, "End"),
            ),
        ),
        RowDef(
            keys = listOf(
                actKey("lf_sym", "۱۲۳", KeyAction.LAYER_SYM1, 1.25f, DARK, 0.23f),
                actKey("lf_lang", "🌐", KeyAction.LANG, 1.25f, BLUE, 0.29f),
                symKey("lf_com", "،", "؛", null, 1.25f, LIGHT, 0.32f),
                KeyDef(
                    id = "lf_space", physCode = "Space", label = "فارسی",
                    char = " ", shiftChar = " ", w = 6.25f, look = PURPLE,
                    fontSize = 0.28f, action = KeyAction.CHAR,
                ),
                KeyDef(
                    id = "lf_zwnj", label = "نیم‌فاصله",
                    char = "\u200C", shiftChar = "\u200C",
                    w = 1.75f, look = DARK, fontSize = 0.21f, action = KeyAction.CHAR,
                ),
                symKey("lf_qm", "؟", "!", null, 1.25f, LIGHT, 0.3f),
                actKey("lf_left", "←", KeyAction.LEFT, 1f, BLUE, 0.34f, "ArrowLeft"),
                actKey("lf_down", "↓", KeyAction.DOWN, 1f, BLUE, 0.34f, "ArrowDown"),
                actKey("lf_right", "→", KeyAction.RIGHT, 1f, BLUE, 0.34f, "ArrowRight"),
            ),
        ),
    ),
)

/* ================================================================== */
/*  5. LANDSCAPE SYMBOLS (16u x 5 rows for both EN & FA)              */
/* ================================================================== */

private fun makeLandscapeSym(lang: Lang): LayoutSpec {
    val isFa = lang == Lang.FA
    val digits = if (isFa) "۱۲۳۴۵۶۷۸۹۰".toList() else "1234567890".toList()
    return LayoutSpec(
        cols = 16,
        rows = listOf(
            RowDef(
                keys = listOf(
                    actKey("ls_esc", "esc", KeyAction.ESCAPE, 1f, RED, 0.22f, "Escape"),
                    symKey("ls_0", "€"),
                ) +
                    digits.mapIndexed { i, d ->
                        symKey("ls_d$i", d.toString(), null, "Digit${(i + 1) % 10}", 1f, LIGHT, 0.28f)
                    } +
                    listOf(
                        symKey("ls_m", "±"),
                        symKey("ls_e", "≠"),
                        actKey("ls_bksp", "⌫ back", KeyAction.BACKSPACE, 2f, ORANGE, 0.24f, "Backspace"),
                    ),
            ),
            RowDef(
                keys = listOf(
                    actKey("ls_tab", "tab", KeyAction.TAB, 1.5f, DARK, 0.23f, "Tab"),
                ) +
                    "@#$%&-+()/".mapIndexed { i, c -> symKey("ls_r1_$i", c.toString()) } +
                    listOf(
                        symKey("ls_r1_10", "«"),
                        symKey("ls_r1_11", "»"),
                        symKey("ls_r1_12", "﷼", null, null, 1.5f, LIGHT, 0.26f),
                        actKey("ls_del", "del", KeyAction.DELETE, 1f, DARK, 0.21f, "Delete"),
                    ),
            ),
            RowDef(
                keys = listOf(
                    actKey("ls_back1", if (isFa) "ابج" else "ABC", KeyAction.LAYER_ALPHA, 1.75f, DARK, 0.23f),
                ) +
                    "*\"':;!?~^°".mapIndexed { i, c -> symKey("ls_r2_$i", c.toString()) } +
                    listOf(
                        symKey("ls_r2_10", "…"),
                        actKey("ls_ent", "enter", KeyAction.ENTER, 2.25f, GREEN, 0.25f, "Enter"),
                        actKey("ls_home", "home", KeyAction.HOME, 1f, DARK, 0.19f, "Home"),
                    ),
            ),
            RowDef(
                keys = listOf(
                    actKey("ls_back2", if (isFa) "ابج" else "ABC", KeyAction.LAYER_ALPHA, 2.25f, DARK, 0.23f),
                ) +
                    listOf("😀", "😂", "❤️", "🔥", "👍", "✨", "🎉", "🙏", "⌨️", "🚀")
                        .mapIndexed { i, em -> symKey("ls_em_$i", em, null, null, 1f, LIGHT, 0.31f) } +
                    listOf(
                        symKey("ls_r3_10", "✓", null, null, 1.75f, DARK, 0.28f),
                        actKey("ls_up", "↑", KeyAction.UP, 1f, BLUE, 0.34f, "ArrowUp"),
                        actKey("ls_end", "end", KeyAction.END, 1f, DARK, 0.2f, "End"),
                    ),
            ),
            RowDef(
                keys = listOf(
                    actKey("ls_abc", if (isFa) "ابج" else "ABC", KeyAction.LAYER_ALPHA, 1.25f, DARK, 0.23f),
                    actKey("ls_lang", "🌐", KeyAction.LANG, 1.25f, BLUE, 0.29f),
                    symKey("ls_com", if (isFa) "،" else ",", null, null, 1.25f, LIGHT, 0.32f),
                    KeyDef(
                        id = "ls_space", physCode = "Space",
                        label = if (isFa) "فارسی" else "English",
                        char = " ", shiftChar = " ", w = 6.25f, look = PURPLE,
                        fontSize = 0.26f, action = KeyAction.CHAR,
                    ),
                    symKey("ls_dot", ".", null, null, 1f, LIGHT, 0.32f),
                    symKey("ls_lb", "["),
                    symKey("ls_rb", "]"),
                    actKey("ls_left", "←", KeyAction.LEFT, 1f, BLUE, 0.34f, "ArrowLeft"),
                    actKey("ls_down", "↓", KeyAction.DOWN, 1f, BLUE, 0.34f, "ArrowDown"),
                    actKey("ls_right", "→", KeyAction.RIGHT, 1f, BLUE, 0.34f, "ArrowRight"),
                ),
            ),
        ),
    )
}

private val LANDSCAPE_EN_SYM = makeLandscapeSym(Lang.EN)
private val LANDSCAPE_FA_SYM = makeLandscapeSym(Lang.FA)

/** Registry of every layout (used by the validation test). */
fun allPhoneLayouts(): Map<String, LayoutSpec> = linkedMapOf(
    "portrait_en_alpha" to PORTRAIT_EN_ALPHA,
    "portrait_en_sym1" to PORTRAIT_EN_SYM1,
    "portrait_en_sym2" to PORTRAIT_EN_SYM2,
    "portrait_fa_alpha" to PORTRAIT_FA_ALPHA,
    "portrait_fa_sym1" to PORTRAIT_FA_SYM1,
    "portrait_fa_sym2" to PORTRAIT_FA_SYM2,
    "landscape_en_alpha" to LANDSCAPE_EN_ALPHA,
    "landscape_fa_alpha" to LANDSCAPE_FA_ALPHA,
    "landscape_en_sym" to LANDSCAPE_EN_SYM,
    "landscape_fa_sym" to LANDSCAPE_FA_SYM,
)

fun getLayout(orientation: Orientation, lang: Lang, layer: Layer): LayoutSpec = when (orientation) {
    Orientation.PORTRAIT -> when (lang) {
        Lang.EN -> when (layer) {
            Layer.SYM1 -> PORTRAIT_EN_SYM1
            Layer.SYM2 -> PORTRAIT_EN_SYM2
            Layer.ALPHA -> PORTRAIT_EN_ALPHA
        }
        Lang.FA -> when (layer) {
            Layer.SYM1 -> PORTRAIT_FA_SYM1
            Layer.SYM2 -> PORTRAIT_FA_SYM2
            Layer.ALPHA -> PORTRAIT_FA_ALPHA
        }
    }
    Orientation.LANDSCAPE -> when (layer) {
        Layer.ALPHA -> if (lang == Lang.FA) LANDSCAPE_FA_ALPHA else LANDSCAPE_EN_ALPHA
        else -> if (lang == Lang.FA) LANDSCAPE_FA_SYM else LANDSCAPE_EN_SYM
    }
}
