package com.rasijyothi.engine

/**
 * The calendar years for which Nakshatra produces Panchangam, transit and prediction output
 * (locked product decision: 2027–2076).
 *
 * This is the product window only. Birth charts need earlier dates (births from 1900 onward);
 * the ephemeris range that supports them is decided and documented in M2 (docs/ACCURACY.md).
 */
object CoverageYears {
    const val FIRST: Int = 2027
    const val LAST: Int = 2076

    val range: IntRange = FIRST..LAST

    /** Number of whole calendar years covered (inclusive). */
    val count: Int get() = LAST - FIRST + 1

    fun contains(year: Int): Boolean = year in range
}
