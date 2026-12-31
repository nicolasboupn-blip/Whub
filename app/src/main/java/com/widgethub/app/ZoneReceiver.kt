package com.widgethub.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ZoneReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        when (intent.action) {
            Zones.ACTION_ZONE -> {
                val id = intent.getIntExtra(Zones.EXTRA_ID, -1)
                val code = intent.getIntExtra(Zones.EXTRA_CODE, 0)
                if (id < 0) return
                val info = android.appwidget.AppWidgetManager.getInstance(ctx).getAppWidgetInfo(id) ?: return
                val w = Reg.byProvider(info.provider.className) ?: return
                if (w.cat == "RADIO") {
                    RadioService.act(ctx, code)
                    Render.update(ctx, id)
                    return
                }
                if (w.cat == "MUSIC") {
                    MusicCtl.act(ctx, code)
                    Render.update(ctx, id)
                    return
                }
                val st = Logic.St()
                st.n = Store.getN(ctx, id)
                st.s = Store.getS(ctx, id)
                val s = Store.load(ctx, id)
                Logic.apply(w.key, code, st, if (s.text.isBlank()) w.defText else s.text)
                Store.setState(ctx, id, st.n, st.s)
                Render.update(ctx, id)
            }
            Ticker.ACTION_TICK -> {
                Render.updateLive(ctx)
                Ticker.schedule(ctx)
            }
        }
    }
}
