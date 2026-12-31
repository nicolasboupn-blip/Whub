package com.widgethub.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager

/** Plays the UVB-76 stream, decodes it ourselves so the waterfall works even while muted. */
class RadioService : Service() {
    @Volatile private var stopping = false
    private var worker: Thread? = null
    private var wake: PowerManager.WakeLock? = null
    private val ui = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            try { Render.updateRadio(this@RadioService) } catch (e: Exception) {}
            if (!stopping) ui.postDelayed(this, 1000)
        }
    }

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val act = intent?.action
        if (act == ACTION_STOP) {
            shutdown()
            return START_NOT_STICKY
        }
        if (act == ACTION_MUTE) {
            Radio.muted = !Radio.muted
            notifyNow()
            try { Render.updateRadio(this) } catch (e: Exception) {}
            return START_NOT_STICKY
        }
        startFg()
        if (worker == null) {
            stopping = false
            Radio.on = true
            Radio.status = "CONNECTING"
            Radio.clear()
            try {
                val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
                wake = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "widgethub:radio").also { it.acquire(6 * 60 * 60 * 1000L) }
            } catch (e: Exception) {
            }
            worker = Thread { loop() }.also { it.isDaemon = true; it.start() }
            ui.post(tick)
        }
        return START_NOT_STICKY
    }

    private fun shutdown() {
        stopping = true
        Radio.on = false
        Radio.status = "OFF"
        try { wake?.release() } catch (e: Exception) {}
        wake = null
        ui.removeCallbacks(tick)
        try { Render.updateRadio(this) } catch (e: Exception) {}
        stopForeground(true)
        stopSelf()
    }

    override fun onDestroy() {
        stopping = true
        Radio.on = false
        Radio.status = "OFF"
        try { wake?.release() } catch (e: Exception) {}
        ui.removeCallbacks(tick)
        super.onDestroy()
    }

    // ---- notification -----------------------------------------------------------------------
    private fun build(): Notification {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(CH, "UVB-76 radio", NotificationManager.IMPORTANCE_LOW))
        val fl = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val stop = PendingIntent.getService(this, 1, Intent(this, RadioService::class.java).setAction(ACTION_STOP), fl)
        val mute = PendingIntent.getService(this, 2, Intent(this, RadioService::class.java).setAction(ACTION_MUTE), fl)
        val open = PendingIntent.getActivity(this, 3, Intent(this, MainActivity::class.java), fl)
        return Notification.Builder(this, CH)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle("UVB-76 - 4625 kHz")
            .setContentText(if (Radio.muted) "Muted" else Radio.status)
            .setContentIntent(open)
            .setOngoing(true)
            .addAction(Notification.Action.Builder(null, if (Radio.muted) "Unmute" else "Mute", mute).build())
            .addAction(Notification.Action.Builder(null, "Stop", stop).build())
            .build()
    }

    private fun startFg() {
        val n = build()
        if (Build.VERSION.SDK_INT >= 29) startForeground(NID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        else startForeground(NID, n)
    }

    private fun notifyNow() {
        try { (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(NID, build()) } catch (e: Exception) {}
    }

    // ---- stream -----------------------------------------------------------------------------
    private fun loop() {
        while (!stopping) {
            try {
                play()
            } catch (e: Throwable) {
            }
            if (stopping) break
            Radio.status = "RECONNECTING"
            var i = 0
            while (i < 30 && !stopping) { Thread.sleep(100); i++ }
        }
    }

    private fun play() {
        var ex: MediaExtractor? = null
        var codec: MediaCodec? = null
        var track: AudioTrack? = null
        try {
            ex = MediaExtractor()
            ex.setDataSource(URL)
            var idx = -1
            var fmt: MediaFormat? = null
            for (i in 0 until ex.trackCount) {
                val f = ex.getTrackFormat(i)
                if ((f.getString(MediaFormat.KEY_MIME) ?: "").startsWith("audio/")) { idx = i; fmt = f; break }
            }
            if (idx < 0 || fmt == null) throw RuntimeException("no audio")
            ex.selectTrack(idx)
            codec = MediaCodec.createDecoderByType(fmt.getString(MediaFormat.KEY_MIME)!!)
            codec.configure(fmt, null, null, 0)
            codec.start()
            val fft = Radio.Fft()
            val info = MediaCodec.BufferInfo()
            var sr = 44100
            var ch = 2
            var lastMuted = !Radio.muted
            var pcm = ShortArray(0)
            var inDone = false
            while (!stopping) {
                if (!inDone) {
                    val ib = codec.dequeueInputBuffer(10000)
                    if (ib >= 0) {
                        val buf = codec.getInputBuffer(ib)!!
                        val n = ex.readSampleData(buf, 0)
                        if (n < 0) {
                            codec.queueInputBuffer(ib, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inDone = true
                        } else {
                            codec.queueInputBuffer(ib, 0, n, ex.sampleTime, 0)
                            ex.advance()
                        }
                    }
                }
                val ob = codec.dequeueOutputBuffer(info, 10000)
                if (ob == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val of = codec.outputFormat
                    sr = of.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    ch = of.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                } else if (ob >= 0) {
                    if (track == null) {
                        track = makeTrack(sr, ch)
                        track.play()
                        Radio.status = "LIVE"
                        notifyNow()
                    }
                    val out = codec.getOutputBuffer(ob)!!
                    val ns = info.size / 2
                    if (ns > 0) {
                        if (pcm.size < ns) pcm = ShortArray(ns)
                        out.position(info.offset)
                        out.order(java.nio.ByteOrder.nativeOrder()).asShortBuffer().get(pcm, 0, ns)
                        fft.feed(pcm, ns, ch, sr)
                        if (lastMuted != Radio.muted) {
                            lastMuted = Radio.muted
                            track.setVolume(if (lastMuted) 0f else 1f)
                            notifyNow()
                        }
                        track.write(pcm, 0, ns)
                    }
                    codec.releaseOutputBuffer(ob, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                }
            }
        } finally {
            try { track?.stop() } catch (e: Exception) {}
            try { track?.release() } catch (e: Exception) {}
            try { codec?.stop() } catch (e: Exception) {}
            try { codec?.release() } catch (e: Exception) {}
            try { ex?.release() } catch (e: Exception) {}
        }
    }

    private fun makeTrack(sr: Int, ch: Int): AudioTrack {
        val mask = if (ch >= 2) AudioFormat.CHANNEL_OUT_STEREO else AudioFormat.CHANNEL_OUT_MONO
        val min = AudioTrack.getMinBufferSize(sr, mask, AudioFormat.ENCODING_PCM_16BIT)
        val t = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sr).setChannelMask(mask).build())
            .setBufferSizeInBytes(maxOf(min, 4096) * 4)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        t.setVolume(if (Radio.muted) 0f else 1f)
        return t
    }

    companion object {
        const val URL = "http://stream.priyom.org:8000/buzzer.ogg"
        const val ACTION_STOP = "com.widgethub.app.RADIO_STOP"
        const val ACTION_MUTE = "com.widgethub.app.RADIO_MUTE"
        private const val CH = "radio"
        private const val NID = 76

        fun start(ctx: Context) {
            try { ctx.startForegroundService(Intent(ctx, RadioService::class.java)) } catch (e: Exception) {}
        }

        fun stop(ctx: Context) {
            try { ctx.startService(Intent(ctx, RadioService::class.java).setAction(ACTION_STOP)) } catch (e: Exception) {}
        }

        /** code 7 = sound toggle (starts the radio first if it is off), 8 = power. */
        fun act(ctx: Context, code: Int) {
            if (code == 8) {
                if (Radio.on) stop(ctx) else start(ctx)
            } else if (code == 7) {
                if (!Radio.on) start(ctx)
                else ctx.startService(Intent(ctx, RadioService::class.java).setAction(ACTION_MUTE))
            }
        }
    }
}
