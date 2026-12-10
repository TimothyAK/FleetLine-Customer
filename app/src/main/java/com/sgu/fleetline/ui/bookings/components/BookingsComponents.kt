package com.sgu.fleetline.ui.bookings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.cars.carLine
import com.sgu.fleetline.ui.cars.components.CarImage
import com.sgu.fleetline.ui.bookings.BookingRecord
import com.sgu.fleetline.ui.bookings.BookingsRepository
import com.sgu.fleetline.ui.bookings.BookingsTab
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/** Segmented Upcoming / Active / Past control from the Bookings mockups. */
@Composable
fun BookingsTabRow(
    selectedTab: BookingsTab,
    onTabSelected: (BookingsTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusNavIndicator))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space4),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space4),
    ) {
        BookingsTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(Dimens.radiusNavIndicator))
                    .background(
                        if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                    )
                    .selectable(
                        selected = selected,
                        role = Role.Tab,
                        onClick = { onTabSelected(tab) },
                    )
                    .padding(vertical = Dimens.space8),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.label,
                    style = FleetlineType.LabelLink,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

/** Booking card used by the Upcoming, Active and Past lists. */
@Composable
fun BookingListCard(
    booking: BookingRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(Dimens.radiusCard)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(onClick = onClick)
            .padding(Dimens.space16),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = booking.reference,
                style = FleetlineType.LabelMetadata,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Open booking details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(Dimens.space10))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CarImage(
                photoUrl = booking.car.photoUrl,
                contentDescription = booking.car.model,
                modifier = Modifier
                    .width(84.dp)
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
                        style = FleetlineType.BodySupporting,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        val carSpecs = carLine(booking.car.color, booking.car.fuelType, booking.car.seats)
        if (carSpecs.isNotBlank()) {
            Spacer(Modifier.height(Dimens.space10))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.DirectionsCar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(Dimens.space8))
                Text(
                    text = carSpecs,
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(Dimens.space10))
        BookingDateRow(label = "Start", value = booking.startLabel)
        Spacer(Modifier.height(Dimens.space4))
        BookingDateRow(label = "End", value = booking.endLabel)
    }
}

@Composable
private fun BookingDateRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(38.dp),
        )
        Spacer(Modifier.width(Dimens.space4))
        Text(
            text = value,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** White helper card shown below the upcoming booking list. */
@Composable
fun BookingsNoticeCard(
    title: String,
    body: String,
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
            text = title,
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = body,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Empty state from mockup 27, tailored to the selected tab. */
@Composable
fun BookingsEmptyState(
    tab: BookingsTab,
    onBrowseCars: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (title, body) = when (tab) {
        BookingsTab.Upcoming -> "No upcoming bookings" to
            "Your next rental will appear here. Browse the fleet to find a car for your plans."
        BookingsTab.Active -> "No active bookings" to
            "When a rental starts, your car and driver details will appear here."
        BookingsTab.Past -> "No past bookings" to
            "Completed rentals will appear here so you can look back at your trips."
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Spacer(Modifier.height(72.dp))
        Icon(
            imageVector = Icons.Outlined.CalendarMonth,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.height(Dimens.space24))
        Text(
            text = title,
            style = FleetlineType.HeadingScreen,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Dimens.space12))
        Text(
            text = body,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space24))
        BookingPrimaryButton(
            text = "Browse cars",
            onClick = onBrowseCars,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BookingsTabRowPreview() {
    FleetlineTheme {
        BookingsTabRow(
            selectedTab = BookingsTab.Upcoming,
            onTabSelected = {},
            modifier = Modifier.padding(Dimens.space20),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BookingListCardPreview() {
    FleetlineTheme {
        BookingListCard(
            booking = BookingsRepository.bookings.firstOrNull()!!,
            onClick = {},
            modifier = Modifier.padding(Dimens.space20),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BookingsEmptyStatePreview() {
    FleetlineTheme {
        BookingsEmptyState(
            tab = BookingsTab.Upcoming,
            onBrowseCars = {},
            modifier = Modifier.padding(horizontal = Dimens.screenInset),
        )
    }
}
