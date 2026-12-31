package com.widgethub.app

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.widget.TextView
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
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
    private lateinit var pad: PadTest
    private var tab = 0
    private val tabViews = ArrayList<android.widget.TextView>()
    private lateinit var musicStatus: TextView
    private lateinit var radioStatus: TextView
    private val radioH = android.os.Handler(android.os.Looper.getMainLooper())
    private val radioPoll = object : Runnable {
        override fun run() {
            if (::radioStatus.isInitialized) radioStatus.text = "Status: " + Radio.status + (if (Radio.err.isNotEmpty() && Radio.status != "LIVE") "\n" + Radio.err else "")
            radioH.postDelayed(this, 1000)
        }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        style = Store.global(this)

        val sv = ScrollView(this)
        sv.setBackgroundColor(Ui.BG)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(16), dp(12), dp(16), dp(32))
        sv.addView(col)

        col.add(Ui.text(this, "Widget Hub", 28f, Ui.TEXT, true))
        col.add(Ui.text(this, "${Reg.ALL.size} widgets. Pick one, tap Add, then long-press it on the home screen to restyle.", 13f, Ui.SUB), 4)

        col.add(Ui.button(this, "Check for updates  (build ${Updater.current(this)})", false) {
            Updater.check(this, true)
        }, 12)

        // music access (needed for title and cover art; the buttons work without it)
        val music = Ui.card(this)
        music.addView(Ui.section(this, "MUSIC WIDGETS"))
        musicStatus = Ui.text(this, "", 13f, Ui.TEXT)
        music.add(musicStatus, 6)
        music.add(Ui.text(this, "Play, pause, skip and volume always work. For the song title and cover art, give Widget Hub notification access. If the switch is greyed out: phone Settings, Apps, Widget Hub, three dots, Allow restricted settings.", 12f, Ui.SUB), 6)
        music.add(Ui.button(this, "Open music access settings", false) {
            try { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } catch (e: Exception) {}
        }, 10)
        col.add(music, 12)

        // UVB-76 radio widgets
        val radio = Ui.card(this)
        radio.addView(Ui.section(this, "RADIO WIDGETS (UVB-76)"))
        radioStatus = Ui.text(this, "", 12f, Ui.TEXT)
        radio.add(radioStatus, 6)
        val urlBox = android.widget.EditText(this)
        urlBox.setText(getSharedPreferences("radio", MODE_PRIVATE).getString("url", RadioService.URL))
        urlBox.setTextColor(Ui.TEXT)
        urlBox.textSize = 12f
        urlBox.isSingleLine = true
        urlBox.background = Ui.round(this, 0xFF222222.toInt(), 8)
        urlBox.setPadding(dp(10), dp(8), dp(10), dp(8))
        radio.add(urlBox, 8)
        radio.add(Ui.text(this, "Stream URL (any live Icecast/MP3/OGG stream of 4625 kHz works). Tap Save, then start it.", 11f, Ui.SUB), 4)
        radio.add(Ui.button(this, "Save URL and restart", false) {
            getSharedPreferences("radio", MODE_PRIVATE).edit().putString("url", urlBox.text.toString().trim()).apply()
            if (Radio.on) RadioService.stop(this)
            radioH.postDelayed({ RadioService.start(this) }, 600)
        }, 8)
        radio.add(Ui.button(this, "Start / stop radio", false) { RadioService.act(this, 8) }, 8)
        col.add(radio, 12)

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

        pad = PadTest(this)
        val frame = FrameLayout(this)
        frame.addView(sv)
        frame.addView(pad.root)
        pad.root.visibility = View.GONE
        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.setBackgroundColor(Ui.BG)
        bar.setPadding(dp(16), dp(30), dp(16), dp(6))
        val names = arrayOf("WIDGETS", "CONTROLLER TEST")
        for (i in names.indices) {
            val t = Ui.text(this, names[i], 13f, Ui.SUB, true)
            t.setPadding(dp(14), dp(8), dp(14), dp(8))
            t.setOnClickListener {
                tab = i
                sv.visibility = if (i == 0) View.VISIBLE else View.GONE
                pad.root.visibility = if (i == 1) View.VISIBLE else View.GONE
                if (i == 1) pad.scan()
                paintTabs()
            }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.rightMargin = dp(6)
            bar.addView(t, lp)
            tabViews.add(t)
        }
        val rootCol = LinearLayout(this)
        rootCol.orientation = LinearLayout.VERTICAL
        rootCol.setBackgroundColor(Ui.BG)
        rootCol.addView(bar)
        rootCol.addView(frame, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(rootCol)
        paintTabs()
        Updater.check(this, false)
        paintChips()
        fill()
    }

    private fun musicOn(): Boolean {
        val s = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
        return s.contains(packageName)
    }

    override fun onPause() {
        radioH.removeCallbacks(radioPoll)
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        radioH.removeCallbacks(radioPoll)
        radioH.post(radioPoll)
        if (::musicStatus.isInitialized) {
            val on = musicOn()
            musicStatus.text = if (on) "Music access: ON" else "Music access: OFF (buttons work, titles and covers need it)"
            if (on) {
                try { NotificationListenerService.requestRebind(ComponentName(this, MediaListener::class.java)) } catch (e: Exception) {}
            }
        }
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

    private fun paintTabs() {
        for (i in tabViews.indices) {
            val on = i == tab
            tabViews[i].background = Ui.round(this, if (on) Ui.ACCENT else Ui.CHIP, 10)
            tabViews[i].setTextColor(if (on) 0xFFFFFFFF.toInt() else Ui.SUB)
        }
    }

    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (::pad.isInitialized && tab == 1 && pad.onKey(e)) return true
        return super.dispatchKeyEvent(e)
    }

    override fun dispatchGenericMotionEvent(e: MotionEvent): Boolean {
        if (::pad.isInitialized && tab == 1 && pad.onMotion(e)) return true
        return super.dispatchGenericMotionEvent(e)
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
