package com.sgu.fleetline.ui.cars

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sgu.fleetline.data.model.CarDetailDto
import com.sgu.fleetline.data.model.CarInPeriodDto
import com.sgu.fleetline.data.model.QuoteDto
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** A car in the customer fleet. */
data class Car(
    val id: String,
    val model: String,
    val specs: String,
    val plate: String,
    val color: String,
    val fuelType: String,
    val seats: String,
    val category: String,
    val apiId: Int? = null,
    val year: Int? = null,
    val transmission: String? = null,
    val dailyPrice: Long? = null,
    val depositAmount: Long? = null,
    val available: Boolean = true,
    val driverAvailable: Boolean? = null,
    val photoUrl: String? = null,
    val quote: QuoteDto? = null,
)

enum class CarTransmission(val apiValue: String, val label: String) {
    MANUAL("manual", "Manual"),
    AUTOMATIC("automatic", "Automatic"),
}

enum class CarSize(val apiValue: String, val label: String) {
    COMPACT("compact", "Compact"),
    SEDAN("sedan", "Sedan"),
    SUV("suv", "SUV"),
    MPV("mpv", "MPV"),
    VAN("van", "Van"),
}

enum class CarFuelType(val apiValue: String, val label: String) {
    PETROL("petrol", "Petrol"),
    DIESEL("diesel", "Diesel"),
    ELECTRIC("electric", "Electric"),
    HYBRID("hybrid", "Hybrid"),
}

/** Selected rental window and filters used to search available cars. */
data class BrowseCarsCriteria(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val withDriver: Boolean = false,
    val seats: Int? = null,
    val transmission: CarTransmission? = null,
    val size: CarSize? = null,
    val fuelType: CarFuelType? = null,
    val maxBudget: Long? = null,
) {
    // Default pick-up/return time used when building API date-time params.
    val start: LocalDateTime get() = LocalDateTime.of(startDate, DEFAULT_TIME)
    val end: LocalDateTime get() = LocalDateTime.of(endDate, DEFAULT_TIME)

    /** Validation against the API rules (evaluated with [today]). */
    fun validationError(today: LocalDate = LocalDate.now()): String? = when {
        startDate.isBefore(today) -> "Start date can't be in the past."
        !endDate.isAfter(startDate) -> "End date must be after start date."
        ChronoUnit.DAYS.between(startDate, endDate) > 30L ->
            "Rental period can't be longer than 30 days."
        maxBudget != null && maxBudget < 0L -> "Max budget can't be negative."
        else -> null
    }

    fun isValid(today: LocalDate = LocalDate.now()): Boolean = validationError(today) == null

    companion object {
        private val DEFAULT_TIME: LocalTime = LocalTime.of(9, 0)

        fun default(today: LocalDate = LocalDate.now()): BrowseCarsCriteria = BrowseCarsCriteria(
            startDate = today.plusDays(1),
            endDate = today.plusDays(3),
        )
    }
}

object BrowseDateFormat {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)

    fun date(date: LocalDate): String = date.format(dateFormatter)
}

/** Last car-search criteria, shared with the details and booking steps. */
object SearchSession {
    var criteria: BrowseCarsCriteria? = null
    var selectedCar: Car? = null
}

/**
 * UI state for the Browse cars screen.
 *
 * [Loading] and [Error] render the dedicated states from mockups 25 and 26.
 * [Content] renders the available fleet list from mockup 08.
 */
sealed interface BrowseCarsUiState {
    data object Loading : BrowseCarsUiState
    data object Error : BrowseCarsUiState
    data class Content(val cars: List<Car>) : BrowseCarsUiState
}

/**
 * Sample fleet data matching the mockups and the fallback used by previews.
 * Runtime data from the API replaces this list after a search.
 */
object CarsRepository {

    // Sample fleet data removed; UI now fetches from API.
    var cars: List<Car> by mutableStateOf(emptyList())
        private set

    fun carById(id: String?): Car? = cars.firstOrNull { it.id == id }

    fun replaceAll(remoteCars: List<Car>) {
        cars = remoteCars
    }

    fun upsert(car: Car) {
        val index = cars.indexOfFirst { it.id == car.id }
        cars = if (index >= 0) {
            cars.toMutableList().also { it[index] = car }
        } else {
            cars + car
        }
    }
}

/** Joins only the non-blank parts with a middle dot, e.g. "White · Petrol · 5 seats". */
internal fun carLine(vararg parts: String?): String =
    parts.filterNotNull().filter { it.isNotBlank() }.joinToString(" · ")

internal fun CarInPeriodDto.toCar(): Car = Car(
    id = id.toString(),
    apiId = id,
    model = "$brand $model".trim(),
    specs = carLine(
        if (seats > 0) "$seats seats" else null,
        fuelType?.replaceFirstChar { it.uppercase() },
        color,
    ),
    plate = licensePlate.orEmpty(),
    color = color.orEmpty(),
    fuelType = fuelType?.replaceFirstChar { it.uppercase() }.orEmpty(),
    seats = if (seats > 0) "$seats seats" else "",
    category = size?.labelForSize().orEmpty(),
    year = year,
    transmission = transmission?.labelForTransmission(),
    dailyPrice = dailyPrice,
    depositAmount = depositAmount,
    available = available,
    photoUrl = photoUrl,
    quote = quote,
)

internal fun CarDetailDto.toCar(): Car = Car(
    id = id.toString(),
    apiId = id,
    model = "$brand $model".trim(),
    specs = carLine(
        if (seats > 0) "$seats seats" else null,
        fuelType?.replaceFirstChar { it.uppercase() },
        color,
    ),
    plate = licensePlate.orEmpty(),
    color = color.orEmpty(),
    fuelType = fuelType?.replaceFirstChar { it.uppercase() }.orEmpty(),
    seats = if (seats > 0) "$seats seats" else "",
    category = size?.labelForSize().orEmpty(),
    year = year,
    transmission = transmission?.labelForTransmission(),
    dailyPrice = dailyPrice,
    depositAmount = depositAmount,
    available = availability?.available ?: true,
    driverAvailable = availability?.driverAvailable,
    photoUrl = photoUrl,
    quote = availability?.quote,
)

private fun String.labelForTransmission(): String = when (lowercase(Locale.ENGLISH)) {
    "manual" -> "Manual"
    "automatic" -> "Automatic"
    else -> replaceFirstChar { it.uppercase() }
}

private fun String.labelForSize(): String = when (lowercase(Locale.ENGLISH)) {
    "compact" -> "Compact"
    "sedan" -> "Sedan"
    "suv" -> "SUV"
    "mpv" -> "MPV"
    "van" -> "Van"
    else -> replaceFirstChar { it.uppercase() }
}
