package com.sgu.fleetline.ui.bookings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sgu.fleetline.data.model.BookingCarDto
import com.sgu.fleetline.data.model.BookingDto
import com.sgu.fleetline.data.repo.FleetlineRepository
import com.sgu.fleetline.ui.booking.BookingDates
import com.sgu.fleetline.ui.booking.BookingFormat
import com.sgu.fleetline.ui.cars.Car
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.cars.carLine
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Tabs shown on the My bookings screen (mockups 13?15 and 27). */
enum class BookingsTab(val label: String) {
    Upcoming("Upcoming"),
    Active("Active"),
    Past("Past"),
}

/** Lifecycle state of a rental. */
enum class BookingStatus(val label: String) {
    Upcoming("Upcoming"),
    Active("Active"),
    Completed("Completed"),
    Cancelled("Cancelled"),
    Expired("Expired"),
}

/**
 * A booking shown in My bookings and Booking details.
 *
 * Car data always comes from [CarsRepository] so the booking list and the
 * car details screen stay in sync with the same fleet records.
 */
data class BookingRecord(
    val bookingId: String,
    val reference: String,
    val car: Car,
    val dates: BookingDates,
    val status: BookingStatus,
    val driverName: String,
    val driverPhone: String,
    val withDriver: Boolean = false,
    val depositStatus: String? = null,
) {
    val tab: BookingsTab
        get() = when (status) {
            BookingStatus.Upcoming -> BookingsTab.Upcoming
            BookingStatus.Active -> BookingsTab.Active
            BookingStatus.Completed,
            BookingStatus.Cancelled,
            BookingStatus.Expired,
            -> BookingsTab.Past
        }

    val statusLabel: String get() = status.label

    val startLabel: String get() = BookingFormat.reviewDateTime(dates, isStart = true)

    val endLabel: String get() = BookingFormat.reviewDateTime(dates, isStart = false)

    val durationLabel: String get() = dates.durationLabel
}

/** Bookings repository. Populated from the API. No seeded rows. */
object BookingsRepository {

    private val remoteById = linkedMapOf<String, BookingRecord>()

    var bookings: List<BookingRecord> by mutableStateOf(emptyList())
        private set

    fun bookingsFor(tab: BookingsTab): List<BookingRecord> =
        bookings.filter { it.tab == tab }

    fun replaceRemote(records: List<BookingRecord>) {
        remoteById.clear()
        records.forEach { remoteById[it.bookingId] = it }
        bookings = records
    }

    fun upsertRemote(record: BookingRecord) {
        remoteById[record.bookingId] = record
        bookings = remoteById.values.toList()
    }

    /** Resolves a booking by its route-safe id from records loaded from the API. */
    fun bookingById(bookingId: String?): BookingRecord? = remoteById[bookingId]
}

internal fun BookingDto.toRecord(): BookingRecord {
    val start = FleetlineRepository.parseApiDateTime(startDate) ?: LocalDateTime.now()
    val end = FleetlineRepository.parseApiDateTime(endDate) ?: start.plusDays(2)
    return BookingRecord(
        bookingId = id.toString(),
        reference = "#$bookingCode",
        car = car.toCar(),
        dates = BookingDates(
            startDate = start.toLocalDate(),
            startTime = start.toLocalTime(),
            endDate = end.toLocalDate(),
            endTime = end.toLocalTime(),
        ),
        status = status.toBookingStatus(),
        driverName = driver?.name ?: "Driver to be assigned",
        driverPhone = driver?.phoneNumber.orEmpty().ifBlank { "—" },
        withDriver = withDriver,
        depositStatus = depositStatus,
    )
}

private fun BookingCarDto.toCar(): Car = Car(
    id = id.toString(),
    apiId = id,
    model = "$brand $model".trim(),
    specs = carLine(
        if (seats > 0) "$seats seats" else null,
        transmission?.replaceFirstChar { it.uppercase() },
    ),
    plate = licensePlate.orEmpty(),
    color = color.orEmpty(),
    fuelType = "",
    seats = if (seats > 0) "$seats seats" else "",
    category = "",
    photoUrl = photoUrl,
)

internal fun String.toBookingStatus(): BookingStatus = when (this) {
    "in_progress" -> BookingStatus.Active
    "completed" -> BookingStatus.Completed
    "cancelled" -> BookingStatus.Cancelled
    "expired" -> BookingStatus.Expired
    else -> BookingStatus.Upcoming
}
