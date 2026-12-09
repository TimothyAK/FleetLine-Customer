package com.sgu.fleetline.ui.bookings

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.bookings.components.BookingListCard
import com.sgu.fleetline.ui.bookings.components.BookingsEmptyState
import com.sgu.fleetline.ui.bookings.components.BookingsNoticeCard
import com.sgu.fleetline.ui.bookings.components.BookingsTabRow
import com.sgu.fleetline.ui.cancel.CancelledBookingStore
import com.sgu.fleetline.ui.components.ScreenHeader
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * My bookings (mockups 13, 14, 15 and 27). The selected tab is supplied by
 * navigation so each tab has its own route and back-stack entry.
 */
@Composable
fun BookingsScreen(
    selectedTab: BookingsTab,
    onTabSelected: (BookingsTab) -> Unit,
    onBookingClick: (String) -> Unit,
    onBrowseCars: () -> Unit,
    viewModel: BookingsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    BookingsContent(
        bookings = state.bookings,
        selectedTab = selectedTab,
        onTabSelected = onTabSelected,
        onBookingClick = onBookingClick,
        onBrowseCars = onBrowseCars,
        errorMessage = state.errorMessage,
    )
}

@Composable
private fun BookingsContent(
    bookings: List<BookingRecord>,
    selectedTab: BookingsTab,
    onTabSelected: (BookingsTab) -> Unit,
    onBookingClick: (String) -> Unit,
    onBrowseCars: () -> Unit,
    errorMessage: String? = null,
) {
    val visibleBookings = bookings.filter {
        it.tab == selectedTab && !CancelledBookingStore.isCancelled(it.bookingId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ScreenHeader(title = "My bookings")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space16))
            BookingsTabRow(
                selectedTab = selectedTab,
                onTabSelected = onTabSelected,
            )

            if (errorMessage != null) {
                Spacer(Modifier.height(Dimens.space12))
                Text(
                    text = errorMessage,
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(Modifier.height(Dimens.space16))
            if (visibleBookings.isEmpty()) {
                BookingsEmptyState(
                    tab = selectedTab,
                    onBrowseCars = onBrowseCars,
                )
            } else {
                when (selectedTab) {
                    BookingsTab.Upcoming -> UpcomingContent(
                        bookings = visibleBookings,
                        onBookingClick = onBookingClick,
                    )
                    BookingsTab.Active -> ActiveContent(
                        bookings = visibleBookings,
                        onBookingClick = onBookingClick,
                    )
                    BookingsTab.Past -> PastContent(
                        bookings = visibleBookings,
                        onBookingClick = onBookingClick,
                    )
                }
            }

            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun UpcomingContent(
    bookings: List<BookingRecord>,
    onBookingClick: (String) -> Unit,
) {
    Text(
        text = bookingCountLabel(bookings.size, "upcoming"),
        style = FleetlineType.LabelMetadata,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(Dimens.space12))
    BookingCards(bookings = bookings, onBookingClick = onBookingClick)
    Spacer(Modifier.height(Dimens.space16))
    BookingsNoticeCard(
        title = "Your next rental, in one place",
        body = "Open a booking to see rental dates, car information and your assigned driver.",
    )
}

@Composable
private fun ActiveContent(
    bookings: List<BookingRecord>,
    onBookingClick: (String) -> Unit,
) {
    Text(
        text = bookingCountLabel(bookings.size, "active"),
        style = FleetlineType.LabelMetadata,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(Dimens.space12))
    BookingCards(bookings = bookings, onBookingClick = onBookingClick)
    Spacer(Modifier.height(Dimens.space16))
    Text(
        text = "Your rental is currently active. Your car and driver details are " +
            "always available here.",
        style = FleetlineType.BodyDefault,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun PastContent(
    bookings: List<BookingRecord>,
    onBookingClick: (String) -> Unit,
) {
    Text(
        text = "Recent rentals",
        style = FleetlineType.LabelLink,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(Dimens.space8))
    Text(
        text = "Completed",
        style = FleetlineType.LabelMetadata,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(Dimens.space12))
    BookingCards(bookings = bookings, onBookingClick = onBookingClick)
}

@Composable
private fun BookingCards(
    bookings: List<BookingRecord>,
    onBookingClick: (String) -> Unit,
) {
    bookings.forEachIndexed { index, booking ->
        if (index > 0) {
            Spacer(Modifier.height(Dimens.space16))
        }
        BookingListCard(
            booking = booking,
            onClick = { onBookingClick(booking.bookingId) },
        )
    }
}

private fun bookingCountLabel(count: Int, status: String): String =
    if (count == 1) "1 $status booking" else "$count $status bookings"

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingsUpcomingPreview() {
    FleetlineTheme {
        BookingsContent(
            bookings = BookingsRepository.bookingsFor(BookingsTab.Upcoming),
            selectedTab = BookingsTab.Upcoming,
            onTabSelected = {},
            onBookingClick = {},
            onBrowseCars = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingsActivePreview() {
    FleetlineTheme {
        BookingsContent(
            bookings = BookingsRepository.bookingsFor(BookingsTab.Upcoming),
            selectedTab = BookingsTab.Active,
            onTabSelected = {},
            onBookingClick = {},
            onBrowseCars = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingsPastPreview() {
    FleetlineTheme {
        BookingsContent(
            bookings = BookingsRepository.bookingsFor(BookingsTab.Upcoming),
            selectedTab = BookingsTab.Past,
            onTabSelected = {},
            onBookingClick = {},
            onBrowseCars = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingsEmptyPreview() {
    FleetlineTheme {
        BookingsContent(
            bookings = emptyList(),
            selectedTab = BookingsTab.Upcoming,
            onTabSelected = {},
            onBookingClick = {},
            onBrowseCars = {},
        )
    }
}
