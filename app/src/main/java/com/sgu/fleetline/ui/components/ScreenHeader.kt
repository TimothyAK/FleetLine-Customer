package com.sgu.fleetline.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Sticky app-bar title used by the main tab destinations.
 *
 * Screens place this above their scrolling content column instead of inside it,
 * so the title stays pinned to the top while the body scrolls underneath.
 */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = FleetlineType.HeadingAppBar,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                start = Dimens.screenInset,
                end = Dimens.screenInset,
                top = Dimens.space16,
                bottom = Dimens.space8,
            ),
    )
}
