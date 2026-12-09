package com.sgu.fleetline.ui.booking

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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.booking.components.BookingCarSummaryCard
import com.sgu.fleetline.ui.booking.components.BookingPickerField
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.booking.components.BookingTopBar
import com.sgu.fleetline.ui.cars.Car
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.cars.SearchSession
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RentalDatesUiState(
    val car: Car,
    val dates: BookingDates = BookingDates.sample(),
    val withDriver: Boolean = false,
) {
    val isValid: Boolean get() = dates.isValid
    val durationLabel: String get() = dates.durationLabel
}

/** Owns the editable rental window for the car supplied by the route. */
class RentalDatesViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val initialDates: BookingDates = SearchSession.criteria?.let { criteria ->
        val defaultTime = LocalTime.of(9, 0)
        BookingDates(
            startDate = criteria.startDate,
            startTime = defaultTime,
            endDate = criteria.endDate,
            endTime = defaultTime,
        )
    } ?: BookingDates.sample()

    private val _state = MutableStateFlow(
        RentalDatesUiState(
            car = CarsRepository.carById(savedStateHandle.get<String>("carId"))
                ?: CarsRepository.cars.first(),
            dates = initialDates,
            withDriver = SearchSession.criteria?.withDriver ?: false,
        ),
    )
    val state: StateFlow<RentalDatesUiState> = _state.asStateFlow()

    fun onDatesChange(value: BookingDates) {
        _state.update { it.copy(dates = value) }
    }

    fun onWithDriverChange(value: Boolean) {
        _state.update { it.copy(withDriver = value) }
    }

    fun createDraft(): BookingDraft? {
        val current = _state.value
        if (!current.isValid) return null
        return BookingStore.saveDraft(
            car = current.car,
            dates = current.dates,
            withDriver = current.withDriver,
        )
    }
}

/**
 * Rental dates step (mockups 10, 36 and 45). The route carries the car id and
 * the view model resolves it, so the screen is shared by every fleet car.
 */
@Composable
fun RentalDatesScreen(
    onBack: () -> Unit,
    onContinue: (bookingId: String) -> Unit,
    viewModel: RentalDatesViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RentalDatesContent(
        state = state,
        onBack = onBack,
        onDatesChange = viewModel::onDatesChange,
        onWithDriverChange = viewModel::onWithDriverChange,
        onContinue = {
            viewModel.createDraft()?.let { draft -> onContinue(draft.bookingId) }
        },
    )
}

private enum class DateField { Start, End }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RentalDatesContent(
    state: RentalDatesUiState,
    onBack: () -> Unit,
    onDatesChange: (BookingDates) -> Unit,
    onWithDriverChange: (Boolean) -> Unit,
    onContinue: () -> Unit,
) {
    var activeDateField by remember { mutableStateOf<DateField?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookingTopBar(title = "Rental dates", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space16))
            BookingCarSummaryCard(car = state.car)

            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "When do you need the car?",
                style = FleetlineType.HeadingSection,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "All dates are in IST.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "Rental start",
                style = FleetlineType.LabelLink,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            BookingPickerField(
                label = "Start date",
                value = BookingFormat.fieldDate(state.dates.startDate),
                onClick = { activeDateField = DateField.Start },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "Rental end",
                style = FleetlineType.LabelLink,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            BookingPickerField(
                label = "End date",
                value = BookingFormat.fieldDate(state.dates.endDate),
                onClick = { activeDateField = DateField.End },
                modifier = Modifier.fillMaxWidth(),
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
                Switch(
                    checked = state.withDriver,
                    onCheckedChange = onWithDriverChange,
                )
            }

            Spacer(Modifier.height(Dimens.space16))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.radiusCard))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(Dimens.space16),
            ) {
                Text(
                    text = state.durationLabel,
                    style = FleetlineType.TitleCompact,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(Dimens.space4))
                Text(
                    text = "End date must be after the start date.",
                    style = FleetlineType.BodySupporting,
                    color = if (state.isValid) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }

            Spacer(Modifier.height(Dimens.space16))
            BookingPrimaryButton(
                text = "Continue to review",
                onClick = onContinue,
                enabled = state.isValid,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }

    activeDateField?.let { field ->
        DatePickerModal(
            initialDate = if (field == DateField.Start) {
                state.dates.startDate
            } else {
                state.dates.endDate
            },
            onDismiss = { activeDateField = null },
            onConfirm = { date ->
                onDatesChange(
                    if (field == DateField.Start) {
                        state.dates.copy(startDate = date)
                    } else {
                        state.dates.copy(endDate = date)
                    },
                )
                activeDateField = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerModal(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli(),
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val selected = pickerState.selectedDateMillis
                    if (selected != null) {
                        onConfirm(
                            Instant.ofEpochMilli(selected)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate(),
                        )
                    } else {
                        onDismiss()
                    }
                },
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    ) {
        DatePicker(state = pickerState)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun RentalDatesInnovaPreview() {
    FleetlineTheme {
        RentalDatesContent(
            state = RentalDatesUiState(car = CarsRepository.cars[0]),
            onBack = {},
            onDatesChange = {},
            onWithDriverChange = {},
            onContinue = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun RentalDatesHondaPreview() {
    FleetlineTheme {
        RentalDatesContent(
            state = RentalDatesUiState(car = CarsRepository.cars[1]),
            onBack = {},
            onDatesChange = {},
            onWithDriverChange = {},
            onContinue = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun RentalDatesCretaPreview() {
    FleetlineTheme {
        RentalDatesContent(
            state = RentalDatesUiState(car = CarsRepository.cars[2]),
            onBack = {},
            onDatesChange = {},
            onWithDriverChange = {},
            onContinue = {},
        )
    }
}
