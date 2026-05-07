package com.example.gigya_trial

import com.gigya.android.sdk.Gigya
import com.gigya.android.sdk.GigyaLoginCallback
import com.gigya.android.sdk.network.GigyaError
import com.gigya.android.sdk.ui.plugin.GigyaPluginEvent
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import com.gigya.android.sdk.GigyaPluginCallback
import com.gigya.android.sdk.api.GigyaApiResponse
import com.gigya.android.sdk.auth.GigyaAuth
import com.gigya.android.sdk.auth.GigyaOTPCallback
import com.gigya.android.sdk.auth.resolvers.IGigyaOtpResult
import kotlinx.coroutines.CompletableDeferred

actual class AuthManager {
    val gigya = Gigya.getInstance(MyAccount::class.java)
    
    // Store resolver and a deferred result for OTP flow
    private var otpResolver: IGigyaOtpResult? = null
    private var otpDeferred: CompletableDeferred<AuthResult>? = null

    actual suspend fun loginWithCredentials(
        email: String,
        password: String
    ): AuthResult {
        return suspendCancellableCoroutine { continuation ->
            gigya.login(
                email,
                password,
                object : GigyaLoginCallback<MyAccount>() {
                    override fun onSuccess(account: MyAccount) {
                        android.util.Log.d("GIGYA", "credentials login success")
                        android.util.Log.d("GIGYA", "${account.uid}")
                        android.util.Log.d("GIGYA", "${account.profile?.email}")
                        android.util.Log.d("GIGYA", "${account.sessionInfo?.sessionToken}")
                        continuation.resume(
                            AuthResult.Success(
                                uid = account.uid ?: "",
                                sessionToken = account.sessionInfo?.sessionToken ?: "",
                                email = account.profile?.email
                            )
                        )
                    }
                    override fun onError(error: GigyaError) {
                        android.util.Log.e("GIGYA", "credentials login error: ${error.errorCode}")
                        continuation.resume(
                            AuthResult.Failure(
                                errorCode = error.errorCode,
                                errorMessage = error.localizedMessage ?: "Login failed"
                            )
                        )
                    }
                }
            )
        }
    }

    actual suspend fun registerWithCredentials(
        email: String,
        password: String
    ): AuthResult {
        return suspendCancellableCoroutine { continuation ->
            gigya.register(
                email,
                password,
                HashMap(),
                object : GigyaLoginCallback<MyAccount>() {

                    override fun onSuccess(account: MyAccount) {
                        android.util.Log.d("GIGYA", "register success: ${account.uid}")
                        continuation.resume(
                            AuthResult.Success(
                                uid = account.uid ?: "",
                                sessionToken = account.sessionInfo?.sessionToken ?: "",
                                email = account.profile?.email
                            )
                        )
                    }

                    override fun onError(error: GigyaError) {

                        android.util.Log.e("GIGYA", "register error: ${error.errorCode} ${error.localizedMessage}")
                        continuation.resume(
                            AuthResult.Failure(
                                errorCode = error.errorCode,
                                errorMessage = error.localizedMessage ?: "Registration failed"
                            )
                        )
                    }
                }
            )
        }
    }

    actual suspend fun loginWithGoogle(provider: String): AuthResult {
        return suspendCancellableCoroutine { continuation ->

          gigya.socialLoginWith(
                listOf(provider),
                HashMap(),
                object : GigyaLoginCallback<MyAccount>() {

                    override fun onSuccess(account: MyAccount) {
                        android.util.Log.d("GIGYA", "success: ${account.uid}")
                        continuation.resume(
                            AuthResult.Success(
                                uid = account.uid ?: "",
                                sessionToken = account.sessionInfo?.sessionToken ?: "",
                                email = account.profile?.email
                            )
                        )
                    }

                    override fun onError(error: GigyaError) {
                        android.util.Log.e("GIGYA", "error: ${error.errorCode} ${error.localizedMessage}")
                        continuation.resume(
                            AuthResult.Failure(
                                errorCode = error.errorCode,
                                errorMessage = error.localizedMessage ?: "Social login failed"
                            )
                        )
                    }

                    override fun onOperationCanceled() {
                        android.util.Log.d("GIGYA", "cancelled")
                        continuation.resume(AuthResult.Cancelled)
                    }
                }
            )

            continuation.invokeOnCancellation {}
        }
    }

    actual suspend fun loginWithScreenSet(): AuthResult {
        return suspendCancellableCoroutine { continuation ->
            var isResumed = false

            gigya.showScreenSet(
                "Default-RegistrationLogin",
                true,
                mutableMapOf(),
                object : GigyaPluginCallback<MyAccount>() {

                    override fun onLogin(account: MyAccount) {
                        android.util.Log.d("GIGYA", "USER ID: ${account.uid}")
                        android.util.Log.d("GIGYA", "SESSION TOKEN: ${account.sessionInfo?.sessionToken}")
                        android.util.Log.d("GIGYA", "EMAIL: ${account.profile?.email}")
                        if (isResumed) return
                        isResumed = true
                        continuation.resume(

                            AuthResult.Success(
                                uid = account.uid ?: "",
                                sessionToken = account.sessionInfo?.sessionToken ?: "",
                                email = account.profile?.email
                            )

                        )
                    }

                    override fun onError(event: GigyaPluginEvent?) {
                        event?.let {
                            val gigyaError = GigyaError.errorFrom(it.eventMap)

                            if (gigyaError.errorCode == 403042) {
                                return
                            }

                            if (isResumed) return
                            isResumed = true
                            continuation.resume(
                                AuthResult.Failure(
                                    errorCode = gigyaError.errorCode,
                                    errorMessage = gigyaError.localizedMessage ?: "Screen set error"
                                )
                            )
                        }
                    }

                    override fun onHide(event: GigyaPluginEvent, reason: String?) {
                        if (!isResumed && gigya.isLoggedIn) {
                            isResumed = true
                            continuation.resume(
                                AuthResult.Success(
                                    uid = "",
                                    sessionToken = "",
                                    email = null
                                )
                            )
                        }
                    }

                    override fun onCanceled() {
                        if (gigya.isLoggedIn) {
                            if (isResumed) return
                            isResumed = true
                            continuation.resume(
                                AuthResult.Success(
                                    uid = "",
                                    sessionToken = "",
                                    email = null
                                )
                            )
                            return
                        }
                        if (isResumed) return
                        isResumed = true
                        continuation.resume(AuthResult.Cancelled)
                    }
                }
            )
        }
    }

    actual suspend fun logout(): AuthResult {
        return suspendCancellableCoroutine { continuation ->
            gigya.logout()
            continuation.resume(
                AuthResult.Success(uid = "", sessionToken = "", email = null)
            )
        }
    }

    actual fun isLoggedIn(): Boolean {
        return gigya.isLoggedIn
    }

    actual suspend fun sendOtp(phoneNumber: String): AuthResult {
        return suspendCancellableCoroutine { continuation ->
            android.util.Log.d("GIGYA", "🚀 sendOtp: $phoneNumber")
            otpDeferred = CompletableDeferred()



            GigyaAuth.getInstance().otp.phoneLogin(
                phoneNumber,
                object : GigyaOTPCallback<MyAccount>() {

                    override fun onSuccess(account: MyAccount?) {
                        android.util.Log.d("GIGYA", "✅ otp onSuccess")
                        val result = if (account != null) {
                            AuthResult.Success(
                                uid = account.uid ?: "",
                                sessionToken = account.sessionInfo?.sessionToken ?: "",
                                email = account.profile?.email
                            )
                        } else {
                            AuthResult.Failure(-1, "OTP login successful but account is null")
                        }
                        
                        if (continuation.isActive) {
                            continuation.resume(result)
                        } else {
                            otpDeferred?.complete(result)
                        }
                    }

                    override fun onError(error: GigyaError?) {
                        android.util.Log.e("GIGYA", "❌ otp error: ${error?.errorCode} ${error?.localizedMessage}")
                        val result = AuthResult.Failure(
                            errorCode = error?.errorCode ?: -1,
                            errorMessage = error?.localizedMessage ?: "OTP failed"
                        )
                        
                        if (continuation.isActive) {
                            continuation.resume(result)
                        } else {
                            otpDeferred?.complete(result)
                        }
                    }

                    override fun onPendingOTPVerification(
                        response: GigyaApiResponse,
                        resolver: IGigyaOtpResult
                    ) {
                        android.util.Log.d("GIGYA", "📱 OTP sent — pending verification")
                        otpResolver = resolver
                        if (continuation.isActive) {
                            continuation.resume(AuthResult.OtpPending)
                        }
                    }
                }
            )
        }
    }

    actual suspend fun verifyOtp(code: String): AuthResult {
        android.util.Log.d("GIGYA", "🔑 verifyOtp: $code")

        val resolver = otpResolver
        if (resolver == null) {
            return AuthResult.Failure(
                errorCode = -1,
                errorMessage = "No OTP session. Please request OTP first."
            )
        }

        // Trigger verification on the stored resolver.
        // This will call onSuccess or onError on the callback defined in sendOtp.
        resolver.verify(code)
        
        // Wait for the result from the original callback via Deferred
        val result = otpDeferred?.await() ?: AuthResult.Failure(-1, "Verification result missing")
        
        // Clear state for next run
        otpResolver = null
        otpDeferred = null
        
        return result
    }
}
