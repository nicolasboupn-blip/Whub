package com.widgethub.app

import android.content.Context
import android.content.SharedPreferences

/** Look of a widget. One global default, plus an optional override per widget id. */
data class Style(
    var theme: Int = 0,            // 0 Carbon, 1 Paper, 2 Void, 3 Accent
    var accent: Int = 0xFFFF4D00.toInt(),
    var radius: Int = 10,
    var opacity: Int = 100,
    var showTitle: Boolean = true,
    var font: Int = 0,
    var bgStyle: Int = 0,          // 0 solid, 1 outline, 2 hard shadow, 3 none, 4 grid
    var h24: Boolean = true,
    var text: String = "",
    var date: Long = 0L,
    var bgColor: Int = 0,          // 0 = from theme
    var fgColor: Int = 0           // 0 = from theme
)

object Store {
    private fun p(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences("hub", Context.MODE_PRIVATE)

    private fun read(sp: SharedPreferences, k: String): Style {
        val d = Style()
        return Style(
            theme = sp.getInt(k + "theme", d.theme),
            accent = sp.getInt(k + "accent", d.accent),
            radius = sp.getInt(k + "radius", d.radius),
            opacity = sp.getInt(k + "opacity", d.opacity),
            showTitle = sp.getBoolean(k + "title", d.showTitle),
            font = sp.getInt(k + "font", d.font),
            bgStyle = sp.getInt(k + "bg", d.bgStyle),
            h24 = sp.getBoolean(k + "h24", d.h24),
            text = sp.getString(k + "text", "") ?: "",
            date = sp.getLong(k + "date", 0L),
            bgColor = sp.getInt(k + "bgc", 0),
            fgColor = sp.getInt(k + "fgc", 0)
        )
    }

    private fun write(ed: SharedPreferences.Editor, k: String, s: Style) {
        ed.putInt(k + "theme", s.theme)
        ed.putInt(k + "accent", s.accent)
        ed.putInt(k + "radius", s.radius)
        ed.putInt(k + "opacity", s.opacity)
        ed.putBoolean(k + "title", s.showTitle)
        ed.putInt(k + "font", s.font)
        ed.putInt(k + "bg", s.bgStyle)
        ed.putBoolean(k + "h24", s.h24)
        ed.putString(k + "text", s.text)
        ed.putLong(k + "date", s.date)
        ed.putInt(k + "bgc", s.bgColor)
        ed.putInt(k + "fgc", s.fgColor)
    }

    fun global(ctx: Context): Style = read(p(ctx), "g_")

    fun saveGlobal(ctx: Context, s: Style) {
        val ed = p(ctx).edit()
        write(ed, "g_", s)
        ed.apply()
    }

    fun hasOwn(ctx: Context, id: Int): Boolean = p(ctx).contains("w${id}_theme")

    /** Style of one widget: its own override, or the global default. */
    fun load(ctx: Context, id: Int): Style =
        if (hasOwn(ctx, id)) read(p(ctx), "w${id}_") else global(ctx)

    fun save(ctx: Context, id: Int, s: Style) {
        val ed = p(ctx).edit()
        write(ed, "w${id}_", s)
        ed.apply()
    }

    // per-widget state (counters, habit days, dice result, ...)
    fun getN(ctx: Context, id: Int): Int = p(ctx).getInt("s${id}_n", 0)
    fun getS(ctx: Context, id: Int): String = p(ctx).getString("s${id}_s", "") ?: ""

    fun setState(ctx: Context, id: Int, n: Int, s: String) {
        p(ctx).edit().putInt("s${id}_n", n).putString("s${id}_s", s).apply()
    }

    fun clearState(ctx: Context, id: Int) {
        p(ctx).edit().remove("s${id}_n").remove("s${id}_s").apply()
    }

    fun forget(ctx: Context, ids: IntArray) {
        val ed = p(ctx).edit()
        for (id in ids) {
            for (k in p(ctx).all.keys) {
                if (k.startsWith("w${id}_") || k.startsWith("s${id}_")) ed.remove(k)
            }
        }
        ed.apply()
    }
}
