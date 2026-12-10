package com.sgu.fleetline.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sgu.fleetline.data.repo.FleetlineRepository
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.cars.SearchSession
import com.sgu.fleetline.ui.identity.IdentityDocumentStore
import com.sgu.fleetline.ui.identity.toIdentityDocument
import com.sgu.fleetline.ui.licence.LicenceStore
import com.sgu.fleetline.ui.licence.toDrivingLicence
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Profile details of the signed-in customer, backed by the API session. */
class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FleetlineRepository(application)
    private val session = repository.sessionStore

    private val _profile = MutableStateFlow(CustomerProfile())
    val profile: StateFlow<CustomerProfile> = _profile.asStateFlow()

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
        refresh()
    }

    /** Reloads the profile and driving licence from the API. */
    fun refresh() {
        viewModelScope.launch { repository.me() }
        viewModelScope.launch {
            repository.drivingLicense().onSuccess { licence ->
                if (licence != null) LicenceStore.save(licence.toDrivingLicence())
            }
        }
        viewModelScope.launch {
            repository.identityDocuments().onSuccess { documents ->
                IdentityDocumentStore.saveAll(documents.map { it.toIdentityDocument() })
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            LicenceStore.clear()
            IdentityDocumentStore.clear()
            // Clear browse cars state so filters/results reset on re-login
            CarsRepository.replaceAll(emptyList())
            SearchSession.criteria = null
            SearchSession.selectedCar = null
            onLoggedOut()
        }
    }
}
