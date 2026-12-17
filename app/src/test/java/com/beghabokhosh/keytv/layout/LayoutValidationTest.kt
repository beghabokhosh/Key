package com.beghabokhosh.keytv.layout

import com.beghabokhosh.keytv.engine.EngineListener
import com.beghabokhosh.keytv.engine.KeyboardEngine
import com.beghabokhosh.keytv.engine.ShiftMode
import com.beghabokhosh.keytv.engine.TextSink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Port of the web build validation (row sums per reference layout) plus
 * behavioural tests of the ported state machine. The reference sums live in
 * `web/src/layouts.ts` ("11 × 1u + 2u = 13.0u" comments).
 */
class LayoutValidationTest {

    private class RecordingSink : TextSink {
        private val buffer = StringBuilder()
        var caret: Int = 0
            private set

        override fun insert(text: String) {
            buffer.insert(caret, text)
            caret += text.length
        }

        override fun backspace() {
            if (caret == 0) return
            buffer.deleteCharAt(caret - 1)
            caret--
        }

        override fun cursorLeft() {
            if (caret > 0) caret--
        }

        override fun cursorRight() {
            if (caret < buffer.length) caret++
        }

        override fun clear() {
            buffer.setLength(0)
            caret = 0
        }

        override fun currentText(): String = buffer.toString()
    }

    private class RecordingListener : EngineListener {
        var lastToast: String? = null
        var toastCount = 0
        override fun onStateChanged() = Unit
        override fun onFlash(keyId: String, ms: Long) = Unit
        override fun onPress(keyId: String) = Unit
        override fun onRelease(keyId: String) = Unit
        override fun onReleaseAll() = Unit
        override fun onSound(volume: Float) = Unit
        override fun onToast(message: String?) {
            lastToast = message
            toastCount++
        }
    }

    private fun rowSum(row: List<KeySpec>): Float = row.fold(0f) { acc, key -> acc + key.w }

    /** Reference totals from `web/src/layouts.ts`: 13.0u Latin, 14.0u others. */
    private fun expectedWidth(lang: Language): Float = when (lang) {
        Language.EN, Language.DE, Language.FR, Language.ES, Language.IT, Language.PT -> 13f
        else -> 14f
    }

    // -------------------------------------------------------------------------
    // Web build check — every row must equal the reference total width
    // -------------------------------------------------------------------------

    @Test
    fun everyAlphaRowMatchesTheReferenceWidth() {
        for (lang in Language.entries) {
            val def = layoutOf(lang, Layer.ALPHA)
            def.rows.forEachIndexed { index, row ->
                assertEquals(
                    "${lang.id}/alpha row $index must sum to reference width",
                    expectedWidth(lang), rowSum(row), 0.0001f,
                )
            }
        }
    }

    @Test
    fun everySymbolRowMatchesTheReferenceWidth() {
        for (lang in Language.entries) {
            val def = layoutOf(lang, Layer.SYM)
            def.rows.forEachIndexed { index, row ->
                assertEquals(
                    "${lang.id}/sym row $index must sum to reference width",
                    expectedWidth(lang), rowSum(row), 0.0001f,
                )
            }
        }
    }

    @Test
    fun keyIdsAreUniqueWithinEveryLayout() {
        for (lang in Language.entries) {
            for (layer in Layer.entries) {
                val ids = layoutOf(lang, layer).rows.flatten().map { it.id }
                assertEquals(
                    "${lang.id}/$layer has duplicate key ids",
                    ids.size, ids.toSet().size,
                )
            }
        }
    }

    @Test
    fun englishLetterRowsMatchTheWebSource() {
        val en = layoutOf(Language.EN, Layer.ALPHA)
        fun letters(row: List<KeySpec>) =
            row.mapNotNull { it.char?.takeIf { c -> c.length == 1 && c[0].isLetter() } }.joinToString("")
        assertEquals("qwertyuiop", letters(en.rows[1]))
        assertEquals("asdfghjkl", letters(en.rows[2]))
        assertEquals("zxcvbnm", letters(en.rows[3]))
    }

    @Test
    fun persianLetterRowsMatchTheWebSource() {
        val fa = layoutOf(Language.FA, Layer.ALPHA)
        fun letters(row: List<KeySpec>) =
            row.mapNotNull { it.char?.takeIf { c -> c.length == 1 && c[0].isLetter() } }.joinToString("")
        assertEquals("ضصثقفغعهخحجچ", letters(fa.rows[1]))
        assertEquals("شسیبلاتنمکگپ", letters(fa.rows[2]))
    }

