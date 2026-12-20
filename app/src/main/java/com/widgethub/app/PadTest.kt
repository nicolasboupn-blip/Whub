package com.widgethub.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Controller test page: shows every button and axis of any USB joystick/gamepad,
 * made for the Thrustmaster F-16 Viper TQS. Needs a USB OTG cable on the phone.
 */
class PadTest(private val ctx: Context) {
    val root = ScrollView(ctx)
    private val info: TextView
    private val last: TextView
    private val summary: TextView
    private val axesBox = LinearLayout(ctx)
    private val grid = GridLayout(ctx)
    private val raw = RawUsb(ctx)
    private val tiles = LinkedHashMap<Int, Tile>()
    private val axes = LinkedHashMap<Int, AxisRow>()

    private class Tile(val view: TextView, val name: String) {
        var count = 0
        var down = false
        var scan = 0
    }

    private class AxisRow(val box: LinearLayout, val title: TextView, val bar: AxisBar, val name: String) {
        var lo = 99f
        var hi = -99f
    }

    private class AxisBar(c: Context) : View(c) {
        var min = -1f
        var max = 1f
        var value = 0f
        var lo = 0f
        var hi = 0f
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(c: Canvas) {
            val w = width.toFloat()
            val h = height.toFloat()
            val span = if (max - min == 0f) 1f else max - min
            fun x(v: Float) = ((v - min) / span).coerceIn(0f, 1f) * w
            p.color = Ui.CHIP
            c.drawRoundRect(RectF(0f, 0f, w, h), h / 2, h / 2, p)
            val zero = if (min < 0f) x(0f) else 0f
            val v = x(value)
            p.color = Ui.ACCENT
            c.drawRoundRect(RectF(minOf(zero, v), 0f, maxOf(zero, v).coerceAtLeast(minOf(zero, v) + h / 2), h), h / 2, h / 2, p)
            if (hi >= lo) {
                p.color = 0xFF44D07A.toInt()
                c.drawRect(x(lo) - 1.5f, 0f, x(lo) + 1.5f, h, p)
                c.drawRect(x(hi) - 1.5f, 0f, x(hi) + 1.5f, h, p)
            }
        }
    }

    init {
        root.setBackgroundColor(Ui.BG)
        val col = LinearLayout(ctx)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(ctx.dp(16), ctx.dp(16), ctx.dp(16), ctx.dp(32))
        root.addView(col)

        col.add(Ui.text(ctx, "Controller test", 26f, Ui.TEXT, true))
        info = Ui.text(ctx, "", 13f, Ui.SUB)
        col.add(info, 4)
        summary = Ui.text(ctx, "", 14f, Ui.TEXT, true)
        col.add(summary, 10)
        last = Ui.text(ctx, "Press any button or move any axis.", 13f, Ui.SUB)
        col.add(last, 4)

        val btns = LinearLayout(ctx)
        btns.orientation = LinearLayout.HORIZONTAL
        val b1 = Ui.button(ctx, "Rescan devices", false) { scan() }
        val b2 = Ui.button(ctx, "Reset tests", false) { reset() }
        val lp = { l: Int -> LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = ctx.dp(l) } }
        btns.addView(b1, lp(0))
        btns.addView(b2, lp(8))
        col.add(btns, 10)

        col.add(raw.box, 18)

        col.add(Ui.section(ctx, "AXES (green marks = travel you have tested)"), 18)
        axesBox.orientation = LinearLayout.VERTICAL
        col.add(axesBox, 6)

