package com.example.gigya_trial

class AppModule {

    private val authManager = AuthManager()
    private val repository = AuthRepository(authManager)
    private val useCase = AuthUseCase(repository)

    fun provideAuthViewModel(): AuthViewModel {
        return AuthViewModel(useCase)
    }

}