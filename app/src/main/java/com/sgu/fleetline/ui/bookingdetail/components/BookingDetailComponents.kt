package com.sgu.fleetline.ui.bookingdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.bookings.BookingRecord
import com.sgu.fleetline.ui.bookings.BookingsRepository
import com.sgu.fleetline.ui.cars.Car
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.cars.carLine
import com.sgu.fleetline.ui.cars.components.CarImage
import com.sgu.fleetline.ui.theme.ActionDestructive
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType
import com.sgu.fleetline.ui.theme.TextOnPrimary
import com.sgu.fleetline.ui.bookings.BookingStatus
import com.sgu.fleetline.ui.booking.BookingDates
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Rounded white card used by every booking-details section. */
@Composable
private fun BookingDetailCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(Dimens.radiusCard)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .padding(Dimens.space16),
    ) {
        content()
    }
}

/** Car summary at the top of Booking details (mockups 16, 29, 30, 34). */
@Composable
fun BookingDetailCarCard(
    booking: BookingRecord,
    modifier: Modifier = Modifier,
) {
    BookingDetailCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CarImage(
                photoUrl = booking.car.photoUrl,
                contentDescription = booking.car.model,
                modifier = Modifier
                    .width(88.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(Dimens.radiusField)),
            )
            Spacer(Modifier.width(Dimens.space12))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = booking.car.model,
                    style = FleetlineType.TitleCard,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (booking.car.plate.isNotBlank()) {
                    Spacer(Modifier.height(Dimens.space4))
                    Text(
                        text = booking.car.plate,
                        style = FleetlineType.LabelLink,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                val carSpecs = carLine(booking.car.color, booking.car.fuelType, booking.car.seats)
                if (carSpecs.isNotBlank()) {
                    Spacer(Modifier.height(Dimens.space4))
                    Text(
                        text = carSpecs,
                        style = FleetlineType.BodySupporting,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Rental start, end and duration block. */
@Composable
fun BookingDetailRentalPeriodCard(
    booking: BookingRecord,
    modifier: Modifier = Modifier,
) {
    BookingDetailCard(modifier = modifier) {
        Text(
            text = "Rental period",
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space12))
        DetailField(label = "Start", value = booking.startLabel)
        Spacer(Modifier.height(Dimens.space12))
        DetailField(label = "End", value = booking.endLabel)
        Spacer(Modifier.height(Dimens.space12))
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Duration",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = booking.durationLabel,
                style = FleetlineType.LabelLink,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun DetailField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = value,
            style = FleetlineType.LabelLink,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Payment, deposit and driver-option summary for the booking. */
@Composable
fun BookingDetailStatusCard(
    booking: BookingRecord,
    paymentStatus: String?,
    depositStatus: String?,
    modifier: Modifier = Modifier,
) {
    BookingDetailCard(modifier = modifier) {
        Text(
            text = "Status",
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space12))
        StatusRow(label = "Payment", value = statusLabel(paymentStatus))
        Spacer(Modifier.height(Dimens.space8))
        StatusRow(label = "Deposit", value = statusLabel(depositStatus))
        Spacer(Modifier.height(Dimens.space8))
        StatusRow(
            label = "Driver option",
            value = if (booking.withDriver) "With driver" else "Self drive",
        )
    }
}

@Composable
private fun StatusRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            style = FleetlineType.LabelLink,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Turns API status values like `pending_payment` into "Pending payment". */
private fun statusLabel(raw: String?): String =
    raw?.trim()
        ?.takeIf { it.isNotBlank() }
        ?.replace('_', ' ')
        ?.split(' ')
        ?.joinToString(" ") { word ->
            word.lowercase(Locale.ENGLISH).replaceFirstChar { it.titlecase(Locale.ENGLISH) }
        }
        ?: "—"

/** Assigned driver block. */
@Composable
fun BookingDetailDriverCard(
    booking: BookingRecord,
    modifier: Modifier = Modifier,
) {
    BookingDetailCard(modifier = modifier) {
        Text(
            text = "Assigned driver",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = booking.driverName,
            style = FleetlineType.TitleCard,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = booking.driverPhone,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Status note shown for active and completed rentals. */
@Composable
fun BookingDetailFootnote(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = FleetlineType.BodySupporting,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/** Destructive pill button used by the upcoming variant (mockup 16). */
@Composable
fun BookingDetailCancelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BookingDetailDestructiveButton(
        text = "Cancel booking",
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun BookingDetailDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(Dimens.radiusPillInner),
        colors = ButtonDefaults.buttonColors(
            containerColor = ActionDestructive,
            contentColor = TextOnPrimary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        Text(
            text = text,
            style = FleetlineType.LabelLink,
        )
    }
}

/**
 * Confirmation dialog from mockup 17. Kept in the booking-details package so
 * the Cancel CTA owns its confirmation step; the caller decides what happens
 * after [onConfirm].
 */
@Composable
fun CancelBookingDialog(
    booking: BookingRecord,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CancelBookingDialogContent(
            booking = booking,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
        )
    }
}

@Composable
fun CancelBookingDialogContent(
    booking: BookingRecord? = null,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 30.dp),
        shape = RoundedCornerShape(Dimens.radiusDialog),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(Dimens.space24)) {
            Text(
                text = "Cancel this booking?",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Dimens.space12))
            Text(
                text = "Your ${booking?.car?.model ?: "booking"} booking for " +
                    "${cancellationPeriod(booking)} will be cancelled. " +
                    "This can't be undone.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space20))
            BookingPrimaryButton(
                text = "Keep booking",
                onClick = onDismiss,
            )
            Spacer(Modifier.height(Dimens.space12))
            BookingDetailDestructiveButton(
                text = "Yes, cancel booking",
                onClick = onConfirm,
            )
        }
    }
}

private val monthFormatter = DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH)

/** "2–4 December" (or a cross-month range) for the dialog copy. */
private fun cancellationPeriod(booking: BookingRecord?): String {
    return when (booking) {
        null -> "unknown rental"
        else -> {
            val start = booking.dates.startDate
            val end = booking.dates.endDate
            if (start.month == end.month && start.year == end.year) {
                "${start.dayOfMonth}–${end.dayOfMonth} ${end.format(monthFormatter)}"
            } else {
                "${start.dayOfMonth} ${start.format(monthFormatter)} – " +
                    "${end.dayOfMonth} ${end.format(monthFormatter)}"
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BookingDetailCarCardPreview() {
    FleetlineTheme {
        val testBooking = BookingRecord(
            bookingId = "BK-2096",
            reference = "#BK-2096",
            car = CarsRepository.cars[0],
            dates = BookingDates(
                startDate = LocalDate.of(2026, 12, 2),
                startTime = LocalTime.of(10, 0),
                endDate = LocalDate.of(2026, 12, 4),
                endTime = LocalTime.of(10, 0),
            ),
            status = BookingStatus.Upcoming,
            driverName = "Arjun Mehta",
            driverPhone = "+91 98450 76213",
            withDriver = true,
        )
        BookingDetailCarCard(
            booking = testBooking,
            modifier = Modifier.padding(Dimens.space20),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BookingDetailRentalPeriodCardPreview() {
    FleetlineTheme {
        val testBooking = BookingRecord(
            bookingId = "BK-2096",
            reference = "#BK-2096",
            car = CarsRepository.cars[0],
            dates = BookingDates(
                startDate = LocalDate.of(2026, 12, 2),
                startTime = LocalTime.of(10, 0),
                endDate = LocalDate.of(2026, 12, 4),
                endTime = LocalTime.of(10, 0),
            ),
            status = BookingStatus.Upcoming,
            driverName = "Arjun Mehta",
            driverPhone = "+91 98450 76213",
            withDriver = true,
        )
        BookingDetailRentalPeriodCard(
            booking = testBooking,
            modifier = Modifier.padding(Dimens.space20),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BookingDetailStatusCardPreview() {
    FleetlineTheme {
        val testBooking = BookingRecord(
            bookingId = "BK-2096",
            reference = "#BK-2096",
            car = CarsRepository.cars[0],
            dates = BookingDates(
                startDate = LocalDate.of(2026, 12, 2),
                startTime = LocalTime.of(10, 0),
                endDate = LocalDate.of(2026, 12, 4),
                endTime = LocalTime.of(10, 0),
            ),
            status = BookingStatus.Upcoming,
            driverName = "Arjun Mehta",
            driverPhone = "+91 98450 76213",
            withDriver = true,
        )
        BookingDetailStatusCard(
            booking = testBooking,
            paymentStatus = "pending",
            depositStatus = "paid",
            modifier = Modifier.padding(Dimens.space20),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BookingDetailDriverCardPreview() {
    FleetlineTheme {
        val testBooking = BookingRecord(
            bookingId = "BK-2096",
            reference = "#BK-2096",
            car = CarsRepository.cars[0],
            dates = BookingDates(
                startDate = LocalDate.of(2026, 12, 2),
                startTime = LocalTime.of(10, 0),
                endDate = LocalDate.of(2026, 12, 4),
                endTime = LocalTime.of(10, 0),
            ),
            status = BookingStatus.Upcoming,
            driverName = "Arjun Mehta",
            driverPhone = "+91 98450 76213",
            withDriver = true,
        )
        BookingDetailDriverCard(
            booking = testBooking,
            modifier = Modifier.padding(Dimens.space20),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BookingDetailCancelButtonPreview() {
    FleetlineTheme {
        BookingDetailCancelButton(
            onClick = {},
            modifier = Modifier.padding(Dimens.space20),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0x99000000, widthDp = 392)
@Composable
private fun CancelBookingDialogPreview() {
    FleetlineTheme {
        Box(modifier = Modifier.padding(vertical = Dimens.space20)) {
            CancelBookingDialogContent(
                booking = null,
                onDismiss = {},
                onConfirm = {},
            )
        }
    }
}