        col.add(Ui.section(ctx, "BUTTONS AND SWITCHES (grey = untested, green = tested, blue = held now)"), 18)
        grid.columnCount = 4
        col.add(grid, 8)
        scan()
    }

    private fun isPad(s: Int): Boolean =
        (s and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
            (s and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD

    private fun pads(): List<InputDevice> {
        val out = ArrayList<InputDevice>()
        for (id in InputDevice.getDeviceIds()) {
            val d = InputDevice.getDevice(id) ?: continue
            if (isPad(d.sources)) out.add(d)
        }
        return out
    }

    fun scan() {
        val list = pads()
        if (list.isEmpty()) {
            info.text = "No controller found. Plug the TQS into the phone with a USB-C OTG cable, then press Rescan or wiggle something."
        } else {
            info.text = "Found: " + list.joinToString(", ") { it.name }
        }
        val codes = ArrayList<Int>()
        for (c in 96..110) codes.add(c)
        for (c in 188..203) codes.add(c)
        for (c in 19..23) codes.add(c)
        for (d in list) {
            val has = d.hasKeys(*codes.toIntArray())
            for (i in codes.indices) if (has[i]) tile(codes[i], 0)
            for (r in d.motionRanges) if (isPad(r.source)) axis(r.axis, r.min, r.max)
        }
        update()
    }

    private fun tile(key: Int, scanCode: Int): Tile {
        var t = tiles[key]
        if (t == null) {
            val name = if (key >= 100000) "SC" + (key - 100000)
            else KeyEvent.keyCodeToString(key).removePrefix("KEYCODE_").removePrefix("BUTTON_")
            val tv = TextView(ctx)
            tv.gravity = Gravity.CENTER
            tv.textSize = 12f
            tv.setTextColor(Ui.TEXT)
            val lp = GridLayout.LayoutParams()
            lp.width = ctx.dp(76)
            lp.height = ctx.dp(52)
            lp.setMargins(ctx.dp(3), ctx.dp(3), ctx.dp(3), ctx.dp(3))
            grid.addView(tv, lp)
            t = Tile(tv, name)
            tiles[key] = t
            paint(t)
        }
        if (scanCode != 0) t.scan = scanCode
        return t
    }

    private fun paint(t: Tile) {
        val bg = if (t.down) Ui.ACCENT else if (t.count > 0) 0xFF1F6B45.toInt() else Ui.CHIP
        t.view.background = Ui.round(ctx, bg, 10)
        t.view.text = t.name + (if (t.count > 0) "\nx" + t.count else "") + (if (t.scan != 0) "\nsc " + t.scan else "")
    }

    private fun axis(a: Int, min: Float, max: Float): AxisRow {
        var r = axes[a]
        if (r == null) {
            val name = MotionEvent.axisToString(a).removePrefix("AXIS_")
            val box = LinearLayout(ctx)
            box.orientation = LinearLayout.VERTICAL
            val title = Ui.text(ctx, name, 13f, Ui.TEXT, true)
            val bar = AxisBar(ctx)
            bar.min = min
            bar.max = max
            box.addView(title)
            box.add(bar, 4, ViewGroup.LayoutParams.MATCH_PARENT, ctx.dp(14))
            axesBox.add(box, 10)
            r = AxisRow(box, title, bar, name)
            axes[a] = r
            title.text = name + "  0.00"
        }
        return r
    }

    private fun update() {
        val seen = tiles.values.count { it.count > 0 }
        summary.text = "Buttons tested: $seen / ${tiles.size}    Axes: ${axes.size}"
    }

    fun reset() {
        for (t in tiles.values) { t.count = 0; t.down = false; paint(t) }
        for (r in axes.values) { r.lo = 99f; r.hi = -99f; r.bar.lo = 0f; r.bar.hi = -1f; r.bar.invalidate() }
        last.text = "Reset. Press every button and sweep every axis."
        update()
    }

    /** Returns true if the event was a controller event and has been used. */
    fun onKey(e: KeyEvent): Boolean {
        val code = e.keyCode
        val padLike = isPad(e.source) || code in 96..110 || code in 188..203
        if (!padLike) return false
        val key = if (code != KeyEvent.KEYCODE_UNKNOWN) code else 100000 + e.scanCode
        val t = tile(key, e.scanCode)
        if (e.action == KeyEvent.ACTION_DOWN) {
            if (e.repeatCount == 0) t.count++
            t.down = true
        } else if (e.action == KeyEvent.ACTION_UP) {
            t.down = false
        }
        paint(t)
        last.text = "Last: " + t.name + (if (t.down) " pressed" else " released") + "  (keycode $code, scan ${e.scanCode})  from " + (e.device?.name ?: "?")
        update()
        return true
    }

    fun onMotion(e: MotionEvent): Boolean {
        if (!isPad(e.source)) return false
        val d = e.device ?: return false
        for (r in d.motionRanges) {
            if (!isPad(r.source)) continue
            val v = e.getAxisValue(r.axis)
            val row = axis(r.axis, r.min, r.max)
            if (v < row.lo) row.lo = v
            if (v > row.hi) row.hi = v
            row.bar.value = v
            row.bar.lo = row.lo
            row.bar.hi = row.hi
            row.bar.invalidate()
            row.title.text = row.name + "   " + String.format("%.2f", v) + "     tested " + String.format("%.2f", row.lo) + " to " + String.format("%.2f", row.hi)
        }
        return true
    }
}
