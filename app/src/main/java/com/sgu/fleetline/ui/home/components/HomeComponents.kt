package com.sgu.fleetline.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.cars.components.CarImage
import com.sgu.fleetline.ui.home.BookingUi
import com.sgu.fleetline.ui.home.CarUi
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Featured car card with the fleet photo from the API fallback icon.
 */
@Composable
fun FeaturedCarCard(
    car: CarUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
    ) {
        CarImage(
            photoUrl = car.photoUrl,
            contentDescription = car.model,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
        )
        Column(
            modifier = Modifier.padding(
                horizontal = Dimens.space16,
                vertical = Dimens.space12,
            ),
        ) {
            Text(
                text = car.model,
                style = FleetlineType.TitleCard,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Dimens.space4))
            if (car.specs.isNotBlank()) {
                Text(
                    text = car.specs,
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Dimens.space4))
            }
            if (car.plate.isNotBlank()) {
                Text(
                    text = car.plate,
                    style = FleetlineType.LabelMetadata,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/** Placeholder card shown while the featured car is being loaded. */
@Composable
fun FeaturedCarsLoadingCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
    ) {
        Text(
            text = "Loading available cars...",
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Error card with a retry action for the featured-car request. */
@Composable
fun FeaturedCarsErrorCard(
    message: String,
    onRetry: () -> Unit,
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
            text = "Couldn't load featured cars",
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = message,
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space12))
        OutlinedButton(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(Dimens.radiusPillInner),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Text(
                text = "Refresh",
                style = FleetlineType.LabelLink,
            )
        }
    }
}

@Composable
fun BookingCard(
    booking: BookingUi,
    onViewDetails: () -> Unit,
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
            text = "${booking.reference} · ${booking.status}",
            style = FleetlineType.LabelMetadata,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space6))
        Text(
            text = booking.model,
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = booking.period,
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space12))
        Text(
            text = "View booking details →",
            style = FleetlineType.LabelLink,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(RoundedCornerShape(Dimens.radiusField))
                .clickable(onClick = onViewDetails)
                .padding(vertical = Dimens.space4),
        )
    }
}

@Composable
fun EmptyBookingCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
    ) {
        Text(
            text = "No upcoming bookings",
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = "Browse the fleet to plan your next rental.",
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
