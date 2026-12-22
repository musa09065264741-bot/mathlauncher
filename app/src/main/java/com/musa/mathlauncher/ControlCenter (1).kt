package com.musa.mathlauncher

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

private const val CC_MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val CC_WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

/** Tall slider: drag up and down. The icon turns dark when the fill passes over it. */
class VerticalSlider(
    context: Context,
    glyphKind: Int,
    private val onChange: (Float) -> Unit
) : View(context) {

    private var level = 0.5f
    private val density = resources.displayMetrics.density
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Ink.FILL_2 }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF2F1F3F8.toInt() }
    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = density
        color = Ink.HAIR
    }
    private val glyph = Glyph(glyphKind, Ink.TEXT_2)
    private val rect = RectF()
    private val clip = Path()

    fun setLevel(v: Float) {
        level = v.coerceIn(0f, 1f)
        invalidate()
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                if (height > 0) {
                    level = (1f - e.y / height).coerceIn(0f, 1f)
                    invalidate()
                    onChange(level)
                }
            }
        }
        return true
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val r = Ink.R_L * density
        rect.set(0f, 0f, w, h)
        c.drawRoundRect(rect, r, r, bgPaint)
        clip.reset()
        clip.addRoundRect(rect, r, r, Path.Direction.CW)
        c.save()
        c.clipPath(clip)
        c.drawRect(0f, h * (1f - level), w, h, fillPaint)
        c.restore()
        rect.set(density / 2f, density / 2f, w - density / 2f, h - density / 2f)
        c.drawRoundRect(rect, r, r, edgePaint)

        val size = 26f * density
        val cy = h - 36f * density
        glyph.tone = if (h * (1f - level) < cy + size / 2f) 0xFF3B4157.toInt() else Ink.TEXT_2
        glyph.setBounds(
            (w / 2f - size / 2f).toInt(), (cy - size / 2f).toInt(),
            (w / 2f + size / 2f).toInt(), (cy + size / 2f).toInt()
        )
        glyph.draw(c)
    }
}

/** A round or rounded-square button with an icon, lit with the accent when on */
private class IconTile(
    context: Context,
    kind: Int,
    private val round: Boolean,
    private val name: String
) : FrameLayout(context) {

    private val mark = GlyphView(context, kind, Ink.TEXT)

    init {
        isClickable = true
        contentDescription = name
        addView(mark, FrameLayout.LayoutParams(context.dpx(24), context.dpx(24), Gravity.CENTER))
        pressable(0.94f)
        set(false)
    }

    fun set(active: Boolean) {
        mark.setTint(if (active) Ink.ACCENT_ON else Ink.TEXT)
        contentDescription = if (active) "$name, on" else name
        background = if (round) {
            if (active) disc(context, Ink.ACCENT) else disc(context, Ink.FILL_2, Ink.HAIR)
        } else {
            if (active) surface(context, Ink.R_M, Ink.ACCENT)
            else surface(context, Ink.R_M, Ink.FILL_2, Ink.HAIR)
        }
    }
}

