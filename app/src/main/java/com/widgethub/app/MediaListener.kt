package com.widgethub.app

import android.content.ComponentName
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService

/** Needs "notification access" once. It only reads the media sessions (title, art, play state). */
class MediaListener : NotificationListenerService() {
    private var mgr: MediaSessionManager? = null
    private val ctrls = ArrayList<MediaController>()

    private val cb = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: android.media.MediaMetadata?) { push() }
        override fun onPlaybackStateChanged(state: PlaybackState?) { push() }
        override fun onSessionDestroyed() { push() }
    }

    private val sessions = MediaSessionManager.OnActiveSessionsChangedListener { list -> pick(list) }

    override fun onListenerConnected() {
        try {
            val m = getSystemService(MediaSessionManager::class.java)
            mgr = m
            val cn = ComponentName(this, MediaListener::class.java)
            m.addOnActiveSessionsChangedListener(sessions, cn)
            pick(m.getActiveSessions(cn))
        } catch (e: Exception) {
        }
    }

    override fun onListenerDisconnected() {
        detach()
        try { mgr?.removeOnActiveSessionsChangedListener(sessions) } catch (e: Exception) {}
        current = null
    }

    private fun detach() {
        for (c in ctrls) try { c.unregisterCallback(cb) } catch (e: Exception) {}
        ctrls.clear()
    }

    private fun pick(list: List<MediaController>?) {
        detach()
        if (list != null) for (c in list) {
            try {
                c.registerCallback(cb)
                ctrls.add(c)
            } catch (e: Exception) {
            }
        }
        push()
    }

    private fun push() {
        var best: MediaController? = null
        for (c in ctrls) {
            if (c.playbackState?.state == PlaybackState.STATE_PLAYING) { best = c; break }
        }
        if (best == null && ctrls.isNotEmpty()) best = ctrls[0]
        current = best
        try { MusicStore.update(this, best) } catch (e: Exception) {}
    }

    companion object {
        @Volatile var current: MediaController? = null
    }
}
