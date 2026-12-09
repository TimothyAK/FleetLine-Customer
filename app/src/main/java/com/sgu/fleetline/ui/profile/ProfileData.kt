package com.sgu.fleetline.ui.profile

/**
 * Customer identity shown on the Profile dashboard (mockup 24).
 *
 * Runtime values come from the API session; [Sample] is used by previews only.
 */
data class CustomerProfile(
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val accountType: String = "CUSTOMER ACCOUNT",
) {
    companion object {
        val Sample = CustomerProfile(
            fullName = "Priya Sharma",
            email = "priya.sharma@example.com",
            phoneNumber = "+91 98765 43210",
        )
    }
}
