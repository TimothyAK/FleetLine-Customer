package com.sgu.fleetline.ui.licence

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.licence.components.LicenceDetailsCard
import com.sgu.fleetline.ui.licence.components.LicencePhoto
import com.sgu.fleetline.ui.licence.components.LicencePrimaryButton
import com.sgu.fleetline.ui.licence.components.LicenceTopBar
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Driving licence view. Fetches the licence from the API on entry, then shows
 * the saved licence, the empty state, or a retryable error.
 */
@Composable
fun LicenceScreen(
    onBack: () -> Unit,
    onAddLicence: () -> Unit,
    onUpdateLicence: () -> Unit,
    viewModel: LicenceViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val licence = LicenceStore.licence

    when {
        licence != null -> LicenceContent(
            licence = licence,
            onBack = onBack,
            onUpdateLicence = onUpdateLicence,
            refreshError = state.errorMessage,
            onRetry = viewModel::refresh,
        )

        state.isLoading -> LicenceLoadingContent(onBack = onBack)
        state.errorMessage != null -> LicenceErrorContent(
            onBack = onBack,
            message = state.errorMessage.orEmpty(),
            onRetry = viewModel::refresh,
        )

        else -> NoLicenceContent(onBack = onBack, onAddLicence = onAddLicence)
    }
}

@Composable
private fun LicenceContent(
    licence: DrivingLicence,
    onBack: () -> Unit,
    onUpdateLicence: () -> Unit,
    refreshError: String? = null,
    onRetry: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = "Driving licence", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "Your driving licence",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (refreshError != null) {
                Spacer(Modifier.height(Dimens.space12))
                LicenceInlineError(message = refreshError, onRetry = onRetry)
            }
            Spacer(Modifier.height(Dimens.space16))
            LicencePhoto(
                licence = licence,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(Dimens.radiusSkeletonImage)),
            )
            Spacer(Modifier.height(Dimens.space16))
            LicenceDetailsCard(licence = licence)
            Spacer(Modifier.height(Dimens.space16))
            LicencePrimaryButton(
                text = "Update licence",
                onClick = onUpdateLicence,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun LicenceLoadingContent(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = "Driving licence", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Dimens.screenInset),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "Loading your licence...",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LicenceErrorContent(
    onBack: () -> Unit,
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = "Driving licence", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(80.dp))
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp),
            )
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "Couldn't load your licence",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space12))
            Text(
                text = message,
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space24))
            LicencePrimaryButton(
                text = "Try again",
                onClick = onRetry,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun LicenceInlineError(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(Dimens.space16),
    ) {
        Text(
            text = "Couldn't refresh the licence",
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = message,
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
        Spacer(Modifier.height(Dimens.space8))
        LicencePrimaryButton(
            text = "Try again",
            onClick = onRetry,
            height = 44.dp,
        )
    }
}

/**
 * Empty licence state (mockup 23). Shown when the API reports that the customer
 * has no active licence yet.
 */
@Composable
internal fun NoLicenceContent(
    onBack: () -> Unit,
    onAddLicence: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = "Driving licence", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(80.dp))
            Icon(
                imageVector = Icons.Filled.CloudUpload,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
            )
            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "No driving licence yet",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space12))
            Text(
                text = "Add your driving licence details and a clear photo to keep " +
                    "your profile complete.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space24))
            LicencePrimaryButton(
                text = "Add driving licence",
                onClick = onAddLicence,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun LicenceScreenPreview() {
    FleetlineTheme {
        LicenceContent(
            licence = DrivingLicence.Sample,
            onBack = {},
            onUpdateLicence = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun LicenceScreenEmptyPreview() {
    FleetlineTheme {
        NoLicenceContent(
            onBack = {},
            onAddLicence = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun LicenceScreenErrorPreview() {
    FleetlineTheme {
        LicenceErrorContent(
            onBack = {},
            message = "You're offline. Check your connection and try again.",
            onRetry = {},
        )
    }
}
