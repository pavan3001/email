package com.emailsecure.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emailsecure.auth.data.OtpManager
import com.emailsecure.auth.data.OtpValidationResult
import com.emailsecure.auth.logging.AnalyticsLogger
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.atomic.AtomicLong

enum class AuthScreen {
    LOGIN, OTP, SESSION
}

data class AuthUiState(
    val screen: AuthScreen = AuthScreen.LOGIN,
    val email: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val sessionStartTime: Long? = null,
    val otpExpiryTime: Long = 0,
    val remainingAttempts: Int = 3,
    val generatedOtp: String? = null, // For demo purposes - shows the OTP
)

/**
 * AuthViewModel - Manages authentication state using Kotlin Coroutines and ViewModel
 * Replaces the React useAuth hook
 */
class AuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private val otpTimerLastUpdate = AtomicLong(System.currentTimeMillis())

    init {
        Timber.d("AuthViewModel initialized")
    }

    /**
     * Send OTP to the given email
     */
    fun sendOtp(email: String) {
        Timber.d("sendOtp called for: $email")

        if (email.isBlank() || !isValidEmail(email)) {
            _uiState.value = _uiState.value.copy(error = "Invalid email address")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                // Simulate network delay
                delay(1000)

                // Generate OTP
                val otpData = OtpManager.generateOtp(email)

                // Log event
                AnalyticsLogger.logOtpGenerated(email)

                _uiState.value = AuthUiState(
                    screen = AuthScreen.OTP,
                    email = email,
                    isLoading = false,
                    error = null,
                    otpExpiryTime = OtpManager.getRemainingTime(email),
                    remainingAttempts = OtpManager.getRemainingAttempts(email),
                    generatedOtp = otpData.code, // Demo: show generated OTP
                )

                // Start timer for OTP expiry
                startOtpTimer(email)

                Timber.d("OTP sent successfully to: $email")
            } catch (e: Exception) {
                Timber.e(e, "Error sending OTP")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to send OTP. Please try again.",
                )
            }
        }
    }

    /**
     * Verify OTP code
     */
    fun verifyOtp(code: String) {
        val currentState = _uiState.value
        val email = currentState.email

        if (email.isBlank()) {
            Timber.e("verifyOtp: email is empty")
            return
        }

        if (code.length != 6) {
            Timber.w("verifyOtp: code length is not 6")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true)

        viewModelScope.launch {
            try {
                // Simulate network delay
                delay(300)

                val result = OtpManager.validateOtp(email, code)

                when (result) {
                    is OtpValidationResult.Success -> {
                        AnalyticsLogger.logOtpValidationSuccess(email)

                        _uiState.value = AuthUiState(
                            screen = AuthScreen.SESSION,
                            email = email,
                            isLoading = false,
                            sessionStartTime = System.currentTimeMillis(),
                        )

                        stopOtpTimer()
                        Timber.d("OTP verification successful")
                    }

                    is OtpValidationResult.Error -> {
                        val errorMessages = mapOf(
                            "expired" to "OTP has expired. Please request a new one.",
                            "invalid" to "Invalid OTP. Please try again.",
                            "max_attempts" to "Maximum attempts exceeded. Please request a new OTP.",
                            "not_found" to "No OTP found. Please request a new one.",
                        )

                        val errorMessage = errorMessages[result.error] ?: "OTP validation failed"

                        AnalyticsLogger.logOtpValidationFailure(
                            email,
                            result.error,
                            3 - result.remainingAttempts
                        )

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = errorMessage,
                            remainingAttempts = result.remainingAttempts,
                        )

                        Timber.w("OTP verification failed: ${result.error}")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error verifying OTP")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "An error occurred. Please try again.",
                )
            }
        }
    }

    /**
     * Resend OTP
     */
    fun resendOtp() {
        val currentEmail = _uiState.value.email
        if (currentEmail.isNotBlank()) {
            OtpManager.clearOtp(currentEmail)
            sendOtp(currentEmail)
        }
    }

    /**
     * Logout and return to login screen
     */
    fun logout() {
        val email = _uiState.value.email
        AnalyticsLogger.logLogout(email)
        stopOtpTimer()
        OtpManager.clearOtp(email)
        _uiState.value = AuthUiState()
        Timber.d("User logged out")
    }

    /**
     * Go back to login screen
     */
    fun goBackToLogin() {
        val email = _uiState.value.email
        OtpManager.clearOtp(email)
        _uiState.value = AuthUiState()
        stopOtpTimer()
        Timber.d("Back to login screen")
    }

    /**
     * Start OTP expiry timer using Kotlin Coroutines
     */
    private fun startOtpTimer(email: String) {
        stopOtpTimer()

        timerJob = viewModelScope.launch {
            otpTimerLastUpdate.set(System.currentTimeMillis())

            while (true) {
                delay(100) // Update every 100ms for smooth countdown

                val remainingTime = OtpManager.getRemainingTime(email)

                _uiState.value = _uiState.value.copy(
                    otpExpiryTime = remainingTime,
                    remainingAttempts = OtpManager.getRemainingAttempts(email),
                )

                if (remainingTime <= 0) {
                    _uiState.value = _uiState.value.copy(
                        error = "OTP has expired",
                        otpExpiryTime = 0,
                    )
                    break
                }
            }
        }

        Timber.d("OTP timer started for email: $email")
    }

    /**
     * Stop OTP expiry timer
     */
    private fun stopOtpTimer() {
        timerJob?.cancel()
        timerJob = null
        Timber.d("OTP timer stopped")
    }

    /**
     * Validate email format
     */
    private fun isValidEmail(email: String): Boolean {
        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$")
        return emailRegex.matches(email)
    }

    override fun onCleared() {
        super.onCleared()
        stopOtpTimer()
        Timber.d("AuthViewModel cleared")
    }
}
