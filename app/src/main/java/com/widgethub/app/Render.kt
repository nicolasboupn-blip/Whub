package com.widgethub.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.widget.RemoteViews

object Render {
    const val ACTION_REFRESH = "com.widgethub.app.REFRESH"

    /** Rounded, semi-transparent background drawn as a bitmap (works on every Android version). */
    private fun bg(ctx: Context, s: Style, color: Int, wDp: Int, hDp: Int): Bitmap {
        val sc = minOf(ctx.resources.displayMetrics.density, 2f)
        val w = (wDp * sc).toInt().coerceAtLeast(2)
        val h = (hDp * sc).toInt().coerceAtLeast(2)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = color
        paint.alpha = s.opacity * 255 / 100
        val r = s.radius * sc
        Canvas(bmp).drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), r, r, paint)
        return bmp
    }

    fun build(ctx: Context, t: WidgetType, id: Int, s: Style, wDp: Int, hDp: Int): RemoteViews {
        val rv = RemoteViews(ctx.packageName, R.layout.widget_card)
        val c = t.build(ctx, id)
        val pal = palette(s)

        rv.setImageViewBitmap(R.id.w_bg, bg(ctx, s, pal.bg, wDp, hDp))
        rv.setInt(R.id.w_accent, "setBackgroundColor", pal.bar)

        rv.setTextViewText(R.id.w_title, c.title)
        rv.setTextColor(R.id.w_title, pal.text)
        rv.setTextViewTextSize(R.id.w_title, android.util.TypedValue.COMPLEX_UNIT_SP, if (hDp > 200) 18f else 15f)
        rv.setViewVisibility(R.id.w_title, if (s.showTitle) View.VISIBLE else View.GONE)

        rv.setTextViewText(R.id.w_sub, c.sub)
        rv.setTextColor(R.id.w_sub, pal.sub)

        rv.setTextViewText(R.id.w_footer, if (c.footer.isEmpty()) "${wDp}x${hDp} dp" else "${c.footer} - ${wDp}x${hDp} dp")
        rv.setTextColor(R.id.w_footer, pal.sub)
        rv.setTextColor(R.id.w_refresh, pal.sub)

        val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val open = PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            flags
        )
        rv.setOnClickPendingIntent(R.id.w_root, open)

        val refresh = Intent(ctx, t.provider)
            .setAction(ACTION_REFRESH)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        rv.setOnClickPendingIntent(R.id.w_refresh, PendingIntent.getBroadcast(ctx, id, refresh, flags))
        return rv
    }

    /** Re-draw one placed widget with its current size and style. */
    fun update(ctx: Context, id: Int) {
        val mgr = AppWidgetManager.getInstance(ctx)
        val info = mgr.getAppWidgetInfo(id) ?: return
        val t = WidgetTypes.byClass(info.provider.className) ?: return
        val o = mgr.getAppWidgetOptions(id)
        val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0).takeIf { it > 0 } ?: t.defW
        val h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0).takeIf { it > 0 } ?: t.defH
        mgr.updateAppWidget(id, build(ctx, t, id, Store.load(ctx, id), w, h))
    }

    fun updateAll(ctx: Context) {
        val mgr = AppWidgetManager.getInstance(ctx)
        for (t in WidgetTypes.all) {
            for (id in mgr.getAppWidgetIds(ComponentName(ctx, t.provider))) update(ctx, id)
        }
    }
}
