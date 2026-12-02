package com.example.ui.commerce

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import com.example.model.ActiveToolPlanEntitlement
import com.example.model.CreativeToolSpec
import com.example.model.PaymentVerificationStatus
import com.example.model.ToolAccessCategoryTier
import com.example.model.ToolAccessPlanSpec
import com.example.model.ToolAccessPurchaseRecord
import com.example.model.ToolUnlockSummary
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
internal fun ToolAccessEntitlementBanner(summary: ToolUnlockSummary) {
  val lockedCount = (summary.totalTools - summary.unlockedCount).coerceAtLeast(0)
  val progressFraction = (summary.unlockedCount.toFloat() / summary.totalTools.coerceAtLeast(1)).coerceIn(0f, 1f)

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, Brush.linearGradient(listOf(StudioPurpleGlow, StudioGoldBright)), RoundedCornerShape(22.dp))
      .testTag("tool_access_entitlement_banner"),
  ) {
    Column(
      modifier = Modifier
        .background(Brush.horizontalGradient(listOf(StudioPurpleGlow.copy(alpha = 0.24f), StudioGold.copy(alpha = 0.14f), Color.Transparent)))
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(imageVector = Icons.Rounded.WorkspacePremium, contentDescription = null, tint = StudioBlack)
        }
        Column(modifier = Modifier.weight(1f)) {
          Text("AI Tool Access Capacity", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
          Text(
            text = "${summary.unlockedCount} / ${summary.totalTools} Tools Unlocked",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
        }
      }

      // Visual unlocked vs locked capacity meter
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(10.dp)
          .clip(RoundedCornerShape(50))
          .background(StudioBlack)
          .border(1.dp, StudioCardBorder, RoundedCornerShape(50)),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(fraction = progressFraction.coerceAtLeast(0.05f))
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(listOf(StudioSuccess, StudioGoldBright, StudioOrange))),
        )
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AccessMetricPill(
          icon = Icons.Outlined.LockOpen,
          label = "${summary.unlockedCount} Unlocked",
          color = StudioSuccess,
          modifier = Modifier.weight(1f),
        )
        AccessMetricPill(
          icon = Icons.Outlined.Lock,
          label = "$lockedCount Locked",
          color = if (lockedCount == 0) StudioGoldBright else StudioOrange,
          modifier = Modifier.weight(1f),
        )
      }

      Text(
        text = "5 Permanent Free Tools + ${summary.activeAdditionalPaidTools} Active Paid Tools (Total capped at 100). Buying Tool Access never adds token credits.",
        style = MaterialTheme.typography.labelSmall,
        color = StudioTextSecondary,
      )
    }
  }
}

@Composable
private fun AccessMetricPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(color.copy(alpha = 0.12f))
      .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
      .padding(horizontal = 10.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
    Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = color)
  }
}

@Composable
internal fun StoreFilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String? = null,
) {
  Box(
    modifier = Modifier
      .heightIn(min = 42.dp)
      .clip(RoundedCornerShape(50))
      .background(if (selected) StudioGoldBright else StudioSurfaceElevated)
      .border(1.dp, if (selected) StudioGoldBright else StudioCardBorder, RoundedCornerShape(50))
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 8.dp)
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = if (selected) StudioBlack else StudioTextPrimary,
    )
  }
}

@Composable
internal fun ToolAccessTierSectionHeader(tier: ToolAccessCategoryTier) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = tier.title.uppercase(),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
        color = StudioGoldBright,
      )
      Text(text = tier.subtitle, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
    }
  }
}

