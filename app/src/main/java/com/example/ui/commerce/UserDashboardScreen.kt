package com.example.ui.commerce

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CreativeToolSpec
import com.example.model.TokenCatalog
import com.example.model.ToolCategory
import com.example.model.ToolEntitlementEvaluator
import com.example.model.ToolsCatalog
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

private enum class DashboardAccessFilter(val label: String) {
  ALL("All Tools"),
  UNLOCKED("Unlocked Only"),
  LOCKED("Locked Only"),
}

@Composable
fun UserDashboardScreen(
  uiState: CommerceUiState = CommerceUiState(),
  tools: List<CreativeToolSpec> = ToolsCatalog.allTools,
  onBack: () -> Unit = {},
  onOpenTokenStore: () -> Unit = {},
  onOpenToolAccessStore: () -> Unit = {},
  onOpenPurchaseHistory: () -> Unit = {},
  onOpenTool: (CreativeToolSpec) -> Unit = {},
) {
  BackHandler(onBack = onBack)

  var entered by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { entered = true }

  var searchQuery by rememberSaveable { mutableStateOf("") }
  var accessFilter by rememberSaveable { mutableStateOf(DashboardAccessFilter.ALL) }
  var selectedCategory by rememberSaveable { mutableStateOf(ToolCategory.ALL) }

  val unlockedCount by animateIntAsState(
    targetValue = uiState.toolUnlockSummary.unlockedCount,
    animationSpec = tween(260),
    label = "dashboardUnlockedCount",
  )

  val filteredTools = remember(tools, uiState.toolUnlockSummary, searchQuery, accessFilter, selectedCategory) {
    val q = searchQuery.trim().lowercase()
    tools.filter { tool ->
      val isUnlocked = uiState.toolUnlockSummary.isToolUnlocked(tool.number)
      val accessMatch = when (accessFilter) {
        DashboardAccessFilter.ALL -> true
        DashboardAccessFilter.UNLOCKED -> isUnlocked
        DashboardAccessFilter.LOCKED -> !isUnlocked
      }
      val categoryMatch = selectedCategory == ToolCategory.ALL || tool.category == selectedCategory
      val queryMatch = q.isEmpty() ||
        tool.title.lowercase().contains(q) ||
        tool.shortDescription.lowercase().contains(q) ||
        tool.number.toString() == q ||
        "#${tool.number}" == q
      accessMatch && categoryMatch && queryMatch
    }
  }

  Scaffold(containerColor = StudioBlack) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(StudioBlack)
        .drawBehind {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(StudioGold.copy(alpha = 0.22f), StudioPurpleGlow.copy(alpha = 0.16f), Color.Transparent),
              center = Offset(size.width * 0.2f, size.height * 0.08f),
              radius = size.maxDimension * 0.65f,
            ),
            radius = size.maxDimension * 0.65f,
            center = Offset(size.width * 0.2f, size.height * 0.08f),
          )
        }
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(bottom = innerPadding.calculateBottomPadding())
        .testTag("user_dashboard_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 960.dp)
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
              .testTag("user_dashboard_back"),
          ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = StudioTextPrimary)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "CREATOR WORKSPACE",
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
            Text(
              text = "User Dashboard",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioTextPrimary,
            )
          }
          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(50))
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioGold.copy(alpha = 0.65f), RoundedCornerShape(50))
              .clickable(onClick = onOpenPurchaseHistory)
              .padding(horizontal = 12.dp, vertical = 8.dp)
              .testTag("user_dashboard_history_btn"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "History",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
          }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
          }

          LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item(key = "balance_hero", span = { GridItemSpan(maxLineSpan) }) {
              androidx.compose.animation.AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 6 },
              ) {
                UserDashboardBalanceHeroCard(
                  uiState = uiState,
                  unlockedCount = unlockedCount,
                  onOpenTokenStore = onOpenTokenStore,
                  onOpenToolAccessStore = onOpenToolAccessStore,
                )
              }
            }

            item(key = "dashboard_search", span = { GridItemSpan(maxLineSpan) }) {
              OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search 100 creative tools or #number…", color = StudioTextSecondary) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = StudioGoldBright) },
                trailingIcon = {
                  if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                      Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = StudioTextSecondary)
                    }
                  }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = StudioSurface,
                  unfocusedContainerColor = StudioSurface,
                  focusedBorderColor = StudioGoldBright,
                  unfocusedBorderColor = StudioCardBorder,
                  focusedTextColor = StudioTextPrimary,
                  unfocusedTextColor = StudioTextPrimary,
                ),
                modifier = Modifier.fillMaxWidth().testTag("user_dashboard_search"),
              )
            }

            item(key = "dashboard_access_filters", span = { GridItemSpan(maxLineSpan) }) {
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                DashboardAccessFilter.entries.forEach { filter ->
                  StoreFilterPill(
                    label = filter.label,
                    selected = accessFilter == filter,
                    onClick = { accessFilter = filter },
                    testTag = "user_dash_access_${filter.name.lowercase()}",
                  )
                }
              }
            }

            item(key = "dashboard_category_filters", span = { GridItemSpan(maxLineSpan) }) {
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ToolCategory.entries.filter { it != ToolCategory.FAVORITES }.forEach { category ->
                  StoreFilterPill(
                    label = category.label,
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    testTag = "user_dash_cat_${category.name.lowercase()}",
                  )
                }
              }
            }

            if (filteredTools.isEmpty()) {
              item(key = "dashboard_empty", span = { GridItemSpan(maxLineSpan) }) {
                EmptyCommerceStateCard(
                  icon = Icons.Outlined.Bolt,
                  title = "No Creative Tools Found",
                  subtitle = "Adjust your search or category filter to view all 100 tools and their token costs.",
                )
              }
            } else {
              items(items = filteredTools, key = { it.number }) { tool ->
                val isUnlocked = uiState.toolUnlockSummary.isToolUnlocked(tool.number)
                val tokenCost = ToolEntitlementEvaluator.tokenCostForTool(tool)
                val hasBalance = uiState.tokenBalance.hasUnlimitedLifetime ||
                  uiState.tokenBalance.availableTokens >= tokenCost
                DashboardToolCostTile(
                  tool = tool,
                  tokenCost = tokenCost,
                  isUnlocked = isUnlocked,
                  isPermanentFree = tool.number in ToolEntitlementEvaluator.PERMANENT_FREE_TOOL_NUMBERS,
                  hasEnoughTokens = hasBalance,
                  modifier = Modifier.animateItem(
                    fadeInSpec = tween(220),
                    placementSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                  ),
                  onClick = {
                    if (isUnlocked) onOpenTool(tool) else onOpenToolAccessStore()
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun UserDashboardBalanceHeroCard(
  uiState: CommerceUiState,
  unlockedCount: Int,
  onOpenTokenStore: () -> Unit,
  onOpenToolAccessStore: () -> Unit,
) {
  val bal = uiState.tokenBalance
  val balDisplay = if (bal.hasUnlimitedLifetime) "Unlimited*" else TokenCatalog.formatTokenCount(bal.availableTokens)
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, Brush.linearGradient(listOf(StudioGoldBright, StudioPurpleGlow)), RoundedCornerShape(22.dp))
      .testTag("user_dashboard_balance_card"),
  ) {
    Column(
      modifier = Modifier
        .background(Brush.horizontalGradient(listOf(StudioGold.copy(alpha = 0.22f), StudioPurpleGlow.copy(alpha = 0.16f), Color.Transparent)))
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "${uiState.userProfile.displayName} · Current Token Balance",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary,
          )
          Text(
            text = "$balDisplay Tokens",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
        }
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(StudioSurfaceElevated)
            .border(1.dp, StudioPurpleGlow.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
          Text(
            text = "$unlockedCount / 100 Tools",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = StudioTextPrimary,
          )
        }
      }

      Text(
        text = "Purchased: ${TokenCatalog.formatTokenCount(bal.totalPurchasedTokens)} · Used: ${TokenCatalog.formatTokenCount(bal.totalUsedTokens)} · 5 Permanent Free Tools",
        style = MaterialTheme.typography.labelSmall,
        color = StudioTextSecondary,
      )

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange)))
            .clickable(onClick = onOpenTokenStore)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("user_dash_token_store_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Text("Buy Tokens", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = StudioBlack)
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(StudioSurfaceElevated)
            .border(1.dp, StudioPurpleGlow, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenToolAccessStore)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("user_dash_unlock_tools_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Text("Unlock Tools", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
        }
      }
    }
  }
}

