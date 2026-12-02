package com.example.ui.commerce

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PaymentVerificationStatus
import com.example.model.TokenCatalog
import com.example.model.TokenPackageSpec
import com.example.model.TokenTier
import com.example.model.ToolAccessCategoryTier
import com.example.model.ToolAccessDurationUnit
import com.example.model.ToolAccessPlanSpec
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun AdminDashboardScreen(
  uiState: CommerceUiState = CommerceUiState(),
  onBack: () -> Unit = {},
  onSelectTab: (AdminMenuTab) -> Unit = {},
  onAuthenticateAdmin: (String) -> Unit = {},
  onSignOutAdmin: () -> Unit = {},
  onApproveTokenOrder: (String) -> Unit = {},
  onRejectTokenOrder: (String, String) -> Unit = { _, _ -> },
  onApproveToolOrder: (String) -> Unit = {},
  onRejectToolOrder: (String, String) -> Unit = { _, _ -> },
  onAdjustUserTokens: (Long, Boolean?) -> Unit = { _, _ -> },
  onRevokeEntitlement: (String) -> Unit = {},
  onSaveTokenOverride: (TokenTier, Long, String, Long, String) -> Unit = { _, _, _, _, _ -> },
  onResetTokenOverride: (TokenTier) -> Unit = {},
  onSaveToolPlanOverride: (ToolAccessPlanSpec, String, Int, ToolAccessDurationUnit, Long, Int) -> Unit = { _, _, _, _, _, _ -> },
  onResetToolPlanOverride: (String) -> Unit = {},
) {
  BackHandler(onBack = onBack)
  var entered by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { entered = true }
  var adminCredentialInput by remember { mutableStateOf("") }
  var editingTokenPkg by remember { mutableStateOf<TokenPackageSpec?>(null) }
  var editingToolPlan by remember { mutableStateOf<ToolAccessPlanSpec?>(null) }
  var showPendingOnly by rememberSaveable { mutableStateOf(true) }
  var selectedToolTier by rememberSaveable { mutableStateOf<ToolAccessCategoryTier?>(null) }

  val pendingTokenOrders = remember(uiState.allTokenPurchases, showPendingOnly) {
    if (showPendingOnly) uiState.allTokenPurchases.filter { it.status == PaymentVerificationStatus.PENDING }
    else uiState.allTokenPurchases
  }
  val pendingToolOrders = remember(uiState.allToolPurchases, showPendingOnly) {
    if (showPendingOnly) uiState.allToolPurchases.filter { it.status == PaymentVerificationStatus.PENDING }
    else uiState.allToolPurchases
  }
  val totalPending = remember(uiState.allTokenPurchases, uiState.allToolPurchases) {
    uiState.allTokenPurchases.count { it.status == PaymentVerificationStatus.PENDING } +
      uiState.allToolPurchases.count { it.status == PaymentVerificationStatus.PENDING }
  }

  Scaffold(containerColor = StudioBlack) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(StudioBlack)
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(bottom = innerPadding.calculateBottomPadding())
        .testTag("admin_dashboard_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 860.dp)
          .fillMaxSize(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioCardBorder, CircleShape)
              .testTag("admin_control_back"),
          ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = StudioTextPrimary)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "ADMIN DASHBOARD",
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
            Text(
              text = "Packages, Pricing & Pending Payments",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioTextPrimary,
            )
          }
          if (uiState.isAdminAuthorized) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(StudioSurfaceElevated)
                .border(1.dp, StudioSuccess.copy(alpha = 0.6f), RoundedCornerShape(50))
                .clickable(onClick = onSignOutAdmin)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Text("Sign Out", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StudioSuccess)
            }
          }
        }

        AnimatedVisibility(
          visible = entered,
          enter = fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 8 },
          modifier = Modifier.weight(1f),
        ) {
          AnimatedContent(
            targetState = uiState.isAdminAuthorized,
            transitionSpec = {
              (fadeIn(tween(260)) + scaleIn(animationSpec = tween(260), initialScale = 0.97f)) togetherWith fadeOut(tween(180))
            },
            label = "adminAuthTransition",
          ) { isAuthorized ->
            if (!isAuthorized) {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            item(key = "admin_auth_gate") {
              Surface(
                shape = RoundedCornerShape(22.dp),
                color = StudioSurface,
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.5.dp, Brush.linearGradient(listOf(StudioPurpleGlow, StudioGoldBright)), RoundedCornerShape(22.dp)),
              ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                      imageVector = if (uiState.isPaymentBackendConfigured) Icons.Outlined.AdminPanelSettings else Icons.Outlined.Lock,
                      contentDescription = null,
                      tint = StudioGoldBright,
                    )
                    Text(
                      text = if (uiState.isPaymentBackendConfigured) "Authorized Admin Sign-In Required" else "Admin Backend Authorization Required",
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = StudioTextPrimary,
                    )
                  }
                  Text(
                    text = if (uiState.isPaymentBackendConfigured) {
                      "Enter your backend-issued administrator credential to verify your role. Admin secrets are never stored inside the mobile app."
                    } else {
                      "No admin secrets or merchant credentials are stored in the client app. Configure ESEWA_BACKEND_BASE_URL and server-side admin verification to unlock payment approvals, balance adjustments, and price edits."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioTextSecondary,
                  )
                  OutlinedTextField(
                    value = adminCredentialInput,
                    onValueChange = { adminCredentialInput = it },
                    label = { Text("Server-Issued Admin Credential") },
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = uiState.isPaymentBackendConfigured,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                      focusedContainerColor = StudioBlack,
                      unfocusedContainerColor = StudioBlack,
                      focusedBorderColor = StudioGoldBright,
                      unfocusedBorderColor = StudioCardBorder,
                      focusedTextColor = StudioTextPrimary,
                      unfocusedTextColor = StudioTextPrimary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_credential_input"),
                  )
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .background(
                        if (uiState.isPaymentBackendConfigured) Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange))
                        else Brush.horizontalGradient(listOf(StudioSurfaceElevated, StudioSurfaceElevated)),
                      )
                      .clickable(enabled = uiState.isPaymentBackendConfigured) { onAuthenticateAdmin(adminCredentialInput) }
                      .padding(vertical = 12.dp)
                      .testTag("admin_verify_session_btn"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = if (uiState.isPaymentBackendConfigured) "Verify Admin Session" else "Backend Unconfigured · Controls Locked",
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                      color = if (uiState.isPaymentBackendConfigured) StudioBlack else StudioTextSecondary,
                    )
                  }
                }
              }
            }

            item(key = "pending_summary_readonly") {
              val pendingTokens = uiState.allTokenPurchases.count { it.status == PaymentVerificationStatus.PENDING }
              val pendingTools = uiState.allToolPurchases.count { it.status == PaymentVerificationStatus.PENDING }
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = StudioSurface,
                modifier = Modifier.fillMaxWidth().border(1.dp, StudioCardBorder, RoundedCornerShape(18.dp)),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("Database Queue Snapshot (Read-Only)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright)
                  Text("Pending Token Store Orders: $pendingTokens", style = MaterialTheme.typography.bodySmall, color = StudioTextPrimary)
                  Text("Pending Tool Access Orders: $pendingTools", style = MaterialTheme.typography.bodySmall, color = StudioTextPrimary)
                  Text("Total Token Packages: ${uiState.tokenPackages.size} · Tool Plans: ${uiState.toolAccessPlans.size}", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
                }
              }
            }
          }
        } else {
          Column(modifier = Modifier.fillMaxSize()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              AdminMenuTab.entries.forEach { tab ->
                val selected = uiState.selectedAdminTab == tab
                val tabText = if (tab == AdminMenuTab.VERIFICATIONS && totalPending > 0) {
                  "${tab.label} ($totalPending)"
                } else {
                  tab.label
                }
                Box(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                      if (selected) Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange))
                      else Brush.horizontalGradient(listOf(StudioSurfaceElevated, StudioSurfaceElevated)),
                    )
                    .border(1.dp, if (selected) StudioGoldBright else StudioCardBorder, RoundedCornerShape(50))
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("admin_tab_${tab.name.lowercase()}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = tabText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) StudioBlack else StudioTextPrimary,
                  )
                }
              }
            }

            AnimatedContent(
              targetState = uiState.selectedAdminTab,
              transitionSpec = {
                (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 14 }) togetherWith
                  (fadeOut(tween(150)) + slideOutHorizontally(tween(150)) { -it / 14 })
              },
              modifier = Modifier.fillMaxSize(),
              label = "adminTabContentTransition",
            ) { activeTab ->
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                when (activeTab) {
              AdminMenuTab.VERIFICATIONS -> {
                item(key = "pending_filter_row") {
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StoreFilterPill("Pending Only ($totalPending)", selected = showPendingOnly, onClick = { showPendingOnly = true })
                    StoreFilterPill("All Transactions", selected = !showPendingOnly, onClick = { showPendingOnly = false })
                  }
                }
                item(key = "hdr_tok_req") {
                  Text("Token Store Payment Requests", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright)
                }
                if (pendingTokenOrders.isEmpty()) {
                  item(key = "empty_adm_tok") {
                    EmptyCommerceStateCard(Icons.Outlined.VerifiedUser, "No Token Purchase Requests", "Submitted token purchases appear here.")
                  }
                } else {
                  items(items = pendingTokenOrders, key = { it.purchaseId }) { order ->
                    AdminOrderReviewCard(
                      storeLabel = "TOKEN STORE",
                      title = "${order.packageName} (${order.tokenLabel})",
                      subtitle = "ID: ${order.purchaseId} · Ref: ${order.transactionReference} · NPR ${order.priceNpr}",
                      status = order.status,
                      modifier = Modifier.animateItem(
                        fadeInSpec = tween(220),
                        placementSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                      ),
                      onApprove = { onApproveTokenOrder(order.purchaseId) },
                      onReject = { onRejectTokenOrder(order.purchaseId, "Rejected by admin review") },
                    )
                  }
                }
                item(key = "hdr_tool_req") {
                  Text("Tool Access Payment Requests", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright)
                }
                if (pendingToolOrders.isEmpty()) {
                  item(key = "empty_adm_tool") {
                    EmptyCommerceStateCard(Icons.Outlined.VerifiedUser, "No Tool Access Requests", "Submitted tool access orders appear here.")
                  }
                } else {
                  items(items = pendingToolOrders, key = { it.purchaseId }) { order ->
                    AdminOrderReviewCard(
                      storeLabel = "TOOL ACCESS STORE",
                      title = "${order.tier.title} (${order.durationLabel})",
                      subtitle = "ID: ${order.purchaseId} · Ref: ${order.transactionReference} · NPR ${order.priceNpr}",
                      status = order.status,
                      modifier = Modifier.animateItem(
                        fadeInSpec = tween(220),
                        placementSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                      ),
                      onApprove = { onApproveToolOrder(order.purchaseId) },
                      onReject = { onRejectToolOrder(order.purchaseId, "Rejected by admin review") },
                    )
                  }
                }
              }

              AdminMenuTab.TOKEN_PRICES -> {
                items(items = uiState.tokenPackages.filter { !it.isFreeTier }, key = { it.tier.name }) { pkg ->
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StudioSurface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text("${pkg.planName} · ${pkg.tokenBalanceLabel}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
                        Text(pkg.priceDisplay, style = MaterialTheme.typography.bodySmall, color = StudioGoldBright)
                      }
                      AdminCompactActionButton("Edit Package") { editingTokenPkg = pkg }
                    }
                  }
                }
              }

              AdminMenuTab.TOOL_PLANS -> {
                item(key = "admin_tool_tier_filter") {
                  Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    StoreFilterPill("All Tiers", selected = selectedToolTier == null, onClick = { selectedToolTier = null })
                    ToolAccessCategoryTier.entries.filter { it != ToolAccessCategoryTier.FREE }.forEach { tier ->
                      StoreFilterPill(tier.title, selected = selectedToolTier == tier, onClick = { selectedToolTier = tier })
                    }
                  }
                }
                val visiblePlans = uiState.toolAccessPlans.filter { !it.isFreePlan && (selectedToolTier == null || it.tier == selectedToolTier) }
                items(items = visiblePlans, key = { it.id }) { plan ->
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StudioSurface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text("${plan.tier.title} · ${plan.durationLabel} (${plan.accessSummary})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
                        Text(plan.formattedPrice, style = MaterialTheme.typography.bodySmall, color = StudioGoldBright)
                      }
                      AdminCompactActionButton("Edit Price") { editingToolPlan = plan }
                    }
                  }
                }
              }

              AdminMenuTab.USERS -> {
                item(key = "user_bal_controls") {
                  Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StudioSurface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, StudioCardBorder, RoundedCornerShape(18.dp)),
                  ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                      Text(
                        text = "${uiState.userProfile.displayName} (${uiState.userProfile.handle})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioTextPrimary,
                      )
                      Text(
                        text = "Balance: ${TokenCatalog.formatTokenCount(uiState.tokenBalance.availableTokens, uiState.tokenBalance.hasUnlimitedLifetime)} · Tools: ${uiState.toolUnlockSummary.unlockedCount}/100",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioGoldBright,
                      )
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminCompactActionButton("+10K Tokens") { onAdjustUserTokens(10_000L, null) }
                        AdminCompactActionButton("-5K Tokens") { onAdjustUserTokens(-5_000L, null) }
                      }
                    }
                  }
                }
                items(items = uiState.toolUnlockSummary.activePlans, key = { it.entitlementId }) { ent ->
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StudioSurface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text("${ent.tier.title} (${ent.durationLabel})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
                        Text("Entitlement ${ent.entitlementId}", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
                      }
                      AdminCompactActionButton("Revoke") { onRevokeEntitlement(ent.entitlementId) }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
      }
    }
  }

  editingTokenPkg?.let { pkg ->
    EditTokenPackagePriceDialog(
      pkg = pkg,
      onDismiss = { editingTokenPkg = null },
      onResetDefault = {
        onResetTokenOverride(pkg.tier)
        editingTokenPkg = null
      },
      onSave = { amount, label, price, priceDisplay ->
        onSaveTokenOverride(pkg.tier, amount, label, price, priceDisplay)
        editingTokenPkg = null
      },
    )
  }

  editingToolPlan?.let { plan ->
    EditToolPlanPriceDialog(
      plan = plan,
      onDismiss = { editingToolPlan = null },
      onResetDefault = {
        onResetToolPlanOverride(plan.id)
        editingToolPlan = null
      },
      onSave = { durationLabel, count, unit, price, additional ->
        onSaveToolPlanOverride(plan, durationLabel, count, unit, price, additional)
        editingToolPlan = null
      },
    )
  }
}
