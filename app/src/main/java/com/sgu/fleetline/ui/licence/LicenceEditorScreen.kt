package com.sgu.fleetline.ui.licence

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.licence.components.LicenceFormContent

/**
 * Combined licence details + photo editor used by both Add and Update.
 *
 * The selected photo is kept in the form, so the details and the image are
 * submitted together with a single `POST /me/driving-license` request.
 */
@Composable
fun LicenceEditorScreen(
    title: String,
    heading: String,
    submitLabel: String,
    initial: DrivingLicence,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: UploadLicenceViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val initialLicence = remember { initial }
    var photoUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            photoUriString = uri.toString()
            localError = null
        }
    }

    val pickedFileName = photoUriString
        ?.let(Uri::parse)
        ?.lastPathSegment
        ?.substringAfterLast('/')
    val currentPhotoFileName = initialLicence.photoFileName.takeIf { it.isNotBlank() }

    LicenceFormContent(
        title = title,
        heading = heading,
        submitLabel = submitLabel,
        initial = initialLicence,
        photoFileName = pickedFileName ?: currentPhotoFileName,
        photoModel = photoUriString ?: initialLicence.photoUrl,
        isSubmitting = state.isUploading,
        errorMessage = localError ?: state.errorMessage,
        onBack = onBack,
        onChoosePhoto = { picker.launch("image/*") },
        onSubmit = { details ->
            val photoUri = photoUriString?.let(Uri::parse)
            if (photoUri == null && currentPhotoFileName == null) {
                localError = "Choose a licence photo to continue."
            } else {
                localError = null
                viewModel.upload(photoUri, details, onSaved)
            }
        },
    )
}
