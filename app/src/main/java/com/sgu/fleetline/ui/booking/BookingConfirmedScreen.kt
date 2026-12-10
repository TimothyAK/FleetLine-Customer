package com.sgu.fleetline.ui.booking

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.data.model.BookingPaymentStatusDto
import com.sgu.fleetline.data.repo.FleetlineRepository
import com.sgu.fleetline.ui.booking.components.BookingOutlinedButton
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.booking.components.BookingSuccessBadge
import com.sgu.fleetline.ui.booking.components.BookingTopBar
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.cars.components.CarImage
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingConfirmedUiState(
    val payment: BookingPaymentStatusDto? = null,
    val isPaying: Boolean = false,
    val errorMessage: String? = null,
    val paymentRedirectUrl: String? = null,
)

/**
 * Reads the confirmed draft created by [ReviewBookingScreen] and tracks the
 * pending payment returned by the API.
 */
class BookingConfirmedViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)
    private val bookingId: String = savedStateHandle.get<String>("bookingId").orEmpty()

    val draft: BookingDraft? = BookingStore.draft(bookingId)

    private val _state = MutableStateFlow(BookingConfirmedUiState())
    val state: StateFlow<BookingConfirmedUiState> = _state.asStateFlow()

    init {
        refreshPayment()
    }

    fun refreshPayment() {
        val remoteId = bookingId.toIntOrNull() ?: return
        viewModelScope.launch {
            repository.paymentStatus(remoteId)
                .onSuccess { status -> _state.update { it.copy(payment = status) } }
        }
    }

    fun retryPayment() {
        val remoteId = bookingId.toIntOrNull() ?: return
        if (_state.value.isPaying) return
        viewModelScope.launch {
            _state.update { it.copy(isPaying = true, errorMessage = null) }
            repository.payBooking(remoteId)
                .onSuccess { payment ->
                    _state.update {
                        it.copy(
                            isPaying = false,
                            paymentRedirectUrl = payment.redirectUrl,
                            errorMessage = if (payment.redirectUrl == null) {
                                "Payment couldn't be opened. Try again in a moment."
                            } else {
                                null
                            },
                        )
                    }
                    refreshPayment()
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isPaying = false,
                            errorMessage = FleetlineRepository.errorMessage(throwable),
                        )
                    }
                }
        }
    }

    fun consumeRedirect() {
        _state.update { it.copy(paymentRedirectUrl = null) }
    }
}

/**
 * Booking confirmed step (mockups 12, 38 and 47).
 */
@Composable
fun BookingConfirmedScreen(
    onBack: () -> Unit,
    onViewBooking: (bookingId: String) -> Unit,
    onBrowseCars: () -> Unit,
    viewModel: BookingConfirmedViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val draft = viewModel.draft

    LaunchedEffect(state.paymentRedirectUrl) {
        val url = state.paymentRedirectUrl
        if (!url.isNullOrBlank()) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            viewModel.consumeRedirect()
        }
    }

    if (draft == null) {
        MissingBookingContent(
            title = "Booking confirmed",
            onBack = onBack,
        )
    } else {
        BookingConfirmedContent(
            draft = draft,
            onBack = onBack,
            onViewBooking = { onViewBooking(draft.bookingId) },
            onBrowseCars = onBrowseCars,
            payment = state.payment,
            isPaying = state.isPaying,
            paymentError = state.errorMessage,
            onRetryPayment = viewModel::retryPayment,
            onRefreshPayment = viewModel::refreshPayment,
        )
    }
}

