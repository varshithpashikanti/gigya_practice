package com.example.gigya_trial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun NavManager(viewModel: AuthViewModel) {

    val uiState by viewModel.uiState.collectAsState()


    when (uiState) {

        is AuthUiState.Success -> {
            val data = uiState as AuthUiState.Success
            WelcomeScreen(
                email = data.email,
                onLogout = { viewModel.logout() }
            )
        }

        else -> {
            HomeScreen(viewModel)
        }
    }
}

@Composable
fun WelcomeScreen(
    email: String?,
    onLogout: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth() , horizontalAlignment = Alignment.CenterHorizontally , verticalArrangement = Arrangement.Center) {

        Text("Welcome ${email ?: "User"}")

        Button(onClick = onLogout) {
            Text("Logout")
        }
    }
}

