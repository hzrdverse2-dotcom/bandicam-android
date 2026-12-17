package com.bandicam.android.rec

import net.sourceforge.lame.lowlevel.LameEncoder
import java.io.OutputStream

/**
 * کدگذار واقعی MP3 با LAME (پورت خالص جاوا — بدون کتابخانهٔ بومی).
 *
 * جریان PCM خام 16 بیتی را می‌گیرد و یک فایل .mp3 استاندارد می‌سازد
 * که در همهٔ پخش‌کننده‌ها و در ویندوز باز می‌شود.
 */
class Mp3Encoder(
    private val out: OutputStream,
    sampleRate: Int,
    channels: Int,
    bitrateKbps: Int,
) {
    private val encoder = LameEncoder(sampleRate, channels, bitrateKbps)
    private val pcm = ByteArray(encoder.getPCMBufferSize().coerceAtLeast(16384))
    private val mp3 = ByteArray(pcm.size + 7200)
    private var written = 0L

    init {
        runCatching { encoder.setQuality(2) }        // 2 = کیفیت بالا و سریع
        runCatching { encoder.setBitRate(bitrateKbps) }
    }

    /** بایت‌های PCM به ترتیب little-endian */
    fun write(bytes: ByteArray, offset: Int, length: Int) {
        var off = offset
        var len = length
        while (len > 0) {
            val chunk = minOf(len, pcm.size)
            System.arraycopy(bytes, off, pcm, 0, chunk)
            val n = encoder.encodeBuffer(pcm, 0, chunk, mp3)
            if (n > 0) {
                out.write(mp3, 0, n)
                written += n
            }
            off += chunk
            len -= chunk
        }
    }

    fun bytesWritten(): Long = written

    fun close() {
        runCatching {
            val n = encoder.encodeFinish(mp3)
            if (n > 0) {
                out.write(mp3, 0, n)
                written += n
            }
        }
        runCatching { out.flush() }
        runCatching { encoder.close() }
        runCatching { out.close() }
    }
}
