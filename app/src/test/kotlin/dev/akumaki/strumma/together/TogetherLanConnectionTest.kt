/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.together

import io.ktor.websocket.CloseReason
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.internal.OkHttpInternalApi
import okhttp3.internal.platform.Platform
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.IOException
import java.net.ConnectException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.net.SocketTimeoutException
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.Base64

/**
 * Listen Together on the local network, with a real host and guest on localhost.
 *
 * Guests used to connect through OkHttp, which on Android refuses the host's plain ws:// address because the app's
 * network security policy forbids cleartext, so no guest could join. The host also accepted frames of any size from
 * any device on the network before checking the session key, and waited forever for a hello.
 *
 * OkHttp's Platform is internal API; it is the only way to give OkHttp Android's cleartext policy on the JVM.
 */
@OptIn(OkHttpInternalApi::class)
class TogetherLanConnectionTest {
    private val sessionId = "6f1f5a52-3f43-4c6e-9d4b-0f8f6a1c2b3d"
    private val sessionKey = "b0d4e8a2-6c1e-4f5a-8b9c-3d2e1f0a9b8c"

    private lateinit var scope: CoroutineScope
    private val servers = mutableListOf<TogetherServer>()

    // What Android's network security policy does to OkHttp when cleartext is not permitted.
    private class CleartextRefusingPlatform : Platform() {
        override fun isCleartextTrafficPermitted(hostname: String): Boolean = false
    }

    private class ServerFrame(
        val opcode: Int,
        val payload: ByteArray,
    )

    @Before
    fun setUp() {
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }

    @After
    fun tearDown() {
        runBlocking { servers.forEach { it.stop() } }
        scope.cancel()
    }

    private fun startServer(helloTimeoutMillis: Long = TogetherFrameLimits.HelloTimeoutMillis): Pair<TogetherServer, Int> {
        val port = ServerSocket(0).use { it.localPort }
        val server =
            TogetherServer(
                scope = scope,
                sessionId = sessionId,
                sessionKey = sessionKey,
                hostDisplayName = "Host",
                initialSettings = TogetherRoomSettings(),
                helloTimeoutMillis = helloTimeoutMillis,
            )
        runBlocking { server.start(port) }
        servers += server
        return server to port
    }

    private fun connectWhenListening(port: Int): Socket {
        val deadline = System.currentTimeMillis() + 5_000
        while (true) {
            try {
                return Socket("127.0.0.1", port).apply { soTimeout = 5_000 }
            } catch (e: ConnectException) {
                if (System.currentTimeMillis() > deadline) throw e
                Thread.sleep(50)
            }
        }
    }

    // The status line and headers of an HTTP request or response, up to the blank line.
    private fun Socket.readHttpHead(): String {
        val head = StringBuilder()
        val input = getInputStream()
        while (!head.endsWith("\r\n\r\n")) {
            val byte = input.read()
            if (byte < 0) fail("The connection closed during the upgrade: $head")
            head.append(byte.toChar())
        }
        return head.toString()
    }

    private fun webSocketAccept(key: String): String =
        Base64.getEncoder().encodeToString(
            MessageDigest
                .getInstance("SHA-1")
                .digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").toByteArray(Charsets.US_ASCII)),
        )

    private fun openWebSocket(port: Int): Socket {
        val socket = connectWhenListening(port)
        val request =
            "GET /together HTTP/1.1\r\n" +
                "Host: 127.0.0.1:$port\r\n" +
                "Upgrade: websocket\r\n" +
                "Connection: Upgrade\r\n" +
                "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n" +
                "Sec-WebSocket-Version: 13\r\n\r\n"
        socket.getOutputStream().apply {
            write(request.toByteArray(Charsets.US_ASCII))
            flush()
        }
        val response = socket.readHttpHead()
        assertTrue(response, response.startsWith("HTTP/1.1 101"))
        return socket
    }

