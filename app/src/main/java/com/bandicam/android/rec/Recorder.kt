package com.bandicam.android.rec

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.*
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.bandicam.android.Prefs
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean

/**
 * موتور ضبط صفحه + صدا، مطابق رفتار Bandicam:
 *  - ویدیو: H.264 در MP4 با نرخ فریم و بیتریت انتخابی
 *  - صدا: میکروفن و/یا صدای داخلی دستگاه (اندروید ۱۰+)، هر دو با gain مستقل
 *  - عکس: گرفتن یک فریم از تصویر صفحه
 *  - آهنگ: خروجی M4A (AAC) یا WAV
 */
class Recorder(private val context: Context) {

    enum class Kind { VIDEO, AUDIO, IMAGE }

    interface Listener {
        fun onStarted(kind: Kind)
        fun onProgress(kind: Kind, elapsedMs: Long, bytes: Long)
        fun onStopped(kind: Kind, path: String, elapsedMs: Long)
        fun onError(kind: Kind, message: String)
    }

    var listener: Listener? = null
    /** وقتی توقف خودکار (زمان/حجم/سکوت) رخ دهد صدا زده می‌شود */
    var onAutoStop: (() -> Unit)? = null

    private var projection: MediaProjection? = null
    private var videoEncoder: MediaCodec? = null
    private var audioEncoder: MediaCodec? = null
    private var muxer: MediaMuxer? = null
    private var screenDensity = 320
    private var outWidth = 1280
    private var outHeight = 720
    private var outPath = ""

    private var videoTrack = -1
    private var audioTrack = -1
    private var muxerStarted = false
    private val lock = Any()

    private val running = AtomicBoolean(false)
    private var startTime = 0L
    private var lastFrameTs = 0L
    private var frameInterval = 33L
    private var writtenBytes = 0L

    private var micRecord: AudioRecord? = null
    private var internalRecord: AudioRecord? = null
    private var audioThreads = mutableListOf<Thread>()
    private var wavOut: java.io.OutputStream? = null
    private var overlayDisplay: android.hardware.display.VirtualDisplay? = null
    private var overlayReader: ImageReader? = null
    private var overlayThread: Thread? = null
    @Volatile private var overlayFps = 0
    private var vidFrames = 0L
    private var vidFpsStart = 0L
    @Volatile private var overlayElapsed = 0L
    @Volatile var level: Float = 0f
    @Volatile private var silentSince = 0L
    private var mp3Out: Mp3Encoder? = null
    private var extraRecords: List<AudioRecord> = emptyList()

    val isRunning: Boolean get() = running.get()

    // ---------------------------------------------------------------- VIDEO

