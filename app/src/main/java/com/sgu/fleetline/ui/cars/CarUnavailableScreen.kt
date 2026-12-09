package com.sgu.fleetline.ui.cars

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.cars.components.CarTopBar
import com.sgu.fleetline.ui.cars.components.ErrorBadge
import com.sgu.fleetline.ui.cars.components.PrimaryPillButton
import com.sgu.fleetline.ui.cars.components.SecondaryPillButton
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Car unavailable (mockup 32). Shown when a car is no longer available for the
 * selected rental dates, and as the fallback for an unknown car id.
 */
@Composable
fun CarUnavailableScreen(
    onBack: () -> Unit,
    onChangeDates: () -> Unit,
    onBrowseOtherCars: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(
                    start = Dimens.screenInset,
                    end = Dimens.screenInset,
                    top = Dimens.space8,
                    bottom = Dimens.space8,
                ),
        ) {
            CarTopBar(title = "Car unavailable", onBack = onBack)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenInset),
        ) {
            Spacer(Modifier.height(64.dp))

            ErrorBadge()
            Spacer(Modifier.height(Dimens.space20))
            Text(
                text = "This car isn't available",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Dimens.space8))
            Text(
                text = "The car is no longer available for your selected dates. " +
                    "Choose different dates or browse another car.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.space24))
            SelectedDatesCard()
            Spacer(Modifier.height(Dimens.space16))
            PrimaryPillButton(text = "Change rental dates", onClick = onChangeDates)
            Spacer(Modifier.height(Dimens.space12))
            SecondaryPillButton(text = "Browse other cars", onClick = onBrowseOtherCars)
            Spacer(Modifier.height(Dimens.space24))
        }
    }
}

@Composable
private fun SelectedDatesCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
    ) {
        Text(
            text = "2–4 December 2026",
            style = FleetlineType.TitleCompact,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = "10:00 AM · IST",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun CarUnavailablePreview() {
    FleetlineTheme {
        CarUnavailableScreen(
            onBack = {},
            onChangeDates = {},
            onBrowseOtherCars = {},
        )
    }
}
