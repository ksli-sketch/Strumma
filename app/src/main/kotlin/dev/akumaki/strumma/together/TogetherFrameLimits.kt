/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.together

/**
 * Limits for Listen Together WebSocket connections on the local network.
 *
 * Ktor allocates a buffer of the size a frame header declares before the payload arrives, so without a limit one
 * header from any device on the network could make the app try to allocate gigabytes.
 */
internal object TogetherFrameLimits {
    /** Largest frame a connection may send before its hello is accepted. A hello holds ids, the key and a name. */
    const val BeforeJoin: Long = 64L * 1024

    /** Largest frame once a guest has joined. Room states list the whole queue, so this fits tens of thousands of tracks. */
    const val AfterJoin: Long = 16L * 1024 * 1024

    /** Time a new connection has to send its hello. Guests send it as soon as they connect. */
    const val HelloTimeoutMillis: Long = 10_000
}
