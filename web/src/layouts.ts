export type KeyKind =
  | "1u"
  | "1_25u"
  | "1_5u"
  | "1_75u"
  | "2u"
  | "2_25u"
  | "3_75u"
  | "4u"
  | "6_25u";

export type KeyColor = { h: number; s: number; b: number; light?: boolean };

export type TvKeyAction =
  | "shift"
  | "backspace"
  | "search"
  | "clear"
  | "space"
  | "zwnj"
  | "lang"
  | "layer_alpha"
  | "layer_sym"
  | "cursor_left"
  | "cursor_right";

export type TvKeySpec = {
  id: string;
  label: string;
  sub?: string;
  char?: string;
  shiftChar?: string;
  action?: TvKeyAction;
  code?: string;
  w: number;
  kind: KeyKind;
  color: KeyColor;
  fs?: number;
};

export type TvLayoutRow = {
  keys: TvKeySpec[];
};

export type TvLayoutDef = {
  cols: number;
  rows: TvLayoutRow[];
};

export type Lang = "en" | "fa";
export type Layer = "alpha" | "sym";

// Exact same sculpted 3D studio keycap palette as desktop & Android mobile
export const LIGHT: KeyColor = { h: 0, s: 0, b: 1.56, light: true };
export const DARK: KeyColor = { h: 0, s: 0, b: 0.42 };
export const RED: KeyColor = { h: 98, s: 2.0, b: 1.24 };
export const ORANGE: KeyColor = { h: 120, s: 2.25, b: 1.28 };
export const GREEN: KeyColor = { h: 215, s: 2.2, b: 1.1 };
export const BLUE: KeyColor = { h: 318, s: 1.85, b: 1.22 };
export const PURPLE: KeyColor = { h: 0, s: 1.28, b: 1.12 };

function widthToKind(w: number): KeyKind {
  if (Math.abs(w - 1) < 0.01) return "1u";
  if (Math.abs(w - 1.25) < 0.01) return "1_25u";
  if (Math.abs(w - 1.5) < 0.01) return "1_5u";
  if (Math.abs(w - 1.75) < 0.01) return "1_75u";
  if (Math.abs(w - 2) < 0.01) return "2u";
  if (Math.abs(w - 2.25) < 0.01) return "2_25u";
  if (Math.abs(w - 3.75) < 0.01) return "3_75u";
  if (Math.abs(w - 4) < 0.01) return "4u";
  return "6_25u";
}

function k(
  id: string,
  label: string,
  opts: {
    sub?: string;
    char?: string;
    shiftChar?: string;
    action?: TvKeyAction;
    code?: string;
    w?: number;
    color?: KeyColor;
    fs?: number;
  } = {},
): TvKeySpec {
  const w = opts.w ?? 1;
  return {
    id,
    label,
    sub: opts.sub,
    char: opts.char,
    shiftChar: opts.shiftChar,
    action: opts.action,
    code: opts.code,
    w,
    kind: widthToKind(w),
    color: opts.color ?? LIGHT,
    fs: opts.fs,
  };
}

function enLetter(ch: string, code: string): TvKeySpec {
  return k(`tv_en_${ch}`, ch, {
    char: ch,
    shiftChar: ch.toUpperCase(),
    code,
    fs: 0.34,
  });
}

function faLetter(id: string, ch: string, sub?: string, code?: string): TvKeySpec {
  return k(`tv_fa_${id}`, ch, {
    sub,
    char: ch,
    shiftChar: sub ?? ch,
    code,
    fs: 0.36,
  });
}

export const QUICK_CHIPS: Record<Lang, { id: string; label: string; insert: string }[]> = {
  en: [
    { id: "chip_com", label: ".com", insert: ".com" },
    { id: "chip_ir", label: ".ir", insert: ".ir" },
    { id: "chip_gmail", label: "@gmail.com", insert: "@gmail.com" },
    { id: "chip_yt", label: "YouTube", insert: "YouTube " },
    { id: "chip_nf", label: "Netflix", insert: "Netflix " },
    { id: "chip_4k", label: "4K HDR", insert: "4K HDR " },
  ],
  fa: [
    { id: "chip_fa_ir", label: ".ir", insert: ".ir" },
    { id: "chip_fa_com", label: ".com", insert: ".com" },
    { id: "chip_aparat", label: "آپارات", insert: "آپارات " },
    { id: "chip_filimo", label: "فیلیمو", insert: "فیلیمو " },
    { id: "chip_namava", label: "نماوا", insert: "نماوا " },
    { id: "chip_movie", label: "فیلم جدید", insert: "فیلم جدید " },
  ],
};

