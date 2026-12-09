package com.sgu.fleetline.ui.cancel

import com.sgu.fleetline.ui.bookings.BookingsRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Regression tests for the car-id cancellation bug: cancelling one rental must
 * not hide other bookings for the same car, and unknown ids must not turn into
 * fabricated cancellations.
 */
class CancelledBookingStoreTest {

    @Before
    fun setUp() {
        CancelledBookingStore.clear()
    }

    @After
    fun tearDown() {
        CancelledBookingStore.clear()
    }

    @Test
    fun `cancelling one booking leaves the other bookings for the same car visible`() {
        // BK-2096 and BK-2048 are both Innovas (same car id).
        assertNotNull(CancelledBookingStore.cancel("BK-2096"))

        val visible = BookingsRepository.bookings.filter {
            !CancelledBookingStore.isCancelled(it.bookingId)
        }

        assertFalse(visible.any { it.bookingId == "BK-2096" })
        assertTrue(visible.any { it.bookingId == "BK-2048" })
    }

    @Test
    fun `cancellation state is scoped to the booking id`() {
        CancelledBookingStore.cancel("BK-2096")

        assertTrue(CancelledBookingStore.isCancelled("BK-2096"))
        assertFalse(CancelledBookingStore.isCancelled("BK-2048"))
        assertNull(CancelledBookingStore.cancelledFor("BK-2048"))
    }

    @Test
    fun `snapshot uses the cancelled booking's own dates and car`() {
        val upcoming = CancelledBookingStore.resolve("BK-2096")
        val active = CancelledBookingStore.resolve("BK-2048")

        assertNotNull(upcoming)
        assertNotNull(active)
        assertEquals("#BK-2096", upcoming!!.reference)
        assertEquals("#BK-2048", active!!.reference)
        assertEquals("innova", upcoming.car.id)
        assertEquals("innova", active.car.id)
        // The two Innova rentals must not collapse into one snapshot.
        assertTrue(upcoming.dates.startDate != active.dates.startDate)
    }

    @Test
    fun `unknown bookings are not turned into fake cancellations`() {
        assertNull(CancelledBookingStore.resolve("BK-0000"))
        assertNull(CancelledBookingStore.cancel("BK-0000"))
        assertFalse(CancelledBookingStore.isCancelled("BK-0000"))
        assertNull(CancelledBookingStore.cancelledFor("BK-0000"))
    }

    @Test
    fun `cancelled details are only available after cancelling`() {
        assertNull(CancelledBookingStore.cancelledFor("BK-2096"))

        val snapshot = CancelledBookingStore.cancel("BK-2096")

        assertNotNull(snapshot)
        assertEquals(snapshot, CancelledBookingStore.cancelledFor("BK-2096"))
    }
}
