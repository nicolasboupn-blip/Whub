package com.widgethub.app

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.session.PlaybackState
import android.view.KeyEvent

/** What the music widgets do when tapped. 0 prev, 1 play/pause, 2 next, 4 volume up, 5 volume down. */
object MusicCtl {
    fun act(ctx: Context, code: Int) {
        when (code) {
            0, 1, 2 -> transport(ctx, code)
            4 -> volume(ctx, AudioManager.ADJUST_RAISE)
            5 -> volume(ctx, AudioManager.ADJUST_LOWER)
        }
    }

    private fun volume(ctx: Context, dir: Int) {
        try {
            val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, AudioManager.FLAG_SHOW_UI)
        } catch (e: Exception) {
        }
    }

    private fun key(ctx: Context, code: Int) {
        try {
            val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
        } catch (e: Exception) {
        }
    }

    private fun transport(ctx: Context, code: Int) {
        val c = MediaListener.current
        if (c != null) {
            try {
                val t = c.transportControls
                when (code) {
                    0 -> t.skipToPrevious()
                    2 -> t.skipToNext()
                    else -> if (c.playbackState?.state == PlaybackState.STATE_PLAYING) t.pause() else t.play()
                }
                return
            } catch (e: Exception) {
            }
        }
        key(
            ctx, when (code) {
                0 -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
                2 -> KeyEvent.KEYCODE_MEDIA_NEXT
                else -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            }
        )
    }

    /** Intent that opens the app that is playing, or null if we do not know it yet. */
    fun launch(ctx: Context): Intent? {
        val p = Music.pkg
        if (p.isEmpty()) return null
        return try {
            ctx.packageManager.getLaunchIntentForPackage(p)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } catch (e: Exception) {
            null
        }
    }
}
