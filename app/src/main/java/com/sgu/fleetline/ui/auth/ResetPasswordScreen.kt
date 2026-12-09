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

/** Reset password (mockup 05). Calls `POST /auth/reset-password`. */
@Composable
fun ResetPasswordScreen(
    onBack: () -> Unit = {},
    onUpdatePassword: () -> Unit = {},
    initialToken: String = "",
    initialEmail: String = "",
    viewModel: AuthViewModel = viewModel(),
) {
    var token by remember(initialToken) { mutableStateOf(initialToken) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    AuthScreen(title = "Reset password", onBack = onBack) {
        Spacer(Modifier.height(Dimens.space24))
        Text(
            text = "Choose a new password",
            style = FleetlineType.HeadingScreen,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = "Keep your account secure with a strong password.",
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimens.space24))
        AuthTextField(
            value = token,
            onValueChange = {
                token = it
                viewModel.clearError()
            },
            label = "Reset code",
            imeAction = ImeAction.Next,
        )
        Spacer(Modifier.height(Dimens.space4))
        AuthHelperText("Paste the code from the reset email link.")

        Spacer(Modifier.height(Dimens.space16))
        AuthTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = "New password",
            isPassword = true,
            keyboardType = KeyboardType.Password,
        )
        Spacer(Modifier.height(Dimens.space16))
        AuthTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Confirm new password",
            isPassword = true,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            isError = confirmPassword.isNotEmpty() && confirmPassword != newPassword,
        )

        Spacer(Modifier.height(Dimens.space12))
        AuthHelperText("At least 8 characters. Both passwords must match.")

        if (state.errorMessage != null) {
            Spacer(Modifier.height(Dimens.space16))
            AuthErrorBanner(
                title = "Unable to update password",
                message = state.errorMessage.orEmpty(),
            )
        }

        Spacer(Modifier.height(Dimens.space20))
        AuthPrimaryButton(
            text = if (state.isLoading) "Updating..." else "Update password",
            enabled = !state.isLoading,
            onClick = {
                viewModel.resetPassword(
                    token = token,
                    newPassword = newPassword,
                    confirmPassword = confirmPassword,
                    email = if (email.isNotEmpty()) email else null,
                    onSuccess = { onUpdatePassword() },
                )
            },
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun ResetPasswordScreenPreview() {
    FleetlineTheme {
        ResetPasswordScreen()
    }
}