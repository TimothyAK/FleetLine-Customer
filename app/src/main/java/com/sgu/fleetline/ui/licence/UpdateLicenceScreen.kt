package com.sgu.fleetline.ui.licence

import androidx.compose.runtime.Composable

/**
 * Update driving licence (mockup 21). Prefills the details from the saved
 * licence; picking a new photo replaces the current one, while leaving it
 * untouched keeps the existing photo.
 */
@Composable
fun UpdateLicenceScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    LicenceEditorScreen(
        title = "Update driving licence",
        heading = "Keep your details up to date",
        submitLabel = "Save changes",
        initial = LicenceStore.licence ?: DrivingLicence.Blank,
        onBack = onBack,
        onSaved = onSaved,
    )
}