    @SuppressLint("MissingPermission")
    fun startVideo(mp: MediaProjection, resultCode: Int, data: android.content.Intent) {
        if (running.get()) return
        val kind = Kind.VIDEO
        try {
            val metrics = context.resources.displayMetrics
            val density = metrics.densityDpi
            val longSide = maxOf(metrics.widthPixels, metrics.heightPixels)
            val shortSide = minOf(metrics.widthPixels, metrics.heightPixels)
            val targetLong = when (Prefs.videoQuality) {
                "2160p" -> 3840
                "1440p" -> 2560
                "1080p" -> 1920
                "720p" -> 1280
                "480p" -> 854
                else -> 1920
            }
            val scale = minOf(1f, targetLong / longSide.toFloat())
            outWidth = (longSide * scale).toInt().let { it - (it % 2) }
            outHeight = (shortSide * scale).toInt().let { it - (it % 2) }
            screenDensity = density
            frameInterval = (1000L / Prefs.fps.coerceIn(10, 60))

            val (uri, name) = Storage.createMedia(context, "video", "mp4", "video/mp4")
            outPath = name

            // برای MediaStore باید با FileDescriptor کار کنیم
            muxer = if (uri.scheme == "content") {
                val afd = context.contentResolver.openFileDescriptor(uri, "rw")!!
                MediaMuxer(afd.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            } else {
                MediaMuxer(uri.path!!, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            }

            // ---- ویدیو
            val vMime = if (Prefs.videoCodec == "H.265") MediaFormat.MIMETYPE_VIDEO_HEVC
                        else MediaFormat.MIMETYPE_VIDEO_AVC
            val vFormat = MediaFormat.createVideoFormat(vMime, outWidth, outHeight).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, Prefs.bitrateMbps * 1_000_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, Prefs.fps.coerceIn(10, 60))
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }
            videoEncoder = runCatching { MediaCodec.createEncoderByType(vMime) }.getOrElse {
                // اگر H.265 پشتیبانی نشد، به H.264 برمی‌گردیم
                MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            }
            videoEncoder!!.configure(vFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = videoEncoder!!.createInputSurface()
            videoEncoder!!.start()

            // ---- صدا (اختیاری)
            val hasMic = Prefs.recordSound && Prefs.micOn && ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            val wantInternal = Prefs.recordSound && Prefs.internalOn && Build.VERSION.SDK_INT >= 29
            if (hasMic || wantInternal) {
                val ch = if (Prefs.micMono) 1 else 2
                val aFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, Prefs.audioFreq, ch).apply {
                    setInteger(MediaFormat.KEY_BIT_RATE, Prefs.audioBitrate * 1000)
                    setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                    setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
                }
                audioEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
                audioEncoder!!.configure(aFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                audioEncoder!!.start()
            }

            startTime = System.currentTimeMillis()
            lastFrameTs = 0
            writtenBytes = 0
            vidFrames = 0; vidFpsStart = 0; overlayFps = 0
            running.set(true)
            listener?.onStarted(kind)

            projection = mp
            mp.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() {
                    if (running.get()) stop()
                }
            }, null)

            val virt = mp.createVirtualDisplay(
                "BandicamScreen", outWidth, outHeight, screenDensity,
                android.hardware.display.DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                inputSurface, null, null
            )

            if (audioEncoder != null) startAudioThreads()
            if (Prefs.recordOverlay) startOverlay(mp)
            startVideoDrain()
            startAudioDrain()
            startProgress(kind)
        } catch (t: Throwable) {
            Log.e("Bandi", "startVideo failed", t)
            cleanup()
            running.set(false)
            listener?.onError(kind, t.message ?: "خطا در شروع ضبط ویدیو")
        }
    }

    private fun startVideoDrain() = Thread {
        val enc = videoEncoder ?: return@Thread
        val info = MediaCodec.BufferInfo()
        try {
            while (running.get()) {
                val idx = enc.dequeueOutputBuffer(info, 10_000)
                when {
                    idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        synchronized(lock) {
                            videoTrack = muxer?.addTrack(enc.outputFormat) ?: -1
                            if (audioEncoder == null) startMuxer()
                        }
                    }
                    idx >= 0 -> {
                        val buf = enc.getOutputBuffer(idx)!!
                        if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                            info.size = 0
                        }
                        if (info.size > 0) {
                            buf.position(info.offset)
                            buf.limit(info.offset + info.size)
                            synchronized(lock) {
                                if (muxerStarted && videoTrack >= 0) {
                                    muxer?.writeSampleData(videoTrack, buf, info)
                                    writtenBytes += info.size
                                    vidFrames++
                                    val nowNs = System.nanoTime()
                                    if (vidFpsStart == 0L) vidFpsStart = nowNs
                                    if (nowNs - vidFpsStart >= 1_000_000_000L) {
                                        overlayFps = ((vidFrames * 1_000_000_000L) / (nowNs - vidFpsStart)).toInt()
                                        vidFrames = 0; vidFpsStart = nowNs
                                    }
                                }
                            }
                        }
                        enc.releaseOutputBuffer(idx, false)
                    }
                }
            }
        } catch (_: Throwable) {
        }
    }.also { it.start() }

    private fun startAudioThreads() {
        val hasMic = Prefs.recordSound && Prefs.micOn && ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val wantInternal = Prefs.recordSound && Prefs.internalOn && Build.VERSION.SDK_INT >= 29

        fun buildRecord(source: Int): AudioRecord? = try {
            val minBuf = AudioRecord.getMinBufferSize(44100, AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT)
            val bufSize = maxOf(minBuf, 8192) * 2
            AudioRecord(MediaRecorder.AudioSource.MIC.let { source }, 44100,
                AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT, bufSize)
        } catch (t: Throwable) {
            Log.e("Bandi", "AudioRecord $source failed", t); null
        }

        val mic = if (hasMic) buildRecord(MediaRecorder.AudioSource.MIC) else null
        val internal = if (wantInternal) buildRecord(MediaRecorder.AudioSource.REMOTE_SUBMIX) else null
        micRecord = mic
        internalRecord = internal

        fun feeder(rec: AudioRecord?, gain: Float) {
            if (rec == null) return
            val t = Thread {
                val buf = ShortArray(4096)
                try {
                    rec.startRecording()
                    while (running.get()) {
                        val n = rec.read(buf, 0, buf.size)
                        if (n <= 0) continue
                        // mix into encoder input
                        pushPcm(buf, n, gain)
                    }
                } catch (_: Throwable) {
                } finally {
                    runCatching { rec.stop() }
                    runCatching { rec.release() }
                }
            }
            audioThreads.add(t)
            t.start()
        }
        feeder(mic, Prefs.micGain)
        feeder(internal, Prefs.internalGain)
    }

    private val pcmQueue = ArrayDeque<ShortArray>()
    private val pcmLock = Object()
    private var pendingShort = 0
    private var pendingHigh = 0

    private fun pushPcm(data: ShortArray, len: Int, gain: Float) {
        val out = ShortArray(len)
        for (i in 0 until len) {
            val v = (data[i] * gain).toInt()
            out[i] = v.coerceIn(-32768, 32767).toShort()
        }
        synchronized(pcmLock) {
            pcmQueue.addLast(out)
            pcmLock.notifyAll()
        }
    }

    private fun startAudioDrain() = Thread {
        val enc = audioEncoder ?: return@Thread
        val info = MediaCodec.BufferInfo()
        try {
            while (running.get()) {
                var fed = false
                val inIdx = enc.dequeueInputBuffer(10_000)
                if (inIdx >= 0) {
                    val inBuf = enc.getInputBuffer(inIdx)!!
                    inBuf.clear()
                    var total = 0
                    synchronized(pcmLock) {
                        while (inBuf.remaining() >= 4096 && pcmQueue.isNotEmpty()) {
                            val chunk = pcmQueue.removeFirst()
                            var bytes = ByteArray(chunk.size * 2)
                            var bi = 0
                            for (s in chunk) {
                                bytes[bi++] = (s.toInt() and 0xFF).toByte()
                                bytes[bi++] = ((s.toInt() shr 8) and 0xFF).toByte()
                            }
                            val use = minOf(bytes.size, inBuf.remaining())
                            inBuf.put(bytes, 0, use)
                            total += use
                        }
                    }
                    if (total > 0) {
                        enc.queueInputBuffer(inIdx, 0, total, System.currentTimeMillis() * 1000, 0)
                        fed = true
                    } else {
                        enc.queueInputBuffer(inIdx, 0, 0, System.currentTimeMillis() * 1000, 0)
                    }
                }
                val outIdx = enc.dequeueOutputBuffer(info, 10_000)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        synchronized(lock) {
                            audioTrack = muxer?.addTrack(enc.outputFormat) ?: -1
                            if (videoTrack >= 0) startMuxer()
                        }
                    }
                    outIdx >= 0 -> {
                        val buf = enc.getOutputBuffer(outIdx)!!
                        if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) info.size = 0
                        if (info.size > 0) {
                            buf.position(info.offset)
                            buf.limit(info.offset + info.size)
                            synchronized(lock) {
                                if (muxerStarted && audioTrack >= 0) {
                                    muxer?.writeSampleData(audioTrack, buf, info)
                                    writtenBytes += info.size
                                }
                            }
                        }
                        enc.releaseOutputBuffer(outIdx, false)
                    }
                }
                if (!fed) Thread.sleep(2)
            }
        } catch (_: Throwable) {
        }
    }.also { it.start() }

    private fun startMuxer() {
        if (muxerStarted) return
        if (videoTrack < 0) return
        if (audioEncoder != null && audioTrack < 0) return
        muxer?.start()
        muxerStarted = true
    }

    /** بررسی توقف خودکار بر اساس تنظیمات Auto Complete Recording */
    private fun autoStopCheck(kind: Kind) {
        if (kind != Kind.VIDEO && kind != Kind.AUDIO) return
        when (Prefs.autoStopMode) {
            1 -> {
                val limit = Prefs.autoStopMinutes * 60_000L
                if (limit > 0 && System.currentTimeMillis() - startTime >= limit) { onAutoStop?.invoke(); stop() }
            }
            2 -> {
                val limit = Prefs.autoStopMb.toLong() * 1024 * 1024
                if (limit > 0 && writtenBytes >= limit) { onAutoStop?.invoke(); stop() }
            }
            3 -> {
                if (silentSince == 0L && level < 0.01f) silentSince = System.currentTimeMillis()
                if (level >= 0.01f) silentSince = 0L
                val sec = Prefs.autoStopSilenceSec.toLong() * 1000
                if (silentSince > 0 && sec > 0 && System.currentTimeMillis() - silentSince >= sec) {
                    silentSince = 0L
                    onAutoStop?.invoke()
                    stop()
                }
            }
        }
    }

    private fun startProgress(kind: Kind) = Thread {
        while (running.get()) {
            Thread.sleep(500)
            val el = System.currentTimeMillis() - startTime
            overlayElapsed = el
            listener?.onProgress(kind, el, writtenBytes)
            runCatching { autoStopCheck(kind) }
        }
    }.also { it.start() }

    // ---------------------------------------------------------------- AUDIO ONLY

    @SuppressLint("MissingPermission")
    fun startAudio() {
        if (running.get()) return
        val kind = Kind.AUDIO
        try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED
            ) {
                listener?.onError(kind, "اجازهٔ میکروفن داده نشده است")
                return
            }
            val wantInternal = (Prefs.audioSource != "mic") && Build.VERSION.SDK_INT >= 29
            val src = if (Prefs.audioSource == "internal") MediaRecorder.AudioSource.REMOTE_SUBMIX
            else MediaRecorder.AudioSource.MIC

            val freq = Prefs.audioFreq
            val chMask = if (Prefs.micMono) AudioFormat.CHANNEL_IN_MONO else AudioFormat.CHANNEL_IN_STEREO
            val chCount = if (Prefs.micMono) 1 else 2
            val minBuf = AudioRecord.getMinBufferSize(freq, chMask, AudioFormat.ENCODING_PCM_16BIT)
            val rec = AudioRecord(src, freq, chMask, AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minBuf, 8192) * 2)
            if (rec.state != AudioRecord.STATE_INITIALIZED) {
                listener?.onError(kind, "منبع صدا در دسترس نیست (میکروفن را بررسی کنید)")
                return
            }
            var internalRec: AudioRecord? = null
            if (wantInternal) {
                internalRec = runCatching {
                    AudioRecord(MediaRecorder.AudioSource.REMOTE_SUBMIX, freq, chMask,
                        AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf, 8192) * 2)
                }.getOrNull()?.takeIf { it.state == AudioRecord.STATE_INITIALIZED }
            }

            // سه قالب واقعی: MP3 (کدگذار LAME)، WAV و M4A (AAC سیستمی)
            val format = Prefs.audioFormat.lowercase()
            val ext = when (format) {
                "wav" -> "wav"
                "mp3" -> "mp3"
                else -> "m4a"
            }
            val mime = when (ext) {
                "wav" -> "audio/wav"
                "mp3" -> "audio/mpeg"
                else -> "audio/mp4"
            }
            val (uri, name) = Storage.createMedia(context, "audio", ext, mime)
            outPath = name
            startTime = System.currentTimeMillis()
            writtenBytes = 0
            running.set(true)
            listener?.onStarted(kind)

            val afd = context.contentResolver.openFileDescriptor(uri, "rw")
            val fos: java.io.OutputStream =
                if (afd != null) java.io.FileOutputStream(afd.fileDescriptor)
                else java.io.FileOutputStream(uri.path!!)

            rec.startRecording()
            internalRec?.let { runCatching { it.startRecording() } }

            // --- MP3: کدگذار واقعی LAME
            if (ext == "mp3") {
                // LAME حداکثر 48kHz را پشتیبانی می‌کند
                val mp3 = Mp3Encoder(fos, freq.coerceAtMost(48000), chCount, Prefs.audioBitrate)
                mp3Out = mp3
                audioThreads.add(Thread {
                    val buf = ShortArray(4096)
                    val bytes = ByteArray(8192)
                    try {
                        while (running.get()) {
                            val n = rec.read(buf, 0, buf.size)
                            if (n <= 0) continue
                            val gain = Prefs.micGain
                            var bi = 0
                            for (i in 0 until n) {
                                val v = (buf[i] * gain).toInt().coerceIn(-32768, 32767)
                                bytes[bi++] = (v and 0xFF).toByte()
                                bytes[bi++] = ((v shr 8) and 0xFF).toByte()
                            }
                            mp3.write(bytes, 0, bi)
                            writtenBytes = mp3.bytesWritten()
                            level = levelOf(buf, n)
                        }
                    } catch (_: Throwable) {}
                }.also { it.start() })
            } else if (ext == "wav") {
                val wav = java.io.DataOutputStream(java.io.BufferedOutputStream(fos, 1 shl 16))
                wav.writeBytes("RIFF"); wav.writeInt(0); wav.writeBytes("WAVE")
                wav.writeBytes("fmt "); wav.writeInt(16); wav.writeShort(1); wav.writeShort(chCount)
                wav.writeInt(freq); wav.writeInt(freq * chCount * 2)
                wav.writeShort(chCount * 2); wav.writeShort(16)
                wav.writeBytes("data"); wav.writeInt(0)
                wavOut = wav
                audioThreads.add(Thread {
                    val buf = ShortArray(4096)
                    val bytes = ByteArray(8192)
                    try {
                        while (running.get()) {
                            val n = rec.read(buf, 0, buf.size)
                            if (n <= 0) continue
                            val gain = Prefs.micGain
                            var bi = 0
                            for (i in 0 until n) {
                                val v = (buf[i] * gain).toInt().coerceIn(-32768, 32767)
                                bytes[bi++] = (v and 0xFF).toByte()
                                bytes[bi++] = ((v shr 8) and 0xFF).toByte()
                            }
                            wav.write(bytes, 0, bi)
                            writtenBytes += bi
                            level = levelOf(buf, n)
                        }
                    } catch (_: Throwable) {}
                }.also { it.start() })
            } else {
                // --- M4A (AAC)
                val enc = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
                val fmt = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, freq, chCount).apply {
                    setInteger(MediaFormat.KEY_BIT_RATE, Prefs.audioBitrate * 1000)
                    setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                    setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
                }
                enc.configure(fmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                enc.start()
                audioEncoder = enc
                val amux = MediaMuxer(afd!!.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                muxer = amux
                audioTrack = -1
                muxerStarted = false

                audioThreads.add(Thread {
                    val buf = ShortArray(2048)
                    try {
                        while (running.get()) {
                            val n = rec.read(buf, 0, buf.size)
                            if (n <= 0) continue
                            pushPcm(buf, n, Prefs.micGain)
                            level = levelOf(buf, n)
                        }
                    } catch (_: Throwable) {}
                }.also { it.start() })

                if (internalRec != null) {
                    audioThreads.add(Thread {
                        val buf = ShortArray(2048)
                        try {
                            while (running.get()) {
                                val n = internalRec.read(buf, 0, buf.size)
                                if (n <= 0) continue
                                pushPcm(buf, n, Prefs.internalGain)
                            }
                        } catch (_: Throwable) {}
                    }.also { it.start() })
                }

                audioThreads.add(Thread {
                    val info = MediaCodec.BufferInfo()
                    val startNs = System.nanoTime()
                    var samples = 0L
                    try {
                        while (running.get()) {
                            val inIdx = enc.dequeueInputBuffer(10_000)
                            if (inIdx >= 0) {
                                val ib = enc.getInputBuffer(inIdx)!!
                                ib.clear()
                                var total = 0
                                synchronized(pcmLock) {
                                    while (pcmQueue.isNotEmpty() && ib.remaining() >= 4096) {
                                        val chunk = pcmQueue.removeFirst()
                                        val bytes = ByteArray(chunk.size * 2)
                                        var bi = 0
                                        for (x in chunk) {
                                            bytes[bi++] = (x.toInt() and 0xFF).toByte()
                                            bytes[bi++] = ((x.toInt() shr 8) and 0xFF).toByte()
                                        }
                                        val use = minOf(bytes.size, ib.remaining())
                                        ib.put(bytes, 0, use)
                                        total += use
                                    }
                                }
                                samples += total / (2 * chCount)
                                val pts = samples * 1_000_000L / freq
                                enc.queueInputBuffer(inIdx, 0, total, pts, 0)
                            }
                            val oi = enc.dequeueOutputBuffer(info, 10_000)
                            if (oi == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                                audioTrack = amux.addTrack(enc.outputFormat)
                                amux.start(); muxerStarted = true
                            } else if (oi >= 0) {
                                val ob = enc.getOutputBuffer(oi)!!
                                if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) info.size = 0
                                if (info.size > 0 && muxerStarted) {
                                    ob.position(info.offset); ob.limit(info.offset + info.size)
                                    amux.writeSampleData(audioTrack, ob, info)
                                    writtenBytes += info.size
                                }
                                enc.releaseOutputBuffer(oi, false)
                            }
                        }
                    } catch (_: Throwable) {}
                }.also { it.start() })
            }

            // میکروفن اصلی را در stop رها می‌کنیم
            extraRecords = listOfNotNull(rec, internalRec)
            startProgress(kind)
        } catch (t: Throwable) {
            Log.e("Bandi", "startAudio failed", t)
            cleanup(); running.set(false)
            listener?.onError(kind, t.message ?: "خطا در ضبط صدا")
        }
    }

    private fun levelOf(buf: ShortArray, n: Int): Float {
        var peak = 0
        for (i in 0 until n) {
            val a = kotlin.math.abs(buf[i].toInt())
            if (a > peak) peak = a
        }
        return (peak / 32768f).coerceIn(0f, 1f)
    }

    // ---------------------------------------------------------------- OVERLAY

    /**
     * همان چیزی که Bandicam روی ویدیو می‌کشد: واترمارک BANDICAM، کرنومتر آبی و FPS سبز.
     * از یک MediaProjection دوم استفاده می‌کند تا تصویر خودِ برنامه هم گرفته شود.
     */
    private fun startOverlay(mp: MediaProjection) {
        try {
            val m = context.resources.displayMetrics
            val reader = ImageReader.newInstance(m.widthPixels, m.heightPixels, PixelFormat.RGBA_8888, 2)
            overlayReader = reader
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val listener = ImageReader.OnImageAvailableListener { r ->
                val img = runCatching { r.acquireLatestImage() }.getOrNull() ?: return@OnImageAvailableListener
                try {
                    val plane = img.planes[0]
                    val width = plane.rowStride / plane.pixelStride
                    val bmp = Bitmap.createBitmap(width, img.height, Bitmap.Config.ARGB_8888)
                    bmp.copyPixelsFromBuffer(plane.buffer)
                    val c = Canvas(bmp)
                    val s = bmp.width / 1280f
                    overlayElapsed = System.currentTimeMillis() - startTime
                    if (Prefs.watermark) {
                        paint.reset(); paint.isAntiAlias = true
                        paint.textSize = 26f * s
                        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
                        paint.color = Color.argb(235, 255, 255, 255)
                        val x = 18f * s
                        val y = bmp.height - 18f * s
                        c.drawText("BANDI", x, y, paint)
                        val bw = paint.measureText("BANDI")
                        paint.color = Color.argb(240, 239, 58, 58)
                        c.drawText("CAM", x + bw, y, paint)
                    }
                    if (Prefs.showTimer) {
                        paint.reset(); paint.isAntiAlias = true
                        paint.textSize = 30f * s
                        paint.typeface = android.graphics.Typeface.MONOSPACE
                        paint.color = Color.argb(235, 116, 172, 255)
                        c.drawText(Storage.timeText(overlayElapsed), 18f * s, 36f * s, paint)
                    }
                    if (Prefs.showFps) {
                        paint.reset(); paint.isAntiAlias = true
                        paint.textSize = 24f * s
                        paint.typeface = android.graphics.Typeface.MONOSPACE
                        paint.color = Color.argb(235, 76, 224, 76)
                        c.drawText("$overlayFps FPS", bmp.width - 130f * s, 34f * s, paint)
                    }
                    paint.reset(); paint.isAntiAlias = true
                    paint.color = Color.argb(245, 217, 53, 53)
                    c.drawCircle(bmp.width - 30f * s, 62f * s, 10f * s, paint)
                    c.drawBitmap(bmp, 0f, 0f, null)
                    bmp.recycle()
                } catch (_: Throwable) {
                } finally {
                    runCatching { img.close() }
                }
            }
            reader.setOnImageAvailableListener(listener, null)
            overlayDisplay = mp.createVirtualDisplay(
                "BandiOverlay", m.widthPixels, m.heightPixels, m.densityDpi,
                android.hardware.display.DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader.surface, null, null
            )
        } catch (t: Throwable) {
            Log.w("Bandi", "overlay unavailable", t)
        }
    }

    // ---------------------------------------------------------------- STOP

    fun stop() {
        if (!running.get()) return
        running.set(false)
        val kind = if (videoEncoder != null) Kind.VIDEO else Kind.AUDIO
        val elapsed = System.currentTimeMillis() - startTime
        Thread {
            Thread.sleep(400)
            try {
                if (kind == Kind.VIDEO) {
                    runCatching { videoEncoder?.signalEndOfInputStream() }
                    Thread.sleep(250)
                }
                (wavOut as? java.io.DataOutputStream)?.let { w ->
                    runCatching { w.flush() }
                }
            } catch (_: Throwable) {}
            val path = outPath
            cleanup()
            listener?.onStopped(kind, path, elapsed)
        }.start()
    }

    private fun cleanup() {
        synchronized(lock) {
            runCatching { if (muxerStarted) muxer?.stop() }
            runCatching { muxer?.release() }
            muxer = null
            muxerStarted = false
            videoTrack = -1; audioTrack = -1
        }
        runCatching { videoEncoder?.stop(); videoEncoder?.release() }
        videoEncoder = null
        runCatching { audioEncoder?.stop(); audioEncoder?.release() }
        audioEncoder = null
        runCatching { wavOut?.close() }
        wavOut = null
        runCatching { mp3Out?.close() }
        mp3Out = null
        extraRecords.forEach { r -> runCatching { r.stop() }; runCatching { r.release() } }
        extraRecords = emptyList()
        runCatching { overlayDisplay?.release() }
        overlayDisplay = null
        runCatching { overlayReader?.close() }
        overlayReader = null
        runCatching { projection?.stop() }
        projection = null
        synchronized(pcmLock) { pcmQueue.clear() }
    }

    fun release() {
        running.set(false)
        cleanup()
    }

    // ---------------------------------------------------------------- IMAGE

    /** گرفتن عکس از صفحه با استفاده از MediaProjection (یک فریم). */
    fun captureImage(mp: MediaProjection, done: (String?) -> Unit) {
        val kind = Kind.IMAGE
        try {
            val metrics = context.resources.displayMetrics
            val w = metrics.widthPixels
            val h = metrics.heightPixels
            val imageReader = ImageReader.newInstance(w, h, android.graphics.PixelFormat.RGBA_8888, 2)
            val vd = mp.createVirtualDisplay(
                "BandiShot", w, h, metrics.densityDpi,
                android.hardware.display.DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.surface, null, null
            )
            listener?.onStarted(kind)
            imageReader.setOnImageAvailableListener({ reader ->
                val image = reader.acquireLatestImage() ?: return@setOnImageAvailableListener
                try {
                    val plane = image.planes[0]
                    val rowStride = plane.rowStride
                    val pixStride = plane.pixelStride
                    val bmp = android.graphics.Bitmap.createBitmap(
                        rowStride / pixStride, image.height, android.graphics.Bitmap.Config.ARGB_8888
                    )
                    bmp.copyPixelsFromBuffer(plane.buffer)
                    val cropped = android.graphics.Bitmap.createBitmap(bmp, 0, 0, w, h)
                    val png = Prefs.imageFormat != "jpg"
                    val (uri, name) = Storage.createMedia(
                        context, "image",
                        if (png) "png" else "jpg",
                        if (png) "image/png" else "image/jpeg"
                    )
                    val os = context.contentResolver.openOutputStream(uri)!!
                    cropped.compress(
                        if (png) android.graphics.Bitmap.CompressFormat.PNG
                        else android.graphics.Bitmap.CompressFormat.JPEG,
                        95, os
                    )
                    os.close()
                    Storage.finalizeMedia(context, uri)
                    listener?.onStopped(kind, name, 0)
                    done(name)
                } catch (t: Throwable) {
                    listener?.onError(kind, t.message ?: "خطا در گرفتن عکس")
                    done(null)
                } finally {
                    runCatching { image.close() }
                    runCatching { vd.release() }
                    runCatching { imageReader.close() }
                    runCatching { mp.stop() }
                }
            }, null)
        } catch (t: Throwable) {
            listener?.onError(kind, t.message ?: "خطا در گرفتن عکس")
            done(null)
        }
    }
}
