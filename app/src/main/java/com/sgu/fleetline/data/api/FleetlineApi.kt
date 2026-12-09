package com.sgu.fleetline.data.api

import com.sgu.fleetline.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface FleetlineApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): UserAuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): UserAuthResponseDto

    @POST("auth/google")
    suspend fun google(@Body body: GoogleLoginRequest): UserAuthResponseDto

    @POST("auth/request-reset-password")
    suspend fun requestPasswordReset(@Body body: RequestPasswordResetRequest): MessageResponseDto

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): MessageResponseDto

    @GET("me")
    suspend fun me(): UserProfileDto

    @PATCH("me")
    suspend fun updateMe(@Body body: UpdateProfileRequest): UserProfileDto

    @GET("me/booking-readiness")
    suspend fun bookingReadiness(
        @Query("withDriver") withDriver: Boolean = false,
        @Query("endDate") endDate: String? = null,
    ): ReadinessDto

    @GET("me/driving-license")
    suspend fun drivingLicense(): MyDrivingLicenseDto?

    @GET("me/identity-documents")
    suspend fun identityDocuments(): List<IdentityDocumentDto>

    @Multipart
    @POST("me/identity-documents")
    suspend fun uploadIdentityDocument(
        @Part photo: MultipartBody.Part,
        @Part("type") type: RequestBody,
        @Part("number") number: RequestBody,
        @Part("issuingCountry") issuingCountry: RequestBody,
        @Part("expiryDate") expiryDate: RequestBody?,
    ): IdentityDocumentDto

    @Multipart
    @POST("me/driving-license")
    suspend fun uploadDrivingLicense(
        @Part photo: MultipartBody.Part?,
        @Part("number") number: RequestBody,
        @Part("issuingCountry") issuingCountry: RequestBody,
        @Part("issueDate") issueDate: RequestBody,
        @Part("expiryDate") expiryDate: RequestBody,
    ): DrivingLicenseDto

    @GET("cars")
    suspend fun cars(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("withDriver") withDriver: Boolean = false,
        @Query("seats") seats: Int? = null,
        @Query("transmission") transmission: String? = null,
        @Query("size") size: String? = null,
        @Query("fuelType") fuelType: String? = null,
        @Query("maxBudget") maxBudget: Long? = null,
    ): CarSearchResponseDto

    @GET("cars/available")
    suspend fun carsAvailable(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("withDriver") withDriver: Boolean = false,
        @Query("seats") seats: Int? = null,
        @Query("transmission") transmission: String? = null,
        @Query("size") size: String? = null,
        @Query("fuelType") fuelType: String? = null,
        @Query("maxBudget") maxBudget: Long? = null,
    ): CarSearchResponseDto

    @GET("cars/{id}")
    suspend fun carDetail(
        @Path("id") id: Int,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("withDriver") withDriver: Boolean = false,
    ): CarDetailDto

    @POST("bookings")
    suspend fun createBooking(@Body body: CreateBookingRequest): CreateBookingResponseDto

    @GET("bookings")
    suspend fun bookings(@Query("status") status: String? = null): List<BookingDto>

    @GET("bookings/{id}")
    suspend fun booking(@Path("id") id: Int): BookingDto

    @POST("bookings/{id}/cancel")
    suspend fun cancelBooking(@Path("id") id: Int): BookingDto

    @POST("bookings/{id}/pay")
    suspend fun payBooking(@Path("id") id: Int): PaymentDto

    @GET("bookings/{id}/payment")
    suspend fun bookingPayment(@Path("id") id: Int): BookingPaymentStatusDto

    @GET("bookings/{id}/receipt")
    suspend fun bookingReceipt(@Path("id") id: Int): BookingReceiptsDto
}
