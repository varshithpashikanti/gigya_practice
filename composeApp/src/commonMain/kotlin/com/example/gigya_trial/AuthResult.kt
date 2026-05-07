package com.example.gigya_trial


sealed class AuthResult {

    data class Success(
        val uid: String,
        val sessionToken: String,
        val email: String? = null
    ) : AuthResult()

    data class Failure(
        val errorCode: Int,
        val errorMessage: String
    ) : AuthResult()

    data object Cancelled : AuthResult()
    data object OtpPending : AuthResult()
}

