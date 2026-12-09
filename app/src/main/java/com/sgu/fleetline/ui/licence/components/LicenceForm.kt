package com.sgu.fleetline.ui.licence.components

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
import com.sgu.fleetline.ui.licence.DrivingLicence
import com.sgu.fleetline.ui.licence.formatIsoDateInput
import com.sgu.fleetline.ui.licence.toIsoDateInput
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Combined Add/Update licence form. Details and the licence photo are submitted
 * together in one API call, so the photo picker lives on this screen instead of
 * on a separate step.
 */
@Composable
fun LicenceFormContent(
    title: String,
    heading: String,
    submitLabel: String,
    initial: DrivingLicence,
    onBack: () -> Unit,
    onChoosePhoto: () -> Unit,
    onSubmit: (DrivingLicence) -> Unit,
    photoFileName: String? = null,
    photoModel: String? = null,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
) {
    var licenceNumber by rememberSaveable(initial) { mutableStateOf(initial.licenceNumber) }
    var issuingCountry by rememberSaveable(initial) { mutableStateOf(initial.issuingCountry) }
    var issueDate by rememberSaveable(initial) {
        mutableStateOf(initial.issueDate.toIsoDateInput())
    }
    var expiryDate by rememberSaveable(initial) {
        mutableStateOf(initial.expiryDate.toIsoDateInput())
    }

    val details = initial.copy(
        licenceNumber = licenceNumber,
        issuingCountry = issuingCountry,
        issueDate = issueDate,
        expiryDate = expiryDate,
    )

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
                text = "Enter details exactly as shown on your licence.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space24))
            LicenceTextField(
                value = licenceNumber,
                onValueChange = { licenceNumber = it },
                label = "Licence number",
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
            Spacer(Modifier.height(Dimens.space16))
            LicenceTextField(
                value = issueDate,
                onValueChange = { issueDate = formatIsoDateInput(it) },
                label = "Issue date",
                keyboardType = KeyboardType.Number,
            )
            Spacer(Modifier.height(Dimens.space16))
            LicenceTextField(
                value = expiryDate,
                onValueChange = { expiryDate = formatIsoDateInput(it) },
                label = "Expiry date",
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            )
            Spacer(Modifier.height(Dimens.space4))
            Text(
                text = "Format: YYYY-MM-DD. Dashes are added automatically.",
                style = FleetlineType.BodySupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space24))
            LicenceUploadPhotoCard(
                onClick = onChoosePhoto,
                fileName = photoFileName,
                photoModel = photoModel,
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
                text = if (isSubmitting) "Saving licence..." else submitLabel,
                onClick = { onSubmit(details) },
                enabled = !isSubmitting,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun LicenceFormAddPreview() {
    FleetlineTheme {
        LicenceFormContent(
            title = "Add driving licence",
            heading = "Add your licence details",
            submitLabel = "Save licence",
            initial = DrivingLicence.Sample,
            onBack = {},
            onChoosePhoto = {},
            onSubmit = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun LicenceFormUpdatePreview() {
    FleetlineTheme {
        LicenceFormContent(
            title = "Update driving licence",
            heading = "Keep your details up to date",
            submitLabel = "Save changes",
            initial = DrivingLicence.Sample,
            photoFileName = "licence_front.jpg",
            onBack = {},
            onChoosePhoto = {},
            onSubmit = {},
        )
    }
}
