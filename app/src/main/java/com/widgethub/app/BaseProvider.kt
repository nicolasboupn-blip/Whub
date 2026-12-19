package com.widgethub.app

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle

open class BaseProvider : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        for (id in ids) Render.update(ctx, id)
        Ticker.schedule(ctx)
    }

    override fun onAppWidgetOptionsChanged(ctx: Context, mgr: AppWidgetManager, id: Int, newOptions: Bundle) {
        Render.update(ctx, id)
    }

    override fun onEnabled(ctx: Context) {
        Ticker.schedule(ctx)
    }

    override fun onDisabled(ctx: Context) {
        Ticker.schedule(ctx)
    }

    override fun onDeleted(ctx: Context, ids: IntArray) {
        Store.forget(ctx, ids)
    }
}
