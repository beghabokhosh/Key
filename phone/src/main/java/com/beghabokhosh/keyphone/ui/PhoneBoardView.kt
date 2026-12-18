package com.beghabokhosh.keyphone.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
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
import android.text.TextPaint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.beghabokhosh.keyphone.engine.PhoneEngine
import com.beghabokhosh.keyphone.layout.KeyAction
import com.beghabokhosh.keyphone.layout.Look
import com.beghabokhosh.keyphone.layout.PhoneBoard
import com.beghabokhosh.keyphone.layout.PhoneMetrics
import com.beghabokhosh.keyphone.layout.PlacedKey
import com.beghabokhosh.keyphone.layout.SpriteSpec
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Renders the 3D mechanical keyboard. The keycap style mirrors the TV
 * module's `KeyboardDeckView` exactly (same sprite geometry — TV's
 * KEY_HEIGHT 1.0389 = sprite height): direct sprite draw with the
 * W3C hue/saturate/brightness filter in CSS order, layered fake-blur
 * contact shadow under every cap, animated press travel (0.32em over
 * 100ms down / 110ms up), text shadow layers, globe glyph and the
 * sky/green shift LED. The metallic extruded plate is the zip's design.
 */
class PhoneBoardView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    var engine: PhoneEngine? = null
        set(value) {
            field = value
            lastBoard = value?.board
            lastPressed = emptySet()
            pressRecs.clear()
            requestLayout()
            invalidate()
        }

    /** Call after engine.onChange so a new board (orientation/layer) re-measures. */
    fun onEngineChanged() {
        val eng = engine
        val board = eng?.board
        if (board != null && board != lastBoard) {
            lastBoard = board
            requestLayout()
        }
        // Track press/release timing for the animated travel (TV pattern).
        if (eng != null) {
            val now = SystemClock.uptimeMillis()
            val cur = eng.pressedKeys
            for (id in cur) {
                if (id !in lastPressed) pressRecs[id] = PressRec(now)
            }
            for (id in lastPressed) {
                if (id !in cur) {
                    pressRecs[id]?.let { if (it.releaseMs == 0L) it.releaseMs = now }
                }
            }
            lastPressed = cur.toSet()
            if (pressRecs.isNotEmpty()) postInvalidateOnAnimation()
        }
        invalidate()
    }

    /** Extra height budget (px) from the host (demo dock fraction); 0 = unlimited (IME). */
    var maxHeightPx: Int = 0

    /** Key-size multiplier from settings (85%..115%). */
    var scaleFactor: Float = 1f

    /** Optional custom keyboard background (FontsType photo feature). */
    var backgroundPhoto: Bitmap? = null

    private var lastBoard: Any? = null
    private var em: Float = 40f

    private val spriteCache = HashMap<String, Bitmap>()
    private val lookFilters = HashMap<Look, ColorMatrixColorFilter>()
    private val lookColors = HashMap<Look, Int>()

    private val plateFill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val plateStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val mainText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val subText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val ledPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val rect = RectF()

    // ------------------------------------------------------------------ //
    //  Press bookkeeping (TV Press/pressProgress/tickPresses)            //
    // ------------------------------------------------------------------ //

    private class PressRec(val startMs: Long) {
        var releaseMs: Long = 0L
    }

    private val pressRecs = HashMap<String, PressRec>()
    private var lastPressed: Set<String> = emptySet()

    private fun pressProgress(keyId: String): Float {
        val rec = pressRecs[keyId] ?: return 0f
        val now = SystemClock.uptimeMillis()
        return if (rec.releaseMs == 0L) {
            min(1f, (now - rec.startMs) / 100f)
        } else {
            max(0f, 1f - (now - rec.releaseMs) / 110f)
        }
    }

    private fun tickPresses() {
        val now = SystemClock.uptimeMillis()
        pressRecs.values.removeAll { it.releaseMs != 0L && now - it.releaseMs >= 110 }
        if (pressRecs.isNotEmpty()) postInvalidateOnAnimation()
    }

    // ------------------------------------------------------------------ //
    //  Sizing                                                            //
    // ------------------------------------------------------------------ //

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val board = engine?.board ?: run {
            setMeasuredDimension(0, 0)
            return
        }
        val density = resources.displayMetrics.density
        val specW = MeasureSpec.getSize(widthMeasureSpec)
        val availW = max(1f, specW - 10f * density) // reference: dockWidth = width - 10
        var emByW = availW / board.W
        if (maxHeightPx > 0) {
            emByW = min(emByW, maxHeightPx / board.H)
        }
        // Reference clamps to [16, 62] CSS px — CSS px ≈ Android dp.
        em = max(16f * density, min(emByW, 62f * density)) * scaleFactor
        setMeasuredDimension(ceil(board.W * em).toInt(), ceil(board.H * em).toInt())
    }

    // ------------------------------------------------------------------ //
    //  Touch                                                             //
    // ------------------------------------------------------------------ //

    private val pointers = HashMap<Int, PlacedKey>()

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val eng = engine ?: return super.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = event.actionIndex
                val id = event.getPointerId(i)
                val def = hitTest(event.getX(i), event.getY(i)) ?: return true
                pointers[id] = def
                eng.press(id, def)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val i = event.actionIndex
                val id = event.getPointerId(i)
                pointers.remove(id)
                eng.release(id)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                // Sliding off a key releases it (reference pointerleave).
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    val held = pointers[id] ?: continue
                    if (hitTest(event.getX(i), event.getY(i)) !== held) {
                        pointers.remove(id)
                        eng.release(id)
                    }
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun hitTest(x: Float, y: Float): PlacedKey? {
        val board = engine?.board ?: return null
        for (p in board.drawOrder.asReversed()) {
            val l = p.leftU * em
            val t = p.topU * em
            if (x >= l && x <= l + p.sprite.wU * em && y >= t && y <= t + p.sprite.hU * em) {
                return p
            }
        }
        return null
    }

    // ------------------------------------------------------------------ //
    //  Drawing                                                           //
    // ------------------------------------------------------------------ //

    override fun onDraw(canvas: Canvas) {
        val eng = engine ?: return
        val board = eng.board

        drawDockBackground(canvas)
        drawPlate(canvas, board)
        tickPresses()
        for (p in board.drawOrder) {
            drawKey(canvas, eng, p)
        }
    }

    private fun drawDockBackground(canvas: Canvas) {
        val photo = backgroundPhoto
        if (photo != null) {
            val shader = BitmapShader(photo, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            val scale = max(width / photo.width.toFloat(), height / photo.height.toFloat())
            val m = android.graphics.Matrix()
            m.setScale(scale, scale)
            shader.setLocalMatrix(m)
            plateFill.shader = shader
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), plateFill)
            plateFill.shader = null
            plateFill.color = 0x66000000
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), plateFill)
            return
        }
        val grad = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            Color.rgb(16, 16, 20), Color.rgb(9, 9, 11),
            Shader.TileMode.CLAMP,
        )
        plateFill.shader = grad
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), plateFill)
        plateFill.shader = null
        plateFill.color = 0x12FFFFFF
        canvas.drawRect(0f, 0f, width.toFloat(), 1f, plateFill)
    }

    private fun drawPlate(canvas: Canvas, board: PhoneBoard) {
        val pad = board.PAD
        val caseX = pad * em
        val caseY = pad * em
        val caseW = board.CASE_W * em
        val caseH = board.CASE_H * em
        val caseR = 0.36f * em
        val thick = board.THICK * em
        val steps = 16

        canvas.save()
        // Extruded metallic front (stepped copies, bottom → top like the SVG).
        val front = LinearGradient(
            caseX, 0f, caseX + caseW, 0f,
            intArrayOf(
                Color.rgb(0x2A, 0x2A, 0x2E),
                Color.rgb(0x56, 0x56, 0x5C),
                Color.rgb(0x8F, 0x8F, 0x97),
                Color.rgb(0xD4, 0xD4, 0xDC),
                Color.rgb(0x5F, 0x5F, 0x66),
                Color.rgb(0x32, 0x32, 0x36),
                Color.rgb(0x1E, 0x1E, 0x21),
            ),
            floatArrayOf(0f, 0.14f, 0.32f, 0.4f, 0.52f, 0.78f, 1f),
            Shader.TileMode.CLAMP,
        )
        plateFill.shader = front
        for (i in 0..steps) {
            val y = caseY + thick * (steps - i) / steps
            rect.set(caseX, y, caseX + caseW, y + caseH)
            canvas.drawRoundRect(rect, caseR, caseR, plateFill)
        }
        plateFill.shader = null

        val depth = LinearGradient(
            0f, caseY + caseH - caseR, 0f, caseY + caseH + thick,
            intArrayOf(0x1FFFFFFF, 0x00FFFFFF, 0x73000000),
            floatArrayOf(0f, 0.4f, 1f),
            Shader.TileMode.CLAMP,
        )
        plateFill.shader = depth
        rect.set(caseX, caseY + caseH - caseR, caseX + caseW, caseY + caseH + thick)
        canvas.drawRoundRect(rect, caseR, caseR, plateFill)
        plateFill.shader = null

        val top = LinearGradient(
            caseX, caseY, caseX + caseW * 0.4f, caseY + caseH,
            intArrayOf(Color.rgb(0x33, 0x33, 0x38), Color.rgb(0x20, 0x20, 0x24), Color.rgb(0x16, 0x16, 0x19)),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        plateFill.shader = top
        rect.set(caseX, caseY, caseX + caseW, caseY + caseH)
        canvas.drawRoundRect(rect, caseR, caseR, plateFill)
        plateFill.shader = null

        plateStroke.color = 0x26FFFFFF
        plateStroke.strokeWidth = 0.035f * em
        rect.set(
            caseX + 0.02f * em,
            caseY + 0.02f * em,
            caseX + caseW - 0.02f * em,
            caseY + caseH - 0.02f * em,
        )
        val rimR = (caseR - 0.02f * em).coerceAtLeast(0f)
        canvas.drawRoundRect(rect, rimR, rimR, plateStroke)

        val trayX = (board.OX - 0.11f) * em
        val trayY = (board.OY - 0.19f) * em
        val trayW = (board.cols + 0.22f) * em
        val trayH = (board.nrows * PhoneMetrics.ROW_PITCH + 0.26f) * em
        plateFill.color = Color.rgb(0x0D, 0x0D, 0x10)
        rect.set(trayX, trayY, trayX + trayW, trayY + trayH)
        canvas.drawRoundRect(rect, 0.18f * em, 0.18f * em, plateFill)
        plateStroke.color = 0x0FFFFFFF
        plateStroke.strokeWidth = 0.028f * em
        canvas.drawRoundRect(rect, 0.18f * em, 0.18f * em, plateStroke)

        plateFill.color = Color.BLACK
        for (p in board.placed) {
            rect.set(
                (board.OX + p.c + 0.04f) * em,
                (board.OY + p.r * PhoneMetrics.ROW_PITCH + 0.038f) * em,
                (board.OX + p.c + p.n - 0.04f) * em,
                (board.OY + p.r * PhoneMetrics.ROW_PITCH + PhoneMetrics.ROW_PITCH - 0.038f) * em,
            )
            canvas.drawRoundRect(rect, 0.11f * em, 0.11f * em, plateFill)
        }
        canvas.restore()
    }

    /* ------------------------------------------------------------------ */
    /*  Key rendering — TV KeyboardDeckView style                          */
    /* ------------------------------------------------------------------ */

    private fun drawKey(canvas: Canvas, eng: PhoneEngine, p: PlacedKey) {
        val def = p.def
        val x = p.leftU * em
        val y = p.topU * em
        val w = p.sprite.wU * em
        val h = p.sprite.hU * em
        val pr = pressProgress(def.id)

        // Soft contact shadow under the cap (TV drawKeyShadow).
        drawKeyShadow(canvas, x, y, w, h, pr)

        canvas.save()
        // Press travel: translateY(.32em * progress) — sprite + legends sink.
        canvas.translate(0f, 0.32f * em * pr)
        drawSprite(canvas, p)
        drawKeyText(canvas, eng, p, x, y, w, h)
        canvas.restore()
    }

    /** Layered fake-blur contact shadow (.05/.44/.44/.02em, radius .17em, black .62). */
    private fun drawKeyShadow(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, p: Float) {
        val r = RectF(x + 0.05f * em, y + 0.44f * em, x + w - 0.05f * em, y + h - 0.02f * em)
        val dx = 0.08f * em * p
        r.offset(0f, dx)
        val cx = r.centerX()
        val cy = r.centerY()
        val scale = 1f - 0.05f * p
        val scaled = RectF(
            cx - r.width() / 2f * scale,
            cy - r.height() / 2f * scale,
            cx + r.width() / 2f * scale,
            cy + r.height() / 2f * scale,
        )
        val radius = 0.17f * em
        val alpha = 0.62f - 0.42f * p
        shadowPaint.style = Paint.Style.FILL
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

    /** Direct sprite draw (TV style) with the CSS-order color filter. */
    private fun drawSprite(canvas: Canvas, p: PlacedKey) {
        val bitmap = loadSprite(p.sprite)
        val x = p.leftU * em
        val y = p.topU * em
        val w = p.sprite.wU * em
        val h = p.sprite.hU * em
        if (bitmap != null) {
            spritePaint.colorFilter = filterFor(p.def.look)
            canvas.drawBitmap(bitmap, null, RectF(x, y, x + w, y + h), spritePaint)
            spritePaint.colorFilter = null
        } else {
            // Deterministic flat fallback so the board never renders blank.
            val v = (235f * p.def.look.brightness).toInt().coerceIn(0, 255)
            plateFill.color = Color.rgb(v, v, v)
            val inset = 0.06f * em
            canvas.drawRoundRect(
                RectF(x + inset, y + inset, x + w - inset, y + h - inset),
                0.18f * em, 0.18f * em, plateFill,
            )
        }
    }

    /**
     * W3C feColorMatrix chain in CSS filter order: hue-rotate → saturate →
     * brightness ⇒ matrix = B · S · H (identical to the TV module).
     */
    private fun filterFor(look: Look): ColorMatrixColorFilter? {
        lookFilters[look]?.let { return it }
        val matrix = ColorMatrix()
        val brightness = ColorMatrix().apply { setScale(look.brightness, look.brightness, look.brightness, 1f) }
        val saturation = ColorMatrix().apply { setSaturation(look.saturate) }
        val rad = Math.toRadians(look.hue.toDouble())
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
        matrix.postConcat(brightness)
        matrix.postConcat(saturation)
        matrix.postConcat(hue)
        val filter = ColorMatrixColorFilter(matrix)
        lookFilters[look] = filter
        return filter
    }

    private fun textColor(look: Look): Int = lookColors.getOrPut(look) {
        try {
            Color.parseColor(look.text)
        } catch (_: Exception) {
            Color.WHITE
        }
    }

    private fun isLightText(look: Look): Boolean {
        val c = textColor(look)
        val lum = (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f
        return lum < 0.5f // dark legend → light keycap → white text shadow
    }

    /** Legends in the TV's text box (top .08em, height .56em) with shadow layers. */
    private fun drawKeyText(canvas: Canvas, eng: PhoneEngine, p: PlacedKey, x: Float, y: Float, w: Float, h: Float) {
        val def = p.def
        val look = def.look
        val color = textColor(look)
        val light = isLightText(look)

        val dual = def.sub != null && def.sub != def.char
        val effectiveShift = eng.effectiveShift()
        val shiftedVisual = dual && effectiveShift

        mainText.color = color
        subText.color = color
        mainText.textSize = def.fontSize * em
        subText.textSize = 0.18f * em
        if (light) {
            mainText.setShadowLayer(0.03f * em, 0f, 0f, Color.parseColor("#85FFFFFF"))
            subText.setShadowLayer(0.03f * em, 0f, 0f, Color.parseColor("#85FFFFFF"))
        } else {
            mainText.setShadowLayer(0.08f * em, 0f, 0.04f * em, Color.parseColor("#8C000000"))
            subText.setShadowLayer(0.06f * em, 0f, 0.03f * em, Color.parseColor("#8C000000"))
        }

        val displayLabel = when {
            def.isLetter && effectiveShift -> def.label.uppercase()
            def.isLetter -> def.label.lowercase()
            else -> def.label
        }

        val showLed = def.action == KeyAction.SHIFT || def.action == KeyAction.CAPS
        val globe = def.action == KeyAction.LANG
        val subLabel = def.sub

        val centerX = x + w / 2f
        val boxTop = y + 0.08f * em
        val boxH = 0.56f * em

        val fmMain = mainText.fontMetrics
        val mainH = fmMain.descent - fmMain.ascent
        val fmSub = subText.fontMetrics
        val subH = if (subLabel != null) fmSub.descent - fmSub.ascent else 0f
        val gap = 0.025f * em
        val ledBlock = if (showLed) 0.155f * em else 0f
        val iconH = if (globe) 0.4f * em else 0f

        val contentH =
            (if (subLabel != null) subH + gap else 0f) +
                (if (globe) iconH else mainH) + ledBlock
        var cursor = boxTop + (boxH - contentH) / 2f

        if (subLabel != null) {
            subText.alpha = if (shiftedVisual) 255 else 158 // zip: opacity 1 / 0.62
            canvas.drawText(subLabel, centerX, cursor - fmSub.ascent, subText)
            cursor += subH + gap
        }

        if (globe) {
            drawGlobe(canvas, centerX, cursor + iconH / 2f, 0.4f * em, color)
            cursor += iconH
        } else {
            mainText.alpha = if (shiftedVisual) 107 else 255 // dual main dims to .42
            canvas.drawText(displayLabel, centerX, cursor - fmMain.ascent, mainText)
            mainText.alpha = 255
            cursor += mainH
        }

        if (showLed) {
            drawLed(canvas, centerX, cursor + 0.075f * em, ledStateOf(eng, def))
        }
    }

    /** Globe glyph for the language key (TV drawGlobe / web kb-globe SVG). */
    private fun drawGlobe(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int) {
        val r = size * (9.5f / 24f)
        val stroke = size * (1.95f / 24f) * 1.6f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            this.color = color
            setShadowLayer(0.05f * em, 0f, 0.02f * em, Color.parseColor("#8C000000"))
        }
        canvas.drawCircle(cx, cy, r, paint)
        val oval = RectF(cx - r * 0.44f, cy - r, cx + r * 0.44f, cy + r)
        canvas.drawOval(oval, paint)
        canvas.drawLine(cx - r, cy, cx + r, cy, paint)
    }

    /** Shift/Caps LED: off = dim, once = sky, locked = green (TV drawLed). */
    private fun drawLed(canvas: Canvas, cx: Float, cy: Float, mode: String) {
        val r = 0.05f * em
        when (mode) {
            "once" -> {
                ledPaint.color = Color.parseColor("#1538BDF8")
                canvas.drawCircle(cx, cy, r * 2.4f, ledPaint)
                ledPaint.color = Color.parseColor("#40BAE6FD")
                canvas.drawCircle(cx, cy, r * 1.5f, ledPaint)
                ledPaint.color = Color.parseColor("#38BDF8")
                canvas.drawCircle(cx, cy, r, ledPaint)
            }
            "locked" -> {
                ledPaint.color = Color.parseColor("#1534D399")
                canvas.drawCircle(cx, cy, r * 2.4f, ledPaint)
                ledPaint.color = Color.parseColor("#34D399")
                canvas.drawCircle(cx, cy, r, ledPaint)
            }
            else -> {
                ledPaint.color = Color.parseColor("#3DFFFFFF")
                canvas.drawCircle(cx, cy, r, ledPaint)
            }
        }
    }

    private fun ledStateOf(eng: PhoneEngine, def: com.beghabokhosh.keyphone.layout.KeyDef): String =
        when (def.action) {
            KeyAction.CAPS -> if (eng.shiftMode == com.beghabokhosh.keyphone.engine.ShiftMode.LOCKED) "locked" else "off"
            KeyAction.SHIFT -> when {
                eng.physShift && eng.shiftMode == com.beghabokhosh.keyphone.engine.ShiftMode.OFF -> "once"
                else -> when (eng.shiftMode) {
                    com.beghabokhosh.keyphone.engine.ShiftMode.OFF -> "off"
                    com.beghabokhosh.keyphone.engine.ShiftMode.ONCE -> "once"
                    com.beghabokhosh.keyphone.engine.ShiftMode.LOCKED -> "locked"
                }
            }
            else -> "off"
        }

    /* ------------------------------------------------------------------ */
    /*  Bitmap cache                                                      */
    /* ------------------------------------------------------------------ */

    private fun loadSprite(spec: SpriteSpec): Bitmap? {
        spriteCache[spec.file]?.let { return it }
        return try {
            val bmp = BitmapFactory.decodeStream(context.assets.open(spec.file)) ?: return null
            spriteCache[spec.file] = bmp
            bmp
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun loadBitmapOrNull(context: Context, path: String): Bitmap? = try {
            BitmapFactory.decodeFile(path)
        } catch (_: Exception) {
            null
        }

        /** Center-crop the picked photo to the board aspect (PhotoCrop stand-in). */
        fun cropToBitmap(context: Context, path: String, targetW: Int, targetH: Int): Bitmap? {
            val src = loadBitmapOrNull(context, path) ?: return null
            if (targetW <= 0 || targetH <= 0) return src
            val scale = max(targetW / src.width.toFloat(), targetH / src.height.toFloat())
            val w = (src.width * scale).toInt().coerceAtLeast(1)
            val h = (src.height * scale).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(src, w, h, true)
            val ox = ((w - targetW) / 2).coerceAtLeast(0)
            val oy = ((h - targetH) / 2).coerceAtLeast(0)
            val cw = min(targetW, w)
            val ch = min(targetH, h)
            return Bitmap.createBitmap(scaled, ox, oy, cw, ch)
        }
    }
}
