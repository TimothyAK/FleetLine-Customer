package com.sgu.fleetline.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.model.BookingDto
import com.sgu.fleetline.data.repo.FleetlineRepository
import com.sgu.fleetline.ui.cars.BrowseCarsCriteria
import com.sgu.fleetline.ui.cars.Car
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.cars.SearchSession
import com.sgu.fleetline.ui.cars.toCar
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CarUi(
    val id: String,
    val model: String,
    val specs: String,
    val plate: String,
    val photoUrl: String? = null,
)

data class BookingUi(
    val id: String,
    val reference: String,
    val status: String,
    val model: String,
    val period: String,
)

/** State of the "Featured cars" card on Home. */
sealed interface FeaturedCarsState {
    data object Loading : FeaturedCarsState
    data class Content(val car: CarUi) : FeaturedCarsState
    data object Empty : FeaturedCarsState
    data class Error(val message: String) : FeaturedCarsState
}

data class HomeUiState(
    val greeting: String,
    val subtitle: String,
    val featuredCars: FeaturedCarsState,
    /** Default window used to fetch the featured car; shown on Home. */
    val featuredWindow: BrowseCarsCriteria = BrowseCarsCriteria.default(),
    val upcomingBooking: BookingUi?,
)

/**
 * Home dashboard state. Greeting and the next booking come from the API
 * session; the seeded values keep previews and the signed-out shell populated.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)
    private val session = repository.sessionStore

    private val _state = MutableStateFlow(
        HomeUiState(
            greeting = "Good morning, Priya",
            subtitle = "Find the right car for your plans.",
            featuredCars = FeaturedCarsState.Loading,
            featuredWindow = BrowseCarsCriteria.default(),
            upcomingBooking = BookingUi(
                id = "BK-2096",
                reference = "#BK-2096",
                status = "Upcoming",
                model = "Toyota Innova Crysta",
                period = "2 Dec, 10:00 AM – 4 Dec, 10:00 AM",
            ),
        ),
    )
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var featuredCarsJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val name = session.userNameFlow.first()?.substringBefore(' ')
            if (!name.isNullOrBlank()) {
                _state.update { it.copy(greeting = "Good morning, $name") }
            }
            repository.bookings().onSuccess { bookings ->
                val next = bookings
                    .filter { it.status in UPCOMING_STATUSES }
                    .minByOrNull { it.startDate }
                _state.update { it.copy(upcomingBooking = next?.toBookingUi()) }
            }
        }
        refreshFeaturedCars()
    }

    /** Loads the first car available in the default rental window. */
    fun refreshFeaturedCars() {
        featuredCarsJob?.cancel()
        _state.update { it.copy(featuredCars = FeaturedCarsState.Loading) }
        featuredCarsJob = viewModelScope.launch {
            val criteria = BrowseCarsCriteria.default()
            repository.availableCars(
                startDate = criteria.startDate,
                endDate = criteria.endDate,
                withDriver = false,
                seats = null,
                transmission = null,
                size = null,
                fuelType = null,
                maxBudget = null,
            ).onSuccess { response ->
                val car = response.cars.firstOrNull()?.toCar()
                if (car != null) {
                    // Keep the car resolvable on the details screen and reuse
                    // the same window for its quote and the booking.
                    CarsRepository.upsert(car)
                    SearchSession.criteria = criteria
                }
                _state.update {
                    it.copy(
                        featuredWindow = criteria,
                        featuredCars = if (car == null) {
                            FeaturedCarsState.Empty
                        } else {
                            FeaturedCarsState.Content(car.toHomeCarUi())
                        },
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        featuredCars = FeaturedCarsState.Error(
                            FleetlineRepository.errorMessage(throwable),
                        ),
                    )
                }
            }
        }
    }

    private fun Car.toHomeCarUi(): CarUi = CarUi(
        id = id,
        model = model,
        specs = specs,
        plate = plate,
        photoUrl = photoUrl,
    )

    private fun BookingDto.toBookingUi(): BookingUi = BookingUi(
        id = id.toString(),
        reference = "#$bookingCode",
        status = status.toHomeStatus(),
        model = "${car.brand} ${car.model}".trim(),
        period = periodLabel(startDate, endDate),
    )

    private fun periodLabel(start: String, end: String): String {
        val formatter = DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.ENGLISH)
        val startText = FleetlineRepository.parseApiDateTime(start)?.format(formatter) ?: start
        val endText = FleetlineRepository.parseApiDateTime(end)?.format(formatter) ?: end
        return "$startText – $endText"
    }

    private fun String.toHomeStatus(): String = when (this) {
        "pending_payment" -> "Awaiting payment"
        "in_progress" -> "Active"
        "completed" -> "Completed"
        "cancelled" -> "Cancelled"
        "expired" -> "Expired"
        else -> "Upcoming"
    }

    private companion object {
        val UPCOMING_STATUSES = setOf("pending_payment", "confirmed", "upcoming", "in_progress")
    }
}
