package com.sgu.fleetline.ui.identity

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
import java.util.Locale

data class UploadIdentityDocumentUiState(
    val isUploading: Boolean = false,
    val errorMessage: String? = null,
)

/** Submits the identity document details and photo through the multipart endpoint. */
class UploadIdentityDocumentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)

    private val _state = MutableStateFlow(UploadIdentityDocumentUiState())
    val state: StateFlow<UploadIdentityDocumentUiState> = _state.asStateFlow()

    fun upload(
        photoUri: Uri,
        draft: IdentityDocumentDraft,
        onUploaded: () -> Unit,
    ) {
        if (_state.value.isUploading) return

        val validated = try {
            validate(draft)
        } catch (throwable: Throwable) {
            _state.value = UploadIdentityDocumentUiState(
                errorMessage = throwable.message ?: "Check the document details and try again.",
            )
            return
        }

        viewModelScope.launch {
            _state.value = UploadIdentityDocumentUiState(isUploading = true)

            val photo = try {
                copyToCache(photoUri)
            } catch (throwable: Throwable) {
                _state.value = UploadIdentityDocumentUiState(
                    errorMessage = throwable.message
                        ?: "Couldn't read the selected photo. Try another one.",
                )
                return@launch
            }

            repository.uploadIdentityDocument(
                photoFile = photo.file,
                photoMimeType = photo.mimeType,
                type = validated.type.apiValue,
                number = validated.number,
                issuingCountry = validated.country,
                expiryDate = validated.expiryDate,
            ).onSuccess { document ->
                IdentityDocumentStore.upsert(document.toIdentityDocument())
                _state.value = UploadIdentityDocumentUiState()
                onUploaded()
            }.onFailure { throwable ->
                _state.value = UploadIdentityDocumentUiState(
                    errorMessage = FleetlineRepository.errorMessage(throwable),
                )
            }
        }
    }

    private fun validate(draft: IdentityDocumentDraft): ValidatedDocument {
        val number = draft.number
            .filterNot { it.isWhitespace() || it == '-' }
            .uppercase(Locale.ENGLISH)
        require(NUMBER.matches(number)) {
            "Document number must be 5–20 letters or digits."
        }
        if (draft.type == IdentityDocumentType.KTP) {
            require(number.length == 16 && number.all(Char::isDigit)) {
                "KTP number must be the 16-digit NIK."
            }
        }

        val country = draft.issuingCountry.trim().uppercase(Locale.ENGLISH)
        require(COUNTRY_CODE.matches(country)) {
            "Enter the 2-letter issuing country code, e.g. ID."
        }

        val expiryDate = if (draft.type.requiresExpiry) {
            val raw = draft.expiryDate.trim()
            require(raw.isNotEmpty()) { "Passport expiry date is required." }
            val date = runCatching { LocalDate.parse(raw) }
                .getOrElse {
                    throw IllegalArgumentException("Passport expiry must be YYYY-MM-DD.")
                }
            require(date.isAfter(LocalDate.now())) {
                "Passport expiry must be in the future."
            }
            date.toString()
        } else {
            null
        }

        return ValidatedDocument(
            type = draft.type,
            number = number,
            country = country,
            expiryDate = expiryDate,
        )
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
        val file = File(application.cacheDir, "identity_${System.currentTimeMillis()}.$extension")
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

    private data class ValidatedDocument(
        val type: IdentityDocumentType,
        val number: String,
        val country: String,
        val expiryDate: String?,
    )

    private companion object {
        const val MAX_PHOTO_BYTES = 5L * 1024L * 1024L
        val NUMBER = Regex("^[A-Z0-9]{5,20}$")
        val COUNTRY_CODE = Regex("^[A-Z]{2}$")
        val SUPPORTED_PHOTO_TYPES = setOf("image/jpeg", "image/png", "image/webp")
    }
}
