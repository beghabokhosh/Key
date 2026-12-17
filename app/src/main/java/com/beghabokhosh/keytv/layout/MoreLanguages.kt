package com.beghabokhosh.keytv.layout

/**
 * All additional keyboard languages on top of the web reference (en, fa):
 * Arabic, Urdu, Hindi, Russian, Turkish, German, French, Spanish, Italian,
 * Portuguese — each with a full alpha layer and a symbol layer, localized
 * action labels, quick chips, placeholder/toast/hint strings.
 *
 * Row geometry follows the web discipline exactly: every row sums to the
 * layout's column count (13u for Latin layouts, 14u for the others).
 */

data class LangLabels(
    val backspace: String,
    val clear: String,
    val search: String,
    val alphaAbc: String,
    val spaceAlpha: String,
    val spaceSym: String,
    val symDigits: String,
    val zwnj: String,
)

enum class Language(
    val id: String,
    val nativeName: String,
    val badge: String,
    val rtl: Boolean,
    val placeholder: String,
    val toastPrefix: String,
    val emptyQuery: String,
    val hint: String,
    val labels: LangLabels,
    val chips: List<QuickChip>,
) {
    EN(
        id = "en", nativeName = "English", badge = "English · US", rtl = false,
        placeholder = "Search movies, apps, YouTube...",
        toastPrefix = "Searching: ",
        emptyQuery = "Empty query",
        hint = "D-Pad move · Enter select · Esc delete · Tab language",
        labels = LangLabels(
            backspace = "⌫ back", clear = "clear", search = "↵ search",
            alphaAbc = "ABC", spaceAlpha = "English", spaceSym = "space",
            symDigits = "?123", zwnj = "نیم‌فاصله",
        ),
        chips = QUICK_CHIPS_EN,
    ),
    FA(
        id = "fa", nativeName = "فارسی", badge = "فارسی · ISIRI", rtl = true,
        placeholder = "جستجو در فیلم، سریال یا یوتیوب...",
        toastPrefix = "جستجو: ",
        emptyQuery = "عبارتی وارد نشده است",
        hint = "جهت‌نما حرکت · Enter تایید · Esc حذف · Tab تغییر زبان",
        labels = LangLabels(
            backspace = "⌫ حذف", clear = "پاک", search = "جستجو ↵",
            alphaAbc = "ابج", spaceAlpha = "فارسی", spaceSym = "فاصله",
            symDigits = "۱۲۳", zwnj = "نیم‌فاصله",
        ),
        chips = QUICK_CHIPS_FA,
    ),
    AR(
        id = "ar", nativeName = "العربية", badge = "العربية · ١٠١", rtl = true,
        placeholder = "ابحث عن الأفلام والتطبيقات واليوتيوب...",
        toastPrefix = "بحث: ",
        emptyQuery = "لم يتم إدخال أي عبارة",
        hint = "الأسهم تتحرك · Enter تأكيد · Esc حذف · Tab تغيير اللغة",
        labels = LangLabels(
            backspace = "⌫ حذف", clear = "مسح", search = "بحث ↵",
            alphaAbc = "ابج", spaceAlpha = "العربية", spaceSym = "مسافة",
            symDigits = "١٢٣", zwnj = "ناصف",
        ),
        chips = listOf(
            QuickChip("ar_com", ".com", ".com"),
            QuickChip("ar_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("ar_yt", "يوتيوب", "يوتيوب "),
            QuickChip("ar_nf", "نتفلكس", "نتفلكس "),
            QuickChip("ar_4k", "4K HDR", "4K HDR "),
            QuickChip("ar_movie", "مسلسل جديد", "مسلسل جديد "),
        ),
    ),
    UR(
        id = "ur", nativeName = "اردو", badge = "اردو · پاکستان", rtl = true,
        placeholder = "فلمیں، ایپس اور یوٹیوب میں تلاش کریں...",
        toastPrefix = "تلاش: ",
        emptyQuery = "کوئی عبارت درج نہیں ہوئی",
        hint = "تیر ہلاتے ہیں · Enter تصدیق · Esc حذف · Tab زبان تبدیل",
        labels = LangLabels(
            backspace = "⌫ حذف", clear = "صاف", search = "تلاش ↵",
            alphaAbc = "ابج", spaceAlpha = "اردو", spaceSym = "خالی جگہ",
            symDigits = "۱۲۳", zwnj = "نیم فاصلہ",
        ),
        chips = listOf(
            QuickChip("ur_com", ".com", ".com"),
            QuickChip("ur_pk", ".pk", ".pk"),
            QuickChip("ur_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("ur_yt", "یوٹیوب", "یوٹیوب "),
            QuickChip("ur_nf", "نیٹ فلکس", "نیٹ فلکس "),
            QuickChip("ur_movie", "نیا فیلم", "نیا فیلم "),
        ),
    ),
    HI(
        id = "hi", nativeName = "हिन्दी", badge = "हिन्दी · भारत", rtl = false,
        placeholder = "फ़िल्में, ऐप्स और यूट्यूब में खोजें...",
        toastPrefix = "खोज: ",
        emptyQuery = "कोई शब्द दर्ज नहीं है",
        hint = "तीर चलते हैं · Enter चुनें · Esc हटाएँ · Tab भाषा",
        labels = LangLabels(
            backspace = "⌫ हटाएँ", clear = "साफ़", search = "खोज ↵",
            alphaAbc = "कखग", spaceAlpha = "हिन्दी", spaceSym = "स्थान",
            symDigits = "१२३", zwnj = "ज़र्नव",
        ),
        chips = listOf(
            QuickChip("hi_com", ".com", ".com"),
            QuickChip("hi_in", ".in", ".in"),
            QuickChip("hi_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("hi_yt", "यूट्यूब", "यूट्यूब "),
            QuickChip("hi_nf", "नेटफ्लिक्स", "नेटफ्लिक्स "),
            QuickChip("hi_movie", "नई फ़िल्म", "नई फ़िल्म "),
        ),
    ),
    RU(
        id = "ru", nativeName = "Русский", badge = "Русский · ГОСТ", rtl = false,
        placeholder = "Поиск фильмов, приложений, YouTube...",
        toastPrefix = "Поиск: ",
        emptyQuery = "Запрос не введён",
        hint = "Стрелки — перемотка · Enter — выбор · Esc — удалить · Tab — язык",
        labels = LangLabels(
            backspace = "⌫ удалить", clear = "сброс", search = "↵ поиск",
            alphaAbc = "АБВ", spaceAlpha = "Русский", spaceSym = "пробел",
            symDigits = "?123", zwnj = "ZWJ",
        ),
        chips = listOf(
            QuickChip("ru_com", ".com", ".com"),
            QuickChip("ru_ru", ".ru", ".ru"),
            QuickChip("ru_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("ru_yt", "Ютуб", "Ютуб "),
            QuickChip("ru_movie", "Фильмы", "Фильмы "),
            QuickChip("ru_4k", "4K HDR", "4K HDR "),
        ),
    ),
    TR(
        id = "tr", nativeName = "Türkçe", badge = "Türkçe · Q", rtl = false,
        placeholder = "Film, uygulama ve YouTube'da ara...",
        toastPrefix = "Arama: ",
        emptyQuery = "Sorgu girilmedi",
        hint = "Yön tuşları hareket · Enter seç · Esc sil · Tab dil",
        labels = LangLabels(
            backspace = "⌫ sil", clear = "temizle", search = "↵ ara",
            alphaAbc = "ABC", spaceAlpha = "Türkçe", spaceSym = "boşluk",
            symDigits = "?123", zwnj = "ZWJ",
        ),
        chips = listOf(
            QuickChip("tr_com", ".com", ".com"),
            QuickChip("tr_tr", ".tr", ".tr"),
            QuickChip("tr_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("tr_yt", "YouTube", "YouTube "),
            QuickChip("tr_nf", "Netflix", "Netflix "),
            QuickChip("tr_4k", "4K HDR", "4K HDR "),
        ),
    ),
    DE(
        id = "de", nativeName = "Deutsch", badge = "Deutsch · QWERTZ", rtl = false,
        placeholder = "Filme, Apps und YouTube suchen...",
        toastPrefix = "Suche: ",
        emptyQuery = "Kein Suchbegriff eingegeben",
        hint = "Pfeile bewegen · Enter wählen · Esc löschen · Tab Sprache",
        labels = LangLabels(
            backspace = "⌫ entf", clear = "löschen", search = "↵ suchen",
            alphaAbc = "ABC", spaceAlpha = "Deutsch", spaceSym = "Leerzeichen",
            symDigits = "?123", zwnj = "ZWJ",
        ),
        chips = listOf(
            QuickChip("de_com", ".com", ".com"),
            QuickChip("de_de", ".de", ".de"),
            QuickChip("de_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("de_yt", "YouTube", "YouTube "),
            QuickChip("de_nf", "Netflix", "Netflix "),
            QuickChip("de_4k", "4K HDR", "4K HDR "),
        ),
    ),
    FR(
        id = "fr", nativeName = "Français", badge = "Français · AZERTY", rtl = false,
        placeholder = "Films, applis et YouTube...",
        toastPrefix = "Recherche : ",
        emptyQuery = "Aucune requête saisie",
        hint = "Flèches déplacent · Enter valide · Esc efface · Tab langue",
        labels = LangLabels(
            backspace = "⌫ suppr", clear = "vider", search = "↵ chercher",
            alphaAbc = "ABC", spaceAlpha = "Français", spaceSym = "espace",
            symDigits = "?123", zwnj = "ZWJ",
        ),
        chips = listOf(
            QuickChip("fr_com", ".com", ".com"),
            QuickChip("fr_fr", ".fr", ".fr"),
            QuickChip("fr_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("fr_yt", "YouTube", "YouTube "),
            QuickChip("fr_nf", "Netflix", "Netflix "),
            QuickChip("fr_4k", "4K HDR", "4K HDR "),
        ),
    ),
    ES(
        id = "es", nativeName = "Español", badge = "Español · RAE", rtl = false,
        placeholder = "Buscar películas, apps, YouTube...",
        toastPrefix = "Búsqueda: ",
        emptyQuery = "No se introdujo ninguna búsqueda",
        hint = "Flechas mueven · Enter acepta · Esc borra · Tab idioma",
        labels = LangLabels(
            backspace = "⌫ borrar", clear = "limpiar", search = "↵ buscar",
            alphaAbc = "ABC", spaceAlpha = "Español", spaceSym = "espacio",
            symDigits = "?123", zwnj = "ZWJ",
        ),
        chips = listOf(
            QuickChip("es_com", ".com", ".com"),
            QuickChip("es_es", ".es", ".es"),
            QuickChip("es_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("es_yt", "YouTube", "YouTube "),
            QuickChip("es_nf", "Netflix", "Netflix "),
            QuickChip("es_4k", "4K HDR", "4K HDR "),
        ),
    ),
    IT(
        id = "it", nativeName = "Italiano", badge = "Italiano · UNI", rtl = false,
        placeholder = "Cerca film, app, YouTube...",
        toastPrefix = "Ricerca: ",
        emptyQuery = "Nessuna ricerca inserita",
        hint = "Frecce spostano · Enter seleziona · Esc cancella · Tab lingua",
        labels = LangLabels(
            backspace = "⌫ cancella", clear = "pulisci", search = "↵ cerca",
            alphaAbc = "ABC", spaceAlpha = "Italiano", spaceSym = "spazio",
            symDigits = "?123", zwnj = "ZWJ",
        ),
        chips = listOf(
            QuickChip("it_com", ".com", ".com"),
            QuickChip("it_it", ".it", ".it"),
            QuickChip("it_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("it_yt", "YouTube", "YouTube "),
            QuickChip("it_nf", "Netflix", "Netflix "),
            QuickChip("it_4k", "4K HDR", "4K HDR "),
        ),
    ),
    PT(
        id = "pt", nativeName = "Português", badge = "Português · ABNT", rtl = false,
        placeholder = "Buscar filmes, apps, YouTube...",
        toastPrefix = "Busca: ",
        emptyQuery = "Nenhuma busca inserida",
        hint = "Setas movem · Enter confirma · Esc apaga · Tab idioma",
        labels = LangLabels(
            backspace = "⌫ apagar", clear = "limpar", search = "↵ buscar",
            alphaAbc = "ABC", spaceAlpha = "Português", spaceSym = "espaço",
            symDigits = "?123", zwnj = "ZWJ",
        ),
        chips = listOf(
            QuickChip("pt_com", ".com", ".com"),
            QuickChip("pt_br", ".br", ".br"),
            QuickChip("pt_gmail", "@gmail.com", "@gmail.com"),
            QuickChip("pt_yt", "YouTube", "YouTube "),
            QuickChip("pt_nf", "Netflix", "Netflix "),
            QuickChip("pt_4k", "4K HDR", "4K HDR "),
        ),
    ),
    ;

    fun next(): Language {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        fun fromId(id: String): Language = entries.firstOrNull { it.id == id } ?: EN
    }
}

/** Cycle order: the two web languages first, then everything else. */
val LANGUAGE_ORDER: List<Language> = listOf(
    Language.EN, Language.FA, Language.AR, Language.UR, Language.HI,
    Language.RU, Language.TR, Language.DE, Language.FR, Language.ES,
    Language.IT, Language.PT,
)

// ---------------------------------------------------------------------------
// Shared helpers for the generated layouts
// ---------------------------------------------------------------------------

private val TOP_CODES = listOf("KeyQ", "KeyW", "KeyE", "KeyR", "KeyT", "KeyY", "KeyU", "KeyI", "KeyO", "KeyP")
private val HOME_CODES = listOf("KeyA", "KeyS", "KeyD", "KeyF", "KeyG", "KeyH", "KeyJ", "KeyK", "KeyL", "Semicolon", "Quote")
private val BOT_CODES = listOf("KeyZ", "KeyX", "KeyC", "KeyV", "KeyB", "KeyN", "KeyM", "Comma", "Period", "Slash")

/**
 * Key factory for the generated layouts.
 * @param sub small text shown above the key (displayed shift output for digits).
 * @param sh  output while shift is active; defaults to uppercase for letters.
 */
private fun gk(
    id: String,
    ch: String,
    sub: String? = null,
    sh: String? = null,
    code: String? = null,
    fs: Float = 0.34f,
    w: Float = 1f,
    color: KeyColor = LIGHT,
): KeySpec = k(
    id = id, label = ch, sub = sub, char = ch,
    shiftChar = sh ?: if (ch.length == 1 && ch[0].isLetter()) ch.uppercase() else ch,
    code = code, w = w, color = color, fs = fs,
)

/** Row of up to 11 character keys with US-position hardware codes. */
private fun charRow(
    idPrefix: String,
    chars: List<Pair<String, String?>>,
    codes: List<String?>,
    fs: Float = 0.34f,
): List<KeySpec> = chars.mapIndexed { i, (ch, sh) ->
    gk("${idPrefix}_$i", ch, sh = sh, code = codes.getOrNull(i), fs = fs)
}

/**
 * Number-row key. Hardware code follows the physical digit position: taken
 * from the main character when it is a western digit (1..0), otherwise from
 * the shift sub-label (AZERTY "&" sits on Digit1, Arabic "١" on Digit1, …).
 */
private fun digitKey(id: String, ch: String, sub: String): KeySpec {
    val digit = ch.singleOrNull()?.takeIf { it in '0'..'9' }
        ?: sub.singleOrNull()?.takeIf { it in '0'..'9' }
    return k(
        id = id, label = ch, sub = sub, char = ch, shiftChar = sub,
        code = digit?.let { "Digit$it" }, fs = 0.32f,
    )
}

// ---------------------------------------------------------------------------
// Symbol layers for the added languages
// ---------------------------------------------------------------------------

/** Latin 13u symbol layer — the web TV_EN_SYM structure with local labels. */
private fun latinSym13(l: LangLabels): LayoutDef = LayoutDef(
    cols = 13,
    rows = listOf(
        listOf(
            k("tvs_1", "1", char = "1", fs = 0.32f), k("tvs_2", "2", char = "2", fs = 0.32f),
            k("tvs_3", "3", char = "3", fs = 0.32f), k("tvs_4", "4", char = "4", fs = 0.32f),
            k("tvs_5", "5", char = "5", fs = 0.32f), k("tvs_6", "6", char = "6", fs = 0.32f),
            k("tvs_7", "7", char = "7", fs = 0.32f), k("tvs_8", "8", char = "8", fs = 0.32f),
            k("tvs_9", "9", char = "9", fs = 0.32f), k("tvs_0", "0", char = "0", fs = 0.32f),
            k("tvs_eq", "=", char = "=", fs = 0.32f),
            k("tvs_bksp", l.backspace, action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f),
        ),
        listOf(
            k("tvs_at", "@", char = "@", fs = 0.3f), k("tvs_hash", "#", char = "#", fs = 0.3f),
            k("tvs_dol", "$", char = "$", fs = 0.3f), k("tvs_pct", "%", char = "%", fs = 0.3f),
            k("tvs_amp", "&", char = "&", fs = 0.3f), k("tvs_dash", "-", char = "-", fs = 0.34f),
            k("tvs_plus", "+", char = "+", fs = 0.32f), k("tvs_lp", "(", char = "(", fs = 0.32f),
            k("tvs_rp", ")", char = ")", fs = 0.32f), k("tvs_sl", "/", char = "/", fs = 0.32f),
            k("tvs_bsl", "\\", char = "\\", fs = 0.32f),
            k("tvs_clr", l.clear, action = KeyAction.CLEAR, w = 2f, color = RED, fs = 0.25f),
        ),
        listOf(
            k("tvs_star", "*", char = "*", fs = 0.34f), k("tvs_dq", "\"", char = "\"", fs = 0.34f),
            k("tvs_sq", "'", char = "'", fs = 0.34f), k("tvs_col", ":", char = ":", fs = 0.34f),
            k("tvs_semi", ";", char = ";", fs = 0.34f), k("tvs_bang", "!", char = "!", fs = 0.32f),
            k("tvs_q", "?", char = "?", fs = 0.32f), k("tvs_lb", "[", char = "[", fs = 0.32f),
            k("tvs_rb", "]", char = "]", fs = 0.32f), k("tvs_lc", "{", char = "{", fs = 0.32f),
            k("tvs_rc", "}", char = "}", fs = 0.32f),
            k("tvs_srch", l.search, action = KeyAction.SEARCH, w = 2f, color = GREEN, fs = 0.24f),
        ),
        listOf(
            k("tvs_abc1", l.alphaAbc, action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.24f),
            k("tvs_til", "~", char = "~", fs = 0.32f), k("tvs_bt", "`", char = "`", fs = 0.34f),
            k("tvs_pipe", "|", char = "|", fs = 0.32f), k("tvs_caret", "^", char = "^", fs = 0.32f),
            k("tvs_lt", "<", char = "<", fs = 0.32f), k("tvs_gt", ">", char = ">", fs = 0.32f),
            k("tvs_eur", "€", char = "€", fs = 0.32f), k("tvs_gbp", "£", char = "£", fs = 0.32f),
            k("tvs_und", "_", char = "_", fs = 0.32f), k("tvs_dot", ".", char = ".", fs = 0.34f),
            k("tvs_http", "https://", char = "https://", w = 1.5f, color = DARK, fs = 0.2f),
        ),
        listOf(
            k("tvs_abc2", l.alphaAbc, action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.24f),
            k("tvs_lang", "lang", action = KeyAction.LANG, w = 1.5f, color = BLUE, fs = 0.28f),
            k("tvs_sp", l.spaceSym, action = KeyAction.SPACE, w = 6.25f, color = PURPLE, fs = 0.26f),
            k("tvs_www", "www.", char = "www.", w = 1.25f, color = DARK, fs = 0.22f),
            k("tvs_cl", "←", action = KeyAction.CURSOR_LEFT, w = 1.25f, color = BLUE, fs = 0.34f),
            k("tvs_cr", "→", action = KeyAction.CURSOR_RIGHT, w = 1.25f, color = BLUE, fs = 0.34f),
        ),
    ),
)

/**
 * Arabic-script 14u symbol layer — the web TV_FA_SYM structure
 * (diacritics, «», ZWNJ…) with configurable digits and local labels.
 */
private fun arabicSym14(l: LangLabels, digits: List<String>): LayoutDef = LayoutDef(
    cols = 14,
    rows = listOf(
        listOf(
            k("tvfs_1", digits[0], char = digits[0], fs = 0.34f),
            k("tvfs_2", digits[1], char = digits[1], fs = 0.34f),
            k("tvfs_3", digits[2], char = digits[2], fs = 0.34f),
            k("tvfs_4", digits[3], char = digits[3], fs = 0.34f),
            k("tvfs_5", digits[4], char = digits[4], fs = 0.34f),
            k("tvfs_6", digits[5], char = digits[5], fs = 0.34f),
            k("tvfs_7", digits[6], char = digits[6], fs = 0.34f),
            k("tvfs_8", digits[7], char = digits[7], fs = 0.34f),
            k("tvfs_9", digits[8], char = digits[8], fs = 0.34f),
            k("tvfs_0", digits[9], char = digits[9], fs = 0.34f),
            k("tvfs_dash", "-", char = "-", fs = 0.34f),
            k("tvfs_eq", "=", char = "=", fs = 0.34f),
            k("tvfs_bksp", l.backspace, action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f),
        ),
        listOf(
            k("tvfs_at", "@", char = "@", fs = 0.3f), k("tvfs_hash", "#", char = "#", fs = 0.3f),
            k("tvfs_rial", "﷼", char = "﷼", fs = 0.32f), k("tvfs_pct", "٪", char = "٪", fs = 0.32f),
            k("tvfs_und", "_", char = "_", fs = 0.32f), k("tvfs_amp", "&", char = "&", fs = 0.3f),
            k("tvfs_plus", "+", char = "+", fs = 0.32f), k("tvfs_rp", ")", char = ")", fs = 0.32f),
            k("tvfs_lp", "(", char = "(", fs = 0.32f), k("tvfs_sl", "/", char = "/", fs = 0.32f),
            k("tvfs_lq", "«", char = "«", fs = 0.34f), k("tvfs_rq", "»", char = "»", fs = 0.34f),
            k("tvfs_clr", l.clear, action = KeyAction.CLEAR, w = 2f, color = RED, fs = 0.26f),
        ),
        listOf(
            k("tvfs_star", "*", char = "*", fs = 0.34f), k("tvfs_dq", "\"", char = "\"", fs = 0.34f),
            k("tvfs_sq", "'", char = "'", fs = 0.34f), k("tvfs_col", ":", char = ":", fs = 0.34f),
            k("tvfs_semi", "؛", char = "؛", fs = 0.34f), k("tvfs_bang", "!", char = "!", fs = 0.34f),
            k("tvfs_qm", "؟", char = "؟", fs = 0.34f), k("tvfs_mul", "×", char = "×", fs = 0.34f),
            k("tvfs_div", "÷", char = "÷", fs = 0.34f), k("tvfs_rb", "]", char = "]", fs = 0.32f),
            k("tvfs_lb", "[", char = "[", fs = 0.32f), k("tvfs_dol", "$", char = "$", fs = 0.32f),
            k("tvfs_srch", l.search, action = KeyAction.SEARCH, w = 2f, color = GREEN, fs = 0.24f),
        ),
        listOf(
            k("tvfs_abc1", l.alphaAbc, action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.25f),
            k("tvfs_dia1", "َ", char = "َ", fs = 0.42f), k("tvfs_dia2", "ُ", char = "ُ", fs = 0.42f),
            k("tvfs_dia3", "ِ", char = "ِ", fs = 0.42f), k("tvfs_dia4", "ّ", char = "ّ", fs = 0.42f),
            k("tvfs_dia5", "ً", char = "ً", fs = 0.42f), k("tvfs_alefm", "آ", char = "آ", fs = 0.36f),
            k("tvfs_hamz", "ئ", char = "ئ", fs = 0.36f), k("tvfs_vavh", "ؤ", char = "ؤ", fs = 0.36f),
            k("tvfs_h", "ء", char = "ء", fs = 0.36f), k("tvfs_kash", "ـ", char = "ـ", fs = 0.36f),
            k("tvfs_dot", ".", char = ".", fs = 0.34f),
            k("tvfs_zwnj", l.zwnj, action = KeyAction.ZWNJ, w = 1.5f, color = DARK, fs = 0.2f),
        ),
        listOf(
            k("tvfs_abc2", l.alphaAbc, action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.25f),
            k("tvfs_lang", "lang", action = KeyAction.LANG, w = 1.5f, color = BLUE, fs = 0.28f),
            k("tvfs_ir", ".com", char = ".com", w = 1.25f, color = DARK, fs = 0.24f),
            k("tvfs_sp", l.spaceSym, action = KeyAction.SPACE, w = 6.25f, color = PURPLE, fs = 0.27f),
            k("tvfs_com", ".ir", char = ".ir", w = 1.5f, color = DARK, fs = 0.23f),
            k("tvfs_cl", "←", action = KeyAction.CURSOR_LEFT, w = 1f, color = BLUE, fs = 0.34f),
            k("tvfs_cr", "→", action = KeyAction.CURSOR_RIGHT, w = 1f, color = BLUE, fs = 0.34f),
        ),
    ),
)

/** Western 14u symbol layer (Cyrillic / Turkish / Devanagari languages). */
private fun westernSym14(l: LangLabels, digits: List<String>): LayoutDef = LayoutDef(
    cols = 14,
    rows = listOf(
        listOf(
            k("tvs14_1", digits[0], char = digits[0], fs = 0.34f),
            k("tvs14_2", digits[1], char = digits[1], fs = 0.34f),
            k("tvs14_3", digits[2], char = digits[2], fs = 0.34f),
            k("tvs14_4", digits[3], char = digits[3], fs = 0.34f),
            k("tvs14_5", digits[4], char = digits[4], fs = 0.34f),
            k("tvs14_6", digits[5], char = digits[5], fs = 0.34f),
            k("tvs14_7", digits[6], char = digits[6], fs = 0.34f),
            k("tvs14_8", digits[7], char = digits[7], fs = 0.34f),
            k("tvs14_9", digits[8], char = digits[8], fs = 0.34f),
            k("tvs14_0", digits[9], char = digits[9], fs = 0.34f),
            k("tvs14_dash", "-", char = "-", fs = 0.34f),
            k("tvs14_eq", "=", char = "=", fs = 0.34f),
            k("tvs14_bksp", l.backspace, action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f),
        ),
        listOf(
            k("tvs14_at", "@", char = "@", fs = 0.3f), k("tvs14_hash", "#", char = "#", fs = 0.3f),
            k("tvs14_dol", "$", char = "$", fs = 0.3f), k("tvs14_pct", "%", char = "%", fs = 0.3f),
            k("tvs14_amp", "&", char = "&", fs = 0.3f), k("tvs14_star", "*", char = "*", fs = 0.34f),
            k("tvs14_dash2", "-", char = "-", fs = 0.34f), k("tvs14_plus", "+", char = "+", fs = 0.32f),
            k("tvs14_lp", "(", char = "(", fs = 0.32f), k("tvs14_rp", ")", char = ")", fs = 0.32f),
            k("tvs14_sl", "/", char = "/", fs = 0.32f), k("tvs14_bsl", "\\", char = "\\", fs = 0.32f),
            k("tvs14_clr", l.clear, action = KeyAction.CLEAR, w = 2f, color = RED, fs = 0.25f),
        ),
        listOf(
            k("tvs14_dq", "\"", char = "\"", fs = 0.34f), k("tvs14_sq", "'", char = "'", fs = 0.34f),
            k("tvs14_col", ":", char = ":", fs = 0.34f), k("tvs14_semi", ";", char = ";", fs = 0.34f),
            k("tvs14_bang", "!", char = "!", fs = 0.32f), k("tvs14_q", "?", char = "?", fs = 0.32f),
            k("tvs14_lb", "[", char = "[", fs = 0.32f), k("tvs14_rb", "]", char = "]", fs = 0.32f),
            k("tvs14_lc", "{", char = "{", fs = 0.32f), k("tvs14_rc", "}", char = "}", fs = 0.32f),
            k("tvs14_til", "~", char = "~", fs = 0.32f), k("tvs14_bt", "`", char = "`", fs = 0.34f),
            k("tvs14_srch", l.search, action = KeyAction.SEARCH, w = 2f, color = GREEN, fs = 0.24f),
        ),
        listOf(
            k("tvs14_abc1", l.alphaAbc, action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.24f),
            k("tvs14_pipe", "|", char = "|", fs = 0.32f), k("tvs14_caret", "^", char = "^", fs = 0.32f),
            k("tvs14_lt", "<", char = "<", fs = 0.32f), k("tvs14_gt", ">", char = ">", fs = 0.32f),
            k("tvs14_eur", "€", char = "€", fs = 0.32f), k("tvs14_gbp", "£", char = "£", fs = 0.32f),
            k("tvs14_und", "_", char = "_", fs = 0.32f), k("tvs14_dot", ".", char = ".", fs = 0.34f),
            k("tvs14_mul", "×", char = "×", fs = 0.32f), k("tvs14_div", "÷", char = "÷", fs = 0.32f),
            k("tvs14_bull", "•", char = "•", fs = 0.32f),
            k("tvs14_http", "https://", char = "https://", w = 1.5f, color = DARK, fs = 0.2f),
        ),
        listOf(
            k("tvs14_abc2", l.alphaAbc, action = KeyAction.LAYER_ALPHA, w = 1.5f, color = DARK, fs = 0.24f),
            k("tvs14_lang", "lang", action = KeyAction.LANG, w = 1.5f, color = BLUE, fs = 0.28f),
            k("tvs14_dcom", ".com", char = ".com", w = 1.25f, color = DARK, fs = 0.24f),
            k("tvs14_sp", l.spaceSym, action = KeyAction.SPACE, w = 6.25f, color = PURPLE, fs = 0.26f),
            k("tvs14_www", "www.", char = "www.", w = 1.5f, color = DARK, fs = 0.22f),
            k("tvs14_cl", "←", action = KeyAction.CURSOR_LEFT, w = 1f, color = BLUE, fs = 0.34f),
            k("tvs14_cr", "→", action = KeyAction.CURSOR_RIGHT, w = 1f, color = BLUE, fs = 0.34f),
        ),
    ),
)

// ---------------------------------------------------------------------------
// Alpha layouts for the added languages
// ---------------------------------------------------------------------------

private fun digitsRow13(
    idPrefix: String,
    pairs: List<Pair<String, String>>,
    last: KeySpec,
    backspace: String,
): List<KeySpec> = pairs.mapIndexed { i, (d, sub) -> digitKey("${idPrefix}_$i", d, sub) } + last +
    k("${idPrefix}_bksp", backspace, action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f)

private fun backspace14(idPrefix: String, label: String): KeySpec =
    k("${idPrefix}_bksp", label, action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f)

private fun clearKey(id: String, label: String): KeySpec =
    k(id, label, action = KeyAction.CLEAR, w = 2f, color = RED, fs = 0.25f)

private fun searchKey(id: String, label: String): KeySpec =
    k(id, label, action = KeyAction.SEARCH, w = 2f, color = GREEN, fs = 0.24f)

private fun shiftKey(id: String, fs: Float = 0.23f): KeySpec =
    k(id, "⇧ shift", action = KeyAction.SHIFT, w = 1.5f, color = DARK, fs = fs, code = "ShiftLeft")

/** Bottom action row shared by the 13u Latin layouts (web TV_EN_ALPHA row 5). */
private fun latinBottom13(
    idPrefix: String,
    symLabel: String,
    spaceLabel: String,
    tld: String,
): List<KeySpec> = listOf(
    k("${idPrefix}_sym", symLabel, action = KeyAction.LAYER_SYM, w = 1.5f, color = DARK, fs = 0.24f),
    k("${idPrefix}_lang", "lang", action = KeyAction.LANG, w = 1.5f, color = BLUE, fs = 0.28f),
    k("${idPrefix}_space", spaceLabel, action = KeyAction.SPACE, w = 6.25f, color = PURPLE, fs = 0.26f, code = "Space"),
    k("${idPrefix}_tld", tld, char = tld, w = 1.25f, color = DARK, fs = 0.24f),
    k("${idPrefix}_cl", "←", action = KeyAction.CURSOR_LEFT, w = 1.25f, color = BLUE, fs = 0.34f),
    k("${idPrefix}_cr", "→", action = KeyAction.CURSOR_RIGHT, w = 1.25f, color = BLUE, fs = 0.34f),
)

/** Bottom action row shared by the 14u layouts (web TV_FA_ALPHA row 5 shape). */
private fun bottom14(
    idPrefix: String,
    symLabel: String,
    spaceLabel: String,
    tld: String,
    suffix: String,
): List<KeySpec> = listOf(
    k("${idPrefix}_sym", symLabel, action = KeyAction.LAYER_SYM, w = 1.5f, color = DARK, fs = 0.25f),
    k("${idPrefix}_lang", "lang", action = KeyAction.LANG, w = 1.5f, color = BLUE, fs = 0.28f),
    k("${idPrefix}_tld", tld, char = tld, w = 1.25f, color = DARK, fs = 0.24f),
    k("${idPrefix}_space", spaceLabel, action = KeyAction.SPACE, w = 6.25f, color = PURPLE, fs = 0.27f, code = "Space"),
    k("${idPrefix}_suffix", suffix, char = suffix, w = 1.5f, color = DARK, fs = 0.23f),
    k("${idPrefix}_cl", "←", action = KeyAction.CURSOR_LEFT, w = 1f, color = BLUE, fs = 0.34f),
    k("${idPrefix}_cr", "→", action = KeyAction.CURSOR_RIGHT, w = 1f, color = BLUE, fs = 0.34f),
)

// --- German (QWERTZ, 13u) --------------------------------------------------
val DE_ALPHA: LayoutDef = LayoutDef(
    cols = 13,
    rows = listOf(
        listOf(
            digitKey("de_1", "1", "!"), digitKey("de_2", "2", "\""), digitKey("de_3", "3", "§"),
            digitKey("de_4", "4", "$"), digitKey("de_5", "5", "%"), digitKey("de_6", "6", "&"),
            digitKey("de_7", "7", "/"), digitKey("de_8", "8", "("), digitKey("de_9", "9", ")"),
            digitKey("de_0", "0", "="),
            gk("de_sz", "ß", sub = "?", sh = "?", fs = 0.34f),
            k("de_bksp", "⌫ entf", action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f, code = "Backspace"),
        ),
        listOf(
            gk("de_q", "q", code = "KeyQ"), gk("de_w", "w", code = "KeyW"),
            gk("de_e", "e", code = "KeyE"), gk("de_r", "r", code = "KeyR"),
            gk("de_t", "t", code = "KeyT"), gk("de_z", "z", code = "KeyY"),
            gk("de_u", "u", code = "KeyU"), gk("de_i", "i", code = "KeyI"),
            gk("de_o", "o", code = "KeyO"), gk("de_p", "p", code = "KeyP"),
            gk("de_ue", "ü", fs = 0.34f),
            clearKey("de_clr", "löschen"),
        ),
        listOf(
            gk("de_a", "a", code = "KeyA"), gk("de_s", "s", code = "KeyS"),
            gk("de_d", "d", code = "KeyD"), gk("de_f", "f", code = "KeyF"),
            gk("de_g", "g", code = "KeyG"), gk("de_h", "h", code = "KeyH"),
            gk("de_j", "j", code = "KeyJ"), gk("de_k", "k", code = "KeyK"),
            gk("de_l", "l", code = "KeyL"),
            gk("de_oe", "ö", fs = 0.34f), gk("de_ae", "ä", fs = 0.34f),
            searchKey("de_srch", "↵ suchen"),
        ),
        listOf(
            shiftKey("de_shift"),
            gk("de_y", "y", code = "KeyZ"), gk("de_x", "x", code = "KeyX"),
            gk("de_c", "c", code = "KeyC"), gk("de_v", "v", code = "KeyV"),
            gk("de_b", "b", code = "KeyB"), gk("de_n", "n", code = "KeyN"),
            gk("de_m", "m", code = "KeyM"),
            gk("de_comma", ",", fs = 0.34f, code = "Comma"),
            gk("de_dot", ".", fs = 0.34f, code = "Period"),
            gk("de_minus", "-", fs = 0.34f, sh = "_", sub = "_"),
            k("de_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        latinBottom13("de", "?123", "Deutsch", ".de"),
    ),
)

// --- French (AZERTY, 13u) --------------------------------------------------
val FR_ALPHA: LayoutDef = LayoutDef(
    cols = 13,
    rows = listOf(
        listOf(
            digitKey("fr_amp", "&", "1"), digitKey("fr_eacc", "é", "2"), digitKey("fr_quot", "\"", "3"),
            digitKey("fr_aq", "'", "4"), digitKey("fr_lp", "(", "5"), digitKey("fr_dash", "-", "6"),
            digitKey("fr_gr", "è", "7"), digitKey("fr_und", "_", "8"), digitKey("fr_cc", "ç", "9"),
            digitKey("fr_ag", "à", "0"),
            gk("fr_rp", ")", sub = "°", sh = "°", fs = 0.34f),
            k("fr_bksp", "⌫ suppr", action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f, code = "Backspace"),
        ),
        listOf(
            gk("fr_a", "a", code = "KeyQ"), gk("fr_z", "z", code = "KeyW"),
            gk("fr_e", "e", code = "KeyE"), gk("fr_r", "r", code = "KeyR"),
            gk("fr_t", "t", code = "KeyT"), gk("fr_y", "y", code = "KeyY"),
            gk("fr_u", "u", code = "KeyU"), gk("fr_i", "i", code = "KeyI"),
            gk("fr_o", "o", code = "KeyO"), gk("fr_p", "p", code = "KeyP"),
            gk("fr_circ", "^", fs = 0.34f),
            clearKey("fr_clr", "vider"),
        ),
        listOf(
            gk("fr_q", "q", code = "KeyA"), gk("fr_s", "s", code = "KeyS"),
            gk("fr_d", "d", code = "KeyD"), gk("fr_f", "f", code = "KeyF"),
            gk("fr_g", "g", code = "KeyG"), gk("fr_h", "h", code = "KeyH"),
            gk("fr_j", "j", code = "KeyJ"), gk("fr_k", "k", code = "KeyK"),
            gk("fr_l", "l", code = "KeyL"), gk("fr_m", "m", code = "Semicolon"),
            gk("fr_uu", "ù", code = "Quote", fs = 0.34f),
            searchKey("fr_srch", "↵ chercher"),
        ),
        listOf(
            shiftKey("fr_shift"),
            gk("fr_w", "w", code = "KeyZ"), gk("fr_x", "x", code = "KeyX"),
            gk("fr_c", "c", code = "KeyC"), gk("fr_v", "v", code = "KeyV"),
            gk("fr_b", "b", code = "KeyB"), gk("fr_n", "n", code = "KeyN"),
            gk("fr_cma", ",", fs = 0.34f), gk("fr_smi", ";", fs = 0.34f),
            gk("fr_col", ":", fs = 0.34f), gk("fr_exc", "!", fs = 0.32f),
            k("fr_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        latinBottom13("fr", "?123", "Français", ".fr"),
    ),
)

// --- Spanish (13u) ---------------------------------------------------------
val ES_ALPHA: LayoutDef = LayoutDef(
    cols = 13,
    rows = listOf(
        listOf(
            digitKey("es_1", "1", "!"), digitKey("es_2", "2", "\""), digitKey("es_3", "3", "·"),
            digitKey("es_4", "4", "$"), digitKey("es_5", "5", "%"), digitKey("es_6", "6", "&"),
            digitKey("es_7", "7", "/"), digitKey("es_8", "8", "("), digitKey("es_9", "9", ")"),
            digitKey("es_0", "0", "="),
            gk("es_iq", "¿", sub = "¡", sh = "¡", fs = 0.34f),
            k("es_bksp", "⌫ borrar", action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f, code = "Backspace"),
        ),
        listOf(
            gk("es_q", "q", code = "KeyQ"), gk("es_w", "w", code = "KeyW"),
            gk("es_e", "e", code = "KeyE"), gk("es_r", "r", code = "KeyR"),
            gk("es_t", "t", code = "KeyT"), gk("es_y", "y", code = "KeyY"),
            gk("es_u", "u", code = "KeyU"), gk("es_i", "i", code = "KeyI"),
            gk("es_o", "o", code = "KeyO"), gk("es_p", "p", code = "KeyP"),
            gk("es_at", "@", fs = 0.3f),
            clearKey("es_clr", "limpiar"),
        ),
        listOf(
            gk("es_a", "a", code = "KeyA"), gk("es_s", "s", code = "KeyS"),
            gk("es_d", "d", code = "KeyD"), gk("es_f", "f", code = "KeyF"),
            gk("es_g", "g", code = "KeyG"), gk("es_h", "h", code = "KeyH"),
            gk("es_j", "j", code = "KeyJ"), gk("es_k", "k", code = "KeyK"),
            gk("es_l", "l", code = "KeyL"), gk("es_n", "ñ", code = "Semicolon", fs = 0.34f),
            gk("es_acu", "´", code = "Quote", fs = 0.34f),
            searchKey("es_srch", "↵ buscar"),
        ),
        listOf(
            shiftKey("es_shift"),
            gk("es_z", "z", code = "KeyZ"), gk("es_x", "x", code = "KeyX"),
            gk("es_c", "c", code = "KeyC"), gk("es_v", "v", code = "KeyV"),
            gk("es_b", "b", code = "KeyB"), gk("es_n2", "n", code = "KeyN"),
            gk("es_m", "m", code = "KeyM"),
            gk("es_comma", ",", fs = 0.34f), gk("es_qm", "?", fs = 0.32f),
            gk("es_ex", "!", fs = 0.32f),
            k("es_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        latinBottom13("es", "?123", "Español", ".es"),
    ),
)

// --- Italian (13u) ---------------------------------------------------------
val IT_ALPHA: LayoutDef = LayoutDef(
    cols = 13,
    rows = listOf(
        listOf(
            digitKey("it_1", "1", "!"), digitKey("it_2", "2", "\""), digitKey("it_3", "3", "£"),
            digitKey("it_4", "4", "$"), digitKey("it_5", "5", "%"), digitKey("it_6", "6", "&"),
            digitKey("it_7", "7", "/"), digitKey("it_8", "8", "("), digitKey("it_9", "9", ")"),
            digitKey("it_0", "0", "="),
            gk("it_ap", "'", sub = "?", sh = "?", fs = 0.34f),
            k("it_bksp", "⌫ cancella", action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f, code = "Backspace"),
        ),
        listOf(
            gk("it_q", "q", code = "KeyQ"), gk("it_w", "w", code = "KeyW"),
            gk("it_e", "e", code = "KeyE"), gk("it_r", "r", code = "KeyR"),
            gk("it_t", "t", code = "KeyT"), gk("it_y", "y", code = "KeyY"),
            gk("it_u", "u", code = "KeyU"), gk("it_i", "i", code = "KeyI"),
            gk("it_o", "o", code = "KeyO"), gk("it_p", "p", code = "KeyP"),
            gk("it_gr", "è", sh = "é", fs = 0.34f),
            clearKey("it_clr", "pulisci"),
        ),
        listOf(
            gk("it_a", "a", code = "KeyA"), gk("it_s", "s", code = "KeyS"),
            gk("it_d", "d", code = "KeyD"), gk("it_f", "f", code = "KeyF"),
            gk("it_g", "g", code = "KeyG"), gk("it_h", "h", code = "KeyH"),
            gk("it_j", "j", code = "KeyJ"), gk("it_k", "k", code = "KeyK"),
            gk("it_l", "l", code = "KeyL"),
            gk("it_o2", "ò", code = "Semicolon", fs = 0.34f),
            gk("it_a2", "à", code = "Quote", fs = 0.34f),
            searchKey("it_srch", "↵ cerca"),
        ),
        listOf(
            shiftKey("it_shift"),
            gk("it_z", "z", code = "KeyZ"), gk("it_x", "x", code = "KeyX"),
            gk("it_c", "c", code = "KeyC"), gk("it_v", "v", code = "KeyV"),
            gk("it_b", "b", code = "KeyB"), gk("it_n", "n", code = "KeyN"),
            gk("it_m", "m", code = "KeyM"),
            gk("it_comma", ",", fs = 0.34f), gk("it_dot", ".", fs = 0.34f),
            gk("it_u2", "ù", fs = 0.34f),
            k("it_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        latinBottom13("it", "?123", "Italiano", ".it"),
    ),
)

// --- Portuguese ABNT (13u) -------------------------------------------------
val PT_ALPHA: LayoutDef = LayoutDef(
    cols = 13,
    rows = listOf(
        listOf(
            digitKey("pt_1", "1", "!"), digitKey("pt_2", "2", "@"), digitKey("pt_3", "3", "#"),
            digitKey("pt_4", "4", "$"), digitKey("pt_5", "5", "%"), digitKey("pt_6", "6", "¬"),
            digitKey("pt_7", "7", "&"), digitKey("pt_8", "8", "*"), digitKey("pt_9", "9", "("),
            digitKey("pt_0", "0", ")"),
            gk("pt_dash", "-", sub = "_", sh = "_", fs = 0.34f),
            k("pt_bksp", "⌫ apagar", action = KeyAction.BACKSPACE, w = 2f, color = ORANGE, fs = 0.25f, code = "Backspace"),
        ),
        listOf(
            gk("pt_q", "q", code = "KeyQ"), gk("pt_w", "w", code = "KeyW"),
            gk("pt_e", "e", code = "KeyE"), gk("pt_r", "r", code = "KeyR"),
            gk("pt_t", "t", code = "KeyT"), gk("pt_y", "y", code = "KeyY"),
            gk("pt_u", "u", code = "KeyU"), gk("pt_i", "i", code = "KeyI"),
            gk("pt_o", "o", code = "KeyO"), gk("pt_p", "p", code = "KeyP"),
            gk("pt_acu", "´", fs = 0.34f),
            clearKey("pt_clr", "limpar"),
        ),
        listOf(
            gk("pt_a", "a", code = "KeyA"), gk("pt_s", "s", code = "KeyS"),
            gk("pt_d", "d", code = "KeyD"), gk("pt_f", "f", code = "KeyF"),
            gk("pt_g", "g", code = "KeyG"), gk("pt_h", "h", code = "KeyH"),
            gk("pt_j", "j", code = "KeyJ"), gk("pt_k", "k", code = "KeyK"),
            gk("pt_l", "l", code = "KeyL"),
            gk("pt_c", "ç", code = "Semicolon", fs = 0.34f),
            gk("pt_til", "~", code = "Quote", fs = 0.34f),
            searchKey("pt_srch", "↵ buscar"),
        ),
        listOf(
            shiftKey("pt_shift"),
            gk("pt_z", "z", code = "KeyZ"), gk("pt_x", "x", code = "KeyX"),
            gk("pt_c2", "c", code = "KeyC"), gk("pt_v", "v", code = "KeyV"),
            gk("pt_b", "b", code = "KeyB"), gk("pt_n", "n", code = "KeyN"),
            gk("pt_m", "m", code = "KeyM"),
            gk("pt_comma", ",", fs = 0.34f), gk("pt_dot", ".", fs = 0.34f),
            gk("pt_smi", ";", fs = 0.34f),
            k("pt_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        latinBottom13("pt", "?123", "Português", ".br"),
    ),
)

// --- Turkish Q (14u) -------------------------------------------------------
val TR_ALPHA: LayoutDef = LayoutDef(
    cols = 14,
    rows = listOf(
        listOf(
            digitKey("tr_1", "1", "!"), digitKey("tr_2", "2", "\""), digitKey("tr_3", "3", "^"),
            digitKey("tr_4", "4", "&"), digitKey("tr_5", "5", "%"), digitKey("tr_6", "6", "'"),
            digitKey("tr_7", "7", "("), digitKey("tr_8", "8", ")"), digitKey("tr_9", "9", "="),
            digitKey("tr_0", "0", "?"),
            gk("tr_star", "*", sub = "*", sh = "*", fs = 0.34f),
            gk("tr_dash", "-", sub = "_", sh = "_", fs = 0.34f),
            backspace14("tr", "⌫ sil"),
        ),
        listOf(
            gk("tr_q", "q", code = "KeyQ"), gk("tr_w", "w", code = "KeyW"),
            gk("tr_e", "e", code = "KeyE"), gk("tr_r", "r", code = "KeyR"),
            gk("tr_t", "t", code = "KeyT"), gk("tr_y", "y", code = "KeyY"),
            gk("tr_u", "u", code = "KeyU"), gk("tr_idot", "ı", sh = "I", code = "KeyI"),
            gk("tr_o", "o", code = "KeyO"), gk("tr_p", "p", code = "KeyP"),
            gk("tr_g", "ğ", fs = 0.34f), gk("tr_ue", "ü", fs = 0.34f),
            clearKey("tr_clr", "temizle"),
        ),
        listOf(
            gk("tr_a", "a", code = "KeyA"), gk("tr_s", "s", code = "KeyS"),
            gk("tr_d", "d", code = "KeyD"), gk("tr_f", "f", code = "KeyF"),
            gk("tr_g2", "g", code = "KeyG"), gk("tr_h", "h", code = "KeyH"),
            gk("tr_j", "j", code = "KeyJ"), gk("tr_k", "k", code = "KeyK"),
            gk("tr_l", "l", code = "KeyL"), gk("tr_sh", "ş", code = "Semicolon", fs = 0.34f),
            gk("tr_i", "i", sh = "İ", code = "Quote", fs = 0.34f),
            gk("tr_comma", ",", fs = 0.34f),
            searchKey("tr_srch", "↵ ara"),
        ),
        listOf(
            shiftKey("tr_shift", fs = 0.34f),
            gk("tr_z", "z", code = "KeyZ"), gk("tr_x", "x", code = "KeyX"),
            gk("tr_c", "c", code = "KeyC"), gk("tr_v", "v", code = "KeyV"),
            gk("tr_b", "b", code = "KeyB"), gk("tr_n", "n", code = "KeyN"),
            gk("tr_m", "m", code = "KeyM"),
            gk("tr_oe", "ö", fs = 0.34f), gk("tr_cc", "ç", fs = 0.34f),
            gk("tr_qm", "?", fs = 0.32f), gk("tr_ex", "!", fs = 0.32f),
            k("tr_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        bottom14("tr", "?123", "Türkçe", ".tr", ".com"),
    ),
)

// --- Russian ЙЦУКЕН (14u) --------------------------------------------------
val RU_ALPHA: LayoutDef = LayoutDef(
    cols = 14,
    rows = listOf(
        listOf(
            digitKey("ru_1", "1", "!"), digitKey("ru_2", "2", "\""), digitKey("ru_3", "3", "№"),
            digitKey("ru_4", "4", ";"), digitKey("ru_5", "5", "%"), digitKey("ru_6", "6", ":"),
            digitKey("ru_7", "7", "?"), digitKey("ru_8", "8", "*"), digitKey("ru_9", "9", "("),
            digitKey("ru_0", "0", ")"),
            gk("ru_dash", "-", sub = "_", sh = "_", fs = 0.34f),
            gk("ru_eq", "=", sub = "+", sh = "+", fs = 0.34f),
            backspace14("ru", "⌫ удалить"),
        ),
        listOf(
            gk("ru_q", "й", code = "KeyQ"), gk("ru_w", "ц", code = "KeyW"),
            gk("ru_e", "у", code = "KeyR"), gk("ru_r", "к", code = "KeyT"),
            gk("ru_t", "е", code = "KeyY"),
            gk("ru_y", "н", code = "KeyU"), gk("ru_u", "г", code = "KeyI"),
            gk("ru_i", "ш", code = "KeyO"), gk("ru_o", "щ", code = "KeyP"),
            gk("ru_p", "з", fs = 0.34f), gk("ru_br", "х", fs = 0.34f),
            gk("ru_brs", "ъ", fs = 0.34f),
            clearKey("ru_clr", "сброс"),
        ),
        listOf(
            gk("ru_f", "ф", code = "KeyA"), gk("ru_ya", "ы", code = "KeyS"),
            gk("ru_v", "в", code = "KeyD"), gk("ru_a", "а", code = "KeyF"),
            gk("ru_p2", "п", code = "KeyG"), gk("ru_r2", "р", code = "KeyH"),
            gk("ru_o2", "о", code = "KeyJ"), gk("ru_l", "л", code = "KeyK"),
            gk("ru_d", "д", code = "KeyL"), gk("ru_zh", "ж", code = "Semicolon"),
            gk("ru_e2", "э", code = "Quote"),
            gk("ru_dot", ".", fs = 0.34f),
            searchKey("ru_srch", "↵ поиск"),
        ),
        listOf(
            shiftKey("ru_shift", fs = 0.34f),
            gk("ru_yo2", "ё", code = "KeyZ"), gk("ru_ya2", "я", code = "KeyX"),
            gk("ru_ch", "ч", code = "KeyC"), gk("ru_s", "с", code = "KeyV"),
            gk("ru_m", "м", code = "KeyB"), gk("ru_i2", "и", code = "KeyN"),
            gk("ru_t2", "т", code = "KeyM"), gk("ru_soft", "ь", code = "Comma"),
            gk("ru_be", "б", code = "Period"), gk("ru_yu", "ю", code = "Slash"),
            gk("ru_comma", ",", fs = 0.34f),
            k("ru_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        bottom14("ru", "?123", "Русский", ".ru", ".com"),
    ),
)

// --- Arabic (14u) ----------------------------------------------------------
val AR_ALPHA: LayoutDef = LayoutDef(
    cols = 14,
    rows = listOf(
        listOf(
            digitKey("ar_1", "١", "1"), digitKey("ar_2", "٢", "2"), digitKey("ar_3", "٣", "3"),
            digitKey("ar_4", "٤", "4"), digitKey("ar_5", "٥", "5"), digitKey("ar_6", "٦", "6"),
            digitKey("ar_7", "٧", "7"), digitKey("ar_8", "٨", "8"), digitKey("ar_9", "٩", "9"),
            digitKey("ar_0", "٠", "0"),
            gk("ar_th", "ذ", sub = "ّ", sh = "ّ", fs = 0.34f),
            gk("ar_qm", "؟", sub = "!", sh = "!", fs = 0.34f),
            backspace14("ar", "⌫ حذف"),
        ),
        listOf(
            gk("ar_sad", "ض", sh = "َ", code = "KeyQ"), gk("ar_swn", "ص", sh = "ً", code = "KeyW"),
            gk("ar_the", "ث", sh = "ُ", code = "KeyE"), gk("ar_qaf", "ق", sh = "ٌ", code = "KeyR"),
            gk("ar_feh", "ف", sh = "ـ", code = "KeyT"), gk("ar_ghn", "غ", sh = "إ", code = "KeyY"),
            gk("ar_ain", "ع", sh = "‘", code = "KeyU"), gk("ar_heh", "ه", sh = "÷", code = "KeyI"),
            gk("ar_kha", "خ", sh = "×", code = "KeyO"), gk("ar_hah", "ح", sh = "؛", code = "KeyP"),
            gk("ar_jim", "ج", sh = "[", code = "BracketLeft"), gk("ar_del", "د", sh = "]", code = "BracketRight"),
            clearKey("ar_clr", "مسح"),
        ),
        listOf(
            gk("ar_she", "ش", sh = "ِ", code = "KeyA"), gk("ar_seen", "س", sh = "ٍ", code = "KeyS"),
            gk("ar_yeh", "ي", sh = "]", code = "KeyD"), gk("ar_beh", "ب", sh = "[", code = "KeyF"),
            gk("ar_lam", "ل", sh = "/", code = "KeyG"), gk("ar_alef", "ا", sh = "أ", code = "KeyH"),
            gk("ar_teh", "ت", code = "KeyJ"), gk("ar_noon", "ن", sh = "،", code = "KeyK"),
            gk("ar_meem", "م", sh = "/", code = "KeyL"), gk("ar_kaf", "ك", code = "Semicolon"),
            gk("ar_tah", "ط", code = "Quote"),
            gk("ar_comma", "،", fs = 0.34f),
            searchKey("ar_srch", "بحث ↵"),
        ),
        listOf(
            shiftKey("ar_shift", fs = 0.34f),
            gk("ar_hamz", "ئ", sh = "~", code = "KeyZ"), gk("ar_dotless", "ء", sh = "ْ", code = "KeyX"),
            gk("ar_waw2", "ؤ", sh = "}", code = "KeyC"), gk("ar_reh", "ر", sh = "{", code = "KeyV"),
            gk("ar_lamal", "لا", code = "KeyB"), gk("ar_alefmr", "ى", sh = "آ", code = "KeyN"),
            gk("ar_tehmar", "ة", sh = "’", code = "KeyM"), gk("ar_waw", "و", code = "Comma"),
            gk("ar_zeh", "ز", fs = 0.34f), gk("ar_zah", "ظ", sh = "؟", fs = 0.34f),
            gk("ar_dot", ".", fs = 0.34f),
            k("ar_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        bottom14("ar", "١٢٣", "العربية", ".com", ".ar"),
    ),
)

// --- Urdu (14u) ------------------------------------------------------------
val UR_ALPHA: LayoutDef = LayoutDef(
    cols = 14,
    rows = listOf(
        listOf(
            digitKey("ur_1", "1", "!"), digitKey("ur_2", "2", "@"), digitKey("ur_3", "3", "#"),
            digitKey("ur_4", "4", "$"), digitKey("ur_5", "5", "%"), digitKey("ur_6", "6", "^"),
            digitKey("ur_7", "7", "&"), digitKey("ur_8", "8", "*"), digitKey("ur_9", "9", "("),
            digitKey("ur_0", "0", ")"),
            gk("ur_dash", "-", sub = "_", sh = "_", fs = 0.34f),
            gk("ur_eq", "=", sub = "+", sh = "+", fs = 0.34f),
            backspace14("ur", "⌫ حذف"),
        ),
        listOf(
            gk("ur_qaf", "ق", sh = "ْ", code = "KeyQ"), gk("ur_waw", "و", code = "KeyW"),
            gk("ur_ain", "ع", code = "KeyE"), gk("ur_reh", "ر", sh = "ڑ", code = "KeyR"),
            gk("ur_teh", "ت", sh = "ٹ", code = "KeyT"), gk("ur_ye2", "ے", code = "KeyY"),
            gk("ur_hamz", "ء", sh = "،", code = "KeyU"), gk("ur_yeh", "ی", sh = "ٰ", code = "KeyI"),
            gk("ur_he", "ہ", sh = "ۃ", code = "KeyO"), gk("ur_pe", "پ", sh = "ُ", code = "KeyP"),
            gk("ur_tt", "ٹ", fs = 0.34f), gk("ur_dd", "ڈ", fs = 0.34f),
            clearKey("ur_clr", "صاف"),
        ),
        listOf(
            gk("ur_alef", "ا", sh = "أ", code = "KeyA"), gk("ur_seen", "س", sh = "ص", code = "KeyS"),
            gk("ur_dal", "د", sh = "ڈ", code = "KeyD"), gk("ur_feh", "ف", sh = "ِ", code = "KeyF"),
            gk("ur_gaf", "گ", sh = "غ", code = "KeyG"), gk("ur_doach", "ھ", sh = "ح", code = "KeyH"),
            gk("ur_jim", "ج", sh = "ض", code = "KeyJ"), gk("ur_kaf", "ک", sh = "خ", code = "KeyK"),
            gk("ur_lam", "ل", code = "KeyL"), gk("ur_rr", "ڑ", code = "Semicolon"),
            gk("ur_nn", "ں", code = "Quote"),
            gk("ur_comma", "،", fs = 0.34f),
            searchKey("ur_srch", "تلاش ↵"),
        ),
        listOf(
            shiftKey("ur_shift", fs = 0.34f),
            gk("ur_zee", "ز", sh = "ذ", code = "KeyZ"), gk("ur_shin", "ش", sh = "ژ", code = "KeyX"),
            gk("ur_che", "چ", sh = "ث", code = "KeyC"), gk("ur_tah", "ط", sh = "ظ", code = "KeyV"),
            gk("ur_beh", "ب", code = "KeyB"), gk("ur_noon", "ن", sh = "ں", code = "KeyN"),
            gk("ur_meem", "م", code = "KeyM"), gk("ur_zhe", "ژ", fs = 0.34f),
            gk("ur_dot", "۔", fs = 0.34f), gk("ur_qm", "؟", fs = 0.34f),
            gk("ur_ex", "!", fs = 0.32f),
            k("ur_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        bottom14("ur", "۱۲۳", "اردو", ".pk", ".com"),
    ),
)

// --- Hindi InScript (14u) --------------------------------------------------
val HI_ALPHA: LayoutDef = LayoutDef(
    cols = 14,
    rows = listOf(
        listOf(
            digitKey("hi_1", "१", "1"), digitKey("hi_2", "२", "2"), digitKey("hi_3", "३", "3"),
            digitKey("hi_4", "४", "4"), digitKey("hi_5", "५", "5"), digitKey("hi_6", "६", "6"),
            digitKey("hi_7", "७", "7"), digitKey("hi_8", "८", "8"), digitKey("hi_9", "९", "9"),
            digitKey("hi_0", "०", "0"),
            gk("hi_dash", "-", sub = "_", sh = "_", fs = 0.34f),
            gk("hi_eq", "=", sub = "+", sh = "+", fs = 0.34f),
            backspace14("hi", "⌫ हटाएँ"),
        ),
        listOf(
            gk("hi_o2u", "ौ", sh = "औ", code = "KeyQ"), gk("hi_ai", "ै", sh = "ऐ", code = "KeyW"),
            gk("hi_aa", "ा", sh = "आ", code = "KeyE"), gk("hi_ii", "ी", sh = "ई", code = "KeyR"),
            gk("hi_uu", "ू", sh = "ऊ", code = "KeyT"), gk("hi_ba", "ब", sh = "भ", code = "KeyY"),
            gk("hi_ha", "ह", sh = "ङ", code = "KeyU"), gk("hi_ga", "ग", sh = "घ", code = "KeyI"),
            gk("hi_da", "द", sh = "ध", code = "KeyO"), gk("hi_ja", "ज", sh = "झ", code = "KeyP"),
            gk("hi_dda", "ड", sh = "ढ", fs = 0.34f), gk("hi_nukta", "़", sh = "ञ", fs = 0.34f),
            clearKey("hi_clr", "साफ़"),
        ),
        listOf(
            gk("hi_o", "ो", sh = "ओ", code = "KeyA"), gk("hi_e", "े", sh = "ए", code = "KeyS"),
            gk("hi_halant", "्", sh = "अ", code = "KeyD"), gk("hi_i", "ि", sh = "इ", code = "KeyF"),
            gk("hi_u", "ु", sh = "उ", code = "KeyG"), gk("hi_pa", "प", sh = "फ", code = "KeyH"),
            gk("hi_ra", "र", sh = "ऱ", code = "KeyJ"), gk("hi_ka", "क", sh = "ख", code = "KeyK"),
            gk("hi_ta", "त", sh = "थ", code = "KeyL"), gk("hi_cha", "च", sh = "छ", code = "Semicolon"),
            gk("hi_tta", "ट", sh = "ठ", code = "Quote"),
            k("hi_danda", "।", char = "।", fs = 0.34f),
            searchKey("hi_srch", "खोज ↵"),
        ),
        listOf(
            shiftKey("hi_shift", fs = 0.34f),
            gk("hi_e2", "ॆ", sh = "ऎ", code = "KeyZ"), gk("hi_anus", "ं", sh = "ँ", code = "KeyX"),
            gk("hi_ma", "म", sh = "ण", code = "KeyC"), gk("hi_na", "न", sh = "ऩ", code = "KeyV"),
            gk("hi_va", "व", sh = "ऴ", code = "KeyB"), gk("hi_la", "ल", sh = "ळ", code = "KeyN"),
            gk("hi_sa", "स", sh = "श", code = "KeyM"), gk("hi_comma", ",", sh = "ष", code = "Comma"),
            gk("hi_dot", ".", sh = "।", code = "Period"), gk("hi_ya", "य", sh = "य़", fs = 0.34f),
            gk("hi_qm", "?", fs = 0.32f),
            k("hi_com", ".com", char = ".com", w = 1.5f, color = DARK, fs = 0.23f),
        ),
        bottom14("hi", "१२३", "हिन्दी", ".in", ".com"),
    ),
)

// ---------------------------------------------------------------------------
// Registry
// ---------------------------------------------------------------------------

private val WESTERN_DIGITS = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val FA_DIGITS = listOf("۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۰")
private val AR_DIGITS = listOf("١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠")
private val HI_DIGITS = listOf("१", "२", "३", "४", "५", "६", "७", "८", "९", "०")

fun alphaLayout(lang: Language): LayoutDef = when (lang) {
    Language.EN -> TV_EN_ALPHA
    Language.FA -> TV_FA_ALPHA
    Language.AR -> AR_ALPHA
    Language.UR -> UR_ALPHA
    Language.HI -> HI_ALPHA
    Language.RU -> RU_ALPHA
    Language.TR -> TR_ALPHA
    Language.DE -> DE_ALPHA
    Language.FR -> FR_ALPHA
    Language.ES -> ES_ALPHA
    Language.IT -> IT_ALPHA
    Language.PT -> PT_ALPHA
}

fun symLayout(lang: Language): LayoutDef = when (lang) {
    Language.EN -> TV_EN_SYM
    Language.FA -> TV_FA_SYM
    Language.AR -> arabicSym14(lang.labels, AR_DIGITS)
    Language.UR -> arabicSym14(lang.labels, FA_DIGITS)
    Language.HI -> westernSym14(lang.labels, HI_DIGITS)
    Language.RU, Language.TR -> westernSym14(lang.labels, WESTERN_DIGITS)
    Language.DE, Language.FR, Language.ES, Language.IT, Language.PT -> latinSym13(lang.labels)
}

fun layoutOf(lang: Language, layer: Layer): LayoutDef =
    if (layer == Layer.SYM) symLayout(lang) else alphaLayout(lang)

val ALL_LAYOUTS: List<LayoutDef>
    get() = Language.entries.flatMap { listOf(alphaLayout(it), symLayout(it)) }