// ============================================================================
// ANDROID TV — ENGLISH ALPHA (13.0u × 5 rows)
// Big 10-foot sculpted keycaps optimized for D-Pad remote speed
// ============================================================================
export const TV_EN_ALPHA: TvLayoutDef = {
  cols: 13,
  rows: [
    {
      // 11 × 1u + 2u = 13.0u
      keys: [
        k("tv_1", "1", { sub: "!", char: "1", shiftChar: "!", code: "Digit1" }),
        k("tv_2", "2", { sub: "@", char: "2", shiftChar: "@", code: "Digit2" }),
        k("tv_3", "3", { sub: "#", char: "3", shiftChar: "#", code: "Digit3" }),
        k("tv_4", "4", { sub: "$", char: "4", shiftChar: "$", code: "Digit4" }),
        k("tv_5", "5", { sub: "%", char: "5", shiftChar: "%", code: "Digit5" }),
        k("tv_6", "6", { sub: "^", char: "6", shiftChar: "^", code: "Digit6" }),
        k("tv_7", "7", { sub: "&", char: "7", shiftChar: "&", code: "Digit7" }),
        k("tv_8", "8", { sub: "*", char: "8", shiftChar: "*", code: "Digit8" }),
        k("tv_9", "9", { sub: "(", char: "9", shiftChar: "(", code: "Digit9" }),
        k("tv_0", "0", { sub: ")", char: "0", shiftChar: ")", code: "Digit0" }),
        k("tv_dash", "-", { sub: "_", char: "-", shiftChar: "_", code: "Minus" }),
        k("tv_bksp_en", "⌫ back", { action: "backspace", w: 2, color: ORANGE, fs: 0.25, code: "Backspace" }),
      ],
    },
    {
      // 11 × 1u + 2u = 13.0u
      keys: [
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
        k("tv_at", "@", { char: "@", color: DARK, fs: 0.3 }),
        k("tv_clr_en", "clear", { action: "clear", w: 2, color: RED, fs: 0.25 }),
      ],
    },
    {
      // 11 × 1u + 2u = 13.0u
      keys: [
        enLetter("a", "KeyA"),
        enLetter("s", "KeyS"),
        enLetter("d", "KeyD"),
        enLetter("f", "KeyF"),
        enLetter("g", "KeyG"),
        enLetter("h", "KeyH"),
        enLetter("j", "KeyJ"),
        enLetter("k", "KeyK"),
        enLetter("l", "KeyL"),
        k("tv_und", "_", { char: "_", color: DARK, fs: 0.3 }),
        k("tv_dot", ".", { char: ".", color: DARK, fs: 0.34, code: "Period" }),
        k("tv_search_en", "↵ search", { action: "search", w: 2, color: GREEN, fs: 0.24 }),
      ],
    },
    {
      // 1.5 + 10 × 1u + 1.5 = 13.0u
      keys: [
        k("tv_shift_en", "⇧ shift", { action: "shift", w: 1.5, color: DARK, fs: 0.23, code: "ShiftLeft" }),
        enLetter("z", "KeyZ"),
        enLetter("x", "KeyX"),
        enLetter("c", "KeyC"),
        enLetter("v", "KeyV"),
        enLetter("b", "KeyB"),
        enLetter("n", "KeyN"),
        enLetter("m", "KeyM"),
        k("tv_comma", ",", { char: ",", fs: 0.34, code: "Comma" }),
        k("tv_qmark", "?", { char: "?", fs: 0.32 }),
        k("tv_bang", "!", { char: "!", fs: 0.32 }),
        k("tv_com", ".com", { char: ".com", w: 1.5, color: DARK, fs: 0.23 }),
      ],
    },
    {
      // 1.5 + 1.5 + 6.25 + 1.25 + 1.25 + 1.25 = 13.0u
      keys: [
        k("tv_sym_en", "?123", { action: "layer_sym", w: 1.5, color: DARK, fs: 0.24 }),
        k("tv_lang_en", "lang", { action: "lang", w: 1.5, color: BLUE, fs: 0.28 }),
        k("tv_space_en", "English", { action: "space", w: 6.25, color: PURPLE, fs: 0.26, code: "Space" }),
        k("tv_ir_en", ".ir", { char: ".ir", w: 1.25, color: DARK, fs: 0.24 }),
        k("tv_cur_l_en", "←", { action: "cursor_left", w: 1.25, color: BLUE, fs: 0.34 }),
        k("tv_cur_r_en", "→", { action: "cursor_right", w: 1.25, color: BLUE, fs: 0.34 }),
      ],
    },
  ],
};

