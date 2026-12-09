package com.sgu.fleetline.ui.bookings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Holds the bookings shown on the My bookings screen. The tab itself is owned
 * by navigation so the selected tab survives configuration changes and can be
 * deep-linked.
 */
data class BookingsUiState(
    val bookings: List<BookingRecord> = BookingsRepository.bookings,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class BookingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)

    private val _state = MutableStateFlow(BookingsUiState())
    val state: StateFlow<BookingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            repository.bookings()
                .onSuccess { remote ->
                    val records = remote.map { it.toRecord() }
                    BookingsRepository.replaceRemote(records)
                    _state.update {
                        it.copy(bookings = records, isLoading = false, errorMessage = null)
                    }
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
