package com.widgethub.app

import android.content.Context
import android.content.SharedPreferences

/** Look of a widget. One global default, plus an optional override per widget id. */
data class Style(
    var theme: Int = 0,            // 0 Dark, 1 Light, 2 AMOLED, 3 Accent
    var accent: Int = 0xFF6C8CFF.toInt(),
    var radius: Int = 22,          // corner radius in dp
    var opacity: Int = 100,        // background opacity in percent
    var showTitle: Boolean = true
)

class Pal(val bg: Int, val text: Int, val sub: Int, val bar: Int)

fun palette(s: Style): Pal = when (s.theme) {
    1 -> Pal(0xFFF4F5F7.toInt(), 0xFF16181D.toInt(), 0xFF5B6270.toInt(), s.accent)
    2 -> Pal(0xFF000000.toInt(), 0xFFFFFFFF.toInt(), 0xFFA0A6B2.toInt(), s.accent)
    3 -> Pal(s.accent, 0xFFFFFFFF.toInt(), 0xCCFFFFFF.toInt(), 0xFFFFFFFF.toInt())
    else -> Pal(0xFF16181D.toInt(), 0xFFFFFFFF.toInt(), 0xFFA0A6B2.toInt(), s.accent)
}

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
            showTitle = sp.getBoolean(k + "title", d.showTitle)
        )
    }

    private fun write(ed: SharedPreferences.Editor, k: String, s: Style) {
        ed.putInt(k + "theme", s.theme)
        ed.putInt(k + "accent", s.accent)
        ed.putInt(k + "radius", s.radius)
        ed.putInt(k + "opacity", s.opacity)
        ed.putBoolean(k + "title", s.showTitle)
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

    fun clearOwn(ctx: Context, id: Int) {
        val sp = p(ctx)
        val ed = sp.edit()
        for (k in sp.all.keys) if (k.startsWith("w${id}_")) ed.remove(k)
        ed.apply()
    }

    fun forget(ctx: Context, ids: IntArray) {
        for (id in ids) clearOwn(ctx, id)
    }

    fun clearAllOwn(ctx: Context) {
        val sp = p(ctx)
        val ed = sp.edit()
        for (k in sp.all.keys) if (k.startsWith("w")) ed.remove(k)
        ed.apply()
    }
}
