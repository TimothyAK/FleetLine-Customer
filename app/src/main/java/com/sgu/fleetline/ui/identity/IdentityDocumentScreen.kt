package com.sgu.fleetline.ui.identity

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
import com.sgu.fleetline.ui.identity.components.IdentityDocumentDetailsCard
import com.sgu.fleetline.ui.identity.components.IdentityDocumentPhoto
import com.sgu.fleetline.ui.licence.components.LicenceNoticeBanner
import com.sgu.fleetline.ui.licence.components.LicencePrimaryButton
import com.sgu.fleetline.ui.licence.components.LicenceTopBar
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Identity document view. Fetches the customer's documents on entry, then shows
 * the saved documents, the empty state, or a retryable error.
 */
@Composable
fun IdentityDocumentScreen(
    onBack: () -> Unit,
    onAddDocument: () -> Unit,
    viewModel: IdentityDocumentViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val documents = IdentityDocumentStore.documents

    when {
        documents.isNotEmpty() -> IdentityDocumentContent(
            documents = IdentityDocumentStore.active.ifEmpty { documents },
            onBack = onBack,
            onAddDocument = onAddDocument,
            refreshError = state.errorMessage,
            onRetry = viewModel::refresh,
        )

        state.isLoading -> IdentityLoadingContent(onBack = onBack)
        state.errorMessage != null -> IdentityErrorContent(
            onBack = onBack,
            message = state.errorMessage.orEmpty(),
            onRetry = viewModel::refresh,
        )

        else -> NoIdentityDocumentContent(onBack = onBack, onAddDocument = onAddDocument)
    }
}

@Composable
private fun IdentityDocumentContent(
    documents: List<IdentityDocument>,
    onBack: () -> Unit,
    onAddDocument: () -> Unit,
    refreshError: String? = null,
    onRetry: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = "Identity document", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = "Your identity document",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (refreshError != null) {
                Spacer(Modifier.height(Dimens.space12))
                IdentityInlineError(message = refreshError, onRetry = onRetry)
            }
            documents.forEach { document ->
                Spacer(Modifier.height(Dimens.space16))
                IdentityDocumentPhoto(
                    document = document,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(Dimens.radiusSkeletonImage)),
                )
                Spacer(Modifier.height(Dimens.space16))
                IdentityDocumentDetailsCard(document = document)
            }
            Spacer(Modifier.height(Dimens.space16))
            LicenceNoticeBanner(
                title = "Uploading replaces the active document",
                body = "A KTP or passport upload replaces your current active document " +
                    "of the same type.",
            )
            Spacer(Modifier.height(Dimens.space16))
            LicencePrimaryButton(
                text = "Add / replace document",
                onClick = onAddDocument,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun IdentityLoadingContent(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = "Identity document", onBack = onBack)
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
                text = "Loading your identity document...",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun IdentityErrorContent(
    onBack: () -> Unit,
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = "Identity document", onBack = onBack)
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
                text = "Couldn't load your identity document",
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
private fun IdentityInlineError(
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
            text = "Couldn't refresh the identity document",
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

/** Empty identity state shown when the API reports no document. */
@Composable
internal fun NoIdentityDocumentContent(
    onBack: () -> Unit,
    onAddDocument: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = "Identity document", onBack = onBack)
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
                text = "No identity document yet",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space12))
            Text(
                text = "Upload a KTP or passport photo so your profile is complete and " +
                    "you can book a car.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space24))
            LicencePrimaryButton(
                text = "Add identity document",
                onClick = onAddDocument,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun IdentityDocumentScreenPreview() {
    FleetlineTheme {
        IdentityDocumentContent(
            documents = listOf(
                IdentityDocument(
                    type = IdentityDocumentType.KTP,
                    number = "3171000000000001",
                    issuingCountry = "ID",
                    isActive = true,
                ),
            ),
            onBack = {},
            onAddDocument = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun IdentityDocumentScreenEmptyPreview() {
    FleetlineTheme {
        NoIdentityDocumentContent(
            onBack = {},
            onAddDocument = {},
        )
    }
}
