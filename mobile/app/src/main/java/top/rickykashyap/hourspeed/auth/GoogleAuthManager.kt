package top.rickykashyap.hourspeed.auth

import android.app.Activity
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import top.rickykashyap.hourspeed.BuildConfig

class GoogleSignInException(
    val userMessage: String,
    cause: Throwable? = null,
) : Exception(userMessage, cause)

class GoogleAuthManager(activity: Activity) {
    private val credentialManager = CredentialManager.create(activity)
    private val context = activity

    suspend fun signIn(): String {
        val response = try {
            requestGoogleButtonCredential()
        } catch (error: GetCredentialCancellationException) {
            throw GoogleSignInException("Google sign-in was cancelled.", error)
        } catch (error: GetCredentialException) {
            // The explicit Sign in with Google option is not available on every Google Play
            // services / Android combination. Those devices can report NoCredential,
            // Unknown, Unsupported, Interrupted, or a provider-specific exception for the
            // same recoverable condition, so retry with the standard account picker.
            Log.w(TAG, "Google button credential failed; retrying with account picker", error)
            requestAnyGoogleAccountCredential()
        }
        return parseIdToken(response)
    }

    private suspend fun requestGoogleButtonCredential(): GetCredentialResponse {
        val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID).build()
        return credentialManager.getCredential(
            context,
            GetCredentialRequest.Builder().addCredentialOption(option).build(),
        )
    }

    private suspend fun requestAnyGoogleAccountCredential(): GetCredentialResponse {
        val option = GetGoogleIdOption.Builder()
            .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .build()
        return try {
            credentialManager.getCredential(
                context,
                GetCredentialRequest.Builder().addCredentialOption(option).build(),
            )
        } catch (error: GetCredentialCancellationException) {
            throw GoogleSignInException("Google sign-in was cancelled.", error)
        } catch (error: NoCredentialException) {
            throw GoogleSignInException(
                "No Google account is available. Add an account to this device and try again.",
                error,
            )
        } catch (error: GetCredentialProviderConfigurationException) {
            throw GoogleSignInException(
                "Google sign-in is unavailable on this device. Update Google Play services and try again.",
                error,
            )
        } catch (error: GetCredentialException) {
            Log.e(TAG, "Google account picker failed (${error.type})", error)
            throw GoogleSignInException(
                "Google could not complete sign-in (${errorCode(error)}). Check your internet connection and Google Play services, then try again.",
                error,
            )
        }
    }

    private fun parseIdToken(response: GetCredentialResponse): String {
        val credential = response.credential
        if (
            credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw GoogleSignInException("Google returned an unsupported sign-in response. Please try again.")
        }
        return try {
            GoogleIdTokenCredential.createFrom(credential.data).idToken
        } catch (error: Exception) {
            throw GoogleSignInException("Google returned an invalid sign-in response. Please try again.", error)
        }
    }

    suspend fun clear() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }

    private fun errorCode(error: GetCredentialException): String = when (error) {
        is GetCredentialProviderConfigurationException -> "provider"
        is NoCredentialException -> "no-account"
        else -> error.type.substringAfterLast('.').take(32).ifBlank { "unknown" }
    }

    private companion object {
        const val TAG = "HourSpeedGoogleAuth"
    }
}
