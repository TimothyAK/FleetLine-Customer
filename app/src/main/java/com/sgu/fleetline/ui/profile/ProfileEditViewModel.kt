package com.sgu.fleetline.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ProfileEditUiState(
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

/** Edits the signed-in customer's name and phone number via `PATCH /me`. */
class ProfileEditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)
    private val session = repository.sessionStore

    private val _profile = MutableStateFlow(CustomerProfile())
    val profile: StateFlow<CustomerProfile> = _profile.asStateFlow()

    private val _state = MutableStateFlow(ProfileEditUiState())
    val state: StateFlow<ProfileEditUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                session.userNameFlow,
                session.userEmailFlow,
                session.userPhoneFlow,
            ) { name, email, phone ->
                CustomerProfile(
                    fullName = name?.takeIf { it.isNotBlank() } ?: "Fleetline customer",
                    email = email.orEmpty(),
                    phoneNumber = phone.orEmpty(),
                    accountType = "CUSTOMER ACCOUNT",
                )
            }.collect { _profile.value = it }
        }
    }

    fun updateProfile(name: String, phoneNumber: String, onSuccess: () -> Unit) {
        if (_state.value.isSaving) return
        val trimmedName = name.trim()
        val trimmedPhone = phoneNumber.trim()
        val error = when {
            trimmedName.length < 2 -> "Enter your full name (at least 2 characters)."
            trimmedName.length > 100 -> "Your name must be 100 characters or fewer."
            trimmedPhone.isNotEmpty() && !isValidPhone(trimmedPhone) ->
                "Enter a valid phone number, e.g. +6281234567890."
            else -> null
        }
        if (error != null) {
            _state.value = ProfileEditUiState(errorMessage = error)
            return
        }
        viewModelScope.launch {
            _state.value = ProfileEditUiState(isSaving = true)
            repository.updateMe(
                name = trimmedName,
                phoneNumber = trimmedPhone.takeIf { it.isNotBlank() },
            ).onSuccess {
                _state.value = ProfileEditUiState()
                onSuccess()
            }.onFailure { throwable ->
                _state.value = ProfileEditUiState(
                    errorMessage = FleetlineRepository.errorMessage(throwable),
                )
            }
        }
    }

    fun clearError() {
        if (_state.value.errorMessage != null) {
            _state.value = ProfileEditUiState(isSaving = _state.value.isSaving)
        }
    }

    private fun isValidPhone(phone: String): Boolean {
        if (!PHONE_CHARS.matches(phone)) return false
        return phone.count { it.isDigit() } in 6..15
    }

    private companion object {
        val PHONE_CHARS = Regex("^\\+?[0-9\\s\\-()]+$")
    }
}
