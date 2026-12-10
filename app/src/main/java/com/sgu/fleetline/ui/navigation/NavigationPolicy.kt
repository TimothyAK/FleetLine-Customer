package com.sgu.fleetline.ui.navigation

/** Top-level destinations shown in the bottom navigation bar. */
internal enum class MainTab { Home, Browse, Bookings, Profile }

/** Routes that render without the main bottom navigation bar. */
internal val authRoutes = setOf(
    NavRoutes.LOGIN,
    NavRoutes.CREATE_ACCOUNT,
    NavRoutes.FORGOT_PASSWORD,
    NavRoutes.RESET_EMAIL_SENT,
    NavRoutes.RESET_PASSWORD,
    NavRoutes.PASSWORD_UPDATED,
    NavRoutes.LOGIN_ERROR,
)

/** Routes owned by the Browse tab, including its booking funnel. */
internal val browseTabRoutes = setOf(
    NavRoutes.BROWSE_CARS,
    NavRoutes.CAR_DETAILS,
    NavRoutes.REVIEW_BOOKING,
    NavRoutes.BOOKING_CONFIRMED,
)

/** Routes owned by the My bookings tab, including details and cancellation. */
internal val bookingTabRoutes = setOf(
    NavRoutes.BOOKINGS_UPCOMING,
    NavRoutes.BOOKINGS_ACTIVE,
    NavRoutes.BOOKINGS_PAST,
    NavRoutes.BOOKING_DETAILS,
    NavRoutes.BOOKING_CANCELLED,
    NavRoutes.CANCELLED_BOOKING_DETAILS,
)

/** Routes owned by the Profile tab, including the driving-licence flow. */
internal val profileTabRoutes = setOf(
    NavRoutes.PROFILE,
    NavRoutes.PROFILE_EDIT,
    NavRoutes.DRIVING_LICENCE,
    NavRoutes.ADD_DRIVING_LICENCE,
    NavRoutes.UPDATE_DRIVING_LICENCE,
    NavRoutes.LICENCE_SAVED,
    NavRoutes.IDENTITY_DOCUMENT,
    NavRoutes.ADD_IDENTITY_DOCUMENT,
)

/**
 * Tab roots whose saved back stacks must be discarded on logout. Tabs save
 * their state in [navigateToMain] via `saveState`, so without this a re-login
 * would restore the previous session's Browse/Bookings/Profile state.
 */
internal val logoutResetRoutes = setOf(
    NavRoutes.BROWSE_CARS,
    NavRoutes.BOOKINGS_UPCOMING,
    NavRoutes.BOOKINGS_ACTIVE,
    NavRoutes.BOOKINGS_PAST,
    NavRoutes.PROFILE,
)

/** The bottom bar is hidden only on the auth flow. */
internal fun showsBottomBar(route: String?): Boolean =
    route != null && route !in authRoutes

/** Returns the bottom-bar tab that owns [route], or null for auth routes. */
internal fun mainTabForRoute(route: String?): MainTab? = when {
    route == NavRoutes.HOME -> MainTab.Home
    route in browseTabRoutes -> MainTab.Browse
    route in bookingTabRoutes -> MainTab.Bookings
    route in profileTabRoutes -> MainTab.Profile
    else -> null
}

/**
 * Tab taps should not recreate the destination that is already on top; doing
 * so would clear its view-model state and re-run its loading work.
 */
internal fun shouldNavigateToTab(currentRoute: String?, targetRoute: String): Boolean =
    currentRoute != targetRoute
