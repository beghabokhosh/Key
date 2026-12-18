package com.beghabokhosh.keyphone

import com.beghabokhosh.keyphone.engine.DemoOutput
import com.beghabokhosh.keyphone.engine.FontStyles
import com.beghabokhosh.keyphone.engine.PhoneEngine
import com.beghabokhosh.keyphone.engine.PhoneOutput
import com.beghabokhosh.keyphone.engine.RepeatScheduler
import com.beghabokhosh.keyphone.layout.KeyAction
import com.beghabokhosh.keyphone.layout.Lang
import com.beghabokhosh.keyphone.layout.Layer
import com.beghabokhosh.keyphone.layout.Orientation
import com.beghabokhosh.keyphone.layout.allPhoneLayouts
import com.beghabokhosh.keyphone.layout.computeBoard
import com.beghabokhosh.keyphone.layout.getLayout
import com.beghabokhosh.keyphone.layout.SPRITES
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Validation for the phone module: layout integrity (row sums, unique ids,
 * sprite coverage) and core engine behaviour ported from the reference.
 */
class PhoneLayoutsTest {

    /* ------------------------------------------------------------------ */
    /*  Layout integrity                                                   */
    /* ------------------------------------------------------------------ */

    @Test
    fun everyRowSumsToColumns() {
        for ((name, spec) in allPhoneLayouts()) {
            spec.rows.forEachIndexed { r, row ->
                val keys = row.keys.sumOf { it.w.toDouble() }
                val offset = row.offsetU.toDouble()
                // Offset rows are centered: offset + keys + offset == cols.
                val expected = if (offset > 0.0) keys + 2 * offset else keys
                assertEquals(
                    "$name row $r must fill ${spec.cols}u (keys $keys + centered offset)",
                    spec.cols.toDouble(),
                    expected,
                    1e-6,
                )
            }
        }
    }

    @Test
    fun everyWidthHasASprite() {
        for ((name, spec) in allPhoneLayouts()) {
            for (row in spec.rows) {
                for (k in row.keys) {
                    assertTrue("$name/${k.id}: no sprite for width ${k.w}", SPRITES.containsKey(k.w))
                }
            }
        }
    }

    @Test
    fun idsAreUniquePerLayout() {
        for ((name, spec) in allPhoneLayouts()) {
            val ids = HashSet<String>()
            for (row in spec.rows) {
                for (k in row.keys) {
                    assertTrue("$name: duplicate id ${k.id}", ids.add(k.id))
                }
            }
        }
    }

    @Test
    fun keyIdsAreUniqueAcrossBoardsUsedByTheEngine() {
        // The board indexes byId per layout — getLayout must not collide ids
        // within one layout (already checked) — and every key needs a label.
        for ((name, spec) in allPhoneLayouts()) {
            for (row in spec.rows) {
                for (k in row.keys) {
                    assertTrue("$name/${k.id}: empty label", k.label.isNotEmpty())
                }
            }
        }
    }

    @Test
    fun registryCoversAllOrientationLangLayerCombos() {
        // 2 orientations × 2 languages × 3 layers — with the landscape
        // sym layers shared per language, the registry holds10 entries.
        assertEquals(10, allPhoneLayouts().size)
        for (o in Orientation.entries) {
            for (l in Lang.entries) {
                for (layer in Layer.entries) {
                    val spec = getLayout(o, l, layer)
                    assertTrue(spec.cols == 10 || spec.cols == 12 || spec.cols == 16)
                    assertEquals(5, spec.rows.size)
                }
            }
        }
    }

