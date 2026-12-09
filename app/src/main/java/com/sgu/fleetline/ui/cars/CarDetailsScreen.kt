package com.sgu.fleetline.ui.cars

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import com.sgu.fleetline.ui.cars.components.CarDetailField
import com.sgu.fleetline.ui.cars.components.CarImage
import com.sgu.fleetline.ui.cars.components.CarTopBar
import com.sgu.fleetline.ui.cars.components.PrimaryPillButton
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Car details (mockups 09, 35 and 44). A single composable driven by [carId];
 * an unknown id falls back to the unavailable state from mockup 32.
 */
@Composable
fun CarDetailsScreen(
    carId: String,
    onBack: () -> Unit,
    onSelectRentalDates: () -> Unit = {},
    onBrowseOtherCars: () -> Unit = onBack,
    viewModel: CarDetailsViewModel = viewModel(),
) {
    val loadedCar by viewModel.car.collectAsStateWithLifecycle()
    val car = loadedCar ?: CarsRepository.carById(carId)
    if (car == null) {
        CarUnavailableScreen(
            onBack = onBack,
            // An unknown car has no rental window to edit, so return instead of
            // re-entering the rental-dates step for the same missing id.
            onChangeDates = onBack,
            onBrowseOtherCars = onBrowseOtherCars,
        )
        return
    }

    CarDetailsContent(
        car = car,
        onBack = onBack,
        onSelectRentalDates = onSelectRentalDates,
    )
}

@Composable
private fun CarDetailsContent(
    car: Car,
    onBack: () -> Unit,
    onSelectRentalDates: () -> Unit,
) {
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
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = car.plate,
                style = FleetlineType.LabelMetadata,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(Modifier.height(Dimens.space16))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.radiusCard))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(Dimens.space16),
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    CarDetailField(
                        label = "Color",
                        value = car.color,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.weight(1f))
                    CarDetailField(
                        label = "Fuel type",
                        value = car.fuelType,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(Dimens.space16))
                Row(modifier = Modifier.fillMaxWidth()) {
                    CarDetailField(
                        label = "Size",
                        value = car.seats,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.weight(1f))
                    CarDetailField(
                        label = "Category",
                        value = car.category,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "Choose your dates to check this car's availability.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space12))
            PrimaryPillButton(
                text = "Rent this car",
                onClick = onSelectRentalDates,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun CarDetailsInnovaPreview() {
    FleetlineTheme {
        CarDetailsContent(
            car = CarsRepository.cars[0],
            onBack = {},
            onSelectRentalDates = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun CarDetailsHondaCityPreview() {
    FleetlineTheme {
        CarDetailsContent(
            car = CarsRepository.cars[1],
            onBack = {},
            onSelectRentalDates = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun CarDetailsCretaPreview() {
    FleetlineTheme {
        CarDetailsContent(
            car = CarsRepository.cars[2],
            onBack = {},
            onSelectRentalDates = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun CarDetailsUnavailablePreview() {
    FleetlineTheme {
        CarUnavailableScreen(
            onBack = {},
            onChangeDates = {},
            onBrowseOtherCars = {},
        )
    }
}
