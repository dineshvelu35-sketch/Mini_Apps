// pure-kotlin test: runs on a plain JVM (sandbox) and under Gradle.
package com.rasijyothi.app.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TopLevelRouteTest {

    @Test
    fun fiveTabsInLockedOrder() {
        assertEquals(
            listOf("home", "horoscope", "panchangam", "jathagam", "more"),
            TopLevelRoute.entries.map { it.route },
        )
        assertEquals(TopLevelRoute.HOME, TopLevelRoute.START)
    }

    @Test
    fun routesAreUnique() {
        val routes = TopLevelRoute.entries.map { it.route }
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun onlyUnbuiltTabsCarryAMilestone() {
        assertNull(TopLevelRoute.HOME.milestone)
        assertNull(TopLevelRoute.MORE.milestone)
        assertEquals("M4", TopLevelRoute.HOROSCOPE.milestone)
        assertEquals("M2", TopLevelRoute.PANCHANGAM.milestone)
        assertEquals("M5", TopLevelRoute.JATHAGAM.milestone)
    }
}
