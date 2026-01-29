package com.emailsecure.auth.data

import timber.log.Timber
import java.util.concurrent.ConcurrentHashMap

/**
 * OTP Manager - handles OTP generation, validation, and expiry
 * Uses ConcurrentHashMap for thread-safe operations
 */

const val OTP_LENGTH = 6
const val OTP_EXPIRY_SECONDS = 60L
const val MAX_ATTEMPTS = 3

data class OtpData(
    val code: String,
    val expiresAt: Long,
    var attempts: Int = 0,
    val email: String,
)

sealed class OtpValidationResult {
    object Success : OtpValidationResult()
    data class Error(
        val error: String, // "expired", "invalid", "max_attempts", "not_found"
        val remainingAttempts: Int = 0,
    ) : OtpValidationResult()
}

object OtpManager {
    private val otpStore = ConcurrentHashMap<String, OtpData>()

    /**
     * Generate a new 6-digit OTP for the given email
     */
    fun generateOtp(email: String): OtpData {
        val code = (100000..999999).random().toString()
        val expiresAt = System.currentTimeMillis() + (OTP_EXPIRY_SECONDS * 1000)

        val otpData = OtpData(
            code = code,
            expiresAt = expiresAt,
            attempts = 0,
            email = email,
        )

        // Store OTP - invalidates any previous OTP for this email
        otpStore[email] = otpData

        Timber.d("OTP generated for email: $email, expires in $OTP_EXPIRY_SECONDS seconds")

        return otpData
    }

    /**
     * Get OTP data for an email
     */
    fun getOtpData(email: String): OtpData? {
        return otpStore[email]
    }

    /**
     * Validate OTP code for an email
     */
    fun validateOtp(email: String, inputCode: String): OtpValidationResult {
        val otpData = otpStore[email]

        if (otpData == null) {
            Timber.w("OTP validation failed: not found for $email")
            return OtpValidationResult.Error("not_found")
        }

        // Check if expired
        if (System.currentTimeMillis() > otpData.expiresAt) {
            Timber.w("OTP validation failed: expired for $email")
            otpStore.remove(email)
            return OtpValidationResult.Error("expired")
        }

        // Check if max attempts exceeded
        if (otpData.attempts >= MAX_ATTEMPTS) {
            Timber.w("OTP validation failed: max attempts exceeded for $email")
            otpStore.remove(email)
            return OtpValidationResult.Error("max_attempts", remainingAttempts = 0)
        }

        // Increment attempt count
        otpData.attempts += 1
        otpStore[email] = otpData

        // Validate code
        if (otpData.code != inputCode) {
            val remainingAttempts = MAX_ATTEMPTS - otpData.attempts
            Timber.w("OTP validation failed: invalid code for $email (attempts: ${otpData.attempts}/$MAX_ATTEMPTS)")

            return if (remainingAttempts <= 0) {
                otpStore.remove(email)
                OtpValidationResult.Error("max_attempts", remainingAttempts = 0)
            } else {
                OtpValidationResult.Error("invalid", remainingAttempts = remainingAttempts)
            }
        }

        // Success - clear OTP data
        otpStore.remove(email)
        Timber.d("OTP validation successful for $email")

        return OtpValidationResult.Success
    }

    /**
     * Clear OTP data for an email
     */
    fun clearOtp(email: String) {
        otpStore.remove(email)
        Timber.d("OTP cleared for $email")
    }

    /**
     * Get remaining time in seconds until OTP expires
     */
    fun getRemainingTime(email: String): Long {
        val otpData = otpStore[email] ?: return 0
        val remaining = maxOf(0, otpData.expiresAt - System.currentTimeMillis())
        return (remaining + 999) / 1000 // Ceiling division
    }

    /**
     * Get remaining attempts for OTP validation
     */
    fun getRemainingAttempts(email: String): Int {
        val otpData = otpStore[email] ?: return MAX_ATTEMPTS
        return maxOf(0, MAX_ATTEMPTS - otpData.attempts)
    }
}
