package com.sgu.fleetline.ui.cars

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.booking.components.BookingPickerField
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.cars.components.CarListCard
import com.sgu.fleetline.ui.cars.components.CarSkeletonCard
import com.sgu.fleetline.ui.cars.components.ErrorBadge
import com.sgu.fleetline.ui.cars.components.PrimaryPillButton
import com.sgu.fleetline.ui.components.ScreenHeader
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Browse cars (mockup 08), including the loading (25) and error (26) states.
 * The unavailable state lives in [CarUnavailableScreen] because it has its own
 * app bar and actions.
 */
@Composable
fun BrowseCarsScreen(
    onCarClick: (String) -> Unit,
    viewModel: BrowseCarsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BrowseCarsContent(
        state = state,
        onCarClick = onCarClick,
        onStartDateChange = viewModel::onStartDateChange,
        onEndDateChange = viewModel::onEndDateChange,
        onWithDriverChange = viewModel::onWithDriverChange,
        onSeatsChange = viewModel::onSeatsChange,
        onMaxBudgetChange = viewModel::onMaxBudgetChange,
        onTransmissionChange = viewModel::onTransmissionChange,
        onSizeChange = viewModel::onSizeChange,
        onFuelTypeChange = viewModel::onFuelTypeChange,
        onShowCars = viewModel::showCars,
        onRetry = viewModel::retry,
    )
}

