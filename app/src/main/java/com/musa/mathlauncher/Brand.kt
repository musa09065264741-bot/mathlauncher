package com.musa.mathlauncher

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable

/**
 * The Maths Launcher mark: a pi built from a bar, a post and a post that
 * curls into a quarter circle. These are the same numbers as the app icon
 * (ic_launcher_foreground.xml), drawn on the same 108 x 108 canvas, so the
 * icon on the home screen and the logo inside the app are one design.
 *
 * rounded = true draws its own rounded corners (for use as a header logo).
 * rounded = false is a full square, for icon views that clip it themselves.
 */
class LogoMark(private val rounded: Boolean = false) : Drawable() {

    private val bg = Paint(Paint.ANTI_ALIAS_FLAG)
    private val white = strokePaint(0xFFF1F3F8.toInt())
    private val violet = strokePaint(0xFF8B7FF5.toInt())
    private val bar = Path()
    private val post = Path()
    private val curl = Path()
    private val rect = RectF()
    private val arcBox = RectF()

    init {
        bg.color = 0xFF0B0C14.toInt()
        bar.moveTo(36.15f, 40.02f)
        bar.lineTo(71.85f, 40.02f)
        post.moveTo(45.67f, 41.21f)
        post.lineTo(45.67f, 67.98f)
        curl.moveTo(62.33f, 41.21f)
        curl.lineTo(62.33f, 59.65f)
        arcBox.set(62.33f, 59.65f - 8.33f, 62.33f + 2f * 8.33f, 59.65f + 8.33f)
        curl.arcTo(arcBox, 180f, -90f)
    }

    private fun strokePaint(c: Int): Paint {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        p.strokeWidth = 8.33f
        p.color = c
        return p
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val size = minOf(b.width(), b.height()).toFloat()
        val s = size / 108f
        canvas.save()
        canvas.translate(b.exactCenterX() - size / 2f, b.exactCenterY() - size / 2f)
        if (rounded) {
            rect.set(0f, 0f, size, size)
            canvas.drawRoundRect(rect, size * 0.225f, size * 0.225f, bg)
        } else {
            canvas.drawRect(0f, 0f, size, size, bg)
        }
        canvas.scale(s, s)
        canvas.drawPath(curl, violet)
        canvas.drawPath(bar, white)
        canvas.drawPath(post, white)
        canvas.restore()
    }

    // Every ImageView gets its own copy, so two views never fight over the bounds
    override fun getConstantState(): Drawable.ConstantState? {
        val keep = rounded
        return object : Drawable.ConstantState() {
            override fun newDrawable(): Drawable = LogoMark(keep)
            override fun getChangingConfigurations(): Int = 0
        }
    }

    override fun setAlpha(alpha: Int) {}

    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/** The magnifier in the home search bar. Same round stroke as the other drawn icons. */
class SearchGlyph(private val color: Int) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.color = color
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val s = minOf(b.width(), b.height()) / 24f
        p.strokeWidth = 2.1f * s
        canvas.save()
        canvas.translate(b.exactCenterX() - 12f * s, b.exactCenterY() - 12f * s)
        canvas.drawCircle(10.5f * s, 10.5f * s, 6.5f * s, p)
        canvas.drawLine(15.4f * s, 15.4f * s, 20.2f * s, 20.2f * s, p)
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {}

    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
