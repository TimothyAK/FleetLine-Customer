package com.sgu.fleetline.ui.identity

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
import com.sgu.fleetline.ui.identity.components.IdentityDocumentFormContent

/**
 * Combined identity document details + photo editor. The API replaces the
 * active document of the chosen type, so this screen is used for both the first
 * upload and later replacements.
 */
@Composable
fun IdentityDocumentEditorScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: UploadIdentityDocumentViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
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

    IdentityDocumentFormContent(
        title = "Add identity document",
        heading = "Upload your identity document",
        submitLabel = "Save document",
        initialDocuments = IdentityDocumentStore.active,
        photoFileName = pickedFileName,
        photoModel = photoUriString,
        isSubmitting = state.isUploading,
        errorMessage = localError ?: state.errorMessage,
        onBack = onBack,
        onChoosePhoto = { picker.launch("image/*") },
        onSubmit = { draft ->
            val photoUri = photoUriString?.let(Uri::parse)
            if (photoUri == null) {
                localError = "Choose an identity document photo to continue."
            } else {
                localError = null
                viewModel.upload(photoUri, draft, onSaved)
            }
        },
    )
}
