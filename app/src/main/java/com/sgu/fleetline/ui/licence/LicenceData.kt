package com.sgu.fleetline.ui.licence

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sgu.fleetline.data.model.DrivingLicenseDto
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Driving licence details captured on the combined Add/Update form and rendered
 * by the View and Saved screens. The values mirror the sample customer in the
 * licence mockups (19–23 and 33).
 */
data class DrivingLicence(
    val licenceNumber: String = "KA03 20190048211",
    val issuingCountry: String = "India",
    val issueDate: String = "12 Jun 2019",
    val expiryDate: String = "11 Jun 2039",
    val photoFileName: String = "licence_front.jpg",
    val photoSize: String = "1.2 MB",
    val photoUrl: String? = null,
) {
    companion object {
        val Sample = DrivingLicence()

        /** Starts the Add form empty so no sample data is submitted by accident. */
        val Blank = DrivingLicence(
            licenceNumber = "",
            issuingCountry = "",
            issueDate = "",
            expiryDate = "",
            photoFileName = "",
            photoSize = "",
            photoUrl = null,
        )
    }
}

/**
 * In-memory cache for the licence returned by the API. The store starts empty
 * so the Profile entry opens the No licence state (mockup 23); a successful
 * upload fills it and makes the View and Update screens available.
 */
object LicenceStore {

    var licence: DrivingLicence? by mutableStateOf(null)
        private set

    /** Persists the licence returned by a successful upload or refresh. */
    fun save(details: DrivingLicence) {
        licence = details
    }

    /** Clears the stored licence, used by previews and sign-out flows. */
    fun clear() {
        licence = null
    }
}

private val licenceDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

/** Maps the licence returned by the licence endpoints into the UI model. */
fun DrivingLicenseDto.toDrivingLicence(): DrivingLicence = DrivingLicence(
    licenceNumber = number.orEmpty(),
    issuingCountry = issuingCountry.orEmpty(),
    issueDate = issueDate.toDisplayDate(),
    expiryDate = expiryDate.toDisplayDate(),
    photoFileName = photoUrl?.substringAfterLast('/')?.takeIf { it.isNotBlank() }.orEmpty(),
    photoSize = "",
    photoUrl = photoUrl,
)

private fun String?.toDisplayDate(): String {
    if (this.isNullOrBlank()) return ""
    val raw = this
    return runCatching {
        OffsetDateTime.parse(raw).toLocalDate().format(licenceDateFormatter)
    }.recoverCatching {
        LocalDate.parse(raw.take(10)).format(licenceDateFormatter)
    }.getOrDefault(raw)
}

/**
 * Converts a stored licence date to the ISO text used by the editor fields.
 * Accepts ISO, API offset timestamps and the display format, then falls back to
 * masking whatever digits are present.
 */
fun String.toIsoDateInput(): String {
    if (isBlank()) return ""
    val raw = trim()
    val parsed = runCatching { OffsetDateTime.parse(raw).toLocalDate() }
        .recoverCatching { LocalDate.parse(raw.take(10)) }
        .recoverCatching { LocalDate.parse(raw, licenceDateFormatter) }
        .getOrNull()
    return parsed?.toString() ?: formatIsoDateInput(raw)
}

/**
 * Masks digits as `YYYY-MM-DD` while the user types: non-digits are dropped and
 * the separators are inserted automatically.
 */
fun formatIsoDateInput(value: String): String {
    val digits = value.filter(Char::isDigit).take(8)
    val builder = StringBuilder(10)
    digits.forEachIndexed { index, digit ->
        if (index == 4 || index == 6) builder.append('-')
        builder.append(digit)
    }
    return builder.toString()
}
