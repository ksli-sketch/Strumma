/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.playback

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackWakeLockPolicyTest {
    @Test
    fun `the lock is renewed before its timeout ends`() {
        assertTrue(PlaybackWakeLockPolicy.TIMEOUT_MS > 0)
        assertTrue(PlaybackWakeLockPolicy.RENEW_INTERVAL_MS > 0)
        assertTrue(PlaybackWakeLockPolicy.RENEW_INTERVAL_MS * 2 <= PlaybackWakeLockPolicy.TIMEOUT_MS)
    }

    @Test
    fun `the lock is held only while playing with the setting on`() {
        assertTrue(PlaybackWakeLockPolicy.shouldHold(enabled = true, isPlaying = true))
        assertFalse(PlaybackWakeLockPolicy.shouldHold(enabled = true, isPlaying = false))
        assertFalse(PlaybackWakeLockPolicy.shouldHold(enabled = false, isPlaying = true))
        assertFalse(PlaybackWakeLockPolicy.shouldHold(enabled = false, isPlaying = false))
    }
}
