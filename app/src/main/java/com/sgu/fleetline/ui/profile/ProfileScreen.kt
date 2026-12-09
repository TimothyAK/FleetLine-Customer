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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.components.ScreenHeader
import com.sgu.fleetline.ui.identity.IdentityDocumentStore
import com.sgu.fleetline.ui.licence.components.LicencePrimaryButton
import com.sgu.fleetline.ui.profile.components.ProfileHeader
import com.sgu.fleetline.ui.profile.components.ProfileIdentityEntryCard
import com.sgu.fleetline.ui.profile.components.ProfileInfoCard
import com.sgu.fleetline.ui.profile.components.ProfileLicenceEntryCard
import com.sgu.fleetline.ui.profile.components.ProfileUpdateButton
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme

/**
 * Profile dashboard (mockup 24) and the entry point into the driving-licence
 * flow. Personal details come from the signed-in session and are edited through
 * `PATCH /me` on the [ProfileEditScreen].
 */
@Composable
fun ProfileScreen(
    onOpenLicence: () -> Unit,
    onOpenIdentityDocument: () -> Unit,
    onEditProfile: () -> Unit,
    onLogOut: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel(),
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val identityStatus = IdentityDocumentStore.active.firstOrNull()?.profileStatus()
    ProfileContent(
        profile = profile,
        identityStatus = identityStatus,
        onOpenLicence = onOpenLicence,
        onOpenIdentityDocument = onOpenIdentityDocument,
        onEditProfile = onEditProfile,
        onLogOut = { viewModel.logout(onLogOut) },
    )
}

@Composable
private fun ProfileContent(
    profile: CustomerProfile,
    identityStatus: String?,
    onOpenLicence: () -> Unit,
    onOpenIdentityDocument: () -> Unit,
    onEditProfile: () -> Unit,
    onLogOut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ScreenHeader(title = "Profile")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space16))
            ProfileHeader(profile = profile)

            Spacer(Modifier.height(Dimens.space16))
            ProfileInfoCard(profile = profile)

            Spacer(Modifier.height(Dimens.space12))
            ProfileUpdateButton(onClick = onEditProfile)

            Spacer(Modifier.height(Dimens.space12))
            ProfileIdentityEntryCard(
                onClick = onOpenIdentityDocument,
                statusText = identityStatus,
            )

            Spacer(Modifier.height(Dimens.space12))
            ProfileLicenceEntryCard(onClick = onOpenLicence)

            Spacer(Modifier.height(Dimens.space16))
            LicencePrimaryButton(
                text = "Log out",
                onClick = onLogOut,
                height = 48.dp,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun ProfileScreenPreview() {
    FleetlineTheme {
        ProfileScreen(
            onOpenLicence = {},
            onOpenIdentityDocument = {},
            onEditProfile = {},
            onLogOut = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun ProfileScreenDarkPreview() {
    FleetlineTheme(darkTheme = true) {
        ProfileScreen(
            onOpenLicence = {},
            onOpenIdentityDocument = {},
            onEditProfile = {},
            onLogOut = {},
        )
    }
}
