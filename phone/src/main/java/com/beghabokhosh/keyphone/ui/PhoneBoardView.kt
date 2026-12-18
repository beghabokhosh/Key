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
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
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
 * Renders the 3D mechanical keyboard: extruded metallic plate (ported from
 * the reference zip's SVG `Plate`), sprite-masked keycaps with the Look
 * hue/saturate/brightness filter, legends, shift/caps LEDs and the press
 * sink (0.145em). Touch input feeds [PhoneEngine.press]/[PhoneEngine.release].
 */
class PhoneBoardView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    var engine: PhoneEngine? = null
        set(value) {
            field = value
            lastBoard = value?.board
            requestLayout()
            invalidate()
        }

    /** Call after engine.onChange so a new board (orientation/layer) re-measures. */
    fun onEngineChanged() {
        val board = engine?.board
        if (board != null && board != lastBoard) {
            lastBoard = board
            requestLayout()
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

    private val plateFill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val plateStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val keyPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val maskPaintXfer = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    private val mainText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val subText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }
    private val ledPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val rect = RectF()

    /* ------------------------------------------------------------------ */
    /*  Sizing                                                            */
    /* ------------------------------------------------------------------ */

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

    /* ------------------------------------------------------------------ */
    /*  Touch                                                             */
    /* ------------------------------------------------------------------ */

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
                // Sliding onto another key does not re-press (reference releases on leave).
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
        // Topmost first visually is drawOrder; iterate reversed for hit priority.
        for (p in board.drawOrder.asReversed()) {
            val l = p.leftU * em
            val t = p.topU * em
            if (x >= l && x <= l + p.sprite.wU * em && y >= t && y <= t + p.sprite.hU * em) {
                return p
            }
        }
        return null
    }

    /* ------------------------------------------------------------------ */
    /*  Drawing                                                           */
    /* ------------------------------------------------------------------ */

    override fun onDraw(canvas: Canvas) {
        val eng = engine ?: return
        val board = eng.board

        drawDockBackground(canvas)
        drawPlate(canvas, board)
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
            // Darken so the plate and keys stay readable over the photo.
            plateFill.color = 0x66000000
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), plateFill)
            return
        }
        // Reference .kb-dock: linear-gradient(180deg, rgba(16,16,20,.92), #09090b)
        val grad = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            Color.rgb(16, 16, 20), Color.rgb(9, 9, 11),
            Shader.TileMode.CLAMP,
        )
        plateFill.shader = grad
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), plateFill)
        plateFill.shader = null
        // border-top: 1px rgba(255,255,255,.07)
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

        // Depth overlay along the bottom lip.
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

        // Top anodized aluminum bezel (diagonal gradient like androidCaseTop).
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

        // Rim chamfer highlight.
        plateStroke.color = 0x26FFFFFF
        plateStroke.strokeWidth = 0.035f * em
        rect.set(
            caseX + 0.02f * em,
            caseY + 0.02f * em,
            caseX + caseW - 0.02f * em,
            caseY + caseH - 0.02f * em,
        )
        canvas.drawRoundRect(rect, (caseR - 0.02f * em).coerceAtLeast(0f), (caseR - 0.02f * em).coerceAtLeast(0f), plateStroke)

        // Recessed switch tray.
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

        // Individual recessed black sockets.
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

    private fun drawKey(canvas: Canvas, eng: PhoneEngine, p: PlacedKey) {
        val def = p.def
        val pressed = eng.pressedKeys.contains(def.id)
        val dy = if (pressed) PhoneMetrics.PRESS_DY_EM * em else 0f

        val x = p.leftU * em
        val y = p.topU * em
        val w = p.sprite.wU * em
        val h = p.sprite.hU * em

        val sprite = loadSprite(p.sprite) ?: return
        val look = def.look
        val filter = lookFilter(look)

        canvas.save()
        canvas.translate(0f, dy)

        // Button shape = sprite alpha (reference: CSS mask-image = sprite).
        // Draw with the Look filter, then re-apply the sprite's own alpha
        // with DST_IN so the key silhouette matches the web mask exactly.
        val save = canvas.saveLayer(x, y, x + w, y + h, null)
        keyPaint.colorFilter = filter
        canvas.drawBitmap(sprite, x, y, keyPaint)
        keyPaint.colorFilter = null
        keyPaint.xfermode = maskPaintXfer
        canvas.drawBitmap(sprite, x, y, keyPaint)
        keyPaint.xfermode = null
        canvas.restoreToCount(save)

        // Legends (flex column centered at TOP_CY).
        val cy = y + PhoneMetrics.TOP_CY_FRAC * h
        val dual = def.sub != null && def.sub != def.char
        val effectiveShift = eng.effectiveShift()
        val shiftedVisual = dual && effectiveShift

        mainText.color = Color.parseColor(look.text)
        subText.color = Color.parseColor(look.text)

        val subLabel = def.sub
        val showLed = def.action == KeyAction.SHIFT || def.action == KeyAction.CAPS
        val globe = def.action == KeyAction.LANG

        val displayLabel = when {
            def.isLetter && effectiveShift -> def.label.uppercase()
            def.isLetter -> def.label.lowercase()
            else -> def.label
        }

        val mainSize = def.fontSize * em
        mainText.textSize = mainSize
        val subSize = 0.18f * em
        subText.textSize = subSize

        val mainH = if (globe) 0.42f * em else mainText.fontMetrics.bottom - mainText.fontMetrics.top
        val subH = if (subLabel != null) subText.fontMetrics.bottom - subText.fontMetrics.top else 0f
        val ledSize = 0.12f * em
        val ledGap = 0.06f * em
        val ledH = if (showLed) ledSize + ledGap else 0f
        val groupH = subH + mainH + ledH
        var top = cy - groupH / 2f

        if (subLabel != null) {
            subText.alpha = if (shiftedVisual) 255 else 158 // opacity 1 / 0.62
            val subCy = top + subH / 2f
            canvas.drawText(subLabel, x + w / 2f, subCy - (subText.fontMetrics.top + subText.fontMetrics.bottom) / 2f, subText)
            top += subH
        }

        if (globe) {
            drawGlobe(canvas, x + w / 2f, top + mainH / 2f, 0.42f * em, mainText.color)
        } else {
            mainText.alpha = if (shiftedVisual) 107 else 255 // dual main dims to 0.42
            val mainCy = top + mainH / 2f
            canvas.drawText(displayLabel, x + w / 2f, mainCy - (mainText.fontMetrics.top + mainText.fontMetrics.bottom) / 2f, mainText)
            mainText.alpha = 255
        }
        top += mainH

        if (showLed) {
            val ledState = ledStateOf(eng, def)
            val cx = x + w / 2f
            val cyLed = top + ledGap + ledSize / 2f
            when (ledState) {
                "once" -> {
                    ledPaint.color = 0x30FFFFFF
                    canvas.drawCircle(cx, cyLed, ledSize * 1.6f, ledPaint)
                    ledPaint.color = Color.WHITE
                    canvas.drawCircle(cx, cyLed, ledSize / 2f, ledPaint)
                }
                "locked" -> {
                    ledPaint.color = 0x4034D399
                    canvas.drawCircle(cx, cyLed, ledSize * 1.8f, ledPaint)
                    ledPaint.color = Color.rgb(0x34, 0xD3, 0x99)
                    canvas.drawCircle(cx, cyLed, ledSize / 2f, ledPaint)
                }
                else -> {
                    ledPaint.color = 0x33FFFFFF
                    canvas.drawCircle(cx, cyLed, ledSize / 2f, ledPaint)
                }
            }
        }

        canvas.restore()
    }

    private fun ledStateOf(eng: PhoneEngine, def: com.beghabokhosh.keyphone.layout.KeyDef): String = when (def.action) {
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

    /** Globe SVG (viewBox 24): circle r9.5, ellipse rx4.2 ry9.5, equator line. */
    private fun drawGlobe(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (1.9f / 24f) * size
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            this.color = color
        }
        val s = size / 24f
        val save = canvas.save()
        canvas.translate(cx - size / 2f, cy - size / 2f)
        canvas.scale(s, s)
        val path = Path()
        path.addOval(RectF(12f - 9.5f, 12f - 9.5f, 12f + 9.5f, 12f + 9.5f), Path.Direction.CW)
        canvas.drawPath(path, stroke)
        path.reset()
        path.addOval(RectF(12f - 4.2f, 12f - 9.5f, 12f + 4.2f, 12f + 9.5f), Path.Direction.CW)
        canvas.drawPath(path, stroke)
        canvas.drawLine(2.5f, 12f, 21.5f, 12f, stroke)
        canvas.restoreToCount(save)
    }

    /* ------------------------------------------------------------------ */
    /*  Bitmap / filter caches                                            */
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

    private fun lookFilter(look: Look): ColorMatrixColorFilter? {
        if (look.hue == 0f && look.saturate == 1f && look.brightness == 1f) return null
        lookFilters[look]?.let { return it }
        val m = ColorMatrix()
        // CSS filter order: hue-rotate → saturate → brightness.
        val hue = ColorMatrix()
        rotateHue(hue, look.hue)
        m.postConcat(hue)
        val sat = ColorMatrix()
        sat.setSaturation(look.saturate)
        m.postConcat(sat)
        val bright = ColorMatrix(
            floatArrayOf(
                look.brightness, 0f, 0f, 0f, 0f,
                0f, look.brightness, 0f, 0f, 0f,
                0f, 0f, look.brightness, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
        m.postConcat(bright)
        val filter = ColorMatrixColorFilter(m)
        lookFilters[look] = filter
        return filter
    }

    /** Explicit W3C feColorMatrix hue rotation (Android setRotate differs). */
    private fun rotateHue(m: ColorMatrix, degrees: Float) {
        val rad = Math.toRadians(degrees.toDouble())
        val c = Math.cos(rad).toFloat()
        val s = Math.sin(rad).toFloat()
        val matrix = floatArrayOf(
            0.213f + c * 0.787f - s * 0.213f, 0.715f - c * 0.715f - s * 0.715f, 0.072f - c * 0.072f + s * 0.928f, 0f, 0f,
            0.213f - c * 0.213f + s * 0.143f, 0.715f + c * 0.285f + s * 0.140f, 0.072f - c * 0.072f - s * 0.283f, 0f, 0f,
            0.213f - c * 0.213f - s * 0.787f, 0.715f - c * 0.715f + s * 0.715f, 0.072f + c * 0.928f + s * 0.072f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        )
        m.setConcat(ColorMatrix(matrix), m)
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
