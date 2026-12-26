package com.musa.mathlauncher

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.format.DateFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

class MathClockView(context: Context) : View(context) {

    private val d = context.resources.displayMetrics.density

    private val equations = arrayOf(
        "5-4", "1+1", "9÷3", "2²", "10÷2", "3×2",
        "14÷2", "2³", "3²", "5×2", "22÷2", "4×3"
    )

    private val accent = Ink.ACCENT

    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x14FFFFFF
        style = Paint.Style.FILL
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x40FFFFFF
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * d
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCCFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accent
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    }
    private val hourPaint = handPaint(Color.WHITE, 5.5f)
    private val minutePaint = handPaint(Color.WHITE, 3.5f)
    private val secondPaint = handPaint(accent, 1.8f)
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }

    private fun handPaint(c: Int, w: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = c
        style = Paint.Style.STROKE
        strokeWidth = w * d
        strokeCap = Paint.Cap.ROUND
    }

    private val tick = object : Runnable {
        override fun run() {
            invalidate()
            postDelayed(this, 1000L - System.currentTimeMillis() % 1000L)
        }
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        removeCallbacks(tick)
        if (isVisible) post(tick)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(tick)
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val r = min(w, h) / 2f
        textPaint.textSize = r * 0.125f
        highlightPaint.textSize = r * 0.14f
    }

    private fun drawHand(c: Canvas, cx: Float, cy: Float, angle: Float, len: Float, tail: Float, p: Paint) {
        c.save()
        c.rotate(angle, cx, cy)
        c.drawLine(cx, cy + tail, cx, cy - len, p)
        c.restore()
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val r = min(cx, cy) - 4f * d

        canvas.drawCircle(cx, cy, r, facePaint)
        canvas.drawCircle(cx, cy, r, ringPaint)

        val cal = Calendar.getInstance()
        val h = cal.get(Calendar.HOUR)
        val m = cal.get(Calendar.MINUTE)
        val s = cal.get(Calendar.SECOND)
        val currentMark = if (h == 0) 12 else h

        for (i in 1..12) {
            val ang = Math.toRadians(i * 30.0 - 90.0)
            val x = cx + (r * 0.80f * cos(ang)).toFloat()
            val y = cy + (r * 0.80f * sin(ang)).toFloat()
            val p = if (i == currentMark) highlightPaint else textPaint
            val ty = y - (p.descent() + p.ascent()) / 2f
            canvas.drawText(equations[i - 1], x, ty, p)
        }

        val hourAngle = (h + m / 60f) * 30f
        val minuteAngle = (m + s / 60f) * 6f
        val secondAngle = s * 6f

        drawHand(canvas, cx, cy, hourAngle, r * 0.45f, 0f, hourPaint)
        drawHand(canvas, cx, cy, minuteAngle, r * 0.62f, 0f, minutePaint)
        drawHand(canvas, cx, cy, secondAngle, r * 0.70f, r * 0.12f, secondPaint)
        canvas.drawCircle(cx, cy, 5f * d, centerPaint)
    }
}

/**
 * The Maths Launcher home screen's clock: the Math Clock face with the date and time,
 * shown at the top of home above the apps.
 */
class HomeClock(context: Context) : LinearLayout(context) {

    private val d = context.resources.displayMetrics.density
    private val dateView = TextView(context)
    private val timeView = TextView(context)
    private val clock = MathClockView(context)

    private val tick = object : Runnable {
        override fun run() {
            updateTexts()
            postDelayed(this, 1000L - System.currentTimeMillis() % 1000L)
        }
    }

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding((14 * d).toInt(), (12 * d).toInt(), (18 * d).toInt(), (12 * d).toInt())
        background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0xFF0E0E2C.toInt(), 0xFF05050F.toInt())
        ).apply { cornerRadius = 26 * d }

        dateView.textSize = 15f
        dateView.setTextColor(0xCCFFFFFF.toInt())
        dateView.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

        timeView.textSize = 44f
        timeView.setTextColor(Color.WHITE)
        timeView.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)

        val size = (140 * d).toInt()
        addView(clock, LayoutParams(size, size))

        val texts = LinearLayout(context)
        texts.orientation = VERTICAL
        texts.gravity = Gravity.CENTER_VERTICAL
        texts.addView(timeView, LayoutParams(WRAP, WRAP))
        texts.addView(dateView, LayoutParams(WRAP, WRAP))
        addView(texts, LayoutParams(0, WRAP, 1f).apply { leftMargin = (16 * d).toInt() })

        updateTexts()
    }

    private fun updateTexts() {
        val now = Date()
        dateView.text = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)
        val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
        timeView.text = SimpleDateFormat(pattern, Locale.getDefault()).format(now)
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        removeCallbacks(tick)
        if (isVisible) post(tick)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(tick)
        super.onDetachedFromWindow()
    }
}
