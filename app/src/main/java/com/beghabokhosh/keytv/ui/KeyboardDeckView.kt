package com.beghabokhosh.keytv.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.SystemClock
import android.util.AttributeSet
import android.view.MotionEvent
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import com.beghabokhosh.keytv.engine.DeckMetrics
import com.beghabokhosh.keytv.engine.KeyboardEngine
import com.beghabokhosh.keytv.engine.PlacedKey
import com.beghabokhosh.keytv.engine.ShiftMode
import com.beghabokhosh.keytv.layout.KeyAction
import com.beghabokhosh.keytv.layout.KeyColor
import com.beghabokhosh.keytv.layout.KeyKind
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * The front-facing 3D mechanical keyboard deck — a faithful Canvas port of
 * the web `.kb` / `.key` rendering: sculpted sprite caps with CSS-like
 * hue/saturation/brightness filters, drop shadows, press travel, the glowing
 * D-Pad focus halo with its 1.8 s pulse, and the shift LED.
 *
 * The view is drawn hardware-accelerated; blurred effects are faked with
 * layered strokes/rects so no software layer is required on TV boxes.
 */
class KeyboardDeckView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    companion object {
        /** Fraction of the available area the deck occupies (smaller = more margin). */
        const val DECK_SCALE = 0.78f
    }

    var engine: KeyboardEngine? = null
        set(value) {
            field = value
            requestLayout()
            syncPulse()
            invalidate()
        }

    private val sprites = SpriteStore(context)

    private var em: Float = 24f
    private val filterCache = HashMap<KeyColor, ColorMatrixColorFilter>()

    // Pressed-state bookkeeping (web pressedIds + CSS transitions)
    private class Press(val startMs: Long) {
        var releaseMs: Long = 0L
    }

    private val presses = HashMap<String, Press>()
    private val activePointers = HashMap<Int, String>()

    private var pulse: ValueAnimator? = null
    private var pulseF = 0f

    // -------------------------------------------------------------------------
    // Paints
    // -------------------------------------------------------------------------
    private val deckPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
        color = Color.parseColor("#f8fafc")
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
        color = Color.parseColor("#f8fafc")
    }
    private val ledPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // -------------------------------------------------------------------------

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        val def = engine?.layout
        if (def == null || def.rows.isEmpty()) {
            setMeasuredDimension(w, h)
            return
        }
        val totalW = def.cols + DeckMetrics.DECK_PAD_X
        val totalH = (def.rows.size - 1) * DeckMetrics.ROW_PITCH + DeckMetrics.KEY_HEIGHT + DeckMetrics.DECK_PAD_Y
        // DECK_SCALE shrinks the whole keyboard inside the dock (centered by
        // the parent FrameLayout) — the deck never fills the full area.
        em = max(18f, min((w - 8f) / totalW, (h - 10f) / totalH)) * DECK_SCALE
        setMeasuredDimension(ceil(totalW * em).toInt(), ceil(totalH * em).toInt())
    }

    /** Called by the activity after any engine state change. */
    fun onEngineChanged() {
        requestLayout()
        syncPulse()
        invalidate()
    }

    fun clearPressVisuals() {
        presses.clear()
        activePointers.clear()
        invalidate()
    }

    // -------------------------------------------------------------------------
    // Focus pulse animator (web tvFocusPulse, 1.8 s ease-in-out infinite)
    // -------------------------------------------------------------------------
    private fun syncPulse() {
        val shouldRun = engine?.focusedKey() != null && visibility == VISIBLE
        if (shouldRun && pulse == null) {
            pulse = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 1800
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener {
                    pulseF = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else if (!shouldRun && pulse != null) {
            pulse?.cancel()
            pulse = null
            pulseF = 0f
            invalidate()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        syncPulse()
    }

    override fun onDetachedFromWindow() {
        pulse?.cancel()
        pulse = null
        super.onDetachedFromWindow()
    }

    // -------------------------------------------------------------------------
    // Press flash / hold API used by EngineListener callbacks
    // -------------------------------------------------------------------------
    fun flash(keyId: String, ms: Long) {
        presses[keyId] = Press(SystemClock.uptimeMillis())
        postDelayed({ releaseVisual(keyId) }, ms)
        postInvalidateOnAnimation()
    }

    fun press(keyId: String) {
        presses[keyId] = Press(SystemClock.uptimeMillis())
        postInvalidateOnAnimation()
    }

    fun release(keyId: String) = releaseVisual(keyId)

    private fun releaseVisual(keyId: String) {
        val rec = presses[keyId] ?: return
        if (rec.releaseMs == 0L) {
            rec.releaseMs = SystemClock.uptimeMillis()
            postDelayed({
                presses.remove(keyId)
                postInvalidateOnAnimation()
            }, 110)
        }
        postInvalidateOnAnimation()
    }

    private fun pressProgress(keyId: String): Float {
        val rec = presses[keyId] ?: return 0f
        val now = SystemClock.uptimeMillis()
        return if (rec.releaseMs == 0L) {
            min(1f, (now - rec.startMs) / 100f)
        } else {
            max(0f, 1f - (now - rec.releaseMs) / 100f)
        }
    }

    private fun tickPresses() {
        val now = SystemClock.uptimeMillis()
        presses.values.removeAll { it.releaseMs != 0L && now - it.releaseMs >= 110 }
        if (presses.isNotEmpty()) postInvalidateOnAnimation()
    }

    // -------------------------------------------------------------------------
    // Touch / mouse: direct key presses with hold-to-repeat
    // -------------------------------------------------------------------------
    private fun hitKey(px: Float, py: Float): PlacedKey? {
        val eng = engine ?: return null
        for (pk in eng.flatPlaced.asReversed()) {
            val x = (DeckMetrics.KEY_PAD + pk.x) * em
            val y = (DeckMetrics.KEY_PAD + pk.y) * em
            val w = pk.spec.w * em
            val h = DeckMetrics.KEY_HEIGHT * em
            if (px >= x && px <= x + w && py >= y && py <= y + h) return pk
        }
        return null
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val eng = engine ?: return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = event.actionIndex
                val key = hitKey(event.getX(i), event.getY(i)) ?: return true
                activePointers[event.getPointerId(i)] = key.id
                eng.pressKeyDirect(key)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val pid = event.getPointerId(i)
                    val heldId = activePointers[pid] ?: continue
                    val key = hitKey(event.getX(i), event.getY(i))
                    if (key == null || key.id != heldId) {
                        activePointers.remove(pid)
                        eng.releaseKeyDirect(heldId)
                    }
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val i = event.actionIndex
                activePointers.remove(event.getPointerId(i))?.let { eng.releaseKeyDirect(it) }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                activePointers.values.toList().forEach { eng.releaseKeyDirect(it) }
                activePointers.clear()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    // -------------------------------------------------------------------------
    // Rendering
    // -------------------------------------------------------------------------
    override fun onDraw(canvas: Canvas) {
        val eng = engine ?: return
        val def = eng.layout
        if (def.rows.isEmpty()) return

        tickPresses()

        val deckW = (def.cols + DeckMetrics.DECK_PAD_X) * em
        val deckH = ((def.rows.size - 1) * DeckMetrics.ROW_PITCH + DeckMetrics.KEY_HEIGHT + DeckMetrics.DECK_PAD_Y) * em
        drawDeck(canvas, deckW, deckH)

        val focusedId = eng.focusedKey()?.id
        for (pk in eng.flatPlaced) {
            if (pk.id != focusedId) drawKey(canvas, eng, pk, focused = false)
        }
        if (focusedId != null) {
            eng.focusedKey()?.let { drawKey(canvas, eng, it, focused = true) }
        }
    }

    private fun drawDeck(canvas: Canvas, deckW: Float, deckH: Float) {
        val radius = DeckMetrics.DECK_RADIUS * em
        val rect = RectF(0f, 0f, deckW, deckH)

        // Ambient drop shadow (web: 0 .3em .85em + 0 .12em .28em black)
        shadowPaint.style = Paint.Style.FILL
        shadowPaint.color = Color.argb(36, 0, 0, 0)
        canvas.drawRoundRect(
            RectF(-0.10f * em, 0.18f * em, deckW + 0.10f * em, deckH + 0.42f * em),
            radius, radius, shadowPaint,
        )
        shadowPaint.color = Color.argb(72, 0, 0, 0)
        canvas.drawRoundRect(
            RectF(-0.04f * em, 0.10f * em, deckW + 0.04f * em, deckH + 0.26f * em),
            radius, radius, shadowPaint,
        )

        // Case gradient (#272730 → #1c1c23 → #14141a → #21212a → #111116)
        deckPaint.shader = LinearGradient(
            0f, 0f, 0f, deckH,
            intArrayOf(
                Color.parseColor("#272730"),
                Color.parseColor("#1c1c23"),
                Color.parseColor("#14141a"),
                Color.parseColor("#21212a"),
                Color.parseColor("#111116"),
            ),
            floatArrayOf(0f, 0.11f, 0.78f, 0.90f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(rect, radius, radius, deckPaint)
        deckPaint.shader = null

        // Top sheen (rgba(255,255,255,.15) → .04 @5% → 0 @14%)
        sheenPaint.shader = LinearGradient(
            0f, 0f, 0f, deckH,
            intArrayOf(Color.parseColor("#26FFFFFF"), Color.parseColor("#0AFFFFFF"), Color.parseColor("#00FFFFFF")),
            floatArrayOf(0f, 0.05f, 0.14f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(rect, radius, radius, sheenPaint)
        sheenPaint.shader = null

        // Inset hairline border (inset 0 0 0 .04em rgba(255,255,255,.06))
        strokePaint.strokeWidth = 0.04f * em
        strokePaint.color = Color.parseColor("#0FFFFFF6")
        val border = RectF(0.02f * em, 0.02f * em, deckW - 0.02f * em, deckH - 0.02f * em)
        canvas.drawRoundRect(border, radius, radius, strokePaint)

        // Inner top highlight (inset 0 .055em .04em white .18)
        canvas.save()
        canvas.clipRect(0.02f * em, 0.02f * em, deckW - 0.02f * em, 0.16f * em)
        stripPaint.shader = LinearGradient(
            0f, 0.02f * em, 0f, 0.16f * em,
            Color.parseColor("#2EFFFFFF"), Color.parseColor("#00FFFFFF"),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(rect, radius, radius, stripPaint)
        stripPaint.shader = null
        canvas.restore()

        // Inner bottom shade (inset 0 -.1em .15em black .76)
        canvas.save()
        canvas.clipRect(0.02f * em, deckH - 0.20f * em, deckW - 0.02f * em, deckH - 0.02f * em)
        stripPaint.shader = LinearGradient(
            0f, deckH - 0.20f * em, 0f, deckH - 0.02f * em,
            Color.parseColor("#00000000"), Color.parseColor("#C2000000"),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(rect, radius, radius, stripPaint)
        stripPaint.shader = null
        canvas.restore()

        // Inner switch plate (kb::before): inset .2/.2/.34em, radius .25em
        val plate = RectF(
            DeckMetrics.PLATE_INSET_X * em,
            DeckMetrics.PLATE_INSET_TOP * em,
            deckW - DeckMetrics.PLATE_INSET_X * em,
            deckH - DeckMetrics.PLATE_INSET_BOTTOM * em,
        )
        val plateRadius = 0.25f * em
        fillPaint.shader = LinearGradient(
            0f, plate.top, 0f, plate.bottom,
            Color.parseColor("#060609"), Color.parseColor("#0b0b10"),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(plate, plateRadius, plateRadius, fillPaint)
        fillPaint.shader = null

        // Plate inner top shadow (inset 0 0 .16em black .96) + bottom lip (.08 white)
        canvas.save()
        canvas.clipRect(plate)
        stripPaint.shader = LinearGradient(
            0f, plate.top, 0f, plate.top + 0.10f * em,
            Color.parseColor("#F5000000"), Color.parseColor("#00000000"),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(plate.left, plate.top, plate.right, plate.top + 0.10f * em, stripPaint)
        stripPaint.shader = LinearGradient(
            0f, plate.bottom - 0.04f * em, 0f, plate.bottom,
            Color.parseColor("#00000000"), Color.parseColor("#14FFFFFF"),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(plate.left, plate.bottom - 0.04f * em, plate.right, plate.bottom, stripPaint)
        stripPaint.shader = null
        canvas.restore()

        // Bottom reflection bar (kb::after): left/right 6%, bottom .06em, h .18em
        val barLeft = deckW * 0.06f
        val barRight = deckW * 0.94f
        val barTop = deckH - 0.06f * em - 0.18f * em
        val barBottom = deckH - 0.06f * em
        fillPaint.shader = LinearGradient(
            barLeft, 0f, barRight, 0f,
            intArrayOf(
                Color.parseColor("#00FFFFFF"),
                Color.parseColor("#24FFFFFF"),
                Color.parseColor("#6BFFFFFF"),
                Color.parseColor("#24FFFFFF"),
                Color.parseColor("#00FFFFFF"),
            ),
            floatArrayOf(0f, 0.22f, 0.5f, 0.78f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(
            RectF(barLeft, barTop, barRight, barBottom),
            0.09f * em, 0.09f * em, fillPaint,
        )
        fillPaint.shader = null
    }

    private fun filterFor(color: KeyColor): ColorMatrixColorFilter? {
        filterCache[color]?.let { return it }
        val matrix = ColorMatrix()
        val brightness = ColorMatrix().apply { setScale(color.b, color.b, color.b, 1f) }
        val saturation = ColorMatrix().apply { setSaturation(color.s) }
        // W3C feColorMatrix hue-rotate (same matrix CSS hue-rotate uses)
        val rad = Math.toRadians(color.h.toDouble())
        val c = kotlin.math.cos(rad).toFloat()
        val sn = kotlin.math.sin(rad).toFloat()
        val hue = ColorMatrix(
            floatArrayOf(
                0.213f + 0.787f * c - 0.213f * sn,
                0.715f - 0.715f * c - 0.715f * sn,
                0.072f - 0.072f * c + 0.928f * sn,
                0f, 0f,
                0.213f - 0.213f * c + 0.143f * sn,
                0.715f + 0.285f * c + 0.140f * sn,
                0.072f - 0.072f * c - 0.283f * sn,
                0f, 0f,
                0.213f - 0.213f * c - 0.927f * sn,
                0.715f - 0.715f * c + 0.283f * sn,
                0.072f + 0.928f * c + 0.072f * sn,
                0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
        // CSS filter order: hue-rotate → saturate → brightness  ⇒  B · S · H
        matrix.postConcat(brightness)
        matrix.postConcat(saturation)
        matrix.postConcat(hue)
        val filter = ColorMatrixColorFilter(matrix)
        filterCache[color] = filter
        return filter
    }

    private fun drawKey(canvas: Canvas, eng: KeyboardEngine, pk: PlacedKey, focused: Boolean) {
        val spec = pk.spec
        val x = (DeckMetrics.KEY_PAD + pk.x) * em
        val y = (DeckMetrics.KEY_PAD + pk.y) * em
        val w = spec.w * em
        val h = DeckMetrics.KEY_HEIGHT * em
        val p = pressProgress(pk.id)
        val cx = x + w / 2f
        val cy = y + h / 2f

        canvas.save()
        if (focused) {
            // transform: translateY(-.07em) scale(1.045) around the key center
            canvas.translate(0f, -0.07f * em)
            canvas.translate(cx, cy)
            canvas.scale(1.045f, 1.045f)
            canvas.translate(-cx, -cy)
        }

        drawKeyShadow(canvas, x, y, w, h, p)

        canvas.save()
        canvas.translate(0f, 0.32f * em * p)
        drawSprite(canvas, spec, x, y, w, h)
        drawKeyText(canvas, eng, spec, x, y, w, h)
        canvas.restore()

        if (focused) drawFocusRing(canvas, eng, x, y, w, h, p)

        canvas.restore()
    }

    /** Soft contact shadow under the cap (.05/.05/.44/.02em, radius .17em, black .62). */
    private fun drawKeyShadow(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, p: Float) {
        val rect = RectF(x + 0.05f * em, y + 0.44f * em, x + w - 0.05f * em, y + h - 0.02f * em)
        val dx = 0.08f * em * p
        rect.offset(0f, dx)
        val cx = rect.centerX()
        val cy = rect.centerY()
        val scale = 1f - 0.05f * p
        val scaled = RectF(
            cx - rect.width() / 2f * scale,
            cy - rect.height() / 2f * scale,
            cx + rect.width() / 2f * scale,
            cy + rect.height() / 2f * scale,
        )
        val radius = 0.17f * em
        val alpha = (0.62f - 0.42f * p)
        shadowPaint.style = Paint.Style.FILL
        // Layered fake-blur: wide soft halo → denser core
        shadowPaint.color = Color.argb((alpha * 0.22f * 255).toInt(), 0, 0, 0)
        canvas.drawRoundRect(inflate(scaled, 0.05f * em), radius, radius, shadowPaint)
        shadowPaint.color = Color.argb((alpha * 0.40f * 255).toInt(), 0, 0, 0)
        canvas.drawRoundRect(inflate(scaled, 0.028f * em), radius, radius, shadowPaint)
        shadowPaint.color = Color.argb((alpha * 0.70f * 255).toInt(), 0, 0, 0)
        canvas.drawRoundRect(inflate(scaled, 0.012f * em), radius, radius, shadowPaint)
        shadowPaint.color = Color.argb((alpha * 255).toInt(), 0, 0, 0)
        canvas.drawRoundRect(scaled, radius, radius, shadowPaint)
    }

    private fun inflate(rect: RectF, by: Float): RectF =
        RectF(rect.left - by, rect.top - by, rect.right + by, rect.bottom + by)

    private fun drawSprite(canvas: Canvas, spec: com.beghabokhosh.keytv.layout.KeySpec, x: Float, y: Float, w: Float, h: Float) {
        val bitmap = sprites.get(spec.kind)
        if (bitmap != null) {
            spritePaint.colorFilter = filterFor(spec.color)
            canvas.drawBitmap(bitmap, null, RectF(x, y, x + w, y + h), spritePaint)
            spritePaint.colorFilter = null
        } else {
            // Deterministic flat fallback so the deck never renders blank.
            val b = spec.color.b
            val v = (235f * b).toInt().coerceIn(0, 255)
            fillPaint.color = Color.rgb(v, v, v)
            val inset = 0.06f * em
            canvas.drawRoundRect(
                RectF(x + inset, y + inset, x + w - inset, y + h - inset),
                0.18f * em, 0.18f * em, fillPaint,
            )
        }
    }

    private fun drawKeyText(
        canvas: Canvas,
        eng: KeyboardEngine,
        spec: com.beghabokhosh.keytv.layout.KeySpec,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
    ) {
        val shifted = eng.shiftMode != ShiftMode.OFF && spec.action == null
        // Web: displayLabel = !action && shifted && shiftChar ? shiftChar : label
        val resolved: String = if (spec.action == null && shifted && spec.shiftChar != null) {
            spec.shiftChar
        } else {
            spec.label
        }

        val fs = spec.fs ?: if (spec.sub != null) 0.27f else 0.30f
        mainPaint.textSize = fs * em
        subPaint.textSize = 0.155f * em

        val light = spec.color.light
        if (light) {
            mainPaint.color = Color.parseColor("#121218")
            mainPaint.setShadowLayer(0.03f * em, 0f, 0f, Color.parseColor("#85FFFFFF"))
            subPaint.color = Color.parseColor("#121218")
            subPaint.setShadowLayer(0.03f * em, 0f, 0f, Color.parseColor("#85FFFFFF"))
        } else {
            mainPaint.color = Color.parseColor("#f8fafc")
            mainPaint.setShadowLayer(0.08f * em, 0f, 0.04f * em, Color.parseColor("#8C000000"))
            subPaint.color = Color.parseColor("#f8fafc")
            subPaint.setShadowLayer(0.06f * em, 0f, 0.03f * em, Color.parseColor("#8C000000"))
        }

        val centerX = x + w / 2f
        val boxTop = y + 0.08f * em
        val boxH = 0.56f * em

        val isLang = spec.action == KeyAction.LANG
        val showLed = spec.action == KeyAction.SHIFT
        val sub = spec.sub

        val fmMain = mainPaint.fontMetrics
        val mainH = fmMain.descent - fmMain.ascent
        val fmSub = subPaint.fontMetrics
        val subH = if (sub != null) fmSub.descent - fmSub.ascent else 0f
        val gap = 0.025f * em
        val ledBlock = if (showLed) 0.155f * em else 0f
        val iconH = if (isLang) 0.4f * em else 0f

        val contentH = (if (sub != null) subH + gap else 0f) +
            (if (isLang) iconH else mainH) + ledBlock
        var cursor = boxTop + (boxH - contentH) / 2f

        if (sub != null) {
            canvas.drawText(sub, centerX, cursor - fmSub.ascent, subPaint)
            cursor += subH + gap
        }

        if (isLang) {
            drawGlobe(canvas, centerX, cursor + iconH / 2f, 0.4f * em, light)
            cursor += iconH
        } else {
            canvas.drawText(resolved, centerX, cursor - fmMain.ascent, mainPaint)
            cursor += mainH
        }

        if (showLed) drawLed(canvas, centerX, cursor + 0.075f * em, eng.shiftMode)
    }

    /** Globe glyph for the language key (web kb-globe SVG). */
    private fun drawGlobe(canvas: Canvas, cx: Float, cy: Float, size: Float, light: Boolean) {
        val r = size * (9.5f / 24f)
        val stroke = size * (1.95f / 24f) * 1.6f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = if (light) Color.parseColor("#121218") else Color.parseColor("#f8fafc")
            setShadowLayer(0.05f * em, 0f, 0.02f * em, Color.parseColor("#8C000000"))
        }
        canvas.drawCircle(cx, cy, r, paint)
        val oval = RectF(cx - r * 0.44f, cy - r, cx + r * 0.44f, cy + r)
        canvas.drawOval(oval, paint)
        canvas.drawLine(cx - r, cy, cx + r, cy, paint)
    }

    /** Shift LED under the cap: off = dim, once = sky, locked = green (web data-led). */
    private fun drawLed(canvas: Canvas, cx: Float, cy: Float, mode: ShiftMode) {
        val r = 0.05f * em
        when (mode) {
            ShiftMode.OFF -> {
                ledPaint.color = Color.parseColor("#3DFFFFFF")
                canvas.drawCircle(cx, cy, r, ledPaint)
            }
            ShiftMode.ONCE -> {
                ledPaint.color = Color.parseColor("#1538BDF8")
                canvas.drawCircle(cx, cy, r * 2.4f, ledPaint)
                ledPaint.color = Color.parseColor("#38BDF8")
                canvas.drawCircle(cx, cy, r, ledPaint)
                ledPaint.color = Color.parseColor("#40BAE6FD")
                canvas.drawCircle(cx, cy, r * 1.5f, ledPaint)
                ledPaint.color = Color.parseColor("#38BDF8")
                canvas.drawCircle(cx, cy, r, ledPaint)
            }
            ShiftMode.LOCKED -> {
                ledPaint.color = Color.parseColor("#1534D399")
                canvas.drawCircle(cx, cy, r * 2.4f, ledPaint)
                ledPaint.color = Color.parseColor("#34D399")
                canvas.drawCircle(cx, cy, r, ledPaint)
            }
        }
    }

    /** Glowing D-Pad focus halo (web .key--focused::after + tvFocusPulse). */
    private fun drawFocusRing(canvas: Canvas, eng: KeyboardEngine, x: Float, y: Float, w: Float, h: Float, p: Float) {
        val pressOffset = 0.32f * em * p
        val ringW = 0.068f * em
        val left = x + 0.015f * em + ringW / 2f
        val top = y + 0.025f * em + ringW / 2f + pressOffset
        val right = x + w - 0.015f * em - ringW / 2f
        val bottom = y + h - 0.09f * em - ringW / 2f + pressOffset
        val rr = RectF(left, top, right, bottom)
        val radius = (0.22f - 0.034f) * em

        val pressed = p > 0.5f
        val boost = 0.78f + 0.35f * pulseF
        val border = if (pressed) Color.parseColor("#34D399") else Color.WHITE
        val glowA = if (pressed) Color.parseColor("#34D399") else Color.parseColor("#38BDF8")
        val glowB = if (pressed) Color.parseColor("#34D399") else Color.parseColor("#8B5CF6")

        strokePaint.strokeCap = Paint.Cap.ROUND
        strokePaint.style = Paint.Style.STROKE

        fun glow(width: Float, color: Int, alpha: Float) {
            strokePaint.strokeWidth = width
            strokePaint.color = Color.argb((alpha.coerceIn(0f, 1f) * 255).toInt(), Color.red(color), Color.green(color), Color.blue(color))
            canvas.drawRoundRect(rr, radius, radius, strokePaint)
        }

        // Wide violet bloom → tight cyan bloom → inner white lip → crisp border
        glow(ringW + 1.10f * em, glowB, 0.10f * boost)
        glow(ringW + 0.62f * em, glowB, 0.16f * boost)
        glow(ringW + 0.30f * em, glowA, 0.34f * boost)
        glow(ringW + 0.12f * em, glowA, 0.50f * boost)
        glow(ringW * 1.7f, Color.WHITE, 0.30f)
        strokePaint.strokeWidth = ringW
        strokePaint.color = border
        canvas.drawRoundRect(rr, radius, radius, strokePaint)
    }
}
