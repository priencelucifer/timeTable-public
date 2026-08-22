@file:Suppress("DEPRECATION")

package top.rickykashyap.hourspeed.auth

import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.CommonStatusCodes
import org.junit.Assert.assertEquals
import org.junit.Test

class GoogleAuthManagerTest {
    @Test
    fun `maps cancellation without hiding it as a generic error`() {
        assertEquals(
            "Google sign-in was cancelled.",
            googleSignInUserMessage(GoogleSignInStatusCodes.SIGN_IN_CANCELLED),
        )
    }

    @Test
    fun `maps configuration and network failures to actionable messages`() {
        assertEquals(
            "Google sign-in configuration could not be verified (code 10).",
            googleSignInUserMessage(CommonStatusCodes.DEVELOPER_ERROR),
        )
        assertEquals(
            "Google sign-in could not reach Google. Check your internet connection and try again.",
            googleSignInUserMessage(CommonStatusCodes.NETWORK_ERROR),
        )
    }

    @Test
    fun `keeps unknown Google status code available for support`() {
        assertEquals(
            "Google sign-in failed (Google code 999). Please try again.",
            googleSignInUserMessage(999),
        )
    }
}
