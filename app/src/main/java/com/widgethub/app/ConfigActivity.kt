package com.widgethub.app

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

/**
 * Opens when you add a widget (Android calls it automatically), and when you tap
 * a widget in "Your widgets" in the app (extra "edit" = true).
 */
class ConfigActivity : Activity() {

    private var id = AppWidgetManager.INVALID_APPWIDGET_ID
    private var editing = false
    private lateinit var holder: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        id = intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        editing = intent?.getBooleanExtra("edit", false) ?: false
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))

        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(id)
        val t = if (info != null) WidgetTypes.byClass(info.provider.className) else null
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID || t == null) {
            finish()
            return
        }

        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG

        val style = Store.load(this, id)

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Ui.BG)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(20), dp(40), dp(20), dp(32))
        scroll.addView(root)
        setContentView(scroll)

        root.add(Ui.text(this, "${t.label} widget", 24f, Ui.TEXT, true))
        root.add(Ui.text(this, if (editing) "Change how this widget looks" else "Pick a look, then add it", 14f, Ui.SUB), 4)

        holder = FrameLayout(this)
        val card = Ui.card(this)
        card.gravity = android.view.Gravity.CENTER
        card.addView(holder, LinearLayout.LayoutParams(dp(t.defW), dp(t.defH)))
        root.add(card, 20)

        fun preview() {
            holder.removeAllViews()
            try {
                val rv = Render.build(this, t, id, style, t.defW, t.defH)
                holder.addView(rv.apply(this, holder))
            } catch (e: Exception) {
                // preview is optional, never crash the screen for it
            }
        }
        preview()

        root.add(StyleEditor.build(this, style) { preview() }, 24)

        root.add(Ui.button(this, if (editing) "Save" else "Add widget") {
            Store.save(this, id, style)
            Render.update(this, id)
            if (!editing) setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
            finish()
        }, 28)

        if (editing) {
            root.add(Ui.button(this, "Use default style", false) {
                Store.clearOwn(this, id)
                Render.update(this, id)
                finish()
            }, 10)
        }
        root.add(Ui.button(this, "Cancel", false) { finish() }, 10)
    }
}