@Composable
private fun DashboardToolCostTile(
  tool: CreativeToolSpec,
  tokenCost: Long,
  isUnlocked: Boolean,
  isPermanentFree: Boolean,
  hasEnoughTokens: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val statusColor = when {
    !isUnlocked -> StudioTextSecondary
    isPermanentFree -> StudioGoldBright
    else -> StudioSuccess
  }
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, if (isUnlocked) statusColor.copy(alpha = 0.55f) else StudioCardBorder, RoundedCornerShape(18.dp))
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("user_dash_tool_${tool.number}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "#${tool.number}",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = StudioGoldBright,
        )
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(statusColor.copy(alpha = 0.14f))
            .padding(horizontal = 7.dp, vertical = 3.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(
            imageVector = if (isUnlocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier.size(12.dp),
          )
          Text(
            text = when {
              isPermanentFree -> "FREE"
              isUnlocked -> "OPEN"
              else -> "LOCKED"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = statusColor,
          )
        }
      }

      Text(
        text = tool.title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = StudioTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = tool.category.label,
        style = MaterialTheme.typography.labelSmall,
        color = StudioBlueGlow,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = tool.shortDescription,
        style = MaterialTheme.typography.bodySmall,
        color = StudioTextSecondary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(2.dp))
      val costAccent = if (hasEnoughTokens) StudioGoldBright else StudioDanger
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(StudioSurfaceElevated)
          .border(1.dp, costAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
          .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(imageVector = Icons.Outlined.Bolt, contentDescription = null, tint = costAccent, modifier = Modifier.size(14.dp))
          Text(
            text = "$tokenCost Tokens",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = costAccent,
          )
        }
        Text(
          text = if (isUnlocked) "Run" else "Unlock",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioTextPrimary,
        )
      }
    }
  }
}
