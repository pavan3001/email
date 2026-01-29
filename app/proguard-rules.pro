-keep class com.emailsecure.auth.** { *; }
-keep class androidx.compose.** { *; }
-keep class androidx.lifecycle.** { *; }
-keep class kotlinx.coroutines.** { *; }

# Timber
-keep class timber.log.Timber { *; }
-keep class timber.log.Timber$* { *; }

# Keep BuildConfig
-keep class com.emailsecure.auth.BuildConfig { *; }
