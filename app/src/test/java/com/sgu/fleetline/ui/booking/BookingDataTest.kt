package com.sgu.fleetline.ui.booking

import com.sgu.fleetline.ui.cars.BrowseCarsCriteria
import com.sgu.fleetline.ui.cars.Car
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the Browse window -> booking draft hand-off used by "Rent this car". */
class BookingDataTest {

    private val criteria = BrowseCarsCriteria(
        startDate = LocalDate.of(2026, 12, 12),
        endDate = LocalDate.of(2026, 12, 14),
        withDriver = true,
    )

    @Test
    fun `criteria converts to booking dates at the browse pick-up time`() {
        val dates = criteria.toBookingDates()

        assertEquals(LocalDate.of(2026, 12, 12), dates.startDate)
        assertEquals(LocalTime.of(9, 0), dates.startTime)
        assertEquals(LocalDate.of(2026, 12, 14), dates.endDate)
        assertEquals(LocalTime.of(9, 0), dates.endTime)
        assertTrue(dates.isValid)
    }

    @Test
    fun `draft saved from a criteria keeps the window and car id`() {
        val car = Car(
            id = "42",
            apiId = 42,
            model = "Toyota Innova",
            specs = "5 seats",
            plate = "B 1234 C",
            color = "White",
            fuelType = "Petrol",
            seats = "5 seats",
            category = "MPV",
        )

        val draft = BookingStore.saveDraft(
            car = car,
            dates = criteria.toBookingDates(),
            withDriver = criteria.withDriver,
        )

        assertEquals("42", draft.bookingId)
        assertTrue(draft.withDriver)
        assertEquals(criteria.start, draft.dates.start)
        assertEquals(criteria.end, draft.dates.end)
    }
}
