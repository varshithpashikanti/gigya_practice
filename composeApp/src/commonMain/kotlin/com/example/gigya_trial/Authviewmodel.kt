package com.example.gigya_trial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val useCase: AuthUseCase
) : ViewModel() {


    private val _uiState = MutableStateFlow<AuthUiState?>(null)
    val uiState: StateFlow<AuthUiState?> = _uiState

    fun loginWithCredentials(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            when (val result = useCase.loginWithCredentials(email, password)) {

                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(
                        uid = result.uid,
                        email = result.email
                    )
                }

                is AuthResult.Failure -> {
                    _uiState.value = AuthUiState.Error(result.errorMessage)
                }

                is AuthResult.Cancelled -> {
                    _uiState.value = null
                }

                else -> {}
            }
        }
    }

    fun registerWithCredentials(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            when (val result = useCase.registerWithCredentials(email, password)) {

                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(
                        uid = result.uid,
                        email = result.email
                    )
                }

                is AuthResult.Failure -> {
                    _uiState.value = AuthUiState.Error(result.errorMessage)
                }

                is AuthResult.Cancelled -> {
                    _uiState.value = null
                }

                else -> {}
            }
        }
    }

    fun loginWithGoogle() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            when (val result = useCase.loginWithGoogle()) {

                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(
                        uid = result.uid,
                        email = result.email
                    )
                }

                is AuthResult.Failure -> {
                    _uiState.value = AuthUiState.Error(result.errorMessage)
                }

                is AuthResult.Cancelled -> {
                    _uiState.value = null // do nothing
                }

                else -> {}
            }
        }
    }

    fun loginWithScreenSet() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            when (val result = useCase.loginWithScreenSet()) {

                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(
                        uid = result.uid,
                        email = result.email
                    )
                }

                is AuthResult.Failure -> {
                    _uiState.value = AuthUiState.Error(result.errorMessage)
                }

                is AuthResult.Cancelled -> {
                    _uiState.value = null
                }

                else -> {}
            }
        }
    }

    fun sendOtp(phoneNumber: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            when (val result = useCase.sendOtp(phoneNumber)) {
                is AuthResult.OtpPending -> {
                    // ✅ Show OTP input field
                    _uiState.value = AuthUiState.OtpPending(phoneNumber)
                }

                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(
                        uid = result.uid,
                        email = result.email
                    )
                }

                is AuthResult.Failure -> {
                    _uiState.value = AuthUiState.Error(result.errorMessage)
                }

                else -> Unit
            }
        }
    }

    fun verifyOtp(code: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            when (val result = useCase.verifyOtp(code)) {
                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(
                        uid = result.uid,
                        email = result.email
                    )
                }

                is AuthResult.Failure -> {
                    _uiState.value = AuthUiState.Error(result.errorMessage)
                }

                else -> Unit
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            useCase.logout()
            _uiState.value = null
        }
    }
}