@Composable
private fun BookingConfirmedContent(
    draft: BookingDraft,
    onBack: () -> Unit,
    onViewBooking: () -> Unit,
    onBrowseCars: () -> Unit,
    payment: BookingPaymentStatusDto? = null,
    isPaying: Boolean = false,
    paymentError: String? = null,
    onRetryPayment: () -> Unit = {},
    onRefreshPayment: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BookingTopBar(title = "Booking confirmed", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space24))
            BookingSuccessBadge()
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "You’re all booked",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "Your rental is confirmed. Find your car and assigned " +
                    "driver details in My Bookings.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space24))
            ConfirmedBookingCard(draft = draft)

            if (payment != null) {
                Spacer(Modifier.height(Dimens.space16))
                PaymentStatusCard(
                    status = payment,
                    isPaying = isPaying,
                    errorMessage = paymentError,
                    onRetryPayment = onRetryPayment,
                    onRefreshPayment = onRefreshPayment,
                )
            }

            Spacer(Modifier.height(Dimens.space16))
            BookingPrimaryButton(
                text = "View my booking",
                onClick = onViewBooking,
            )
            Spacer(Modifier.height(Dimens.space12))
            BookingOutlinedButton(
                text = "Browse more cars",
                onClick = onBrowseCars,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun PaymentStatusCard(
    status: BookingPaymentStatusDto,
    isPaying: Boolean,
    errorMessage: String?,
    onRetryPayment: () -> Unit,
    onRefreshPayment: () -> Unit,
) {
    val payment = status.payment
    val paymentStatus = payment?.status
    val isPaid = paymentStatus != null && paymentStatus in PAID_STATUSES
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
    ) {
        Text(
            text = "Payment",
            style = FleetlineType.TitleCard,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = "Booking status: ${status.bookingStatus.replace('_', ' ')}",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (payment != null) {
            Spacer(Modifier.height(Dimens.space8))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Amount",
                    style = FleetlineType.BodyDefault,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = payment.amount?.let { FleetlineRepository.formatIdr(it) } ?: "—",
                    style = FleetlineType.LabelLink,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = "Status: ${(payment.status ?: "pending").replace('_', ' ')}",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (errorMessage != null) {
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = errorMessage,
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (!isPaid) {
            Spacer(Modifier.height(Dimens.space12))
            BookingPrimaryButton(
                text = if (isPaying) "Opening payment..." else "Complete payment",
                onClick = onRetryPayment,
                enabled = !isPaying,
            )
        }
        Spacer(Modifier.height(Dimens.space8))
        BookingOutlinedButton(
            text = "Refresh payment status",
            onClick = onRefreshPayment,
        )
    }
}

private val PAID_STATUSES = setOf("settlement", "capture", "paid", "success")

@Composable
private fun ConfirmedBookingCard(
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
            text = draft.reference,
            style = FleetlineType.LabelMetadata,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space6))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CarImage(
                photoUrl = draft.car.photoUrl,
                contentDescription = draft.car.model,
                modifier = Modifier
                    .width(88.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(Dimens.radiusField)),
            )
            Spacer(Modifier.width(Dimens.space12))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draft.car.model,
                    style = FleetlineType.TitleCard,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (draft.car.plate.isNotBlank()) {
                    Spacer(Modifier.height(Dimens.space4))
                    Text(
                        text = draft.car.plate,
                        style = FleetlineType.BodySupporting,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.height(Dimens.space12))
        Text(
            text = "${BookingFormat.confirmedDate(draft.dates.startDate)}, " +
                BookingFormat.confirmedTime(draft.dates.startTime),
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = "${BookingFormat.confirmedDate(draft.dates.endDate)}, " +
                BookingFormat.confirmedTime(draft.dates.endTime),
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = "${draft.dates.durationLabel} · IST",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingConfirmedInnovaPreview() {
    FleetlineTheme {
        BookingConfirmedContent(
            draft = sampleBookingDraft(CarsRepository.cars[0]),
            onBack = {},
            onViewBooking = {},
            onBrowseCars = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingConfirmedHondaPreview() {
    FleetlineTheme {
        BookingConfirmedContent(
            draft = sampleBookingDraft(CarsRepository.cars[1]),
            onBack = {},
            onViewBooking = {},
            onBrowseCars = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun BookingConfirmedCretaPreview() {
    FleetlineTheme {
        BookingConfirmedContent(
            draft = sampleBookingDraft(CarsRepository.cars[2]),
            onBack = {},
            onViewBooking = {},
            onBrowseCars = {},
        )
    }
}
