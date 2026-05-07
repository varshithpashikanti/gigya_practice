package com.example.gigya_trial

class AuthRepository(
    private val authManager: AuthManager
) {


    suspend fun loginWithCredentials(
        email: String,
        password: String
    ): AuthResult {
        return authManager.loginWithCredentials(email, password)
    }

    suspend fun registerWithCredentials(
        email: String,
        password: String
    ): AuthResult {
        return authManager.registerWithCredentials(email, password)
    }

    suspend fun loginWithGoogle(): AuthResult {
        return authManager.loginWithGoogle(provider = "google")
    }

    suspend fun loginWithScreenSet(): AuthResult {
        return authManager.loginWithScreenSet()
    }

    suspend fun logout(): AuthResult {
        return authManager.logout()
    }

    suspend fun sendOtp(phoneNumber: String): AuthResult {
        return authManager.sendOtp(phoneNumber)
    }

    suspend fun verifyOtp(code: String): AuthResult {
        return authManager.verifyOtp(code)
    }

    fun isLoggedIn(): Boolean {
        return authManager.isLoggedIn()
    }

}
