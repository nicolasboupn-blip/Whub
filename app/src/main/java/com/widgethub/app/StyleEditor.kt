package com.widgethub.app

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

/** Reusable style controls: theme, accent colour, corner radius, opacity, title on/off. */
object StyleEditor {
    private val accents = intArrayOf(
        0xFF6C8CFF.toInt(), 0xFF35C98B.toInt(), 0xFFFF6B6B.toInt(), 0xFFFFB84D.toInt(),
        0xFFB46CFF.toInt(), 0xFF3DD6E8.toInt(), 0xFFFF7AC6.toInt()
    )
    private val themes = listOf("Dark", "Light", "AMOLED", "Accent")

    fun build(ctx: Context, s: Style, onChange: () -> Unit): LinearLayout {
        val root = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }

        // Theme chips
        root.add(Ui.section(ctx, "THEME"))
        val chipRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        val chips = ArrayList<TextView>()
        fun paintChips() {
            chips.forEachIndexed { i, c ->
                val on = i == s.theme
                c.setTextColor(if (on) Color.WHITE else Ui.SUB)
                c.background = Ui.round(ctx, if (on) Ui.ACCENT else Ui.CHIP, 10)
            }
        }
        themes.forEachIndexed { i, name ->
            val c = Ui.text(ctx, name, 13f, Ui.SUB, true).apply {
                gravity = Gravity.CENTER
                setPadding(ctx.dp(6), ctx.dp(10), ctx.dp(6), ctx.dp(10))
                setOnClickListener {
                    s.theme = i
                    paintChips()
                    onChange()
                }
            }
            chips.add(c)
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            lp.marginEnd = ctx.dp(6)
            chipRow.addView(c, lp)
        }
        paintChips()
        root.add(chipRow, 8)

        // Accent swatches
        root.add(Ui.section(ctx, "ACCENT"), 16)
        val swRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        val swatches = ArrayList<View>()
        fun paintSwatches() {
            swatches.forEachIndexed { i, v ->
                v.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(accents[i])
                    if (accents[i] == s.accent) setStroke(ctx.dp(3), Color.WHITE)
                }
            }
        }
        accents.forEachIndexed { i, col ->
            val v = FrameLayout(ctx)
            v.setOnClickListener {
                s.accent = col
                paintSwatches()
                onChange()
            }
            swatches.add(v)
            val lp = LinearLayout.LayoutParams(ctx.dp(34), ctx.dp(34))
            lp.marginEnd = ctx.dp(10)
            swRow.addView(v, lp)
        }
        paintSwatches()
        root.add(swRow, 8)

        // Sliders
        slider(ctx, root, "Corner radius", 0, 40, s.radius, " dp") {
            s.radius = it
            onChange()
        }
        slider(ctx, root, "Background opacity", 10, 100, s.opacity, "%") {
            s.opacity = it
            onChange()
        }

        // Title switch
        val sw = Switch(ctx)
        sw.text = "Show title"
        sw.isChecked = s.showTitle
        sw.setTextColor(Ui.TEXT)
        sw.setOnCheckedChangeListener { _, checked ->
            s.showTitle = checked
            onChange()
        }
        root.add(sw, 16)
        return root
    }

    private fun slider(
        ctx: Context, root: LinearLayout, label: String,
        min: Int, max: Int, start: Int, unit: String, onSet: (Int) -> Unit
    ) {
        val head = Ui.text(ctx, "$label: $start$unit", 13f, Ui.SUB, true)
        root.add(head, 16)
        val sb = SeekBar(ctx)
        sb.max = max - min
        sb.progress = start - min
        sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, p: Int, fromUser: Boolean) {
                val v = p + min
                head.text = "$label: $v$unit"
                if (fromUser) onSet(v)
            }

            override fun onStartTrackingTouch(bar: SeekBar?) {}
            override fun onStopTrackingTouch(bar: SeekBar?) {}
        })
        root.add(sb, 4)
    }
}
