package com.example.gigya_trial

expect class AuthManager() {

    suspend fun loginWithCredentials(
        email: String,
        password: String
    ): AuthResult

    suspend fun registerWithCredentials(
        email: String,
        password: String
    ): AuthResult

    suspend fun loginWithGoogle(
        provider: String
    ): AuthResult

    suspend fun loginWithScreenSet(): AuthResult

    suspend fun logout(): AuthResult

    suspend fun sendOtp(phoneNumber: String): AuthResult

    suspend fun verifyOtp(code: String): AuthResult

    fun isLoggedIn(): Boolean
}