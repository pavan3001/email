# 📊 Architecture Diagrams & Flow Charts

## 1. Project Structure

```
email-secure-login-main/
├── android/                              ← NEW: Kotlin Android Project
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── java/com/emailsecure/auth/
│   │   │   │   ├── MainActivity.kt          (Timber + Compose setup)
│   │   │   │   ├── BuildConfig.kt
│   │   │   │   │
│   │   │   │   ├── data/
│   │   │   │   │   └── OtpManager.kt        (Kotlin: OTP logic)
│   │   │   │   │
│   │   │   │   ├── logging/
│   │   │   │   │   └── AnalyticsLogger.kt   (Timber wrapper)
│   │   │   │   │
│   │   │   │   ├── viewmodel/
│   │   │   │   │   └── AuthViewModel.kt     (StateFlow + Coroutines)
│   │   │   │   │
│   │   │   │   └── ui/
│   │   │   │       ├── screens/
│   │   │   │       │   ├── AuthApp.kt       (Navigation)
│   │   │   │       │   ├── LoginScreen.kt   (Compose)
│   │   │   │       │   ├── OtpScreen.kt     (Compose + Timer)
│   │   │   │       │   └── SessionScreen.kt (Compose + Counter)
│   │   │   │       └── theme/
│   │   │   │           ├── Theme.kt         (Material 3 colors)
│   │   │   │           └── Type.kt          (Material 3 typography)
│   │   │   │
│   │   │   └── res/values/
│   │   │       ├── strings.xml
│   │   │       └── themes.xml
│   │   │
│   │   ├── build.gradle.kts                (Dependencies)
│   │   └── proguard-rules.pro
│   │
│   ├── build.gradle.kts                    (Project config)
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   │
│   ├── README.md                           (Project overview)
│   ├── IMPLEMENTATION_GUIDE.md              (Detailed guide)
│   ├── QUICK_REFERENCE.md                  (Code examples)
│   ├── SETUP_SUMMARY.md                    (Setup & troubleshooting)
│   ├── REQUIREMENTS_MET.md                 (Verification)
│   ├── INDEX.md                            (Navigation guide)
│   └── ARCHITECTURE.md                     (This file)
│
└── [Original React/TypeScript files]
```

---

## 2. Layered Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                            │
│                  (Jetpack Compose UI)                            │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐      │
│  │ LoginScreen │  │ OtpScreen   │  │ SessionScreen       │      │
│  │ - Email UI  │  │ - OTP Input │  │ - Timer Display    │      │
│  │ - Button    │  │ - Timer     │  │ - Logout Button    │      │
│  └─────────────┘  └─────────────┘  └─────────────────────┘      │
│         ↓              ↓                     ↓                    │
│  ┌──────────────────────────────────────────────────┐            │
│  │  All @Composable functions                      │            │
│  │  Using Material 3 components                    │            │
│  └──────────────────────────────────────────────────┘            │
│                                                                   │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                    collectAsState()
                             │
                             ▼
┌──────────────────────────────────────────────────────────────────┐
│                STATE MANAGEMENT LAYER                            │
│            (Android ViewModel + StateFlow)                       │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ┌──────────────────────────────────────────────────┐            │
│  │ AuthViewModel                                    │            │
│  │ ┌────────────────────────────────────────────┐  │            │
│  │ │ private val _uiState =                     │  │            │
│  │ │   MutableStateFlow(AuthUiState())          │  │            │
│  │ │                                             │  │            │
│  │ │ val uiState: StateFlow<AuthUiState>        │  │            │
│  │ └────────────────────────────────────────────┘  │            │
│  │ ┌────────────────────────────────────────────┐  │            │
│  │ │ fun sendOtp(email: String)                 │  │            │
│  │ │ fun verifyOtp(code: String)                │  │            │
│  │ │ fun resendOtp()                            │  │            │
│  │ │ fun logout()                               │  │            │
│  │ │ fun goBackToLogin()                        │  │            │
│  │ └────────────────────────────────────────────┘  │            │
│  │                                                  │            │
│  │ All functions use:                              │            │
│  │ • viewModelScope.launch { }  (Coroutines)      │            │
│  │ • delay(ms) for non-blocking waits             │            │
│  │ • Proper error handling with try-catch         │            │
│  │ • Timber logging via AnalyticsLogger           │            │
│  └──────────────────────────────────────────────────┘            │
│                                                                   │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                        calls
                             │
                             ▼
