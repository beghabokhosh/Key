package com.beghabokhosh.keyphone.engine

/**
 * Demo-terminal text buffer — port of the reference zip's editor state +
 * `applyEditorAction()`: insert with a 500-char cap, cursor movement
 * (left/right/up/down/home/end), tab = two spaces, escape = clear.
 *
 * Indices are UTF-16 (exactly like JS strings); deletions and horizontal
 * moves are code-point aware so emoji are never split.
 */
class DemoOutput(private val onVibrate: () -> Unit = {}) : PhoneOutput {

    data class EditorState(val text: String, val pos: Int)

    var editor: EditorState = EditorState("", 0)
        private set

    override fun commit(text: String) = insert(text)

    override fun backspace() {
        val (text, pos) = editor
        if (pos == 0) return
        var start = pos - 1
        if (start > 0 && isLowSurrogate(text[start]) && isHighSurrogate(text[start - 1])) {
            start -= 1
        }
        editor = EditorState(text.substring(0, start) + text.substring(pos), start)
    }

    override fun deleteForward() {
        val (text, pos) = editor
        if (pos >= text.length) return
        var end = pos + 1
        if (end < text.length && isHighSurrogate(text[pos]) && isLowSurrogate(text[end])) {
            end += 1
        }
        editor = EditorState(text.substring(0, pos) + text.substring(end), pos)
    }

    override fun keyEvent(keyCode: Int, metaState: Int) {
        when (keyCode) {
            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> moveLeft()
            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> moveRight()
            android.view.KeyEvent.KEYCODE_DPAD_UP -> moveUp()
            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> moveDown()
            android.view.KeyEvent.KEYCODE_MOVE_HOME -> {
                val (text, pos) = editor
                val before = text.substring(0, pos)
                val nl = before.lastIndexOf('\n')
                editor = EditorState(text, if (nl == -1) 0 else nl + 1)
            }
            android.view.KeyEvent.KEYCODE_MOVE_END -> {
                val (text, pos) = editor
                val after = text.substring(pos)
                val nl = after.indexOf('\n')
                editor = EditorState(text, if (nl == -1) text.length else pos + nl)
            }
            android.view.KeyEvent.KEYCODE_TAB -> insert("  ") // reference: tab = two spaces
            android.view.KeyEvent.KEYCODE_ESCAPE -> editor = EditorState("", 0)
            else -> Unit
        }
    }

    override fun enter() = insert("\n")

    override fun vibrate() = onVibrate()

    /** Chip "پاک کردن" — reference clears the editor directly. */
    fun clear() {
        editor = EditorState("", 0)
    }

    private fun insert(s: String) {
        val (text, pos) = editor
        val before = text.substring(0, pos)
        val after = text.substring(pos)
        val combined = before + s + after
        editor = if (combined.length > MAX_CHARS) {
            val trim = combined.length - MAX_CHARS
            EditorState(combined.substring(trim), (pos + s.length - trim).coerceAtLeast(0))
        } else {
            EditorState(combined, pos + s.length)
        }
    }

    private fun moveLeft() {
        val (text, pos) = editor
        if (pos == 0) return
        var next = pos - 1
        if (next > 0 && isLowSurrogate(text[next]) && isHighSurrogate(text[next - 1])) next -= 1
        editor = EditorState(text, next)
    }

    private fun moveRight() {
        val (text, pos) = editor
        if (pos >= text.length) return
        var next = pos + 1
        if (next < text.length && isHighSurrogate(text[pos]) && isLowSurrogate(text[next])) next += 1
        editor = EditorState(text, next)
    }

    private fun moveUp() {
        val (text, pos) = editor
        val before = text.substring(0, pos)
        val lineStart = before.lastIndexOf('\n') + 1
        val col = pos - lineStart
        if (lineStart == 0) {
            editor = EditorState(text, 0)
            return
        }
        val prevLineEnd = lineStart - 1
        val prevLineStart = text.lastIndexOf('\n', (prevLineEnd - 1).coerceAtLeast(0)) + 1
        editor = EditorState(text, minOf(prevLineStart + col, prevLineEnd))
    }

    private fun moveDown() {
        val (text, pos) = editor
        val before = text.substring(0, pos)
        val lineStart = before.lastIndexOf('\n') + 1
        val col = pos - lineStart
        val nextNl = text.indexOf('\n', pos)
        if (nextNl == -1) {
            editor = EditorState(text, text.length)
            return
        }
        val nextLineStart = nextNl + 1
        val nextLineEndIdx = text.indexOf('\n', nextLineStart)
        val nextLineEnd = if (nextLineEndIdx == -1) text.length else nextLineEndIdx
        editor = EditorState(text, minOf(nextLineStart + col, nextLineEnd))
    }

    private fun isHighSurrogate(c: Char) = Character.isHighSurrogate(c)
    private fun isLowSurrogate(c: Char) = Character.isLowSurrogate(c)

    companion object {
        /** Reference caps the demo buffer at 500 characters. */
        const val MAX_CHARS = 500
    }
}
