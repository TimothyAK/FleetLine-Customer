package com.sgu.fleetline.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/** Forgot password (mockup 03). Calls `POST /auth/request-reset-password`. */
@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit = {},
    onSendResetLink: (email: String) -> Unit = {},
    onBackToLogIn: () -> Unit = {},
    viewModel: AuthViewModel = viewModel(),
) {
    var email by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsStateWithLifecycle()

    AuthScreen(title = "Forgot password", onBack = onBack) {
        Spacer(Modifier.height(Dimens.space24))
        Text(
            text = "Forgot your password?",
            style = FleetlineType.HeadingScreen,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = "Enter your account email to receive a password reset link.",
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimens.space24))
        AuthTextField(
            value = email,
            onValueChange = {
                email = it
                viewModel.clearError()
            },
            label = "Email",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
        )

        if (state.errorMessage != null) {
            Spacer(Modifier.height(Dimens.space16))
            AuthErrorBanner(
                title = "Unable to send reset link",
                message = state.errorMessage.orEmpty(),
            )
        }

        Spacer(Modifier.height(Dimens.space20))
        AuthPrimaryButton(
            text = if (state.isLoading) "Sending..." else "Send reset link",
            enabled = !state.isLoading,
            onClick = {
                val address = email.trim()
                viewModel.requestPasswordReset(address) { onSendResetLink(address) }
            },
        )

        Spacer(Modifier.height(Dimens.space24))
        AuthTextLink(
            text = "Back to log in",
            onClick = onBackToLogIn,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun ForgotPasswordScreenPreview() {
    FleetlineTheme {
        ForgotPasswordScreen()
    }
}