// ============================================================================
// ANDROID TV — ENGLISH SYMBOLS (13.0u × 5 rows)
// ============================================================================
export const TV_EN_SYM: TvLayoutDef = {
  cols: 13,
  rows: [
    {
      keys: [
        k("tvs_1", "1", { char: "1", fs: 0.32 }),
        k("tvs_2", "2", { char: "2", fs: 0.32 }),
        k("tvs_3", "3", { char: "3", fs: 0.32 }),
        k("tvs_4", "4", { char: "4", fs: 0.32 }),
        k("tvs_5", "5", { char: "5", fs: 0.32 }),
        k("tvs_6", "6", { char: "6", fs: 0.32 }),
        k("tvs_7", "7", { char: "7", fs: 0.32 }),
        k("tvs_8", "8", { char: "8", fs: 0.32 }),
        k("tvs_9", "9", { char: "9", fs: 0.32 }),
        k("tvs_0", "0", { char: "0", fs: 0.32 }),
        k("tvs_eq", "=", { char: "=", fs: 0.32 }),
        k("tvs_bksp", "⌫ back", { action: "backspace", w: 2, color: ORANGE, fs: 0.25 }),
      ],
    },
    {
      keys: [
        k("tvs_at", "@", { char: "@", fs: 0.3 }),
        k("tvs_hash", "#", { char: "#", fs: 0.3 }),
        k("tvs_dol", "$", { char: "$", fs: 0.3 }),
        k("tvs_pct", "%", { char: "%", fs: 0.3 }),
        k("tvs_amp", "&", { char: "&", fs: 0.3 }),
        k("tvs_dash", "-", { char: "-", fs: 0.34 }),
        k("tvs_plus", "+", { char: "+", fs: 0.32 }),
        k("tvs_lp", "(", { char: "(", fs: 0.32 }),
        k("tvs_rp", ")", { char: ")", fs: 0.32 }),
        k("tvs_sl", "/", { char: "/", fs: 0.32 }),
        k("tvs_bsl", "\\", { char: "\\", fs: 0.32 }),
        k("tvs_clr", "clear", { action: "clear", w: 2, color: RED, fs: 0.25 }),
      ],
    },
    {
      keys: [
        k("tvs_star", "*", { char: "*", fs: 0.34 }),
        k("tvs_dq", '"', { char: '"', fs: 0.34 }),
        k("tvs_sq", "'", { char: "'", fs: 0.34 }),
        k("tvs_col", ":", { char: ":", fs: 0.34 }),
        k("tvs_semi", ";", { char: ";", fs: 0.34 }),
        k("tvs_bang", "!", { char: "!", fs: 0.32 }),
        k("tvs_q", "?", { char: "?", fs: 0.32 }),
        k("tvs_lb", "[", { char: "[", fs: 0.32 }),
        k("tvs_rb", "]", { char: "]", fs: 0.32 }),
        k("tvs_lc", "{", { char: "{", fs: 0.32 }),
        k("tvs_rc", "}", { char: "}", fs: 0.32 }),
        k("tvs_srch", "↵ search", { action: "search", w: 2, color: GREEN, fs: 0.24 }),
      ],
    },
    {
      keys: [
        k("tvs_abc1", "ABC", { action: "layer_alpha", w: 1.5, color: DARK, fs: 0.24 }),
        k("tvs_til", "~", { char: "~", fs: 0.32 }),
        k("tvs_bt", "`", { char: "`", fs: 0.34 }),
        k("tvs_pipe", "|", { char: "|", fs: 0.32 }),
        k("tvs_caret", "^", { char: "^", fs: 0.32 }),
        k("tvs_lt", "<", { char: "<", fs: 0.32 }),
        k("tvs_gt", ">", { char: ">", fs: 0.32 }),
        k("tvs_eur", "€", { char: "€", fs: 0.32 }),
        k("tvs_gbp", "£", { char: "£", fs: 0.32 }),
        k("tvs_und", "_", { char: "_", fs: 0.32 }),
        k("tvs_dot", ".", { char: ".", fs: 0.34 }),
        k("tvs_http", "https://", { char: "https://", w: 1.5, color: DARK, fs: 0.2 }),
      ],
    },
    {
      keys: [
        k("tvs_abc2", "ABC", { action: "layer_alpha", w: 1.5, color: DARK, fs: 0.24 }),
        k("tvs_lang", "lang", { action: "lang", w: 1.5, color: BLUE, fs: 0.28 }),
        k("tvs_sp", "space", { action: "space", w: 6.25, color: PURPLE, fs: 0.26 }),
        k("tvs_www", "www.", { char: "www.", w: 1.25, color: DARK, fs: 0.22 }),
        k("tvs_cl", "←", { action: "cursor_left", w: 1.25, color: BLUE, fs: 0.34 }),
        k("tvs_cr", "→", { action: "cursor_right", w: 1.25, color: BLUE, fs: 0.34 }),
      ],
    },
  ],
};

