package com.musa.mathlauncher

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class LauncherSettings(context: Context) {
    private val prefs = context.getSharedPreferences("launcher", Context.MODE_PRIVATE)

    var columns: Int
        get() = prefs.getInt("columns", 4)
        set(v) {
            prefs.edit().putInt("columns", v.coerceIn(3, 6)).apply()
        }

    var iconDp: Int
        get() = prefs.getInt("iconDp", 58)
        set(v) {
            prefs.edit().putInt("iconDp", v.coerceIn(44, 72)).apply()
        }

    var circle: Boolean
        get() = prefs.getBoolean("circle", false)
        set(v) {
            prefs.edit().putBoolean("circle", v).apply()
        }

    var hidden: Set<String>
        get() = (prefs.getStringSet("hidden", emptySet()) ?: emptySet()).toSet()
        set(v) {
            prefs.edit().putStringSet("hidden", HashSet(v)).apply()
        }
}

/**
 * The launcher settings sheet. Layout and hidden apps behave exactly as before;
 * Theme and Accent are new. onTheme runs when either of those changes,
 * onChanged runs for everything else.
 */
class SettingsPanel(
    context: Context,
    private val settings: LauncherSettings,
    private val onTheme: () -> Unit,
    private val onChanged: () -> Unit
) : FrameLayout(context) {

    private val colValue = TextView(context)
    private val sizeValue = TextView(context)
    private val squareBtn = TextView(context)
    private val circleBtn = TextView(context)
    private val hiddenValue = TextView(context)
    private val showAllBtn = TextView(context)
    private val darkBtn = TextView(context)
    private val lightBtn = TextView(context)
    private val swatches = LinearLayout(context)

    private fun px(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    init {
        visibility = View.GONE
        isClickable = true
        setBackgroundColor(Look.scrim)
        setOnClickListener { hide() }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(px(22), px(22), px(22), px(20))
            background = surface(context, 28, Look.card, Look.glassEdge)
            isClickable = true
        }

        // Header: the logo and the name
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = ImageView(context).apply {
            setImageDrawable(LogoMark(true))
        }
        header.addView(logo, LinearLayout.LayoutParams(px(44), px(44)))
        val names = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        names.addView(TextView(context).apply {
            text = "Maths Launcher"
            ink(19f, Look.text, Fonts.medium, -0.01f)
        })
        names.addView(TextView(context).apply {
            text = "Settings"
            ink(13f, Look.text2, Fonts.regular, 0.02f)
        })
        header.addView(names, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { leftMargin = px(14) })
        card.addView(header)

        // Layout
        card.addView(sectionLabel("LAYOUT"), sectionParams())
        card.addView(
            stepper("Columns", colValue,
                { settings.columns -= 1; changed() },
                { settings.columns += 1; changed() }),
            rowParams()
        )
        card.addView(
            stepper("Icon size", sizeValue,
                { settings.iconDp -= 4; changed() },
                { settings.iconDp += 4; changed() }),
            rowParams()
        )

        squareBtn.text = "Square"
        circleBtn.text = "Circle"
        squareBtn.setOnClickListener {
            settings.circle = false
            changed()
        }
        circleBtn.setOnClickListener {
            settings.circle = true
            changed()
        }
        card.addView(chipRow("Icon shape", squareBtn, circleBtn), rowParams())

        // Appearance
        card.addView(sectionLabel("APPEARANCE"), sectionParams())
        darkBtn.text = "Dark"
        lightBtn.text = "Light"
        darkBtn.setOnClickListener {
            if (Look.light) {
                Look.light = false
                onTheme()
            }
        }
        lightBtn.setOnClickListener {
            if (!Look.light) {
                Look.light = true
                onTheme()
            }
        }
        card.addView(chipRow("Theme", darkBtn, lightBtn), rowParams())

        card.addView(TextView(context).apply {
            text = "Accent colour"
            ink(15f, Look.text, Fonts.regular, 0.01f)
        }, rowParams())
        swatches.orientation = LinearLayout.HORIZONTAL
        card.addView(swatches, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = px(10) })

        // Apps
        card.addView(sectionLabel("APPS"), sectionParams())
        val hiddenRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        hiddenRow.addView(TextView(context).apply {
            text = "Hidden apps"
            ink(15f, Look.text, Fonts.regular, 0.01f)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        hiddenValue.ink(13f, Look.text2, Fonts.regular, 0.01f)
        hiddenRow.addView(hiddenValue, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { rightMargin = px(10) })
        showAllBtn.text = "Show all"
        showAllBtn.gravity = Gravity.CENTER
        showAllBtn.setPadding(px(14), 0, px(14), 0)
        showAllBtn.setOnClickListener {
            if (settings.hidden.isNotEmpty()) {
                settings.hidden = emptySet()
                changed()
            }
        }
        hiddenRow.addView(showAllBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, px(38)
        ))
        card.addView(hiddenRow, rowParams())

        val done = TextView(context).apply {
            text = "Done"
            ink(16f, Ink.ACCENT_ON, Fonts.medium, 0.01f)
            gravity = Gravity.CENTER
            setPadding(0, px(13), 0, px(13))
            background = surface(context, 20, Ink.ACCENT)
            pressable(0.98f)
            setOnClickListener { hide() }
        }
        card.addView(done, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = px(24) })

        // The card scrolls if a small screen cannot show all of it
        val scroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            addView(card, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        val cardWidth = (context.resources.displayMetrics.widthPixels * 0.88f).toInt()
        addView(scroll, FrameLayout.LayoutParams(
            cardWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER
        ).apply {
            topMargin = px(40)
            bottomMargin = px(40)
        })
    }

    private fun sectionLabel(t: String): TextView {
        return TextView(context).apply {
            text = t
            ink(11f, Look.text3, Fonts.medium, 0.14f)
        }
    }

    private fun sectionParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = px(24) }
    }

    private fun rowParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = px(14) }
    }

    private fun changed() {
        refresh()
        onChanged()
    }

    private fun chipRow(label: String, a: TextView, b: TextView): LinearLayout {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(TextView(context).apply {
            text = label
            ink(15f, Look.text, Fonts.regular, 0.01f)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        for (c in listOf(a, b)) {
            c.gravity = Gravity.CENTER
            c.setPadding(px(16), 0, px(16), 0)
        }
        row.addView(a, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, px(38)
        ).apply { rightMargin = px(8) })
        row.addView(b, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, px(38)
        ))
        return row
    }

    private fun stepButton(t: String, onClick: () -> Unit): TextView {
        return TextView(context).apply {
            text = t
            ink(20f, Look.text, Fonts.regular)
            gravity = Gravity.CENTER
            background = surface(context, 14, Look.chip)
            pressable(0.92f)
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(px(44), px(38))
        }
    }

    private fun stepper(
        label: String,
        value: TextView,
        onMinus: () -> Unit,
        onPlus: () -> Unit
    ): LinearLayout {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(TextView(context).apply {
            text = label
            ink(15f, Look.text, Fonts.regular, 0.01f)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(stepButton("\u2212", onMinus))
        value.ink(15f, Look.text, Fonts.medium)
        value.gravity = Gravity.CENTER
        value.minWidth = px(48)
        row.addView(value, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        row.addView(stepButton("+", onPlus))
        return row
    }

    private fun styleChip(tv: TextView, selected: Boolean) {
        tv.ink(14f, if (selected) Ink.ACCENT_ON else Look.text, Fonts.medium, 0.01f)
        tv.background = surface(context, 14, if (selected) Ink.ACCENT else Look.chip)
    }

    /** One row of colour dots. The chosen one gets a ring. */
    private fun buildSwatches() {
        swatches.removeAllViews()
        for (c in Look.ACCENTS) {
            val cell = FrameLayout(context)
            if (c == Look.accent) {
                val ring = View(context)
                ring.background = disc(context, 0, Look.text)
                cell.addView(ring, FrameLayout.LayoutParams(px(36), px(36), Gravity.CENTER))
            }
            val dot = View(context)
            dot.background = disc(context, c)
            cell.addView(dot, FrameLayout.LayoutParams(px(26), px(26), Gravity.CENTER))
            cell.setOnClickListener {
                if (Look.accent != c) {
                    Look.accent = c
                    onTheme()
                }
            }
            swatches.addView(cell, LinearLayout.LayoutParams(0, px(40), 1f))
        }
    }

    private fun refresh() {
        colValue.text = settings.columns.toString()
        sizeValue.text = settings.iconDp.toString()
        styleChip(squareBtn, !settings.circle)
        styleChip(circleBtn, settings.circle)
        styleChip(darkBtn, !Look.light)
        styleChip(lightBtn, Look.light)
        buildSwatches()
        val n = settings.hidden.size
        hiddenValue.text = "$n hidden"
        styleChip(showAllBtn, n > 0)
    }

    fun show() {
        refresh()
        alpha = 0f
        visibility = View.VISIBLE
        animate().alpha(1f).setDuration(180).start()
    }

    fun hide() {
        animate().alpha(0f).setDuration(150).withEndAction {
            visibility = View.GONE
        }.start()
    }
}
