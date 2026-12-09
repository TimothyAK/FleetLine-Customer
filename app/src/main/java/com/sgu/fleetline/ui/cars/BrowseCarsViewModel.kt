package com.sgu.fleetline.ui.cars

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class BrowseCarsScreenState(
    val criteria: BrowseCarsCriteria = BrowseCarsCriteria.default(),
    val datesError: String? = null,
    val hasSearched: Boolean = false,
    val results: BrowseCarsUiState = BrowseCarsUiState.Loading,
    val errorMessage: String? = null,
)

/**
 * Holds Browse cars state. Cars are loaded only after the user confirms a
 * valid rental period (matching the API requirement for startDate + endDate).
 */
class BrowseCarsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)

    private val _state = MutableStateFlow(BrowseCarsScreenState())
    val state: StateFlow<BrowseCarsScreenState> = _state.asStateFlow()

    private var loadJob: Job? = null

    fun onStartDateChange(date: LocalDate) = updateCriteria { it.copy(startDate = date) }
    fun onEndDateChange(date: LocalDate) = updateCriteria { it.copy(endDate = date) }

    fun onWithDriverChange(value: Boolean) = updateCriteria { it.copy(withDriver = value) }

    fun onSeatsChange(value: String) = updateCriteria {
        val digits = value.filter(Char::isDigit)
        it.copy(seats = digits.toIntOrNull())
    }

    fun onMaxBudgetChange(value: String) = updateCriteria {
        val digits = value.filter(Char::isDigit)
        it.copy(maxBudget = digits.toLongOrNull())
    }

    fun onTransmissionChange(value: CarTransmission?) = updateCriteria { it.copy(transmission = value) }
    fun onSizeChange(value: CarSize?) = updateCriteria { it.copy(size = value) }
    fun onFuelTypeChange(value: CarFuelType?) = updateCriteria { it.copy(fuelType = value) }

    private fun updateCriteria(transform: (BrowseCarsCriteria) -> BrowseCarsCriteria) {
        _state.update { current ->
            val updated = transform(current.criteria)
            current.copy(
                criteria = updated,
                // Re-validate live once the user has already attempted a search.
                datesError = if (current.hasSearched) updated.validationError() else null,
            )
        }
    }

    fun showCars() {
        val current = _state.value
        val error = current.criteria.validationError()
        if (error != null) {
            _state.update { it.copy(hasSearched = true, datesError = error) }
            return
        }
        _state.update {
            it.copy(
                hasSearched = true,
                datesError = null,
                results = BrowseCarsUiState.Loading,
                errorMessage = null,
            )
        }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val criteria = current.criteria
            repository.availableCars(
                startDate = criteria.startDate,
                endDate = criteria.endDate,
                withDriver = criteria.withDriver,
                seats = criteria.seats,
                transmission = criteria.transmission?.apiValue,
                size = criteria.size?.apiValue,
                fuelType = criteria.fuelType?.apiValue,
                maxBudget = criteria.maxBudget,
            ).onSuccess { response ->
                val cars = response.cars.map { it.toCar() }
                // Keep the selected window so car details and booking reuse it.
                SearchSession.criteria = criteria
                if (cars.isNotEmpty()) CarsRepository.replaceAll(cars)
                _state.update {
                    it.copy(
                        results = BrowseCarsUiState.Content(cars),
                        errorMessage = null,
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        results = BrowseCarsUiState.Error,
                        errorMessage = FleetlineRepository.errorMessage(throwable),
                    )
                }
            }
        }
    }

    fun retry() {
        if (_state.value.criteria.isValid()) showCars()
    }
}