// ============================================================================
// ANDROID TV — PERSIAN ALPHA (14.0u × 5 rows)
// ALL 32 Persian letters + آ + ئ + نیم‌فاصله without needing Shift!
// ============================================================================
export const TV_FA_ALPHA: TvLayoutDef = {
  cols: 14,
  rows: [
    {
      // 12 × 1u + 2u = 14.0u
      keys: [
        k("tv_fa_1", "۱", { sub: "!", char: "۱", shiftChar: "!", code: "Digit1" }),
        k("tv_fa_2", "۲", { sub: "@", char: "۲", shiftChar: "@", code: "Digit2" }),
        k("tv_fa_3", "۳", { sub: "#", char: "۳", shiftChar: "#", code: "Digit3" }),
        k("tv_fa_4", "۴", { sub: "﷼", char: "۴", shiftChar: "﷼", code: "Digit4" }),
        k("tv_fa_5", "۵", { sub: "٪", char: "۵", shiftChar: "٪", code: "Digit5" }),
        k("tv_fa_6", "۶", { sub: "×", char: "۶", shiftChar: "×", code: "Digit6" }),
        k("tv_fa_7", "۷", { sub: "،", char: "۷", shiftChar: "،", code: "Digit7" }),
        k("tv_fa_8", "۸", { sub: "*", char: "۸", shiftChar: "*", code: "Digit8" }),
        k("tv_fa_9", "۹", { sub: ")", char: "۹", shiftChar: ")", code: "Digit9" }),
        k("tv_fa_0", "۰", { sub: "(", char: "۰", shiftChar: "(", code: "Digit0" }),
        faLetter("alef_mad", "آ", "أ"),
        k("tv_fa_qm", "؟", { sub: "!", char: "؟", shiftChar: "!", fs: 0.34 }),
        k("tv_bksp_fa", "⌫ حذف", { action: "backspace", w: 2, color: ORANGE, fs: 0.25, code: "Backspace" }),
      ],
    },
    {
      // 12 × 1u + 2u = 14.0u
      keys: [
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
        k("tv_clr_fa", "پاک", { action: "clear", w: 2, color: RED, fs: 0.26 }),
      ],
    },
    {
      // 12 × 1u + 2u = 14.0u
      keys: [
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
        k("tv_search_fa", "جستجو ↵", { action: "search", w: 2, color: GREEN, fs: 0.24 }),
      ],
    },
    {
      // 1.5 + 11 × 1u + 1.5 = 14.0u
      keys: [
        k("tv_shift_fa", "⇧", { action: "shift", w: 1.5, color: DARK, fs: 0.34, code: "ShiftLeft" }),
        faLetter("za", "ظ", "ك", "KeyZ"),
        faLetter("ta", "ط", "ـ", "KeyX"),
        faLetter("ze", "ز", "ژ", "KeyC"),
        faLetter("zhe", "ژ", "ؤ"),
        faLetter("re", "ر", "ً", "KeyV"),
        faLetter("zal", "ذ", "ّ", "KeyB"),
        faLetter("dal", "د", "ِ", "KeyN"),
        faLetter("hamze_y", "ئ", "ء", "KeyM"),
        faLetter("vav", "و", "ؤ", "Comma"),
        k("tv_fa_dot", ".", { sub: "؟", char: ".", shiftChar: "؟", fs: 0.34, code: "Period" }),
        k("tv_fa_com", "،", { sub: "؛", char: "،", shiftChar: "؛", fs: 0.34 }),
        k("tv_zwnj", "نیم‌فاصله", { action: "zwnj", w: 1.5, color: DARK, fs: 0.2 }),
      ],
    },
    {
      // 1.5 + 1.5 + 1.25 + 6.25 + 1.5 + 1 + 1 = 14.0u
      keys: [
        k("tv_sym_fa", "۱۲۳", { action: "layer_sym", w: 1.5, color: DARK, fs: 0.25 }),
        k("tv_lang_fa", "lang", { action: "lang", w: 1.5, color: BLUE, fs: 0.28 }),
        k("tv_fa_ir", ".ir", { char: ".ir", w: 1.25, color: DARK, fs: 0.24 }),
        k("tv_space_fa", "فارسی", { action: "space", w: 6.25, color: PURPLE, fs: 0.27, code: "Space" }),
        k("tv_fa_dcom", ".com", { char: ".com", w: 1.5, color: DARK, fs: 0.23 }),
        k("tv_cur_l_fa", "←", { action: "cursor_left", w: 1, color: BLUE, fs: 0.34 }),
        k("tv_cur_r_fa", "→", { action: "cursor_right", w: 1, color: BLUE, fs: 0.34 }),
      ],
    },
  ],
};

