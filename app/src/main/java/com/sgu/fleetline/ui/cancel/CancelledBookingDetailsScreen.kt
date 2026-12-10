package com.sgu.fleetline.ui.cancel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.booking.components.BookingTopBar
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.cars.carLine
import com.sgu.fleetline.ui.cars.components.CarImage
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Cancelled booking details (mockups 34, 43 and 52). The route is driven by
 * [bookingId] so the screen can be reopened from Booking cancelled without a
 * live booking record.
 */
@Composable
fun CancelledBookingDetailsScreen(
    bookingId: String,
    onBack: () -> Unit,
) {
    val cancelled = CancelledBookingStore.cancelledFor(bookingId)
    if (cancelled == null) {
        MissingCancelledDetailsContent(onBack = onBack)
    } else {
        CancelledBookingDetailsContent(
            cancelled = cancelled,
            onBack = onBack,
        )
    }
}

@Composable
private fun CancelledBookingDetailsContent(
    cancelled: CancelledBooking,
    onBack: () -> Unit,
) {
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
                text = cancelled.reference,
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = "Cancelled · All times IST",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space20))
            CancelledCarCard(cancelled = cancelled)
            Spacer(Modifier.height(Dimens.space12))
            CancelledRentalPeriodCard(cancelled = cancelled)
            Spacer(Modifier.height(Dimens.space12))
            CancelledDriverCard(cancelled = cancelled)

            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "This booking was cancelled. It is no longer in your " +
                    "upcoming rentals.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun CancelledDetailCard(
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

@Composable
private fun CancelledCarCard(
    cancelled: CancelledBooking,
    modifier: Modifier = Modifier,
) {
    CancelledDetailCard(modifier = modifier) {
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
                    text = cancelled.car.model,
                    style = FleetlineType.TitleCard,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (cancelled.car.plate.isNotBlank()) {
                    Spacer(Modifier.height(Dimens.space4))
                    Text(
                        text = cancelled.car.plate,
                        style = FleetlineType.LabelLink,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                val carSpecs = carLine(
                    cancelled.car.color,
                    cancelled.car.fuelType,
                    cancelled.car.seats,
                )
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

@Composable
private fun CancelledRentalPeriodCard(
    cancelled: CancelledBooking,
    modifier: Modifier = Modifier,
) {
    CancelledDetailCard(modifier = modifier) {
        Text(
            text = "Rental period",
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space12))
        CancelledField(label = "Start", value = cancelled.startLabel)
        Spacer(Modifier.height(Dimens.space12))
        CancelledField(label = "End", value = cancelled.endLabel)
        Spacer(Modifier.height(Dimens.space12))
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Duration",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = cancelled.durationLabel,
                style = FleetlineType.LabelLink,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun CancelledField(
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
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CancelledDriverCard(
    cancelled: CancelledBooking,
    modifier: Modifier = Modifier,
) {
    CancelledDetailCard(modifier = modifier) {
        Text(
            text = "Assigned driver",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = cancelled.driverName,
            style = FleetlineType.TitleCard,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = cancelled.driverPhone,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun MissingCancelledDetailsContent(onBack: () -> Unit) {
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
                text = "This cancelled booking is no longer available.",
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
private fun CancelledDetailsInnovaPreview() {
    FleetlineTheme {
        CancelledBookingDetailsContent(
            cancelled = CancelledBookingStore.preview(CarsRepository.cars[0]),
            onBack = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun CancelledDetailsHondaPreview() {
    FleetlineTheme {
        CancelledBookingDetailsContent(
            cancelled = CancelledBookingStore.preview(CarsRepository.cars[1]),
            onBack = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun CancelledDetailsCretaPreview() {
    FleetlineTheme {
        CancelledBookingDetailsContent(
            cancelled = CancelledBookingStore.preview(CarsRepository.cars[2]),
            onBack = {},
        )
    }
}
