package com.sgu.fleetline.ui.cars

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Loads the selected car together with its availability quote for the last
 * search window. Seeded preview cars stay local; API cars are refreshed from
 * `GET /cars/{id}`.
 */
class CarDetailsViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)
    private val carId: String = savedStateHandle.get<String>("carId").orEmpty()

    /** The rental window used for the availability quote, if any. */
    val criteria: BrowseCarsCriteria? = SearchSession.criteria

    private val _car = MutableStateFlow(CarsRepository.carById(carId))
    val car: StateFlow<Car?> = _car.asStateFlow()

    init {
        val local = CarsRepository.carById(carId)
        val apiId = local?.apiId
        if (apiId != null) {
            val criteria = SearchSession.criteria
            viewModelScope.launch {
                repository.carDetail(
                    carId = apiId,
                    startDate = criteria?.startDate,
                    endDate = criteria?.endDate,
                    withDriver = criteria?.withDriver ?: false,
                ).onSuccess { dto ->
                    val updated = dto.toCar()
                    CarsRepository.upsert(updated)
                    _car.value = updated
                }
            }
        }
    }
}
