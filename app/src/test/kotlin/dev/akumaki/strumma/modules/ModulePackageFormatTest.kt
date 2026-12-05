/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.modules

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModulePackageFormatTest {
    @Test
    fun `strumma identifiers are accepted`() {
        assertTrue(ModulePackageFormat.isSupportedFormat("strumma.module"))
        assertTrue(ModulePackageFormat.isSupportedRuntime("strumma"))
    }

    @Test
    fun `packages built before the rename keep loading`() {
        assertTrue(ModulePackageFormat.isSupportedFormat("archivetune.module"))
        assertTrue(ModulePackageFormat.isSupportedRuntime("archivetune"))
    }

    @Test
    fun `other identifiers are rejected`() {
        for (value in listOf("", "module", "Strumma.module", "strumma.module ", "strumma.modules", "other.module")) {
            assertFalse("format '$value'", ModulePackageFormat.isSupportedFormat(value))
        }
        for (value in listOf("", "Strumma", "extension", "node")) {
            assertFalse("runtime '$value'", ModulePackageFormat.isSupportedRuntime(value))
        }
    }
}