    @Test
    fun everyLanguageHasSixQuickChipsInsertingLabelOrLabelPlusSpace() {
        for (lang in Language.entries) {
            assertEquals("${lang.id} chip count", 6, lang.chips.size)
            lang.chips.forEach { chip ->
                assertTrue("${lang.id} chip label must not be blank", chip.label.isNotBlank())
                assertTrue(
                    "${lang.id} chip '${chip.label}' insert must be label or label+space",
                    chip.insert == chip.label || chip.insert == "${chip.label} ",
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // Ported state machine behaviour
    // -------------------------------------------------------------------------

    @Test
    fun physicalTypingInsertsAndBackspaceDeletes() {
        val sink = RecordingSink()
        val engine = KeyboardEngine(sink)

        assertTrue(engine.handlePhysical("KeyQ", "q"))
        assertEquals("q", sink.currentText())

        assertTrue(engine.handlePhysical(null, "z")) // byChar fallback
        assertEquals("qz", sink.currentText())

        engine.triggerActionKey(KeyAction.BACKSPACE)
        assertEquals("q", sink.currentText())
    }

    @Test
    fun shiftOnceCapitalizesTheNextOnScreenKey() {
        val sink = RecordingSink()
        val engine = KeyboardEngine(sink)
        val shift = engine.flatPlaced.first { it.spec.action == KeyAction.SHIFT }
        val q = engine.flatPlaced.first { it.spec.char == "q" }

        engine.executeKey(shift)
        assertEquals(ShiftMode.ONCE, engine.shiftMode)

        engine.executeKey(q)
        assertEquals("Q", sink.currentText())
        assertEquals("shift ONCE is consumed after one insert", ShiftMode.OFF, engine.shiftMode)
    }

    @Test
    fun shiftDoubleTapLocksAndThirdTapReleases() {
        val sink = RecordingSink()
        val engine = KeyboardEngine(sink)
        val shift = engine.flatPlaced.first { it.spec.action == KeyAction.SHIFT }

        engine.executeKey(shift)
        assertEquals(ShiftMode.ONCE, engine.shiftMode)
        engine.executeKey(shift) // within 420 ms (uptime is 0 in JVM tests)
        assertEquals(ShiftMode.LOCKED, engine.shiftMode)
        engine.executeKey(shift)
        assertEquals(ShiftMode.OFF, engine.shiftMode)
    }

    @Test
    fun langKeyCyclesThroughAllTwelveLanguagesAndBack() {
        val engine = KeyboardEngine(RecordingSink())
        val start = engine.lang
        engine.triggerActionKey(KeyAction.LANG)
        assertEquals(Language.FA, engine.lang)
        repeat(11) { engine.triggerActionKey(KeyAction.LANG) }
        assertEquals(start, engine.lang)
    }

    @Test
    fun searchEmitsLocalizedToastAndClearResetsIt() {
        val sink = RecordingSink()
        val listener = RecordingListener()
        val engine = KeyboardEngine(sink, listener)
        val search = engine.flatPlaced.first { it.spec.action == KeyAction.SEARCH }
        val clear = engine.flatPlaced.first { it.spec.action == KeyAction.CLEAR }

        engine.executeKey(search)
        assertEquals("Searching: Empty query", listener.lastToast)

        sink.insert("hello")
        engine.executeKey(search)
        assertEquals("Searching: hello", listener.lastToast)

        engine.executeKey(clear)
        assertEquals("", sink.currentText())
        assertNull(listener.lastToast)
    }

    @Test
    fun switchLanguageResetsLayerAndShift() {
        val engine = KeyboardEngine(RecordingSink())
        // Both keys are grabbed while still on the alpha layer (the symbol
        // layer has no shift key, mirroring the web layouts).
        val shift = engine.flatPlaced.first { it.spec.action == KeyAction.SHIFT }
        val sym = engine.flatPlaced.first { it.spec.action == KeyAction.LAYER_SYM }

        engine.executeKey(shift)
        assertEquals(ShiftMode.ONCE, engine.shiftMode)

        engine.executeKey(sym)
        assertEquals(Layer.SYM, engine.layer)
        assertEquals("layer switch clears shift", ShiftMode.OFF, engine.shiftMode)

        engine.setLanguage(Language.FA)
        assertEquals(Layer.ALPHA, engine.layer)
        assertEquals(ShiftMode.OFF, engine.shiftMode)
        assertEquals(Language.FA, engine.lang)
    }
}
