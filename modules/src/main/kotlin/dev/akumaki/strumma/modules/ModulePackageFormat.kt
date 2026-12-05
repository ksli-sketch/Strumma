/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.modules

/**
 * Identifiers a `.arch` module manifest uses to declare its package format and script runtime.
 *
 * Strumma writes and documents the `strumma` identifiers. It also accepts the identifiers of the format Strumma
 * was derived from, so modules that were packaged before the rename keep loading. Those legacy values are data
 * that already-published packages contain; they are not shown anywhere in the app.
 */
object ModulePackageFormat {
    const val FORMAT = "strumma.module"
    const val RUNTIME = "strumma"

    const val LEGACY_FORMAT = "archivetune.module"
    const val LEGACY_RUNTIME = "archivetune"

    fun isSupportedFormat(value: String): Boolean = value == FORMAT || value == LEGACY_FORMAT

    fun isSupportedRuntime(value: String): Boolean = value == RUNTIME || value == LEGACY_RUNTIME
}
