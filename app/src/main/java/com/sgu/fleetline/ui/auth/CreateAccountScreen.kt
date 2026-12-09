package com.sgu.fleetline.ui.auth

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/** Create account (mockup 02). */
@Composable
fun CreateAccountScreen(
    onBack: () -> Unit = {},
    onCreateAccount: (firstName: String, lastName: String, email: String, phone: String, password: String) -> Unit =
        { _, _, _, _, _ -> },
    onLogIn: () -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    AuthScreen(title = "Create account", onBack = onBack) {
        Spacer(Modifier.height(Dimens.space24))
        Text(
            text = "Let’s get you started",
            style = FleetlineType.HeadingScreen,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Dimens.space8))
        Text(
            text = "Create an account to find and manage your rentals.",
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimens.space24))
        Row {
            AuthTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = "First name",
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(Dimens.space12))
            AuthTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = "Last name",
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(Dimens.space16))
        AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(Dimens.space16))
        AuthTextField(
            value = phone,
            onValueChange = { phone = it },
            label = "Phone number",
            keyboardType = KeyboardType.Phone,
        )
        Spacer(Modifier.height(Dimens.space16))
        AuthTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            isPassword = true,
            keyboardType = KeyboardType.Password,
        )
        Spacer(Modifier.height(Dimens.space16))
        AuthTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Confirm password",
            isPassword = true,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            isError = confirmPassword.isNotEmpty() && confirmPassword != password,
        )

        Spacer(Modifier.height(Dimens.space12))
        AuthHelperText("Use at least 8 characters for your password.")

        if (errorMessage != null) {
            Spacer(Modifier.height(Dimens.space12))
            AuthErrorBanner(
                title = "Unable to create account",
                message = errorMessage,
            )
        }

        Spacer(Modifier.height(Dimens.space24))
        AuthPrimaryButton(
            text = if (isLoading) "Creating account..." else "Create account",
            onClick = {
                if (password == confirmPassword) {
                    onCreateAccount(firstName, lastName, email, phone, password)
                }
            },
        )

        Spacer(Modifier.height(Dimens.space24))
        AuthTextLink(
            text = "Already registered? Log in",
            onClick = onLogIn,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB, widthDp = 392, heightDp = 849)
@Composable
private fun CreateAccountScreenPreview() {
    FleetlineTheme {
        CreateAccountScreen()
    }
}
