package com.sgu.fleetline.ui.bookingdetail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import com.sgu.fleetline.ui.bookings.BookingRecord
import com.sgu.fleetline.ui.bookings.BookingsRepository
import com.sgu.fleetline.ui.bookings.toRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingDetailUiState(
    val booking: BookingRecord? = null,
    val isLoading: Boolean = false,
    val isCancelling: Boolean = false,
    val isPaymentPending: Boolean = false,
    val paymentStatus: String? = null,
    val depositStatus: String? = null,
    val isPaying: Boolean = false,
    val paymentRedirectUrl: String? = null,
    val errorMessage: String? = null,
)

/** Loads a booking from the API and performs the pending-payment cancellation. */
class BookingDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)
    private val bookingId: String = savedStateHandle.get<String>("bookingId").orEmpty()
    private var paymentResolved = false

    private val _state = MutableStateFlow(
        BookingDetailUiState(booking = BookingsRepository.bookingById(bookingId)),
    )
    val state: StateFlow<BookingDetailUiState> = _state.asStateFlow()

    init {
        val remoteId = bookingId.toIntOrNull()
        if (remoteId != null) {
            viewModelScope.launch {
                _state.update { it.copy(isLoading = true) }
                repository.booking(remoteId)
                    .onSuccess { dto ->
                        val record = dto.toRecord()
                        BookingsRepository.upsertRemote(record)
                        _state.update { current ->
                            current.copy(
                                booking = record,
                                isLoading = false,
                                depositStatus = current.depositStatus ?: dto.depositStatus,
                                // The payment endpoint is authoritative once it answers.
                                isPaymentPending = if (paymentResolved) {
                                    current.isPaymentPending
                                } else {
                                    dto.status == PENDING_PAYMENT_STATUS
                                },
                            )
                        }
                        refreshPayment(remoteId)
                    }
                    .onFailure { throwable ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = FleetlineRepository.errorMessage(throwable),
                            )
                        }
                    }
            }
        }
    }

    /** Refreshes the payment status so the pay CTA reflects the latest state. */
    fun refreshPayment() {
        val remoteId = bookingId.toIntOrNull() ?: return
        refreshPayment(remoteId)
    }

    private fun refreshPayment(remoteId: Int) {
        viewModelScope.launch {
            repository.paymentStatus(remoteId)
                .onSuccess { status ->
                    val paymentStatus = status.payment?.status?.lowercase()
                    paymentResolved = true
                    _state.update {
                        it.copy(
                            paymentStatus = status.payment?.status,
                            depositStatus = status.depositStatus ?: it.depositStatus,
                            isPaymentPending = paymentStatus == PENDING_STATUS ||
                                (status.payment == null &&
                                    status.bookingStatus == PENDING_PAYMENT_STATUS),
                        )
                    }
                }
        }
    }

    /** Opens the pending booking's payment page so the customer can pay. */
    fun completePayment() {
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
                    refreshPayment(remoteId)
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

    fun consumePaymentRedirect() {
        _state.update { it.copy(paymentRedirectUrl = null) }
    }

    fun cancel(onCancelled: (String) -> Unit) {
        if (_state.value.isCancelling) return
        val remoteId = bookingId.toIntOrNull()
        if (remoteId == null) {
            onCancelled(bookingId)
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isCancelling = true, errorMessage = null) }
            repository.cancelBooking(remoteId)
                .onSuccess { dto ->
                    BookingsRepository.upsertRemote(dto.toRecord())
                    _state.update { it.copy(isCancelling = false) }
                    onCancelled(bookingId)
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isCancelling = false,
                            errorMessage = FleetlineRepository.errorMessage(throwable),
                        )
                    }
                }
        }
    }

    private companion object {
        const val PENDING_PAYMENT_STATUS = "pending_payment"
        const val PENDING_STATUS = "pending"
    }
}