┌──────────────────────────────────────────────────────────────────┐
│                    BUSINESS LOGIC LAYER                          │
│           (Kotlin - Core Logic & Data Management)                │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ┌──────────────────────┐     ┌──────────────────────┐           │
│  │  OtpManager          │     │  AnalyticsLogger     │           │
│  │  (object singleton)  │     │  (object singleton)  │           │
│  ├──────────────────────┤     ├──────────────────────┤           │
│  │ - generateOtp()      │     │ - logEvent()         │           │
│  │ - validateOtp()      │     │ - logOtpGenerated()  │           │
│  │ - getRemainingTime() │     │ - logOtpFailure()    │           │
│  │ - getRemainingAtts() │     │ - logLogout()        │           │
│  │ - clearOtp()         │     │ - maskEmail()        │           │
│  └──────────────────────┘     └──────────────────────┘           │
│                                                                   │
│  Data Structures:                                                │
│  ├─ data class OtpData(...)                                     │
│  ├─ sealed class OtpValidationResult                            │
│  ├─ enum class AuthScreen                                       │
│  ├─ data class AuthUiState                                      │
│  └─ ConcurrentHashMap<String, OtpData>  (thread-safe)          │
│                                                                   │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                        calls
                             │
                             ▼
┌──────────────────────────────────────────────────────────────────┐
│                       LOGGING LAYER                              │
│                    (Timber Integration)                          │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  Timber.plant(Timber.DebugTree())                               │
│  ├─ Timber.d("Debug: ...") → LogCat (DEBUG)                    │
│  ├─ Timber.w("Warning: ...") → LogCat (WARN)                   │
│  └─ Timber.e(exception, "Error") → LogCat (ERROR)              │
│                                                                   │
│  Integration Points:                                             │
│  ├─ MainActivity.onCreate() - Setup                             │
│  ├─ OtpManager - OTP operations                                │
│  ├─ AuthViewModel - State changes                              │
│  ├─ AnalyticsLogger - Event tracking                           │
│  └─ Screens - User interactions                                │
│                                                                   │
└──────────────────────────────────────────────────────────────────┘
```

---

## 3. State Management Flow

```
┌──────────────────────────────────────────────────────────────────┐
│ AuthViewModel                                                     │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│ Initial State:                                                   │
│ AuthUiState(                                                     │
│   screen = AuthScreen.LOGIN,                                    │
│   email = "",                                                    │
│   isLoading = false,                                            │
│   error = null,                                                  │
│   sessionStartTime = null,                                      │
│   otpExpiryTime = 0,                                            │
│   remainingAttempts = 3,                                        │
│   generatedOtp = null                                           │
│ )                                                                │
│                                                                   │
└──────────────────────────────────────────────────────────────────┘

USER INTERACTION FLOW:

┌─────────────────────────────────────────────────────────────────┐
│ 1. User enters email and clicks "Send OTP"                      │
│    Composable calls: viewModel.sendOtp(email)                  │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│ 2. AuthViewModel.sendOtp()                                      │
│    - Validate email (regex)                                    │
│    - Set state: isLoading = true                               │
│    - Launch viewModelScope coroutine                           │
│      ├─ delay(1000) ← Non-blocking!                           │
│      ├─ OtpManager.generateOtp(email)                         │
│      ├─ AnalyticsLogger.logOtpGenerated(email)                │
│      ├─ startOtpTimer(email)                                  │
│      └─ Update state: screen = AuthScreen.OTP                 │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│ 3. StateFlow updated → Compose re-composes                      │
│    ├─ Screen changes to OtpScreen                             │
│    ├─ Timer starts counting down                              │
│    ├─ LaunchedEffect updates timer every 100ms               │
│    └─ User sees: "Remaining: 60 seconds"                      │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│ 4. User enters OTP code                                         │
│    - Automatic submission when 6 digits entered                │
│    - Composable calls: viewModel.verifyOtp(code)              │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│ 5. AuthViewModel.verifyOtp()                                    │
│    - Set state: isLoading = true                               │
│    - Launch viewModelScope coroutine                           │
│      ├─ delay(300) ← Simulate network                         │
│      ├─ OtpManager.validateOtp(email, code)                  │
│      ├─ If Success:                                           │
│      │  ├─ AnalyticsLogger.logOtpValidationSuccess()         │
│      │  ├─ stopOtpTimer()                                     │
│      │  └─ Update state: screen = AuthScreen.SESSION         │
│      └─ If Error:                                             │
│         ├─ AnalyticsLogger.logOtpValidationFailure()         │
│         ├─ Show error message                                 │
│         └─ Decrement remainingAttempts                        │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│ 6. StateFlow updated → Compose re-composes                      │
│    ├─ Screen changes to SessionScreen                         │
│    ├─ sessionStartTime captured                               │
│    └─ LaunchedEffect updates elapsed time every 1 second      │
└─────────────────────────────────────────────────────────────────┘
```

---

## 4. Coroutine Timer Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│ AuthViewModel - OTP Timer Management                            │
├─────────────────────────────────────────────────────────────────┤

private fun startOtpTimer(email: String) {
    timerJob = viewModelScope.launch {
        ┌────────────────────────────────────────────────────┐
        │ while (true) {  ← Infinite loop, non-blocking!     │
        │   delay(100)    ← Wait 100ms without blocking      │
        │                                                     │
        │   val remainingTime = OtpManager.getRemainingTime() │
        │   ↓                                                 │
        │   _uiState.value = _uiState.value.copy(            │
        │     otpExpiryTime = remainingTime                  │
        │   )  ← Updates StateFlow                           │
        │                                                     │
        │   if (remainingTime <= 0) break  ← Exit loop      │
        │ }                                                   │
        └────────────────────────────────────────────────────┘
    }
}

Timeline:
  T=0s    delay(100ms)
  T=0.1s  update UI (60s remaining)
  T=0.2s  delay(100ms)
  T=0.3s  update UI (60s remaining)
  ...
  T=59.9s delay(100ms)
  T=60.0s update UI (1s remaining)
  ...
  T=59.9s delay(100ms)
  T=60.0s update UI (0s remaining)
           remaining <= 0 → break loop
           stopOtpTimer() called

private fun stopOtpTimer() {
    timerJob?.cancel()  ← Cancels the coroutine
}

In SessionScreen:
  LaunchedEffect(Unit) {
    while (true) {
      delay(1000)  ← Update every 1 second
      elapsedSeconds = ...
    }
  }

Timeline:
  T=0s    sessionStartTime = System.currentTimeMillis()
  T=1s    elapsedSeconds = 1 → UI: "0:01"
  T=2s    elapsedSeconds = 2 → UI: "0:02"
  ...
  T=60s   elapsedSeconds = 60 → UI: "1:00"
  T=61s   elapsedSeconds = 61 → UI: "1:01"
```

---

## 5. Material 3 Theming

```
┌──────────────────────────────────────────────────────────────────┐
│ theme/Theme.kt - Material 3 Design System                        │
├──────────────────────────────────────────────────────────────────┤

Light Theme:
┌──────────────────────────────────────────────────┐
│ Primary:       #6366F1 (Indigo)                  │
│ OnPrimary:     #FFFFFF (White)                   │
│ Surface:       #FFFFFF (White)                   │
│ OnSurface:     #1C1C1C (Dark)                    │
│ Error:         #B3261E (Red)                     │
│ Background:    #FAFAFA (Light Gray)              │
└──────────────────────────────────────────────────┘

Dark Theme:
┌──────────────────────────────────────────────────┐
│ Primary:       #BDBFFF (Light Indigo)            │
│ OnPrimary:     #2D2AA6 (Dark Blue)               │
│ Surface:       #1C1C1C (Dark)                    │
│ OnSurface:     #FAFAFA (Light)                   │
│ Error:         #F2B8B5 (Light Red)               │
│ Background:    #1C1C1C (Dark)                    │
└──────────────────────────────────────────────────┘

Applied in Composables:
┌──────────────────────────────────────────────────┐
│ Button(                                          │
│   colors = ButtonDefaults.buttonColors(          │
│     containerColor =                             │
│       MaterialTheme.colorScheme.primary          │
│   )                                              │
│ )                                                │
│                                                  │
│ Text(                                            │
│   color = MaterialTheme.colorScheme.onSurface    │
│ )                                                │
│                                                  │
│ Box(                                             │
│   modifier = Modifier.background(                │
│     MaterialTheme.colorScheme.surface            │
│   )                                              │
│ )                                                │
└──────────────────────────────────────────────────┘
```

