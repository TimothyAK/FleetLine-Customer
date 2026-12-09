package com.sgu.fleetline.ui.identity

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sgu.fleetline.data.model.IdentityDocumentDto
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Identity document kinds accepted by `POST /me/identity-documents`. */
enum class IdentityDocumentType(
    val apiValue: String,
    val label: String,
) {
    KTP("ktp", "KTP"),
    PASSPORT("passport", "Passport"),
    ;

    val requiresExpiry: Boolean get() = this == PASSPORT

    companion object {
        fun fromApi(value: String?): IdentityDocumentType =
            if (value?.trim()?.equals(PASSPORT.apiValue, ignoreCase = true) == true) {
                PASSPORT
            } else {
                KTP
            }
    }
}

/**
 * Identity document shown on the Profile entry and the identity view screen.
 * `expiryDate` stays in ISO `YYYY-MM-DD`; the display helpers format it.
 */
data class IdentityDocument(
    val id: Int? = null,
    val type: IdentityDocumentType = IdentityDocumentType.KTP,
    val number: String = "",
    val issuingCountry: String = "",
    val photoUrl: String? = null,
    val expiryDate: String = "",
    val isActive: Boolean = true,
    val createdAt: String? = null,
) {
    val requiresExpiry: Boolean get() = type.requiresExpiry

    val maskedNumber: String
        get() {
            val digits = number.filterNot { it.isWhitespace() }
            return if (digits.length <= 4) {
                digits
            } else {
                "•••• " + digits.takeLast(4)
            }
        }

    val expiryDisplay: String
        get() = if (requiresExpiry) {
            expiryDate.toIdentityDisplayDate().ifBlank { "Not set" }
        } else {
            "No expiry date"
        }

    /** Short status line used on the Profile entry card. */
    fun profileStatus(): String = when {
        !requiresExpiry -> "${type.label} · $maskedNumber"
        expiryDate.isIdentityDateInPast() -> "${type.label} · expired"
        else -> "${type.label} · expires $expiryDisplay"
    }
}

/** Values submitted by the combined identity document form. */
data class IdentityDocumentDraft(
    val type: IdentityDocumentType,
    val number: String,
    val issuingCountry: String,
    /** ISO `YYYY-MM-DD`; blank for KTP. */
    val expiryDate: String,
)

/**
 * In-memory cache of the signed-in customer's identity documents. The API
 * returns the active document first; the profile and view screens read from
 * here so an upload is reflected immediately.
 */
object IdentityDocumentStore {

    var documents: List<IdentityDocument> by mutableStateOf(emptyList())
        private set

    /** Active documents first, falling back to whatever is cached. */
    val active: List<IdentityDocument>
        get() = documents.filter { it.isActive }.ifEmpty { documents }

    fun saveAll(list: List<IdentityDocument>) {
        documents = list
    }

    /** Replaces the cached document of the same type after an upload. */
    fun upsert(document: IdentityDocument) {
        documents = listOf(document) + documents.filterNot { it.type == document.type }
    }

    fun clear() {
        documents = emptyList()
    }
}

/** Maps the document returned by the identity-document endpoints to the UI model. */
fun IdentityDocumentDto.toIdentityDocument(): IdentityDocument = IdentityDocument(
    id = id,
    type = IdentityDocumentType.fromApi(type),
    number = number.orEmpty(),
    issuingCountry = issuingCountry.orEmpty(),
    photoUrl = photoUrl,
    expiryDate = expiryDate.orEmpty(),
    isActive = isActive,
    createdAt = createdAt,
)

private val identityDisplayFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

/** Formats an ISO date for display, returning the raw value when it cannot parse. */
fun String.toIdentityDisplayDate(): String {
    if (isBlank()) return ""
    val raw = trim()
    return runCatching { LocalDate.parse(raw.take(10)).format(identityDisplayFormatter) }
        .recoverCatching {
            OffsetDateTime.parse(raw).toLocalDate().format(identityDisplayFormatter)
        }
        .getOrDefault(raw)
}

private fun String.isIdentityDateInPast(): Boolean {
    if (isBlank()) return false
    val parsed = runCatching { LocalDate.parse(trim().take(10)) }.getOrNull() ?: return false
    return parsed.isBefore(LocalDate.now())
}
