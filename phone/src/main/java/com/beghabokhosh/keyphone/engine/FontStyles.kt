package com.beghabokhosh.keyphone.engine

/**
 * "Fancy fonts" — the marquee feature of FontsType.apk: type with styled
 * Unicode fonts. Latin letters/digits are mapped to their stylistic set
 * code points; anything else (Persian, emoji, punctuation without a
 * mapping) passes through unchanged.
 */
object FontStyles {

    const val NORMAL = 0
    const val BOLD = 1
    const val ITALIC = 2
    const val BOLD_ITALIC = 3
    const val MONO = 4
    const val DOUBLE = 5
    const val SCRIPT = 6
    const val FRAKTUR = 7
    const val FULLWIDTH = 8
    const val SMALLCAPS = 9
    const val UPSIDE = 10
    const val CIRCLED = 11

    const val COUNT = 12

    /** Ranged code-point table builder: maps A/a/0.. to [upperBase]/[lowerBase]/[digitBase]. */
    private fun range(upperBase: Int, lowerBase: Int, digitBase: Int = -1): HashMap<Int, Int> {
        val m = HashMap<Int, Int>()
        for (i in 0..25) {
            m['A'.code + i] = upperBase + i
            m['a'.code + i] = lowerBase + i
        }
        if (digitBase >= 0) for (i in 0..9) m['0'.code + i] = digitBase + i
        return m
    }

    private val BOLD_M = range(0x1D400, 0x1D41A, 0x1D7CE)
    private val ITALIC_M = range(0x1D434, 0x1D44E)
    private val BOLD_ITALIC_M = range(0x1D468, 0x1D482)
    private val MONO_M = range(0x1D670, 0x1D68A, 0x1D7F6)
    private val DOUBLE_M = range(0x1D538, 0x1D552, 0x1D7D8)

    // Script/Fraktur have holes in the block — use the dedicated code points.
    private val SCRIPT_M = range(0x1D49C, 0x1D4B6).apply {
        put('B'.code, 0x212C)
        put('E'.code, 0x2130)
        put('F'.code, 0x2131)
        put('H'.code, 0x210B)
        put('I'.code, 0x2110)
        put('L'.code, 0x2112)
        put('M'.code, 0x2133)
        put('R'.code, 0x211B)
    }
    private val FRAKTUR_M = range(0x1D504, 0x1D51E).apply {
        put('C'.code, 0x212D)
        put('H'.code, 0x210C)
        put('I'.code, 0x2111)
        put('R'.code, 0x211C)
        put('Z'.code, 0x2128)
    }

    private val FULLWIDTH_M = range(0xFF21, 0xFF41, 0xFF10)

    private val SMALLCAPS_M = mapOf(
        'A'.code to 0x1D00, 'B'.code to 0x1D04, 'C'.code to 0x1D05, 'D'.code to 0x1D06, 'E'.code to 0x1D07,
        'F'.code to 0xA730, 'G'.code to 0x1D0D, 'H'.code to 0x1D0E, 'I'.code to 0x1D0A, 'J'.code to 0x1D0B,
        'K'.code to 0x1D0B, 'L'.code to 0x1D0C, 'M'.code to 0x1D0F, 'N'.code to 0x1D0F, 'O'.code to 0x1D0F,
        'P'.code to 0x1D18, 'Q'.code to 0x1D1A, 'R'.code to 0x1D1B, 'S'.code to 0x1D1C, 'T'.code to 0x1D1B,
        'U'.code to 0x1D1C, 'V'.code to 0x1D20, 'W'.code to 0x1D21, 'X'.code to 0x1D22, 'Y'.code to 0x1D23,
        'Z'.code to 0x1D24,
        'a'.code to 0x1D00, 'b'.code to 0x1D04, 'c'.code to 0x1D05, 'd'.code to 0x1D06, 'e'.code to 0x1D07,
        'f'.code to 0xA730, 'g'.code to 0x1D0D, 'h'.code to 0x1D0E, 'i'.code to 0x1D0A, 'j'.code to 0x1D0B,
        'k'.code to 0x1D0B, 'l'.code to 0x1D0C, 'm'.code to 0x1D0F, 'n'.code to 0x1D0F, 'o'.code to 0x1D0F,
        'p'.code to 0x1D18, 'q'.code to 0x1D1A, 'r'.code to 0x1D1B, 's'.code to 0x1D1C, 't'.code to 0x1D1B,
        'u'.code to 0x1D1C, 'v'.code to 0x1D20, 'w'.code to 0x1D21, 'x'.code to 0x1D22, 'y'.code to 0x1D23,
        'z'.code to 0x1D24,
    )

