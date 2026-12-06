package com.musa.mathlauncher

import android.app.Activity
import android.app.AlertDialog
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

private const val WG_MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val WG_WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
private const val REQ_BIND = 7001
private const val REQ_CONFIGURE = 7002
private const val WIDGET_HOST_ID = 1024

/** The page to the left of home that holds your widgets */
class WidgetsPage(
    context: Context,
    private val onAdd: () -> Unit
) : ScrollView(context) {

    private val column = LinearLayout(context)

    private fun px(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    init {
        isVerticalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_NEVER
        column.orientation = LinearLayout.VERTICAL
        column.setPadding(px(16), px(8), px(16), px(24))
        addView(column, FrameLayout.LayoutParams(WG_MATCH, WG_WRAP))
        render(emptyList())
    }

    /** items = a widget view plus the height it should have, in pixels */
    fun render(items: List<Pair<View, Int>>) {
        column.removeAllViews()

        val header = LinearLayout(context)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL
        header.addView(TextView(context).apply {
            text = "Widgets"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }, LinearLayout.LayoutParams(0, WG_WRAP, 1f))
        header.addView(TextView(context).apply {
            text = "+ Add widget"
            textSize = 14f
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(px(14), px(8), px(14), px(8))
            background = GradientDrawable().apply {
                cornerRadius = px(18).toFloat()
                setColor(0xFFA78BFA.toInt())
            }
            setOnClickListener { onAdd() }
        })
        column.addView(header, LinearLayout.LayoutParams(WG_MATCH, WG_WRAP))

        if (items.isEmpty()) {
            column.addView(TextView(context).apply {
                text = "No widgets yet. Tap \"+ Add widget\" to put one here."
                textSize = 14f
                setTextColor(0xAAFFFFFF.toInt())
                setPadding(px(4), px(24), px(4), 0)
            })
            return
        }
        for ((view, h) in items) {
            (view.parent as? ViewGroup)?.removeView(view)
            column.addView(view, LinearLayout.LayoutParams(WG_MATCH, h).apply {
                topMargin = px(14)
            })
        }
    }
}

/** Finds installed widgets, asks permission to use them, and keeps them on the Widgets page */
class WidgetController(
    private val activity: Activity,
    private val prefs: SharedPreferences,
    private val page: WidgetsPage
) {
    private val manager = AppWidgetManager.getInstance(activity)
    private val host = AppWidgetHost(activity, WIDGET_HOST_ID)
    private var pendingId = -1

    private fun density(): Float = activity.resources.displayMetrics.density

    private fun say(t: String) {
        Toast.makeText(activity, t, Toast.LENGTH_SHORT).show()
    }

    fun start() {
        try {
            host.startListening()
        } catch (e: Exception) {
            // widgets just will not live-update
        }
    }

    fun stop() {
        try {
            host.stopListening()
        } catch (e: Exception) {
            // already stopped
        }
    }

    private fun savedIds(): List<Int> {
        val s = prefs.getString("widgets", "") ?: ""
        return s.split(",").mapNotNull { it.toIntOrNull() }
    }

    private fun saveIds(ids: List<Int>) {
        prefs.edit().putString("widgets", ids.joinToString(",")).apply()
    }

    fun refresh() {
        val items = ArrayList<Pair<View, Int>>()
        val live = ArrayList<Int>()
        val d = density()
        val wDp = (activity.resources.displayMetrics.widthPixels / d).toInt() - 32
        for (id in savedIds()) {
            val info = manager.getAppWidgetInfo(id) ?: continue
            live.add(id)
            val view = host.createView(activity.applicationContext, id, info)
            val hPx = info.minHeight.coerceAtLeast((70 * d).toInt())
            val hDp = (hPx / d).toInt()
            view.updateAppWidgetSize(Bundle(), wDp, hDp, wDp, hDp)
            view.setOnLongClickListener {
                confirmRemove(id)
                true
            }
            items.add(Pair(view, hPx))
        }
        if (live.size != savedIds().size) saveIds(live)
        page.render(items)
    }

    private fun confirmRemove(id: Int) {
        AlertDialog.Builder(activity)
            .setTitle("Remove this widget?")
            .setPositiveButton("Remove") { _, _ ->
                host.deleteAppWidgetId(id)
                saveIds(savedIds().filter { it != id })
                refresh()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** Shows the list of every widget on the phone */
    fun pick() {
        val pm = activity.packageManager
        val providers = manager.installedProviders.sortedBy { it.loadLabel(pm).lowercase() }
        if (providers.isEmpty()) {
            say("No widgets found on this phone")
            return
        }
        val labels = providers.map { p ->
            val app = try {
                pm.getApplicationLabel(pm.getApplicationInfo(p.provider.packageName, 0)).toString()
            } catch (e: Exception) {
                p.provider.packageName
            }
            "${p.loadLabel(pm)}  ($app)"
        }
        AlertDialog.Builder(activity)
            .setTitle("Add a widget")
            .setItems(labels.toTypedArray()) { _, which ->
                add(providers[which])
            }
            .show()
    }

    @Suppress("DEPRECATION")
    private fun add(info: AppWidgetProviderInfo) {
        val id = host.allocateAppWidgetId()
        pendingId = id
        val bound = try {
            manager.bindAppWidgetIdIfAllowed(id, info.provider)
        } catch (e: Exception) {
            false
        }
        if (bound) {
            configureOrSave(id)
        } else {
            val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
            try {
                activity.startActivityForResult(intent, REQ_BIND)
            } catch (e: Exception) {
                host.deleteAppWidgetId(id)
                pendingId = -1
                say("Can't add that widget")
            }
        }
    }

    private fun configureOrSave(id: Int) {
        val info = manager.getAppWidgetInfo(id)
        if (info != null && info.configure != null) {
            try {
                host.startAppWidgetConfigureActivityForResult(activity, id, 0, REQ_CONFIGURE, null)
                return
            } catch (e: Exception) {
                // no setup screen, just add it
            }
        }
        saveWidget(id)
    }

    private fun saveWidget(id: Int) {
        saveIds(savedIds() + id)
        pendingId = -1
        refresh()
        say("Widget added. Swipe right from home to see it.")
    }

    /** Call this from the activity's onActivityResult */
    fun onResult(requestCode: Int, resultCode: Int) {
        if (requestCode != REQ_BIND && requestCode != REQ_CONFIGURE) return
        val id = pendingId
        if (id < 0) return
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQ_BIND) {
                configureOrSave(id)
            } else {
                saveWidget(id)
            }
        } else {
            host.deleteAppWidgetId(id)
            pendingId = -1
        }
    }
}
