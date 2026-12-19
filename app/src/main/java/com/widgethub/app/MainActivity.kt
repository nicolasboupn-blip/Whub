package com.widgethub.app

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast

class MainActivity : Activity() {
    private var cat = 0
    private lateinit var gallery: LinearLayout
    private lateinit var mine: LinearLayout
    private lateinit var style: Style
    private var chipViews = ArrayList<android.widget.TextView>()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        style = Store.global(this)

        val sv = ScrollView(this)
        sv.setBackgroundColor(Ui.BG)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(16), dp(32), dp(16), dp(32))
        sv.addView(col)

        col.add(Ui.text(this, "Widget Hub", 28f, Ui.TEXT, true))
        col.add(Ui.text(this, "${Reg.ALL.size} widgets. Pick one, tap Add, then long-press it on the home screen to restyle.", 13f, Ui.SUB), 4)

        col.add(Ui.button(this, "Check for updates  (build ${Updater.current(this)})", false) {
            Updater.check(this, true)
        }, 12)

        // default style (used by new widgets)
        val defaults = Ui.card(this)
        defaults.visibility = View.GONE
        defaults.addView(Ui.section(this, "DEFAULT LOOK FOR NEW WIDGETS"))
        defaults.addView(StyleEditor.build(this, style) {
            Store.saveGlobal(this, style)
            fill()
        })
        col.add(Ui.button(this, "Default look", false) {
            defaults.visibility = if (defaults.visibility == View.GONE) View.VISIBLE else View.GONE
        }, 14)
        col.add(defaults, 10)

        // category chips
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        for (i in Reg.CATS.indices) {
            val t = Ui.text(this, Reg.CATS[i], 13f, Ui.SUB, true)
            t.setPadding(dp(14), dp(8), dp(14), dp(8))
            t.setOnClickListener {
                cat = i
                paintChips()
                fill()
            }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.rightMargin = dp(6)
            row.addView(t, lp)
            chipViews.add(t)
        }
        val hs = HorizontalScrollView(this)
        hs.isHorizontalScrollBarEnabled = false
        hs.addView(row)
        col.add(hs, 14)

        col.add(Ui.section(this, "YOUR WIDGETS (tap to edit)"), 18)
        mine = LinearLayout(this)
        mine.orientation = LinearLayout.VERTICAL
        col.add(mine, 6)

        gallery = LinearLayout(this)
        gallery.orientation = LinearLayout.VERTICAL
        col.add(gallery, 10)

        setContentView(sv)
        Updater.check(this, false)
        paintChips()
        fill()
    }

    override fun onResume() {
        super.onResume()
        if (::mine.isInitialized) fillMine()
    }

    private fun fillMine() {
        mine.removeAllViews()
        val mgr = AppWidgetManager.getInstance(this)
        var count = 0
        for (w in Reg.ALL) {
            val ids = try { mgr.getAppWidgetIds(ComponentName(packageName, w.provider())) } catch (e: Exception) { IntArray(0) }
            for (id in ids) {
                count++
                mine.add(Ui.button(this, w.label + "  #" + id, false) {
                    startActivity(
                        android.content.Intent(this, ConfigActivity::class.java)
                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                    )
                }, 6)
            }
        }
        if (count == 0) mine.add(Ui.text(this, "None placed yet.", 13f, Ui.SUB), 0)
    }

    private fun paintChips() {
        for (i in chipViews.indices) {
            val on = i == cat
            chipViews[i].background = Ui.round(this, if (on) Ui.ACCENT else Ui.CHIP, 10)
            chipViews[i].setTextColor(if (on) 0xFFFFFFFF.toInt() else Ui.SUB)
        }
    }

    private fun fill() {
        gallery.removeAllViews()
        for (w in Reg.inCat(Reg.CATS[cat])) {
            val card = Ui.card(this)
            card.addView(Ui.text(this, w.label, 15f, Ui.TEXT, true))
            val iv = ImageView(this)
            iv.adjustViewBounds = true
            try {
                iv.setImageBitmap(Render.preview(this, w, style))
            } catch (e: Exception) {
            }
            val lp = LinearLayout.LayoutParams(dp(w.defW()), LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.topMargin = dp(10)
            card.addView(iv, lp)
            card.add(Ui.button(this, "Add to home screen") { pin(w) }, 10)
            gallery.add(card, 10)
        }
    }

    private fun pin(w: Reg.W) {
        val mgr = AppWidgetManager.getInstance(this)
        if (mgr.isRequestPinAppWidgetSupported) {
            mgr.requestPinAppWidget(ComponentName(packageName, w.provider()), null, null)
        } else {
            Toast.makeText(this, "Long-press the home screen, Widgets, Widget Hub", Toast.LENGTH_LONG).show()
        }
    }
}
