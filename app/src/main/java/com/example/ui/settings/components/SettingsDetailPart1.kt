package com.example.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.NotificationPrefs
import com.example.model.UserProfileData
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess

@Composable
fun ProfileSettingsContent(
  profile: UserProfileData,
  onSaveProfile: (String, String, String, String) -> Unit,
) {
  var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
  var handle by remember(profile.handle) { mutableStateOf(profile.handle) }
  var bio by remember(profile.bio) { mutableStateOf(profile.bio) }
  var emailHint by remember(profile.emailHint) { mutableStateOf(profile.emailHint) }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, StudioPurpleGlow.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
    ) {
      Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier
            .size(62.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(StudioPurpleGlow, StudioGoldBright))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(imageVector = Icons.Rounded.Person, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(32.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(name.ifBlank { "Biraj Creator" }, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
          Text(handle.ifBlank { "@birajstudio" }, style = MaterialTheme.typography.labelMedium, color = StudioGoldBright)
          Text(
            text = if (profile.isSignedIn) "Local Session Active" else "Signed-out Guest View",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    SettingsInputField(value = name, onValueChange = { name = it }, label = "Display Name", testTag = "profile_name_input")
    SettingsInputField(value = handle, onValueChange = { handle = it }, label = "Creator Handle", testTag = "profile_handle_input")
    SettingsInputField(value = emailHint, onValueChange = { emailHint = it }, label = "Contact / Account Label", testTag = "profile_email_input")
    SettingsInputField(value = bio, onValueChange = { bio = it }, label = "Creative Bio", minLines = 3, testTag = "profile_bio_input")

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Brush.horizontalGradient(listOf(StudioGoldBright, StudioGold, StudioOrange)))
        .clickable { onSaveProfile(name, handle, bio, emailHint) }
        .padding(vertical = 14.dp)
        .testTag("save_profile_button"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "Save Profile",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = StudioBlack,
      )
    }
  }
}

@Composable
fun AccountSettingsContent(
  profile: UserProfileData,
  onSignBackIn: () -> Unit,
  onOpenLogout: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SettingsInfoCard(
      title = "Account Mode",
      body = if (profile.isSignedIn) {
        "Active Local Profile (${profile.handle}). Cloud sync and remote account sign-in are not enabled in this offline-ready setup."
      } else {
        "Signed out — currently browsing in local guest mode."
      },
    )
    SettingsInfoCard(
      title = "Workspace Default",
      body = "Tools Dashboard with 100 AI tools, Local Room Library, and Studio gallery.",
    )
    if (!profile.isSignedIn) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange)))
          .clickable(onClick = onSignBackIn)
          .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text("Resume Local Creator Session", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = StudioBlack)
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(MaterialTheme.colorScheme.surface)
          .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
          .clickable(onClick = onOpenLogout)
          .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text("Log Out of Session", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.error)
      }
    }
  }
}

@Composable
fun AppearanceSettingsContent(
  themeMode: AppThemeMode,
  onSelectTheme: (AppThemeMode) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(
      text = "Choose how BIRAJ AI STUDIO looks across Settings and system bars.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    AppThemeMode.entries.forEach { mode ->
      val selected = mode == themeMode
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            if (selected) 1.5.dp else 1.dp,
            if (selected) StudioGoldBright else MaterialTheme.colorScheme.outline,
            RoundedCornerShape(18.dp),
          )
          .clip(RoundedCornerShape(18.dp))
          .clickable { onSelectTheme(mode) }
          .testTag("appearance_option_${mode.name.lowercase()}"),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Icon(
            imageVector = if (mode == AppThemeMode.DARK) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
            contentDescription = null,
            tint = if (selected) StudioGoldBright else StudioPurpleGlow,
            modifier = Modifier.size(24.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(mode.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
            Text(
              text = if (mode == AppThemeMode.DARK) "Luxury obsidian black with gold & purple glow" else "Crisp warm alabaster light surface with gold accents",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (selected) {
            Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = StudioSuccess)
          }
        }
      }
    }
  }
}

@Composable
fun LanguageSettingsContent(
  selectedLanguage: AppLanguage,
  onSelectLanguage: (AppLanguage) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(
      text = "Switch app display language between English and Nepali (नेपाली).",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    AppLanguage.entries.forEach { lang ->
      val selected = lang == selectedLanguage
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            if (selected) 1.5.dp else 1.dp,
            if (selected) StudioGoldBright else MaterialTheme.colorScheme.outline,
            RoundedCornerShape(18.dp),
          )
          .clip(RoundedCornerShape(18.dp))
          .clickable { onSelectLanguage(lang) }
          .testTag("language_option_${lang.code}"),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Language,
            contentDescription = null,
            tint = if (selected) StudioGoldBright else StudioPurpleGlow,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text("${lang.nativeLabel} (${lang.displayName})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
            Text("Locale code: ${lang.code}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          if (selected) {
            Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = StudioSuccess)
          }
        }
      }
    }
  }
}

@Composable
fun NotificationsSettingsContent(
  prefs: NotificationPrefs,
  onUpdate: (NotificationPrefs) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SettingsSwitchRow(
      title = "Generation Complete Alerts",
      subtitle = "Notify when image, video, or document tasks finish",
      checked = prefs.generationAlerts,
      onCheckedChange = { onUpdate(prefs.copy(generationAlerts = it)) },
      testTag = "notif_generation_switch",
    )
    SettingsSwitchRow(
      title = "Creative Studio Tips",
      subtitle = "Prompt inspiration & new tool highlights",
      checked = prefs.creativeTips,
      onCheckedChange = { onUpdate(prefs.copy(creativeTips = it)) },
      testTag = "notif_tips_switch",
    )
    SettingsSwitchRow(
      title = "Security & Session Alerts",
      subtitle = "Important privacy and configuration notices",
      checked = prefs.securityAlerts,
      onCheckedChange = { onUpdate(prefs.copy(securityAlerts = it)) },
      testTag = "notif_security_switch",
    )
    SettingsSwitchRow(
      title = "Sound Effects",
      subtitle = "Subtle audio chimes on export completion",
      checked = prefs.soundFeedback,
      onCheckedChange = { onUpdate(prefs.copy(soundFeedback = it)) },
      testTag = "notif_sound_switch",
    )
  }
}

@Composable
fun SettingsSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
          checkedThumbColor = StudioBlack,
          checkedTrackColor = StudioGoldBright,
          uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
          uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = Modifier.testTag(testTag),
      )
    }
  }
}

@Composable
fun SettingsInfoCard(title: String, body: String) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright)
      Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun SettingsInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  minLines: Int = 1,
  testTag: String,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    minLines = minLines,
    colors = OutlinedTextFieldDefaults.colors(
      focusedContainerColor = MaterialTheme.colorScheme.surface,
      unfocusedContainerColor = MaterialTheme.colorScheme.surface,
      focusedBorderColor = StudioGold,
      unfocusedBorderColor = MaterialTheme.colorScheme.outline,
      focusedLabelColor = StudioGoldBright,
      focusedTextColor = MaterialTheme.colorScheme.onSurface,
      unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    ),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag),
  )
}
