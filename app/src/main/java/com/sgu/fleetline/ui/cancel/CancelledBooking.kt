package com.sgu.fleetline.ui.cancel

import androidx.compose.runtime.mutableStateMapOf
import com.sgu.fleetline.ui.booking.BookingDates
import com.sgu.fleetline.ui.booking.BookingFormat
import com.sgu.fleetline.ui.booking.bookingId
import com.sgu.fleetline.ui.booking.bookingReference
import com.sgu.fleetline.ui.bookings.BookingsRepository
import com.sgu.fleetline.ui.cars.Car
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Snapshot of a rental after the customer confirms cancellation.
 *
 * Cancellations are addressed by [bookingId] so cancelling one rental never
 * hides another booking for the same car.
 */
data class CancelledBooking(
    val bookingId: String,
    val reference: String,
    val car: Car,
    val dates: BookingDates,
    val driverName: String,
    val driverPhone: String,
) {
    val startLabel: String get() = BookingFormat.reviewDateTime(dates, isStart = true)

    val endLabel: String get() = BookingFormat.reviewDateTime(dates, isStart = false)

    val durationLabel: String get() = dates.durationLabel

    /** "2–4 December 2026" used by the Booking cancelled summary card. */
    val periodWithYear: String get() = cancellationPeriod(dates, includeYear = true)

    /** "2–4 December" used by the confirmation dialog. */
    val periodWithoutYear: String get() = cancellationPeriod(dates, includeYear = false)
}

/**
 * In-memory cancellation log, keyed by booking id. Like the rest of the app this
 * is seeded local state until a backend endpoint is available.
 */
object CancelledBookingStore {

    private const val DEFAULT_DRIVER_NAME = "Arjun Mehta"
    private const val DEFAULT_DRIVER_PHONE = "+91 98450 76213"

    private val cancelledById = mutableStateMapOf<String, CancelledBooking>()

    /** Marks the booking [bookingId] as cancelled and returns the snapshot. */
    fun cancel(bookingId: String): CancelledBooking? {
        val booking = resolve(bookingId) ?: return null
        cancelledById[bookingId] = booking
        return booking
    }

    /** Returns the cancellation previously recorded for [bookingId], if any. */
    fun cancelledFor(bookingId: String?): CancelledBooking? =
        bookingId?.let(cancelledById::get)

    fun isCancelled(bookingId: String?): Boolean =
        bookingId != null && cancelledById.containsKey(bookingId)

    /**
     * Resolves a live booking to a cancellation snapshot without persisting it.
     * Unknown ids return null so the UI can fall back to its missing state
     * instead of inventing a cancellation.
     */
    fun resolve(bookingId: String?): CancelledBooking? {
        val booking = BookingsRepository.bookingById(bookingId) ?: return null
        return CancelledBooking(
            bookingId = booking.bookingId,
            reference = booking.reference,
            car = booking.car,
            dates = booking.dates,
            driverName = booking.driverName,
            driverPhone = booking.driverPhone,
        )
    }

    /** Deterministic record for previews. */
    fun preview(
        car: Car,
        dates: BookingDates = BookingDates.sample(),
    ): CancelledBooking {
        return CancelledBooking(
            bookingId = car.bookingId,
            reference = car.bookingReference,
            car = car,
            dates = dates,
            driverName = DEFAULT_DRIVER_NAME,
            driverPhone = DEFAULT_DRIVER_PHONE,
        )
    }

    /** Clears recorded cancellations (used by sign-out and tests). */
    fun clear() {
        cancelledById.clear()
    }
}

private val monthFormatter = DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH)
private val dayMonthFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)
private val dayMonthYearFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)

/** Formats a rental window as "2–4 December" or "30 December – 2 January 2027". */
internal fun cancellationPeriod(
    dates: BookingDates,
    includeYear: Boolean,
): String {
    val start = dates.startDate
    val end = dates.endDate
    return when {
        start == end -> {
            val value = end.format(dayMonthFormatter)
            if (includeYear) "$value ${end.year}" else value
        }
        start.month == end.month && start.year == end.year -> {
            val value = "${start.dayOfMonth}–${end.dayOfMonth} ${end.format(monthFormatter)}"
            if (includeYear) "$value ${end.year}" else value
        }
        else -> {
            val value = "${start.format(dayMonthFormatter)} – " +
                end.format(dayMonthYearFormatter)
            if (includeYear) {
                value
            } else {
                start.format(dayMonthFormatter) + " – " + end.format(dayMonthFormatter)
            }
        }
    }
}
