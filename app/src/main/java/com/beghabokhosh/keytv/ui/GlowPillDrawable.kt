package com.beghabokhosh.keytv.ui

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import kotlin.math.min

/**
 * Rounded chip pill. Unfocused = translucent slate pill with hairline border;
 * focused = white pill wrapped in the web's cyan focus glow
 * (0 0 0 3px rgba(56,189,248,.55), 0 6px 18px rgba(56,189,248,.35)).
 */
class GlowPillDrawable(private val focused: Boolean) : Drawable() {

    private val bg = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val rect = RectF(b)
        val radius = min(rect.width(), rect.height()) / 2f
        val density = b.height() / 24f.coerceAtLeast(1f) // ≈ pill height / 24
        val strokeW = 1.5f * (b.height() / 26f).coerceAtLeast(0.8f)

        if (focused) {
            // Layered cyan bloom
            glow.strokeWidth = strokeW * 7f
            glow.color = Color.parseColor("#1A38BDF8")
            canvas.drawRoundRect(rect, radius, radius, glow)
            glow.strokeWidth = strokeW * 4f
            glow.color = Color.parseColor("#3338BDF8")
            canvas.drawRoundRect(rect, radius, radius, glow)
            bg.color = Color.WHITE
            canvas.drawRoundRect(rect, radius, radius, bg)
            stroke.strokeWidth = strokeW
            stroke.color = Color.WHITE
            canvas.drawRoundRect(rect, radius, radius, stroke)
        } else {
            bg.color = Color.parseColor("#0FFFFFFF") // rgba(255,255,255,.06)
            canvas.drawRoundRect(rect, radius, radius, bg)
            stroke.strokeWidth = strokeW
            stroke.color = Color.parseColor("#1CFFFFFF") // rgba(255,255,255,.11)
            canvas.drawRoundRect(rect, radius, radius, stroke)
        }
    }

    override fun setAlpha(alpha: Int) = Unit

    override fun setColorFilter(colorFilter: ColorFilter?) = Unit

    @Deprecated("Deprecated in android.graphics.drawable.Drawable")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