    private val UPSIDE_M: Map<Int, Int> = buildMap {
        putAll(
            mapOf(
                'a'.code to 0x0250, 'b'.code to 0x0254, 'c'.code to 0x0254, 'd'.code to 0x0256, 'e'.code to 0x01DD,
                'f'.code to 0x025F, 'g'.code to 0x0183, 'h'.code to 0x0265, 'i'.code to 0x0268, 'j'.code to 0x027E,
                'k'.code to 0x029E, 'l'.code to 0x026C, 'm'.code to 0x026F, 'n'.code to 0x0279, 'o'.code to 0x0254,
                'p'.code to 0x0258, 'q'.code to 0x0256, 'r'.code to 0x027E, 's'.code to 0x0282, 't'.code to 0x0287,
                'u'.code to 0x028C, 'v'.code to 0x028C, 'w'.code to 0x028D, 'x'.code to 0x0292, 'y'.code to 0x028E,
                'z'.code to 0x0290,
                'A'.code to 0x2200, 'B'.code to 0x1D2F, 'C'.code to 0x2183, 'D'.code to 0x2145, 'E'.code to 0x2130,
                'F'.code to 0x2131, 'G'.code to 0x2141, 'H'.code to 0x210C, 'I'.code to 0x2111, 'J'.code to 0x210D,
                'K'.code to 0x210E, 'L'.code to 0x2142, 'M'.code to 0x2133, 'N'.code to 0x2229, 'O'.code to 0x2299,
                'P'.code to 0x2295, 'Q'.code to 0x2294, 'R'.code to 0x211C, 'S'.code to 0x1D2E, 'T'.code to 0x22A4,
                'U'.code to 0x2228, 'V'.code to 0x2227, 'W'.code to 0x2228, 'X'.code to 0x2293, 'Y'.code to 0x2144,
                'Z'.code to 0x03B6,
                '0'.code to 0x2299, '1'.code to 0x2132, '2'.code to 0x2141, '3'.code to 0x2182, '4'.code to 0x2146,
                '5'.code to 0x2147, '6'.code to 0x2148, '7'.code to 0x2149, '8'.code to 0x229E, '9'.code to 0x214A,
                '.'.code to 0x02D9, ','.code to 0x02BD, '?'.code to 0x00BF, '!'.code to 0x00A1,
                '('.code to 0x2985, ')'.code to 0x2986, '\''.code to 0x02BC, '"'.code to 0x201D,
                '<'.code to 0x003E, '>'.code to 0x003C, '_'.code to 0x00AF,
            ),
        )
    }

    private val CIRCLED_M: Map<Int, Int> = buildMap {
        put('A'.code, 0x24B6)
        for (i in 1..25) put('A'.code + i, 0x24B6 + i)
        put('a'.code, 0x24D0)
        for (i in 1..25) put('a'.code + i, 0x24D0 + i)
        put('0'.code, 0x24EA)
        for (i in 1..9) put('0'.code + i, 0x2460 + i - 1)
    }

    private val TABLES: Array<Map<Int, Int>?> = arrayOf(
        null,               // NORMAL
        BOLD_M,
        ITALIC_M,
        BOLD_ITALIC_M,
        MONO_M,
        DOUBLE_M,
        SCRIPT_M,
        FRAKTUR_M,
        FULLWIDTH_M,
        SMALLCAPS_M,
        UPSIDE_M,
        CIRCLED_M,
    )

    /** Transform [text] with the font style [style] (Latin-only mapping). */
    fun apply(style: Int, text: String): String {
        if (style <= NORMAL || style >= COUNT || text.isEmpty()) return text
        val table = TABLES[style] ?: return text
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val mapped = table[cp]
            if (mapped != null) sb.appendCodePoint(mapped) else sb.appendCodePoint(cp)
            i += Character.charCount(cp)
        }
        return sb.toString()
    }
}
