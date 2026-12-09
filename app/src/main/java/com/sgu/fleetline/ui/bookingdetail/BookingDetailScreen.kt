package com.sgu.fleetline.ui.bookingdetail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.booking.components.BookingTopBar
import com.sgu.fleetline.ui.bookingdetail.components.BookingDetailCancelButton
import com.sgu.fleetline.ui.bookingdetail.components.BookingDetailCarCard
import com.sgu.fleetline.ui.bookingdetail.components.BookingDetailDriverCard
import com.sgu.fleetline.ui.bookingdetail.components.BookingDetailFootnote
import com.sgu.fleetline.ui.bookingdetail.components.BookingDetailRentalPeriodCard
import com.sgu.fleetline.ui.bookingdetail.components.BookingDetailStatusCard
import com.sgu.fleetline.ui.cars.Car
import com.sgu.fleetline.ui.cancel.components.CancelBookingDialog
import com.sgu.fleetline.ui.bookings.BookingRecord
import com.sgu.fleetline.ui.bookings.BookingStatus
import com.sgu.fleetline.ui.bookings.BookingsRepository
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.booking.BookingDates
import java.time.LocalDate
import java.time.LocalTime
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Booking details for the Upcoming, Active and Past tabs (mockups 16, 29 and
 * 30). A single destination resolves the booking from [bookingId] and picks
 * the status-specific footer, so the three tabs share one screen.
 *
 * The upcoming variant exposes the destructive Cancel CTA. Confirming the
 * dialog invokes [onCancelBooking] with the booking id; cancellation
 * persistence and the cancelled-booking destination are owned by the caller.
 */
@Composable
fun BookingDetailScreen(
    bookingId: String,
    onBack: () -> Unit,
    onCancelBooking: (String) -> Unit = {},
    viewModel: BookingDetailViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val booking = state.booking
    val context = LocalContext.current

    LifecycleResumeEffect(Unit) {
        viewModel.refreshPayment()
        onPauseOrDispose { }
    }

    LaunchedEffect(state.paymentRedirectUrl) {
        val url = state.paymentRedirectUrl
        if (!url.isNullOrBlank()) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            viewModel.consumePaymentRedirect()
        }
    }

    when {
        booking != null -> BookingDetailContent(
            booking = booking,
            onBack = onBack,
            onCancelBooking = { viewModel.cancel(onCancelBooking) },
            isCancelling = state.isCancelling,
            isPaymentPending = state.isPaymentPending,
            paymentStatus = state.paymentStatus
                ?: if (state.isPaymentPending) "pending" else null,
            depositStatus = state.depositStatus ?: booking.depositStatus,
            isPaying = state.isPaying,
            onCompletePayment = viewModel::completePayment,
            errorMessage = state.errorMessage,
        )
        state.isLoading -> BookingDetailLoadingContent(onBack = onBack)
        else -> MissingBookingDetailContent(onBack = onBack)
    }
}

@Composable
private fun BookingDetailContent(
    booking: BookingRecord,
    onBack: () -> Unit,
    onCancelBooking: (String) -> Unit,
    isCancelling: Boolean = false,
    isPaymentPending: Boolean = false,
    paymentStatus: String? = null,
    depositStatus: String? = null,
    isPaying: Boolean = false,
    onCompletePayment: () -> Unit = {},
    errorMessage: String? = null,
) {
    var showCancelDialog by rememberSaveable(booking.bookingId) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookingTopBar(title = "Booking details", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = booking.reference,
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = "${booking.statusLabel} · All times IST",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space20))
            BookingDetailCarCard(booking = booking)
            Spacer(Modifier.height(Dimens.space12))
            BookingDetailRentalPeriodCard(booking = booking)
            Spacer(Modifier.height(Dimens.space12))
            BookingDetailStatusCard(
                booking = booking,
                paymentStatus = paymentStatus,
                depositStatus = depositStatus ?: booking.depositStatus,
            )
            if (booking.withDriver) {
                Spacer(Modifier.height(Dimens.space12))
                BookingDetailDriverCard(booking = booking)
            }

            Spacer(Modifier.height(Dimens.space16))
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.height(Dimens.space12))
            }
            if (isPaymentPending && !isCancelling) {
                BookingPrimaryButton(
                    text = if (isPaying) "Opening payment..." else "Complete payment",
                    onClick = onCompletePayment,
                    enabled = !isPaying,
                )
                Spacer(Modifier.height(Dimens.space12))
            }
            when {
                isCancelling -> BookingDetailFootnote(
                    text = "Cancelling your booking...",
                )
                booking.status == BookingStatus.Upcoming -> BookingDetailCancelButton(
                    onClick = { showCancelDialog = true },
                )
                booking.status == BookingStatus.Active -> BookingDetailFootnote(
                    text = "This rental has started. Cancellation is unavailable.",
                )
                booking.status == BookingStatus.Completed -> BookingDetailFootnote(
                    text = "This rental has ended.",
                )
                booking.status == BookingStatus.Cancelled -> BookingDetailFootnote(
                    text = "This booking has been cancelled.",
                )
                else -> BookingDetailFootnote(
                    text = "This booking expired before payment.",
                )
            }
            Spacer(Modifier.height(Dimens.space24))
        }
    }

    if (showCancelDialog) {
        CancelBookingDialog(
            car = booking.car,
            dates = booking.dates,
            onDismiss = { showCancelDialog = false },
            onConfirm = {
                showCancelDialog = false
                onCancelBooking(booking.bookingId)
            },
        )
    }
}

