package com.emailsecure.auth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.emailsecure.auth.ui.screens.AuthApp
import com.emailsecure.auth.ui.theme.EmailSecureAuthTheme
import com.emailsecure.auth.viewmodel.AuthViewModel
import timber.log.Timber

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        // Create ViewModel
        val authViewModel = ViewModelProvider(this).get(AuthViewModel::class.java)

        setContent {
            EmailSecureAuthTheme {
                AuthApp(viewModel = authViewModel)
            }
        }
    }
}
