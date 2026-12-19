package com.widgethub.app

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.CheckBox
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

/** Builds the customization controls. Edits the Style in place and calls onChange. */
object StyleEditor {
    private val ACCENTS = intArrayOf(
        0xFFFF4D00.toInt(), 0xFFFFD400.toInt(), 0xFF00E676.toInt(), 0xFF00B8FF.toInt(),
        0xFF7C4DFF.toInt(), 0xFFFF2D87.toInt(), 0xFFFFFFFF.toInt(), 0xFFB6FF00.toInt()
    )
    private val FILLS = intArrayOf(
        0, 0xFF000000.toInt(), 0xFF141414.toInt(), 0xFF2B2B2B.toInt(), 0xFFFFFFFF.toInt(), 0xFFEDEDE8.toInt(),
        0xFFFF4D00.toInt(), 0xFFFFD400.toInt(), 0xFF00E676.toInt(), 0xFF00B8FF.toInt(), 0xFF3D5AFE.toInt(),
        0xFF7C4DFF.toInt(), 0xFFFF2D87.toInt(), 0xFFB71C1C.toInt()
    )
    private val THEMES = listOf("Carbon", "Paper", "Void", "Accent")
    private val FONTS = listOf("Condensed", "Mono", "Heavy", "Serif")
    private val BGS = listOf("Solid", "Outline", "Shadow", "None", "Grid")

    private fun chips(ctx: Context, names: List<String>, sel: Int, pick: (Int) -> Unit): View {
        val row = LinearLayout(ctx)
        row.orientation = LinearLayout.HORIZONTAL
        val views = ArrayList<TextView>()
        fun paint(cur: Int) {
            for (i in views.indices) {
                val on = i == cur
                views[i].background = Ui.round(ctx, if (on) Ui.ACCENT else Ui.CHIP, 10)
                views[i].setTextColor(if (on) Color.WHITE else Ui.SUB)
            }
        }
        for (i in names.indices) {
            val t = Ui.text(ctx, names[i], 13f, Ui.SUB, true)
            t.setPadding(ctx.dp(14), ctx.dp(8), ctx.dp(14), ctx.dp(8))
            t.setOnClickListener {
                paint(i)
                pick(i)
            }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.rightMargin = ctx.dp(6)
            row.addView(t, lp)
            views.add(t)
        }
        paint(sel)
        val sv = HorizontalScrollView(ctx)
        sv.isHorizontalScrollBarEnabled = false
        sv.addView(row)
        return sv
    }

    private fun swatches(ctx: Context, colors: IntArray, sel: Int, pick: (Int) -> Unit): View {
        val row = LinearLayout(ctx)
        row.orientation = LinearLayout.HORIZONTAL
        val views = ArrayList<View>()
        fun paint(cur: Int) {
            for (i in views.indices) {
                val d = GradientDrawable()
                d.shape = GradientDrawable.OVAL
                d.setColor(if (colors[i] == 0) 0xFF444444.toInt() else colors[i])
                d.setStroke(ctx.dp(if (colors[i] == cur) 3 else 1), if (colors[i] == cur) Color.WHITE else 0x55FFFFFF)
                views[i].background = d
            }
        }
        for (i in colors.indices) {
            val v = Ui.text(ctx, if (colors[i] == 0) "A" else "", 12f, Ui.TEXT, true)
            v.gravity = android.view.Gravity.CENTER
            v.setOnClickListener {
                paint(colors[i])
                pick(colors[i])
            }
            val lp = LinearLayout.LayoutParams(ctx.dp(32), ctx.dp(32))
            lp.rightMargin = ctx.dp(8)
            row.addView(v, lp)
            views.add(v)
        }
        paint(sel)
        val sv = HorizontalScrollView(ctx)
        sv.isHorizontalScrollBarEnabled = false
        sv.addView(row)
        return sv
    }

    private fun seek(ctx: Context, label: String, min: Int, max: Int, value: Int, change: (Int) -> Unit): View {
        val box = LinearLayout(ctx)
        box.orientation = LinearLayout.VERTICAL
        val t = Ui.text(ctx, "$label: $value", 13f, Ui.SUB)
        box.addView(t)
        val sb = SeekBar(ctx)
        sb.max = max - min
        sb.progress = (value - min).coerceIn(0, max - min)
        sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                t.text = "$label: ${p + min}"
                if (user) change(p + min)
            }

            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        box.addView(sb)
        return box
    }

    private fun check(ctx: Context, label: String, on: Boolean, change: (Boolean) -> Unit): View {
        val c = CheckBox(ctx)
        c.text = label
        c.setTextColor(Ui.TEXT)
        c.isChecked = on
        c.setOnCheckedChangeListener { _, b -> change(b) }
        return c
    }

    fun build(ctx: Context, s: Style, onChange: () -> Unit): LinearLayout {
        val col = LinearLayout(ctx)
        col.orientation = LinearLayout.VERTICAL
        col.add(Ui.section(ctx, "THEME"), 0)
        col.add(chips(ctx, THEMES, s.theme) { s.theme = it; onChange() }, 6)
        col.add(Ui.section(ctx, "ACCENT"), 14)
        col.add(swatches(ctx, ACCENTS, s.accent) { s.accent = it; onChange() }, 6)
        col.add(Ui.section(ctx, "BACKGROUND COLOR (A = from theme)"), 14)
        col.add(swatches(ctx, FILLS, s.bgColor) { s.bgColor = it; onChange() }, 6)
        col.add(Ui.section(ctx, "TEXT COLOR (A = from theme)"), 14)
        col.add(swatches(ctx, FILLS, s.fgColor) { s.fgColor = it; onChange() }, 6)
        col.add(Ui.section(ctx, "FONT"), 14)
        col.add(chips(ctx, FONTS, s.font) { s.font = it; onChange() }, 6)
        col.add(Ui.section(ctx, "BACKGROUND"), 14)
        col.add(chips(ctx, BGS, s.bgStyle) { s.bgStyle = it; onChange() }, 6)
        col.add(seek(ctx, "Corner radius", 0, 40, s.radius) { s.radius = it; onChange() }, 14)
        col.add(seek(ctx, "Opacity %", 0, 100, s.opacity) { s.opacity = it; onChange() }, 6)
        col.add(check(ctx, "Show labels", s.showTitle) { s.showTitle = it; onChange() }, 6)
        col.add(check(ctx, "24 hour clock", s.h24) { s.h24 = it; onChange() }, 0)
        return col
    }
}
