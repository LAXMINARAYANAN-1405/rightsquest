package com.rightsquest.app.ui.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.rightsquest.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Triggers Google Sign-In using the modern Credential Manager API.
 * This launches the system account chooser, extracts the Google ID Token,
 * and calls the AuthViewModel to sign in with Firebase.
 */
fun triggerGoogleSignIn(
    context: Context,
    coroutineScope: CoroutineScope,
    viewModel: AuthViewModel
) {
    coroutineScope.launch {
        try {
            val credentialManager = CredentialManager.create(context)
            
            // Dynamically check if google-services plugin generated default_web_client_id.
            // If not, fallback to google_web_client_id from strings.xml.
            val defaultWebClientIdResId = context.resources.getIdentifier(
                "default_web_client_id", 
                "string", 
                context.packageName
            )
            
            val webClientId = if (defaultWebClientIdResId != 0) {
                context.getString(defaultWebClientIdResId)
            } else {
                context.getString(R.string.google_web_client_id)
            }
            
            if (webClientId.contains("placeholder") || webClientId.contains("xxxxxxxxxxxx")) {
                viewModel.setError("Google Web Client ID is not configured. Please paste your Web SDK Client ID into google_web_client_id inside strings.xml or download the latest google-services.json.")
                return@launch
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            viewModel.clearState()
            viewModel.setLoading(true)

            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = result.credential
            if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                viewModel.loginWithGoogle(idToken)
            } else {
                viewModel.setError("Unexpected credential type returned from Credential Manager.")
            }
        } catch (e: GetCredentialException) {
            viewModel.setError("Google Sign-In canceled or failed: ${e.message}")
        } catch (e: Exception) {
            viewModel.setError("Google Sign-In error: ${e.message}")
        }
    }
}