@Composable
internal fun ToolAccessTierPlanCard(
  plan: ToolAccessPlanSpec,
  currentUnlockedCount: Int,
  onBuyNow: () -> Unit,
) {
  val projectedTotal = if (plan.isLifetimeAllTools) 100 else (5 + plan.additionalTools).coerceAtMost(100)
  val isCurrentlyCovered = plan.isFreePlan || currentUnlockedCount >= projectedTotal

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        when {
          plan.isLifetimeAllTools -> StudioGoldBright.copy(alpha = 0.78f)
          isCurrentlyCovered -> StudioSuccess.copy(alpha = 0.5f)
          else -> StudioCardBorder
        },
        RoundedCornerShape(18.dp),
      )
      .testTag("tool_plan_${plan.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(
            imageVector = if (isCurrentlyCovered) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
            contentDescription = if (isCurrentlyCovered) "Unlocked" else "Locked tier",
            tint = if (isCurrentlyCovered) StudioSuccess else StudioGoldBright,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "${plan.tier.title} · ${plan.durationLabel}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioTextPrimary,
          )
        }
        Text(
          text = when {
            plan.isFreePlan -> "Permanent 5 Tools (Lifetime FREE)"
            plan.isLifetimeAllTools -> "All 100 Tools · One-time purchase · Never expires"
            else -> "+${plan.additionalTools} Additional Tools (Unlocks up to #$projectedTotal)"
          },
          style = MaterialTheme.typography.bodySmall,
          color = if (isCurrentlyCovered) StudioSuccess else StudioPurpleGlow,
        )
      }

      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = plan.formattedPrice,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioGoldBright,
        )
        if (plan.isFreePlan) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(StudioSuccess.copy(alpha = 0.14f))
              .border(1.dp, StudioSuccess.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
              .padding(horizontal = 10.dp, vertical = 6.dp),
          ) {
            Text(
              text = "UNLOCKED FREE",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = StudioSuccess,
            )
          }
        } else {
          Box(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange)))
              .clickable(onClick = onBuyNow)
              .padding(horizontal = 14.dp, vertical = 10.dp)
              .testTag("buy_tool_plan_${plan.id}"),
            contentAlignment = Alignment.Center,
          ) {
            Text("Buy Now", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StudioBlack)
          }
        }
      }
    }
  }
}

@Composable
internal fun ToolLockStatusCard(
  tool: CreativeToolSpec,
  isFreePermanent: Boolean,
  isUnlocked: Boolean,
  onActionClick: () -> Unit,
) {
  val statusColor = if (isUnlocked) StudioSuccess else StudioOrange
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isUnlocked) StudioSurface else StudioBlack,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        if (isUnlocked) StudioSuccess.copy(alpha = 0.52f) else StudioOrange.copy(alpha = 0.35f),
        RoundedCornerShape(16.dp),
      )
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onActionClick)
      .testTag("tool_access_row_${tool.number}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(statusColor.copy(alpha = 0.14f))
          .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isUnlocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
          contentDescription = if (isUnlocked) "Unlocked" else "Locked",
          tint = statusColor,
          modifier = Modifier.size(18.dp),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "#${tool.number} ${tool.title}",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = if (isUnlocked) StudioTextPrimary else StudioTextSecondary,
        )
        Text(
          text = tool.shortDescription,
          style = MaterialTheme.typography.labelSmall,
          color = StudioTextSecondary,
        )
      }
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(statusColor.copy(alpha = 0.15f))
          .border(1.dp, statusColor.copy(alpha = 0.55f), RoundedCornerShape(50))
          .padding(horizontal = 10.dp, vertical = 5.dp),
      ) {
        Text(
          text = when {
            isFreePermanent -> "FREE"
            isUnlocked -> "UNLOCKED"
            else -> "LOCKED"
          },
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = statusColor,
        )
      }
    }
  }
}

@Composable
internal fun ActiveToolPlanStatusCard(
  plan: ActiveToolPlanEntitlement,
  isActive: Boolean,
) {
  val purchasedStr = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    .format(Date(plan.purchasedAtEpochMs))
  val expiryStr = plan.expiresAtEpochMs?.let {
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it))
  } ?: "Never Expires"

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, if (isActive) StudioGold.copy(alpha = 0.55f) else StudioDanger.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
          text = "${plan.tier.title} (${plan.durationLabel})",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioTextPrimary,
        )
        Text(
          text = if (isActive) "ACTIVE" else if (plan.revokedByAdmin) "REVOKED" else "EXPIRED",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = if (isActive) StudioSuccess else StudioDanger,
        )
      }
      Text(
        text = if (plan.grantsLifetimeAll100) "All 100 Tools Unlocked" else "+${plan.additionalTools} Additional Tools",
        style = MaterialTheme.typography.bodySmall,
        color = StudioGoldBright,
      )
      Text("Purchased: $purchasedStr", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
      Text("Expires: $expiryStr", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
    }
  }
}

@Composable
internal fun ToolAccessPurchaseRecordCard(
  record: ToolAccessPurchaseRecord,
  canCheckBackend: Boolean,
  onVerifyPending: () -> Unit,
) {
  val statusColor = when (record.status) {
    PaymentVerificationStatus.VERIFIED -> StudioSuccess
    PaymentVerificationStatus.PENDING -> StudioGoldBright
    PaymentVerificationStatus.REJECTED -> StudioDanger
  }
  val dateStr = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    .format(Date(record.createdAtEpochMs))

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
          text = "${record.tier.title} · ${record.durationLabel}",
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
        text = "NPR ${record.priceNpr} · ${if (record.grantsLifetimeAll100) "All 100 Tools" else "+${record.additionalTools} Tools"} · $dateStr",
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
