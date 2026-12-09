package com.sgu.fleetline.ui.licence

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LicenceUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

/** Loads the signed-in customer's licence from `GET /me/driving-license`. */
class LicenceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)

    private val _state = MutableStateFlow(LicenceUiState())
    val state: StateFlow<LicenceUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            repository.drivingLicense()
                .onSuccess { licence ->
                    if (licence != null) {
                        LicenceStore.save(licence.toDrivingLicence())
                    } else {
                        LicenceStore.clear()
                    }
                    _state.update { it.copy(isLoading = false) }
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = FleetlineRepository.errorMessage(throwable),
                        )
                    }
                }
        }
    }
}
