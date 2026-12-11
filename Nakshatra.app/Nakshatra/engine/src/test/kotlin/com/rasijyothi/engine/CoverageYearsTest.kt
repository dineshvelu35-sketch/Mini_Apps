package com.rasijyothi.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoverageYearsTest {

    @Test
    fun coversExactlyFiftyYears() {
        assertEquals(50, CoverageYears.count)
        assertEquals(2027, CoverageYears.range.first)
        assertEquals(2076, CoverageYears.range.last)
    }

    @Test
    fun boundariesAreInclusive() {
        assertTrue(CoverageYears.contains(2027))
        assertTrue(CoverageYears.contains(2076))
        assertFalse(CoverageYears.contains(2026))
        assertFalse(CoverageYears.contains(2077))
    }
}
