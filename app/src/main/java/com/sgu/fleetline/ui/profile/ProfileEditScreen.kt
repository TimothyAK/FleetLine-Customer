package com.sgu.fleetline.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.licence.components.LicencePrimaryButton
import com.sgu.fleetline.ui.licence.components.LicenceTextField
import com.sgu.fleetline.ui.licence.components.LicenceTopBar
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Edits the customer's name and phone number. The API's `PATCH /me` endpoint
 * cannot change the email address, so it is shown read-only.
 */
@Composable
fun ProfileEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: ProfileEditViewModel = viewModel(),
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()

    ProfileEditContent(
        profile = profile,
        isSaving = state.isSaving,
        errorMessage = state.errorMessage,
        onBack = onBack,
        onClearError = viewModel::clearError,
        onSubmit = { name, phone ->
            viewModel.updateProfile(name, phone, onSaved)
        },
    )
}

@Composable
private fun ProfileEditContent(
    profile: CustomerProfile,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onClearError: () -> Unit,
    onSubmit: (name: String, phoneNumber: String) -> Unit,
) {
    // Null until the customer edits, so the fields follow the session profile
    // while it loads without overwriting anything already typed.
    var name by rememberSaveable { mutableStateOf<String?>(null) }
    var phoneNumber by rememberSaveable { mutableStateOf<String?>(null) }
    val nameValue = name ?: profile.fullName
    val phoneValue = phoneNumber ?: profile.phoneNumber

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = "Update profile", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "Keep your details up to date",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "Your name and phone number are used on bookings and pickup.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space24))
            LicenceTextField(
                value = nameValue,
                onValueChange = {
                    name = it
                    onClearError()
                },
                label = "Full name",
            )

            Spacer(Modifier.height(Dimens.space16))
            LicenceTextField(
                value = phoneValue,
                onValueChange = {
                    phoneNumber = it
                    onClearError()
                },
                label = "Phone number",
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done,
            )
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = "Include the country code, e.g. +6281234567890. Leave blank to keep your current number.",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space20))
            Text(
                text = "Email",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = profile.email,
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = "Email can't be changed here.",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (errorMessage != null) {
                Spacer(Modifier.height(Dimens.space16))
                Text(
                    text = errorMessage,
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(Modifier.height(Dimens.space24))
            LicencePrimaryButton(
                text = if (isSaving) "Saving..." else "Save changes",
                enabled = !isSaving,
                onClick = { onSubmit(nameValue, phoneValue) },
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun ProfileEditScreenPreview() {
    FleetlineTheme {
        ProfileEditContent(
            profile = CustomerProfile.Sample,
            isSaving = false,
            errorMessage = null,
            onBack = {},
            onClearError = {},
            onSubmit = { _, _ -> },
        )
    }
}
