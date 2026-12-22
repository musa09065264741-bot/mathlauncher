package com.musa.mathlauncher

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.app.NotificationManagerCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val NP_MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val NP_WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

class NotificationPanel(context: Context) : FrameLayout(context) {

    private val column = LinearLayout(context)
    private val clearBtn = TextView(context)
    private val accessBtn = TextView(context)
    private val emptyView = TextView(context)
    private val list = LinearLayout(context)
    private val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

    private fun px(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    init {
        visibility = View.GONE
        isClickable = true
        setBackgroundColor(Ink.SHEET)

        column.orientation = LinearLayout.VERTICAL

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(context).ink(24f, Ink.TEXT, Fonts.medium, -0.01f).apply {
            text = "Notification Centre"
            setPadding(px(4), 0, 0, 0)
        }
        header.addView(title, LinearLayout.LayoutParams(0, NP_WRAP, 1f))

        clearBtn.apply {
            ink(15f, Ink.ACCENT, Fonts.medium)
            text = "Clear"
            contentDescription = "Clear all notifications"
            setPadding(px(12), px(8), px(4), px(8))
            setOnClickListener { NotificationStore.service?.cancelAllNotifications() }
        }
        header.addView(clearBtn, LinearLayout.LayoutParams(NP_WRAP, NP_WRAP))
        column.addView(header, LinearLayout.LayoutParams(NP_MATCH, NP_WRAP).apply {
            bottomMargin = px(18)
        })

        accessBtn.apply {
            ink(15f, Ink.ACCENT_ON, Fonts.medium)
            text = "Tap to allow notification access"
            gravity = Gravity.CENTER
            setPadding(px(16), px(16), px(16), px(16))
            background = surface(context, Ink.R_M, Ink.ACCENT)
            setOnClickListener {
                val i = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(i)
                } catch (e: Exception) {
                    // settings screen not available
                }
            }
        }
        column.addView(accessBtn, LinearLayout.LayoutParams(NP_MATCH, NP_WRAP).apply {
            bottomMargin = px(12)
        })

        emptyView.apply {
            ink(16f, Ink.TEXT_3)
            text = "No notifications"
            gravity = Gravity.CENTER
            setPadding(0, px(72), 0, 0)
            compoundDrawablePadding = px(14)
            setCompoundDrawables(
                null, glyphDrawable(context, GlyphKind.BELL_OFF, Ink.TEXT_3, 40), null, null
            )
        }
        column.addView(emptyView, LinearLayout.LayoutParams(NP_MATCH, NP_WRAP))

        val scroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        list.orientation = LinearLayout.VERTICAL
        scroll.addView(list, ViewGroup.LayoutParams(NP_MATCH, NP_WRAP))
        column.addView(scroll, LinearLayout.LayoutParams(NP_MATCH, 0, 1f))

        val handle = FrameLayout(context)
        val pill = View(context).apply {
            background = surface(context, Ink.PILL, Ink.FILL_2)
        }
        handle.addView(pill, FrameLayout.LayoutParams(px(40), px(4), Gravity.CENTER))
        handle.setOnTouchListener { _, e ->
            if (e.actionMasked == MotionEvent.ACTION_UP) hide()
            true
        }
        column.addView(handle, LinearLayout.LayoutParams(NP_MATCH, px(36)))

        addView(column, FrameLayout.LayoutParams(NP_MATCH, NP_MATCH))

        NotificationStore.onChange = { render() }
    }

    fun setInsets(top: Int, bottom: Int) {
        column.setPadding(px(16), top + px(12), px(16), bottom + px(8))
    }

    private fun slideDistance(): Float {
        val h = if (height > 0) height else resources.displayMetrics.heightPixels
        return h.toFloat()
    }

    fun show() {
        render()
        animate().cancel()
        visibility = View.VISIBLE
        translationY = -slideDistance()
        animate().translationY(0f).setDuration(280)
            .setInterpolator(android.view.animation.DecelerateInterpolator(1.6f)).start()
    }

    fun hide() {
        animate().cancel()
        animate().translationY(-slideDistance()).setDuration(220)
            .setInterpolator(android.view.animation.AccelerateInterpolator()).withEndAction {
                visibility = View.GONE
            }.start()
    }

    fun render() {
        val enabled = NotificationManagerCompat.getEnabledListenerPackages(context)
            .contains(context.packageName)
        val items = NotificationStore.items.toList()

        accessBtn.visibility = if (enabled) View.GONE else View.VISIBLE
        clearBtn.visibility = if (enabled && items.isNotEmpty()) View.VISIBLE else View.INVISIBLE
        emptyView.visibility = if (enabled && items.isEmpty()) View.VISIBLE else View.GONE

        list.removeAllViews()
        for (n in items) {
            list.addView(row(n), LinearLayout.LayoutParams(NP_MATCH, NP_WRAP).apply {
                bottomMargin = px(10)
            })
        }
    }

    private fun row(n: NoteItem): View {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(px(14), px(14), px(8), px(14))
            background = surface(context, Ink.R_M, Ink.FILL, Ink.HAIR)
        }

        val icon = ImageView(context).apply {
            setImageDrawable(n.icon)
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, view.width * 0.225f)
                }
            }
        }
        card.addView(icon, LinearLayout.LayoutParams(px(38), px(38)))

        val col = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        val top = TextView(context).ink(11f, Ink.TEXT_3, Fonts.medium, 0.06f).apply {
            text = n.appName.uppercase() + "  ·  " + timeFmt.format(Date(n.time))
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        col.addView(top)

        if (n.title.isNotEmpty()) {
            val t = TextView(context).ink(15f, Ink.TEXT, Fonts.medium).apply {
                text = n.title
                setPadding(0, px(3), 0, 0)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            col.addView(t)
        }

        if (n.text.isNotEmpty()) {
            val b = TextView(context).ink(14f, Ink.TEXT_2).apply {
                text = n.text
                setPadding(0, px(2), 0, 0)
                maxLines = 3
                ellipsize = TextUtils.TruncateAt.END
            }
            col.addView(b)
        }

        card.addView(col, LinearLayout.LayoutParams(0, NP_WRAP, 1f).apply {
            leftMargin = px(12)
        })

        val x = FrameLayout(context).apply {
            contentDescription = "Dismiss notification"
            addView(
                GlyphView(context, GlyphKind.CLOSE, Ink.TEXT_3),
                FrameLayout.LayoutParams(px(14), px(14), Gravity.CENTER)
            )
            setOnClickListener { NotificationStore.service?.cancelNotification(n.key) }
        }
        card.addView(x, LinearLayout.LayoutParams(px(36), px(36)))

        card.setOnClickListener {
            try {
                n.intent?.send()
            } catch (e: Exception) {
                // notification can no longer be opened
            }
            hide()
        }
        return card
    }
}