private enum class DateField { Start, End }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrowseCarsContent(
    state: BrowseCarsScreenState,
    onCarClick: (String) -> Unit,
    onStartDateChange: (LocalDate) -> Unit,
    onEndDateChange: (LocalDate) -> Unit,
    onWithDriverChange: (Boolean) -> Unit,
    onSeatsChange: (String) -> Unit,
    onMaxBudgetChange: (String) -> Unit,
    onTransmissionChange: (CarTransmission?) -> Unit,
    onSizeChange: (CarSize?) -> Unit,
    onFuelTypeChange: (CarFuelType?) -> Unit,
    onShowCars: () -> Unit,
    onRetry: () -> Unit,
) {
    var activeDateField by remember { mutableStateOf<DateField?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ScreenHeader(title = "Browse cars")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "Find your next car",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "Choose your rental dates first, then see which cars are available.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space16))
            RentalSearchCard(
                criteria = state.criteria,
                error = state.datesError,
                onStartDateClick = { activeDateField = DateField.Start },
                onEndDateClick = { activeDateField = DateField.End },
                onWithDriverChange = onWithDriverChange,
                onSeatsChange = onSeatsChange,
                onMaxBudgetChange = onMaxBudgetChange,
                onTransmissionChange = onTransmissionChange,
                onSizeChange = onSizeChange,
                onFuelTypeChange = onFuelTypeChange,
                onShowCars = onShowCars,
            )

            Spacer(Modifier.height(Dimens.space24))

            when {
                !state.hasSearched || state.datesError != null -> {
                    Text(
                        text = "Pick a start and end date to browse available cars.",
                        style = FleetlineType.BodyDefault,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                else -> when (state.results) {
                    BrowseCarsUiState.Loading -> LoadingContent()
                    BrowseCarsUiState.Error -> ErrorContent(onRetry = onRetry)
                    is BrowseCarsUiState.Content -> FleetContent(
                        cars = state.results.cars,
                        onCarClick = onCarClick,
                    )
                }
            }

            Spacer(Modifier.height(Dimens.space24))
        }
    }

    activeDateField?.let { field ->
        val initial = when (field) {
            DateField.Start -> state.criteria.startDate
            DateField.End -> state.criteria.endDate
        }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initial.toEpochMillisUtc(),
        )
        DatePickerDialog(
            onDismissRequest = { activeDateField = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val selected = millis.toLocalDateUtc()
                            when (field) {
                                DateField.Start -> onStartDateChange(selected)
                                DateField.End -> onEndDateChange(selected)
                            }
                        }
                        activeDateField = null
                    },
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { activeDateField = null }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun RentalSearchCard(
    criteria: BrowseCarsCriteria,
    error: String?,
    onStartDateClick: () -> Unit,
    onEndDateClick: () -> Unit,
    onWithDriverChange: (Boolean) -> Unit,
    onSeatsChange: (String) -> Unit,
    onMaxBudgetChange: (String) -> Unit,
    onTransmissionChange: (CarTransmission?) -> Unit,
    onSizeChange: (CarSize?) -> Unit,
    onFuelTypeChange: (CarFuelType?) -> Unit,
    onShowCars: () -> Unit,
) {
    var showFilters by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
    ) {
        Text(
            text = "Rental dates",
            style = FleetlineType.TitleCard,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space16))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space12),
        ) {
            BookingPickerField(
                label = "Start date",
                value = BrowseDateFormat.date(criteria.startDate),
                onClick = onStartDateClick,
                modifier = Modifier.weight(1f),
            )
            BookingPickerField(
                label = "End date",
                value = BrowseDateFormat.date(criteria.endDate),
                onClick = onEndDateClick,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = "Max 30 days. Pick-up and return use the default time.",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimens.space4))
        TextButton(
            onClick = { showFilters = !showFilters },
            contentPadding = PaddingValues(0.dp),
        ) {
            Text(if (showFilters) "Hide filters" else "Show more filters")
        }

        if (showFilters) {
            Spacer(Modifier.height(Dimens.space8))
            FilterSection(label = "Minimum seats") {
            val options = listOf(null to "Any", 4 to "4+", 5 to "5+", 7 to "7+")
            options.forEach { (value, label) ->
                FilterOptionChip(
                    label = label,
                    selected = criteria.seats == value,
                    onClick = { onSeatsChange(value?.toString().orEmpty()) },
                )
            }
        }

        Spacer(Modifier.height(Dimens.space12))
        FilterSection(label = "Transmission") {
            FilterOptionChip(
                label = "Any",
                selected = criteria.transmission == null,
                onClick = { onTransmissionChange(null) },
            )
            CarTransmission.entries.forEach { option ->
                FilterOptionChip(
                    label = option.label,
                    selected = criteria.transmission == option,
                    onClick = { onTransmissionChange(if (criteria.transmission == option) null else option) },
                )
            }
        }

        Spacer(Modifier.height(Dimens.space12))
        FilterSection(label = "Car size") {
            FilterOptionChip(
                label = "Any",
                selected = criteria.size == null,
                onClick = { onSizeChange(null) },
            )
            CarSize.entries.forEach { option ->
                FilterOptionChip(
                    label = option.label,
                    selected = criteria.size == option,
                    onClick = { onSizeChange(if (criteria.size == option) null else option) },
                )
            }
        }

        Spacer(Modifier.height(Dimens.space12))
        FilterSection(label = "Fuel type") {
            FilterOptionChip(
                label = "Any",
                selected = criteria.fuelType == null,
                onClick = { onFuelTypeChange(null) },
            )
            CarFuelType.entries.forEach { option ->
                FilterOptionChip(
                    label = option.label,
                    selected = criteria.fuelType == option,
                    onClick = { onFuelTypeChange(if (criteria.fuelType == option) null else option) },
                )
            }
        }

        Spacer(Modifier.height(Dimens.space16))
        OutlinedTextField(
            value = criteria.maxBudget?.toString().orEmpty(),
            onValueChange = onMaxBudgetChange,
            label = { Text("Max budget (IDR, whole period)") },
            placeholder = { Text("e.g. 1000000") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.radiusField),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = "Car rental only (excludes driver fee and deposit).",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimens.space16))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "With driver",
                    style = FleetlineType.BodyDefault,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Include a company driver (extra fee).",
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = criteria.withDriver, onCheckedChange = onWithDriverChange)
        }
        }

        if (error != null) {
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = error,
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(Modifier.height(Dimens.space16))
        BookingPrimaryButton(
            text = "Show available cars",
            onClick = onShowCars,
        )
    }
}

@Composable
private fun FilterSection(
    label: String,
    content: @Composable () -> Unit,
) {
    Text(
        text = label,
        style = FleetlineType.BodySupporting,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(Dimens.space8))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space8),
        content = { content() },
    )
}

@Composable
private fun FilterOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

private fun LocalDate.toEpochMillisUtc(): Long =
    atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()

private fun Long.toLocalDateUtc(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.of("UTC")).toLocalDate()

