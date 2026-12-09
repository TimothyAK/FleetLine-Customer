package com.sgu.fleetline.ui.navigation

import java.net.URLEncoder

/**
 * Navigation routes for the Fleetline app.
 * All routes are defined as constants to ensure type-safe navigation.
 */
object NavRoutes {
    // Auth routes
    const val LOGIN = "login"
    const val CREATE_ACCOUNT = "create_account"
    const val FORGOT_PASSWORD = "forgot_password"
    const val RESET_EMAIL_SENT = "reset_email_sent?email={email}"
    const val RESET_PASSWORD = "reset_password?email={email}"
    const val PASSWORD_UPDATED = "password_updated"
    /** Builds the reset-email route with the address the customer entered. */
    const val LOGIN_ERROR = "login_error"

    // Home routes
    const val HOME = "home"

    // Car browsing routes
    const val BROWSE_CARS = "browse_cars"

    // Car detail routes (with car ID parameter)
    const val CAR_DETAILS = "car_details/{carId}"

    // Booking flow routes
    const val RENTAL_DATES = "rental_dates/{carId}"
    const val REVIEW_BOOKING = "review_booking/{bookingId}"
    const val BOOKING_CONFIRMED = "booking_confirmed/{bookingId}"

    // Bookings tabs routes
    const val BOOKINGS_UPCOMING = "bookings/upcoming"
    const val BOOKINGS_ACTIVE = "bookings/active"
    const val BOOKINGS_PAST = "bookings/past"

    // Booking detail route
    const val BOOKING_DETAILS = "booking_details/{bookingId}"

    // Cancel booking routes (booking-id driven so a cancellation is scoped to one rental)
    const val BOOKING_CANCELLED = "booking_cancelled/{bookingId}"
    const val CANCELLED_BOOKING_DETAILS = "cancelled_booking_details/{bookingId}"

    // Driving licence routes
    const val DRIVING_LICENCE = "driving_licence"
    const val ADD_DRIVING_LICENCE = "add_driving_licence"
    const val UPDATE_DRIVING_LICENCE = "update_driving_licence"
    const val LICENCE_SAVED = "licence_saved"

    // Identity document routes
    const val IDENTITY_DOCUMENT = "identity_document"
    const val ADD_IDENTITY_DOCUMENT = "add_identity_document"

    // Profile route
    const val PROFILE = "profile"
    const val PROFILE_EDIT = "profile_edit"

    // Route builders keep argument interpolation out of the navigation host.
    fun carDetails(carId: String): String = CAR_DETAILS.replace("{carId}", carId)
    fun rentalDates(carId: String) = "rental_dates/$carId"
    fun reviewBooking(bookingId: String) = "review_booking/$bookingId"
    fun bookingConfirmed(bookingId: String) = "booking_confirmed/$bookingId"
    fun bookingDetails(bookingId: String) = "booking_details/$bookingId"
    fun bookingCancelled(bookingId: String) = "booking_cancelled/$bookingId"
    fun cancelledBookingDetails(bookingId: String) = "cancelled_booking_details/$bookingId"

    /** Builds the reset-password route with the address the customer entered. */
    fun resetPassword(email: String): String =
        "reset_password?email=" + URLEncoder.encode(email, "UTF-8").replace("+", "%20")

    /** Builds the reset-email route with the address the customer entered. */
    fun resetEmailSent(email: String): String =
        "reset_email_sent?email=" + URLEncoder.encode(email, "UTF-8").replace("+", "%20")
}
