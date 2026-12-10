package com.sgu.fleetline.ui.cars

import com.sgu.fleetline.data.model.CarAvailabilityDto
import com.sgu.fleetline.data.model.CarDetailDto
import com.sgu.fleetline.data.model.QuoteDto
import com.sgu.fleetline.data.model.QuoteLineDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the `GET /cars/{id}` -> [Car] mapping rendered by the car details screen. */
class CarsDataTest {

    @Test
    fun `car detail maps every field the detail screen shows`() {
        val car = detailDto().toCar()

        assertEquals("2020", car.year?.toString())
        assertEquals("Automatic", car.transmission)
        assertEquals("Petrol", car.fuelType)
        assertEquals("White", car.color)
        assertEquals("5 seats", car.seats)
        assertEquals("SUV", car.category)
        assertEquals("B 1234 C", car.plate)
        assertEquals(100_000L, car.dailyPrice ?: -1L)
        assertEquals(10_000_000L, car.depositAmount ?: -1L)
        assertTrue(car.available)
        assertEquals(true, car.driverAvailable)

        val quote = requireNotNull(car.quote)
        assertEquals(2, quote.days)
        assertTrue(quote.withDriver)
        assertEquals(700_000L, quote.rentalTotal)
        assertEquals(10_700_000L, quote.totalDue)
        assertEquals(3, quote.lines.size)
    }

    @Test
    fun `car detail without a rental window stays available without a quote`() {
        val car = CarDetailDto(id = 3, brand = "Honda", model = "City").toCar()

        assertTrue(car.available)
        assertNull(car.driverAvailable)
        assertNull(car.quote)
        assertNull(car.transmission)
        // Missing fields are blank so the UI can omit them entirely.
        assertEquals("", car.category)
    }

    @Test
    fun `transmission labels are normalised for display`() {
        assertEquals(
            "Manual",
            CarDetailDto(id = 4, brand = "Suzuki", model = "Ertiga", transmission = "manual")
                .toCar()
                .transmission,
        )
        assertEquals(
            "Automatic",
            CarDetailDto(id = 5, brand = "Toyota", model = "Avanza", transmission = "automatic")
                .toCar()
                .transmission,
        )
    }

    private fun detailDto(): CarDetailDto = CarDetailDto(
        id = 1,
        brand = "Toyota",
        model = "Innova",
        year = 2020,
        licensePlate = "B 1234 C",
        color = "White",
        seats = 5,
        size = "suv",
        fuelType = "petrol",
        transmission = "automatic",
        dailyPrice = 100_000,
        depositAmount = 10_000_000,
        photoUrl = "https://example.test/car.jpg",
        availability = CarAvailabilityDto(
            startDate = "2026-12-12T02:00:00.000Z",
            endDate = "2026-12-14T02:00:00.000Z",
            available = true,
            driverAvailable = true,
            quote = QuoteDto(
                days = 2,
                withDriver = true,
                dailyPrice = 100_000,
                rentalAmount = 200_000,
                driverFee = 500_000,
                depositAmount = 10_000_000,
                rentalTotal = 700_000,
                totalDue = 10_700_000,
                lines = listOf(
                    QuoteLineDto(id = "rental", label = "Rental (2 days)", amount = 200_000),
                    QuoteLineDto(id = "driver_fee", label = "Driver (2 days)", amount = 500_000),
                    QuoteLineDto(
                        id = "deposit",
                        label = "Refundable deposit",
                        amount = 10_000_000,
                        refundable = true,
                    ),
                ),
            ),
        ),
    )
}
