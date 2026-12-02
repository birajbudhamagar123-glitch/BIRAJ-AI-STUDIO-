package com.example.ui.commerce

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PaymentVerificationStatus
import com.example.model.TokenCatalog
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

/**
 * Separate Token Menu & Tool Access Menu navigation cards + optional Admin Control entry.
 */
@Composable
fun StoreNavigationCardsSection(
  commerceState: CommerceUiState,
  onOpenUserDashboard: () -> Unit = {},
  onOpenTokenMenu: () -> Unit,
  onOpenToolAccessMenu: () -> Unit,
  onOpenPurchaseHistory: () -> Unit = {},
  onOpenAdminControl: () -> Unit,
) {
  val bal = commerceState.tokenBalance
  val balDisplay = if (bal.hasUnlimitedLifetime) "Unlimited* Tokens" else "${TokenCatalog.formatTokenCount(bal.availableTokens)} Tokens"
  val toolsSummary = "${commerceState.toolUnlockSummary.unlockedCount}/100 Tools Unlocked"
  val allOrdersCount = commerceState.tokenPurchases.size + commerceState.toolAccessPurchases.size
  val pendingOrdersCount = commerceState.tokenPurchases.count { it.status == PaymentVerificationStatus.PENDING } +
    commerceState.toolAccessPurchases.count { it.status == PaymentVerificationStatus.PENDING }
  val verifiedOrdersCount = commerceState.tokenPurchases.count { it.status == PaymentVerificationStatus.VERIFIED } +
    commerceState.toolAccessPurchases.count { it.status == PaymentVerificationStatus.VERIFIED }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    // 0. USER DASHBOARD Card (Balance + 100 Tools with Token Costs)
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = StudioSurface,
      modifier = Modifier
        .fillMaxWidth()
        .border(
          1.5.dp,
          Brush.linearGradient(listOf(StudioGoldBright, StudioPurpleGlow)),
          RoundedCornerShape(22.dp),
        )
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onOpenUserDashboard)
        .testTag("nav_card_user_dashboard"),
    ) {
      Row(
        modifier = Modifier
          .background(
            Brush.horizontalGradient(listOf(StudioGold.copy(alpha = 0.22f), StudioPurpleGlow.copy(alpha = 0.16f), Color.Transparent)),
          )
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(StudioGoldBright, StudioPurpleGlow))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(imageVector = Icons.Outlined.Dashboard, contentDescription = null, tint = StudioBlack)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "CREATOR DASHBOARD · Token & Tool Grid",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
          Text(
            text = "$balDisplay · $toolsSummary",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = StudioTextPrimary,
          )
          Text(
            text = "Inspect token balance and browse all 100 tools with costs",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary,
          )
        }
        Icon(imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = StudioGoldBright)
      }
    }

    // 1. TOKEN MENU Navigation Card
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = StudioSurface,
      modifier = Modifier
        .fillMaxWidth()
        .border(
          1.5.dp,
          Brush.linearGradient(listOf(StudioGoldBright, StudioOrange)),
          RoundedCornerShape(22.dp),
        )
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onOpenTokenMenu)
        .testTag("nav_card_token_menu"),
    ) {
      Row(
        modifier = Modifier
          .background(
            Brush.horizontalGradient(listOf(StudioGold.copy(alpha = 0.2f), StudioOrange.copy(alpha = 0.1f), Color.Transparent)),
          )
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(imageVector = Icons.Outlined.Bolt, contentDescription = null, tint = StudioBlack)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "TOKEN MENU · Token Store",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
          Text(
            text = "Balance: $balDisplay",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = StudioTextPrimary,
          )
          Text(
            text = "Token Store · My Token Balance · Purchase History",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary,
          )
        }
        Icon(imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = StudioGoldBright)
      }
    }

    // 2. TOOL ACCESS MENU Navigation Card (Strictly separate)
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = StudioSurface,
      modifier = Modifier
        .fillMaxWidth()
        .border(
          1.5.dp,
          Brush.linearGradient(listOf(StudioPurpleGlow, StudioBlueGlow)),
          RoundedCornerShape(22.dp),
        )
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onOpenToolAccessMenu)
        .testTag("nav_card_tool_access_menu"),
    ) {
      Row(
        modifier = Modifier
          .background(
            Brush.horizontalGradient(listOf(StudioPurpleGlow.copy(alpha = 0.24f), StudioBlueGlow.copy(alpha = 0.12f), Color.Transparent)),
          )
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(StudioPurpleGlow, StudioBlueGlow))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(imageVector = Icons.Outlined.LockOpen, contentDescription = null, tint = Color.White)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "TOOL ACCESS MENU · Tool Unlock Store",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioPurpleGlow,
          )
          Text(
            text = toolsSummary,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = StudioTextPrimary,
          )
          Text(
            text = "Tool Unlock Store · My Unlocked Tools · Active Plans · Purchase History",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary,
          )
        }
        Icon(imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = StudioPurpleGlow)
      }
    }

    // 3. Dedicated Purchase History Ledger
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = StudioSurfaceElevated,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, StudioGold.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onOpenPurchaseHistory)
        .testTag("nav_card_purchase_history"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(imageVector = Icons.Outlined.ReceiptLong, contentDescription = null, tint = StudioGoldBright)
        Column(modifier = Modifier.weight(1f)) {
          Text("Purchase History", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
          Text(
            text = if (allOrdersCount == 0) {
              "Token & Tool Access orders (Pending · Verified · Rejected)"
            } else {
              "$allOrdersCount Orders · $pendingOrdersCount Pending · $verifiedOrdersCount Verified"
            },
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary,
          )
        }
        Icon(imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = StudioGoldBright)
      }
    }

    // 4. Authorized Admin Dashboard entry
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = StudioSurfaceElevated,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, StudioCardBorder, RoundedCornerShape(18.dp))
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onOpenAdminControl)
        .testTag("nav_card_admin_control"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(imageVector = Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = StudioGoldBright)
        Column(modifier = Modifier.weight(1f)) {
          Text("Admin Dashboard", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
          Text("Manage token packages, tool access prices & pending payments", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
        }
        Icon(imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = StudioTextSecondary)
      }
    }
  }
}

