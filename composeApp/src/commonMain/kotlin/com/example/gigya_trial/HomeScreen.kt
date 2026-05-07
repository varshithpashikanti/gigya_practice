package com.example.gigya_trial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun HomeScreen(
    viewModel: AuthViewModel
) {

    val uiState by viewModel.uiState.collectAsState()

    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    var registerEmail by remember { mutableStateOf("") }
    var registerPassword by remember { mutableStateOf("") }

    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Login")

        TextField(
            value = loginEmail,
            onValueChange = { loginEmail = it },
            modifier = Modifier.fillMaxWidth()
        )

        TextField(
            value = loginPassword,
            onValueChange = { loginPassword = it },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                viewModel.loginWithCredentials(loginEmail, loginPassword)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login with credentials")
        }

        Text("Register")

        TextField(
            value = registerEmail,
            onValueChange = { registerEmail = it },
            modifier = Modifier.fillMaxWidth()
        )

        TextField(
            value = registerPassword,
            onValueChange = { registerPassword = it },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                viewModel.registerWithCredentials(registerEmail, registerPassword)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Register")
        }

        Button(
            onClick = { viewModel.loginWithGoogle() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login with Google")
        }

        Button(
            onClick = { viewModel.loginWithScreenSet() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Screen Set Login")
        }


        Text("OTP Login")

        when (uiState) {

            is AuthUiState.OtpPending -> {
                val pending = uiState as AuthUiState.OtpPending
                Text("OTP sent to ${pending.phoneNumber}")
                Text("Enter OTP")
                TextField(
                    value = otpCode,
                    onValueChange = { otpCode = it },
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = { viewModel.verifyOtp(otpCode) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Verify OTP")
                }
            }

            else -> {
                Text("Enter phone number (+91xxxxxxxxxx")
                TextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = { viewModel.sendOtp(phoneNumber) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Send OTP")
                }
            }
        }



        when (uiState) {
            is AuthUiState.Loading -> Text("Loading...")
            is AuthUiState.Error -> Text((uiState as AuthUiState.Error).message)
            else -> {}
        }
    }
}