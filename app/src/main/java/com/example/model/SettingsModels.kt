package com.example.model

enum class AppThemeMode(val label: String) {
  DARK("Dark Mode"),
  LIGHT("Light Mode"),
}

enum class AppLanguage(val code: String, val displayName: String, val nativeLabel: String) {
  ENGLISH("en", "English", "English"),
  NEPALI("ne", "Nepali", "नेपाली"),
}

enum class SettingsSubScreen {
  MAIN,
  PROFILE,
  ACCOUNT,
  APPEARANCE,
  LANGUAGE,
  NOTIFICATIONS,
  PRIVACY_SECURITY,
  AI_API,
  STORAGE,
  HELP_SUPPORT,
  ABOUT,
  PREMIUM_ACCESS,
  USER_DASHBOARD,
  TOKEN_MENU,
  TOOL_ACCESS_MENU,
  PURCHASE_HISTORY,
  ADMIN_CONTROL,
}

data class UserProfileData(
  val displayName: String = "Biraj Creator",
  val handle: String = "@birajstudio",
  val bio: String = "Digital artist & AI creator exploring dark-mode visuals.",
  val emailHint: String = "Local Device Profile",
  val isSignedIn: Boolean = true,
)

data class NotificationPrefs(
  val generationAlerts: Boolean = true,
  val creativeTips: Boolean = true,
  val securityAlerts: Boolean = true,
  val soundFeedback: Boolean = false,
)

data class PrivacyPrefs(
  val stripExportMetadata: Boolean = true,
  val appLockEnabled: Boolean = false,
  val analyticsOptOut: Boolean = true,
  val safeContentFilter: Boolean = true,
)

data class StorageStats(
  val cacheBytes: Long = 0L,
  val mediaBytes: Long = 0L,
  val databaseBytes: Long = 0L,
) {
  val totalBytes: Long get() = cacheBytes + mediaBytes + databaseBytes
}

data class ApiConnectionStatus(
  val isLiveConnected: Boolean = false,
  val providerLabel: String = "Firebase AI Logic / Secure Backend",
  val statusLabel: String = "Not Connected · Demo Mode Active",
  val credentialHandlingNote: String = "API keys are managed strictly server-side / via BuildConfig and are never exposed in the UI.",
  val demoModeLabel: String = "Demo Mode Active",
)

data class FaqItem(
  val question: String,
  val answer: String,
)

object SettingsCatalog {
  val faqs: List<FaqItem> = listOf(
    FaqItem(
      question = "Why are AI tools running in Demo Mode?",
      answer = "Live Gemini cloud inference requires enabling Firebase AI Logic or connecting a verified backend. Demo Mode lets you preview every workflow safely without charging or faking live AI responses.",
    ),
    FaqItem(
      question = "Where are my API keys stored?",
      answer = "BIRAJ AI STUDIO never stores or displays raw API keys inside the user interface. Production credentials belong exclusively in server-side backends or protected Secrets configuration.",
    ),
    FaqItem(
      question = "How do I save creations permanently?",
      answer = "Inside any tool result or Library import flow, tap Save to Library. Creations are stored locally on your device and clearly marked when generated in Demo Mode.",
    ),
    FaqItem(
      question = "How do Appearance and Language settings work?",
      answer = "Dark Mode, Light Mode, English, and Nepali preferences save immediately on your device and update the app interface right away.",
    ),
  )
}
