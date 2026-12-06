/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.together

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Opening a strumma://together link joins the session straight away over plain ws://. Links used to accept any
 * host, so a link on a web page could make the app connect to a server on the internet and hand it the queue.
 */
class TogetherLinkTest {
    private val localHosts =
        listOf(
            "10.0.0.2",
            "172.16.4.1",
            "172.31.255.254",
            "192.168.0.10",
            "169.254.12.3",
            "100.64.0.1",
            "100.127.255.1",
            "127.0.0.1",
        )

    private val otherHosts =
        listOf(
            "8.8.8.8",
            "1.1.1.1",
            "172.15.255.255",
            "172.32.0.1",
            "192.169.0.1",
            "169.253.0.1",
            "100.63.255.255",
            "100.128.0.1",
            "11.0.0.1",
            "example.com",
            "together.example.com",
            "localhost",
            "192.168.1.256",
            "192.168.1",
            "192.168.1.1.5",
            "192.168.01.1",
            "0x7f.0.0.1",
            "-10.0.0.1",
            "10.0.0.-1",
            "[::1]",
        )

    @Test
    fun `a link shared by a host on the local network decodes`() {
        val joinInfo = TogetherJoinInfo(host = "192.168.1.23", port = 47123, sessionId = "session-id", sessionKey = "session-key")

        assertEquals(joinInfo, TogetherLink.decode(TogetherLink.encode(joinInfo)))
        assertEquals("ws://192.168.1.23:47123/together", joinInfo.toWebSocketUrl())
    }

    @Test
    fun `local network hosts are accepted in every link form`() {
        for (host in localHosts) {
            assertTrue(host, TogetherLink.isLocalNetworkAddress(host))
            assertEquals(host, TogetherLink.decode("strumma://together?host=$host&port=47123&sid=s&key=k")?.host)
            assertEquals(host, TogetherLink.decode("ws://$host:47123/together?sid=s&key=k")?.host)
            assertEquals(host, TogetherLink.decode("$host|47123|s|k")?.host)
        }
    }

    @Test
    fun `hosts outside the local network are refused in every link form`() {
        // In a query string "+" is a space, so this one is only checked as a host.
        assertFalse(TogetherLink.isLocalNetworkAddress("+10.0.0.1"))
        for (host in otherHosts) {
            assertFalse(host, TogetherLink.isLocalNetworkAddress(host))
            assertNull(host, TogetherLink.decode("strumma://together?host=$host&port=47123&sid=s&key=k"))
            assertNull(host, TogetherLink.decode("ws://$host:47123/together?sid=s&key=k"))
            assertNull(host, TogetherLink.decode("wss://$host/together?sid=s&key=k"))
            assertNull(host, TogetherLink.decode("$host|47123|s|k"))
        }
    }
}
