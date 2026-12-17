package com.beghabokhosh.keytv.layout

/**
 * Byte-for-byte port of the web app's four reference layouts
 * (TV_EN_ALPHA, TV_EN_SYM, TV_FA_ALPHA, TV_FA_SYM) plus the two quick-chip
 * sets. Ids, widths, colours, font sizes and labels are identical to
 * `src/layouts.ts`.
 */

// ---------------------------------------------------------------------------
// ANDROID TV — ENGLISH ALPHA (13.0u × 5 rows)
// ---------------------------------------------------------------------------
val TV_EN_ALPHA: LayoutDef = LayoutDef(
    cols = 13,
    rows = listOf(
        // 11 × 1u + 2u = 13.0u
        listOf(
            k("tv_1", "1", sub = "!", char = "1", shiftChar = "!", code = "Digit1"),
            k("tv_2", "2", sub = "@", char = "2", shiftChar = "@", code = "Digit2"),
            k("tv_3", "3", sub = "#", char = "3", shiftChar = "#", code = "Digit3"),
            k("tv_4", "4", sub = "$", char = "4", shiftChar = "$", code = "Digit4"),
            k("tv_5", "5", sub = "%", char = "5", shiftChar = "%", code = "Digit5"),
            k("tv_6", "6", sub = "^", char = "6", shiftChar = "^", code = "Digit6"),
            k("tv_7", "7", sub = "&", char = "7", shiftChar = "&", code = "Digit7"),
            k("tv_8", "8", sub = "*", char = "8", shiftChar = "*", code = "Digit8"),
            k("tv_9", "9", sub = "(", char = "9", shiftChar = "(", code = "Digit9"),
            k("tv_0", "0", sub = ")", char = "0", shiftChar = ")", code = "Digit0"),
            k("tv_dash", "-", sub = "_", char = "-", shiftChar = "_", code = "Minus"),
            k("tv_bksp_en", "⌫ back", action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f, code = "Backspace"),
        ),
        // 11 × 1u + 2u = 13.0u
        listOf(
            enLetter("q", "KeyQ"),
            enLetter("w", "KeyW"),
            enLetter("e", "KeyE"),
            enLetter("r", "KeyR"),
            enLetter("t", "KeyT"),
            enLetter("y", "KeyY"),
            enLetter("u", "KeyU"),
            enLetter("i", "KeyI"),
            enLetter("o", "KeyO"),
            enLetter("p", "KeyP"),
            k("tv_at", "@", char = "@", color = DARK, fs = 0.3f),
            k("tv_clr_en", "clear", action = KeyAction.CLEAR, w = 2f, color = RED, fs = 0.25f),
        ),
        // 11 × 1u + 2u = 13.0u
        listOf(
            enLetter("a", "KeyA"),
            enLetter("s", "KeyS"),
            enLetter("d", "KeyD"),
            enLetter("f", "KeyF"),
            enLetter("g", "KeyG"),
            enLetter("h", "KeyH"),
            enLetter("j", "KeyJ"),
            enLetter("k", "KeyK"),
            enLetter("l", "KeyL"),
            k("tv_und", "_", char = "_", color = DARK, fs = 0.3f),
            k("tv_dot", ".", char = ".", color = DARK, fs = 0.34f, code = "Period"),
            k("tv_search_en", "↵ search", action = KeyAction.SEARCH, w = 2f, color = GREEN, fs = 0.24f),
        ),
        // 1.5 + 10 × 1u + 1.5 = 13.0u
        listOf(
            k("tv_shift_en", "⇧ shift", action = KeyAction.SHIFT, w = 1.5f, color = DARK, fs = 0.23f, code = "ShiftLeft"),
            enLetter("z", "KeyZ"),
            enLetter("x", "KeyX"),
            enLetter("c", "KeyC"),
            enLetter("v", "KeyV"),
            enLetter("b", "KeyB"),
            enLetter("n", "KeyN"),
            enLetter("m", "KeyM"),
            k("tv_comma", ",", char = ",", fs = 0.34f, code = "Comma"),
            k("tv_qmark", "?", char = "?", fs = 0.32f),
            k("tv_bang", "!", char = "!", fs = 0.32f),
            k("tv_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        // 1.5 + 1.5 + 6.25 + 1.25 + 1.25 + 1.25 = 13.0u
        listOf(
            k("tv_sym_en", "?123", action = KeyAction.LAYER_SYM, w = 1.5f, color = DARK, fs = 0.24f),
            k("tv_lang_en", "lang", action = KeyAction.LANG, w = 1.5f, color = BLUE, fs = 0.28f),
            k("tv_space_en", "English", action = KeyAction.SPACE, w = 6.25f, color = PURPLE, fs = 0.26f, code = "Space"),
            k("tv_ir_en", ".ir", char = ".ir", w = 1.25f, color = DARK, fs = 0.24f),
            k("tv_cur_l_en", "←", action = KeyAction.CURSOR_LEFT, w = 1.25f, color = BLUE, fs = 0.34f),
            k("tv_cur_r_en", "→", action = KeyAction.CURSOR_RIGHT, w = 1.25f, color = BLUE, fs = 0.34f),
        ),
    ),
)

// ---------------------------------------------------------------------------
// ANDROID TV — ENGLISH SYMBOLS (13.0u × 5 rows)
// ---------------------------------------------------------------------------
val TV_EN_SYM: LayoutDef = LayoutDef(
    cols = 13,
    rows = listOf(
        listOf(
            k("tvs_1", "1", char = "1", fs = 0.32f),
            k("tvs_2", "2", char = "2", fs = 0.32f),
            k("tvs_3", "3", char = "3", fs = 0.32f),
            k("tvs_4", "4", char = "4", fs = 0.32f),
            k("tvs_5", "5", char = "5", fs = 0.32f),
            k("tvs_6", "6", char = "6", fs = 0.32f),
            k("tvs_7", "7", char = "7", fs = 0.32f),
            k("tvs_8", "8", char = "8", fs = 0.32f),
            k("tvs_9", "9", char = "9", fs = 0.32f),
            k("tvs_0", "0", char = "0", fs = 0.32f),
            k("tvs_eq", "=", char = "=", fs = 0.32f),
            k("tvs_bksp", "⌫ back", action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f),
        ),
        listOf(
            k("tvs_at", "@", char = "@", fs = 0.3f),
            k("tvs_hash", "#", char = "#", fs = 0.3f),
            k("tvs_dol", "$", char = "$", fs = 0.3f),
            k("tvs_pct", "%", char = "%", fs = 0.3f),
            k("tvs_amp", "&", char = "&", fs = 0.3f),
            k("tvs_dash", "-", char = "-", fs = 0.34f),
            k("tvs_plus", "+", char = "+", fs = 0.32f),
            k("tvs_lp", "(", char = "(", fs = 0.32f),
            k("tvs_rp", ")", char = ")", fs = 0.32f),
            k("tvs_sl", "/", char = "/", fs = 0.32f),
            k("tvs_bsl", "\\", char = "\\", fs = 0.32f),
            k("tvs_clr", "clear", action = KeyAction.CLEAR, w = 2f, color = RED, fs = 0.25f),
        ),
        listOf(
            k("tvs_star", "*", char = "*", fs = 0.34f),
            k("tvs_dq", "\"", char = "\"", fs = 0.34f),
            k("tvs_sq", "'", char = "'", fs = 0.34f),
            k("tvs_col", ":", char = ":", fs = 0.34f),
            k("tvs_semi", ";", char = ";", fs = 0.34f),
            k("tvs_bang", "!", char = "!", fs = 0.32f),
            k("tvs_q", "?", char = "?", fs = 0.32f),
            k("tvs_lb", "[", char = "[", fs = 0.32f),
            k("tvs_rb", "]", char = "]", fs = 0.32f),
            k("tvs_lc", "{", char = "{", fs = 0.32f),
            k("tvs_rc", "}", char = "}", fs = 0.32f),
            k("tvs_srch", "↵ search", action = KeyAction.SEARCH, w = 2f, color = GREEN, fs = 0.24f),
        ),
        listOf(
            k("tvs_abc1", "ABC", action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.24f),
            k("tvs_til", "~", char = "~", fs = 0.32f),
            k("tvs_bt", "`", char = "`", fs = 0.34f),
            k("tvs_pipe", "|", char = "|", fs = 0.32f),
            k("tvs_caret", "^", char = "^", fs = 0.32f),
            k("tvs_lt", "<", char = "<", fs = 0.32f),
            k("tvs_gt", ">", char = ">", fs = 0.32f),
            k("tvs_eur", "€", char = "€", fs = 0.32f),
            k("tvs_gbp", "£", char = "£", fs = 0.32f),
            k("tvs_und", "_", char = "_", fs = 0.32f),
            k("tvs_dot", ".", char = ".", fs = 0.34f),
            k("tvs_http", "https://", char = "https://", w = 1.5f, color = DARK, fs = 0.2f),
        ),
        listOf(
            k("tvs_abc2", "ABC", action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.24f),
            k("tvs_lang", "lang", action = KeyAction.LANG, w = 1.5f, color = BLUE, fs = 0.28f),
            k("tvs_sp", "space", action = KeyAction.SPACE, w = 6.25f, color = PURPLE, fs = 0.26f),
            k("tvs_www", "www.", char = "www.", w = 1.25f, color = DARK, fs = 0.22f),
            k("tvs_cl", "←", action = KeyAction.CURSOR_LEFT, w = 1.25f, color = BLUE, fs = 0.34f),
            k("tvs_cr", "→", action = KeyAction.CURSOR_RIGHT, w = 1.25f, color = BLUE, fs = 0.34f),
        ),
    ),
)

// ---------------------------------------------------------------------------
// ANDROID TV — PERSIAN ALPHA (14.0u × 5 rows)
// ALL 32 Persian letters + آ + ئ + نیم‌فاصله without needing Shift
// ---------------------------------------------------------------------------
val TV_FA_ALPHA: LayoutDef = LayoutDef(
    cols = 14,
    rows = listOf(
        // 12 × 1u + 2u = 14.0u
        listOf(
            k("tv_fa_1", "۱", sub = "!", char = "۱", shiftChar = "!", code = "Digit1"),
            k("tv_fa_2", "۲", sub = "@", char = "۲", shiftChar = "@", code = "Digit2"),
            k("tv_fa_3", "۳", sub = "#", char = "۳", shiftChar = "#", code = "Digit3"),
            k("tv_fa_4", "۴", sub = "﷼", char = "۴", shiftChar = "﷼", code = "Digit4"),
            k("tv_fa_5", "۵", sub = "٪", char = "۵", shiftChar = "٪", code = "Digit5"),
            k("tv_fa_6", "۶", sub = "×", char = "۶", shiftChar = "×", code = "Digit6"),
            k("tv_fa_7", "۷", sub = "،", char = "۷", shiftChar = "،", code = "Digit7"),
            k("tv_fa_8", "۸", sub = "*", char = "۸", shiftChar = "*", code = "Digit8"),
            k("tv_fa_9", "۹", sub = ")", char = "۹", shiftChar = ")", code = "Digit9"),
            k("tv_fa_0", "۰", sub = "(", char = "۰", shiftChar = "(", code = "Digit0"),
            faLetter("alef_mad", "آ", "أ"),
            k("tv_fa_qm", "؟", sub = "!", char = "؟", shiftChar = "!", fs = 0.34f),
            k("tv_bksp_fa", "⌫ حذف", action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f, code = "Backspace"),
        ),
        // 12 × 1u + 2u = 14.0u
        listOf(
            faLetter("zad", "ض", "ْ", "KeyQ"),
            faLetter("sad", "ص", "ٌ", "KeyW"),
            faLetter("se", "ث", "ٍ", "KeyE"),
            faLetter("qaf", "ق", "﷼", "KeyR"),
            faLetter("fe", "ف", "؛", "KeyT"),
            faLetter("qein", "غ", "،", "KeyY"),
            faLetter("ein", "ع", "«", "KeyU"),
            faLetter("he2", "ه", "»", "KeyI"),
            faLetter("khe", "خ", "]", "KeyO"),
            faLetter("he", "ح", "[", "KeyP"),
            faLetter("jim", "ج", "}", "BracketLeft"),
            faLetter("che", "چ", "{", "BracketRight"),
            k("tv_clr_fa", "پاک", action = KeyAction.CLEAR, w = 2f, color = RED, fs = 0.26f),
        ),
        // 12 × 1u + 2u = 14.0u
        listOf(
            faLetter("shin", "ش", "ؤ", "KeyA"),
            faLetter("sin", "س", "ئ", "KeyS"),
            faLetter("ye", "ی", "ي", "KeyD"),
            faLetter("be", "ب", "إ", "KeyF"),
            faLetter("lam", "ل", "أ", "KeyG"),
            faLetter("alef", "ا", "آ", "KeyH"),
            faLetter("te", "ت", "ة", "KeyJ"),
            faLetter("nun", "ن", "«", "KeyK"),
            faLetter("mim", "م", "»", "KeyL"),
            faLetter("kaf", "ک", ":", "Semicolon"),
            faLetter("gaf", "گ", "؛", "Quote"),
            faLetter("pe", "پ", "|", "Backslash"),
            k("tv_search_fa", "جستجو ↵", action = KeyAction.SEARCH, w = 2f, color = GREEN, fs = 0.24f),
        ),
        // 1.5 + 11 × 1u + 1.5 = 14.0u
        listOf(
            k("tv_shift_fa", "⇧", action = KeyAction.SHIFT, w = 1.5f, color = DARK, fs = 0.34f, code = "ShiftLeft"),
            faLetter("za", "ظ", "ك", "KeyZ"),
            faLetter("ta", "ط", "ـ", "KeyX"),
            faLetter("ze", "ز", "ژ", "KeyC"),
            faLetter("zhe", "ژ", "ؤ"),
            faLetter("re", "ر", "ً", "KeyV"),
            faLetter("zal", "ذ", "ّ", "KeyB"),
            faLetter("dal", "د", "ِ", "KeyN"),
            faLetter("hamze_y", "ئ", "ء", "KeyM"),
            faLetter("vav", "و", "ؤ", "Comma"),
            k("tv_fa_dot", ".", sub = "؟", char = ".", shiftChar = "؟", fs = 0.34f, code = "Period"),
            k("tv_fa_com", "،", sub = "؛", char = "،", shiftChar = "؛", fs = 0.34f),
            k("tv_zwnj", "نیم‌فاصله", action = KeyAction.ZWNJ, w = 1.5f, color = DARK, fs = 0.2f),
        ),
        // 1.5 + 1.5 + 1.25 + 6.25 + 1.5 + 1 + 1 = 14.0u
        listOf(
            k("tv_sym_fa", "۱۲۳", action = KeyAction.LAYER_SYM, w = 1.5f, color = DARK, fs = 0.25f),
            k("tv_lang_fa", "lang", action = KeyAction.LANG, w = 1.5f, color = BLUE, fs = 0.28f),
            k("tv_fa_ir", ".ir", char = ".ir", w = 1.25f, color = DARK, fs = 0.24f),
            k("tv_space_fa", "فارسی", action = KeyAction.SPACE, w = 6.25f, color = PURPLE, fs = 0.27f, code = "Space"),
            k("tv_fa_dcom", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
            k("tv_cur_l_fa", "←", action = KeyAction.CURSOR_LEFT, w = 1f, color = BLUE, fs = 0.34f),
            k("tv_cur_r_fa", "→", action = KeyAction.CURSOR_RIGHT, w = 1f, color = BLUE, fs = 0.34f),
        ),
    ),
)

// ---------------------------------------------------------------------------
// ANDROID TV — PERSIAN SYMBOLS & DIACRITICS (14.0u × 5 rows)
// ---------------------------------------------------------------------------
val TV_FA_SYM: LayoutDef = LayoutDef(
    cols = 14,
    rows = listOf(
        listOf(
            k("tvfs_1", "۱", char = "۱", fs = 0.34f),
            k("tvfs_2", "۲", char = "۲", fs = 0.34f),
            k("tvfs_3", "۳", char = "۳", fs = 0.34f),
            k("tvfs_4", "۴", char = "۴", fs = 0.34f),
            k("tvfs_5", "۵", char = "۵", fs = 0.34f),
            k("tvfs_6", "۶", char = "۶", fs = 0.34f),
            k("tvfs_7", "۷", char = "۷", fs = 0.34f),
            k("tvfs_8", "۸", char = "۸", fs = 0.34f),
            k("tvfs_9", "۹", char = "۹", fs = 0.34f),
            k("tvfs_0", "۰", char = "۰", fs = 0.34f),
            k("tvfs_dash", "-", char = "-", fs = 0.34f),
            k("tvfs_eq", "=", char = "=", fs = 0.34f),
            k("tvfs_bksp", "⌫ حذف", action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f),
        ),
        listOf(
            k("tvfs_at", "@", char = "@", fs = 0.3f),
            k("tvfs_hash", "#", char = "#", fs = 0.3f),
            k("tvfs_rial", "﷼", char = "﷼", fs = 0.32f),
            k("tvfs_pct", "٪", char = "٪", fs = 0.32f),
            k("tvfs_und", "_", char = "_", fs = 0.32f),
            k("tvfs_amp", "&", char = "&", fs = 0.3f),
            k("tvfs_plus", "+", char = "+", fs = 0.32f),
            k("tvfs_rp", ")", char = ")", fs = 0.32f),
            k("tvfs_lp", "(", char = "(", fs = 0.32f),
            k("tvfs_sl", "/", char = "/", fs = 0.32f),
            k("tvfs_lq", "«", char = "«", fs = 0.34f),
            k("tvfs_rq", "»", char = "»", fs = 0.34f),
            k("tvfs_clr", "پاک", action = KeyAction.CLEAR, w = 2f, color = RED, fs = 0.26f),
        ),
        listOf(
            k("tvfs_star", "*", char = "*", fs = 0.34f),
            k("tvfs_dq", "\"", char = "\"", fs = 0.34f),
            k("tvfs_sq", "'", char = "'", fs = 0.34f),
            k("tvfs_col", ":", char = ":", fs = 0.34f),
            k("tvfs_semi", "؛", char = "؛", fs = 0.34f),
            k("tvfs_bang", "!", char = "!", fs = 0.34f),
            k("tvfs_qm", "؟", char = "؟", fs = 0.34f),
            k("tvfs_mul", "×", char = "×", fs = 0.34f),
            k("tvfs_div", "÷", char = "÷", fs = 0.34f),
            k("tvfs_rb", "]", char = "]", fs = 0.32f),
            k("tvfs_lb", "[", char = "[", fs = 0.32f),
            k("tvfs_dol", "$", char = "$", fs = 0.32f),
            k("tvfs_srch", "جستجو ↵", action = KeyAction.SEARCH, w = 2f, color = GREEN, fs = 0.24f),
        ),
        listOf(
            k("tvfs_abc1", "ابج", action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.25f),
            k("tvfs_dia1", "َ", char = "َ", fs = 0.42f),
            k("tvfs_dia2", "ُ", char = "ُ", fs = 0.42f),
            k("tvfs_dia3", "ِ", char = "ِ", fs = 0.42f),
            k("tvfs_dia4", "ّ", char = "ّ", fs = 0.42f),
            k("tvfs_dia5", "ً", char = "ً", fs = 0.42f),
            k("tvfs_alefm", "آ", char = "آ", fs = 0.36f),
            k("tvfs_hamz", "ئ", char = "ئ", fs = 0.36f),
            k("tvfs_vavh", "ؤ", char = "ؤ", fs = 0.36f),
            k("tvfs_h", "ء", char = "ء", fs = 0.36f),
            k("tvfs_kash", "ـ", char = "ـ", fs = 0.36f),
            k("tvfs_dot", ".", char = ".", fs = 0.34f),
            k("tvfs_zwnj", "نیم‌فاصله", action = KeyAction.ZWNJ, w = 1.5f, color = DARK, fs = 0.2f),
        ),
        listOf(
            k("tvfs_abc2", "ابج", action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.25f),
            k("tvfs_lang", "lang", action = KeyAction.LANG, w = 1.5f, color = BLUE, fs = 0.28f),
            k("tvfs_ir", ".ir", char = ".ir", w = 1.25f, color = DARK, fs = 0.24f),
            k("tvfs_sp", "فاصله", action = KeyAction.SPACE, w = 6.25f, color = PURPLE, fs = 0.27f),
            k("tvfs_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
            k("tvfs_cl", "←", action = KeyAction.CURSOR_LEFT, w = 1f, color = BLUE, fs = 0.34f),
            k("tvfs_cr", "→", action = KeyAction.CURSOR_RIGHT, w = 1f, color = BLUE, fs = 0.34f),
        ),
    ),
)

// ---------------------------------------------------------------------------
// Quick chips — exact port of web QUICK_CHIPS
// ---------------------------------------------------------------------------
val QUICK_CHIPS_EN: List<QuickChip> = listOf(
    QuickChip("chip_com", ".com", ".com"),
    QuickChip("chip_ir", ".ir", ".ir"),
    QuickChip("chip_gmail", "@gmail.com", "@gmail.com"),
    QuickChip("chip_yt", "YouTube", "YouTube "),
    QuickChip("chip_nf", "Netflix", "Netflix "),
    QuickChip("chip_4k", "4K HDR", "4K HDR "),
)

val QUICK_CHIPS_FA: List<QuickChip> = listOf(
    QuickChip("chip_fa_ir", ".ir", ".ir"),
    QuickChip("chip_fa_com", ".com", ".com"),
    QuickChip("chip_aparat", "آپارات", "آپارات "),
    QuickChip("chip_filimo", "فیلیمو", "فیلیمو "),
    QuickChip("chip_namava", "نماوا", "نماوا "),
    QuickChip("chip_movie", "فیلم جدید", "فیلم جدید "),
)
