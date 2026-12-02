package com.example

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppThemeMode
import com.example.model.SettingsSubScreen
import com.example.ui.commerce.CommerceEffect
import com.example.ui.commerce.CommerceViewModel
import com.example.ui.commerce.PaymentVerificationDialog
import com.example.ui.commerce.PurchaseHistoryScreen
import com.example.ui.commerce.TokenStoreScreen
import com.example.ui.commerce.ToolAccessStoreScreen
import com.example.ui.commerce.UserDashboardScreen
import com.example.ui.components.AppNotificationBus
import com.example.ui.components.AppNotificationType
import com.example.ui.components.GlobalLoadingOverlay
import com.example.ui.components.GlobalNotificationSnackbarHost
import com.example.ui.library.LibraryScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import com.example.ui.studio.StudioScreen
import com.example.ui.theme.BirajAiStudioTheme
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.tools.ToolsScreen
import com.example.ui.tools.ToolsViewModel
import java.util.Locale

private enum class AppDestination {
  LIBRARY,
  STUDIO,
  TOOLS,
  SETTINGS,
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      val settingsViewModel: SettingsViewModel = viewModel()
      val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
      val isDark = settingsState.themeMode == AppThemeMode.DARK

      val activityContext = this@MainActivity
      val localizedContext = remember(settingsState.language) {
        val locale = Locale.forLanguageTag(settingsState.language.code)
        Locale.setDefault(locale)
        val config = Configuration(activityContext.resources.configuration).apply {
          setLocale(locale)
        }
        val configCtx = activityContext.createConfigurationContext(config)
        LocalizedActivityContext(activityBase = activityContext, localized = configCtx)
      }

      var currentDestination by rememberSaveable { mutableStateOf(AppDestination.SETTINGS) }
      var overlayStoreRoute by rememberSaveable { mutableStateOf<String?>(null) }

      val isSettingsLightSupported = overlayStoreRoute == null &&
        currentDestination == AppDestination.SETTINGS &&
        settingsState.currentSubScreen !in setOf(
          SettingsSubScreen.PREMIUM_ACCESS,
          SettingsSubScreen.USER_DASHBOARD,
          SettingsSubScreen.TOKEN_MENU,
          SettingsSubScreen.TOOL_ACCESS_MENU,
          SettingsSubScreen.PURCHASE_HISTORY,
          SettingsSubScreen.ADMIN_CONTROL,
        )
      val effectiveDarkSurface = isDark || !isSettingsLightSupported

      LaunchedEffect(effectiveDarkSurface) {
        val barStyle = if (effectiveDarkSurface) {
          SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
          SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(
          statusBarStyle = barStyle,
          navigationBarStyle = barStyle,
        )
      }

      CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalActivityResultRegistryOwner provides this@MainActivity,
        LocalOnBackPressedDispatcherOwner provides this@MainActivity,
        LocalLifecycleOwner provides this@MainActivity,
        LocalViewModelStoreOwner provides this@MainActivity,
      ) {
        BirajAiStudioTheme(darkTheme = effectiveDarkSurface) {
          BirajStudioAppRoot(
            settingsViewModel = settingsViewModel,
            currentDestination = currentDestination,
            overlayStoreRoute = overlayStoreRoute,
            onSelectDestination = { destination ->
              overlayStoreRoute = null
              currentDestination = destination
            },
            onOpenOverlayStore = { route -> overlayStoreRoute = route },
          )
        }
      }
    }
  }
}

private class LocalizedActivityContext(
  activityBase: Context,
  private val localized: Context,
) : ContextWrapper(activityBase) {
  override fun getResources(): Resources = localized.resources
  override fun getAssets(): AssetManager = localized.assets
}

