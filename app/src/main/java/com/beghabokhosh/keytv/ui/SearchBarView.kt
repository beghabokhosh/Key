package com.beghabokhosh.keytv.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.util.AttributeSet
import android.animation.ValueAnimator
import android.view.MotionEvent
import android.view.View
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * 10-foot TV search / input bar — port of `.tv-search-bar`:
 * dark inset pill with green magnifier, monospace green text drawn
 * bidi-aware (first-strong, like the web `dir="auto"`), a blinking block
 * caret, per-language placeholder and mouse-reachable کپی/پاک pills.
 */
class SearchBarView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    var onCopy: (() -> Unit)? = null
    var onClear: (() -> Unit)? = null

    /** Copy button label; updated per language ("کپی" → "کپی شد" after a tap). */
    var copyLabel: String = "کپی"
        set(value) { field = value; invalidate() }

    var placeholder: String = ""
        set(value) { field = value; rebuildLayout(); invalidate() }

    var text: String = ""
        set(value) {
            field = value
            caret = caret.coerceIn(0, value.length)
            rebuildLayout()
            invalidate()
        }

    var caret: Int = 0
        set(value) {
            field = value.coerceIn(0, text.length)
            updateScroll()
            invalidate()
        }

    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#34d399")
        typeface = android.graphics.Typeface.MONOSPACE
    }
    private val placeholderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7A94A3B8")
        typeface = android.graphics.Typeface.MONOSPACE
    }
    private val btnTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#e2e8f0")
        textAlign = Paint.Align.CENTER
    }
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val btnPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.parseColor("#34d399")
    }

    private var displayLayout: Layout? = null
    private var layoutForPlaceholder = false
    private var scrollX = 0f
    private var textLeft = 0f
    private var textSizePx = 18f
    private val copyRect = RectF()
    private val clearRect = RectF()
    private var blinkF = 0f
    private var blink: ValueAnimator? = null

    init {
        val density = resources.displayMetrics.density
        setPadding(
            (13.5f * density).toInt(),
            (8f * density).toInt(),
            (13.5f * density).toInt(),
            (8f * density).toInt(),
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        blink = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            addUpdateListener {
                blinkF = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        blink?.cancel()
        blink = null
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // web: font-size clamp(1rem, 1.85vw, 1.45rem) → dp equivalent
        val density = resources.displayMetrics.density
        val widthDp = w / density
        textSizePx = (min(23.2f, max(16f, 0.0185f * widthDp)) * density)
        textPaint.textSize = textSizePx
        placeholderPaint.textSize = textSizePx
        btnTextPaint.textSize = 11.5f * density
        rebuildLayout()
    }

    private fun rebuildLayout() {
        val isEmpty = text.isEmpty()
        layoutForPlaceholder = isEmpty
        val str = if (isEmpty) placeholder else text
        if (str.isEmpty()) {
            displayLayout = null
            return
        }
        val paint = if (isEmpty) placeholderPaint else textPaint
        val width = max(ceil(Layout.getDesiredWidth(str, paint)).toInt() + 4, width - textLeft.toInt() - (width * 0.42f).toInt())
        displayLayout = if (Build.VERSION.SDK_INT >= 23) {
            StaticLayout.Builder.obtain(str, 0, str.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1f)
                .setIncludePad(false)
                .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
                .setMaxLines(1)
                .setEllipsize(null)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(str, paint, width, Layout.Alignment.ALIGN_NORMAL, 1f, 0f, false)
        }
        updateScroll()
    }

    private fun updateScroll() {
        val layout = displayLayout ?: return
        val caretX = if (layoutForPlaceholder) {
            layout.getPrimaryHorizontal(layout.text.length)
        } else {
            min(caret, layout.text.length).let { layout.getPrimaryHorizontal(it) }
        }
        val visible = width - textLeft - (copyRect.width() + clearRect.width() + 48f)
        scrollX = if (caretX > visible - 24f) max(0f, caretX - visible + 24f) else 0f
    }

    override fun onDraw(canvas: Canvas) {
        val density = resources.displayMetrics.density
        val radius = 14f * density
        val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())

        // Outer bottom shadow + dark inset body (web box-shadows, faked)
        bgPaint.color = Color.parseColor("#59000000")
        canvas.drawRoundRect(RectF(0f, 3f * density, width.toFloat(), height.toFloat() + 3f), radius, radius, bgPaint)
        bgPaint.color = Color.parseColor("#DB04060A")
        canvas.drawRoundRect(rect, radius, radius, bgPaint)

        // Inner top highlight
        canvas.save()
        canvas.clipRect(rect)
        stripPaint.shader = LinearGradient(
            0f, 0f, 0f, 14f * density,
            Color.parseColor("#1FFFFFFF"), Color.parseColor("#00FFFFFF"),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(rect, stripPaint)
        stripPaint.shader = null
        canvas.restore()

        // 1.5px hairline border
        strokeP.strokeWidth = 1.5f * density
        strokeP.color = Color.parseColor("#21FFFFFF")
        canvas.drawRoundRect(
            RectF(0.75f * density, 0.75f * density, width - 0.75f * density, height - 0.75f * density),
            radius, radius, strokeP,
        )

        // Green magnifier icon
        val iconSize = 20f * density
        val iconCx = paddingStart + iconSize / 2f
        val iconCy = height / 2f
        iconPaint.strokeWidth = 2.2f * density
        canvas.drawCircle(iconCx, iconCy, iconSize * 0.375f, iconPaint)
        canvas.drawLine(
            iconCx + iconSize * 0.27f, iconCy + iconSize * 0.27f,
            iconCx + iconSize * 0.48f, iconCy + iconSize * 0.48f,
            iconPaint,
        )

        // Buttons (web shows them only when text is present)
        val hasButtons = text.isNotEmpty()
        val btnH = 24f * density
        val btnGap = 6f * density
        val btnPadH = 10f * density
        if (hasButtons) {
            val clearW = btnTextPaint.measureText("پاک") + btnPadH * 2
            val copyW = btnTextPaint.measureText(copyLabel) + btnPadH * 2
            var right = (width - paddingEnd).toFloat()
            clearRect.set(right - clearW, (height - btnH) / 2f, right, (height + btnH) / 2f)
            right -= clearW + btnGap
            copyRect.set(right - copyW, (height - btnH) / 2f, right, (height + btnH) / 2f)
            drawPill(canvas, copyRect, radius = btnH / 2f)
            btnTextPaint.color = Color.parseColor("#e2e8f0")
            canvas.drawText(copyLabel, copyRect.centerX(), height / 2f - (btnTextPaint.descent() + btnTextPaint.ascent()) / 2f, btnTextPaint)
            drawPill(canvas, clearRect, radius = btnH / 2f)
            canvas.drawText("پاک", clearRect.centerX(), height / 2f - (btnTextPaint.descent() + btnTextPaint.ascent()) / 2f, btnTextPaint)
        } else {
            copyRect.setEmpty()
            clearRect.setEmpty()
        }

        // Text + caret
        textLeft = iconCx + iconSize / 2f + 12f * density
        val layout = displayLayout
        if (layout != null) {
            canvas.save()
            canvas.translate(textLeft - scrollX, (height - layout.height) / 2f)
            layout.draw(canvas)
            canvas.restore()

            // Blinking block caret (web .tv-caret, 1s steps(2))
            if (blinkF < 0.5f) {
                val caretIdx = if (layoutForPlaceholder) layout.text.length else min(caret, layout.text.length)
                val caretX = layout.getPrimaryHorizontal(caretIdx)
                val caretW = 0.46f * textSizePx
                val caretH = 1.05f * textSizePx
                val lineH = layout.getLineTop(0).let { layout.getLineBottom(0) - it }.toFloat()
                val top = (height - layout.height) / 2f + (lineH - caretH) / 2f
                val paintC = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#34d399") }
                canvas.drawRoundRect(
                    RectF(textLeft - scrollX + caretX, top, textLeft - scrollX + caretX + caretW, top + caretH),
                    2f * density, 2f * density, paintC,
                )
            }
        }
    }

    private fun drawPill(canvas: Canvas, rect: RectF, radius: Float) {
        btnPaint.color = Color.parseColor("#12FFFFFF")
        canvas.drawRoundRect(rect, radius, radius, btnPaint)
        strokeP.strokeWidth = 1f * resources.displayMetrics.density
        strokeP.color = Color.parseColor("#1FFFFFFF")
        canvas.drawRoundRect(rect, radius, radius, strokeP)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            val x = event.x
            val y = event.y
            when {
                copyRect.contains(x, y) && text.isNotEmpty() -> {
                    onCopy?.invoke()
                    return true
                }
                clearRect.contains(x, y) && text.isNotEmpty() -> {
                    onClear?.invoke()
                    return true
                }
            }
        }
        return super.onTouchEvent(event)
    }
}
