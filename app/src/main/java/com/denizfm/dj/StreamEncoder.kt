
package com.denizfm.dj

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat

class StreamEncoder {

    private var encoder: MediaCodec? = null

    fun start(
        sampleRate: Int = 44100,
        bitRate: Int = 128000
    ): Boolean {
        return try {
            val format = MediaFormat.createAudioFormat(
                "audio/mpeg",
                sampleRate,
                2
            )

            format.setInteger(
                MediaFormat.KEY_BIT_RATE,
                bitRate
            )

            format.setInteger(
                MediaFormat.KEY_CHANNEL_COUNT,
                2
            )

            val codec = MediaCodec.createEncoderByType("audio/mpeg")
            codec.configure(
                format,
                null,
                null,
                MediaCodec.CONFIGURE_FLAG_ENCODE
            )
            codec.start()
            encoder = codec
            true
        } catch (e: Exception) {
            encoder?.release()
            encoder = null
            false
        }
    }

    fun stop() {
        try {
            encoder?.stop()
        } catch (_: Exception) {
        }

        try {
            encoder?.release()
        } catch (_: Exception) {
        }

        encoder = null
    }
}
