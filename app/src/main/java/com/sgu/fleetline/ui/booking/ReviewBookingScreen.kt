package com.sgu.fleetline.ui.booking

import android.app.Application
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
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.data.repo.FleetlineRepository
import com.sgu.fleetline.ui.booking.components.BookingCarSummaryCard
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.booking.components.BookingTopBar
import com.sgu.fleetline.ui.booking.components.PriceSummaryCard
import com.sgu.fleetline.ui.bookings.BookingsRepository
import com.sgu.fleetline.ui.bookings.toRecord
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewBookingUiState(
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val readiness: com.sgu.fleetline.data.model.ReadinessDto? = null,
)

/** Resolves the draft saved when the customer chose to rent the car. */
class ReviewBookingViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)
    private val bookingId: String = savedStateHandle.get<String>("bookingId").orEmpty()

    val draft: BookingDraft? = BookingStore.draft(bookingId)

    private val _state = MutableStateFlow(ReviewBookingUiState())
    val state: StateFlow<ReviewBookingUiState> = _state.asStateFlow()

    init {
        val currentDraft = draft
        val carId = currentDraft?.car?.apiId
        if (currentDraft != null && carId != null) {
            viewModelScope.launch {
                repository.bookingReadiness(
                    withDriver = currentDraft.withDriver,
                    endDate = currentDraft.dates.endDate,
                ).onSuccess { readiness ->
                    _state.update { it.copy(readiness = readiness) }
                }
            }
        }
    }

    fun confirm(onConfirmed: (bookingId: String) -> Unit) {
        val currentDraft = draft ?: return
        if (_state.value.isSubmitting) return
        val carId = currentDraft.car.apiId
        if (carId == null) {
            // Seeded preview car: keep the local mock confirmation.
            if (BookingStore.confirm(bookingId)) onConfirmed(bookingId)
            return
        }
        viewModelScope.launch {
            _state.value = ReviewBookingUiState(isSubmitting = true)
            repository.createBooking(
                carId = carId,
                start = currentDraft.dates.start,
                end = currentDraft.dates.end,
                withDriver = currentDraft.withDriver,
            ).onSuccess { response ->
                val created = response.booking
                val confirmed = currentDraft.copy(
                    bookingId = created.id.toString(),
                    reference = "#${created.bookingCode}",
                )
                BookingStore.saveConfirmed(confirmed)
                BookingsRepository.upsertRemote(created.toRecord())
                _state.value = ReviewBookingUiState()
                onConfirmed(confirmed.bookingId)
            }.onFailure { throwable ->
                _state.value = ReviewBookingUiState(
                    errorMessage = FleetlineRepository.errorMessage(throwable),
                )
            }
        }
    }
}

/**
 * Review booking step (mockups 11, 37 and 47). Everything shown here comes
 * from the draft created when the customer tapped "Rent this car".
 */
@Composable
fun ReviewBookingScreen(
    onBack: () -> Unit,
    onConfirmed: (bookingId: String) -> Unit,
    viewModel: ReviewBookingViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val draft = viewModel.draft
    if (draft == null) {
        MissingBookingContent(
            title = "Review booking",
            onBack = onBack,
        )
    } else {
        ReviewBookingContent(
            draft = draft,
            onBack = onBack,
            onConfirm = { viewModel.confirm(onConfirmed) },
            isSubmitting = state.isSubmitting,
            errorMessage = state.errorMessage,
            isReady = state.readiness?.ready != false,
            readinessMessage = state.readiness?.missing
                ?.joinToString("\n") { it.message }
                ?.takeIf { it.isNotBlank() },
        )
    }
}

@Composable
private fun ReviewBookingContent(
    draft: BookingDraft,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    isReady: Boolean = true,
    readinessMessage: String? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookingTopBar(title = "Review booking", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "Review your booking",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space16))
            BookingCarSummaryCard(car = draft.car)

            Spacer(Modifier.height(Dimens.space12))
            RentalPeriodCard(draft = draft)

            Spacer(Modifier.height(Dimens.space12))
            PriceSummaryCard(
                quote = draft.car.quote,
                periodLabel = draft.pricePeriodLabel(),
                dailyPrice = draft.car.dailyPrice,
                depositAmount = draft.car.depositAmount,
            )

            Spacer(Modifier.height(Dimens.space12))
            CustomerCard(draft = draft)

            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "A driver will be assigned to your booking. " +
                    "You can find their details in My Bookings.",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (!isReady) {
                Spacer(Modifier.height(Dimens.space12))
                Text(
                    text = "Complete these items before booking:",
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.error,
                )
                if (readinessMessage != null) {
                    Spacer(Modifier.height(Dimens.space4))
                    Text(
                        text = readinessMessage,
                        style = FleetlineType.BodySupporting,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(Dimens.space12))
                Text(
                    text = errorMessage,
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(Modifier.height(Dimens.space16))
            BookingPrimaryButton(
                text = if (isSubmitting) "Creating booking..." else "Confirm booking",
                onClick = onConfirm,
                enabled = !isSubmitting && isReady,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun RentalPeriodCard(
    draft: BookingDraft,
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
            text = "Rental period",
            style = FleetlineType.TitleCard,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space12))
        Text(
            text = "Start · IST",
            style = FleetlineType.LabelMetadata,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = BookingFormat.reviewDateTime(draft.dates, isStart = true),
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space12))
        Text(
            text = "End · IST",
            style = FleetlineType.LabelMetadata,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = BookingFormat.reviewDateTime(draft.dates, isStart = false),
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space12))
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Duration",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = draft.dates.durationLabel,
                style = FleetlineType.LabelLink,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** "12 Dec 2026 – 14 Dec 2026 · 2 days" shown above the price summary lines. */
private fun BookingDraft.pricePeriodLabel(): String {
    val days = car.quote?.days
        ?: ChronoUnit.DAYS.between(dates.startDate, dates.endDate).toInt()
    val dayLabel = if (days == 1) "1 day" else "$days days"
    return "${BookingFormat.fieldDate(dates.startDate)} – " +
        "${BookingFormat.fieldDate(dates.endDate)} · $dayLabel"
}

@Composable
private fun CustomerCard(
    draft: BookingDraft,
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
            text = "Customer",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = draft.customerName,
            style = FleetlineType.TitleCard,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = draft.customerPhone,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Fallback when a draft is no longer available (e.g. a stale deep link). */
@Composable
internal fun MissingBookingContent(
    title: String,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookingTopBar(title = title, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "This booking is no longer available.",
                style = FleetlineType.HeadingSection,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "Return to Browse cars and choose your dates again.",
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
private fun ReviewBookingInnovaPreview() {
    FleetlineTheme {
        ReviewBookingContent(
            draft = sampleBookingDraft(CarsRepository.cars[0]),
            onBack = {},
            onConfirm = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun ReviewBookingHondaPreview() {
    FleetlineTheme {
        ReviewBookingContent(
            draft = sampleBookingDraft(CarsRepository.cars[1]),
            onBack = {},
            onConfirm = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun ReviewBookingCretaPreview() {
    FleetlineTheme {
        ReviewBookingContent(
            draft = sampleBookingDraft(CarsRepository.cars[2]),
            onBack = {},
            onConfirm = {},
        )
    }
}
