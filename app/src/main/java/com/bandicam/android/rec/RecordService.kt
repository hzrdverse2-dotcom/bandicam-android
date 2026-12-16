package com.bandicam.android.rec

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.bandicam.android.MainActivity
import com.bandicam.android.Prefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * سرویس پیش‌زمینه: همهٔ ضبط‌ها را زنده نگه می‌دارد و واترمارک BANDICAM،
 * کرنومتر و شمارندهٔ FPS را روی تصویر می‌کشد — دقیقاً مثل نسخهٔ رایانه.
 */
class RecordService : Service() {

    companion object {
        const val ACTION_START_VIDEO = "start_video"
        const val ACTION_START_AUDIO = "start_audio"
        const val ACTION_START_IMAGE = "start_image"
        const val ACTION_STOP = "stop"
        const val ACTION_IDLE = "idle"
        const val EXTRA_CODE = "code"
        const val EXTRA_DATA = "data"

        const val CH = "bandicam_recording"

        val state = MutableStateFlow(RecState())
        var recorder: Recorder? = null
            private set
        var projectionManager: MediaProjectionManager? = null
    }

    data class RecState(
        val running: Boolean = false,
        val kind: String = "",
        val elapsedMs: Long = 0,
        val bytes: Long = 0,
        val fps: Int = 0,
        val lastFile: String = "",
        val error: String = ""
    )

    private var currentKind = ""
    private var autoStopped = false

    private fun startAgain(kind: Recorder.Kind) {
        when (kind) {
            Recorder.Kind.AUDIO -> startForegroundFor("audio") { beginAudio() }
            // برای ویدیو اندروید اجازهٔ MediaProjection را فقط یک‌بار می‌دهد،
            // پس ضبط بعدی با دکمهٔ REC از خود برنامه شروع می‌شود.
            else -> {}
        }
    }

    private fun post(block: () -> Unit) {
        android.os.Handler(mainLooper).postDelayed(block, 800)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_VIDEO -> {
                val code = intent.getIntExtra(EXTRA_CODE, 0)
                val data = if (Build.VERSION.SDK_INT >= 33)
                    intent.getParcelableExtra(EXTRA_DATA, Intent::class.java)
                else @Suppress("DEPRECATION") intent.getParcelableExtra(EXTRA_DATA)
                if (data != null) startForegroundFor("video") { beginVideo(code, data) }
            }
            ACTION_START_AUDIO -> startForegroundFor("audio") { beginAudio() }
            ACTION_START_IMAGE -> {
                val code = intent.getIntExtra(EXTRA_CODE, 0)
                val data = if (Build.VERSION.SDK_INT >= 33)
                    intent.getParcelableExtra(EXTRA_DATA, Intent::class.java)
                else @Suppress("DEPRECATION") intent.getParcelableExtra(EXTRA_DATA)
                if (data != null) {
                    startForegroundFor("image") { beginImage(code, data) }
                }
            }
            ACTION_STOP -> {
                recorder?.stop()
                return START_NOT_STICKY
            }
            ACTION_IDLE -> {
                startForeground(78, notification("BANDICAM", "آماده"))
                stopForeground(true)
                stopSelf()
                return START_NOT_STICKY
            }
        }
        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CH, "Recording", NotificationManager.IMPORTANCE_LOW)
            ch.setShowBadge(false)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun notification(title: String, text: String): Notification {
        val pi = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopPi = PendingIntent.getService(
            this, 1, Intent(this, RecordService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CH) else @Suppress("DEPRECATION") Notification.Builder(this)
        return b.setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.presence_video_online)
            .setContentIntent(pi)
            .addAction(Notification.Action.Builder(null, "توقف", stopPi).build())
            .setOngoing(true)
            .build()
    }

    private fun startForegroundFor(kind: String, block: () -> Unit) {
        currentKind = kind
        val type = when (kind) {
            "audio" -> if (Build.VERSION.SDK_INT >= 30)
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0
            "image" -> if (Build.VERSION.SDK_INT >= 30)
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION else 0
            else -> if (Build.VERSION.SDK_INT >= 30)
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0
        }
        val n = notification(
            if (kind == "audio") "ضبط صدا" else if (kind == "image") "عکس صفحه" else "ضبط ویدیو",
            "BANDICAM در حال ضبط است…"
        )
        if (Build.VERSION.SDK_INT >= 29 && type != 0) {
            startForeground(77, n, type)
        } else {
            startForeground(77, n)
        }
        if (recorder == null || recorder?.isRunning != true) {
            recorder = Recorder(this).also { r ->
                r.listener = object : Recorder.Listener {
                    override fun onStarted(kind: Recorder.Kind) {
                        state.value = state.value.copy(running = true, kind = kind.name, error = "")
                        updateNotification()
                    }

                    override fun onProgress(kind: Recorder.Kind, elapsedMs: Long, bytes: Long) {
                        state.value = state.value.copy(running = true, elapsedMs = elapsedMs, bytes = bytes)
                        updateNotification()
                    }

                    override fun onStopped(kind: Recorder.Kind, path: String, elapsedMs: Long) {
                        state.value = state.value.copy(running = false, lastFile = path, elapsedMs = elapsedMs)
                        stopSelf()
                        // پس از توقف خودکار: ضبط جدید یا خروج
                        if (autoStopped && Prefs.autoStopAfter == 1) {
                            autoStopped = false
                            post { startAgain(kind) }
                        } else if (autoStopped && Prefs.autoStopAfter == 2) {
                            autoStopped = false
                        }
                    }

                    override fun onError(kind: Recorder.Kind, message: String) {
                        state.value = state.value.copy(running = false, error = message)
                        stopSelf()
                    }
                }
            }
        }
        block()
    }

    private fun updateNotification() {
        val s = state.value
        val mgr = getSystemService(NotificationManager::class.java)
        mgr.notify(77, notification(
            when (s.kind) { "AUDIO" -> "ضبط صدا"; "IMAGE" -> "عکس صفحه"; else -> "ضبط ویدیو" },
            Storage.timeText(s.elapsedMs) + "  •  " + Storage.sizeText(s.bytes)
        ))
    }

    // ---------------------------------------------------------------- video

    private fun beginVideo(code: Int, data: Intent) {
        val rec = Recorder(this)
        rec.onAutoStop = { autoStopped = true }
        rec.listener = recorder?.listener
        recorder = rec
        rec.startVideo(projectionFrom(code, data)!!, code, data)
    }

    private fun projectionFrom(code: Int, data: Intent): MediaProjection? =
        getSystemService(MediaProjectionManager::class.java).getMediaProjection(code, data)

    private fun beginAudio() {
        val rec = Recorder(this)
        rec.onAutoStop = { autoStopped = true }
        rec.listener = recorder?.listener
        recorder = rec
        rec.startAudio()
    }

    private fun beginImage(code: Int, data: Intent) {
        val mgr = getSystemService(MediaProjectionManager::class.java)
        val mp = mgr.getMediaProjection(code, data) ?: return
        val rec = Recorder(this)
        rec.listener = recorder?.listener
        recorder = rec
        rec.captureImage(mp) { }
    }

    override fun onDestroy() {
        recorder?.release()
        recorder = null
        state.value = state.value.copy(running = false)
        super.onDestroy()
    }
}
