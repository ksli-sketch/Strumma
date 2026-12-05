/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedDialPinsTest {
    private fun songs(count: Int): List<SpeedDialPin> = (1..count).map { SpeedDialPin(SpeedDialPinType.SONG, "song$it") }

    @Test
    fun pinningWhenFullKeepsTheNewPinAndEvictsTheOldest() {
        val full = songs(25)
        val album = SpeedDialPin(SpeedDialPinType.ALBUM, "album1")

        val updated = toggleSpeedDialPin(full, album)

        assertEquals(25, updated.size)
        assertEquals(album, updated.last())
        assertFalse(full.first() in updated)
        assertEquals(full.drop(1), updated.dropLast(1))
    }

    @Test
    fun pinningBelowCapacityAppendsThePin() {
        val pins = songs(3)
        val playlist = SpeedDialPin(SpeedDialPinType.PLAYLIST, "VL123")

        assertEquals(pins + playlist, toggleSpeedDialPin(pins, playlist))
    }

    @Test
    fun togglingAnExistingPinRemovesIt() {
        val pins = songs(3)

        val updated = toggleSpeedDialPin(pins, SpeedDialPin(SpeedDialPinType.SONG, "song2"))

        assertEquals(listOf("song1", "song3"), updated.map { it.id })
    }

    @Test
    fun pinsSurviveSerializationRoundTrip() {
        val pins =
            listOf(
                SpeedDialPin(SpeedDialPinType.SONG, "abc"),
                SpeedDialPin(SpeedDialPinType.ARTIST, "UC1"),
                SpeedDialPin(SpeedDialPinType.ALBUM, "MPRE1"),
            )

        assertEquals(pins, parseSpeedDialPins(serializeSpeedDialPins(pins)))
        assertTrue(parseSpeedDialPins(" , album: ,unknown:1").isEmpty())
    }
}
