package com.example.gigya_trial

sealed class AuthUiState {

    object Loading : AuthUiState()

    data class Success(
        val uid: String,
        val email: String? = null
    ) : AuthUiState()

    data class Error(
        val message: String
    ) : AuthUiState()

    data class OtpPending(
        val phoneNumber: String
    ) : AuthUiState()
}