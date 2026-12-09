package com.sgu.fleetline.ui.navigation

import java.net.URLDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Covers the route builders and the id arguments they produce. */
class NavRoutesTest {

    @Test
    fun `builders replace their placeholders with the argument`() {
        assertEquals("car_details/innova", NavRoutes.carDetails("innova"))
        assertEquals("rental_dates/innova", NavRoutes.rentalDates("innova"))
        assertEquals("review_booking/BK-2096", NavRoutes.reviewBooking("BK-2096"))
        assertEquals("booking_confirmed/BK-2096", NavRoutes.bookingConfirmed("BK-2096"))
        assertEquals("booking_details/BK-2096", NavRoutes.bookingDetails("BK-2096"))
        assertEquals("booking_cancelled/BK-2096", NavRoutes.bookingCancelled("BK-2096"))
        assertEquals(
            "cancelled_booking_details/BK-2096",
            NavRoutes.cancelledBookingDetails("BK-2096"),
        )
    }

    @Test
    fun `built routes leave no placeholder tokens`() {
        val routes = listOf(
            NavRoutes.carDetails("innova"),
            NavRoutes.rentalDates("innova"),
            NavRoutes.reviewBooking("BK-2096"),
            NavRoutes.bookingConfirmed("BK-2096"),
            NavRoutes.bookingDetails("BK-2096"),
            NavRoutes.bookingCancelled("BK-2096"),
            NavRoutes.cancelledBookingDetails("BK-2096"),
            NavRoutes.resetEmailSent("priya.sharma@example.com"),
        )
        routes.forEach { route ->
            assertFalse("$route still contains a placeholder", route.contains("{"))
        }
    }

    @Test
    fun `reset email route carries the typed address`() {
        val email = "priya.sharma+test@example.com"
        val route = NavRoutes.resetEmailSent(email)
        assertTrue(route.startsWith("reset_email_sent?email="))
        assertEquals(email, URLDecoder.decode(route.substringAfter("?email="), "UTF-8"))
    }

    @Test
    fun `cancelled routes are driven by the booking id`() {
        assertTrue(NavRoutes.BOOKING_CANCELLED.startsWith("booking_cancelled/"))
        assertTrue(NavRoutes.CANCELLED_BOOKING_DETAILS.startsWith("cancelled_booking_details/"))
        assertTrue(NavRoutes.BOOKING_CANCELLED.contains("{bookingId}"))
        assertTrue(NavRoutes.CANCELLED_BOOKING_DETAILS.contains("{bookingId}"))
    }

    @Test
    fun `booking detail has a single route`() {
        // The status-specific variants were removed; details resolve by id.
        assertEquals("booking_details/{bookingId}", NavRoutes.BOOKING_DETAILS)
    }
}
