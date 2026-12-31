package com.widgethub.app

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/** Wires the 8 invisible tap zones (4 columns x 2 rows) on top of a widget bitmap. */
object Zones {
    const val ACTION_ZONE = "com.widgethub.app.ZONE"
    const val EXTRA_ID = "wid"
    const val EXTRA_CODE = "code"

    private val Z = intArrayOf(
        R.id.w_z0, R.id.w_z1, R.id.w_z2, R.id.w_z3,
        R.id.w_z4, R.id.w_z5, R.id.w_z6, R.id.w_z7
    )

    private const val FLAGS = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

    private fun act(ctx: Context, i: Intent?, req: Int): PendingIntent {
        val intent = i ?: Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(ctx, req, intent, FLAGS)
    }

    private fun zone(ctx: Context, id: Int, code: Int, req: Int): PendingIntent {
        val i = Intent(ctx, ZoneReceiver::class.java)
            .setAction(ACTION_ZONE)
            .putExtra(EXTRA_ID, id)
            .putExtra(EXTRA_CODE, code)
        return PendingIntent.getBroadcast(ctx, req, i, FLAGS)
    }

    fun wire(ctx: Context, rv: RemoteViews, w: Reg.W, id: Int) {
        val base = id * 16
        when (w.zmode) {
            1 -> for (z in 0..7) rv.setOnClickPendingIntent(Z[z], zone(ctx, id, if (z % 4 < 2) 0 else 1, base + z))
            2 -> for (z in 0..7) rv.setOnClickPendingIntent(Z[z], act(ctx, Quick.intent(w.key, z), base + z))
            3 -> for (z in 0..7) rv.setOnClickPendingIntent(Z[z], act(ctx, Quick.intent(w.key, z % 4), base + z))
            4 -> rv.setOnClickPendingIntent(R.id.w_root, act(ctx, Quick.intent(w.key, 0), base + 8))
            5 -> rv.setOnClickPendingIntent(R.id.w_root, zone(ctx, id, 0, base + 8))
            6 -> { // music: top row opens the player, bottom row is prev / play / play / next
                val launchIntent = MusicCtl.launch(ctx)
                for (z in 0..3) rv.setOnClickPendingIntent(Z[z], act(ctx, launchIntent, base + z))
                val codes = intArrayOf(0, 1, 1, 2)
                for (z in 4..7) rv.setOnClickPendingIntent(Z[z], zone(ctx, id, codes[z - 4], base + z))
            }
            7 -> { // music: full height columns prev / play / play / next
                val codes = intArrayOf(0, 1, 1, 2)
                for (z in 0..7) rv.setOnClickPendingIntent(Z[z], zone(ctx, id, codes[z % 4], base + z))
            }
            8 -> rv.setOnClickPendingIntent(R.id.w_root, zone(ctx, id, 1, base + 8))
            9 -> for (z in 0..7) rv.setOnClickPendingIntent(Z[z], zone(ctx, id, if (z % 4 < 2) 5 else 4, base + z))
            11 -> rv.setOnClickPendingIntent(R.id.w_root, zone(ctx, id, 2, base + 8))
            12 -> rv.setOnClickPendingIntent(R.id.w_root, zone(ctx, id, 0, base + 8))
            13 -> for (z in 0..7) rv.setOnClickPendingIntent(Z[z], zone(ctx, id, if (z % 4 < 2) 7 else 8, base + z))
            14 -> rv.setOnClickPendingIntent(R.id.w_root, zone(ctx, id, 7, base + 8))
            15 -> rv.setOnClickPendingIntent(R.id.w_root, zone(ctx, id, 8, base + 8))
            else -> rv.setOnClickPendingIntent(R.id.w_root, act(ctx, null, base + 8))
        }
    }
}