    @Test
    fun boardGeometryMatchesReferenceConstants() {
        val board = computeBoard(Orientation.PORTRAIT, Lang.EN, Layer.ALPHA)
        assertEquals(10, board.cols)
        assertEquals(5, board.nrows)
        // Portrait case: MX .34 / MY .52+.34 / THICK .36 / PAD .14
        val caseW = 10 + 2 * 0.34f
        val keybedH = 5 * com.beghabokhosh.keyphone.layout.PhoneMetrics.ROW_PITCH
        assertEquals(caseW.toDouble(), board.CASE_W.toDouble(), 1e-4)
        assertEquals((keybedH + 0.52f + 0.34f).toDouble(), board.CASE_H.toDouble(), 1e-4)
        assertEquals((board.CASE_W + 2 * 0.14f).toDouble(), board.W.toDouble(), 1e-4)
        assertEquals((board.CASE_H + 0.36f + 2 * 0.14f).toDouble(), board.H.toDouble(), 1e-4)
        assertEquals(board.placed.size, board.byId.size)
        // Physical codes resolve (first wins) — QWERTY Q exists in EN portrait.
        assertTrue(board.byPhysCode.containsKey("KeyQ"))
        assertTrue(board.byPhysCode.containsKey("ShiftLeft"))
    }

    @Test
    fun landscapeEnglishIsFullPcLayout() {
        // Hacker's Keyboard hallmark: full PC layout in landscape.
        val spec = getLayout(Orientation.LANDSCAPE, Lang.EN, Layer.ALPHA)
        val ids = spec.rows.flatMap { it.keys }.map { it.id }.toSet()
        for (expected in listOf("l_esc", "l_tab", "l_caps", "l_ctrl1", "l_alt", "l_fn", "l_up", "l_down", "l_left", "l_right", "l_home", "l_end", "l_del")) {
            assertTrue("missing $expected", ids.contains(expected))
        }
    }

