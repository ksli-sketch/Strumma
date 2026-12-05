/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.akumaki.strumma.utils

import java.math.BigInteger

/** A semantic version read from a release tag, release name or the app's version name. */
internal data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val preRelease: List<PreReleaseIdentifier>,
) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        val majorCompare = major.compareTo(other.major)
        if (majorCompare != 0) return majorCompare
        val minorCompare = minor.compareTo(other.minor)
        if (minorCompare != 0) return minorCompare
        val patchCompare = patch.compareTo(other.patch)
        if (patchCompare != 0) return patchCompare

        val thisIsStable = preRelease.isEmpty()
        val otherIsStable = other.preRelease.isEmpty()
        if (thisIsStable && !otherIsStable) return 1
        if (!thisIsStable && otherIsStable) return -1

        val maxIndex = minOf(preRelease.size, other.preRelease.size)
        for (i in 0 until maxIndex) {
            val c = preRelease[i].compareTo(other.preRelease[i])
            if (c != 0) return c
        }
        return preRelease.size.compareTo(other.preRelease.size)
    }

    fun normalizedName(): String =
        if (preRelease.isEmpty()) {
            "$major.$minor.$patch"
        } else {
            "$major.$minor.$patch-" + preRelease.joinToString(".") { it.raw }
        }
}

internal sealed interface PreReleaseIdentifier : Comparable<PreReleaseIdentifier> {
    val raw: String
}

/**
 * A numeric pre-release identifier. Release tags come from the network and SemVer puts no limit on the number of
 * digits, so the value is held as a [BigInteger] rather than a Long, which would overflow past 19 digits.
 */
internal data class NumericIdentifier(
    override val raw: String,
    val value: BigInteger,
) : PreReleaseIdentifier {
    override fun compareTo(other: PreReleaseIdentifier): Int =
        when (other) {
            is NumericIdentifier -> value.compareTo(other.value)
            is AlphaIdentifier -> -1
        }
}

internal data class AlphaIdentifier(
    override val raw: String,
) : PreReleaseIdentifier {
    override fun compareTo(other: PreReleaseIdentifier): Int =
        when (other) {
            is NumericIdentifier -> 1
            is AlphaIdentifier -> raw.compareTo(other.raw)
        }
}

private val semVerRegex =
    Regex("""(?i)\bv?(\d+)\.(\d+)\.(\d+)(?:-([0-9A-Za-z.-]+))?(?:\+[0-9A-Za-z.-]+)?\b""")

internal fun parseSemVerOrNull(text: String): SemVer? {
    val match = semVerRegex.find(text) ?: return null
    val major = match.groupValues.getOrNull(1)?.toIntOrNull() ?: return null
    val minor = match.groupValues.getOrNull(2)?.toIntOrNull() ?: return null
    val patch = match.groupValues.getOrNull(3)?.toIntOrNull() ?: return null
    val preReleaseText = match.groupValues.getOrNull(4)?.takeIf { it.isNotBlank() }
    val preRelease =
        preReleaseText
            ?.split('.')
            ?.filter { it.isNotBlank() }
            ?.map { identifier ->
                if (identifier.all { it in '0'..'9' }) {
                    NumericIdentifier(raw = identifier, value = BigInteger(identifier))
                } else {
                    AlphaIdentifier(raw = identifier)
                }
            }
            ?: emptyList()
    return SemVer(
        major = major,
        minor = minor,
        patch = patch,
        preRelease = preRelease,
    )
}
