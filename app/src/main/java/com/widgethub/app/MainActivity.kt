package com.widgethub.app

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Ui.BG)
        content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        content.setPadding(dp(20), dp(40), dp(20), dp(40))
        scroll.addView(content)
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        build()
    }

    private fun build() {
        content.removeAllViews()
        val mgr = AppWidgetManager.getInstance(this)

        content.add(Ui.text(this, "Widget Hub", 30f, Ui.TEXT, true))
        content.add(Ui.text(this, "Widgets for your home screen", 14f, Ui.SUB), 4)

        // ---- Add widgets ----
        content.add(Ui.section(this, "ADD TO HOME SCREEN"), 28)
        for (t in WidgetTypes.all) {
            val card = Ui.card(this)
            card.add(Ui.text(this, "${t.label}  (${t.size})", 17f, Ui.TEXT, true))
            card.add(Ui.text(this, t.desc, 13f, Ui.SUB), 2)
            card.add(Ui.button(this, "Add to home screen") { pin(t) }, 12)
            content.add(card, 10)
        }
        content.add(
            Ui.text(this, "No button? Long-press your home screen, tap Widgets, find Widget Hub.", 12f, Ui.SUB),
            10
        )

        // ---- Placed widgets ----
        content.add(Ui.section(this, "YOUR WIDGETS"), 28)
        var count = 0
        for (t in WidgetTypes.all) {
            for (id in mgr.getAppWidgetIds(ComponentName(this, t.provider))) {
                count++
                val row = Ui.card(this)
                val custom = if (Store.hasOwn(this, id)) "custom style" else "default style"
                row.add(Ui.text(this, "${t.label} widget", 15f, Ui.TEXT, true))
                row.add(Ui.text(this, "$custom - tap to edit", 12f, Ui.SUB), 2)
                row.setOnClickListener {
                    startActivity(
                        Intent(this, ConfigActivity::class.java)
                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                            .putExtra("edit", true)
                    )
                }
                content.add(row, 10)
            }
        }
        if (count == 0) {
            content.add(Ui.text(this, "No widgets on your home screen yet.", 13f, Ui.SUB), 10)
        }

        // ---- Default style ----
        content.add(Ui.section(this, "DEFAULT STYLE"), 28)
        content.add(Ui.text(this, "Used by every widget that has no style of its own.", 12f, Ui.SUB), 4)

        val global = Store.global(this)
        val previewCard = Ui.card(this)
        previewCard.gravity = Gravity.CENTER
        val holder = FrameLayout(this)
        val wide = WidgetTypes.all[1]
        previewCard.addView(holder, LinearLayout.LayoutParams(dp(wide.defW), dp(wide.defH)))
        content.add(previewCard, 10)

        fun preview() {
            holder.removeAllViews()
            try {
                holder.addView(Render.build(this, wide, 0, global, wide.defW, wide.defH).apply(this, holder))
            } catch (e: Exception) {
                // preview is optional
            }
        }
        preview()

        val editorCard = Ui.card(this)
        editorCard.add(StyleEditor.build(this, global) {
            Store.saveGlobal(this, global)
            preview()
            Render.updateAll(this)
        })
        content.add(editorCard, 10)

        // ---- Tools ----
        content.add(Ui.section(this, "TOOLS"), 28)
        content.add(Ui.button(this, "Refresh all widgets", false) {
            Render.updateAll(this)
            Toast.makeText(this, "Refreshed", Toast.LENGTH_SHORT).show()
        }, 10)
        content.add(Ui.button(this, "Reset custom styles", false) {
            Store.clearAllOwn(this)
            Render.updateAll(this)
            build()
        }, 10)

        content.add(Ui.text(this, "Widget Hub 0.1 - layout and framework. Real widgets come next.", 12f, Ui.SUB), 28)
    }

    private fun pin(t: WidgetType) {
        val mgr = AppWidgetManager.getInstance(this)
        if (mgr.isRequestPinAppWidgetSupported) {
            mgr.requestPinAppWidget(ComponentName(this, t.provider), null, null)
        } else {
            Toast.makeText(this, "Long-press home screen > Widgets > Widget Hub", Toast.LENGTH_LONG).show()
        }
    }
}
