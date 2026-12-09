package com.sgu.fleetline.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/** Reset email sent (mockup 04). */
@Composable
fun ResetEmailSentScreen(
    email: String = "",
    onBack: () -> Unit = {},
    onOpenResetLink: (email: String) -> Unit = {},
    onUseDifferentEmail: () -> Unit = {},
    onBackToLogIn: () -> Unit = {},
) {
    AuthScreen(title = "Check your email", onBack = onBack) {
        Spacer(Modifier.height(48.dp))
        AuthStatusIcon(
            icon = Icons.Filled.Email,
            contentDescription = null,
        )
        Spacer(Modifier.height(Dimens.space16))
        Text(
            text = "Check your inbox",
            style = FleetlineType.HeadingScreen,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Dimens.space12))
        Text(
            text = if (email.isBlank()) {
                "A password reset link has been sent to your email."
            } else {
                "A password reset link has been sent to $email."
            },
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = "Open the link in your email to choose a new password.",
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimens.space24))
        AuthPrimaryButton(
            text = "Open reset link",
            onClick = { onOpenResetLink(email) },
        )

        Spacer(Modifier.height(Dimens.space24))
        AuthTextLink(
            text = "Use a different email",
            onClick = onUseDifferentEmail,
        )
        Spacer(Modifier.height(Dimens.space20))
        AuthTextLink(
            text = "Back to log in",
            onClick = onBackToLogIn,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun ResetEmailSentScreenPreview() {
    FleetlineTheme {
        ResetEmailSentScreen()
    }
}
