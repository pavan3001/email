package com.emailsecure.auth.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emailsecure.auth.viewmodel.AuthScreen
import com.emailsecure.auth.viewmodel.AuthViewModel

/**
 * Main authentication app composable that handles screen navigation
 */
@Composable
fun AuthApp(viewModel: AuthViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState.screen) {
        AuthScreen.LOGIN -> {
            LoginScreen(
                onSendOtp = { email -> viewModel.sendOtp(email) },
                isLoading = uiState.isLoading,
            )
        }

        AuthScreen.OTP -> {
            OtpScreen(
                email = uiState.email,
                isLoading = uiState.isLoading,
                error = uiState.error,
                otpExpiryTime = uiState.otpExpiryTime,
                remainingAttempts = uiState.remainingAttempts,
                generatedOtp = uiState.generatedOtp,
                onVerify = { code -> viewModel.verifyOtp(code) },
                onResend = { viewModel.resendOtp() },
                onBack = { viewModel.goBackToLogin() },
            )
        }

        AuthScreen.SESSION -> {
            SessionScreen(
                email = uiState.email,
                sessionStartTime = uiState.sessionStartTime ?: System.currentTimeMillis(),
                onLogout = { viewModel.logout() },
            )
        }
    }
}