    // Frames from a client are masked.
    private fun Socket.sendText(text: String) {
        val payload = text.toByteArray(Charsets.UTF_8)
        val mask = byteArrayOf(0x1d, 0x2c, 0x3b, 0x4a)
        val frame = ByteArrayOutputStream()
        frame.write(0x81)
        when {
            payload.size < 126 -> {
                frame.write(0x80 or payload.size)
            }

            payload.size <= 0xFFFF -> {
                frame.write(0x80 or 126)
                frame.write(payload.size shr 8)
                frame.write(payload.size and 0xFF)
            }

            else -> {
                frame.write(0x80 or 127)
                frame.write(ByteBuffer.allocate(8).putLong(payload.size.toLong()).array())
            }
        }
        frame.write(mask)
        payload.forEachIndexed { index, byte -> frame.write(byte.toInt() xor mask[index % 4].toInt()) }
        getOutputStream().apply {
            write(frame.toByteArray())
            flush()
        }
    }

    private fun Socket.readFrame(): ServerFrame? {
        val input = DataInputStream(getInputStream())
        val first = input.read()
        if (first < 0) return null
        val length =
            when (val shortLength = input.readUnsignedByte() and 0x7F) {
                126 -> input.readUnsignedShort().toLong()
                127 -> input.readLong()
                else -> shortLength.toLong()
            }
        val payload = ByteArray(length.toInt())
        input.readFully(payload)
        return ServerFrame(opcode = first and 0x0F, payload = payload)
    }

    // The code of the close frame the host sends, or null if it drops the connection without one.
    private fun Socket.readCloseCode(): Int? {
        while (true) {
            val frame = readFrame() ?: return null
            if (frame.opcode == 0x8) {
                return ((frame.payload[0].toInt() and 0xFF) shl 8) or (frame.payload[1].toInt() and 0xFF)
            }
        }
    }

    private fun helloJson(): String =
        TogetherJson.json.encodeToString(
            TogetherMessage.serializer(),
            ClientHello(
                protocolVersion = TogetherProtocolVersion,
                sessionId = sessionId,
                sessionKey = sessionKey,
                clientId = "test-guest",
                displayName = "Guest",
            ),
        )

    @Test
    fun `a guest joins a LAN host where the platform refuses cleartext traffic`() {
        val (_, port) = startServer()
        connectWhenListening(port).close()
        Platform.resetForTests(CleartextRefusingPlatform())
        val client = TogetherClient(scope, clientId = "test-guest")
        try {
            runBlocking {
                val welcome =
                    async(start = CoroutineStart.UNDISPATCHED) {
                        client.events
                            .mapNotNull { event ->
                                when (event) {
                                    is TogetherClientEvent.Welcome -> event.welcome
                                    is TogetherClientEvent.Error -> throw AssertionError(event.message, event.throwable)
                                    else -> null
                                }
                            }.first()
                    }

                client.connect(TogetherJoinInfo("127.0.0.1", port, sessionId, sessionKey), displayName = "Guest")

                val received = withTimeout(15_000) { welcome.await() }
                assertEquals(sessionId, received.sessionId)
                assertTrue(received.participantId.isNotBlank())
                assertEquals(TogetherClientState.Connected(TogetherJoinInfo("127.0.0.1", port, sessionId, sessionKey)), client.state.value)
            }
        } finally {
            runBlocking { client.close() }
            Platform.resetForTests()
        }
    }

    @Test
    fun `a guest never connects to a host outside the local network`() {
        val client = TogetherClient(scope, clientId = "test-guest")
        try {
            runBlocking {
                val error =
                    async(start = CoroutineStart.UNDISPATCHED) {
                        client.events.mapNotNull { it as? TogetherClientEvent.Error }.first()
                    }

                client.connect(TogetherJoinInfo("8.8.8.8", 80, sessionId, sessionKey), displayName = "Guest")

                val failure = withTimeout(5_000) { error.await() }
                assertTrue(failure.throwable.toString(), failure.throwable is IllegalArgumentException)
            }
        } finally {
            runBlocking { client.close() }
        }
    }

