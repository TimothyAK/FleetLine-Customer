package com.sgu.fleetline.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sgu.fleetline.data.auth.GoogleAuthClient
import com.sgu.fleetline.ui.auth.AuthViewModel
import com.sgu.fleetline.ui.auth.CreateAccountScreen
import com.sgu.fleetline.ui.auth.ForgotPasswordScreen
import com.sgu.fleetline.ui.auth.LoginErrorScreen
import com.sgu.fleetline.ui.auth.LoginScreen
import com.sgu.fleetline.ui.auth.PasswordUpdatedScreen
import com.sgu.fleetline.ui.auth.ResetEmailSentScreen
import com.sgu.fleetline.ui.auth.ResetPasswordScreen
import com.sgu.fleetline.ui.booking.BookingConfirmedScreen
import com.sgu.fleetline.ui.booking.RentalDatesScreen
import com.sgu.fleetline.ui.booking.ReviewBookingScreen
import com.sgu.fleetline.ui.bookingdetail.BookingDetailScreen
import com.sgu.fleetline.ui.bookings.BookingsScreen
import com.sgu.fleetline.ui.bookings.BookingsTab
import com.sgu.fleetline.ui.cancel.BookingCancelledScreen
import com.sgu.fleetline.ui.cancel.CancelledBookingDetailsScreen
import com.sgu.fleetline.ui.cancel.CancelledBookingStore
import com.sgu.fleetline.ui.cars.BrowseCarsScreen
import com.sgu.fleetline.ui.cars.CarDetailsScreen
import com.sgu.fleetline.ui.cars.CarUnavailableScreen
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.home.HomeScreen
import com.sgu.fleetline.ui.identity.IdentityDocumentEditorScreen
import com.sgu.fleetline.ui.identity.IdentityDocumentScreen
import com.sgu.fleetline.ui.licence.AddLicenceScreen
import com.sgu.fleetline.ui.licence.LicenceSavedScreen
import com.sgu.fleetline.ui.licence.LicenceScreen
import com.sgu.fleetline.ui.licence.UpdateLicenceScreen
import com.sgu.fleetline.ui.profile.ProfileEditScreen
import com.sgu.fleetline.ui.profile.ProfileScreen
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            // Auth screens are full-bleed and must not show the main tabs.
            if (showsBottomBar(currentRoute)) {
                FleetlineBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navController.navigateToMain(route) },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.LOGIN,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(NavRoutes.LOGIN) {
                LoginDestination(navController = navController)
            }
            composable(NavRoutes.CREATE_ACCOUNT) {
                val authViewModel: AuthViewModel = viewModel()
                val authState by authViewModel.state.collectAsStateWithLifecycle()
                CreateAccountScreen(
                    onBack = { navController.popBackStack() },
                    onCreateAccount = { firstName, lastName, email, phone, password ->
                        authViewModel.register(
                            firstName = firstName,
                            lastName = lastName,
                            email = email,
                            phoneNumber = phone,
                            password = password,
                        ) {
                            navController.navigateToHome()
                        }
                    },
                    onLogIn = { navController.navigateToLogin() },
                    isLoading = authState.isLoading,
                    errorMessage = authState.errorMessage,
                )
            }
            composable(NavRoutes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    onBack = { navController.popBackStack() },
                    onSendResetLink = { email ->
                        navController.navigate(NavRoutes.resetEmailSent(email))
                    },
                    onBackToLogIn = { navController.navigateToLogin() },
                )
            }
            composable(
                route = NavRoutes.RESET_EMAIL_SENT,
                arguments = listOf(
                    navArgument("email") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                ),
            ) { entry ->
                ResetEmailSentScreen(
                    email = entry.arguments?.getString("email").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onOpenResetLink = { email ->
                        navController.navigate(NavRoutes.resetPassword(email)) {
                            // Email passed via navigation arguments
                        }
                    },
                    onUseDifferentEmail = {
                        // Re-enter the form with a fresh, editable email field.
                        navController.navigate(NavRoutes.FORGOT_PASSWORD) {
                            popUpTo(NavRoutes.RESET_EMAIL_SENT) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBackToLogIn = { navController.navigateToLogin() },
                )
            }
            composable(NavRoutes.RESET_PASSWORD) { entry ->
                ResetPasswordScreen(
                    onBack = { navController.popBackStack() },
                    onUpdatePassword = {
                        navController.navigate(NavRoutes.PASSWORD_UPDATED)
                    },
                    initialEmail = entry.arguments?.getString("email") ?: "",
                )
            }
            composable(NavRoutes.PASSWORD_UPDATED) {
                PasswordUpdatedScreen(
                    onBack = { navController.popBackStack() },
                    onBackToLogIn = { navController.navigateToLogin() },
                )
            }
            composable(NavRoutes.LOGIN_ERROR) {
                LoginDestination(
                    navController = navController,
                    showError = true,
                )
            }

            composable(NavRoutes.HOME) {
                HomeScreen(
                    onViewBookingDetails = { bookingId ->
                        navController.navigate(NavRoutes.bookingDetails(bookingId))
                    },
                    onOpenFeaturedCar = { carId ->
                        navController.navigate(NavRoutes.carDetails(carId))
                    },
                )
            }
            composable(NavRoutes.BROWSE_CARS) {
                BrowseCarsScreen(
                    onCarClick = { carId ->
                        navController.navigate(NavRoutes.carDetails(carId))
                    },
                )
            }
            composable(NavRoutes.BOOKINGS_UPCOMING) {
                BookingsDestination(
                    navController = navController,
                    selectedTab = BookingsTab.Upcoming,
                )
            }
            composable(NavRoutes.BOOKINGS_ACTIVE) {
                BookingsDestination(
                    navController = navController,
                    selectedTab = BookingsTab.Active,
                )
            }
            composable(NavRoutes.BOOKINGS_PAST) {
                BookingsDestination(
                    navController = navController,
                    selectedTab = BookingsTab.Past,
                )
            }
            composable(NavRoutes.PROFILE) {
                ProfileScreen(
                    onOpenLicence = {
                        navController.navigate(NavRoutes.DRIVING_LICENCE)
                    },
                    onOpenIdentityDocument = {
                        navController.navigate(NavRoutes.IDENTITY_DOCUMENT)
                    },
                    onEditProfile = {
                        navController.navigate(NavRoutes.PROFILE_EDIT)
                    },
                    onLogOut = { navController.navigateToLogout() },
                )
            }
            composable(NavRoutes.PROFILE_EDIT) {
                ProfileEditScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }

            composable(NavRoutes.DRIVING_LICENCE) {
                LicenceScreen(
                    onBack = { navController.popBackStack() },
                    onAddLicence = {
                        navController.navigate(NavRoutes.ADD_DRIVING_LICENCE)
                    },
                    onUpdateLicence = {
                        navController.navigate(NavRoutes.UPDATE_DRIVING_LICENCE)
                    },
                )
            }
            composable(NavRoutes.ADD_DRIVING_LICENCE) {
                AddLicenceScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = {
                        navController.navigate(NavRoutes.LICENCE_SAVED)
                    },
                )
            }
            composable(NavRoutes.UPDATE_DRIVING_LICENCE) {
                UpdateLicenceScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = {
                        navController.navigate(NavRoutes.LICENCE_SAVED)
                    },
                )
            }
            composable(NavRoutes.LICENCE_SAVED) {
                LicenceSavedScreen(
                    onBack = { returnToLicenceView(navController) },
                    onDone = { returnToLicenceView(navController) },
                )
            }

            composable(NavRoutes.IDENTITY_DOCUMENT) {
                IdentityDocumentScreen(
                    onBack = { navController.popBackStack() },
                    onAddDocument = {
                        navController.navigate(NavRoutes.ADD_IDENTITY_DOCUMENT)
                    },
                )
            }
            composable(NavRoutes.ADD_IDENTITY_DOCUMENT) {
                IdentityDocumentEditorScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { returnToIdentityDocumentView(navController) },
                )
            }

            composable(
                route = NavRoutes.CAR_DETAILS,
                arguments = listOf(
                    navArgument("carId") { type = NavType.StringType },
                ),
            ) { entry ->
                val carId = entry.arguments?.getString("carId").orEmpty()
                CarDetailsScreen(
                    carId = carId,
                    onBack = { navController.popBackStack() },
                    onSelectRentalDates = {
                        navController.navigate(NavRoutes.rentalDates(carId))
                    },
                    onBrowseOtherCars = {
                        navController.navigateToMain(NavRoutes.BROWSE_CARS)
                    },
                )
            }

            composable(
                route = NavRoutes.RENTAL_DATES,
                arguments = listOf(
                    navArgument("carId") { type = NavType.StringType },
                ),
            ) { entry ->
                val carId = entry.arguments?.getString("carId").orEmpty()
                if (CarsRepository.carById(carId) == null) {
                    // Never substitute a different car for an unknown id.
                    CarUnavailableScreen(
                        onBack = { navController.popBackStack() },
                        onChangeDates = { navController.popBackStack() },
                        onBrowseOtherCars = {
                            navController.navigateToMain(NavRoutes.BROWSE_CARS)
                        },
                    )
                } else {
                    RentalDatesScreen(
                        onBack = { navController.popBackStack() },
                        onContinue = { bookingId ->
                            navController.navigate(NavRoutes.reviewBooking(bookingId))
                        },
                    )
                }
            }

            composable(
                route = NavRoutes.REVIEW_BOOKING,
                arguments = listOf(
                    navArgument("bookingId") { type = NavType.StringType },
                ),
            ) {
                ReviewBookingScreen(
                    onBack = { navController.popBackStack() },
                    onConfirmed = { bookingId ->
                        navController.navigate(NavRoutes.bookingConfirmed(bookingId)) {
                            // The rental-dates and review steps are done; keep
                            // car details as the destination behind confirmation.
                            popUpTo(NavRoutes.RENTAL_DATES) { inclusive = true }
                        }
                    },
                )
            }

            composable(
                route = NavRoutes.BOOKING_CONFIRMED,
                arguments = listOf(
                    navArgument("bookingId") { type = NavType.StringType },
                ),
            ) {
                BookingConfirmedScreen(
                    onBack = { navController.popBackStack() },
                    onViewBooking = { bookingId ->
                        navController.navigate(NavRoutes.bookingDetails(bookingId))
                    },
                    onBrowseCars = {
                        navController.navigateToMain(NavRoutes.BROWSE_CARS)
                    },
                )
            }

            bookingDetailDestination(navController = navController)

            composable(
                route = NavRoutes.BOOKING_CANCELLED,
                arguments = listOf(
                    navArgument("bookingId") { type = NavType.StringType },
                ),
            ) { entry ->
                val bookingId = entry.arguments?.getString("bookingId").orEmpty()
                BookingCancelledScreen(
                    bookingId = bookingId,
                    onBack = { navController.popBackStack() },
                    onViewBookings = {
                        navController.navigateToMain(NavRoutes.BOOKINGS_UPCOMING)
                    },
                    onFindAnotherCar = {
                        navController.navigateToMain(NavRoutes.BROWSE_CARS)
                    },
                    onViewCancelledBooking = { cancelledBookingId ->
                        navController.navigate(
                            NavRoutes.cancelledBookingDetails(cancelledBookingId),
                        )
                    },
                )
            }

            composable(
                route = NavRoutes.CANCELLED_BOOKING_DETAILS,
                arguments = listOf(
                    navArgument("bookingId") { type = NavType.StringType },
                ),
            ) { entry ->
                val bookingId = entry.arguments?.getString("bookingId").orEmpty()
                CancelledBookingDetailsScreen(
                    bookingId = bookingId,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

private fun NavGraphBuilder.bookingDetailDestination(
    navController: NavHostController,
) {
    composable(
        route = NavRoutes.BOOKING_DETAILS,
        arguments = listOf(
            navArgument("bookingId") { type = NavType.StringType },
        ),
    ) { entry ->
        val bookingId = entry.arguments?.getString("bookingId").orEmpty()
        BookingDetailScreen(
            bookingId = bookingId,
            onBack = { navController.popBackStack() },
            onCancelBooking = { cancelledBookingId ->
                CancelledBookingStore.cancel(cancelledBookingId)
                navController.navigate(NavRoutes.bookingCancelled(cancelledBookingId)) {
                    // Replace the live booking details with the cancelled state.
                    popUpTo(NavRoutes.BOOKING_DETAILS) { inclusive = true }
                    launchSingleTop = true
                }
            },
        )
    }
}

@Composable
private fun BookingsDestination(
    navController: NavHostController,
    selectedTab: BookingsTab,
) {
    BookingsScreen(
        selectedTab = selectedTab,
        onTabSelected = { tab ->
            if (tab != selectedTab) {
                navController.navigateToMain(bookingsRoute(tab))
            }
        },
        onBookingClick = { bookingId ->
            navController.navigate(NavRoutes.bookingDetails(bookingId))
        },
        onBrowseCars = {
            navController.navigateToMain(NavRoutes.BROWSE_CARS)
        },
    )
}

private fun bookingsRoute(tab: BookingsTab): String = when (tab) {
    BookingsTab.Upcoming -> NavRoutes.BOOKINGS_UPCOMING
    BookingsTab.Active -> NavRoutes.BOOKINGS_ACTIVE
    BookingsTab.Past -> NavRoutes.BOOKINGS_PAST
}

/**
 * Returns from the Saved confirmation to the live View destination. Update
 * flows already have the View entry in the back stack; first-time Add flows
 * replace the No licence/Add/Upload stack above Profile instead.
 */
private fun returnToLicenceView(navController: NavHostController) {
    val popped = navController.popBackStack(NavRoutes.DRIVING_LICENCE, inclusive = false)
    if (!popped) {
        navController.navigate(NavRoutes.DRIVING_LICENCE) {
            popUpTo(NavRoutes.PROFILE) { inclusive = false }
            launchSingleTop = true
        }
    }
}

/** Returns from the identity editor to the identity view (or Profile). */
private fun returnToIdentityDocumentView(navController: NavHostController) {
    val popped = navController.popBackStack(NavRoutes.IDENTITY_DOCUMENT, inclusive = false)
    if (!popped) {
        navController.navigate(NavRoutes.IDENTITY_DOCUMENT) {
            popUpTo(NavRoutes.PROFILE) { inclusive = false }
            launchSingleTop = true
        }
    }
}

@Composable
private fun LoginDestination(
    navController: NavHostController,
    showError: Boolean = false,
) {
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isGoogleRequesting by remember { mutableStateOf(false) }
    var googleError by remember { mutableStateOf<String?>(null) }

    val onLogIn: (email: String, password: String) -> Unit = { email, password ->
        authViewModel.login(email, password) {
            navController.navigateToHome()
        }
    }
    val onForgotPassword: () -> Unit = {
        navController.navigate(NavRoutes.FORGOT_PASSWORD)
    }
    val onGoogleSignIn: () -> Unit = {
        if (!isGoogleRequesting && !authState.isLoading) {
            isGoogleRequesting = true
            googleError = null
            authViewModel.clearError()
            scope.launch {
                GoogleAuthClient.requestIdToken(context)
                    .onSuccess { idToken ->
                        isGoogleRequesting = false
                        authViewModel.googleLogin(idToken) {
                            navController.navigateToHome()
                        }
                    }
                    .onFailure { throwable ->
                        isGoogleRequesting = false
                        if (throwable !is GetCredentialCancellationException) {
                            googleError = throwable.message
                                ?.takeIf { it.isNotBlank() }
                                ?: "Google sign-in failed. Try again."
                        }
                    }
            }
        }
    }
    val onCreateAccount: () -> Unit = {
        navController.navigate(NavRoutes.CREATE_ACCOUNT)
    }

    val errorMessage = googleError ?: authState.errorMessage

    if (showError && errorMessage == null) {
        LoginErrorScreen(
            onLogIn = onLogIn,
            onForgotPassword = onForgotPassword,
            onGoogleSignIn = onGoogleSignIn,
            onCreateAccount = onCreateAccount,
            isGoogleLoading = isGoogleRequesting,
        )
    } else {
        LoginScreen(
            onLogIn = onLogIn,
            onForgotPassword = onForgotPassword,
            onGoogleSignIn = onGoogleSignIn,
            onCreateAccount = onCreateAccount,
            showError = errorMessage != null,
            isLoading = authState.isLoading,
            isGoogleLoading = isGoogleRequesting,
            errorMessage = errorMessage,
        )
    }
}

/** Signs in and drops the whole auth back stack. */
private fun NavHostController.navigateToHome() {
    navigate(NavRoutes.HOME) {
        popUpTo(NavRoutes.LOGIN) { inclusive = true }
        launchSingleTop = true
    }
}

/** Returns to Login, collapsing any in-progress reset/account flow. */
private fun NavHostController.navigateToLogin() {
    navigate(NavRoutes.LOGIN) {
        popUpTo(NavRoutes.LOGIN) { inclusive = true }
        launchSingleTop = true
    }
}

/** Signs out, clearing the whole signed-in stack before showing Login. */
private fun NavHostController.navigateToLogout() {
    // The signed-in stack is anchored on Home; pop through it so Login cannot
    // sit on top of authenticated destinations.
    if (!popBackStack(NavRoutes.HOME, inclusive = true)) {
        while (popBackStack()) {
            // Drain any unexpected stack so logout always ends on Login only.
        }
    }
    navigate(NavRoutes.LOGIN) {
        launchSingleTop = true
    }
}

/**
 * Switches between the signed-in tabs. The graph starts at Login, so resets
 * anchor on Home instead of the graph start destination.
 */
private fun NavHostController.navigateToMain(route: String) {
    // Re-navigating to the current route would pop and restore the entry,
    // clearing its view model and re-running its loading work.
    if (!shouldNavigateToTab(currentDestination?.route, route)) return
    // Navigate to the tab root, saving and restoring state so view models
    // (e.g. Browse cars filters, scroll position) survive tab switches.
    navigate(route) {
        popUpTo(NavRoutes.HOME) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
