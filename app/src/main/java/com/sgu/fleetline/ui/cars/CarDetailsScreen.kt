package com.sgu.fleetline.ui.cars

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.data.model.QuoteDto
import com.sgu.fleetline.data.model.QuoteLineDto
import com.sgu.fleetline.data.repo.FleetlineRepository
import com.sgu.fleetline.ui.cars.components.CarDetailField
import com.sgu.fleetline.ui.cars.components.CarImage
import com.sgu.fleetline.ui.cars.components.CarTopBar
import com.sgu.fleetline.ui.cars.components.PrimaryPillButton
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType
import java.time.LocalDate

/**
 * Car details (mockups 09, 35 and 44). A single composable driven by [carId];
 * an unknown id falls back to the unavailable state from mockup 32.
 *
 * Everything [com.sgu.fleetline.data.model.CarDetailDto] returns is surfaced
 * here: the car facts (year, transmission, fuel, colour, seats, size) plus the
 * base rate and refundable deposit. The itemised price summary lives on the
 * review-booking step.
 */
@Composable
fun CarDetailsScreen(
    carId: String,
    onBack: () -> Unit,
    onRentThisCar: () -> Unit = {},
    onChooseDates: () -> Unit = onBack,
    onBrowseOtherCars: () -> Unit = onBack,
    viewModel: CarDetailsViewModel = viewModel(),
) {
    val loadedCar by viewModel.car.collectAsStateWithLifecycle()
    val car = loadedCar ?: CarsRepository.carById(carId)
    if (car == null) {
        CarUnavailableScreen(
            onBack = onBack,
            // An unknown car has no date window to edit, so return instead of
            // re-entering the Browse step for the same missing id.
            onChangeDates = onBack,
            onBrowseOtherCars = onBrowseOtherCars,
        )
        return
    }

    CarDetailsContent(
        car = car,
        criteria = viewModel.criteria,
        onBack = onBack,
        onRentThisCar = onRentThisCar,
        onChooseDates = onChooseDates,
    )
}

@Composable
private fun CarDetailsContent(
    car: Car,
    criteria: BrowseCarsCriteria?,
    onBack: () -> Unit,
    onRentThisCar: () -> Unit,
    onChooseDates: () -> Unit,
) {
    val quote = car.quote
    val driverMissing = quote?.withDriver == true && car.driverAvailable == false
    val canRent = car.available && !driverMissing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(
                    start = Dimens.screenInset,
                    end = Dimens.screenInset,
                    top = Dimens.space8,
                    bottom = Dimens.space8,
                ),
        ) {
            CarTopBar(title = "Car details", onBack = onBack)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space8))

            CarImage(
                photoUrl = car.photoUrl,
                contentDescription = car.model,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(Dimens.radiusSkeletonImage)),
            )
            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = car.model,
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (car.plate.isNotBlank()) {
                Spacer(Modifier.height(Dimens.space4))
                Text(
                    text = car.plate,
                    style = FleetlineType.LabelMetadata,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Spacer(Modifier.height(Dimens.space16))
            FactsCard(car = car)

            Spacer(Modifier.height(Dimens.space16))
            when {
                criteria == null -> {
                    Text(
                        text = "Choose your dates to check this car's availability.",
                        style = FleetlineType.BodyDefault,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(Dimens.space12))
                    PrimaryPillButton(
                        text = "Choose rental dates",
                        onClick = onChooseDates,
                    )
                }
                canRent -> {
                    PrimaryPillButton(
                        text = "Rent this car",
                        onClick = onRentThisCar,
                    )
                }
                else -> {
                    PrimaryPillButton(
                        text = "Change rental dates",
                        onClick = onChooseDates,
                    )
                }
            }
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

/** White rounded container used by the car details facts card. */
@Composable
private fun DetailsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
        content = content,
    )
}

