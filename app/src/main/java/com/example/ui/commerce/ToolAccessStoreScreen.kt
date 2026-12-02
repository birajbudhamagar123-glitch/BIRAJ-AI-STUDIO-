package com.example.ui.commerce

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CreativeToolSpec
import com.example.model.ToolAccessCategoryTier
import com.example.model.ToolAccessPlanSpec
import com.example.model.ToolEntitlementEvaluator
import com.example.model.ToolsCatalog
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

private enum class ToolAccessVisibilityFilter(val label: String) {
  ALL("All 100"),
  UNLOCKED("Unlocked"),
  LOCKED("Locked"),
}

@Composable
fun ToolAccessStoreScreen(
  uiState: CommerceUiState = CommerceUiState(),
  onBack: () -> Unit = {},
  onSelectTab: (ToolAccessMenuTab) -> Unit = {},
  onBuyPlan: (ToolAccessPlanSpec) -> Unit = {},
  onVerifyPendingOrder: (String) -> Unit = {},
  onOpenUnlockedTool: ((CreativeToolSpec) -> Unit)? = null,
) {
  BackHandler(onBack = onBack)
  var selectedTierFilter by rememberSaveable { mutableStateOf<ToolAccessCategoryTier?>(null) }
  var toolLockFilter by rememberSaveable { mutableStateOf(ToolAccessVisibilityFilter.ALL) }
  var localTabOverride by rememberSaveable { mutableStateOf<ToolAccessMenuTab?>(null) }
  val activeTab = localTabOverride ?: uiState.selectedToolTab

  val summary = uiState.toolUnlockSummary

  Scaffold(containerColor = StudioBlack) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(StudioBlack)
        .drawBehind {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(StudioPurpleGlow.copy(alpha = 0.25f), StudioBlueGlow.copy(alpha = 0.1f), Color.Transparent),
              center = Offset(size.width * 0.2f, size.height * 0.08f),
              radius = size.maxDimension * 0.6f,
            ),
            radius = size.maxDimension * 0.6f,
            center = Offset(size.width * 0.2f, size.height * 0.08f),
          )
        }
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(bottom = innerPadding.calculateBottomPadding())
        .testTag("tool_access_store_screen"),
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
              .testTag("tool_access_menu_back"),
          ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = StudioTextPrimary)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "TOOL ACCESS MENU",
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
            Text(
              text = "Tool Unlock Store",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioTextPrimary,
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioPurpleGlow.copy(alpha = 0.65f), RoundedCornerShape(50))
              .padding(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Text(
              text = "${summary.unlockedCount}/100 Tools",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ToolAccessMenuTab.entries.forEach { tab ->
            val selected = activeTab == tab
            Box(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(50))
                .background(
                  if (selected) Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange))
                  else Brush.horizontalGradient(listOf(StudioSurfaceElevated, StudioSurfaceElevated)),
                )
                .border(1.dp, if (selected) StudioGoldBright else StudioCardBorder, RoundedCornerShape(50))
                .clickable {
                  localTabOverride = null
                  onSelectTab(tab)
                }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("tool_access_tab_${tab.name.lowercase()}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = tab.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) StudioBlack else StudioTextPrimary,
              )
            }
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          when (activeTab) {
            ToolAccessMenuTab.STORE -> {
              item(key = "tool_entitlement_banner") {
                ToolAccessEntitlementBanner(summary = summary)
              }

              item(key = "tier_filter_row") {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  StoreFilterPill(
                    label = "All Tiers",
                    selected = selectedTierFilter == null,
                    onClick = { selectedTierFilter = null },
                    testTag = "filter_tier_all",
                  )
                  ToolAccessCategoryTier.entries.forEach { tier ->
                    StoreFilterPill(
                      label = tier.title,
                      selected = selectedTierFilter == tier,
                      onClick = { selectedTierFilter = tier },
                      testTag = "filter_tier_${tier.name.lowercase()}",
                    )
                  }
                }
              }

              val tiersToShow = selectedTierFilter?.let { listOf(it) } ?: ToolAccessCategoryTier.entries
              tiersToShow.forEach { tier ->
                val tierPlans = uiState.toolAccessPlans.filter { it.tier == tier }
                item(key = "tier_header_${tier.name}") {
                  ToolAccessTierSectionHeader(tier = tier)
                }
                items(items = tierPlans, key = { it.id }) { plan ->
                  ToolAccessTierPlanCard(
                    plan = plan,
                    currentUnlockedCount = summary.unlockedCount,
                    onBuyNow = { onBuyPlan(plan) },
                  )
                }
              }
            }

            ToolAccessMenuTab.UNLOCKED_TOOLS -> {
              item(key = "unlocked_overview") {
                ToolAccessEntitlementBanner(summary = summary)
              }
              item(key = "lock_visibility_filters") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  ToolAccessVisibilityFilter.entries.forEach { filter ->
                    val count = when (filter) {
                      ToolAccessVisibilityFilter.ALL -> ToolsCatalog.allTools.size
                      ToolAccessVisibilityFilter.UNLOCKED -> summary.unlockedCount
                      ToolAccessVisibilityFilter.LOCKED -> (summary.totalTools - summary.unlockedCount).coerceAtLeast(0)
                    }
                    StoreFilterPill(
                      label = "${filter.label} ($count)",
                      selected = toolLockFilter == filter,
                      onClick = { toolLockFilter = filter },
                      testTag = "filter_tools_${filter.name.lowercase()}",
                    )
                  }
                }
              }
              val filteredTools = ToolsCatalog.allTools.filter { tool ->
                val unlocked = summary.isToolUnlocked(tool.number)
                when (toolLockFilter) {
                  ToolAccessVisibilityFilter.ALL -> true
                  ToolAccessVisibilityFilter.UNLOCKED -> unlocked
                  ToolAccessVisibilityFilter.LOCKED -> !unlocked
                }
              }
              items(items = filteredTools, key = { it.number }) { tool ->
                val isFreePermanent = tool.number in ToolEntitlementEvaluator.PERMANENT_FREE_TOOL_NUMBERS
                val isUnlocked = summary.isToolUnlocked(tool.number)
                ToolLockStatusCard(
                  tool = tool,
                  isFreePermanent = isFreePermanent,
                  isUnlocked = isUnlocked,
                  onActionClick = {
                    if (isUnlocked) onOpenUnlockedTool?.invoke(tool)
                    else {
                      localTabOverride = ToolAccessMenuTab.STORE
                      onSelectTab(ToolAccessMenuTab.STORE)
                    }
                  },
                )
              }
            }

            ToolAccessMenuTab.ACTIVE_PLANS -> {
              item(key = "free_lifetime_plan_row") {
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = StudioSurface,
                  modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioSuccess.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text("FREE · Permanent Base Plan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
                      Text("ACTIVE · LIFETIME", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StudioSuccess)
                    }
                    Text("Tools #1 – #5 remain permanently unlocked and never expire.", style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
                  }
                }
              }

              if (summary.activePlans.isEmpty() && summary.expiredPlans.isEmpty()) {
                item(key = "no_paid_plans") {
                  EmptyCommerceStateCard(
                    icon = Icons.Outlined.EventAvailable,
                    title = "No Paid Tool Access Plans Yet",
                    subtitle = "Verified Tool Unlock plans show purchase date, expiry date, and unlocked capacity here.",
                  )
                }
              } else {
                items(items = summary.activePlans, key = { it.entitlementId }) { plan ->
                  ActiveToolPlanStatusCard(plan = plan, isActive = true)
                }
                if (summary.expiredPlans.isNotEmpty()) {
                  item(key = "expired_header") {
                    Text(
                      text = "Expired / Revoked Plans (Granted tools locked)",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = StudioTextSecondary,
                    )
                  }
                  items(items = summary.expiredPlans, key = { "exp_${it.entitlementId}" }) { plan ->
                    ActiveToolPlanStatusCard(plan = plan, isActive = false)
                  }
                }
              }
            }

            ToolAccessMenuTab.PURCHASES -> {
              if (uiState.toolAccessPurchases.isEmpty()) {
                item(key = "empty_tool_purchases") {
                  EmptyCommerceStateCard(
                    icon = Icons.Outlined.ReceiptLong,
                    title = "No Tool Access Purchases Yet",
                    subtitle = "Tool Access orders remain strictly separate from Token purchases and stay PENDING until verified.",
                  )
                }
              } else {
                items(items = uiState.toolAccessPurchases, key = { it.purchaseId }) { record ->
                  ToolAccessPurchaseRecordCard(
                    record = record,
                    canCheckBackend = uiState.isPaymentBackendConfigured,
                    onVerifyPending = { onVerifyPendingOrder(record.purchaseId) },
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