---

## 6. Timber Logging Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│ MainActivity.kt - Timber Initialization                          │
├──────────────────────────────────────────────────────────────────┤

if (BuildConfig.DEBUG) {
    Timber.plant(Timber.DebugTree())
}

Timber.d("Debug message")    ↓ LogCat: V/DEBUG
Timber.i("Info message")     ↓ LogCat: I/INFO
Timber.w("Warning message")  ↓ LogCat: W/WARN
Timber.e("Error message")    ↓ LogCat: E/ERROR

```

Integration Points:

```
┌──────────────────────────┐
│ OtpManager.kt            │
├──────────────────────────┤
│ generateOtp():           │
│ Timber.d("OTP gen...")   │
│                          │
│ validateOtp():           │
│ Timber.w("Validation...") │
│ Timber.e(err, "Error")   │
└──────────────────────────┘
           │
           ▼
┌──────────────────────────────────┐
│ AnalyticsLogger.kt               │
├──────────────────────────────────┤
│ sealed class AnalyticsEvent      │
│ ├─ OtpGenerated                  │
│ ├─ OtpValidationSuccess          │
│ ├─ OtpValidationFailure          │
│ └─ Logout                        │
│                                  │
│ fun logEvent(event):             │
│ when (event) {                   │
│   is OtpGenerated -> {           │
│     Timber.d("OTP generated")    │
│   }                              │
│ }                                │
└──────────────────────────────────┘
           │
           ▼
┌──────────────────────────────────┐
│ AuthViewModel.kt                 │
├──────────────────────────────────┤
│ sendOtp():                       │
│ AnalyticsLogger.logOtpGenerated()│
│ Timber.d("OTP sent successfully")│
│                                  │
│ verifyOtp():                     │
│ if (success)                     │
│   AnalyticsLogger.logSuccess()   │
│ else                             │
│   AnalyticsLogger.logFailure()   │
└──────────────────────────────────┘
           │
           ▼
