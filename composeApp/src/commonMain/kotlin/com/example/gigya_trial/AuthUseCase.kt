package com.example.gigya_trial

class AuthUseCase(
    private val repository: AuthRepository
) {

    suspend fun loginWithCredentials(email: String, password: String): AuthResult {
        return repository.loginWithCredentials(email, password)
    }

    suspend fun registerWithCredentials(email: String, password: String): AuthResult {
        return repository.registerWithCredentials(email, password)
    }

    suspend fun loginWithGoogle(): AuthResult {
        return repository.loginWithGoogle()
    }

    suspend fun loginWithScreenSet(): AuthResult {
        return repository.loginWithScreenSet()
    }

    suspend fun logout(): AuthResult {
        return repository.logout()
    }

    suspend fun sendOtp(phoneNumber: String): AuthResult {
        return repository.sendOtp(phoneNumber)
    }

    suspend fun verifyOtp(code: String): AuthResult {
        return repository.verifyOtp(code)
    }

    fun isLoggedIn(): Boolean {
        return repository.isLoggedIn()
    }
}



