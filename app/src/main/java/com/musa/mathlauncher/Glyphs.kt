package com.musa.mathlauncher

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** Names for the icons below */
object GlyphKind {
    const val CLOSE = 1
    const val BELL_OFF = 5
    const val FLASH = 6
    const val SUN = 7
    const val VOLUME = 8
    const val PLANE = 9
    const val WIFI = 10
    const val BLUETOOTH = 11
    const val SIGNAL = 12
    const val TIMER = 13
    const val CALC = 14
    const val CAMERA = 15
    const val SLIDERS = 16
}

/**
 * One consistent icon family, drawn in code on a 24 x 24 grid with the same
 * rounded stroke. No emoji, so it looks the same on every phone.
 */
class Glyph(private val kind: Int, var tint: Int = Ink.TEXT) : Drawable() {

    private val line = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val box = RectF()

    init {
        line.style = Paint.Style.STROKE
        line.strokeWidth = 1.8f
        line.strokeCap = Paint.Cap.ROUND
        line.strokeJoin = Paint.Join.ROUND
        fill.style = Paint.Style.FILL
    }

    override fun draw(c: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val s = minOf(b.width(), b.height()) / 24f
        line.color = tint
        fill.color = tint
        c.save()
        c.translate(b.exactCenterX() - 12f * s, b.exactCenterY() - 12f * s)
        c.scale(s, s)
        when (kind) {
            GlyphKind.CLOSE -> {
                c.drawLine(6f, 6f, 18f, 18f, line)
                c.drawLine(18f, 6f, 6f, 18f, line)
            }
            GlyphKind.BELL_OFF -> {
                path.reset()
                path.moveTo(6f, 16.5f)
                path.lineTo(6f, 11f)
                box.set(6f, 5f, 18f, 17f)
                path.arcTo(box, 180f, 180f)
                path.lineTo(18f, 16.5f)
                path.lineTo(19.5f, 18.5f)
                path.lineTo(4.5f, 18.5f)
                path.close()
                c.drawPath(path, line)
                c.drawLine(10.5f, 21.2f, 13.5f, 21.2f, line)
                c.drawLine(4f, 4f, 20f, 20f, line)
            }
            GlyphKind.FLASH -> {
                path.reset()
                path.moveTo(13f, 2.5f)
                path.lineTo(5.5f, 13.5f)
                path.lineTo(11f, 13.5f)
                path.lineTo(10f, 21.5f)
                path.lineTo(18.5f, 10f)
                path.lineTo(12.5f, 10f)
                path.close()
                c.drawPath(path, line)
            }
            GlyphKind.SUN -> {
                c.drawCircle(12f, 12f, 4f, line)
                for (i in 0 until 8) {
                    val a = i * Math.PI / 4.0
                    val ca = cos(a).toFloat()
                    val sa = sin(a).toFloat()
                    c.drawLine(12f + ca * 7f, 12f + sa * 7f, 12f + ca * 9.6f, 12f + sa * 9.6f, line)
                }
            }
            GlyphKind.VOLUME -> {
                path.reset()
                path.moveTo(4f, 9.5f)
                path.lineTo(8f, 9.5f)
                path.lineTo(13f, 5.5f)
                path.lineTo(13f, 18.5f)
                path.lineTo(8f, 14.5f)
                path.lineTo(4f, 14.5f)
                path.close()
                c.drawPath(path, line)
                box.set(9f, 8f, 17f, 16f)
                c.drawArc(box, -50f, 100f, false, line)
                box.set(6.5f, 5.5f, 19.5f, 18.5f)
                c.drawArc(box, -50f, 100f, false, line)
            }
            GlyphKind.PLANE -> {
                path.reset()
                path.moveTo(12f, 2.5f)
                path.lineTo(13.6f, 5f)
                path.lineTo(13.6f, 10f)
                path.lineTo(21.5f, 15f)
                path.lineTo(21.5f, 17f)
                path.lineTo(13.6f, 14.7f)
                path.lineTo(13.6f, 19f)
                path.lineTo(16f, 20.8f)
                path.lineTo(16f, 22f)
                path.lineTo(12f, 21f)
                path.lineTo(8f, 22f)
                path.lineTo(8f, 20.8f)
                path.lineTo(10.4f, 19f)
                path.lineTo(10.4f, 14.7f)
                path.lineTo(2.5f, 17f)
                path.lineTo(2.5f, 15f)
                path.lineTo(10.4f, 10f)
                path.lineTo(10.4f, 5f)
                path.close()
                c.drawPath(path, fill)
            }
            GlyphKind.WIFI -> {
                box.set(8f, 15.5f, 16f, 23.5f)
                c.drawArc(box, 225f, 90f, false, line)
                box.set(4f, 11.5f, 20f, 27.5f)
                c.drawArc(box, 225f, 90f, false, line)
                box.set(0f, 7.5f, 24f, 31.5f)
                c.drawArc(box, 225f, 90f, false, line)
                c.drawCircle(12f, 19.5f, 1.4f, fill)
            }
            GlyphKind.BLUETOOTH -> {
                path.reset()
                path.moveTo(7f, 7.5f)
                path.lineTo(17f, 16.5f)
                path.lineTo(12f, 21f)
                path.lineTo(12f, 3f)
                path.lineTo(17f, 7.5f)
                path.lineTo(7f, 16.5f)
                c.drawPath(path, line)
            }
            GlyphKind.SIGNAL -> {
                val w = line.strokeWidth
                line.strokeWidth = 2.6f
                c.drawLine(5.5f, 18.5f, 5.5f, 15.5f, line)
                c.drawLine(10.2f, 18.5f, 10.2f, 12f, line)
                c.drawLine(14.9f, 18.5f, 14.9f, 8.5f, line)
                c.drawLine(19.6f, 18.5f, 19.6f, 5f, line)
                line.strokeWidth = w
            }
            GlyphKind.TIMER -> {
                c.drawCircle(12f, 13.5f, 7.5f, line)
                c.drawLine(10f, 3f, 14f, 3f, line)
                c.drawLine(12f, 13.5f, 12f, 9.5f, line)
                c.drawLine(12f, 13.5f, 14.8f, 15.2f, line)
            }
            GlyphKind.CALC -> {
                box.set(5f, 3f, 19f, 21f)
                c.drawRoundRect(box, 2.8f, 2.8f, line)
                c.drawLine(8.5f, 7.6f, 15.5f, 7.6f, line)
                c.drawCircle(9f, 12.5f, 1.15f, fill)
                c.drawCircle(15f, 12.5f, 1.15f, fill)
                c.drawCircle(9f, 16.5f, 1.15f, fill)
                c.drawCircle(15f, 16.5f, 1.15f, fill)
            }
            GlyphKind.CAMERA -> {
                box.set(3f, 7f, 21f, 19.5f)
                c.drawRoundRect(box, 3f, 3f, line)
                c.drawCircle(12f, 13.2f, 3.3f, line)
                path.reset()
                path.moveTo(8.6f, 7f)
                path.lineTo(9.8f, 4.8f)
                path.lineTo(14.2f, 4.8f)
                path.lineTo(15.4f, 7f)
                c.drawPath(path, line)
            }
            GlyphKind.SLIDERS -> {
                c.drawLine(4f, 7f, 20f, 7f, line)
                c.drawLine(4f, 12f, 20f, 12f, line)
                c.drawLine(4f, 17f, 20f, 17f, line)
                c.drawCircle(9f, 7f, 2.3f, fill)
                c.drawCircle(15.5f, 12f, 2.3f, fill)
                c.drawCircle(8f, 17f, 2.3f, fill)
            }
        }
        c.restore()
    }

    override fun setAlpha(alpha: Int) {}

    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/** An icon as a view. Always give it an explicit size in its layout params. */
class GlyphView(context: Context, kind: Int, tint: Int = Ink.TEXT) : View(context) {

    private val glyph = Glyph(kind, tint)

    fun setTint(color: Int) {
        glyph.tint = color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        glyph.setBounds(0, 0, width, height)
        glyph.draw(canvas)
    }
}

/** An icon sized for use as a text view's top or left drawable */
fun glyphDrawable(ctx: Context, kind: Int, tint: Int, sizeDp: Int): Drawable {
    val g = Glyph(kind, tint)
    val px = ctx.dpx(sizeDp)
    g.setBounds(0, 0, px, px)
    return g
}
