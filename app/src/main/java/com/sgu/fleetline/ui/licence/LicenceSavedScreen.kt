package com.sgu.fleetline.ui.licence

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.licence.components.LicenceDetailsCard
import com.sgu.fleetline.ui.licence.components.LicenceNoticeBanner
import com.sgu.fleetline.ui.licence.components.LicencePhoto
import com.sgu.fleetline.ui.licence.components.LicencePrimaryButton
import com.sgu.fleetline.ui.licence.components.LicenceTopBar
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme

/**
 * Licence saved confirmation (mockup 33). Both the Done action and the app bar
 * back arrow return to the live View screen.
 */
@Composable
fun LicenceSavedScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    val licence = LicenceStore.licence ?: DrivingLicence.Sample
    LicenceSavedContent(
        licence = licence,
        onBack = onBack,
        onDone = onDone,
    )
}

@Composable
private fun LicenceSavedContent(
    licence: DrivingLicence,
    onBack: () -> Unit,
    onDone: () -> Unit,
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
            LicenceNoticeBanner(
                title = "Licence saved successfully",
                body = "Your driving licence details and photo are up to date.",
            )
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
                text = "Done",
                onClick = onDone,
            )
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun LicenceSavedScreenPreview() {
    FleetlineTheme {
        LicenceSavedContent(
            licence = DrivingLicence.Sample,
            onBack = {},
            onDone = {},
        )
    }
}
