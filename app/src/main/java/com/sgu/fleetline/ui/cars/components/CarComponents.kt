package com.sgu.fleetline.ui.cars.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.cars.Car
import com.sgu.fleetline.ui.components.RemoteImage
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineType
import com.sgu.fleetline.ui.theme.SurfaceSkeleton

/** Back arrow + screen title used by the car details and unavailable screens. */
@Composable
fun CarTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.width(Dimens.space12))
        Text(
            text = title,
            style = FleetlineType.HeadingAppBar,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

/** Car photo with a directions-car fallback when the API has no image. */
@Composable
fun CarImage(
    photoUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    iconSize: Int = 64,
) {
    RemoteImage(
        url = photoUrl,
        contentDescription = contentDescription,
        modifier = modifier,
        fallback = {
            Icon(
                imageVector = Icons.Filled.DirectionsCar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(iconSize.dp),
            )
        },
    )
}

/** Fleet card from mockup 08 · Browse cars. */
@Composable
fun CarListCard(
    car: Car,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
    ) {
        CarImage(
            photoUrl = car.photoUrl,
            contentDescription = car.model,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
        )
        Column(
            modifier = Modifier.padding(
                horizontal = Dimens.space16,
                vertical = Dimens.space12,
            ),
        ) {
            Text(
                text = car.model,
                style = FleetlineType.TitleCard,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(Dimens.space4))
            if (car.specs.isNotBlank()) {
                Text(
                    text = car.specs,
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(Dimens.space4))
            }
            if (car.plate.isNotBlank()) {
                Text(
                    text = car.plate,
                    style = FleetlineType.LabelMetadata,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/** Skeleton card shown while the fleet is loading (mockup 25). */
@Composable
fun CarSkeletonCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(Dimens.radiusSkeletonImage))
                .background(SurfaceSkeleton),
        )
        Spacer(Modifier.height(Dimens.space16))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(12.dp)
                .clip(RoundedCornerShape(Dimens.radiusField))
                .background(SurfaceSkeleton),
        )
        Spacer(Modifier.height(Dimens.space8))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(12.dp)
                .clip(RoundedCornerShape(Dimens.radiusField))
                .background(SurfaceSkeleton),
        )
    }
}

/** Navy circle with an exclamation mark used by error and unavailable states. */
@Composable
fun ErrorBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.PriorityHigh,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Primary pill button matching the mockups. */
@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(Dimens.radiusPillOuter),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Text(text = text, style = FleetlineType.LabelLink)
    }
}

/** Secondary outline pill button matching the mockups. */
@Composable
fun SecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(Dimens.radiusPillOuter),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
        ),
    ) {
        Text(text = text, style = FleetlineType.LabelLink)
    }
}

/** Label/value pair used in the car details fact card. */
@Composable
fun CarDetailField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.space4)) {
        Text(
            text = label,
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
