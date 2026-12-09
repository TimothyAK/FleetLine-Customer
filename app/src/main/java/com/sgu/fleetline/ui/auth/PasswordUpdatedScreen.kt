package com.sgu.fleetline.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/** Password updated (mockup 06). */
@Composable
fun PasswordUpdatedScreen(
    onBack: () -> Unit = {},
    onBackToLogIn: () -> Unit = {},
) {
    AuthScreen(title = "Password updated", onBack = onBack) {
        Spacer(Modifier.height(64.dp))
        AuthStatusIcon(
            icon = Icons.Filled.CheckCircle,
            contentDescription = null,
        )
        Spacer(Modifier.height(Dimens.space16))
        Text(
            text = "Password updated",
            style = FleetlineType.HeadingScreen,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = "You can now log in with your new password.",
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimens.space24))
        AuthPrimaryButton(
            text = "Back to log in",
            onClick = onBackToLogIn,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun PasswordUpdatedScreenPreview() {
    FleetlineTheme {
        PasswordUpdatedScreen()
    }
}
