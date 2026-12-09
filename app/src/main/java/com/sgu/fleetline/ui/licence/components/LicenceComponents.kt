package com.sgu.fleetline.ui.licence.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sgu.fleetline.ui.components.RemoteImage
import com.sgu.fleetline.ui.licence.DrivingLicence
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineType

/** White app bar shared by the driving-licence destinations. */
@Composable
fun LicenceTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.padding(start = Dimens.space4),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(Dimens.space4))
            Text(
                text = title,
                style = FleetlineType.HeadingAppBar,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Outlined field matching the licence form and auth field styling. */
@Composable
fun LicenceTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(Dimens.radiusField),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

/** Full-width primary pill button used by the licence screens. */
@Composable
fun LicencePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 52.dp,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        enabled = enabled,
        shape = RoundedCornerShape(Dimens.radiusPillInner),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        Text(
            text = text,
            style = FleetlineType.LabelLink,
        )
    }
}

/**
 * Licence photo from the API, with the document facsimile as the fallback when
 * no photo has been uploaded yet.
 */
@Composable
fun LicencePhoto(
    licence: DrivingLicence,
    modifier: Modifier = Modifier,
) {
    RemoteImage(
        url = licence.photoUrl,
        contentDescription = "Driving licence photo",
        modifier = modifier,
        fallback = {
            LicencePhotoPlaceholder(modifier = Modifier.fillMaxSize())
        },
    )
}

/**
 * Placeholder for the licence document photo. Fleetline does not bundle the
 * sample document artwork, so this draws a compact facsimile when the API has
 * no licence photo.
 */
@Composable
fun LicencePhotoPlaceholder(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Dimens.radiusSkeletonImage))
            .background(Color(0xFFDCE4EC))
            .padding(Dimens.space12),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFF4F7FA))
                .padding(horizontal = Dimens.space12, vertical = Dimens.space10),
        ) {
            Text(
                text = "GOVERNMENT OF INDIA",
                fontSize = 6.sp,
                lineHeight = 8.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.4.sp,
                color = Color(0xFF54657A),
            )
            Text(
                text = "DRIVING LICENCE",
                fontSize = 9.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1C2C44),
            )
            Spacer(Modifier.height(Dimens.space6))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(56.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFC7D2DE)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = Color(0xFF8493A4),
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(Modifier.width(Dimens.space8))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NAME",
                        fontSize = 5.sp,
                        lineHeight = 7.sp,
                        color = Color(0xFF6B7B8C),
                    )
                    Text(
                        text = "PRIYA SHARMA",
                        fontSize = 7.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1C2C44),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "DATE OF BIRTH",
                        fontSize = 5.sp,
                        lineHeight = 7.sp,
                        color = Color(0xFF6B7B8C),
                    )
                    Text(
                        text = "14 AUG 1992",
                        fontSize = 6.sp,
                        lineHeight = 8.sp,
                        color = Color(0xFF1C2C44),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "SAMPLE DOCUMENT",
                        fontSize = 8.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C2C44),
                    )
                }
            }
            Spacer(Modifier.height(Dimens.space6))
            Text(
                text = "DL NO. KA03 20190048211",
                fontSize = 6.sp,
                lineHeight = 8.sp,
                color = Color(0xFF54657A),
            )
        }
    }
}

/** White card listing the saved licence facts (mockups 19 and 33). */
@Composable
fun LicenceDetailsCard(
    licence: DrivingLicence,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
        verticalArrangement = Arrangement.spacedBy(Dimens.space12),
    ) {
        LicenceDetailField(label = "Licence number", value = licence.licenceNumber)
        LicenceDetailField(label = "Issuing country", value = licence.issuingCountry)
        LicenceDetailField(label = "Issue date", value = licence.issueDate)
        LicenceDetailField(label = "Expiry date", value = licence.expiryDate)
    }
}

@Composable
private fun LicenceDetailField(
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
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Tappable photo card shown on the combined Add/Update licence form. */
@Composable
fun LicenceUploadPhotoCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fileName: String? = null,
    photoModel: String? = null,
    emptyTitle: String = "Upload licence photo",
    emptyHint: String = "JPG, PNG or WebP · Clear, full document photo",
    selectedHint: String = "Photo selected · Tap to change",
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(Dimens.radiusCard)
    val hasPhoto = !fileName.isNullOrBlank()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (hasPhoto) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                },
                shape = shape,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(Dimens.space16),
    ) {
        if (hasPhoto && !photoModel.isNullOrBlank()) {
            RemoteImage(
                url = photoModel,
                contentDescription = "Selected licence photo",
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(Dimens.radiusField)),
                contentScale = ContentScale.Crop,
                fallback = {
                    Icon(
                        imageVector = Icons.Filled.CloudUpload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                },
            )
        } else {
            Icon(
                imageVector = Icons.Filled.CloudUpload,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = if (hasPhoto) fileName.orEmpty() else emptyTitle,
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = if (hasPhoto) selectedHint else emptyHint,
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Pale notice banner used by the Licence saved confirmation (mockup 33). */
@Composable
fun LicenceNoticeBanner(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(Dimens.space16),
    ) {
        Text(
            text = title,
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = body,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
