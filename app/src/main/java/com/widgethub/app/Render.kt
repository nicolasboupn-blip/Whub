package com.widgethub.app

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.RemoteViews
import java.util.Calendar

object Render {
    private fun scaleFor(ctx: Context, wDp: Int, hDp: Int): Float {
        var sc = minOf(ctx.resources.displayMetrics.density, 2f)
        while (wDp * sc * hDp * sc * 4f > 1_400_000f && sc > 0.5f) sc *= 0.9f
        return sc
    }

    /** Demo state so previews in the gallery look alive. */
    fun demo(key: String): Pair<Int, String> =
        Pair(Demo.n(key), Demo.s(key, System.currentTimeMillis()))

    fun draw(ctx: Context, w: Reg.W, s: Style, n: Int, sd: String, wDp: Int, hDp: Int): Bitmap {
        val sc = scaleFor(ctx, wDp, hDp)
        val pw = (wDp * sc).toInt().coerceAtLeast(2)
        val ph = (hDp * sc).toInt().coerceAtLeast(2)
        val k = Cfg()
        k.ctx = ctx
        k.now = Calendar.getInstance()
        k.u = sc
        k.theme = s.theme
        k.accent = s.accent
        k.radius = s.radius
        k.opacity = s.opacity
        k.font = s.font
        k.bgStyle = s.bgStyle
        k.labels = s.showTitle
        k.h24 = s.h24
        k.text = if (s.text.isBlank()) w.defText else s.text
        k.date = if (s.date > 0L) s.date else System.currentTimeMillis() + 30L * 86400000L
        k.n = n
        k.sdata = sd
        k.resolve()
        if (s.bgColor != 0) k.bg = s.bgColor
        if (s.fgColor != 0) {
            k.fg = s.fgColor
            k.dim = (s.fgColor and 0x00FFFFFF) or 0x99000000.toInt()
        }
        if (w.cat == "MUSIC" && !Music.demo) MusicStore.ensure(ctx)
        val bmp = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
        Faces.render(Canvas(bmp), w.key, pw.toFloat(), ph.toFloat(), k)
        return bmp
    }

    fun preview(ctx: Context, w: Reg.W, s: Style): Bitmap {
        val d = demo(w.key)
        Music.demo = true
        Radio.demo = true
        try {
            return draw(ctx, w, s, d.first, d.second, w.defW(), w.defH())
        } finally {
            Music.demo = false
            Radio.demo = false
        }
    }

    fun build(ctx: Context, w: Reg.W, id: Int, wDp: Int, hDp: Int): RemoteViews {
        val rv = RemoteViews(ctx.packageName, R.layout.widget_card)
        val s = Store.load(ctx, id)
        rv.setImageViewBitmap(R.id.w_bg, draw(ctx, w, s, Store.getN(ctx, id), Store.getS(ctx, id), wDp, hDp))
        Zones.wire(ctx, rv, w, id)
        return rv
    }

    /** Re-draw one placed widget with its current size and style. */
    fun update(ctx: Context, id: Int) {
        val mgr = AppWidgetManager.getInstance(ctx)
        val info = mgr.getAppWidgetInfo(id) ?: return
        val w = Reg.byProvider(info.provider.className) ?: return
        val o = mgr.getAppWidgetOptions(id)
        val wd = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0).let { if (it > 0) it else w.defW() }
        val hd = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0).let { if (it > 0) it else w.defH() }
        try {
            mgr.updateAppWidget(id, build(ctx, w, id, wd, hd))
        } catch (e: Exception) {
            // never crash the launcher because of one widget
        }
    }

    private fun idsOf(ctx: Context, w: Reg.W): IntArray {
        return try {
            AppWidgetManager.getInstance(ctx).getAppWidgetIds(ComponentName(ctx.packageName, w.provider()))
        } catch (e: Exception) {
            IntArray(0)
        }
    }

    fun updateAll(ctx: Context) {
        for (w in Reg.ALL) for (id in idsOf(ctx, w)) update(ctx, id)
    }

    fun updateRadio(ctx: Context) {
        for (w in Reg.ALL) if (w.cat == "RADIO") for (id in idsOf(ctx, w)) update(ctx, id)
    }

    fun updateMusic(ctx: Context) {
        for (w in Reg.ALL) if (w.cat == "MUSIC") for (id in idsOf(ctx, w)) update(ctx, id)
    }

    fun updateLive(ctx: Context) {
        for (w in Reg.ALL) if (w.live == 1) for (id in idsOf(ctx, w)) update(ctx, id)
    }

    fun hasLive(ctx: Context): Boolean {
        for (w in Reg.ALL) if (w.live == 1 && idsOf(ctx, w).isNotEmpty()) return true
        return false
    }
}