/** Loading state while the booking is fetched for a numeric API id. */
@Composable
private fun BookingDetailLoadingContent(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookingTopBar(title = "Booking details", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "Loading booking...",
                style = FleetlineType.HeadingSection,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

/** Fallback for a stale or unknown booking id. */
@Composable
private fun MissingBookingDetailContent(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookingTopBar(title = "Booking details", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "This booking is no longer available.",
                style = FleetlineType.HeadingSection,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "Return to My bookings and choose another rental.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space16))
            BookingPrimaryButton(
                text = "Go back",
                onClick = onBack,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingDetailUpcomingPreview() {
    FleetlineTheme {
        val testBooking = BookingRecord(
            bookingId = "BK-2096",
            reference = "#BK-2096",
            car = Car(
                id = "innova",
                model = "Toyota Innova Crysta",
                specs = "7 seats Diesel Pearl white",
                plate = "KA 01 AB 4821",
                color = "Pearl white",
                fuelType = "Diesel",
                seats = "7 seats",
                category = "MPV",
            ),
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
        BookingDetailContent(
            booking = testBooking,
            onBack = {},
            onCancelBooking = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingDetailActivePreview() {
    FleetlineTheme {
        val testBooking = BookingRecord(
            bookingId = "BK-2048",
            reference = "#BK-2048",
            car = Car(
                id = "innova",
                model = "Toyota Innova Crysta",
                specs = "7 seats Diesel Pearl white",
                plate = "KA 01 AB 4821",
                color = "Pearl white",
                fuelType = "Diesel",
                seats = "7 seats",
                category = "MPV",
            ),
            dates = BookingDates(
                startDate = LocalDate.of(2026, 11, 24),
                startTime = LocalTime.of(10, 0),
                endDate = LocalDate.of(2026, 11, 26),
                endTime = LocalTime.of(10, 0),
            ),
            status = BookingStatus.Active,
            driverName = "Arjun Mehta",
            driverPhone = "+91 98450 76213",
            withDriver = true,
        )
        BookingDetailContent(
            booking = testBooking,
            onBack = {},
            onCancelBooking = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingDetailPastPreview() {
    FleetlineTheme {
        val testBooking = BookingRecord(
            bookingId = "BK-1982",
            reference = "#BK-1982",
            car = Car(
                id = "creta",
                model = "Hyundai Creta",
                specs = "5 seats Diesel Navy blue",
                plate = "KA 05 PT 9012",
                color = "Navy blue",
                fuelType = "Diesel",
                seats = "5 seats",
                category = "SUV",
            ),
            dates = BookingDates(
                startDate = LocalDate.of(2026, 11, 12),
                startTime = LocalTime.of(9, 0),
                endDate = LocalDate.of(2026, 11, 13),
                endTime = LocalTime.of(9, 0),
            ),
            status = BookingStatus.Completed,
            driverName = "Kiran Patel",
            driverPhone = "+91 98804 12301",
            withDriver = true,
        )
        BookingDetailContent(
            booking = testBooking,
            onBack = {},
            onCancelBooking = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingDetailHondaPreview() {
    FleetlineTheme {
        val testBooking = BookingRecord(
            bookingId = "BK-2097",
            reference = "#BK-2097",
            car = Car(
                id = "honda_city",
                model = "Honda City",
                specs = "5 seats Petrol Silver",
                plate = "KA 02 CD 3408",
                color = "Silver",
                fuelType = "Petrol",
                seats = "5 seats",
                category = "Sedan",
            ),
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
        BookingDetailContent(
            booking = testBooking,
            onBack = {},
            onCancelBooking = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingDetailCretaPreview() {
    FleetlineTheme {
        // Use a sample booking for preview since repository may be empty
        val previewBooking = BookingRecord(
            bookingId = "BK-2098",
            reference = "#BK-2098",
            car = Car(
                id = "creta",
                model = "Hyundai Creta",
                specs = "5 seats Diesel Navy blue",
                plate = "KA 05 PT 9012",
                color = "Navy blue",
                fuelType = "Diesel",
                seats = "5 seats",
                category = "SUV",
            ),
            dates = BookingDates(
                startDate = LocalDate.of(2026, 12, 2),
                startTime = LocalTime.of(10, 0),
                endDate = LocalDate.of(2026, 12, 4),
                endTime = LocalTime.of(10, 0),
            ),
            status = BookingStatus.Upcoming,
            driverName = "Priya Sharma",
            driverPhone = "+91 98765 43210",
            withDriver = false,
        )
        BookingDetailContent(
            booking = previewBooking,
            onBack = {},
            onCancelBooking = { it },
        )
    }
}
