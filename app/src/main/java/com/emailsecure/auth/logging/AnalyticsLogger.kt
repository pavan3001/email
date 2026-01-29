package com.emailsecure.auth.logging

import timber.log.Timber

/**
 * Analytics Logger - abstraction for logging events using Timber
 * In a production app, this would integrate with Firebase Analytics, Sentry, or other backend
 */

sealed class AnalyticsEvent {
    data class OtpGenerated(val email: String) : AnalyticsEvent()
    data class OtpValidationSuccess(val email: String) : AnalyticsEvent()
    data class OtpValidationFailure(val email: String, val reason: String, val attempts: Int) : AnalyticsEvent()
    data class Logout(val email: String) : AnalyticsEvent()
}

object AnalyticsLogger {
    /**
     * Log an analytics event using Timber
     */
    fun logEvent(event: AnalyticsEvent) {
        when (event) {
            is AnalyticsEvent.OtpGenerated -> {
                Timber.d("Analytics: OTP generated for ${maskEmail(event.email)}")
            }

            is AnalyticsEvent.OtpValidationSuccess -> {
                Timber.d("Analytics: OTP validation successful for ${maskEmail(event.email)}")
            }

            is AnalyticsEvent.OtpValidationFailure -> {
                Timber.w(
                    "Analytics: OTP validation failed for ${maskEmail(event.email)}, " +
                        "reason=${event.reason}, attempts=${event.attempts}"
                )
            }

            is AnalyticsEvent.Logout -> {
                Timber.d("Analytics: User logged out ${maskEmail(event.email)}")
            }
        }
    }

    /**
     * Log OTP generation event
     */
    fun logOtpGenerated(email: String) {
        logEvent(AnalyticsEvent.OtpGenerated(email))
    }

    /**
     * Log OTP validation success
     */
    fun logOtpValidationSuccess(email: String) {
        logEvent(AnalyticsEvent.OtpValidationSuccess(email))
    }

    /**
     * Log OTP validation failure
     */
    fun logOtpValidationFailure(email: String, reason: String, attempts: Int) {
        logEvent(AnalyticsEvent.OtpValidationFailure(email, reason, attempts))
    }

    /**
     * Log logout event
     */
    fun logLogout(email: String) {
        logEvent(AnalyticsEvent.Logout(email))
    }

    /**
     * Mask email for privacy in logs
     */
    private fun maskEmail(email: String): String {
        val parts = email.split("@")
        if (parts.size != 2) return "***"

        val local = parts[0]
        val domain = parts[1]

        val maskedLocal = if (local.length > 2) {
            "${local[0]}***${local[local.length - 1]}"
        } else {
            "***"
        }

        return "$maskedLocal@$domain"
    }
}
