package com.widgethub.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/** One alarm per minute, only while at least one live widget (clock etc.) is placed. */
object Ticker {
    const val ACTION_TICK = "com.widgethub.app.TICK"

    private fun pi(ctx: Context): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, 7,
            Intent(ctx, ZoneReceiver::class.java).setAction(ACTION_TICK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (!Render.hasLive(ctx)) {
            am.cancel(pi(ctx))
            return
        }
        val now = System.currentTimeMillis()
        val next = (now / 60000L + 1L) * 60000L + 200L
        am.setAndAllowWhileIdle(AlarmManager.RTC, next, pi(ctx))
    }
}
