package com.sgu.fleetline.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Covers the bottom-bar visibility and selection policy. */
class NavigationPolicyTest {

    @Test
    fun `bottom bar is hidden on every auth route`() {
        authRoutes.forEach { route ->
            assertFalse("$route must hide the bottom bar", showsBottomBar(route))
        }
        assertFalse(showsBottomBar(null))
    }

    @Test
    fun `bottom bar is shown on every signed-in route`() {
        val signedInRoutes = listOf(
            NavRoutes.HOME,
            NavRoutes.BROWSE_CARS,
            NavRoutes.CAR_DETAILS,
            NavRoutes.REVIEW_BOOKING,
            NavRoutes.BOOKING_CONFIRMED,
            NavRoutes.BOOKINGS_UPCOMING,
            NavRoutes.BOOKINGS_ACTIVE,
            NavRoutes.BOOKINGS_PAST,
            NavRoutes.BOOKING_DETAILS,
            NavRoutes.BOOKING_CANCELLED,
            NavRoutes.CANCELLED_BOOKING_DETAILS,
            NavRoutes.PROFILE,
            NavRoutes.DRIVING_LICENCE,
            NavRoutes.ADD_DRIVING_LICENCE,
            NavRoutes.UPDATE_DRIVING_LICENCE,
            NavRoutes.LICENCE_SAVED,
            NavRoutes.IDENTITY_DOCUMENT,
            NavRoutes.ADD_IDENTITY_DOCUMENT,
        )
        signedInRoutes.forEach { route ->
            assertTrue("$route must show the bottom bar", showsBottomBar(route))
        }
    }

    @Test
    fun `selected tab follows the current route`() {
        assertEquals(MainTab.Home, mainTabForRoute(NavRoutes.HOME))

        assertEquals(MainTab.Browse, mainTabForRoute(NavRoutes.BROWSE_CARS))
        assertEquals(MainTab.Browse, mainTabForRoute(NavRoutes.CAR_DETAILS))
        assertEquals(MainTab.Browse, mainTabForRoute(NavRoutes.REVIEW_BOOKING))
        assertEquals(MainTab.Browse, mainTabForRoute(NavRoutes.BOOKING_CONFIRMED))

        assertEquals(MainTab.Bookings, mainTabForRoute(NavRoutes.BOOKINGS_UPCOMING))
        assertEquals(MainTab.Bookings, mainTabForRoute(NavRoutes.BOOKINGS_ACTIVE))
        assertEquals(MainTab.Bookings, mainTabForRoute(NavRoutes.BOOKINGS_PAST))
        assertEquals(MainTab.Bookings, mainTabForRoute(NavRoutes.BOOKING_DETAILS))
        assertEquals(MainTab.Bookings, mainTabForRoute(NavRoutes.BOOKING_CANCELLED))
        assertEquals(MainTab.Bookings, mainTabForRoute(NavRoutes.CANCELLED_BOOKING_DETAILS))

        assertEquals(MainTab.Profile, mainTabForRoute(NavRoutes.PROFILE))
        assertEquals(MainTab.Profile, mainTabForRoute(NavRoutes.LICENCE_SAVED))

        assertNull(mainTabForRoute(NavRoutes.LOGIN))
        assertNull(mainTabForRoute(null))
    }

    @Test
    fun `every route in a tab set belongs to that tab`() {
        browseTabRoutes.forEach { assertEquals(MainTab.Browse, mainTabForRoute(it)) }
        bookingTabRoutes.forEach { assertEquals(MainTab.Bookings, mainTabForRoute(it)) }
        profileTabRoutes.forEach { assertEquals(MainTab.Profile, mainTabForRoute(it)) }
    }

    @Test
    fun `tapping the current tab does not navigate again`() {
        assertFalse(shouldNavigateToTab(NavRoutes.HOME, NavRoutes.HOME))
        assertFalse(
            shouldNavigateToTab(NavRoutes.BOOKINGS_UPCOMING, NavRoutes.BOOKINGS_UPCOMING),
        )
        assertTrue(shouldNavigateToTab(NavRoutes.CAR_DETAILS, NavRoutes.BROWSE_CARS))
        assertTrue(shouldNavigateToTab(NavRoutes.HOME, NavRoutes.PROFILE))
    }

    @Test
    fun `logout clears every stateful tab root`() {
        assertTrue(NavRoutes.BROWSE_CARS in logoutResetRoutes)
        assertTrue(NavRoutes.BOOKINGS_UPCOMING in logoutResetRoutes)
        assertTrue(NavRoutes.BOOKINGS_ACTIVE in logoutResetRoutes)
        assertTrue(NavRoutes.BOOKINGS_PAST in logoutResetRoutes)
        assertTrue(NavRoutes.PROFILE in logoutResetRoutes)
        logoutResetRoutes.forEach { route ->
            assertTrue("$route must belong to a signed-in tab", showsBottomBar(route))
        }
    }
}
