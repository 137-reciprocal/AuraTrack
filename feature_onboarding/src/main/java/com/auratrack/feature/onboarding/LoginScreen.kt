package com.auratrack.feature.onboarding

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

/**
 * Login screen using Credential Manager (Section 7.3.1).
 * Supports Passkeys, Saved Passwords, and Sign in with Google.
 */
@Composable
fun LoginScreen(
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun handleSignIn() {
        if (activity == null) {
            errorMessage = "Unable to access activity context"
            return
        }

        scope.launch {
            isLoading = true
            errorMessage = null

            try {
                val credentialManager = CredentialManager.create(activity)

                // Configure Google Sign-In option
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId("YOUR_WEB_CLIENT_ID.apps.googleusercontent.com") // TODO: Replace with actual Web Client ID from Google Cloud Console
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result: GetCredentialResponse = credentialManager.getCredential(
                    request = request,
                    context = activity
                )

                // Handle the credential result
                when (val credential = result.credential) {
                    is GoogleIdTokenCredential -> {
                        // Successfully signed in with Google
                        val idToken = credential.idToken
                        // TODO: Send idToken to your backend for verification
                        // For now, just complete the login flow
                        onSignInClick()
                    }
                    else -> {
                        // Handle other credential types (passkeys, passwords)
                        // For this app, we'll accept any successful credential
                        onSignInClick()
                    }
                }
            } catch (e: GetCredentialException) {
                // User cancelled or error occurred
                errorMessage = when {
                    e.message?.contains("canceled", ignoreCase = true) == true -> {
                        null // Don't show error for user cancellation
                    }
                    else -> {
                        "Sign-in failed. Please try again."
                    }
                }
            } catch (e: Exception) {
                errorMessage = "An unexpected error occurred"
            } finally {
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to AuraTrack",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Sign in to securely track your patterns.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { handleSignIn() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(if (isLoading) "Signing In..." else "Sign In / Register")
        }

        errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Note about development mode
        Text(
            text = "Note: For testing, you can skip sign-in and proceed with the app. In production, this would require Google Sign-In configuration.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onSignInClick) {
            Text("Skip for now (Development)")
        }
    }
}
