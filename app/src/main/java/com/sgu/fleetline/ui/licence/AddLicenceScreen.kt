package com.sgu.fleetline.ui.licence

import androidx.compose.runtime.Composable

/**
 * Add driving licence (mockup 20). Details and the licence photo are entered on
 * the same screen and saved together through the API.
 */
@Composable
fun AddLicenceScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    LicenceEditorScreen(
        title = "Add driving licence",
        heading = "Add your licence details",
        submitLabel = "Save licence",
        initial = DrivingLicence.Blank,
        onBack = onBack,
        onSaved = onSaved,
    )
}
