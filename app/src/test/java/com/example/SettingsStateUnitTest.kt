package com.example

import com.example.data.SettingsPreferences
import com.example.model.ApiConnectionStatus
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.NotificationPrefs
import com.example.model.PrivacyPrefs
import com.example.model.SettingsCatalog
import com.example.model.SettingsSubScreen
import com.example.model.StorageStats
import com.example.model.UserProfileData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsStateUnitTest {
  @Test
  fun `supports English and Nepali language codes`() {
    assertEquals(2, AppLanguage.entries.size)
    assertEquals("en", AppLanguage.ENGLISH.code)
    assertEquals("ne", AppLanguage.NEPALI.code)
    assertEquals("नेपाली", AppLanguage.NEPALI.nativeLabel)
  }

  @Test
  fun `supports Dark Mode and Light Mode theme variants`() {
    assertEquals(listOf(AppThemeMode.DARK, AppThemeMode.LIGHT), AppThemeMode.entries)
    assertEquals("Dark Mode", AppThemeMode.DARK.label)
    assertEquals("Light Mode", AppThemeMode.LIGHT.label)
  }

  @Test
  fun `includes all twelve settings destinations including Premium Access`() {
    val subScreens = SettingsSubScreen.entries.toSet()
    assertTrue(subScreens.contains(SettingsSubScreen.PROFILE))
    assertTrue(subScreens.contains(SettingsSubScreen.ACCOUNT))
    assertTrue(subScreens.contains(SettingsSubScreen.APPEARANCE))
    assertTrue(subScreens.contains(SettingsSubScreen.LANGUAGE))
    assertTrue(subScreens.contains(SettingsSubScreen.NOTIFICATIONS))
    assertTrue(subScreens.contains(SettingsSubScreen.PRIVACY_SECURITY))
    assertTrue(subScreens.contains(SettingsSubScreen.AI_API))
    assertTrue(subScreens.contains(SettingsSubScreen.STORAGE))
    assertTrue(subScreens.contains(SettingsSubScreen.HELP_SUPPORT))
    assertTrue(subScreens.contains(SettingsSubScreen.ABOUT))
    assertTrue(subScreens.contains(SettingsSubScreen.PREMIUM_ACCESS))
  }

  @Test
  fun `formats device storage bytes accurately and sums totals`() {
    val stats = StorageStats(cacheBytes = 1024L * 512L, mediaBytes = 1024L * 1024L * 2L, databaseBytes = 4096L)
    assertEquals(2625536L, stats.totalBytes)
    assertEquals("0 B", SettingsPreferences.formatBytes(0L))
    assertEquals("512.0 KB", SettingsPreferences.formatBytes(1024L * 512L))
    assertEquals("2.00 MB", SettingsPreferences.formatBytes(1024L * 1024L * 2L))
  }

  @Test
  fun `api status clearly states demo mode when not live connected and exposes no keys`() {
    val status = ApiConnectionStatus()
    assertFalse(status.isLiveConnected)
    assertTrue(status.statusLabel.contains("Demo Mode", ignoreCase = true))
    assertTrue(status.credentialHandlingNote.contains("never exposed", ignoreCase = true))
    assertFalse(status.statusLabel.contains("AIza"))
    assertFalse(status.credentialHandlingNote.contains("AIza"))
  }

  @Test
  fun `profile notification privacy defaults and help FAQs are populated cleanly`() {
    val profile = UserProfileData()
    val notif = NotificationPrefs()
    val privacy = PrivacyPrefs()

    assertTrue(profile.isSignedIn)
    assertTrue(notif.generationAlerts)
    assertTrue(privacy.stripExportMetadata)
    assertTrue(privacy.safeContentFilter)
    assertTrue(SettingsCatalog.faqs.size >= 4)
  }
}
