package top.rickykashyap.timetable.auth

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import top.rickykashyap.timetable.BuildConfig

class GoogleAuthManager(activity: Activity) {
    private val credentialManager = CredentialManager.create(activity)
    private val context = activity

    suspend fun signIn(): String {
        check(BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()) {
            "Set TIMETABLE_GOOGLE_WEB_CLIENT_ID in your Gradle properties before using Google sign-in."
        }
        val googleOption = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()
        val credential = credentialManager.getCredential(context, request).credential
        require(
            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
        ) { "Google did not return a valid identity credential." }
        return GoogleIdTokenCredential.createFrom(credential.data).idToken
    }

    suspend fun clear() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }
}
