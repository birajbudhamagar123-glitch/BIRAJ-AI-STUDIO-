package com.example.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.SettingsPreferences
import com.example.model.AppThemeMode
import com.example.model.SettingsSubScreen
import com.example.ui.commerce.AdminDashboardScreen
import com.example.ui.commerce.CommerceUiState
import com.example.ui.commerce.CommerceViewModel
import com.example.ui.commerce.PurchaseHistoryScreen
import com.example.ui.commerce.StoreNavigationCardsSection
import com.example.ui.commerce.TokenStoreScreen
import com.example.ui.commerce.ToolAccessStoreScreen
import com.example.ui.commerce.UserDashboardScreen
import com.example.ui.premium.PremiumScreen
import com.example.ui.settings.components.AboutStudioContent
import com.example.ui.settings.components.AccountSettingsContent
import com.example.ui.settings.components.AiApiSettingsContent
import com.example.ui.settings.components.AppearanceSettingsContent
import com.example.ui.settings.components.HelpSupportContent
import com.example.ui.settings.components.LanguageSettingsContent
import com.example.ui.settings.components.LogoutConfirmationDialog
import com.example.ui.settings.components.NotificationsSettingsContent
import com.example.ui.settings.components.PrivacySecuritySettingsContent
import com.example.ui.settings.components.ProfileSettingsContent
import com.example.ui.settings.components.StorageManagementContent
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow

