package com.nlevel.studentplanner.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NLevelDestinationTest {
    @Test
    fun bottomBarDestinations_containsPrimaryModulesIncludingProfile() {
        val bottomTabs = NLevelDestination.bottomBarDestinations
        assertEquals(
            listOf(
                NLevelDestination.DASHBOARD,
                NLevelDestination.TIMETABLE,
                NLevelDestination.TASKS,
                NLevelDestination.CALENDAR,
                NLevelDestination.STUDY,
                NLevelDestination.PROFILE
            ),
            bottomTabs
        )
    }

    @Test
    fun allDestinations_haveUniqueNonBlankRoutes() {
        val routes = NLevelDestination.entries.map { it.route }
        assertTrue(routes.all { it.isNotBlank() })
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun fromRoute_resolvesKnownRoutesAndReturnsNullForUnknown() {
        NLevelDestination.entries.forEach { destination ->
            assertEquals(destination, NLevelDestination.fromRoute(destination.route))
        }
        assertNull(NLevelDestination.fromRoute(null))
        assertNull(NLevelDestination.fromRoute("unknown_route"))
    }
}
