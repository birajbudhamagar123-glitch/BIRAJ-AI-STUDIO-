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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.SettingsPreferences
import com.example.model.ApiConnectionStatus
import com.example.model.PrivacyPrefs
import com.example.model.SettingsCatalog
import com.example.model.StorageStats
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess

@Composable
fun PrivacySecuritySettingsContent(
  privacy: PrivacyPrefs,
  onUpdate: (PrivacyPrefs) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SettingsSwitchRow(
      title = "Strip Location Metadata on Export",
      subtitle = "Remove sensitive EXIF tags when saving images",
      checked = privacy.stripExportMetadata,
      onCheckedChange = { onUpdate(privacy.copy(stripExportMetadata = it)) },
      testTag = "priv_strip_meta_switch",
    )
    SettingsSwitchRow(
      title = "App Lock Preference",
      subtitle = "Require local confirmation before accessing saved exports",
      checked = privacy.appLockEnabled,
      onCheckedChange = { onUpdate(privacy.copy(appLockEnabled = it)) },
      testTag = "priv_app_lock_switch",
    )
    SettingsSwitchRow(
      title = "Opt Out of Usage Analytics",
      subtitle = "Keep creative activity strictly private on device",
      checked = privacy.analyticsOptOut,
      onCheckedChange = { onUpdate(privacy.copy(analyticsOptOut = it)) },
      testTag = "priv_analytics_switch",
    )
    SettingsSwitchRow(
      title = "Safe Content Filter",
      subtitle = "Filter inappropriate prompts before submission",
      checked = privacy.safeContentFilter,
      onCheckedChange = { onUpdate(privacy.copy(safeContentFilter = it)) },
      testTag = "priv_safe_filter_switch",
    )
    SettingsInfoCard(
      title = "Zero Key Exposure Guarantee",
      body = "API credentials and secrets are never rendered in UI inputs or logs.",
    )
  }
}

@Composable
fun AiApiSettingsContent(
  status: ApiConnectionStatus,
  preferDemoFallback: Boolean,
  isTesting: Boolean,
  onToggleDemoFallback: (Boolean) -> Unit,
  onTestConnection: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier
        .fillMaxWidth()
        .border(
          1.5.dp,
          if (status.isLiveConnected) StudioSuccess else StudioGold.copy(alpha = 0.6f),
          RoundedCornerShape(20.dp),
        )
        .testTag("api_connection_status_card"),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = if (status.isLiveConnected) Icons.Outlined.CloudQueue else Icons.Outlined.CloudOff,
            contentDescription = null,
            tint = if (status.isLiveConnected) StudioSuccess else StudioGoldBright,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(status.providerLabel, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
            Text(
              text = status.statusLabel,
              style = MaterialTheme.typography.labelMedium,
              color = if (status.isLiveConnected) StudioSuccess else StudioGoldBright,
            )
          }
        }
        Text(
          text = status.credentialHandlingNote,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    SettingsSwitchRow(
      title = "Demo Mode Fallback (${status.demoModeLabel})",
      subtitle = "Allow safe demo previews whenever live cloud AI is not connected",
      checked = preferDemoFallback,
      onCheckedChange = onToggleDemoFallback,
      testTag = "api_demo_fallback_switch",
    )

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 50.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(Brush.horizontalGradient(listOf(StudioPurpleGlow, StudioGold)))
        .clickable(enabled = !isTesting, onClick = onTestConnection)
        .padding(vertical = 12.dp)
        .testTag("api_test_connection_button"),
      contentAlignment = Alignment.Center,
    ) {
      if (isTesting) {
        CircularProgressIndicator(color = StudioBlack, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
      } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(imageVector = Icons.Outlined.Security, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(18.dp))
          Text("Check Connection Status", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = StudioBlack)
        }
      }
    }
  }
}

@Composable
fun StorageManagementContent(
  stats: StorageStats,
  isRefreshing: Boolean,
  onClearCache: () -> Unit,
  onRefresh: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp)),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Device Storage Usage", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
        StorageStatRow("App Temporary Cache", SettingsPreferences.formatBytes(stats.cacheBytes))
        StorageStatRow("Saved Library Media", SettingsPreferences.formatBytes(stats.mediaBytes))
        StorageStatRow("Local Library Database", SettingsPreferences.formatBytes(stats.databaseBytes))
        Spacer(modifier = Modifier.height(2.dp))
        StorageStatRow("Total Studio Footprint", SettingsPreferences.formatBytes(stats.totalBytes), highlight = true)
      }
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 50.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange)))
        .clickable(onClick = onClearCache)
        .padding(vertical = 12.dp)
        .testTag("clear_cache_button"),
      contentAlignment = Alignment.Center,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(imageVector = Icons.Outlined.CleaningServices, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(18.dp))
        Text(stringResource(R.string.settings_clear_cache), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = StudioBlack)
      }
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
        .clickable(enabled = !isRefreshing, onClick = onRefresh)
        .padding(vertical = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(if (isRefreshing) "Refreshing…" else "Recalculate Storage", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
  }
}

@Composable
private fun StorageStatRow(label: String, value: String, highlight: Boolean = false) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = if (highlight) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = if (highlight) StudioGoldBright else MaterialTheme.colorScheme.onSurface)
  }
}

@Composable
fun HelpSupportContent() {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SettingsCatalog.faqs.forEachIndexed { idx, faq ->
      var expanded by remember { mutableStateOf(idx == 0) }
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
          .clip(RoundedCornerShape(16.dp))
          .clickable { expanded = !expanded },
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(faq.question, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            Icon(imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null, tint = StudioGoldBright)
          }
          if (expanded) {
            Text(faq.answer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }
    SettingsInfoCard(
      title = "Support Contact",
      body = "Need assistance with BIRAJ AI STUDIO? Reach creator support via your configured app support portal.",
    )
  }
}

@Composable
fun AboutStudioContent() {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SettingsInfoCard(
      title = "BIRAJ AI STUDIO",
      body = "Version ${BuildConfig.VERSION_NAME} · All-in-one creative studio featuring Library, AI Studio, 100 Creative Tools, Premium Access, and Settings.",
    )
    SettingsInfoCard(
      title = "Honest Demo & Verification Policy",
      body = "Demo Mode previews are always clearly labeled and never presented as live AI inference or verified billing transactions.",
    )
  }
}

@Composable
fun LogoutConfirmationDialog(
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    title = { Text(stringResource(R.string.settings_logout_confirm_title), fontWeight = FontWeight.Bold) },
    text = { Text(stringResource(R.string.settings_logout_confirm_msg)) },
    confirmButton = {
      TextButton(onClick = onConfirm, modifier = Modifier.testTag("logout_confirm_button")) {
        Text(stringResource(R.string.settings_logout_confirm_btn), color = StudioDanger, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.delete_dialog_cancel), color = MaterialTheme.colorScheme.onSurface)
      }
    },
  )
}