@Composable
fun SettingsScreen(
  viewModel: SettingsViewModel = viewModel(),
  commerceViewModel: CommerceViewModel = viewModel(),
  onOpenToolFromStore: (com.example.model.CreativeToolSpec) -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val commerceState by commerceViewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.effects.collect { effect ->
      when (effect) {
        is SettingsEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
      }
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = {
      SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = MaterialTheme.colorScheme.surfaceVariant,
          contentColor = MaterialTheme.colorScheme.onSurface,
          actionColor = StudioGoldBright,
          shape = RoundedCornerShape(14.dp),
        )
      }
    },
  ) { innerPadding ->
    AnimatedContent(
      targetState = uiState.currentSubScreen,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      modifier = Modifier
        .fillMaxSize()
        .padding(bottom = innerPadding.calculateBottomPadding()),
      label = "settingsNavigation",
    ) { screen ->
      if (screen == SettingsSubScreen.MAIN) {
        SettingsDashboard(
          uiState = uiState,
          commerceState = commerceState,
          onOpenSubScreen = viewModel::openSubScreen,
          onToggleDarkMode = viewModel::toggleDarkMode,
          onOpenLogout = viewModel::openLogoutDialog,
        )
      } else if (screen == SettingsSubScreen.USER_DASHBOARD) {
        UserDashboardScreen(
          uiState = commerceState,
          onBack = viewModel::navigateBackToMain,
          onOpenTokenStore = { viewModel.openSubScreen(SettingsSubScreen.TOKEN_MENU) },
          onOpenToolAccessStore = { viewModel.openSubScreen(SettingsSubScreen.TOOL_ACCESS_MENU) },
          onOpenPurchaseHistory = { viewModel.openSubScreen(SettingsSubScreen.PURCHASE_HISTORY) },
          onOpenTool = onOpenToolFromStore,
        )
      } else if (screen == SettingsSubScreen.TOKEN_MENU) {
        TokenStoreScreen(
          uiState = commerceState,
          isDemoPreview = false,
          onBack = viewModel::navigateBackToMain,
          onSelectTab = commerceViewModel::selectTokenTab,
          onBuyPackage = commerceViewModel::startTokenPackageCheckout,
          onVerifyPendingOrder = { id -> commerceViewModel.verifyPendingOrderWithBackend(id, isTokenOrder = true) },
        )
      } else if (screen == SettingsSubScreen.TOOL_ACCESS_MENU) {
        ToolAccessStoreScreen(
          uiState = commerceState,
          onBack = viewModel::navigateBackToMain,
          onSelectTab = commerceViewModel::selectToolTab,
          onBuyPlan = commerceViewModel::startToolAccessCheckout,
          onVerifyPendingOrder = { id -> commerceViewModel.verifyPendingOrderWithBackend(id, isTokenOrder = false) },
          onOpenUnlockedTool = onOpenToolFromStore,
        )
      } else if (screen == SettingsSubScreen.PURCHASE_HISTORY) {
        PurchaseHistoryScreen(
          uiState = commerceState,
          onBack = viewModel::navigateBackToMain,
          onVerifyPendingOrder = commerceViewModel::verifyPendingOrderWithBackend,
        )
      } else if (screen == SettingsSubScreen.ADMIN_CONTROL) {
        AdminDashboardScreen(
          uiState = commerceState,
          onBack = viewModel::navigateBackToMain,
          onSelectTab = commerceViewModel::selectAdminTab,
          onAuthenticateAdmin = commerceViewModel::authenticateAdmin,
          onSignOutAdmin = commerceViewModel::signOutAdmin,
          onApproveTokenOrder = commerceViewModel::adminApproveTokenOrder,
          onRejectTokenOrder = commerceViewModel::adminRejectTokenOrder,
          onApproveToolOrder = commerceViewModel::adminApproveToolOrder,
          onRejectToolOrder = commerceViewModel::adminRejectToolOrder,
          onAdjustUserTokens = commerceViewModel::adminAdjustUserTokens,
          onRevokeEntitlement = commerceViewModel::adminRevokeEntitlement,
          onSaveTokenOverride = commerceViewModel::adminSaveTokenOverride,
          onResetTokenOverride = commerceViewModel::adminResetTokenOverride,
          onSaveToolPlanOverride = commerceViewModel::adminSaveToolPlanOverride,
          onResetToolPlanOverride = commerceViewModel::adminResetToolPlanOverride,
        )
      } else if (screen == SettingsSubScreen.PREMIUM_ACCESS) {
        BackHandler(onBack = viewModel::navigateBackToMain)
        Box(modifier = Modifier.fillMaxSize()) {
          PremiumScreen()
          IconButton(
            onClick = viewModel::navigateBackToMain,
            modifier = Modifier
              .statusBarsPadding()
              .padding(start = 12.dp, top = 8.dp)
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
              .border(1.dp, StudioGold.copy(alpha = 0.5f), CircleShape)
              .testTag("settings_premium_back"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back to Settings",
              tint = StudioGoldBright,
            )
          }
        }
      } else {
        BackHandler(onBack = viewModel::navigateBackToMain)
        SettingsDetailScaffold(
          title = subScreenTitle(screen),
          onBack = viewModel::navigateBackToMain,
        ) {
          when (screen) {
            SettingsSubScreen.PROFILE -> ProfileSettingsContent(
              profile = uiState.profile,
              onSaveProfile = viewModel::saveProfile,
            )
            SettingsSubScreen.ACCOUNT -> AccountSettingsContent(
              profile = uiState.profile,
              onSignBackIn = viewModel::signBackInLocal,
              onOpenLogout = viewModel::openLogoutDialog,
            )
            SettingsSubScreen.APPEARANCE -> AppearanceSettingsContent(
              themeMode = uiState.themeMode,
              onSelectTheme = viewModel::setThemeMode,
            )
            SettingsSubScreen.LANGUAGE -> LanguageSettingsContent(
              selectedLanguage = uiState.language,
              onSelectLanguage = viewModel::setLanguage,
            )
            SettingsSubScreen.NOTIFICATIONS -> NotificationsSettingsContent(
              prefs = uiState.notifications,
              onUpdate = viewModel::updateNotificationPrefs,
            )
            SettingsSubScreen.PRIVACY_SECURITY -> PrivacySecuritySettingsContent(
              privacy = uiState.privacy,
              onUpdate = viewModel::updatePrivacyPrefs,
            )
            SettingsSubScreen.AI_API -> AiApiSettingsContent(
              status = uiState.apiStatus,
              preferDemoFallback = uiState.preferDemoFallback,
              isTesting = uiState.isTestingApi,
              onToggleDemoFallback = viewModel::setPreferDemoFallback,
              onTestConnection = viewModel::refreshApiStatus,
            )
            SettingsSubScreen.STORAGE -> StorageManagementContent(
              stats = uiState.storageStats,
              isRefreshing = uiState.isRefreshingStorage,
              onClearCache = viewModel::clearCache,
              onRefresh = viewModel::refreshStorageStats,
            )
            SettingsSubScreen.HELP_SUPPORT -> HelpSupportContent()
            SettingsSubScreen.ABOUT -> AboutStudioContent()
            SettingsSubScreen.MAIN,
            SettingsSubScreen.PREMIUM_ACCESS,
            SettingsSubScreen.USER_DASHBOARD,
            SettingsSubScreen.TOKEN_MENU,
            SettingsSubScreen.TOOL_ACCESS_MENU,
            SettingsSubScreen.PURCHASE_HISTORY,
            SettingsSubScreen.ADMIN_CONTROL -> Unit
          }
        }
      }
    }
  }

  if (uiState.showLogoutDialog) {
    LogoutConfirmationDialog(
      onConfirm = viewModel::confirmLogout,
      onDismiss = viewModel::dismissLogoutDialog,
    )
  }
}

