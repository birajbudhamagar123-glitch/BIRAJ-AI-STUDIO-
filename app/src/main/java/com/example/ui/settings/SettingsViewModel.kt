package com.example.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.SettingsPreferences
import com.example.model.ApiConnectionStatus
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.NotificationPrefs
import com.example.model.PrivacyPrefs
import com.example.model.SettingsSubScreen
import com.example.model.StorageStats
import com.example.model.UserProfileData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
  val currentSubScreen: SettingsSubScreen = SettingsSubScreen.MAIN,
  val themeMode: AppThemeMode = AppThemeMode.DARK,
  val language: AppLanguage = AppLanguage.ENGLISH,
  val profile: UserProfileData = UserProfileData(),
  val notifications: NotificationPrefs = NotificationPrefs(),
  val privacy: PrivacyPrefs = PrivacyPrefs(),
  val apiStatus: ApiConnectionStatus = ApiConnectionStatus(),
  val preferDemoFallback: Boolean = true,
  val storageStats: StorageStats = StorageStats(),
  val isRefreshingStorage: Boolean = false,
  val isTestingApi: Boolean = false,
  val showLogoutDialog: Boolean = false,
)

sealed interface SettingsEffect {
  data class ShowMessage(val message: String) : SettingsEffect
}

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = SettingsPreferences(application)

  private val _uiState = MutableStateFlow(loadInitialState())
  val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

  private val _effects = MutableSharedFlow<SettingsEffect>()
  val effects: SharedFlow<SettingsEffect> = _effects.asSharedFlow()

  private fun loadInitialState(): SettingsUiState {
    return SettingsUiState(
      themeMode = prefs.getThemeMode(),
      language = prefs.getLanguage(),
      profile = prefs.getProfile(),
      notifications = prefs.getNotificationPrefs(),
      privacy = prefs.getPrivacyPrefs(),
      apiStatus = prefs.inspectApiConnectionStatus(),
      preferDemoFallback = prefs.getPreferDemoFallback(),
      storageStats = prefs.computeStorageStats(),
    )
  }

  fun openSubScreen(screen: SettingsSubScreen) {
    _uiState.update { it.copy(currentSubScreen = screen) }
    if (screen == SettingsSubScreen.STORAGE) {
      refreshStorageStats()
    } else if (screen == SettingsSubScreen.AI_API) {
      refreshApiStatus()
    }
  }

  fun navigateBackToMain() {
    _uiState.update { it.copy(currentSubScreen = SettingsSubScreen.MAIN) }
  }

  fun setThemeMode(mode: AppThemeMode) {
    prefs.setThemeMode(mode)
    _uiState.update { it.copy(themeMode = mode) }
  }

  fun toggleDarkMode(isDark: Boolean) {
    setThemeMode(if (isDark) AppThemeMode.DARK else AppThemeMode.LIGHT)
  }

  fun setLanguage(language: AppLanguage) {
    prefs.setLanguage(language)
    _uiState.update { it.copy(language = language) }
  }

  fun saveProfile(
    displayName: String,
    handle: String,
    bio: String,
    emailHint: String,
  ) {
    val updated = _uiState.value.profile.copy(
      displayName = displayName.trim().ifBlank { "Biraj Creator" },
      handle = handle.trim().ifBlank { "@birajstudio" },
      bio = bio.trim(),
      emailHint = emailHint.trim().ifBlank { "Local Device Profile" },
    )
    prefs.saveProfile(updated)
    _uiState.update { it.copy(profile = updated) }
    emitMessage(getApplication<Application>().getString(R.string.settings_profile_saved))
  }

  fun updateNotificationPrefs(updated: NotificationPrefs) {
    prefs.saveNotificationPrefs(updated)
    _uiState.update { it.copy(notifications = updated) }
  }

  fun updatePrivacyPrefs(updated: PrivacyPrefs) {
    prefs.savePrivacyPrefs(updated)
    _uiState.update { it.copy(privacy = updated) }
  }

  fun setPreferDemoFallback(enabled: Boolean) {
    prefs.setPreferDemoFallback(enabled)
    _uiState.update { it.copy(preferDemoFallback = enabled) }
  }

  fun refreshApiStatus() {
    _uiState.update { it.copy(isTestingApi = true) }
    viewModelScope.launch {
      val status = withContext(Dispatchers.IO) {
        prefs.inspectApiConnectionStatus()
      }
      _uiState.update { it.copy(apiStatus = status, isTestingApi = false) }
    }
  }

  fun refreshStorageStats() {
    _uiState.update { it.copy(isRefreshingStorage = true) }
    viewModelScope.launch {
      val stats = withContext(Dispatchers.IO) {
        prefs.computeStorageStats()
      }
      _uiState.update { it.copy(storageStats = stats, isRefreshingStorage = false) }
    }
  }

  fun clearCache() {
    viewModelScope.launch {
      val updatedStats = withContext(Dispatchers.IO) {
        prefs.clearAppCache()
      }
      _uiState.update { it.copy(storageStats = updatedStats) }
      emitMessage(getApplication<Application>().getString(R.string.settings_cache_cleared))
    }
  }

  fun openLogoutDialog() {
    _uiState.update { it.copy(showLogoutDialog = true) }
  }

  fun dismissLogoutDialog() {
    _uiState.update { it.copy(showLogoutDialog = false) }
  }

  fun confirmLogout() {
    prefs.setSignedIn(false)
    _uiState.update {
      it.copy(
        showLogoutDialog = false,
        profile = it.profile.copy(isSignedIn = false),
      )
    }
    emitMessage(getApplication<Application>().getString(R.string.settings_logged_out_msg))
  }

  fun signBackInLocal() {
    prefs.setSignedIn(true)
    _uiState.update {
      it.copy(profile = it.profile.copy(isSignedIn = true))
    }
    emitMessage(getApplication<Application>().getString(R.string.settings_signed_in_msg))
  }

  private fun emitMessage(message: String) {
    viewModelScope.launch {
      _effects.emit(SettingsEffect.ShowMessage(message))
    }
  }
}