// ============================================================================
// ANDROID TV — PERSIAN SYMBOLS & DIACRITICS (14.0u × 5 rows)
// ============================================================================
export const TV_FA_SYM: TvLayoutDef = {
  cols: 14,
  rows: [
    {
      keys: [
        k("tvfs_1", "۱", { char: "۱", fs: 0.34 }),
        k("tvfs_2", "۲", { char: "۲", fs: 0.34 }),
        k("tvfs_3", "۳", { char: "۳", fs: 0.34 }),
        k("tvfs_4", "۴", { char: "۴", fs: 0.34 }),
        k("tvfs_5", "۵", { char: "۵", fs: 0.34 }),
        k("tvfs_6", "۶", { char: "۶", fs: 0.34 }),
        k("tvfs_7", "۷", { char: "۷", fs: 0.34 }),
        k("tvfs_8", "۸", { char: "۸", fs: 0.34 }),
        k("tvfs_9", "۹", { char: "۹", fs: 0.34 }),
        k("tvfs_0", "۰", { char: "۰", fs: 0.34 }),
        k("tvfs_dash", "-", { char: "-", fs: 0.34 }),
        k("tvfs_eq", "=", { char: "=", fs: 0.34 }),
        k("tvfs_bksp", "⌫ حذف", { action: "backspace", w: 2, color: ORANGE, fs: 0.25 }),
      ],
    },
    {
      keys: [
        k("tvfs_at", "@", { char: "@", fs: 0.3 }),
        k("tvfs_hash", "#", { char: "#", fs: 0.3 }),
        k("tvfs_rial", "﷼", { char: "﷼", fs: 0.32 }),
        k("tvfs_pct", "٪", { char: "٪", fs: 0.32 }),
        k("tvfs_und", "_", { char: "_", fs: 0.32 }),
        k("tvfs_amp", "&", { char: "&", fs: 0.3 }),
        k("tvfs_plus", "+", { char: "+", fs: 0.32 }),
        k("tvfs_rp", ")", { char: ")", fs: 0.32 }),
        k("tvfs_lp", "(", { char: "(", fs: 0.32 }),
        k("tvfs_sl", "/", { char: "/", fs: 0.32 }),
        k("tvfs_lq", "«", { char: "«", fs: 0.34 }),
        k("tvfs_rq", "»", { char: "»", fs: 0.34 }),
        k("tvfs_clr", "پاک", { action: "clear", w: 2, color: RED, fs: 0.26 }),
      ],
    },
    {
      keys: [
        k("tvfs_star", "*", { char: "*", fs: 0.34 }),
        k("tvfs_dq", '"', { char: '"', fs: 0.34 }),
        k("tvfs_sq", "'", { char: "'", fs: 0.34 }),
        k("tvfs_col", ":", { char: ":", fs: 0.34 }),
        k("tvfs_semi", "؛", { char: "؛", fs: 0.34 }),
        k("tvfs_bang", "!", { char: "!", fs: 0.34 }),
        k("tvfs_qm", "؟", { char: "؟", fs: 0.34 }),
        k("tvfs_mul", "×", { char: "×", fs: 0.34 }),
        k("tvfs_div", "÷", { char: "÷", fs: 0.34 }),
        k("tvfs_rb", "]", { char: "]", fs: 0.32 }),
        k("tvfs_lb", "[", { char: "[", fs: 0.32 }),
        k("tvfs_dol", "$", { char: "$", fs: 0.32 }),
        k("tvfs_srch", "جستجو ↵", { action: "search", w: 2, color: GREEN, fs: 0.24 }),
      ],
    },
    {
      keys: [
        k("tvfs_abc1", "ابج", { action: "layer_alpha", w: 1.5, color: DARK, fs: 0.25 }),
        k("tvfs_dia1", "َ", { char: "َ", fs: 0.42 }),
        k("tvfs_dia2", "ُ", { char: "ُ", fs: 0.42 }),
        k("tvfs_dia3", "ِ", { char: "ِ", fs: 0.42 }),
        k("tvfs_dia4", "ّ", { char: "ّ", fs: 0.42 }),
        k("tvfs_dia5", "ً", { char: "ً", fs: 0.42 }),
        k("tvfs_alefm", "آ", { char: "آ", fs: 0.36 }),
        k("tvfs_hamz", "ئ", { char: "ئ", fs: 0.36 }),
        k("tvfs_vavh", "ؤ", { char: "ؤ", fs: 0.36 }),
        k("tvfs_h", "ء", { char: "ء", fs: 0.36 }),
        k("tvfs_kash", "ـ", { char: "ـ", fs: 0.36 }),
        k("tvfs_dot", ".", { char: ".", fs: 0.34 }),
        k("tvfs_zwnj", "نیم‌فاصله", { action: "zwnj", w: 1.5, color: DARK, fs: 0.2 }),
      ],
    },
    {
      keys: [
        k("tvfs_abc2", "ابج", { action: "layer_alpha", w: 1.5, color: DARK, fs: 0.25 }),
        k("tvfs_lang", "lang", { action: "lang", w: 1.5, color: BLUE, fs: 0.28 }),
        k("tvfs_ir", ".ir", { char: ".ir", w: 1.25, color: DARK, fs: 0.24 }),
        k("tvfs_sp", "فاصله", { action: "space", w: 6.25, color: PURPLE, fs: 0.27 }),
        k("tvfs_com", ".com", { char: ".com", w: 1.5, color: DARK, fs: 0.23 }),
        k("tvfs_cl", "←", { action: "cursor_left", w: 1, color: BLUE, fs: 0.34 }),
        k("tvfs_cr", "→", { action: "cursor_right", w: 1, color: BLUE, fs: 0.34 }),
      ],
    },
  ],
};

export function getTvLayout(lang: Lang, layer: Layer): TvLayoutDef {
  if (lang === "fa") {
    return layer === "sym" ? TV_FA_SYM : TV_FA_ALPHA;
  }
  return layer === "sym" ? TV_EN_SYM : TV_EN_ALPHA;
}
