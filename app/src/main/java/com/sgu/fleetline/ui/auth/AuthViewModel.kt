package com.sgu.fleetline.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * Shared authentication state for the login and create-account screens. The
 * API returns a bearer token which [FleetlineRepository] stores in the session
 * data store, so screens only need to react to success/failure.
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthUiState(errorMessage = "Enter your email and password.")
            return
        }
        submit(onSuccess) { repository.login(email, password) }
    }

    fun register(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        password: String,
        onSuccess: () -> Unit,
    ) {
        val name = listOf(firstName.trim(), lastName.trim())
            .filter { it.isNotBlank() }
            .joinToString(" ")
        val error = when {
            name.isBlank() -> "Enter your name."
            email.isBlank() -> "Enter your email address."
            password.length < 8 -> "Use at least 8 characters for your password."
            else -> null
        }
        if (error != null) {
            _state.value = AuthUiState(errorMessage = error)
            return
        }
        submit(onSuccess) { repository.register(name, email, password, phoneNumber) }
    }

    fun googleLogin(idToken: String, onSuccess: () -> Unit) {
        submit(onSuccess) { repository.googleLogin(idToken) }
    }

    /** Forgot password: asks the API to email a reset link. */
    fun requestPasswordReset(email: String, onSuccess: () -> Unit) {
        if (email.isBlank()) {
            _state.value = AuthUiState(errorMessage = "Enter your email address.")
            return
        }
        if (email.length > 254) {
            _state.value = AuthUiState(errorMessage = "Email must be maximum 254 characters.")
            return
        }
        submit(onSuccess) { repository.requestPasswordReset(email) }
    }

    /** Set a new password with the token from the reset email. */
    fun resetPassword(
        token: String,
        newPassword: String,
        confirmPassword: String,
        email: String? = null,
        onSuccess: () -> Unit = {},
    ) {
        val error = when {
            token.isBlank() -> "Paste the reset code from your email."
            token.length > 200 -> "Reset code must be maximum 200 characters."
            newPassword.length < 8 -> "Use at least 8 characters for your new password."
            newPassword.length > 72 -> "Password must be maximum 72 characters."
            newPassword != confirmPassword -> "The passwords don't match."
            else -> null
        }
        if (error != null) {
            _state.value = AuthUiState(errorMessage = error)
            return
        }
        submit(onSuccess) { repository.resetPassword(token, newPassword, email) }
    }

    fun clearError() {
        if (_state.value.errorMessage != null) _state.value = AuthUiState()
    }

    private fun submit(onSuccess: () -> Unit, block: suspend () -> Result<*>) {
        if (_state.value.isLoading) return
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            block()
                .onSuccess {
                    _state.value = AuthUiState()
                    onSuccess()
                }
                .onFailure { throwable ->
                    _state.value = AuthUiState(
                        errorMessage = FleetlineRepository.errorMessage(throwable),
                    )
                }
        }
    }
}
