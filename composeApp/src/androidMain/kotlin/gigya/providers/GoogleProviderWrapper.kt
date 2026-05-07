package gigya.providers

import android.content.Context
import android.os.Bundle
import android.os.CancellationSignal
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialManagerCallback
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.gigya.android.sdk.providers.external.IProviderWrapper
import com.gigya.android.sdk.providers.external.IProviderWrapperCallback
import com.gigya.android.sdk.providers.external.ProviderWrapper
import com.gigya.android.sdk.ui.HostActivity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.example.gigya_trial.R

open class GoogleProviderWrapper(
    private val context: Context
) : IProviderWrapper, ProviderWrapper(context, R.string.google_client_id) {


    private val credentialManager: CredentialManager =
        CredentialManager.create(context)

    private val executor = ContextCompat.getMainExecutor(context)


    //entry point called by gigya
    override fun login(
        context: Context,
        params: MutableMap<String, Any>,
        callback: IProviderWrapperCallback
    ) {

        if (pId == null) {
            callback.onFailed("Missing server client id. Check strings.xml")
            return
        }

        tryWithGoogleIdOption(
            params = params,
            callback = callback,
            filterByAuthorizedAccounts = true
        )
    }

    private fun tryWithGoogleIdOption(
        params: MutableMap<String, Any>,
        callback: IProviderWrapperCallback,
        filterByAuthorizedAccounts: Boolean
    ) {

        HostActivity.present(
            context,
            object : HostActivity.HostActivityLifecycleCallbacks() {
                override fun onCreate(
                    activity: AppCompatActivity,
                    savedInstanceState: Bundle?
                ) {
                    val googleIdOption = GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(filterByAuthorizedAccounts)
                        .setAutoSelectEnabled(false)
                        .setServerClientId(pId)
                        .build()

                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()

                    signInWithCredentialManager(
                        activity = activity,
                        params = params,
                        request = request,
                        filterByAuthorizedAccounts = filterByAuthorizedAccounts,
                        callback = callback
                    )
                }
            }
        )
    }

    // ─────────────────────────────────────────
    // STEP 2 — Actual credential manager call
    // ─────────────────────────────────────────
    private fun signInWithCredentialManager(
        activity: AppCompatActivity,
        params: MutableMap<String, Any>,
        request: GetCredentialRequest,
        filterByAuthorizedAccounts: Boolean,
        callback: IProviderWrapperCallback
    ) {

        credentialManager.getCredentialAsync(
            activity,
            request,
            CancellationSignal(),
            executor,
            object : CredentialManagerCallback<GetCredentialResponse, GetCredentialException> {

                override fun onResult(result: GetCredentialResponse) {
                    handleSignInResult(result, params, callback)
                    activity.finish()
                }

                override fun onError(e: GetCredentialException) {
                    android.util.Log.e("GoogleProviderWrapper", "❌ error: ${e.message}")
                    when {
                        // No previously authorized accounts found
                        // Retry with filterByAuthorizedAccounts = false
                        e is NoCredentialException && filterByAuthorizedAccounts -> {
                            activity.finish()
                            tryWithGoogleIdOption(
                                params = params,
                                callback = callback,
                                filterByAuthorizedAccounts = false
                            )
                        }
                        // Still failing — try with GetSignInWithGoogleOption
                        // Shows full Google sign in button UI
                        else -> {
                            tryWithSignInWithGoogleOption(
                                activity = activity,
                                params = params,
                                callback = callback
                            )
                        }
                    }
                }
            }
        )
    }

    // ─────────────────────────────────────────
    // STEP 3 — Fallback: GetSignInWithGoogleOption
    // Shows full Google Sign In button UI
    // ─────────────────────────────────────────
    private fun tryWithSignInWithGoogleOption(
        activity: AppCompatActivity,
        params: MutableMap<String, Any>,
        callback: IProviderWrapperCallback
    ) {

        val option = GetSignInWithGoogleOption.Builder(pId).build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        credentialManager.getCredentialAsync(
            context,
            request,
            CancellationSignal(),
            executor,
            object : CredentialManagerCallback<GetCredentialResponse, GetCredentialException> {

                override fun onResult(result: GetCredentialResponse) {
                    handleSignInResult(result, params, callback)
                    activity.finish()
                }

                override fun onError(e: GetCredentialException) {
                    android.util.Log.e("GoogleProviderWrapper", "❌ fallback error: ${e.message}")
                    callback.onFailed(e.localizedMessage)
                    activity.finish()
                }
            }
        )
    }


    private fun handleSignInResult(
        result: GetCredentialResponse,
        params: MutableMap<String, Any>,
        callback: IProviderWrapperCallback
    ) {
        val credential = result.credential

        if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleIdTokenCredential =
                GoogleIdTokenCredential.createFrom(credential.data)

            android.util.Log.d("GoogleProviderWrapper", "Got ID token")
            android.util.Log.d("GoogleProviderWrapper", "Email: ${googleIdTokenCredential.id}")
            android.util.Log.d("GoogleProviderWrapper", "Name: ${googleIdTokenCredential.displayName}")
            android.util.Log.d("GoogleProviderWrapper", "Token length: ${googleIdTokenCredential.idToken.length}")
            android.util.Log.d("GoogleProviderWrapper", "Token prefix: ${googleIdTokenCredential.idToken.take(50)}")
            android.util.Log.d("GoogleProviderWrapper", "Params key: idToken")

            params["idToken"] = googleIdTokenCredential.idToken
            callback.onLogin(params)

        } else {
            android.util.Log.e("GoogleProviderWrapper", "Unexpected credential type")
            callback.onFailed("Unexpected credential type")
        }
    }


    override fun logout() {
        credentialManager.clearCredentialStateAsync(
            ClearCredentialStateRequest(),
            CancellationSignal(),
            executor,
            object : CredentialManagerCallback<Void?, ClearCredentialException> {
                override fun onResult(result: Void?) {
                    android.util.Log.d("GoogleProviderWrapper", "logout success")
                }
                override fun onError(e: ClearCredentialException) {
                    android.util.Log.e("GoogleProviderWrapper", "logout error: ${e.message}")
                }
            }
        )
    }
}