@Composable
private fun FleetContent(
    cars: List<Car>,
    onCarClick: (String) -> Unit,
) {
    Text(
        text = "Available fleet · ${cars.size} cars",
        style = FleetlineType.LabelMetadata,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(Dimens.space12))
    cars.forEachIndexed { index, car ->
        if (index > 0) {
            Spacer(Modifier.height(Dimens.space16))
        }
        CarListCard(car = car, onClick = { onCarClick(car.id) })
    }
}

@Composable
private fun LoadingContent() {
    Text(
        text = "Loading available cars...",
        style = FleetlineType.TitleCard,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(Dimens.space8))
    Text(
        text = "Checking fleet availability for your dates.",
        style = FleetlineType.BodyDefault,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(Dimens.space16))
    repeat(2) { index ->
        if (index > 0) {
            Spacer(Modifier.height(Dimens.space16))
        }
        CarSkeletonCard()
    }
}

@Composable
private fun ErrorContent(onRetry: () -> Unit) {
    Spacer(Modifier.height(64.dp))
    ErrorBadge()
    Spacer(Modifier.height(Dimens.space20))
    Text(
        text = "Couldn't load cars",
        style = FleetlineType.HeadingScreen,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(Dimens.space12))
    Text(
        text = "Check your internet connection, then try again.",
        style = FleetlineType.BodyDefault,
        color = MaterialTheme.colorScheme.onErrorContainer,
    )
    Spacer(Modifier.height(Dimens.space24))
    PrimaryPillButton(text = "Try again", onClick = onRetry)
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BrowseCarsDefaultPreview() {
    FleetlineTheme {
        BrowseCarsContent(
            state = BrowseCarsScreenState(),
            onCarClick = {},
            onStartDateChange = {},
            onEndDateChange = {},
            onWithDriverChange = {},
            onSeatsChange = {},
            onMaxBudgetChange = {},
            onTransmissionChange = {},
            onSizeChange = {},
            onFuelTypeChange = {},
            onShowCars = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BrowseCarsContentPreview() {
    FleetlineTheme {
        BrowseCarsContent(
            state = BrowseCarsScreenState(
                hasSearched = true,
                results = BrowseCarsUiState.Content(CarsRepository.cars),
            ),
            onCarClick = {},
            onStartDateChange = {},
            onEndDateChange = {},
            onWithDriverChange = {},
            onSeatsChange = {},
            onMaxBudgetChange = {},
            onTransmissionChange = {},
            onSizeChange = {},
            onFuelTypeChange = {},
            onShowCars = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BrowseCarsLoadingPreview() {
    FleetlineTheme {
        BrowseCarsContent(
            state = BrowseCarsScreenState(
                hasSearched = true,
                results = BrowseCarsUiState.Loading,
            ),
            onCarClick = {},
            onStartDateChange = {},
            onEndDateChange = {},
            onWithDriverChange = {},
            onSeatsChange = {},
            onMaxBudgetChange = {},
            onTransmissionChange = {},
            onSizeChange = {},
            onFuelTypeChange = {},
            onShowCars = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BrowseCarsErrorPreview() {
    FleetlineTheme {
        BrowseCarsContent(
            state = BrowseCarsScreenState(
                hasSearched = true,
                results = BrowseCarsUiState.Error,
            ),
            onCarClick = {},
            onStartDateChange = {},
            onEndDateChange = {},
            onWithDriverChange = {},
            onSeatsChange = {},
            onMaxBudgetChange = {},
            onTransmissionChange = {},
            onSizeChange = {},
            onFuelTypeChange = {},
            onShowCars = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun BrowseCarsValidationPreview() {
    FleetlineTheme {
        BrowseCarsContent(
            state = BrowseCarsScreenState(
                hasSearched = true,
                datesError = "End date must be after start date.",
            ),
            onCarClick = {},
            onStartDateChange = {},
            onEndDateChange = {},
            onWithDriverChange = {},
            onSeatsChange = {},
            onMaxBudgetChange = {},
            onTransmissionChange = {},
            onSizeChange = {},
            onFuelTypeChange = {},
            onShowCars = {},
            onRetry = {},
        )
    }
}
