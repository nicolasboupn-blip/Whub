package com.widgethub.app

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle

open class BaseProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        for (id in ids) Render.update(context, id)
    }

    override fun onAppWidgetOptionsChanged(context: Context, mgr: AppWidgetManager, id: Int, newOptions: Bundle) {
        Render.update(context, id)
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        Store.forget(context, ids)
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Render.ACTION_REFRESH) {
            val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) Render.update(context, id)
        } else {
            super.onReceive(context, intent)
        }
    }
}

class SmallProvider : BaseProvider()
class WideProvider : BaseProvider()
class BigProvider : BaseProvider()
