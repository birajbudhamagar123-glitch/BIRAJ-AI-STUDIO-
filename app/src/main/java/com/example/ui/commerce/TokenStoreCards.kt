package com.example.ui.commerce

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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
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
import androidx.compose.ui.unit.sp
import com.example.model.PaymentVerificationStatus
import com.example.model.TokenCatalog
import com.example.model.TokenPackageSpec
import com.example.model.TokenPurchaseRecord
import com.example.model.TokenUsageTransaction
import com.example.ui.theme.StudioBlack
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
import java.text.DateFormat
import java.util.Date

@Composable
internal fun TokenBalanceSummaryCard(
  uiState: CommerceUiState,
  isDemoPreview: Boolean = false,
) {
  val bal = uiState.tokenBalance
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, Brush.linearGradient(listOf(StudioPurpleGlow, StudioGoldBright)), RoundedCornerShape(22.dp))
      .testTag("token_balance_summary_card"),
  ) {
    Column(
      modifier = Modifier
        .background(Brush.horizontalGradient(listOf(StudioPurpleGlow.copy(alpha = 0.22f), StudioGold.copy(alpha = 0.14f), Color.Transparent)))
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange))),
            contentAlignment = Alignment.Center,
          ) {
            Icon(imageVector = Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = StudioBlack)
          }
          Column {
            Text("My Token Balance", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Text(
              text = if (bal.hasUnlimitedLifetime) "Unlimited* Tokens" else "${TokenCatalog.formatTokenCount(bal.availableTokens)} Tokens",
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
          }
        }
        if (isDemoPreview) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(StudioGoldBright.copy(alpha = 0.16f))
              .border(1.dp, StudioGoldBright.copy(alpha = 0.6f), RoundedCornerShape(50))
              .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = "DEMO PREVIEW",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
              color = StudioGoldBright,
            )
          }
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
          text = "Purchased: ${TokenCatalog.formatTokenCount(bal.totalPurchasedTokens)}",
          style = MaterialTheme.typography.labelMedium,
          color = StudioTextPrimary,
        )
        Text(
          text = "Used: ${TokenCatalog.formatTokenCount(bal.totalUsedTokens)}",
          style = MaterialTheme.typography.labelMedium,
          color = StudioTextSecondary,
        )
      }
      if (bal.hasUnlimitedLifetime) {
        Text(
          text = "* ${TokenCatalog.LIFETIME_QUOTA_DISCLAIMER}",
          style = MaterialTheme.typography.labelSmall,
          color = StudioTextSecondary,
        )
      }
    }
  }
}

@Composable
internal fun TokenPackageRowCard(
  pkg: TokenPackageSpec,
  onBuyNow: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        if (pkg.badge != null) StudioGold.copy(alpha = 0.6f) else StudioCardBorder,
        RoundedCornerShape(18.dp),
      )
      .testTag("token_package_${pkg.tier.name.lowercase()}"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1.1f)) {
          Text(
            text = pkg.planName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioTextPrimary,
          )
          if (pkg.badge != null) {
            Text(text = pkg.badge, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright)
          }
        }
        Text(
          text = pkg.tokenBalanceLabel,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioPurpleGlow,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = pkg.priceDisplay,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioGoldBright,
          modifier = Modifier.weight(0.95f),
        )
        if (pkg.isFreeTier) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioSuccess.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
              .padding(horizontal = 10.dp, vertical = 8.dp),
          ) {
            Text("Included", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StudioSuccess)
          }
        } else {
          Box(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange)))
              .clickable(onClick = onBuyNow)
              .padding(horizontal = 14.dp, vertical = 10.dp)
              .testTag("buy_token_${pkg.tier.name.lowercase()}"),
            contentAlignment = Alignment.Center,
          ) {
            Text("Buy Now", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StudioBlack)
          }
        }
      }
      Text(text = pkg.description, style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
    }
  }
}

@Composable
internal fun TokenPurchaseHistoryCard(
  record: TokenPurchaseRecord,
  canCheckBackend: Boolean,
  onVerifyPending: () -> Unit,
) {
  val statusColor = when (record.status) {
    PaymentVerificationStatus.VERIFIED -> StudioSuccess
    PaymentVerificationStatus.PENDING -> StudioGoldBright
    PaymentVerificationStatus.REJECTED -> StudioDanger
  }
  val dateStr = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(record.createdAtEpochMs))

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "${record.packageName} · ${record.tokenLabel}",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioTextPrimary,
        )
        Text(
          text = record.status.label.uppercase(),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = statusColor,
        )
      }
      Text(
        text = "Order ID: ${record.purchaseId} · Ref: ${record.transactionReference}",
        style = MaterialTheme.typography.labelSmall,
        color = StudioTextSecondary,
      )
      Text(
        text = "NPR ${record.priceNpr} via ${record.paymentMethod} · $dateStr",
        style = MaterialTheme.typography.bodySmall,
        color = StudioTextSecondary,
      )
      Text(text = record.note, style = MaterialTheme.typography.bodySmall, color = StudioTextPrimary)
      if (record.status == PaymentVerificationStatus.PENDING) {
        Spacer(modifier = Modifier.height(2.dp))
        Box(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(StudioSurfaceElevated)
            .border(1.dp, StudioGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .clickable(onClick = onVerifyPending)
            .padding(horizontal = 12.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (canCheckBackend) "Check Backend Verification" else "Pending Verification (Tap for Status)",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
        }
      }
    }
  }
}

@Composable
internal fun TokenUsageTransactionCard(tx: TokenUsageTransaction) {
  val isCredit = tx.tokenDelta > 0 || tx.isUnlimitedMode
  val deltaText = when {
    tx.isUnlimitedMode -> "Unlimited*"
    tx.tokenDelta > 0 -> "+${TokenCatalog.formatTokenCount(tx.tokenDelta)}"
    else -> "-${TokenCatalog.formatTokenCount(-tx.tokenDelta)}"
  }
  val dateStr = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(tx.createdAtEpochMs))

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.Bolt,
        contentDescription = null,
        tint = if (isCredit) StudioSuccess else StudioOrange,
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(tx.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
        Text("${tx.type.label} · $dateStr", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
        if (tx.note.isNotBlank()) {
          Text(tx.note, style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
        }
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = deltaText,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = if (isCredit) StudioSuccess else StudioGoldBright,
        )
        Text(
          text = "Bal: ${TokenCatalog.formatTokenCount(tx.balanceAfter)}",
          style = MaterialTheme.typography.labelSmall,
          color = StudioTextSecondary,
        )
      }
    }
  }
}

@Composable
fun EmptyCommerceStateCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, StudioCardBorder, RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = StudioGoldBright, modifier = Modifier.size(32.dp))
      Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
    }
  }
}
