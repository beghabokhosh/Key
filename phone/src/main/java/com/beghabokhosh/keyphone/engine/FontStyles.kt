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
        'A' to 0x1D00, 'B' to 0x1D04, 'C' to 0x1D05, 'D' to 0x1D06, 'E' to 0x1D07,
        'F' to 0xA730, 'G' to 0x1D0D, 'H' to 0x1D0E, 'I' to 0x1D0A, 'J' to 0x1D0B,
        'K' to 0x1D0B, 'L' to 0x1D0C, 'M' to 0x1D0F, 'N' to 0x1D0F, 'O' to 0x1D0F,
        'P' to 0x1D18, 'Q' to 0x1D1A, 'R' to 0x1D1B, 'S' to 0x1D1C, 'T' to 0x1D1B,
        'U' to 0x1D1C, 'V' to 0x1D20, 'W' to 0x1D21, 'X' to 0x1D22, 'Y' to 0x1D23,
        'Z' to 0x1D24,
        'a' to 0x1D00, 'b' to 0x1D04, 'c' to 0x1D05, 'd' to 0x1D06, 'e' to 0x1D07,
        'f' to 0xA730, 'g' to 0x1D0D, 'h' to 0x1D0E, 'i' to 0x1D0A, 'j' to 0x1D0B,
        'k' to 0x1D0B, 'l' to 0x1D0C, 'm' to 0x1D0F, 'n' to 0x1D0F, 'o' to 0x1D0F,
        'p' to 0x1D18, 'q' to 0x1D1A, 'r' to 0x1D1B, 's' to 0x1D1C, 't' to 0x1D1B,
        'u' to 0x1D1C, 'v' to 0x1D20, 'w' to 0x1D21, 'x' to 0x1D22, 'y' to 0x1D23,
        'z' to 0x1D24,
    )

    private val UPSIDE_M: Map<Int, Int> = buildMap {
        putAll(
            mapOf(
                'a' to 0x0250, 'b' to 0x0254, 'c' to 0x0254, 'd' to 0x0256, 'e' to 0x01DD,
                'f' to 0x025F, 'g' to 0x0183, 'h' to 0x0265, 'i' to 0x0268, 'j' to 0x027E,
                'k' to 0x029E, 'l' to 0x026C, 'm' to 0x026F, 'n' to 0x0279, 'o' to 0x0254,
                'p' to 0x0258, 'q' to 0x0256, 'r' to 0x027E, 's' to 0x0282, 't' to 0x0287,
                'u' to 0x028C, 'v' to 0x028C, 'w' to 0x028D, 'x' to 0x0292, 'y' to 0x028E,
                'z' to 0x0290,
                'A' to 0x2200, 'B' to 0x1D2F, 'C' to 0x2183, 'D' to 0x2145, 'E' to 0x2130,
                'F' to 0x2131, 'G' to 0x2141, 'H' to 0x210C, 'I' to 0x2111, 'J' to 0x210D,
                'K' to 0x210E, 'L' to 0x2142, 'M' to 0x2133, 'N' to 0x2229, 'O' to 0x2299,
                'P' to 0x2295, 'Q' to 0x2294, 'R' to 0x211C, 'S' to 0x1D2E, 'T' to 0x22A4,
                'U' to 0x2228, 'V' to 0x2227, 'W' to 0x2228, 'X' to 0x2293, 'Y' to 0x2144,
                'Z' to 0x03B6,
                '0' to 0x2299, '1' to 0x2132, '2' to 0x2141, '3' to 0x2182, '4' to 0x2146,
                '5' to 0x2147, '6' to 0x2148, '7' to 0x2149, '8' to 0x229E, '9' to 0x214A,
                '.' to 0x02D9, ',' to 0x02BD, '?' to 0x00BF, '!' to 0x00A1,
                '(' to 0x2985, ')' to 0x2986, '\'' to 0x02BC, '"' to 0x201D,
                '<' to 0x003E, '>' to 0x003C, '_' to 0x00AF,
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
