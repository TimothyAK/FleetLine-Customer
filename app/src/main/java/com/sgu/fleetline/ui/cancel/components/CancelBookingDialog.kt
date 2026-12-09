package com.sgu.fleetline.ui.cancel.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sgu.fleetline.ui.booking.BookingDates
import com.sgu.fleetline.ui.booking.components.BookingPrimaryButton
import com.sgu.fleetline.ui.cancel.cancellationPeriod
import com.sgu.fleetline.ui.cars.Car
import com.sgu.fleetline.ui.cars.CarsRepository
import com.sgu.fleetline.ui.theme.ActionDestructive
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType
import com.sgu.fleetline.ui.theme.TextOnPrimary

/**
 * Cancel confirmation from mockup 17. Rendered as a real dialog over Booking
 * details so dismissing it keeps the customer on the detail screen.
 */
@Composable
fun CancelBookingDialog(
    car: Car,
    dates: BookingDates,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CancelBookingDialogContent(
            car = car,
            dates = dates,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
        )
    }
}

@Composable
fun CancelBookingDialogContent(
    car: Car,
    dates: BookingDates,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp),
        shape = RoundedCornerShape(Dimens.radiusDialog),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
    ) {
        Column(modifier = Modifier.padding(Dimens.space24)) {
            Text(
                text = "Cancel this booking?",
                style = FleetlineType.HeadingScreen,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Dimens.space12))
            Text(
                text = "Your ${car.model} booking for " +
                    "${cancellationPeriod(dates, includeYear = false)} will be " +
                    "cancelled. This can’t be undone.",
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.space20))
            BookingPrimaryButton(
                text = "Keep booking",
                onClick = onDismiss,
            )
            Spacer(Modifier.height(Dimens.space12))
            CancelDestructiveButton(
                text = "Yes, cancel booking",
                onClick = onConfirm,
            )
        }
    }
}

/** Full-width destructive pill used for the irreversible cancel action. */
@Composable
fun CancelDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(Dimens.radiusPillInner),
        colors = ButtonDefaults.buttonColors(
            containerColor = ActionDestructive,
            contentColor = TextOnPrimary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        Text(
            text = text,
            style = FleetlineType.LabelLink,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0x99000000, widthDp = 392, heightDp = 849)
@Composable
private fun CancelBookingDialogPreview() {
    FleetlineTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.15f))
                .padding(vertical = 120.dp),
            contentAlignment = Alignment.Center,
        ) {
            CancelBookingDialogContent(
                car = CarsRepository.cars.first(),
                dates = BookingDates.sample(),
                onDismiss = {},
                onConfirm = {},
            )
        }
    }
}