┌──────────────────────────────────┐
│ Android LogCat                   │
├──────────────────────────────────┤
│ D/OTP: OTP generated for u***@.. │
│ I/Analytics: Event: otp_generated│
│ W/OTP: Validation failed: invalid│
│ E/Error: Exception occurred      │
└──────────────────────────────────┘
```

---

## 7. Class Relationships

```
                       ┌─────────────────┐
                       │ MainActivity    │
                       └────────┬────────┘
                                │
                    ┌───────────┴───────────┐
                    │                       │
                    ▼                       ▼
          ┌──────────────────┐   ┌─────────────────┐
          │ setContent {     │   │ Timber.plant()  │
          │   EmailSecure    │   │ DebugTree       │
          │   AuthTheme {    │   └─────────────────┘
          │     AuthApp()    │
          │   }              │
          └────────┬─────────┘
                   │
                   ▼
          ┌──────────────────────┐
          │ AuthApp (Composable) │
          │ when (screen) {      │
          │   LOGIN -> ...       │
          │   OTP -> ...         │
          │   SESSION -> ...     │
          │ }                    │
          └────┬────────────┬────┘
               │            │
       ┌───────▼──┐   ┌─────▼─────┐
       │AuthView  │   │UI Screens │
       │Model     │   └───────────┘
       │          │
       │StateFlow├──→ AuthUiState
       │         │
       │Coroutine├──→ ViewModel
       │Scope    │     Scope
       └────┬────┘
            │
     ┌──────┴──────────┬──────────────┐
     │                 │              │
     ▼                 ▼              ▼
┌─────────┐    ┌──────────────┐  ┌─────────────┐
│OtpMgr   │    │AnalyticsLog  │  │Compose Lib  │
│─────────│    │──────────────│  │─────────────│
│generate │    │ logEvent()   │  │Composable   │
│validate │    │ maskEmail()  │  │StateFlow    │
│getRemainingT  └──────────────┘  │LaunchedFx   │
└─────────┘          │              └─────────────┘
     │               │
     │               ▼
     │          ┌──────────────┐
     └────────→ │ Timber Logs  │
                │ D/I/W/E      │
                └──────────────┘
```

---

## 8. Authentication Flow Sequence

```
USER                  COMPOSABLE           VIEWMODEL            DATA LAYER
  │                      │                    │                    │
  │─ Enter Email ────────→│                    │                    │
  │                       │─ sendOtp(email) ──→│                    │
  │                       │                    │─ validate ────────→│
  │                       │                    │← isValid ──────────│
  │                       │                    │                    │
  │                       │                    │─ delay(1000) ─────│
  │                       │                    │                    │
  │                       │                    │─ generateOtp ─────→│
  │                       │                    │← OtpData ──────────│
  │                       │                    │                    │
  │                       │                    │─ logAnalytics ────→│
  │                       │                    │                    │
  │                       │←─── StateFlow ─────│                    │
  │                       │   (screen=OTP,    │                    │
  │                       │    timer=60s)     │                    │
  │                       │                    │                    │
  │← Show OTP Screen ─────│                    │                    │
  │   (With 60s timer)    │                    │                    │
  │                       │                    │                    │
  │─ Enter OTP Code ──────→│                    │                    │
  │                       │─ verifyOtp(code) →│                    │
  │                       │                    │─ validateOtp ─────→│
  │                       │                    │← result ───────────│
  │                       │                    │                    │
  │                       │                    │─ logAnalytics ────→│
  │                       │                    │                    │
  │                       │←─── StateFlow ─────│                    │
  │                       │   (screen=SESSION,│                    │
  │                       │    sessionTime)   │                    │
  │                       │                    │                    │
  │← Show Session ────────│                    │                    │
  │   (With running timer)│                    │                    │
  │                       │                    │                    │
  │─ Click Logout ────────→│                    │                    │
  │                       │─ logout() ────────→│                    │
  │                       │                    │─ clear & log ─────→│
  │                       │                    │                    │
  │                       │←─── StateFlow ─────│                    │
  │                       │   (screen=LOGIN)  │                    │
  │                       │                    │                    │
  │← Back to Login ───────│                    │                    │
```

---

## 9. Dependencies Graph

```
MainActivity
    ├── Timber (logging)
    ├── Jetpack Compose
    │   ├── ui
    │   ├── material3
    │   └── foundation
    └── AuthViewModel
        ├── ViewModel (lifecycle)
        ├── StateFlow (kotlinx.coroutines)
        │   └── Kotlin Coroutines
        │       ├── viewModelScope
        │       ├── launch {}
        │       ├── delay()
        │       └── Job
        └── Data Layer
            ├── OtpManager
            │   ├── ConcurrentHashMap (java.util.concurrent)
            │   └── Timber (logging)
            └── AnalyticsLogger
                └── Timber (logging)
```

---

## 10. Kotlin Idioms Used

```
Data Classes:
  data class AuthUiState(val screen: AuthScreen, ...)
  Benefits: auto-generated equals(), hashCode(), toString(), copy()

Sealed Classes:
  sealed class OtpValidationResult {
    object Success : OtpValidationResult()
    data class Error(val error: String) : OtpValidationResult()
  }
  Benefits: type-safe, exhaustive when()

Object Singleton:
  object OtpManager { ... }
  Benefits: thread-safe, single instance, idiomatic

Scope Functions:
  otpStore.set(email, otpData)
  timerJob?.cancel()
  Benefits: clear intent, readable code

Null Safety:
  val remaining = otpStore[email] ?: return 0
  Benefits: no NullPointerExceptions

Extension Functions:
  fun maskEmail(email: String): String { ... }
  Benefits: add functions without inheritance

Higher-Order Functions:
  onSendOtp: (String) -> Unit
  viewModelScope.launch { ... }
  Benefits: functional programming style
```

---

**Architecture Complete & Documented! ✅**
