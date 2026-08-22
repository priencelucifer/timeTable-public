@file:Suppress("DEPRECATION")

package top.rickykashyap.hourspeed.auth

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import top.rickykashyap.hourspeed.BuildConfig

class GoogleSignInException(
    val userMessage: String,
    cause: Throwable? = null,
) : Exception(userMessage, cause)

// This app intentionally uses the Play services account activity here. On affected phones,
// Credential Manager ended the explicit button flow with a technical cancellation before
// showing a usable account picker. The resulting ID token is still verified by our backend.
class GoogleAuthManager(activity: ComponentActivity) {
    private val signInClient: GoogleSignInClient = GoogleSignIn.getClient(
        activity,
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .build(),
    )
    private var pendingSignIn: CancellableContinuation<String>? = null

    private val signInLauncher = activity.registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val continuation = pendingSignIn ?: return@registerForActivityResult
        pendingSignIn = null
        if (!continuation.isActive) return@registerForActivityResult

        try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                .getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken.isNullOrBlank()) {
                throw GoogleSignInException(
                    "Google did not return a sign-in token. Please choose the account again.",
                )
            }
            continuation.resumeWith(Result.success(idToken))
        } catch (error: GoogleSignInException) {
            continuation.resumeWith(Result.failure(error))
        } catch (error: ApiException) {
            Log.e(TAG, "Google account activity failed (${error.statusCode})", error)
            continuation.resumeWith(
                Result.failure(
                    GoogleSignInException(
                        googleSignInUserMessage(error.statusCode),
                        error,
                    ),
                ),
            )
        } catch (error: Exception) {
            Log.e(TAG, "Google account activity returned an invalid result", error)
            continuation.resumeWith(
                Result.failure(
                    GoogleSignInException(
                        "Google returned an invalid sign-in response. Please try again.",
                        error,
                    ),
                ),
            )
        }
    }

    suspend fun signIn(): String = suspendCancellableCoroutine { continuation ->
        if (pendingSignIn?.isActive == true) {
            continuation.resumeWith(
                Result.failure(GoogleSignInException("Google sign-in is already open.")),
            )
            return@suspendCancellableCoroutine
        }

        pendingSignIn = continuation
        continuation.invokeOnCancellation {
            if (pendingSignIn === continuation) pendingSignIn = null
        }

        try {
            signInLauncher.launch(signInClient.signInIntent)
        } catch (error: Exception) {
            pendingSignIn = null
            continuation.resumeWith(
                Result.failure(
                    GoogleSignInException(
                        "Google sign-in could not open. Update Google Play services and try again.",
                        error,
                    ),
                ),
            )
        }
    }

    suspend fun clear() = suspendCancellableCoroutine { continuation ->
        signInClient.signOut().addOnCompleteListener {
            if (continuation.isActive) continuation.resumeWith(Result.success(Unit))
        }
    }

    private companion object {
        const val TAG = "HourSpeedGoogleAuth"
    }
}

internal fun googleSignInUserMessage(statusCode: Int): String = when (statusCode) {
    GoogleSignInStatusCodes.SIGN_IN_CANCELLED -> "Google sign-in was cancelled."
    GoogleSignInStatusCodes.SIGN_IN_CURRENTLY_IN_PROGRESS ->
        "Google sign-in is already open. Complete or close the account window and try again."
    CommonStatusCodes.NETWORK_ERROR ->
        "Google sign-in could not reach Google. Check your internet connection and try again."
    CommonStatusCodes.DEVELOPER_ERROR ->
        "Google sign-in configuration could not be verified (code 10)."
    else -> "Google sign-in failed (Google code $statusCode). Please try again."
}
