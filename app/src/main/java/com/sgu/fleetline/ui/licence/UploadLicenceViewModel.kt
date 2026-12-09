package com.sgu.fleetline.ui.licence

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class UploadLicenceUiState(
    val isUploading: Boolean = false,
    val errorMessage: String? = null,
)

/** Submits the licence details and (optionally) the picked photo in one call. */
class UploadLicenceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)

    private val _state = MutableStateFlow(UploadLicenceUiState())
    val state: StateFlow<UploadLicenceUiState> = _state.asStateFlow()

    /**
     * Saves the licence through `POST /me/driving-license`. A null [photoUri]
     * keeps the current licence photo, which is what the Update screen does
     * when the customer does not pick a new one.
     */
    fun upload(photoUri: Uri?, details: DrivingLicence, onUploaded: () -> Unit) {
        if (_state.value.isUploading) return

        val validated = try {
            validate(details)
        } catch (throwable: Throwable) {
            _state.value = UploadLicenceUiState(
                errorMessage = throwable.message ?: "Check the licence details and try again.",
            )
            return
        }

        viewModelScope.launch {
            _state.value = UploadLicenceUiState(isUploading = true)

            val photo = if (photoUri != null) {
                try {
                    copyToCache(photoUri)
                } catch (throwable: Throwable) {
                    _state.value = UploadLicenceUiState(
                        errorMessage = throwable.message
                            ?: "Couldn't read the selected photo. Try another one.",
                    )
                    return@launch
                }
            } else {
                null
            }

            repository.uploadDrivingLicense(
                photoFile = photo?.file,
                photoMimeType = photo?.mimeType ?: "image/jpeg",
                number = validated.number,
                issuingCountry = validated.country,
                issueDate = validated.issueDate,
                expiryDate = validated.expiryDate,
            ).onSuccess { licence ->
                LicenceStore.save(
                    licence.toDrivingLicence().copy(
                        photoFileName = photo?.file?.name
                            ?: licence.photoUrl?.substringAfterLast('/').orEmpty(),
                    ),
                )
                _state.value = UploadLicenceUiState()
                onUploaded()
            }.onFailure { throwable ->
                _state.value = UploadLicenceUiState(
                    errorMessage = FleetlineRepository.errorMessage(throwable),
                )
            }
        }
    }

    private fun validate(details: DrivingLicence): ValidatedLicence {
        val number = details.licenceNumber.filterNot { it.isWhitespace() }.uppercase(Locale.ENGLISH)
        require(LICENCE_NUMBER.matches(number)) {
            "Licence number must be 5–20 letters or digits."
        }

        val country = details.issuingCountry.trim().uppercase(Locale.ENGLISH)
        require(COUNTRY_CODE.matches(country)) {
            "Enter the 2-letter issuing country code, e.g. ID."
        }

        val issueDate = parseLicenceDate(details.issueDate, "Issue date")
        val expiryDate = parseLicenceDate(details.expiryDate, "Expiry date")
        require(!expiryDate.isBefore(issueDate)) {
            "Expiry date must be on or after the issue date."
        }

        return ValidatedLicence(
            number = number,
            country = country,
            issueDate = issueDate.toString(),
            expiryDate = expiryDate.toString(),
        )
    }

    private fun parseLicenceDate(value: String, label: String): LocalDate {
        val raw = value.trim()
        require(raw.isNotEmpty()) { "$label is required." }
        return runCatching { LocalDate.parse(raw) }
            .recoverCatching { LocalDate.parse(raw, DISPLAY_DATE_FORMAT) }
            .getOrElse {
                throw IllegalArgumentException(
                    "$label must be YYYY-MM-DD or a date like 15 Jan 2024.",
                )
            }
    }

    private fun copyToCache(uri: Uri): PickedPhoto {
        val application = getApplication<Application>()
        val rawMime = application.contentResolver.getType(uri)
            ?.lowercase(Locale.ENGLISH)
            ?.let { if (it == "image/jpg") "image/jpeg" else it }
        require(rawMime == null || rawMime in SUPPORTED_PHOTO_TYPES) {
            "Choose a JPEG, PNG or WebP photo."
        }
        val mimeType = rawMime ?: "image/jpeg"
        val extension = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val file = File(application.cacheDir, "licence_${System.currentTimeMillis()}.$extension")
        val input = application.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Couldn't open the selected photo. Try another one.")
        input.use { source ->
            file.outputStream().use { target -> source.copyTo(target) }
        }
        require(file.length() <= MAX_PHOTO_BYTES) {
            "Photo must be 5 MB or smaller."
        }
        return PickedPhoto(file = file, mimeType = mimeType)
    }

    private data class PickedPhoto(val file: File, val mimeType: String)

    private data class ValidatedLicence(
        val number: String,
        val country: String,
        val issueDate: String,
        val expiryDate: String,
    )

    private companion object {
        const val MAX_PHOTO_BYTES = 5L * 1024L * 1024L
        val LICENCE_NUMBER = Regex("^[A-Z0-9]{5,20}$")
        val COUNTRY_CODE = Regex("^[A-Z]{2}$")
        val DISPLAY_DATE_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
        val SUPPORTED_PHOTO_TYPES = setOf("image/jpeg", "image/png", "image/webp")
    }
}
