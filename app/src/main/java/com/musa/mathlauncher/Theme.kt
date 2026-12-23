package com.musa.mathlauncher

import android.content.Context
import android.content.SharedPreferences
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

    val ACCENT: Int get() = Look.accent   // the user's chosen accent
    val ACCENT_ON = 0xFF0B0C14.toInt()  // icons and text on top of the accent

    const val R_M = 18                  // tiles, rows, buttons
    const val R_L = 26                  // large cards
    const val PILL = 100
}

/**
 * Appearance for the home layer (wallpaper, labels, search, dock, settings sheet):
 * dark or light, plus one accent colour the user can change.
 * Both are saved in the same "launcher" preferences as the other settings.
 * Full-screen overlays (drawer, search, lock, Control and Notification Centre)
 * stay dark glass in both appearances.
 */
object Look {
    val DEFAULT_ACCENT = 0xFF8B7FF5.toInt()

    val ACCENTS = intArrayOf(
        0xFF8B7FF5.toInt(),   // violet
        0xFF5B9DFF.toInt(),   // blue
        0xFF2DD4BF.toInt(),   // teal
        0xFF6FD08C.toInt(),   // green
        0xFFFFB454.toInt(),   // amber
        0xFFF472B6.toInt()    // rose
    )

    private var prefs: SharedPreferences? = null

    fun init(ctx: Context) {
        prefs = ctx.applicationContext.getSharedPreferences("launcher", Context.MODE_PRIVATE)
    }

    var light: Boolean
        get() = prefs?.getBoolean("light", false) ?: false
        set(v) {
            prefs?.edit()?.putBoolean("light", v)?.apply()
        }

    var accent: Int
        get() = prefs?.getInt("accent", DEFAULT_ACCENT) ?: DEFAULT_ACCENT
        set(v) {
            prefs?.edit()?.putInt("accent", v)?.apply()
        }

    private fun pick(dark: Int, lightValue: Int): Int = if (light) lightValue else dark

    val wallTop: Int get() = pick(0xFF15172E.toInt(), 0xFFF4F5FA.toInt())
    val wallBottom: Int get() = pick(0xFF07080E.toInt(), 0xFFD9DCEA.toInt())

    val text: Int get() = pick(0xFFF1F3F8.toInt(), 0xFF14151F.toInt())
    val text2: Int get() = pick(0xFFA1A9BC.toInt(), 0xFF5A6074.toInt())
    val text3: Int get() = pick(0xFF6B748B.toInt(), 0xFF8A90A3.toInt())

    val glass: Int get() = pick(0x1FFFFFFF, 0xB8FFFFFF.toInt())     // search bar and dock
    val glassEdge: Int get() = pick(0x1AFFFFFF, 0x14000000)
    val chip: Int get() = pick(0x1FFFFFFF, 0x0F000000)               // buttons inside the sheet
    val card: Int get() = pick(0xFF12141F.toInt(), 0xFFFFFFFF.toInt())
    val scrim: Int get() = pick(0x99000000.toInt(), 0x66000000)
    val dotOff: Int get() = pick(0x44FFFFFF, 0x33000000)
    val labelShadow: Int get() = pick(0x66000000, 0x00000000)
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
