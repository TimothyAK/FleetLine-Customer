package com.sgu.fleetline.data.repo

import android.content.Context
import com.sgu.fleetline.data.api.ApiClient
import com.sgu.fleetline.data.api.ApiException
import com.sgu.fleetline.data.api.userMessage
import com.sgu.fleetline.data.api.apiCall
import com.sgu.fleetline.data.model.*
import com.sgu.fleetline.data.session.SessionStore
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class FleetlineRepository(context: Context) {
    private val appContext = context.applicationContext
    private val api = ApiClient.api(appContext)
    val sessionStore: SessionStore = ApiClient.sessionStore(appContext)

    suspend fun login(email: String, password: String): Result<UserProfileDto> = apiCall {
        val res = api.login(LoginRequest(email = email.trim(), password = password))
        sessionStore.saveSession(res.accessToken, res.user.id, res.user.name, res.user.email, res.user.phoneNumber)
        res.user
    }

    suspend fun register(name: String, email: String, password: String, phoneNumber: String?): Result<UserProfileDto> = apiCall {
        val res = api.register(
            RegisterRequest(
                name = name.trim(),
                email = email.trim(),
                password = password,
                phoneNumber = phoneNumber?.trim()?.takeIf { it.isNotBlank() },
            )
        )
        sessionStore.saveSession(res.accessToken, res.user.id, res.user.name, res.user.email, res.user.phoneNumber)
        res.user
    }

    suspend fun googleLogin(idToken: String): Result<UserProfileDto> = apiCall {
        val res = api.google(GoogleLoginRequest(idToken))
        sessionStore.saveSession(res.accessToken, res.user.id, res.user.name, res.user.email, res.user.phoneNumber)
        res.user
    }

    suspend fun requestPasswordReset(email: String): Result<String> = apiCall {
        api.requestPasswordReset(RequestPasswordResetRequest(email.trim())).message.orEmpty()
    }

    suspend fun resetPassword(token: String, newPassword: String, email: String? = null): Result<String> = apiCall {
        api.resetPassword(
            ResetPasswordRequest(token = token.trim(), newPassword = newPassword, email = email),
        ).message.orEmpty()
    }

    suspend fun me(): Result<UserProfileDto> = apiCall {
        val user = api.me()
        sessionStore.saveProfile(user.name, user.email, user.phoneNumber)
        user
    }

    suspend fun updateMe(name: String?, phoneNumber: String?): Result<UserProfileDto> = apiCall {
        val user = api.updateMe(UpdateProfileRequest(name = name?.trim(), phoneNumber = phoneNumber?.trim()))
        sessionStore.saveProfile(user.name, user.email, user.phoneNumber)
        user
    }

    suspend fun logout() {
        sessionStore.clear()
    }

    suspend fun searchCars(
        startDate: LocalDate,
        endDate: LocalDate,
        withDriver: Boolean,
        seats: Int?,
        transmission: String?,
        size: String?,
        fuelType: String?,
        maxBudget: Long?,
    ): Result<CarSearchResponseDto> = apiCall {
        api.cars(
            startDate = toApiDateTime(startDate),
            endDate = toApiDateTime(endDate),
            withDriver = withDriver,
            seats = seats,
            transmission = transmission,
            size = size,
            fuelType = fuelType,
            maxBudget = maxBudget,
        )
    }

    suspend fun availableCars(
        startDate: LocalDate,
        endDate: LocalDate,
        withDriver: Boolean,
        seats: Int?,
        transmission: String?,
        size: String?,
        fuelType: String?,
        maxBudget: Long?,
    ): Result<CarSearchResponseDto> = apiCall {
        api.carsAvailable(
            startDate = toApiDateTime(startDate),
            endDate = toApiDateTime(endDate),
            withDriver = withDriver,
            seats = seats,
            transmission = transmission,
            size = size,
            fuelType = fuelType,
            maxBudget = maxBudget,
        )
    }

    suspend fun carDetail(carId: Int, startDate: LocalDate?, endDate: LocalDate?, withDriver: Boolean): Result<CarDetailDto> = apiCall {
        api.carDetail(
            id = carId,
            startDate = startDate?.let { toApiDateTime(it) },
            endDate = endDate?.let { toApiDateTime(it) },
            withDriver = withDriver,
        )
    }

    suspend fun bookingReadiness(withDriver: Boolean, endDate: LocalDate): Result<ReadinessDto> = apiCall {
        api.bookingReadiness(withDriver = withDriver, endDate = toApiDateTime(endDate))
    }

    suspend fun createBooking(carId: Int, start: LocalDateTime, end: LocalDateTime, withDriver: Boolean): Result<CreateBookingResponseDto> = apiCall {
        api.createBooking(
            CreateBookingRequest(
                carId = carId,
                startDate = toApiDateTime(start),
                endDate = toApiDateTime(end),
                withDriver = withDriver,
            )
        )
    }

    suspend fun bookings(status: String? = null): Result<List<BookingDto>> = apiCall {
        api.bookings(status)
    }

    suspend fun booking(id: Int): Result<BookingDto> = apiCall { api.booking(id) }

    suspend fun cancelBooking(id: Int): Result<BookingDto> = apiCall { api.cancelBooking(id) }

    suspend fun payBooking(id: Int): Result<PaymentDto> = apiCall { api.payBooking(id) }

    suspend fun paymentStatus(id: Int): Result<BookingPaymentStatusDto> = apiCall { api.bookingPayment(id) }

    suspend fun receipt(id: Int): Result<BookingReceiptsDto> = apiCall { api.bookingReceipt(id) }

    suspend fun drivingLicense(): Result<DrivingLicenseDto?> = apiCall {
        api.drivingLicense()?.drivingLicense
    }

    suspend fun uploadDrivingLicense(
        photoFile: File?,
        photoMimeType: String = "image/jpeg",
        number: String,
        issuingCountry: String,
        issueDate: String,
        expiryDate: String,
    ): Result<DrivingLicenseDto> = apiCall {
        val photo = photoFile?.let { file ->
            MultipartBody.Part.createFormData(
                "photo",
                file.name,
                file.asRequestBody(photoMimeType.toMediaType()),
            )
        }
        val text = "text/plain".toMediaType()
        api.uploadDrivingLicense(
            photo = photo,
            number = number.toRequestBody(text),
            issuingCountry = issuingCountry.toRequestBody(text),
            issueDate = issueDate.toRequestBody(text),
            expiryDate = expiryDate.toRequestBody(text),
        )
    }

    suspend fun identityDocuments(): Result<List<IdentityDocumentDto>> = apiCall {
        api.identityDocuments()
    }

    suspend fun uploadIdentityDocument(
        photoFile: File,
        photoMimeType: String = "image/jpeg",
        type: String,
        number: String,
        issuingCountry: String,
        expiryDate: String?,
    ): Result<IdentityDocumentDto> = apiCall {
        val photo = MultipartBody.Part.createFormData(
            "photo",
            photoFile.name,
            photoFile.asRequestBody(photoMimeType.toMediaType()),
        )
        val text = "text/plain".toMediaType()
        api.uploadIdentityDocument(
            photo = photo,
            type = type.toRequestBody(text),
            number = number.toRequestBody(text),
            issuingCountry = issuingCountry.toRequestBody(text),
            expiryDate = expiryDate?.toRequestBody(text),
        )
    }

    companion object {
        private val API_OFFSET_FORMAT: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME

        fun toApiDateTime(date: LocalDate): String {
            val dt = LocalDateTime.of(date, java.time.LocalTime.of(9, 0))
            return toApiDateTime(dt)
        }

        fun toApiDateTime(dateTime: LocalDateTime): String {
            val zone = ZoneId.systemDefault()
            return dateTime.atZone(zone).toOffsetDateTime().format(API_OFFSET_FORMAT)
        }

        fun parseApiDateTime(value: String): LocalDateTime? {
            return try {
                OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
            } catch (_: Throwable) {
                try { LocalDateTime.parse(value) } catch (_: Throwable) { null }
            }
        }

        fun displayName(brand: String?, model: String?): String =
            listOfNotNull(brand?.takeIf { it.isNotBlank() }, model?.takeIf { it.isNotBlank() }).joinToString(" ").ifBlank { "Car" }

        fun formatIdr(amount: Long): String {
            val s = amount.toString()
            val sb = StringBuilder()
            var count = 0
            for (i in s.lastIndex downTo 0) {
                sb.append(s[i])
                count++
                if (count == 3 && i != 0) { sb.append('.'); count = 0 }
            }
            return "Rp " + sb.reverse().toString()
        }

        fun errorMessage(t: Throwable): String = t.userMessage()
    }
}