    @Test
    fun faPortraitHasAllPersianLetters() {
        val spec = getLayout(Orientation.PORTRAIT, Lang.FA, Layer.ALPHA)
        val chars = spec.rows.flatMap { it.keys }.map { it.char }.filterNotNull()
        for (ch in listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "چ", "ش", "س", "ی", "ب", "ل", "ا", "ت", "ن", "م", "ک", "گ", "ظ", "ط", "ز", "ر", "ذ", "د", "پ", "و")) {
            assertTrue("missing Persian letter $ch", chars.contains(ch))
        }
        // ZWNJ key exists.
        assertTrue(chars.contains("\u200C"))
    }

    /* ------------------------------------------------------------------ */
    /*  Engine behaviour                                                   */
    /* ------------------------------------------------------------------ */

    private class RecordingOutput : PhoneOutput {
        val commits = mutableListOf<String>()
        var backspaces = 0
        var deletes = 0
        var enters = 0
        val keyEvents = mutableListOf<Int>()
        var vibrates = 0
        override fun commit(text: String) { commits.add(text) }
        override fun backspace() { backspaces++ }
        override fun deleteForward() { deletes++ }
        override fun keyEvent(keyCode: Int, metaState: Int) { keyEvents.add(keyCode) }
        override fun enter() { enters++ }
        override fun vibrate() { vibrates++ }
    }

    private class NoopScheduler : RepeatScheduler {
        var onceDelay: Long? = null
        var interval: Long? = null
        override fun scheduleOnce(delayMs: Long, task: () -> Unit) { onceDelay = delayMs }
        override fun scheduleRepeating(intervalMs: Long, task: () -> Unit) { interval = intervalMs }
        override fun cancel() { onceDelay = null; interval = null }
    }

    private fun engine(out: RecordingOutput, sched: RepeatScheduler = NoopScheduler()) =
        PhoneEngine(out, { }, sched)

    @Test
    fun typingProducesCharactersAndShiftAutoReleases() {
        val out = RecordingOutput()
        val eng = engine(out)
        val q = eng.board.byId.getValue("en_q").def

        eng.executeKey(q)
        assertEquals(listOf("q"), out.commits)

        // Portrait shift tap → once; next char is uppercase and shift releases.
        eng.executeKey(eng.board.byId.getValue("shift_p").def)
        assertEquals(com.beghabokhosh.keyphone.engine.ShiftMode.ONCE, eng.shiftMode)
        eng.executeKey(q)
        assertEquals("Q", out.commits.last())
        assertEquals(com.beghabokhosh.keyphone.engine.ShiftMode.OFF, eng.shiftMode)
    }

    @Test
    fun doubleTapShiftLocksInPortrait() {
        val out = RecordingOutput()
        val eng = engine(out)
        val shift = eng.board.byId.getValue("shift_p").def
        eng.executeKey(shift) // off → once
        Thread.sleep(20)
        eng.executeKey(shift) // once + fast → locked
        assertEquals(com.beghabokhosh.keyphone.engine.ShiftMode.LOCKED, eng.shiftMode)
        eng.executeKey(shift) // locked → off
        assertEquals(com.beghabokhosh.keyphone.engine.ShiftMode.OFF, eng.shiftMode)
    }

    /** The current layout's language key (id differs per layer/language). */
    private fun PhoneEngine.langKey(): com.beghabokhosh.keyphone.layout.KeyDef =
        board.placed.first { it.def.action == KeyAction.LANG }.def

    @Test
    fun languageToggleResetsLayerAndShift() {
        val out = RecordingOutput()
        val eng = engine(out)

        // Layer reset: enter sym1, then lang → back to alpha + FA.
        eng.executeKey(eng.board.byId.getValue("sym_p").def)
        assertEquals(Layer.SYM1, eng.layer)
        eng.executeKey(eng.langKey())
        assertEquals(Lang.FA, eng.lang)
        assertEquals(Layer.ALPHA, eng.layer)
        assertEquals(com.beghabokhosh.keyphone.engine.ShiftMode.OFF, eng.shiftMode)

        // Shift reset: one-shot shift, then lang → shift off.
        eng.executeKey(eng.langKey()) // back to EN
        eng.executeKey(eng.board.byId.getValue("shift_p").def)
        assertEquals(com.beghabokhosh.keyphone.engine.ShiftMode.ONCE, eng.shiftMode)
        eng.executeKey(eng.langKey())
        assertEquals(Lang.FA, eng.lang)
        assertEquals(com.beghabokhosh.keyphone.engine.ShiftMode.OFF, eng.shiftMode)
    }

    @Test
    fun xorShiftSemantics() {
        val out = RecordingOutput()
        val eng = engine(out)
        // Physical shift alone → effective shift.
        assertTrue(eng.handlePhysicalKeyDown("ShiftLeft", 0, 0, false))
        assertTrue(eng.physShift)
        assertTrue(eng.effectiveShift())
        // Physical shift + one-shot shift cancel out (XOR).
        eng.executeKey(eng.board.byId.getValue("shift_p").def)
        assertEquals(com.beghabokhosh.keyphone.engine.ShiftMode.ONCE, eng.shiftMode)
        assertFalse(eng.effectiveShift())
    }

    @Test
    fun holdToRepeatSchedulesReferenceTimings() {
        val out = RecordingOutput()
        val sched = NoopScheduler()
        val eng = engine(out, sched)
        val bksp = eng.board.byId.getValue("bksp_p")
        eng.press(1, bksp)
        assertEquals(PhoneEngine.REPEAT_DELAY_MS, sched.onceDelay)
        // Non-repeatable keys schedule nothing.
        eng.release(1)
        val q = eng.board.byId.getValue("en_q")
        eng.press(2, q)
        assertEquals(null, sched.onceDelay)
        eng.release(2)
    }

    @Test
    fun multiTouchKeepsKeyHeldUntilLastFingerLifts() {
        val out = RecordingOutput()
        val eng = engine(out)
        val q = eng.board.byId.getValue("en_q")
        eng.press(1, q)
        eng.press(2, q)
        eng.release(1)
        assertTrue(eng.pressedKeys.contains("en_q"))
        eng.release(2)
        assertFalse(eng.pressedKeys.contains("en_q"))
    }

    @Test
    fun physicalEnglishTypesExactHardwareChar() {
        val out = RecordingOutput()
        val eng = engine(out)
        // Hardware "KeyA" with unicode 'a' → charOverride wins.
        assertTrue(eng.handlePhysicalKeyDown("KeyA", 'a'.code, 0, false))
        assertEquals(listOf("a"), out.commits)
        // With shift meta → uppercase.
        eng.handlePhysicalKeyUp("KeyA")
        eng.handlePhysicalKeyDown("KeyA", 'A'.code, android.view.KeyEvent.META_SHIFT_ON, false)
        assertEquals("A", out.commits.last())
    }

    @Test
    fun altShiftTogglesLanguage() {
        val out = RecordingOutput()
        val eng = engine(out)
        assertTrue(
            eng.handlePhysicalKeyDown("ShiftLeft", 0, android.view.KeyEvent.META_ALT_ON, false),
        )
        assertEquals(Lang.FA, eng.lang)
        assertEquals(Layer.ALPHA, eng.layer)
    }

    @Test
    fun demoEditorCapsAt500AndEditsSurgically() {
        // Drive DemoOutput directly for the editor math (500 cap, cursor).
        val demo = DemoOutput()
        repeat(510) { demo.commit("x") }
        assertEquals(500, demo.editor.text.length)

        demo.commit("ab")
        assertEquals(500, demo.editor.text.length)
        assertTrue(demo.editor.text.endsWith("ab"))

        demo.backspace()
        assertEquals("a", demo.editor.text.last().toString())
        demo.clear()
        assertEquals("", demo.editor.text)
        assertEquals(0, demo.editor.pos)

        // Emoji: backspace removes the whole code point.
        demo.commit("😀")
        demo.backspace()
        assertEquals("", demo.editor.text)

        // Cursor movement math.
        demo.clear()
        demo.commit("line1\nline2")
        demo.keyEvent(android.view.KeyEvent.KEYCODE_MOVE_HOME, 0) // end of "line1"? home → line start
        // pos is at end (10); home → start of current line (6)
        assertEquals(6, demo.editor.pos)
        demo.keyEvent(android.view.KeyEvent.KEYCODE_MOVE_END, 0)
        assertEquals(11, demo.editor.pos)
        demo.keyEvent(android.view.KeyEvent.KEYCODE_DPAD_UP, 0)
        assertEquals(5, demo.editor.pos) // col 5 on line1
        demo.keyEvent(android.view.KeyEvent.KEYCODE_DPAD_DOWN, 0)
        assertEquals(11, demo.editor.pos)
    }

    @Test
    fun fontsTransformLatinAndPassThroughOthers() {
        assertEquals("plain", FontStyles.apply(FontStyles.NORMAL, "plain"))
        assertEquals("𝐀𝐁", FontStyles.apply(FontStyles.BOLD, "AB"))
        assertEquals("𝐚", FontStyles.apply(FontStyles.BOLD, "a"))
        assertEquals("۱۲۳", FontStyles.apply(FontStyles.BOLD, "۱۲۳")) // Persian untouched
        assertEquals("😀", FontStyles.apply(FontStyles.FULLWIDTH, "😀"))
        assertEquals("ＡＢＣ", FontStyles.apply(FontStyles.FULLWIDTH, "ABC"))
        assertEquals("①", FontStyles.apply(FontStyles.CIRCLED, "1"))
        // Script has block holes — B is U+212C.
        assertEquals("ℬ", FontStyles.apply(FontStyles.SCRIPT, "B"))
        assertEquals("𝔅", FontStyles.apply(FontStyles.FRAKTUR, "B"))
    }

    @Test
    fun clickAndVibrateFireOnPressOnly() {
        val out = RecordingOutput()
        val clicks = mutableListOf<Float>()
        val sched = object : RepeatScheduler {
            var once: (() -> Unit)? = null
            var repeating: (() -> Unit)? = null
            override fun scheduleOnce(delayMs: Long, task: () -> Unit) { once = task }
            override fun scheduleRepeating(intervalMs: Long, task: () -> Unit) { repeating = task }
            override fun cancel() { once = null; repeating = null }
        }
        val eng = PhoneEngine(out, { v -> clicks.add(v) }, sched)
        val bksp = eng.board.byId.getValue("bksp_p")
        eng.press(1, bksp)
        assertEquals(1, clicks.size)
        assertEquals(1, out.vibrates)
        assertEquals(1, out.backspaces)
        // Arm the interval, then fire one repeat tick: repeat=true →
        // no extra click/vibration (reference would re-click; APKs don't).
        sched.once?.invoke()
        sched.repeating?.invoke()
        assertEquals(1, clicks.size)
        assertEquals(1, out.vibrates)
        assertEquals(2, out.backspaces)
        eng.release(1)
    }
}
