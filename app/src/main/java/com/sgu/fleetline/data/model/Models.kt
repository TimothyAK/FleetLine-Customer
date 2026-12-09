package com.sgu.fleetline.data.model

import com.google.gson.annotations.SerializedName

data class ApiErrorBody(
    val message: Any? = null,
    val error: String? = null,
    val statusCode: Int? = null,
)

data class UserProfileDto(
    val id: Int,
    val name: String,
    val email: String,
    val phoneNumber: String?,
    val hasPassword: Boolean = false,
    val googleLinked: Boolean = false,
    val createdAt: String? = null,
)

data class UserAuthResponseDto(
    val user: UserProfileDto,
    val isNewUser: Boolean = false,
    val accessToken: String,
    val tokenType: String? = "Bearer",
    val expiresIn: String? = null,
)

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val phoneNumber: String? = null,
)
data class GoogleLoginRequest(val idToken: String)
data class UpdateProfileRequest(val name: String? = null, val phoneNumber: String? = null)
data class RequestPasswordResetRequest(val email: String)
data class ResetPasswordRequest(val token: String, val newPassword: String, val email: String? = null)
data class MessageResponseDto(val message: String? = null)

data class QuoteLineDto(
    val id: String,
    val label: String,
    val amount: Long,
    val refundable: Boolean = false,
)

data class QuoteDto(
    val days: Int,
    val withDriver: Boolean,
    val dailyPrice: Long,
    val rentalAmount: Long,
    val driverFee: Long,
    val depositAmount: Long,
    val rentalTotal: Long,
    val totalDue: Long,
    val lines: List<QuoteLineDto> = emptyList(),
)

data class CarAvailabilityDto(
    val startDate: String,
    val endDate: String,
    val available: Boolean,
    val driverAvailable: Boolean?,
    val quote: QuoteDto,
)

data class CarDto(
    val id: Int,
    val brand: String,
    val model: String,
    val year: Int? = null,
    val licensePlate: String? = null,
    val color: String? = null,
    val seats: Int = 0,
    val size: String? = null,
    val fuelType: String? = null,
    val transmission: String? = null,
    val dailyPrice: Long = 0,
    val depositAmount: Long = 0,
    val photoUrl: String? = null,
    val isActive: Boolean = true,
)

data class CarInPeriodDto(
    val id: Int,
    val brand: String,
    val model: String,
    val year: Int? = null,
    val licensePlate: String? = null,
    val color: String? = null,
    val seats: Int = 0,
    val size: String? = null,
    val fuelType: String? = null,
    val transmission: String? = null,
    val dailyPrice: Long = 0,
    val depositAmount: Long = 0,
    val photoUrl: String? = null,
    val isActive: Boolean = true,
    val available: Boolean = true,
    val quote: QuoteDto,
)

data class CarSearchResponseDto(
    val startDate: String,
    val endDate: String,
    val days: Int,
    val withDriver: Boolean,
    val driverAvailable: Boolean?,
    val count: Int,
    val cars: List<CarInPeriodDto> = emptyList(),
)

data class CarDetailDto(
    val id: Int,
    val brand: String,
    val model: String,
    val year: Int? = null,
    val licensePlate: String? = null,
    val color: String? = null,
    val seats: Int = 0,
    val size: String? = null,
    val fuelType: String? = null,
    val transmission: String? = null,
    val dailyPrice: Long = 0,
    val depositAmount: Long = 0,
    val photoUrl: String? = null,
    val isActive: Boolean = true,
    val availability: CarAvailabilityDto? = null,
)

data class BookingCarDto(
    val id: Int,
    val brand: String,
    val model: String,
    val licensePlate: String? = null,
    val color: String? = null,
    val seats: Int = 0,
    val transmission: String? = null,
    val photoUrl: String? = null,
)

data class BookingDriverDto(
    val id: Int,
    val name: String,
    val phoneNumber: String? = null,
    val photoUrl: String? = null,
)

data class ExtensionDto(
    val id: Int,
    val orderId: String? = null,
    val status: String,
    val previousEndDate: String,
    val newEndDate: String,
    val extraDays: Int,
    val extraAmount: Long,
    val paymentExpiresAt: String? = null,
    val createdAt: String? = null,
)

data class BookingDto(
    val id: Int,
    val bookingCode: String,
    val status: String,
    val depositStatus: String? = null,
    val depositNote: String? = null,
    val startDate: String,
    val endDate: String,
    val days: Int = 0,
    val withDriver: Boolean = false,
    val car: BookingCarDto,
    val driver: BookingDriverDto? = null,
    val price: QuoteDto? = null,
    val paymentExpiresAt: String? = null,
    val pickedUpAt: String? = null,
    val returnedAt: String? = null,
    val extensions: List<ExtensionDto> = emptyList(),
    val createdAt: String? = null,
)

data class CreateBookingRequest(
    val carId: Int,
    val startDate: String,
    val endDate: String,
    val withDriver: Boolean = false,
)

data class PaymentItemDto(
    val id: String? = null,
    val name: String? = null,
    val price: Long? = null,
    val quantity: Int? = null,
)

data class PaymentDto(
    val purpose: String? = null,
    val status: String? = null,
    val environment: String? = null,
    val orderId: String? = null,
    val amount: Long? = null,
    val items: List<PaymentItemDto> = emptyList(),
    val snapToken: String? = null,
    val redirectUrl: String? = null,
    val expiresAt: String? = null,
    val paidAt: String? = null,
    val paymentType: String? = null,
)

data class CreateBookingResponseDto(
    val booking: BookingDto,
    val payment: PaymentDto? = null,
)

data class BookingPaymentStatusDto(
    val bookingId: Int,
    val bookingCode: String,
    val bookingStatus: String,
    val depositStatus: String? = null,
    val paymentExpiresAt: String? = null,
    val payment: PaymentDto? = null,
    val latestExtension: ExtensionDto? = null,
    val extensionPayment: PaymentDto? = null,
)

data class ReceiptDto(
    val orderId: String? = null,
    val purpose: String? = null,
    val status: String? = null,
    val amount: Long? = null,
    val paidAt: String? = null,
    val paymentType: String? = null,
)

data class BookingReceiptsDto(
    val bookingId: Int,
    val bookingCode: String,
    val carName: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val receipts: List<ReceiptDto> = emptyList(),
    val totalPaid: Long = 0,
)

data class ReadinessIssueDto(
    val code: String,
    val message: String,
)

data class ReadinessDto(
    val ready: Boolean,
    val withDriver: Boolean = false,
    val checkedThrough: String? = null,
    val missing: List<ReadinessIssueDto> = emptyList(),
)

/** `GET /me/driving-license` returns the licence nested in this wrapper. */
data class MyDrivingLicenseDto(
    val drivingLicense: DrivingLicenseDto? = null,
)

/** Licence record returned by `POST /me/driving-license`. */
data class DrivingLicenseDto(
    val id: Int? = null,
    val number: String? = null,
    val issuingCountry: String? = null,
    val photoUrl: String? = null,
    val issueDate: String? = null,
    val expiryDate: String? = null,
    val isActive: Boolean? = null,
    val createdAt: String? = null,
)

/** Identity document returned by `GET/POST /me/identity-documents`. */
data class IdentityDocumentDto(
    val id: Int? = null,
    val type: String? = null,
    val number: String? = null,
    val issuingCountry: String? = null,
    val photoUrl: String? = null,
    val expiryDate: String? = null,
    val isActive: Boolean = true,
    val createdAt: String? = null,
)
