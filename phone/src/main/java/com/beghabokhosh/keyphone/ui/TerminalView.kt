package com.beghabokhosh.keyphone.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import com.beghabokhosh.keyphone.engine.DemoOutput
import com.beghabokhosh.keyphone.layout.Lang

/**
 * The demo's terminal / message screen (reference `.screen`): green
 * monospace text on #040406, word wrap, blinking block cursor at the
 * editor position, localized placeholder when empty.
 */
class TerminalView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    var output: DemoOutput? = null
        set(value) {
            field = value
            invalidate()
        }

    var lang: Lang = Lang.EN

    private val handler = Handler(Looper.getMainLooper())
    private var blinkOn = true
    private val blinker = object : Runnable {
        override fun run() {
            blinkOn = !blinkOn
            invalidate()
            handler.postDelayed(this, 500L)
        }
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(0x34, 0xD3, 0x99)
        typeface = android.graphics.Typeface.MONOSPACE
    }
    private val placeholderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x6634D399 // text-emerald-400/40
        typeface = android.graphics.Typeface.MONOSPACE
    }
    private val cursorPaint = Paint().apply { color = Color.rgb(0x34, 0xD3, 0x99) }
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(0x04, 0x04, 0x06) }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density
        color = 0x17FFFFFF // rgba(255,255,255,.09)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        handler.post(blinker)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(blinker)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val density = resources.displayMetrics.density
        val padH = 15f * density
        val padV = 12f * density
        val radius = 16f * density

        val r = RectF(0f, 0f, width.toFloat(), height.toFloat())
        canvas.drawRoundRect(r, radius, radius, bgPaint)
        canvas.drawRoundRect(r, radius, radius, borderPaint)

        textPaint.textSize = 16f * density
        placeholderPaint.textSize = 16f * density
        val lineHeight = textPaint.textSize * 1.55f

        val innerW = width - 2 * padH
        val innerH = height - 2 * padV
        if (innerW <= 0 || innerH <= 0) return

        val editor = output?.editor ?: return
        val text = editor.text
        val pos = editor.pos.coerceIn(0, text.length)

        if (text.isEmpty()) {
            val placeholder = if (lang == Lang.FA) "چیزی بنویسید…" else "type something…"
            val y = padV + textPaint.textSize
            canvas.drawText(placeholder, padH, y, placeholderPaint)
            drawCursor(canvas, padH + placeholderPaint.measureText(placeholder) + 4f * density, y, density)
            return
        }

        // Wrap into lines (word wrap with hard break for long words).
        val lines = wrap(text, innerW)
        // Cursor line/column from [pos].
        var cursorLine = 0
        var lineStart = 0
        var i = 0
        while (i < pos) {
            if (text[i] == '\n') {
                cursorLine++
                lineStart = i + 1
            }
            i++
        }
        var cursorCol = 0
        while (lineStart + cursorCol < pos && text[lineStart + cursorCol] != '\n') cursorCol++

        // Map cursor char index to wrapped-line coordinates.
        val wraps = wrapBreaks(text, innerW) // list of (lineStartIdx, lineEndIdx)
        var wrapLine = 0
        var wrapColStart = 0
        for ((idx, seg) in wraps.withIndex()) {
            if (pos in seg.first..seg.second) {
                wrapLine = idx
                wrapColStart = seg.first
                break
            }
        }
        val visibleLines = (innerH / lineHeight).toInt().coerceAtLeast(1)
        val totalLines = wraps.size
        val startLine = (wrapLine - visibleLines + 1).coerceIn(0, (totalLines - visibleLines).coerceAtLeast(0))

        val shown = wraps.subList(startLine, minOf(totalLines, startLine + visibleLines))
        var y = padV + textPaint.textSize
        for ((lineIdx, seg) in shown.withIndex()) {
            val absIdx = startLine + lineIdx
            val (s, e) = seg
            val slice = text.substring(s, e)
            canvas.drawText(slice, padH, y, textPaint)
            // Cursor inside this wrapped line?
            if (pos in s..e && blinkOn) {
                val prefix = text.substring(s, pos)
                val cx = padH + textPaint.measureText(prefix)
                drawCursor(canvas, cx, y, density)
            }
            y += lineHeight
        }
    }

    private fun drawCursor(canvas: Canvas, x: Float, baselineY: Float, density: Float) {
        val chW = textPaint.measureText("0")
        val w = 0.55f * chW
        val h = 1.15f * textPaint.textSize
        val top = baselineY - textPaint.textSize * 0.85f
        canvas.drawRect(x, top, x + w, top + h, cursorPaint)
    }

    /** Greedy wrap; returns segment index ranges over the original string. */
    private fun wrapBreaks(text: String, maxWidth: Float): List<Pair<Int, Int>> {
        val segments = ArrayList<Pair<Int, Int>>()
        var start = 0
        var lastSpace = -1
        var i = 0
        while (i < text.length) {
            if (text[i] == '\n') {
                segments.add(start to i)
                start = i + 1
                lastSpace = -1
                i++
                continue
            }
            if (text[i] == ' ' || text[i] == '\t') lastSpace = i
            if (textPaint.measureText(text, start, i + 1) > maxWidth) {
                val breakAt = if (lastSpace > start) lastSpace else i
                segments.add(start to breakAt)
                start = if (lastSpace > start) lastSpace + 1 else i
                lastSpace = -1
                if (start > i) i = start else i++
                continue
            }
            i++
        }
        if (start <= text.length) segments.add(start to text.length)
        return segments
    }

    private fun wrap(text: String, maxWidth: Float): List<String> =
        wrapBreaks(text, maxWidth).map { (s, e) -> text.substring(s, e) }
}
