package com.example.data

import android.content.Context
import com.example.model.ApiConnectionStatus
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.NotificationPrefs
import com.example.model.PrivacyPrefs
import com.example.model.StorageStats
import com.example.model.UserProfileData
import java.io.File
import java.util.Locale

class SettingsPreferences(private val context: Context) {
  private val prefs = context.getSharedPreferences("biraj_settings_prefs", Context.MODE_PRIVATE)

  fun getThemeMode(): AppThemeMode {
    val raw = prefs.getString(KEY_THEME_MODE, AppThemeMode.DARK.name)
    return runCatching { AppThemeMode.valueOf(raw ?: AppThemeMode.DARK.name) }
      .getOrDefault(AppThemeMode.DARK)
  }

  fun setThemeMode(mode: AppThemeMode) {
    prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
  }

  fun getLanguage(): AppLanguage {
    val code = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)
    return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.ENGLISH
  }

  fun setLanguage(language: AppLanguage) {
    prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
  }

  fun getProfile(): UserProfileData {
    return UserProfileData(
      displayName = prefs.getString(KEY_PROFILE_NAME, "Biraj Creator") ?: "Biraj Creator",
      handle = prefs.getString(KEY_PROFILE_HANDLE, "@birajstudio") ?: "@birajstudio",
      bio = prefs.getString(KEY_PROFILE_BIO, "Digital artist & AI creator exploring dark-mode visuals.")
        ?: "Digital artist & AI creator exploring dark-mode visuals.",
      emailHint = prefs.getString(KEY_PROFILE_EMAIL, "Local Device Profile") ?: "Local Device Profile",
      isSignedIn = prefs.getBoolean(KEY_SIGNED_IN, true),
    )
  }

  fun saveProfile(profile: UserProfileData) {
    prefs.edit()
      .putString(KEY_PROFILE_NAME, profile.displayName.trim().ifBlank { "Biraj Creator" })
      .putString(KEY_PROFILE_HANDLE, profile.handle.trim().ifBlank { "@birajstudio" })
      .putString(KEY_PROFILE_BIO, profile.bio.trim())
      .putString(KEY_PROFILE_EMAIL, profile.emailHint.trim().ifBlank { "Local Device Profile" })
      .putBoolean(KEY_SIGNED_IN, profile.isSignedIn)
      .apply()
  }

  fun setSignedIn(signedIn: Boolean) {
    prefs.edit().putBoolean(KEY_SIGNED_IN, signedIn).apply()
  }

  fun getNotificationPrefs(): NotificationPrefs {
    return NotificationPrefs(
      generationAlerts = prefs.getBoolean(KEY_NOTIF_GEN, true),
      creativeTips = prefs.getBoolean(KEY_NOTIF_TIPS, true),
      securityAlerts = prefs.getBoolean(KEY_NOTIF_SECURITY, true),
      soundFeedback = prefs.getBoolean(KEY_NOTIF_SOUND, false),
    )
  }

  fun saveNotificationPrefs(data: NotificationPrefs) {
    prefs.edit()
      .putBoolean(KEY_NOTIF_GEN, data.generationAlerts)
      .putBoolean(KEY_NOTIF_TIPS, data.creativeTips)
      .putBoolean(KEY_NOTIF_SECURITY, data.securityAlerts)
      .putBoolean(KEY_NOTIF_SOUND, data.soundFeedback)
      .apply()
  }

  fun getPrivacyPrefs(): PrivacyPrefs {
    return PrivacyPrefs(
      stripExportMetadata = prefs.getBoolean(KEY_PRIV_STRIP_META, true),
      appLockEnabled = prefs.getBoolean(KEY_PRIV_APP_LOCK, false),
      analyticsOptOut = prefs.getBoolean(KEY_PRIV_ANALYTICS_OPT_OUT, true),
      safeContentFilter = prefs.getBoolean(KEY_PRIV_SAFE_FILTER, true),
    )
  }

  fun savePrivacyPrefs(data: PrivacyPrefs) {
    prefs.edit()
      .putBoolean(KEY_PRIV_STRIP_META, data.stripExportMetadata)
      .putBoolean(KEY_PRIV_APP_LOCK, data.appLockEnabled)
      .putBoolean(KEY_PRIV_ANALYTICS_OPT_OUT, data.analyticsOptOut)
      .putBoolean(KEY_PRIV_SAFE_FILTER, data.safeContentFilter)
      .apply()
  }

  fun getPreferDemoFallback(): Boolean = prefs.getBoolean(KEY_PREFER_DEMO_FALLBACK, true)

  fun setPreferDemoFallback(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_PREFER_DEMO_FALLBACK, enabled).apply()
  }

  fun inspectApiConnectionStatus(): ApiConnectionStatus {
    val googleAppIdRes = context.resources.getIdentifier("google_app_id", "string", context.packageName)
    val firebaseConnected = googleAppIdRes != 0
    return if (firebaseConnected) {
      ApiConnectionStatus(
        isLiveConnected = true,
        providerLabel = "Firebase AI Logic",
        statusLabel = "Connected via Protected App Config",
        credentialHandlingNote = "Credentials are handled securely by the platform backend and never shown in the app.",
        demoModeLabel = "Live AI Ready",
      )
    } else {
      ApiConnectionStatus(
        isLiveConnected = false,
        providerLabel = "Firebase AI Logic / Backend",
        statusLabel = "Disconnected · Demo Mode Active",
        credentialHandlingNote = "API keys are never stored or shown in client UI. Configure server-side/Firebase credentials to enable live AI.",
        demoModeLabel = "Demo Only",
      )
    }
  }

  fun computeStorageStats(): StorageStats {
    val cacheBytes = dirSizeBytes(context.cacheDir)
    val mediaBytes = dirSizeBytes(File(context.filesDir, "library_media"))
    val dbFile = context.getDatabasePath("biraj_library_db")
    val dbBytes = if (dbFile.exists()) dbFile.length() else 0L
    return StorageStats(
      cacheBytes = cacheBytes,
      mediaBytes = mediaBytes,
      databaseBytes = dbBytes,
    )
  }

  fun clearAppCache(): StorageStats {
    context.cacheDir?.listFiles()?.forEach { child ->
      child.deleteRecursively()
    }
    return computeStorageStats()
  }

  companion object {
    private const val KEY_THEME_MODE = "theme_mode_v1"
    private const val KEY_LANGUAGE = "app_language_v1"
    private const val KEY_PROFILE_NAME = "profile_name_v1"
    private const val KEY_PROFILE_HANDLE = "profile_handle_v1"
    private const val KEY_PROFILE_BIO = "profile_bio_v1"
    private const val KEY_PROFILE_EMAIL = "profile_email_v1"
    private const val KEY_SIGNED_IN = "signed_in_v1"
    private const val KEY_NOTIF_GEN = "notif_gen_v1"
    private const val KEY_NOTIF_TIPS = "notif_tips_v1"
    private const val KEY_NOTIF_SECURITY = "notif_security_v1"
    private const val KEY_NOTIF_SOUND = "notif_sound_v1"
    private const val KEY_PRIV_STRIP_META = "priv_strip_meta_v1"
    private const val KEY_PRIV_APP_LOCK = "priv_app_lock_v1"
    private const val KEY_PRIV_ANALYTICS_OPT_OUT = "priv_analytics_opt_out_v1"
    private const val KEY_PRIV_SAFE_FILTER = "priv_safe_filter_v1"
    private const val KEY_PREFER_DEMO_FALLBACK = "prefer_demo_fallback_v1"

    fun dirSizeBytes(dir: File?): Long {
      if (dir == null || !dir.exists()) return 0L
      if (dir.isFile) return dir.length()
      var total = 0L
      dir.listFiles()?.forEach { f ->
        total += if (f.isDirectory) dirSizeBytes(f) else f.length()
      }
      return total
    }

    fun formatBytes(bytes: Long): String {
      if (bytes < 1024L) return "$bytes B"
      val kb = bytes / 1024.0
      if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
      val mb = kb / 1024.0
      return String.format(Locale.US, "%.2f MB", mb)
    }
  }
}
