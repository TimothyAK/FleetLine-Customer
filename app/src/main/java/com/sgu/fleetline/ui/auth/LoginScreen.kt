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
import androidx.compose.ui.unit.dp
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Login (mockup 01) and its failed-attempt variant (mockup 28).
 *
 * The screen is the start destination of the app. The form is prefilled with
 * the sample customer so the flow can be exercised without a backend.
 */
@Composable
fun LoginScreen(
    onLogIn: (email: String, password: String) -> Unit = { _, _ -> },
    onForgotPassword: () -> Unit = {},
    onGoogleSignIn: () -> Unit = {},
    onCreateAccount: () -> Unit = {},
    initialEmail: String = "",
    initialPassword: String = "",
    showError: Boolean = false,
    isLoading: Boolean = false,
    isGoogleLoading: Boolean = false,
    errorMessage: String? = null,
) {
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf(initialPassword) }

    AuthScreen {
        Spacer(Modifier.height(40.dp))
        AuthBrandHeader()
        Spacer(Modifier.height(40.dp))
        Text(
            text = "Welcome back",
            style = FleetlineType.HeadingScreen,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = "Your next journey starts here.",
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimens.space24))
        AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(Dimens.space16))
        AuthTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            isPassword = true,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        )

        Spacer(Modifier.height(Dimens.space16))
        AuthTextLink(text = "Forgot password?", onClick = onForgotPassword)

        Spacer(Modifier.height(Dimens.space16))
        AuthPrimaryButton(
            text = if (isLoading) "Signing in..." else "Log in",
            onClick = { onLogIn(email.trim(), password) },
        )

        if (showError || errorMessage != null) {
            Spacer(Modifier.height(Dimens.space16))
            AuthErrorBanner(
                title = "Unable to sign in",
                message = errorMessage
                    ?: "Your email or password is incorrect. Check your details and try again.",
            )
        }

        Spacer(Modifier.height(Dimens.space16))
        Text(
            text = "or",
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.space12))
        AuthOutlinedButton(
            text = if (isGoogleLoading) "Connecting..." else "Continue with Google",
            enabled = !isGoogleLoading && !isLoading,
            onClick = onGoogleSignIn,
        )

        Spacer(Modifier.height(Dimens.space24))
        AuthTextLink(
            text = "New to Fleetline? Create account",
            onClick = onCreateAccount,
        )
    }
}

/** Login after a rejected sign-in attempt (mockup 28). */
@Composable
fun LoginErrorScreen(
    onLogIn: (email: String, password: String) -> Unit = { _, _ -> },
    onForgotPassword: () -> Unit = {},
    onGoogleSignIn: () -> Unit = {},
    onCreateAccount: () -> Unit = {},
    isGoogleLoading: Boolean = false,
    errorMessage: String? = null,
) {
    LoginScreen(
        onLogIn = onLogIn,
        onForgotPassword = onForgotPassword,
        onGoogleSignIn = onGoogleSignIn,
        onCreateAccount = onCreateAccount,
        showError = true,
        isGoogleLoading = isGoogleLoading,
        errorMessage = errorMessage,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun LoginScreenPreview() {
    FleetlineTheme {
        LoginScreen()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun LoginErrorScreenPreview() {
    FleetlineTheme {
        LoginErrorScreen()
    }
}
