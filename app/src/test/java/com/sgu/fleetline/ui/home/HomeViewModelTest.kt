package com.sgu.fleetline.ui.home

import com.sgu.fleetline.ui.bookings.BookingsRepository
import com.sgu.fleetline.ui.cars.CarsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/** Guards the ids Home now passes to navigation instead of hardcoding them. */
class HomeViewModelTest {

    @Test
    fun `featured car id resolves in the fleet repository`() {
        val state = HomeViewModel().state.value
        assertNotNull(CarsRepository.carById(state.featuredCar.id))
    }

    @Test
    fun `upcoming booking id resolves in the bookings repository`() {
        val bookingId = requireNotNull(HomeViewModel().state.value.upcomingBooking).id
        val booking = BookingsRepository.bookingById(bookingId)
        assertNotNull(booking)
        assertEquals("#BK-2096", booking?.reference)
    }
}
