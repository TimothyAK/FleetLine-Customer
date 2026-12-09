package com.sgu.fleetline.ui.identity.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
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
import com.sgu.fleetline.ui.identity.IdentityDocument
import com.sgu.fleetline.ui.identity.IdentityDocumentDraft
import com.sgu.fleetline.ui.identity.IdentityDocumentType
import com.sgu.fleetline.ui.licence.components.LicencePrimaryButton
import com.sgu.fleetline.ui.licence.components.LicenceTextField
import com.sgu.fleetline.ui.licence.components.LicenceTopBar
import com.sgu.fleetline.ui.licence.components.LicenceUploadPhotoCard
import com.sgu.fleetline.ui.licence.formatIsoDateInput
import com.sgu.fleetline.ui.licence.toIsoDateInput
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Combined Add/Replace identity document form. Details and the photo are
 * submitted together through `POST /me/identity-documents`.
 */
@Composable
fun IdentityDocumentFormContent(
    title: String,
    heading: String,
    submitLabel: String,
    initialDocuments: List<IdentityDocument>,
    onBack: () -> Unit,
    onChoosePhoto: () -> Unit,
    onSubmit: (IdentityDocumentDraft) -> Unit,
    photoFileName: String? = null,
    photoModel: String? = null,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
) {
    var type by rememberSaveable {
        mutableStateOf(initialDocuments.firstOrNull()?.type ?: IdentityDocumentType.KTP)
    }
    var number by rememberSaveable(type) {
        mutableStateOf(
            initialDocuments.firstOrNull { it.type == type }?.number.orEmpty(),
        )
    }
    var issuingCountry by rememberSaveable(type) {
        mutableStateOf(
            initialDocuments.firstOrNull { it.type == type }
                ?.issuingCountry
                ?.takeIf { it.isNotBlank() }
                ?: "ID",
        )
    }
    var expiryDate by rememberSaveable(type) {
        mutableStateOf(
            formatIsoDateInput(
                initialDocuments.firstOrNull { it.type == type }
                    ?.expiryDate
                    ?.toIsoDateInput()
                    .orEmpty(),
            ),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LicenceTopBar(title = title, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(Dimens.space16))
            Text(
                text = heading,
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "Enter the details exactly as shown on your document.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space24))
            Text(
                text = "Document type",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space8))
            IdentityTypeSelector(
                selected = type,
                onSelected = { type = it },
            )

            Spacer(Modifier.height(Dimens.space16))
            LicenceTextField(
                value = number,
                onValueChange = { number = it },
                label = if (type == IdentityDocumentType.KTP) {
                    "NIK (KTP number)"
                } else {
                    "Passport number"
                },
                keyboardType = if (type == IdentityDocumentType.KTP) {
                    KeyboardType.Number
                } else {
                    KeyboardType.Text
                },
            )
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = if (type == IdentityDocumentType.KTP) {
                    "16-digit NIK. Spaces and dashes are removed."
                } else {
                    "5–20 letters or digits."
                },
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space16))
            LicenceTextField(
                value = issuingCountry,
                onValueChange = { issuingCountry = it },
                label = "Issuing country code",
            )
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = "Two-letter code, e.g. ID for Indonesia.",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (type.requiresExpiry) {
                Spacer(Modifier.height(Dimens.space16))
                LicenceTextField(
                    value = expiryDate,
                    onValueChange = { expiryDate = formatIsoDateInput(it) },
                    label = "Passport expiry date",
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                )
                Spacer(Modifier.height(Dimens.space4))
                Text(
                    text = "Format: YYYY-MM-DD. Dashes are added automatically.",
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Spacer(Modifier.height(Dimens.space8))
                Text(
                    text = "A KTP has no expiry date.",
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(Dimens.space24))
            LicenceUploadPhotoCard(
                onClick = onChoosePhoto,
                fileName = photoFileName,
                photoModel = photoModel,
                emptyTitle = "Upload identity document photo",
                emptyHint = "JPG, PNG or WebP · Clear, full document photo",
                selectedHint = "Photo selected · Tap to change",
                enabled = !isSubmitting,
            )

            if (errorMessage != null) {
                Spacer(Modifier.height(Dimens.space12))
                Text(
                    text = errorMessage,
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(Modifier.height(Dimens.space16))
            LicencePrimaryButton(
                text = if (isSubmitting) "Saving document..." else submitLabel,
                onClick = {
                    onSubmit(
                        IdentityDocumentDraft(
                            type = type,
                            number = number,
                            issuingCountry = issuingCountry,
                            expiryDate = if (type.requiresExpiry) expiryDate else "",
                        ),
                    )
                },
                enabled = !isSubmitting,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun IdentityTypeSelector(
    selected: IdentityDocumentType,
    onSelected: (IdentityDocumentType) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.space8)) {
        IdentityDocumentType.entries.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelected(option) },
                label = { Text(option.label) },
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun IdentityDocumentFormKtpPreview() {
    FleetlineTheme {
        IdentityDocumentFormContent(
            title = "Add identity document",
            heading = "Upload your identity document",
            submitLabel = "Save document",
            initialDocuments = emptyList(),
            onBack = {},
            onChoosePhoto = {},
            onSubmit = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun IdentityDocumentFormPassportPreview() {
    FleetlineTheme {
        IdentityDocumentFormContent(
            title = "Add identity document",
            heading = "Upload your identity document",
            submitLabel = "Save document",
            initialDocuments = listOf(
                IdentityDocument(
                    type = IdentityDocumentType.PASSPORT,
                    number = "A1234567",
                    issuingCountry = "ID",
                    expiryDate = "2031-05-20",
                ),
            ),
            onBack = {},
            onChoosePhoto = {},
            onSubmit = {},
        )
    }
}
