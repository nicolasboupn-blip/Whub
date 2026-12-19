package com.widgethub.app

import android.app.Activity
import android.app.DatePickerDialog
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import java.util.Calendar

/** Opens when a widget is added or reconfigured: live preview plus all customization. */
class ConfigActivity : Activity() {
    private var id = AppWidgetManager.INVALID_APPWIDGET_ID
    private lateinit var w: Reg.W
    private lateinit var style: Style
    private lateinit var preview: ImageView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setResult(RESULT_CANCELED)
        id = intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        val info = if (id == AppWidgetManager.INVALID_APPWIDGET_ID) null
        else AppWidgetManager.getInstance(this).getAppWidgetInfo(id)
        val type = info?.let { Reg.byProvider(it.provider.className) }
        if (type == null) {
            finish()
            return
        }
        w = type
        style = Store.load(this, id).copy()
        if (!Store.hasOwn(this, id) && w.defText.isNotEmpty()) style.text = w.defText

        val sv = ScrollView(this)
        sv.setBackgroundColor(Ui.BG)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(18), dp(28), dp(18), dp(28))
        sv.addView(col)

        col.add(Ui.text(this, w.label, 22f, Ui.TEXT, true))

        preview = ImageView(this)
        preview.adjustViewBounds = true
        col.add(preview, 14, dp(w.defW()), LinearLayout.LayoutParams.WRAP_CONTENT)

        if (w.needs and 1 != 0) {
            col.add(Ui.section(this, "TEXT (one item per line)"), 16)
            val et = EditText(this)
            et.setText(style.text)
            et.setTextColor(Ui.TEXT)
            et.minLines = 2
            et.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    style.text = s?.toString() ?: ""
                    refresh()
                }

                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            })
            col.add(et, 4)
        }
        if (w.needs and 2 != 0) {
            col.add(Ui.button(this, "Pick date", false) {
                val c = Calendar.getInstance()
                if (style.date > 0L) c.timeInMillis = style.date
                DatePickerDialog(this, { _, y, m, d ->
                    val x = Calendar.getInstance()
                    x.set(y, m, d, 0, 0, 0)
                    style.date = x.timeInMillis
                    refresh()
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
            }, 16)
        }
        if (w.needs and 4 != 0) {
            col.add(Ui.button(this, "Reset value", false) {
                Store.clearState(this, id)
                refresh()
            }, 10)
        }

        col.add(StyleEditor.build(this, style) { refresh() }, 18)

        col.add(Ui.button(this, "Save") {
            Store.save(this, id, style)
            Render.update(this, id)
            Ticker.schedule(this)
            val r = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            setResult(RESULT_OK, r)
            finish()
        }, 22)

        setContentView(sv)
        refresh()
    }

    private fun refresh() {
        val bmp = Render.draw(this, w, style, Store.getN(this, id), Store.getS(this, id), w.defW(), w.defH())
        preview.setImageBitmap(bmp)
    }
}
