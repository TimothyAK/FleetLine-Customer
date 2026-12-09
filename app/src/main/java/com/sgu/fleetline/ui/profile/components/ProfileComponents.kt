package com.sgu.fleetline.ui.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.profile.CustomerProfile
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/** Customer name and account type under the Profile app-bar title. */
@Composable
fun ProfileHeader(
    profile: CustomerProfile,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = profile.fullName,
            style = FleetlineType.HeadingScreen,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = profile.accountType,
            style = FleetlineType.LabelMetadata,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** White personal-information card (mockup 24). */
@Composable
fun ProfileInfoCard(
    profile: CustomerProfile,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
    ) {
        Text(
            text = "Personal information",
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space12))
        ProfileInfoField(label = "Full name", value = profile.fullName)
        Spacer(Modifier.height(Dimens.space12))
        ProfileInfoField(label = "Email", value = profile.email)
        Spacer(Modifier.height(Dimens.space12))
        ProfileInfoField(label = "Phone number", value = profile.phoneNumber)
    }
}

@Composable
private fun ProfileInfoField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = value,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Outlined action that opens the profile-details editor. */
@Composable
fun ProfileUpdateButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(Dimens.radiusPillInner),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Text(
            text = "Update profile",
            style = FleetlineType.LabelLink,
        )
    }
}

/** Tappable entry point into the driving-licence flow (mockup 24). */
@Composable
fun ProfileLicenceEntryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(Dimens.space16),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Driving licence",
                style = FleetlineType.TitleCompact,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(Dimens.space4))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = "View or update your licence and photo",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Tappable entry point into the identity-document flow. */
@Composable
fun ProfileIdentityEntryCard(
    onClick: () -> Unit,
    statusText: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(Dimens.space16),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Identity document",
                style = FleetlineType.TitleCompact,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(Dimens.space4))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = statusText ?: "Add your KTP or passport",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392)
@Composable
private fun ProfileCardsPreview() {
    FleetlineTheme {
        Column(
            modifier = Modifier.padding(Dimens.screenInset),
            verticalArrangement = Arrangement.spacedBy(Dimens.space12),
        ) {
            ProfileInfoCard(profile = CustomerProfile.Sample)
            ProfileLicenceEntryCard(onClick = {})
            ProfileIdentityEntryCard(onClick = {})
        }
    }
}