    @Test
    fun `a guest stopped while the host has not answered yet never joins`() {
        ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { listener ->
            listener.soTimeout = 10_000
            val client = TogetherClient(scope, clientId = "test-guest")
            try {
                client.connect(TogetherJoinInfo("127.0.0.1", listener.localPort, sessionId, sessionKey), displayName = "Guest")

                listener.accept().use { socket ->
                    socket.soTimeout = 5_000
                    val request = socket.readHttpHead()
                    val key = checkNotNull(Regex("(?im)^Sec-WebSocket-Key:\\s*(\\S+)").find(request)) { request }.groupValues[1]

                    // Listen Together is stopped while the guest still waits for the upgrade.
                    runBlocking { withTimeout(10_000) { client.close() } }

                    // The host answers late. A guest that was stopped must not finish joining and send its hello.
                    val upgrade =
                        "HTTP/1.1 101 Switching Protocols\r\n" +
                            "Upgrade: websocket\r\n" +
                            "Connection: Upgrade\r\n" +
                            "Sec-WebSocket-Accept: ${webSocketAccept(key)}\r\n\r\n"
                    try {
                        socket.getOutputStream().apply {
                            write(upgrade.toByteArray(Charsets.US_ASCII))
                            flush()
                        }
                    } catch (_: IOException) {
                        // The guest already closed the connection.
                    }

                    val next =
                        try {
                            socket.getInputStream().read()
                        } catch (_: SocketTimeoutException) {
                            throw AssertionError("The stopped guest kept its connection to the host open")
                        } catch (_: SocketException) {
                            -1
                        }
                    assertEquals("The stopped guest sent a frame to the host", -1, next)
                }
            } finally {
                runBlocking { client.close() }
            }
        }
    }

    @Test
    fun `the host refuses a first frame larger than a hello without waiting for its payload`() {
        val (_, port) = startServer()
        openWebSocket(port).use { socket ->
            // A text frame header announcing 64 MiB. The payload never follows.
            val header =
                ByteBuffer
                    .allocate(14)
                    .put(0x81.toByte())
                    .put((0x80 or 127).toByte())
                    .putLong(64L * 1024 * 1024)
                    .putInt(0x1d2c3b4a)
                    .array()
            socket.getOutputStream().apply {
                write(header)
                flush()
            }

            assertEquals(CloseReason.Codes.TOO_BIG.code.toInt(), socket.readCloseCode())
        }
    }

    @Test
    fun `the host closes a connection that does not say hello in time`() {
        val (_, port) = startServer(helloTimeoutMillis = 300)
        openWebSocket(port).use { socket ->
            assertEquals(CloseReason.Codes.CANNOT_ACCEPT.code.toInt(), socket.readCloseCode())
        }
    }

    @Test
    fun `a guest that joined may send frames larger than a hello`() {
        val (server, port) = startServer()
        val events = Channel<TogetherServerEvent>(Channel.UNLIMITED)
        server.onEvent = { events.trySend(it) }

        openWebSocket(port).use { socket ->
            socket.sendText(helloJson())
            val welcome = checkNotNull(socket.readFrame()) { "The host sent no welcome" }
            val decoded = TogetherJson.json.decodeFromString(TogetherMessage.serializer(), welcome.payload.decodeToString())
            assertTrue(decoded.toString(), decoded is ServerWelcome)

            // Larger than a hello may be, smaller than a room state may be. It is not a message, so the host reports
            // that it could not decode it, which shows the frame arrived whole.
            socket.sendText("x".repeat((TogetherFrameLimits.BeforeJoin * 4).toInt()))

            val error =
                runBlocking {
                    withTimeout(10_000) { events.receiveAsFlow().filterIsInstance<TogetherServerEvent.Error>().first() }
                }
            assertEquals("Failed to decode message", error.message)
        }
    }
}