@Composable
private fun BirajStudioAppRoot(
  settingsViewModel: SettingsViewModel,
  currentDestination: AppDestination,
  overlayStoreRoute: String?,
  onSelectDestination: (AppDestination) -> Unit,
  onOpenOverlayStore: (String?) -> Unit,
) {
  val commerceViewModel: CommerceViewModel = viewModel()
  val toolsViewModel: ToolsViewModel = viewModel()
  val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
  val commerceState by commerceViewModel.uiState.collectAsStateWithLifecycle()

  val globalSnackbarHostState = remember { SnackbarHostState() }
  var latestNotificationType by remember { mutableStateOf(AppNotificationType.INFO) }

  LaunchedEffect(settingsState.profile) {
    commerceViewModel.syncUserProfile(settingsState.profile)
  }

  LaunchedEffect(Unit) {
    AppNotificationBus.events.collect { event ->
      latestNotificationType = event.type
      globalSnackbarHostState.currentSnackbarData?.dismiss()
      globalSnackbarHostState.showSnackbar(message = event.message)
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background),
    ) {
      Box(modifier = Modifier.weight(1f)) {
        when (overlayStoreRoute) {
          "TOKEN_MENU" -> TokenStoreScreen(
            uiState = commerceState,
            isDemoPreview = false,
            onBack = { onOpenOverlayStore(null) },
            onSelectTab = commerceViewModel::selectTokenTab,
            onBuyPackage = commerceViewModel::startTokenPackageCheckout,
            onVerifyPendingOrder = { id -> commerceViewModel.verifyPendingOrderWithBackend(id, isTokenOrder = true) },
          )
          "TOOL_ACCESS_MENU" -> ToolAccessStoreScreen(
            uiState = commerceState,
            onBack = { onOpenOverlayStore(null) },
            onSelectTab = commerceViewModel::selectToolTab,
            onBuyPlan = commerceViewModel::startToolAccessCheckout,
            onVerifyPendingOrder = { id -> commerceViewModel.verifyPendingOrderWithBackend(id, isTokenOrder = false) },
            onOpenUnlockedTool = { tool ->
              onSelectDestination(AppDestination.TOOLS)
              toolsViewModel.openTool(tool)
            },
          )
          "PURCHASE_HISTORY" -> PurchaseHistoryScreen(
            uiState = commerceState,
            onBack = { onOpenOverlayStore(null) },
            onVerifyPendingOrder = commerceViewModel::verifyPendingOrderWithBackend,
          )
          "USER_DASHBOARD" -> UserDashboardScreen(
            uiState = commerceState,
            onBack = { onOpenOverlayStore(null) },
            onOpenTokenStore = { onOpenOverlayStore("TOKEN_MENU") },
            onOpenToolAccessStore = { onOpenOverlayStore("TOOL_ACCESS_MENU") },
            onOpenPurchaseHistory = { onOpenOverlayStore("PURCHASE_HISTORY") },
            onOpenTool = { tool ->
              onOpenOverlayStore(null)
              onSelectDestination(AppDestination.TOOLS)
              toolsViewModel.openTool(tool)
            },
          )
          else -> when (currentDestination) {
            AppDestination.LIBRARY -> LibraryScreen()
            AppDestination.STUDIO -> StudioScreen()
            AppDestination.TOOLS -> ToolsScreen(
              viewModel = toolsViewModel,
              commerceState = commerceState,
              onOpenTokenMenu = { onOpenOverlayStore("TOKEN_MENU") },
              onOpenToolAccessMenu = { onOpenOverlayStore("TOOL_ACCESS_MENU") },
            )
            AppDestination.SETTINGS -> SettingsScreen(
              viewModel = settingsViewModel,
              commerceViewModel = commerceViewModel,
              onOpenToolFromStore = { tool ->
                settingsViewModel.navigateBackToMain()
                onSelectDestination(AppDestination.TOOLS)
                toolsViewModel.openTool(tool)
              },
            )
          }
        }
      }

      StudioBottomNavigationBar(
        currentDestination = currentDestination,
        onSelectDestination = onSelectDestination,
      )
    }

    GlobalNotificationSnackbarHost(
      hostState = globalSnackbarHostState,
      currentType = latestNotificationType,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(bottom = 80.dp, start = 16.dp, end = 16.dp),
    )

    commerceState.checkoutTarget?.let { target ->
      PaymentVerificationDialog(
        target = target,
        dialogState = commerceState.paymentDialogState,
        isBackendConfigured = commerceState.isPaymentBackendConfigured,
        errorMessage = commerceState.submissionError,
        onDismiss = commerceViewModel::dismissCheckoutSheet,
        onSubmit = commerceViewModel::submitPendingPurchase,
        onVerifyStatus = commerceViewModel::verifyPendingOrderWithBackend,
        onRetry = commerceViewModel::retryCheckoutSubmission,
      )
    }

    GlobalLoadingOverlay(
      visible = commerceState.isGlobalLoading,
      title = commerceState.loadingTitle,
      subtitle = commerceState.loadingSubtitle,
    )
  }
}

@Composable
private fun StudioBottomNavigationBar(
  currentDestination: AppDestination,
  onSelectDestination: (AppDestination) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 10.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BottomNavItem(
        label = stringResource(R.string.nav_library),
        selectedIcon = Icons.Rounded.PhotoLibrary,
        unselectedIcon = Icons.Outlined.PhotoLibrary,
        selected = currentDestination == AppDestination.LIBRARY,
        onClick = { onSelectDestination(AppDestination.LIBRARY) },
        modifier = Modifier
          .weight(1f)
          .testTag("bottom_nav_library"),
      )

      BottomNavItem(
        label = stringResource(R.string.nav_studio),
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        selected = currentDestination == AppDestination.STUDIO,
        onClick = { onSelectDestination(AppDestination.STUDIO) },
        modifier = Modifier
          .weight(1f)
          .testTag("bottom_nav_studio"),
      )

      BottomNavItem(
        label = stringResource(R.string.nav_tools),
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        selected = currentDestination == AppDestination.TOOLS,
        onClick = { onSelectDestination(AppDestination.TOOLS) },
        modifier = Modifier
          .weight(1f)
          .testTag("bottom_nav_tools"),
      )

      BottomNavItem(
        label = stringResource(R.string.nav_settings),
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        selected = currentDestination == AppDestination.SETTINGS,
        onClick = { onSelectDestination(AppDestination.SETTINGS) },
        modifier = Modifier
          .weight(1f)
          .testTag("bottom_nav_settings"),
      )
    }
  }
}

@Composable
private fun BottomNavItem(
  label: String,
  selectedIcon: ImageVector,
  unselectedIcon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(50))
      .then(
        if (selected) {
          Modifier.background(
            Brush.horizontalGradient(colors = listOf(StudioGoldBright, StudioGold, StudioOrange)),
          )
        } else {
          Modifier
        },
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 8.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = if (selected) selectedIcon else unselectedIcon,
        contentDescription = label,
        tint = if (selected) StudioBlack else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        ),
        color = if (selected) StudioBlack else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