class ControlCenter(
    context: Context,
    private val onOpenSettings: () -> Unit
) : FrameLayout(context) {

    private val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val connectivity =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val cameras = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    private var torchId: String? = null
    private var torchOn = false
    private var askedWrite = false
    private var brightMax = 255
    private var topInset = 0
    private var bottomInset = 0
    private var downY = 0f

    private val airplane = IconTile(context, GlyphKind.PLANE, true, "Airplane mode")
    private val mobile = IconTile(context, GlyphKind.SIGNAL, true, "Mobile data")
    private val wifi = IconTile(context, GlyphKind.WIFI, true, "Wi-Fi")
    private val bluetooth = IconTile(context, GlyphKind.BLUETOOTH, true, "Bluetooth")
    private val torchTile = IconTile(context, GlyphKind.FLASH, false, "Flashlight")
    private val silentTile = IconTile(context, GlyphKind.BELL_OFF, false, "Silent")
    private val column = LinearLayout(context)
    private val brightness: VerticalSlider
    private val volume: VerticalSlider

    private fun px(v: Int): Int = context.dpx(v)

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchId) {
                torchOn = enabled
                torchTile.set(torchOn)
            }
        }
    }

    init {
        visibility = View.GONE
        isClickable = true
        setBackgroundColor(Ink.SHEET)

        try {
            torchId = cameras.cameraIdList.firstOrNull { id ->
                cameras.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (e: Exception) {
            torchId = null
        }

        brightness = VerticalSlider(context, GlyphKind.SUN) { v -> setBrightness(v) }
        volume = VerticalSlider(context, GlyphKind.VOLUME) { v ->
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, (v * max + 0.5f).toInt(), 0)
        }
        brightness.contentDescription = "Brightness"
        volume.contentDescription = "Volume"

        column.orientation = LinearLayout.VERTICAL
        applyPadding()

        column.addView(TextView(context).ink(24f, Ink.TEXT, Fonts.medium, -0.01f).apply {
            text = "Control Centre"
        }, LinearLayout.LayoutParams(CC_WRAP, CC_WRAP).apply {
            leftMargin = px(4)
            bottomMargin = px(18)
        })

        val row1 = LinearLayout(context)
        row1.orientation = LinearLayout.HORIZONTAL
        row1.addView(
            connectivityCard(),
            LinearLayout.LayoutParams(0, px(150), 1f).apply { rightMargin = px(6) }
        )
        row1.addView(
            shortcutGrid(),
            LinearLayout.LayoutParams(0, px(150), 1f).apply { leftMargin = px(6) }
        )
        column.addView(row1, LinearLayout.LayoutParams(CC_MATCH, CC_WRAP))

        val row2 = LinearLayout(context)
        row2.orientation = LinearLayout.HORIZONTAL
        val sliders = LinearLayout(context)
        sliders.orientation = LinearLayout.HORIZONTAL
        sliders.addView(
            brightness,
            LinearLayout.LayoutParams(0, CC_MATCH, 1f).apply { rightMargin = px(6) }
        )
        sliders.addView(
            volume,
            LinearLayout.LayoutParams(0, CC_MATCH, 1f).apply { leftMargin = px(6) }
        )
        row2.addView(
            sliders,
            LinearLayout.LayoutParams(0, px(160), 1f).apply { rightMargin = px(6) }
        )
        val wide = LinearLayout(context)
        wide.orientation = LinearLayout.VERTICAL
        wide.addView(
            wideTile(GlyphKind.CAMERA, "Camera") { open(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)) },
            LinearLayout.LayoutParams(CC_MATCH, 0, 1f).apply { bottomMargin = px(6) }
        )
        wide.addView(
            wideTile(GlyphKind.SLIDERS, "Launcher") {
                hide()
                onOpenSettings()
            },
            LinearLayout.LayoutParams(CC_MATCH, 0, 1f).apply { topMargin = px(6) }
        )
        row2.addView(
            wide,
            LinearLayout.LayoutParams(0, px(160), 1f).apply { leftMargin = px(6) }
        )
        column.addView(
            row2,
            LinearLayout.LayoutParams(CC_MATCH, CC_WRAP).apply { topMargin = px(12) }
        )

        addView(column, FrameLayout.LayoutParams(CC_MATCH, CC_MATCH))
    }

    /* ---------------- building the tiles ---------------- */

    private fun makeCard(): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            isClickable = true
            background = surface(context, Ink.R_L, Ink.FILL, Ink.HAIR)
        }
    }

    private fun circleCell(tile: IconTile, onClick: () -> Unit): FrameLayout {
        tile.setOnClickListener { onClick() }
        val cell = FrameLayout(context)
        cell.addView(tile, FrameLayout.LayoutParams(px(56), px(56), Gravity.CENTER))
        return cell
    }

    private fun connectivityCard(): LinearLayout {
        val card = makeCard()
        card.setPadding(px(8), px(8), px(8), px(8))
        val r1 = LinearLayout(context)
        r1.orientation = LinearLayout.HORIZONTAL
        val r2 = LinearLayout(context)
        r2.orientation = LinearLayout.HORIZONTAL
        r1.addView(
            circleCell(airplane) { open(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)) },
            LinearLayout.LayoutParams(0, CC_MATCH, 1f)
        )
        r1.addView(
            circleCell(mobile) { open(Intent(Settings.ACTION_DATA_ROAMING_SETTINGS)) },
            LinearLayout.LayoutParams(0, CC_MATCH, 1f)
        )
        r2.addView(
            circleCell(wifi) { openWifi() },
            LinearLayout.LayoutParams(0, CC_MATCH, 1f)
        )
        r2.addView(
            circleCell(bluetooth) { open(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
            LinearLayout.LayoutParams(0, CC_MATCH, 1f)
        )
        card.addView(r1, LinearLayout.LayoutParams(CC_MATCH, 0, 1f))
        card.addView(r2, LinearLayout.LayoutParams(CC_MATCH, 0, 1f))
        return card
    }

    private fun tileParams(leftTile: Boolean): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, CC_MATCH, 1f).apply {
            if (leftTile) rightMargin = px(6) else leftMargin = px(6)
        }
    }

    private fun shortcutGrid(): LinearLayout {
        val col = LinearLayout(context)
        col.orientation = LinearLayout.VERTICAL
        val a = LinearLayout(context)
        a.orientation = LinearLayout.HORIZONTAL
        val b = LinearLayout(context)
        b.orientation = LinearLayout.HORIZONTAL

        torchTile.setOnClickListener { toggleTorch() }
        silentTile.setOnClickListener { toggleSilent() }
        val timer = IconTile(context, GlyphKind.TIMER, false, "Timer")
        timer.setOnClickListener { open(Intent(AlarmClock.ACTION_SET_TIMER)) }
        val calc = IconTile(context, GlyphKind.CALC, false, "Calculator")
        calc.setOnClickListener {
            open(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR))
        }

        a.addView(torchTile, tileParams(true))
        a.addView(silentTile, tileParams(false))
        b.addView(timer, tileParams(true))
        b.addView(calc, tileParams(false))

        col.addView(
            a,
            LinearLayout.LayoutParams(CC_MATCH, 0, 1f).apply { bottomMargin = px(6) }
        )
        col.addView(
            b,
            LinearLayout.LayoutParams(CC_MATCH, 0, 1f).apply { topMargin = px(6) }
        )
        return col
    }

    private fun wideTile(kind: Int, label: String, onClick: () -> Unit): LinearLayout {
        val row = LinearLayout(context)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(px(16), 0, px(16), 0)
        row.background = surface(context, Ink.R_M, Ink.FILL, Ink.HAIR)
        row.setOnClickListener { onClick() }
        row.pressable(0.97f)
        row.addView(GlyphView(context, kind, Ink.TEXT), LinearLayout.LayoutParams(px(22), px(22)))
        row.addView(
            TextView(context).ink(15f, Ink.TEXT, Fonts.medium).apply { text = label },
            LinearLayout.LayoutParams(CC_WRAP, CC_WRAP).apply { leftMargin = px(12) }
        )
        return row
    }

    /* ---------------- actions ---------------- */

    private fun say(t: String) {
        Toast.makeText(context, t, Toast.LENGTH_SHORT).show()
    }

    private fun open(intent: Intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            hide()
        } catch (e: Exception) {
            say("Can't open that here")
        }
    }

    private fun openWifi() {
        if (Build.VERSION.SDK_INT >= 29) {
            open(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
        } else {
            open(Intent(Settings.ACTION_WIFI_SETTINGS))
        }
    }

    private fun toggleTorch() {
        val id = torchId
        if (id == null) {
            say("No flashlight found")
            return
        }
        try {
            cameras.setTorchMode(id, !torchOn)
        } catch (e: Exception) {
            say("Flashlight is busy")
        }
    }

    private fun toggleSilent() {
        try {
            audio.ringerMode =
                if (audio.ringerMode == AudioManager.RINGER_MODE_NORMAL) {
                    AudioManager.RINGER_MODE_VIBRATE
                } else {
                    AudioManager.RINGER_MODE_NORMAL
                }
            refresh()
        } catch (e: Exception) {
            say("Allow Do Not Disturb access to change this")
        }
    }

    private fun setBrightness(v: Float) {
        if (!Settings.System.canWrite(context)) {
            if (!askedWrite) {
                askedWrite = true
                say("Allow \"Modify system settings\" for Math Launcher, then come back")
                open(
                    Intent(
                        Settings.ACTION_MANAGE_WRITE_SETTINGS,
                        Uri.parse("package:" + context.packageName)
                    )
                )
            }
            return
        }
        try {
            val b = (v * brightMax).toInt().coerceIn(1, brightMax)
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, b)
        } catch (e: Exception) {
            say("Can't change brightness")
        }
    }

    /* ---------------- state ---------------- */

    private fun refresh() {
        val airOn = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1
        } catch (e: Exception) {
            false
        }

        var wifiOn = false
        var cellOn = false
        try {
            @Suppress("DEPRECATION")
            for (n in connectivity.allNetworks) {
                val caps = connectivity.getNetworkCapabilities(n) ?: continue
                if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) continue
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) wifiOn = true
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) cellOn = true
            }
        } catch (e: Exception) {
            // leave both off
        }

        val btOn = try {
            (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)
                ?.adapter?.isEnabled == true
        } catch (e: Exception) {
            false
        }

        airplane.set(airOn)
        mobile.set(cellOn && !airOn)
        wifi.set(wifiOn)
        bluetooth.set(btOn)
        torchTile.set(torchOn)
        silentTile.set(audio.ringerMode != AudioManager.RINGER_MODE_NORMAL)

        val maxVol = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        volume.setLevel(audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVol)

        val cur = try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        } catch (e: Exception) {
            128
        }
        brightMax = if (cur > 255) 2047 else 255
        brightness.setLevel(cur.toFloat() / brightMax)
    }

    /* ---------------- show / hide ---------------- */

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        try {
            cameras.registerTorchCallback(torchCallback, null)
        } catch (e: Exception) {
            // no flashlight updates
        }
    }

    override fun onDetachedFromWindow() {
        try {
            cameras.unregisterTorchCallback(torchCallback)
        } catch (e: Exception) {
            // already gone
        }
        super.onDetachedFromWindow()
    }

    private fun applyPadding() {
        column.setPadding(px(20), topInset + px(24), px(20), bottomInset)
    }

    fun setInsets(top: Int, bottom: Int) {
        topInset = top
        bottomInset = bottom
        applyPadding()
    }

    private fun slideDistance(): Float {
        val h = if (height > 0) height else resources.displayMetrics.heightPixels
        return h.toFloat()
    }

    // Swipe up or tap the empty area to close
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> downY = e.y
            MotionEvent.ACTION_UP -> {
                if (downY - e.y > px(60) || abs(e.y - downY) < px(10)) hide()
            }
        }
        return true
    }

    fun show() {
        refresh()
        askedWrite = false
        animate().cancel()
        visibility = View.VISIBLE
        alpha = 1f
        translationY = -slideDistance()
        animate().translationY(0f).setDuration(280)
            .setInterpolator(DecelerateInterpolator(1.6f)).start()
    }

    fun hide() {
        if (visibility != View.VISIBLE) return
        animate().cancel()
        animate().translationY(-slideDistance()).setDuration(220)
            .setInterpolator(AccelerateInterpolator()).withEndAction {
                visibility = View.GONE
                translationY = 0f
            }.start()
    }
}