/**
 * Compact dual-pill header bar inside the 100-Tools Screen giving direct one-tap access
 * to the separate Token Menu and Tool Access Menu without replacing any existing Tools UI.
 */
@Composable
fun ToolsCommerceQuickPills(
  commerceState: CommerceUiState,
  onOpenTokenMenu: () -> Unit,
  onOpenToolAccessMenu: () -> Unit,
) {
  val bal = commerceState.tokenBalance
  val balLabel = TokenCatalog.formatTokenCount(bal.availableTokens, bal.hasUnlimitedLifetime)
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier = Modifier
        .weight(1f)
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(StudioSurface)
        .border(1.dp, StudioGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        .clickable(onClick = onOpenTokenMenu)
        .padding(horizontal = 12.dp, vertical = 10.dp)
        .testTag("tools_quick_token_menu"),
      contentAlignment = Alignment.CenterStart,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(imageVector = Icons.Outlined.Bolt, contentDescription = null, tint = StudioGoldBright, modifier = Modifier.size(16.dp))
        Text(
          text = "Tokens: $balLabel",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = StudioGoldBright,
        )
      }
    }

    Box(
      modifier = Modifier
        .weight(1f)
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(StudioSurface)
        .border(1.dp, StudioPurpleGlow.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
        .clickable(onClick = onOpenToolAccessMenu)
        .padding(horizontal = 12.dp, vertical = 10.dp)
        .testTag("tools_quick_tool_access_menu"),
      contentAlignment = Alignment.CenterStart,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(imageVector = Icons.Outlined.LockOpen, contentDescription = null, tint = StudioPurpleGlow, modifier = Modifier.size(16.dp))
        Text(
          text = "Unlocked: ${commerceState.toolUnlockSummary.unlockedCount}/100",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = StudioTextPrimary,
        )
      }
    }
  }
}
