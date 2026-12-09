package com.sgu.fleetline.ui.cancel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.booking.components.BookingOutlinedButton
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.booking.components.BookingSuccessBadge
import com.sgu.fleetline.ui.booking.components.BookingTopBar
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.cars.components.CarImage
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Booking cancelled confirmation (mockups 18, 42 and 51). The route carries the
 * booking id; the cancellation snapshot supplies the reference and rental
 * window.
 */
@Composable
fun BookingCancelledScreen(
    bookingId: String,
    onBack: () -> Unit,
    onViewBookings: () -> Unit,
    onFindAnotherCar: () -> Unit,
    onViewCancelledBooking: (String) -> Unit,
) {
    val cancelled = CancelledBookingStore.cancelledFor(bookingId)
    if (cancelled == null) {
        MissingBookingCancelledContent(onBack = onBack)
    } else {
        BookingCancelledContent(
            cancelled = cancelled,
            onBack = onBack,
            onViewBookings = onViewBookings,
            onFindAnotherCar = onFindAnotherCar,
            onViewCancelledBooking = { onViewCancelledBooking(cancelled.bookingId) },
        )
    }
}

@Composable
private fun BookingCancelledContent(
    cancelled: CancelledBooking,
    onBack: () -> Unit,
    onViewBookings: () -> Unit,
    onFindAnotherCar: () -> Unit,
    onViewCancelledBooking: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookingTopBar(title = "Booking cancelled", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(80.dp))
            BookingSuccessBadge()
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "Booking cancelled",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "${cancelled.reference} has been cancelled. You can choose " +
                    "another car whenever you’re ready.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space24))
            CancelledSummaryCard(cancelled = cancelled)

            Spacer(Modifier.height(Dimens.space16))
            BookingPrimaryButton(
                text = "View my bookings",
                onClick = onViewBookings,
            )
            Spacer(Modifier.height(Dimens.space12))
            BookingOutlinedButton(
                text = "Find another car",
                onClick = onFindAnotherCar,
            )

            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "View cancelled booking →",
                style = FleetlineType.LabelLink,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(Dimens.radiusField))
                    .clickable(onClick = onViewCancelledBooking)
                    .padding(vertical = Dimens.space8),
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun CancelledSummaryCard(
    cancelled: CancelledBooking,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
    ) {
        Text(
            text = cancelled.car.model,
            style = FleetlineType.TitleCard,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space8))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CarImage(
                photoUrl = cancelled.car.photoUrl,
                contentDescription = cancelled.car.model,
                modifier = Modifier
                    .width(88.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(Dimens.radiusField)),
            )
            Spacer(Modifier.width(Dimens.space12))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cancelled.periodWithYear,
                    style = FleetlineType.BodyDefault,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Dimens.space8))
                Text(
                    text = "Cancelled",
                    style = FleetlineType.LabelMetadata,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun MissingBookingCancelledContent(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookingTopBar(title = "Booking cancelled", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "This cancellation is no longer available.",
                style = FleetlineType.HeadingSection,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "Return to My bookings to see your current rentals.",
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
private fun BookingCancelledInnovaPreview() {
    FleetlineTheme {
        BookingCancelledContent(
            cancelled = CancelledBookingStore.preview(CarsRepository.cars[0]),
            onBack = {},
            onViewBookings = {},
            onFindAnotherCar = {},
            onViewCancelledBooking = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingCancelledHondaPreview() {
    FleetlineTheme {
        BookingCancelledContent(
            cancelled = CancelledBookingStore.preview(CarsRepository.cars[1]),
            onBack = {},
            onViewBookings = {},
            onFindAnotherCar = {},
            onViewCancelledBooking = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingCancelledCretaPreview() {
    FleetlineTheme {
        BookingCancelledContent(
            cancelled = CancelledBookingStore.preview(CarsRepository.cars[2]),
            onBack = {},
            onViewBookings = {},
            onFindAnotherCar = {},
            onViewCancelledBooking = {},
        )
    }
}
