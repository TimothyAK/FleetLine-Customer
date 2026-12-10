package com.sgu.fleetline.ui.booking

import com.sgu.fleetline.ui.cars.BrowseCarsCriteria
import com.sgu.fleetline.ui.cars.Car
import com.sgu.fleetline.ui.cars.CarsRepository
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Booking references are the only car data that lives outside the fleet
 * repository. The car itself always comes from [CarsRepository] so the browse,
 * details and booking screens stay in sync.
 */
private val bookingReferences = mapOf(
    "innova" to "#BK-2096",
    "honda_city" to "#BK-2097",
    "creta" to "#BK-2098",
)

val Car.bookingReference: String
    get() = bookingReferences[id] ?: "#BK-0000"

/** Route-safe booking id, e.g. "BK-2096". */
val Car.bookingId: String
    get() = bookingReference.removePrefix("#")

data class BookingDates(
    val startDate: LocalDate,
    val startTime: LocalTime,
    val endDate: LocalDate,
    val endTime: LocalTime,
) {
    val start: LocalDateTime get() = LocalDateTime.of(startDate, startTime)
    val end: LocalDateTime get() = LocalDateTime.of(endDate, endTime)
    val isValid: Boolean get() = end.isAfter(start)
    val duration: Duration get() = Duration.between(start, end)
    val durationLabel: String get() = BookingFormat.duration(duration)

    companion object {
        fun sample() = BookingDates(
            startDate = LocalDate.of(2026, Month.DECEMBER, 2),
            startTime = LocalTime.of(10, 0),
            endDate = LocalDate.of(2026, Month.DECEMBER, 4),
            endTime = LocalTime.of(10, 0),
        )
    }
}

/**
 * Turns the window confirmed on the Browse cars screen into the booking window.
 * The pick-up/return time is the Browse default (09:00); the old rental-dates
 * step used the same time.
 */
fun BrowseCarsCriteria.toBookingDates(): BookingDates = BookingDates(
    startDate = startDate,
    startTime = start.toLocalTime(),
    endDate = endDate,
    endTime = end.toLocalTime(),
)

data class BookingDraft(
    val bookingId: String,
    val reference: String,
    val car: Car,
    val dates: BookingDates,
    val withDriver: Boolean = false,
    val customerName: String = BookingStore.CUSTOMER_NAME,
    val customerPhone: String = BookingStore.CUSTOMER_PHONE,
)

fun sampleBookingDraft(
    car: Car = CarsRepository.cars.first(),
    dates: BookingDates = BookingDates.sample(),
) = BookingDraft(
    bookingId = car.bookingId,
    reference = car.bookingReference,
    car = car,
    dates = dates,
)

object BookingFormat {
    private val fieldDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
    private val fieldTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
    private val reviewDateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)
    private val confirmedDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    fun fieldDate(date: LocalDate): String = date.format(fieldDateFormatter)

    fun fieldTime(time: LocalTime): String = time.format(fieldTimeFormatter)

    fun reviewDateTime(dates: BookingDates, isStart: Boolean): String {
        val date = if (isStart) dates.startDate else dates.endDate
        val time = if (isStart) dates.startTime else dates.endTime
        return "${date.format(reviewDateFormatter)} · ${time.format(fieldTimeFormatter)}"
    }

    fun confirmedDate(date: LocalDate): String = date.format(confirmedDateFormatter)

    fun confirmedTime(time: LocalTime): String = time.format(fieldTimeFormatter)

    /** "2 days · 48 hours" for the default two-day rental. */
    fun duration(duration: Duration): String {
        val totalMinutes = duration.toMinutes().coerceAtLeast(0)
        if (totalMinutes < 60) {
            return "$totalMinutes ${if (totalMinutes == 1L) "minute" else "minutes"}"
        }
        val totalHours = duration.toHours().coerceAtLeast(1)
        val days = totalHours / 24
        return if (days > 0) {
            "$days ${if (days == 1L) "day" else "days"} · " +
                "$totalHours ${if (totalHours == 1L) "hour" else "hours"}"
        } else {
            "$totalHours ${if (totalHours == 1L) "hour" else "hours"}"
        }
    }
}

/**
 * In-memory stand-in for the booking repository. The rest of the app is still
 * seeded local data, so drafts are kept here until a backend is wired in.
 */
object BookingStore {
    const val CUSTOMER_NAME = "Priya Sharma"
    const val CUSTOMER_PHONE = "+91 98765 43210"

    private val drafts = mutableMapOf<String, BookingDraft>()

    fun saveDraft(car: Car, dates: BookingDates, withDriver: Boolean = false): BookingDraft {
        // API cars use their numeric id; seeded mock cars keep BK-xxxx refs.
        val draftId = if (car.apiId != null) car.id else car.bookingId
        val draft = BookingDraft(
            bookingId = draftId,
            reference = car.bookingReference,
            car = car,
            dates = dates,
            withDriver = withDriver,
        )
        drafts[draftId] = draft
        return draft
    }

    fun saveConfirmed(draft: BookingDraft): BookingDraft {
        drafts[draft.bookingId] = draft
        return draft
    }

    fun draft(bookingId: String?): BookingDraft? = bookingId?.let(drafts::get)

    fun confirm(bookingId: String?): Boolean =
        bookingId != null && drafts.containsKey(bookingId)
}
