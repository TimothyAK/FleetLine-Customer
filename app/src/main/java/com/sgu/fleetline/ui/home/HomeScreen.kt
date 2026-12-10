package com.sgu.fleetline.ui.home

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.cars.BrowseCarsCriteria
import com.sgu.fleetline.ui.cars.BrowseDateFormat
import com.sgu.fleetline.ui.components.ScreenHeader
import com.sgu.fleetline.ui.home.components.BookingCard
import com.sgu.fleetline.ui.home.components.EmptyBookingCard
import com.sgu.fleetline.ui.home.components.FeaturedCarCard
import com.sgu.fleetline.ui.home.components.FeaturedCarsErrorCard
import com.sgu.fleetline.ui.home.components.FeaturedCarsLoadingCard
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType
import java.time.LocalDate

/**
 * Home dashboard (mockups 07 · Home and 53 · Home — no upcoming booking).
 * The upcoming booking section collapses to an empty state when
 * [HomeUiState.upcomingBooking] is null.
 */
@Composable
fun HomeScreen(
    onViewBookingDetails: (String) -> Unit = {},
    onOpenFeaturedCar: (String) -> Unit = {},
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeContent(
        state = state,
        onViewBookingDetails = onViewBookingDetails,
        onOpenFeaturedCar = onOpenFeaturedCar,
        onRefreshFeatured = viewModel::refreshFeaturedCars,
    )
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onViewBookingDetails: (String) -> Unit,
    onOpenFeaturedCar: (String) -> Unit,
    onRefreshFeatured: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ScreenHeader(title = "Home")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = state.greeting,
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = state.subtitle,
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            when (val featured = state.featuredCars) {
                is FeaturedCarsState.Empty -> Unit
                else -> {
                    Spacer(Modifier.height(Dimens.space24))
                    Text(
                        text = "Featured cars",
                        style = FleetlineType.HeadingSection,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(Dimens.space4))
                    Text(
                        text = featuredWindowLabel(state.featuredWindow),
                        style = FleetlineType.BodySupporting,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(Dimens.space12))
                    when (featured) {
                        FeaturedCarsState.Loading -> FeaturedCarsLoadingCard()
                        is FeaturedCarsState.Content -> FeaturedCarCard(
                            car = featured.car,
                            onClick = { onOpenFeaturedCar(featured.car.id) },
                        )
                        is FeaturedCarsState.Error -> FeaturedCarsErrorCard(
                            message = featured.message,
                            onRetry = onRefreshFeatured,
                        )
                        FeaturedCarsState.Empty -> Unit
                    }
                }
            }

            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "Your next booking",
                style = FleetlineType.HeadingSection,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space12))
            val booking = state.upcomingBooking
            if (booking != null) {
                BookingCard(
                    booking = booking,
                    onViewDetails = { onViewBookingDetails(booking.id) },
                )
            } else {
                EmptyBookingCard()
            }

            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

/** "Available 11 Dec 2026 – 13 Dec 2026", the window the card was fetched for. */
private fun featuredWindowLabel(window: BrowseCarsCriteria): String =
    "Available ${BrowseDateFormat.date(window.startDate)} – " +
        BrowseDateFormat.date(window.endDate)

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun HomeContentPreview() {
    FleetlineTheme {
        HomeContent(
            state = HomeUiState(
                greeting = "Good morning, Priya",
                subtitle = "Find the right car for your plans.",
                featuredCars = FeaturedCarsState.Content(
                    CarUi(
                        id = "innova",
                        model = "Toyota Innova Crysta",
                        specs = "7 seats · Diesel · Pearl white",
                        plate = "KA 01 AB 4821",
                    ),
                ),
                featuredWindow = BrowseCarsCriteria.default(LocalDate.of(2026, 12, 10)),
                upcomingBooking = BookingUi(
                    id = "",
                    reference = "",
                    status = "Upcoming",
                    model = "Toyota Innova Crysta",
                    period = "2 Dec, 10:00 AM – 4 Dec, 10:00 AM",
                ),
            ),
            onViewBookingDetails = {},
            onOpenFeaturedCar = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun HomeContentEmptyPreview() {
    FleetlineTheme {
        HomeContent(
            state = HomeUiState(
                greeting = "Good morning, Priya",
                subtitle = "Find the right car for your plans.",
                featuredCars = FeaturedCarsState.Content(
                    CarUi(
                        id = "innova",
                        model = "Toyota Innova Crysta",
                        specs = "7 seats · Diesel · Pearl white",
                        plate = "KA 01 AB 4821",
                    ),
                ),
                featuredWindow = BrowseCarsCriteria.default(LocalDate.of(2026, 12, 10)),
                upcomingBooking = null,
            ),
            onViewBookingDetails = {},
            onOpenFeaturedCar = {},
        )
    }
}
