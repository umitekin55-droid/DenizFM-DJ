
package com.denizfm.dj

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import java.nio.ByteBuffer

class StreamEncoder {

    private var encoder: MediaCodec? = null

    fun start(
        sampleRate: Int = 44100,
        bitRate: Int = 128000
    ): Boolean {
        return try {
            val format = MediaFormat.createAudioFormat(
                MediaFormat.MIMETYPE_AUDIO_AAC,
                sampleRate,
                1
            )

            format.setInteger(
                MediaFormat.KEY_AAC_PROFILE,
                MediaCodecInfo.CodecProfileLevel.AACObjectLC
            )
            format.setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
            format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)

            encoder = MediaCodec.createEncoderByType(
                MediaFormat.MIMETYPE_AUDIO_AAC
            )

            encoder?.configure(
                format,
                null,
                null,
                MediaCodec.CONFIGURE_FLAG_ENCODE
            )

            encoder?.start()
            true
        } catch (e: Exception) {
            stop()
            false
        }
    }

    fun encode(pcm: ByteArray): List<ByteArray> {
        val codec = encoder ?: return emptyList()
        val output = mutableListOf<ByteArray>()

        try {
            val inputIndex = codec.dequeueInputBuffer(10000)

            if (inputIndex >= 0) {
                val inputBuffer = codec.getInputBuffer(inputIndex)

                if (inputBuffer != null && pcm.size <= inputBuffer.capacity()) {
                    inputBuffer.clear()
                    inputBuffer.put(pcm)

                    codec.queueInputBuffer(
                        inputIndex,
                        0,
                        pcm.size,
                        System.nanoTime() / 1000,
                        0
                    )
                }
            }

            val info = MediaCodec.BufferInfo()

            while (true) {
                val outputIndex = codec.dequeueOutputBuffer(info, 0)

                if (outputIndex < 0) break

                val buffer = codec.getOutputBuffer(outputIndex)

                if (buffer != null && info.size > 0) {
                    val data = ByteArray(info.size)
                    buffer.position(info.offset)
                    buffer.limit(info.offset + info.size)
                    buffer.get(data)
                    output.add(data)
                }

                codec.releaseOutputBuffer(outputIndex, false)
            }
        } catch (_: Exception) {
        }

        return output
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
