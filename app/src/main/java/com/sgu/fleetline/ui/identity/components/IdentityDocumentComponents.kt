package com.sgu.fleetline.ui.identity.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sgu.fleetline.ui.components.RemoteImage
import com.sgu.fleetline.ui.identity.IdentityDocument
import com.sgu.fleetline.ui.identity.IdentityDocumentType
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineType

/** Identity document photo from the API, with a document facsimile fallback. */
@Composable
fun IdentityDocumentPhoto(
    document: IdentityDocument,
    modifier: Modifier = Modifier,
) {
    RemoteImage(
        url = document.photoUrl,
        contentDescription = "${document.type.label} photo",
        modifier = modifier,
        fallback = {
            IdentityDocumentPlaceholder(
                document = document,
                modifier = Modifier.fillMaxSize(),
            )
        },
    )
}

/**
 * Placeholder drawn when the API has no identity photo, matching the compact
 * document artwork used by the driving-licence screens.
 */
@Composable
fun IdentityDocumentPlaceholder(
    document: IdentityDocument,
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
                text = "REPUBLIC OF INDONESIA",
                fontSize = 6.sp,
                lineHeight = 8.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.4.sp,
                color = Color(0xFF54657A),
            )
            Text(
                text = if (document.type == IdentityDocumentType.PASSPORT) {
                    "PASSPORT"
                } else {
                    "IDENTITY CARD"
                },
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
                        text = "NUMBER",
                        fontSize = 5.sp,
                        lineHeight = 7.sp,
                        color = Color(0xFF6B7B8C),
                    )
                    Text(
                        text = document.number.ifBlank { "SAMPLE DOCUMENT" },
                        fontSize = 7.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1C2C44),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "ISSUING COUNTRY",
                        fontSize = 5.sp,
                        lineHeight = 7.sp,
                        color = Color(0xFF6B7B8C),
                    )
                    Text(
                        text = document.issuingCountry.ifBlank { "ID" },
                        fontSize = 6.sp,
                        lineHeight = 8.sp,
                        color = Color(0xFF1C2C44),
                    )
                }
            }
        }
    }
}

/** White card listing the saved identity document facts. */
@Composable
fun IdentityDocumentDetailsCard(
    document: IdentityDocument,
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
        IdentityDetailField(label = "Document type", value = document.type.label)
        IdentityDetailField(label = "Number", value = document.number)
        IdentityDetailField(label = "Issuing country", value = document.issuingCountry)
        IdentityDetailField(label = "Expiry date", value = document.expiryDisplay)
    }
}

@Composable
private fun IdentityDetailField(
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
