package com.musa.mathlauncher

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.MotionEvent
import android.view.View
import android.widget.TextView

/**
 * Shared look for the Control Centre and Notification Centre.
 * One violet accent, soft white text, hairline borders, three corner sizes.
 */
object Ink {
    val SHEET = 0xF40A0C13.toInt()      // full-screen panel background
    val FILL = 0x14FFFFFF               // quiet card background
    val FILL_2 = 0x24FFFFFF             // stronger button background
    val HAIR = 0x1AFFFFFF               // 1dp borders

    val TEXT = 0xFFF1F3F8.toInt()
    val TEXT_2 = 0xFFA1A9BC.toInt()
    val TEXT_3 = 0xFF6B748B.toInt()

    val ACCENT = 0xFF8B7FF5.toInt()
    val ACCENT_ON = 0xFF0B0C14.toInt()  // icons and text on top of the accent

    const val R_M = 18                  // tiles, rows, buttons
    const val R_L = 26                  // large cards
    const val PILL = 100
}

object Fonts {
    val regular: Typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    val medium: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
}

fun Context.dpx(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()

fun Context.dpf(v: Float): Float = v * resources.displayMetrics.density

/** A rounded surface with an optional 1dp border */
fun surface(ctx: Context, radiusDp: Int, fill: Int, stroke: Int = 0): GradientDrawable {
    val d = GradientDrawable()
    d.cornerRadius = ctx.dpf(radiusDp.toFloat())
    d.setColor(fill)
    if (stroke != 0) d.setStroke(maxOf(1, ctx.dpx(1)), stroke)
    return d
}

/** A round surface */
fun disc(ctx: Context, fill: Int, stroke: Int = 0): GradientDrawable {
    val d = GradientDrawable()
    d.shape = GradientDrawable.OVAL
    d.setColor(fill)
    if (stroke != 0) d.setStroke(maxOf(1, ctx.dpx(1)), stroke)
    return d
}

/** Size, colour, typeface and letter spacing in one call */
fun TextView.ink(sp: Float, color: Int, face: Typeface = Fonts.regular, spacing: Float = 0f): TextView {
    textSize = sp
    setTextColor(color)
    typeface = face
    letterSpacing = spacing
    return this
}

/** A small press-down effect. Lets clicks through untouched. */
fun View.pressable(to: Float = 0.95f) {
    setOnTouchListener { v, e ->
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN ->
                v.animate().scaleX(to).scaleY(to).setDuration(90).start()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                v.animate().scaleX(1f).scaleY(1f).setDuration(160).start()
        }
        false
    }
}
