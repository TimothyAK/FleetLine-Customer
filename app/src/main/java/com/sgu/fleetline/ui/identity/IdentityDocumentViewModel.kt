package com.sgu.fleetline.ui.identity

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IdentityDocumentUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

/** Loads the signed-in customer's documents from `GET /me/identity-documents`. */
class IdentityDocumentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)

    private val _state = MutableStateFlow(IdentityDocumentUiState())
    val state: StateFlow<IdentityDocumentUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            repository.identityDocuments()
                .onSuccess { documents ->
                    IdentityDocumentStore.saveAll(documents.map { it.toIdentityDocument() })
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
