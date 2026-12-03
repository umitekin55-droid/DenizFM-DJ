
package com.denizfm.dj

import java.net.InetSocketAddress
import java.net.Socket
import java.util.Base64

enum class RadioServer {
    ICECAST,
    SHOUTCAST_V1,
    SHOUTCAST_V2
}

data class StreamConfig(
    val host: String,
    val port: Int,
    val password: String,
    val mount: String = "/live",
    val server: RadioServer = RadioServer.ICECAST,
    val streamId: Int = 1
)

class StreamClient {

    private var socket: Socket? = null
    private var output: java.io.OutputStream? = null

    @Synchronized
    fun connect(config: StreamConfig): String {
        return try {
            require(config.host.isNotBlank())
            require(config.port in 1..65535)
            require(config.password.isNotBlank())

            val targetPort =
                if (config.server == RadioServer.SHOUTCAST_V1 ||
                    config.server == RadioServer.SHOUTCAST_V2
                ) config.port + 1 else config.port

            val connection = Socket()
            connection.connect(
                InetSocketAddress(config.host, targetPort),
                10000
            )
            connection.soTimeout = 10000

            socket = connection
            output = connection.getOutputStream()

            when (config.server) {
                RadioServer.ICECAST -> connectIcecast(config)
                RadioServer.SHOUTCAST_V1 ->
                    connectShoutcast(config, false)
                RadioServer.SHOUTCAST_V2 ->
                    connectShoutcast(config, true)
            }
        } catch (e: Exception) {
            disconnect()
            "Bağlantı hatası: ${e.message ?: "Bilinmeyen hata"}"
        }
    }

    private fun connectIcecast(config: StreamConfig): String {
        val mount = if (config.mount.startsWith("/")) {
            config.mount
        } else {
            "/${config.mount}"
        }

        val credentials = Base64.getEncoder().encodeToString(
            "source:${config.password}".toByteArray(Charsets.UTF_8)
        )

        val request = buildString {
            append("SOURCE $mount HTTP/1.0\r\n")
            append("Authorization: Basic $credentials\r\n")
            append("Content-Type: audio/aac\r\n")
            append("User-Agent: DenizFM-DJ/1.0\r\n")
            append("\r\n")
        }

        output!!.write(request.toByteArray(Charsets.UTF_8))
        output!!.flush()

        val response = readResponse()

        return if (response.contains("200")) {
            "Bağlandı"
        } else {
            disconnect()
            "Icecast reddetti: $response"
        }
    }

    private fun connectShoutcast(
        config: StreamConfig,
        useStreamId: Boolean
    ): String {
        val password = if (useStreamId) {
            require(config.streamId > 0)
            "${config.password}:#${config.streamId}"
        } else {
            config.password
        }

        output!!.write(
            (password + "\r\n").toByteArray(Charsets.UTF_8)
        )
        output!!.flush()

        val response = readResponse()

        return if (response.startsWith("OK")) {
            "Bağlandı"
        } else {
            disconnect()
            "SHOUTcast reddetti: $response"
        }
    }

    private fun readResponse(): String {
        val input = socket!!.getInputStream()
        val result = StringBuilder()

        while (result.length < 2048) {
            val value = input.read()
            if (value == -1 || value == '\n'.code) break
            if (value != '\r'.code) result.append(value.toChar())
        }

        return result.toString()
    }

    @Synchronized
    fun sendAudio(data: ByteArray) {
        output?.write(data)
        output?.flush()
    }

    @Synchronized
    fun disconnect() {
        try {
            output?.close()
        } catch (_: Exception) {
        }

        try {
            socket?.close()
        } catch (_: Exception) {
        }

        output = null
        socket = null
    }
}