@Composable
private fun FactsCard(car: Car) {
    val fields = buildList {
        car.year?.let { add("Year" to it.toString()) }
        car.transmission?.takeIf { it.isNotBlank() }?.let { add("Transmission" to it) }
        car.fuelType.takeIf { it.isNotBlank() }?.let { add("Fuel type" to it) }
        car.color.takeIf { it.isNotBlank() }?.let { add("Color" to it) }
        car.seats.takeIf { it.isNotBlank() }?.let { add("Seats" to it) }
        car.category.takeIf { it.isNotBlank() }?.let { add("Size" to it) }
        val dailyPrice = car.dailyPrice ?: 0L
        if (dailyPrice > 0L) {
            add("Rental price" to "${FleetlineRepository.formatIdr(dailyPrice)} / day")
        }
        car.depositAmount?.takeIf { it > 0L }?.let {
            add("Refundable deposit" to FleetlineRepository.formatIdr(it))
        }
    }

    if (fields.isEmpty()) return

    DetailsCard {
        fields.chunked(2).forEachIndexed { index, row ->
            if (index > 0) Spacer(Modifier.height(Dimens.space16))
            Row(modifier = Modifier.fillMaxWidth()) {
                CarDetailField(
                    label = row[0].first,
                    value = row[0].second,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.weight(1f))
                val second = row.getOrNull(1)
                if (second != null) {
                    CarDetailField(
                        label = second.first,
                        value = second.second,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

private fun previewQuote(withDriver: Boolean = true): QuoteDto {
    val rentalAmount = 100_000L * 2
    val driverFee = if (withDriver) 500_000L else 0L
    return QuoteDto(
        days = 2,
        withDriver = withDriver,
        dailyPrice = 100_000,
        rentalAmount = rentalAmount,
        driverFee = driverFee,
        depositAmount = 10_000_000,
        rentalTotal = rentalAmount + driverFee,
        totalDue = rentalAmount + driverFee + 10_000_000,
        lines = listOfNotNull(
            QuoteLineDto(id = "rental", label = "Rental (2 days)", amount = rentalAmount),
            if (withDriver) {
                QuoteLineDto(id = "driver_fee", label = "Driver (2 days)", amount = driverFee)
            } else {
                null
            },
            QuoteLineDto(
                id = "deposit",
                label = "Refundable deposit",
                amount = 10_000_000,
                refundable = true,
            ),
        ),
    )
}

private fun previewCar(
    available: Boolean = true,
    driverAvailable: Boolean? = true,
    quote: QuoteDto? = previewQuote(),
): Car = Car(
    id = "9",
    apiId = 9,
    model = "Tesla Model A",
    specs = "5 seats Petrol White",
    plate = "B 1234 C",
    color = "White",
    fuelType = "Petrol",
    seats = "5 seats",
    category = "SUV",
    year = 2020,
    transmission = "Automatic",
    dailyPrice = 100_000,
    depositAmount = 10_000_000,
    available = available,
    driverAvailable = driverAvailable,
    quote = quote,
)

private val previewCriteria = BrowseCarsCriteria(
    startDate = LocalDate.of(2026, 12, 12),
    endDate = LocalDate.of(2026, 12, 14),
    withDriver = true,
)

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun CarDetailsAvailablePreview() {
    FleetlineTheme {
        CarDetailsContent(
            car = previewCar(),
            criteria = previewCriteria,
            onBack = {},
            onRentThisCar = {},
            onChooseDates = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun CarDetailsUnavailablePreview() {
    FleetlineTheme {
        CarDetailsContent(
            car = previewCar(available = false, driverAvailable = false),
            criteria = previewCriteria,
            onBack = {},
            onRentThisCar = {},
            onChooseDates = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun CarDetailsNoDatesPreview() {
    FleetlineTheme {
        CarDetailsContent(
            car = previewCar(driverAvailable = null, quote = null),
            criteria = null,
            onBack = {},
            onRentThisCar = {},
            onChooseDates = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun CarUnavailablePreview() {
    FleetlineTheme {
        CarUnavailableScreen(
            onBack = {},
            onChangeDates = {},
            onBrowseOtherCars = {},
        )
    }
}
