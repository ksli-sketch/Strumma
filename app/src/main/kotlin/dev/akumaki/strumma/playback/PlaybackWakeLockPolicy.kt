/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.playback

/**
 * The optional playback wake lock ("keep the CPU awake while playing").
 *
 * The lock is always taken with [TIMEOUT_MS], so a missed release cannot keep the device awake indefinitely, and it is
 * renewed every [RENEW_INTERVAL_MS] while playback continues, well before the timeout ends.
 */
internal object PlaybackWakeLockPolicy {
    const val TIMEOUT_MS: Long = 10 * 60 * 1000L
    const val RENEW_INTERVAL_MS: Long = 5 * 60 * 1000L

    fun shouldHold(
        enabled: Boolean,
        isPlaying: Boolean,
    ): Boolean = enabled && isPlaying
}