@Composable
private fun SettingsDashboard(
  uiState: SettingsUiState,
  commerceState: CommerceUiState,
  onOpenSubScreen: (SettingsSubScreen) -> Unit,
  onToggleDarkMode: (Boolean) -> Unit,
  onOpenLogout: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(StudioPurpleGlow.copy(alpha = 0.22f), StudioGold.copy(alpha = 0.08f), Color.Transparent),
            center = Offset(size.width * 0.8f, size.height * 0.08f),
            radius = size.maxDimension * 0.6f,
          ),
          radius = size.maxDimension * 0.6f,
          center = Offset(size.width * 0.8f, size.height * 0.08f),
        )
      }
      .statusBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 860.dp)
        .fillMaxSize()
        .testTag("settings_screen"),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "settings_header") {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange))),
              contentAlignment = Alignment.Center,
            ) {
              Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(18.dp))
            }
            Text(
              text = stringResource(R.string.studio_brand_name),
              style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold),
              color = StudioGold,
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(text = stringResource(R.string.settings_title), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
          Text(text = stringResource(R.string.settings_subtitle), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }

      // Hero "Go Unlimited / Premium Access" Card inspired by uploaded UI
      item(key = "go_unlimited_hero") {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, Brush.linearGradient(listOf(StudioPurpleGlow, StudioGoldBright)), RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .clickable { onOpenSubScreen(SettingsSubScreen.PREMIUM_ACCESS) }
            .testTag("settings_go_unlimited_card"),
        ) {
          Row(
            modifier = Modifier
              .background(
                Brush.horizontalGradient(
                  listOf(StudioPurpleGlow.copy(alpha = 0.25f), StudioGold.copy(alpha = 0.14f), Color.Transparent),
                ),
              )
              .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = stringResource(R.string.settings_go_unlimited),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.settings_go_unlimited_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange))),
              contentAlignment = Alignment.Center,
            ) {
              Icon(imageVector = Icons.Rounded.WorkspacePremium, contentDescription = "Premium Access", tint = StudioBlack)
            }
          }
        }
      }

      // Separate Navigation Cards: Creator Dashboard, TOKEN MENU, TOOL ACCESS MENU, Purchase History & Admin Dashboard
      item(key = "commerce_navigation_cards") {
        StoreNavigationCardsSection(
          commerceState = commerceState,
          onOpenUserDashboard = { onOpenSubScreen(SettingsSubScreen.USER_DASHBOARD) },
          onOpenTokenMenu = { onOpenSubScreen(SettingsSubScreen.TOKEN_MENU) },
          onOpenToolAccessMenu = { onOpenSubScreen(SettingsSubScreen.TOOL_ACCESS_MENU) },
          onOpenPurchaseHistory = { onOpenSubScreen(SettingsSubScreen.PURCHASE_HISTORY) },
          onOpenAdminControl = { onOpenSubScreen(SettingsSubScreen.ADMIN_CONTROL) },
        )
      }

      // 1-2. Profile & Account
      item(key = "item_profile") {
        SettingsItemCard(
          title = stringResource(R.string.settings_my_profile),
          subtitle = "${uiState.profile.displayName} · ${uiState.profile.handle}",
          icon = Icons.Outlined.Person,
          onClick = { onOpenSubScreen(SettingsSubScreen.PROFILE) },
          testTag = "settings_item_profile",
        )
      }
      item(key = "item_account") {
        SettingsItemCard(
          title = stringResource(R.string.settings_account),
          subtitle = if (uiState.profile.isSignedIn) "Active local session" else "Signed out guest mode",
          icon = Icons.Outlined.ManageAccounts,
          onClick = { onOpenSubScreen(SettingsSubScreen.ACCOUNT) },
          testTag = "settings_item_account",
        )
      }

      // 3. Appearance (clickable + quick Dark/Light toggle)
      item(key = "item_appearance") {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpenSubScreen(SettingsSubScreen.APPEARANCE) }
            .testTag("settings_item_appearance"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 64.dp)
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SettingsIconBox(Icons.Outlined.DarkMode)
            Column(modifier = Modifier.weight(1f)) {
              Text(stringResource(R.string.settings_appearance), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
              Text(uiState.themeMode.label, style = MaterialTheme.typography.labelSmall, color = StudioGoldBright)
            }
            Switch(
              checked = uiState.themeMode == AppThemeMode.DARK,
              onCheckedChange = onToggleDarkMode,
              colors = SwitchDefaults.colors(
                checkedThumbColor = StudioBlack,
                checkedTrackColor = StudioGoldBright,
              ),
              modifier = Modifier.testTag("settings_quick_dark_mode_switch"),
            )
          }
        }
      }

      // 4. Language (Nepali / English)
      item(key = "item_language") {
        SettingsItemCard(
          title = stringResource(R.string.settings_language),
          subtitle = "${uiState.language.nativeLabel} (${uiState.language.displayName})",
          icon = Icons.Outlined.Language,
          onClick = { onOpenSubScreen(SettingsSubScreen.LANGUAGE) },
          testTag = "settings_item_language",
        )
      }

      // 5. Notifications
      item(key = "item_notifications") {
        SettingsItemCard(
          title = stringResource(R.string.settings_notifications),
          subtitle = if (uiState.notifications.generationAlerts) "Generation alerts enabled" else "Alerts muted",
          icon = Icons.Outlined.Notifications,
          onClick = { onOpenSubScreen(SettingsSubScreen.NOTIFICATIONS) },
          testTag = "settings_item_notifications",
        )
      }

      // 6. Privacy & Security
      item(key = "item_privacy") {
        SettingsItemCard(
          title = stringResource(R.string.settings_privacy_security),
          subtitle = "Metadata protection, safe filter & local lock",
          icon = Icons.Outlined.Security,
          onClick = { onOpenSubScreen(SettingsSubScreen.PRIVACY_SECURITY) },
          testTag = "settings_item_privacy",
        )
      }

      // 7. AI API Settings
      item(key = "item_api") {
        SettingsItemCard(
          title = stringResource(R.string.settings_ai_api),
          subtitle = uiState.apiStatus.statusLabel,
          icon = Icons.Outlined.CloudSync,
          onClick = { onOpenSubScreen(SettingsSubScreen.AI_API) },
          testTag = "settings_item_api",
        )
      }

      // 8. Storage Management
      item(key = "item_storage") {
        SettingsItemCard(
          title = stringResource(R.string.settings_storage),
          subtitle = "Used on device: ${SettingsPreferences.formatBytes(uiState.storageStats.totalBytes)}",
          icon = Icons.Outlined.Storage,
          onClick = { onOpenSubScreen(SettingsSubScreen.STORAGE) },
          testTag = "settings_item_storage",
        )
      }

      // 9. Help & Support
      item(key = "item_help") {
        SettingsItemCard(
          title = stringResource(R.string.settings_help_support),
          subtitle = "FAQs & creator assistance",
          icon = Icons.AutoMirrored.Rounded.HelpOutline,
          onClick = { onOpenSubScreen(SettingsSubScreen.HELP_SUPPORT) },
          testTag = "settings_item_help",
        )
      }

      // 10. About BIRAJ AI STUDIO
      item(key = "item_about") {
        SettingsItemCard(
          title = stringResource(R.string.settings_about),
          subtitle = "App info & transparency details",
          icon = Icons.Outlined.Info,
          onClick = { onOpenSubScreen(SettingsSubScreen.ABOUT) },
          testTag = "settings_item_about",
        )
      }

      // 11. Premium Access Navigation
      item(key = "item_premium") {
        SettingsItemCard(
          title = stringResource(R.string.settings_premium_access),
          subtitle = "Plans, credits, comparison & billing",
          icon = Icons.Rounded.WorkspacePremium,
          onClick = { onOpenSubScreen(SettingsSubScreen.PREMIUM_ACCESS) },
          testTag = "settings_item_premium",
        )
      }

      // 12. Log Out with confirmation
      item(key = "item_logout") {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = StudioDanger.copy(alpha = 0.1f),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, StudioDanger.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenLogout)
            .testTag("settings_item_logout"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 58.dp)
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = StudioDanger)
            Text(
              text = stringResource(R.string.settings_logout),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = StudioDanger,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsItemCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 64.dp)
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SettingsIconBox(icon)
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SettingsIconBox(icon: ImageVector) {
  Box(
    modifier = Modifier
      .size(40.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(
        Brush.linearGradient(listOf(StudioPurpleGlow.copy(alpha = 0.25f), StudioGold.copy(alpha = 0.2f))),
      )
      .border(1.dp, StudioPurpleGlow.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = StudioGoldBright, modifier = Modifier.size(20.dp))
  }
}

@Composable
private fun SettingsDetailScaffold(
  title: String,
  onBack: () -> Unit,
  content: @Composable () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 760.dp)
        .fillMaxSize(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .testTag("settings_detail_back"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
      ) {
        item {
          content()
          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    }
  }
}

@Composable
private fun subScreenTitle(screen: SettingsSubScreen): String =
  when (screen) {
    SettingsSubScreen.PROFILE -> stringResource(R.string.settings_my_profile)
    SettingsSubScreen.ACCOUNT -> stringResource(R.string.settings_account)
    SettingsSubScreen.APPEARANCE -> stringResource(R.string.settings_appearance)
    SettingsSubScreen.LANGUAGE -> stringResource(R.string.settings_language)
    SettingsSubScreen.NOTIFICATIONS -> stringResource(R.string.settings_notifications)
    SettingsSubScreen.PRIVACY_SECURITY -> stringResource(R.string.settings_privacy_security)
    SettingsSubScreen.AI_API -> stringResource(R.string.settings_ai_api)
    SettingsSubScreen.STORAGE -> stringResource(R.string.settings_storage)
    SettingsSubScreen.HELP_SUPPORT -> stringResource(R.string.settings_help_support)
    SettingsSubScreen.ABOUT -> stringResource(R.string.settings_about)
    SettingsSubScreen.PREMIUM_ACCESS -> stringResource(R.string.settings_premium_access)
    SettingsSubScreen.USER_DASHBOARD -> "User Dashboard"
    SettingsSubScreen.TOKEN_MENU -> "Token Store"
    SettingsSubScreen.TOOL_ACCESS_MENU -> "Tool Unlock Store"
    SettingsSubScreen.PURCHASE_HISTORY -> "Purchase History"
    SettingsSubScreen.ADMIN_CONTROL -> "Admin Dashboard"
    SettingsSubScreen.MAIN -> stringResource(R.string.settings_title)
  }
