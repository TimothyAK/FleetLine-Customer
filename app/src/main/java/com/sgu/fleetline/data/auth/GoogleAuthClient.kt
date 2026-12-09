package com.sgu.fleetline.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.sgu.fleetline.BuildConfig

/**
 * Requests a Google ID token with Credential Manager.
 *
 * The token audience is the Web OAuth client ID from `local.properties`
 * (`GOOGLE_WEB_CLIENT_ID`), which must match `GOOGLE_CLIENT_ID` on the API.
 * The API verifies this token at `POST /auth/google`.
 */
object GoogleAuthClient {

    suspend fun requestIdToken(context: Context): Result<String> {
        val serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (serverClientId.isBlank() || serverClientId.startsWith("REPLACE_")) {
            return Result.failure(
                IllegalStateException(
                    "Google sign-in is not configured. Set GOOGLE_WEB_CLIENT_ID in local.properties.",
                ),
            )
        }

        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credential = credentialManager.getCredential(context, request).credential

            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(googleCredential.idToken)
            } else {
                Result.failure(IllegalStateException("Google returned an unexpected credential."))
            }
        } catch (throwable: GetCredentialCancellationException) {
            Result.failure(throwable)
        } catch (throwable: GetCredentialException) {
            Result.failure(throwable)
        } catch (throwable: GoogleIdTokenParsingException) {
            Result.failure(throwable)
        } catch (throwable: Throwable) {
            Result.failure(throwable)
        }
    }
}
