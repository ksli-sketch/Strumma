/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.modules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ModuleOptionValueTest {
    @Test
    fun `an option object without a value is an invalid manifest`() {
        val error = assertThrows(ModuleException::class.java) { declaredOptionValue(null) }
        assertEquals(ModuleFailure.INVALID_DOCUMENT, error.failure)
    }

    @Test
    fun `declared option values are kept`() {
        assertEquals("high", declaredOptionValue("high"))
        assertEquals(320, declaredOptionValue(320))
        assertEquals(false, declaredOptionValue(false))
    }
}
