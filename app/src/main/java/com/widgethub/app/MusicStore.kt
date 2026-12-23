package com.widgethub.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import android.os.SystemClock
import java.io.File
import java.io.FileOutputStream

/** Keeps the "now playing" state in Music (memory) and on disk, so widgets survive a process restart. */
object MusicStore {
    @Volatile private var loaded = false
    private var artKey = 0

    private fun sp(ctx: Context) = ctx.applicationContext.getSharedPreferences("music", Context.MODE_PRIVATE)

    private fun artFile(ctx: Context) = File(ctx.applicationContext.filesDir, "music_art.png")

    fun ensure(ctx: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val p = sp(ctx)
            Music.title = p.getString("title", "") ?: ""
            Music.artist = p.getString("artist", "") ?: ""
            Music.album = p.getString("album", "") ?: ""
            Music.pkg = p.getString("pkg", "") ?: ""
            Music.has = p.getBoolean("has", false)
            Music.playing = p.getBoolean("playing", false)
            Music.posMs = p.getLong("pos", 0L)
            Music.durMs = p.getLong("dur", 0L)
            Music.stamp = p.getLong("stamp", 0L)
            Music.speed = p.getFloat("speed", 1f)
            Music.tint = p.getInt("tint", 0)
            try {
                val f = artFile(ctx)
                if (f.exists()) Music.setArt(BitmapFactory.decodeFile(f.path))
            } catch (e: Exception) {
            }
            loaded = true
        }
    }

    private fun save(ctx: Context) {
        sp(ctx).edit()
            .putString("title", Music.title).putString("artist", Music.artist).putString("album", Music.album)
            .putString("pkg", Music.pkg).putBoolean("has", Music.has).putBoolean("playing", Music.playing)
            .putLong("pos", Music.posMs).putLong("dur", Music.durMs).putLong("stamp", Music.stamp)
            .putFloat("speed", Music.speed).putInt("tint", Music.tint)
            .apply()
    }

    private fun tintOf(b: Bitmap): Int {
        return try {
            val px = Bitmap.createScaledBitmap(b, 1, 1, true).getPixel(0, 0)
            val hsv = FloatArray(3)
            Color.colorToHSV(px, hsv)
            hsv[1] = minOf(1f, hsv[1] * 1.25f + 0.1f)
            hsv[2] = maxOf(hsv[2], 0.72f)
            Color.HSVToColor(hsv)
        } catch (e: Exception) {
            0
        }
    }

    private fun small(b: Bitmap): Bitmap {
        val m = maxOf(b.width, b.height)
        if (m <= 320) return b
        val f = 320f / m
        return Bitmap.createScaledBitmap(b, (b.width * f).toInt().coerceAtLeast(1), (b.height * f).toInt().coerceAtLeast(1), true)
    }

    /** Called by MediaListener whenever the active session changes. */
    fun update(ctx: Context, c: MediaController?) {
        ensure(ctx)
        if (c == null) {
            Music.has = false
            Music.playing = false
            save(ctx)
            Render.updateMusic(ctx)
            return
        }
        val md = c.metadata
        val pb = c.playbackState
        val title = md?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: ""
        var artist = md?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ""
        if (artist.isEmpty()) artist = md?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST) ?: ""
        val newTrack = title != Music.title || artist != Music.artist
        Music.has = md != null
        Music.title = title
        Music.artist = artist
        Music.album = md?.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: ""
        Music.pkg = c.packageName ?: ""
        val dur = md?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        Music.durMs = if (dur > 0L) dur else 0L
        if (pb != null) {
            Music.playing = pb.state == PlaybackState.STATE_PLAYING
            Music.speed = if (pb.playbackSpeed > 0f) pb.playbackSpeed else 1f
            var pos = pb.position
            if (pos < 0L) pos = 0L
            if (Music.playing) pos += ((SystemClock.elapsedRealtime() - pb.lastPositionUpdateTime) * Music.speed).toLong()
            Music.posMs = pos
            Music.stamp = System.currentTimeMillis()
        } else {
            Music.playing = false
        }
        var bmp: Bitmap? = md?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
        if (bmp == null) bmp = md?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        if (bmp == null) bmp = md?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        if (bmp != null) {
            val key = System.identityHashCode(bmp)
            if (key != artKey || newTrack) {
                artKey = key
                val sm = small(bmp)
                Music.setArt(sm)
                Music.tint = tintOf(sm)
                try {
                    FileOutputStream(artFile(ctx)).use { sm.compress(Bitmap.CompressFormat.PNG, 90, it) }
                } catch (e: Exception) {
                }
            }
        } else if (newTrack) {
            artKey = 0
            Music.setArt(null)
            Music.tint = 0
            try { artFile(ctx).delete() } catch (e: Exception) {}
        }
        save(ctx)
        Render.updateMusic(ctx)
    }
}
