package com.example.ui.premium.components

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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AccountEntitlementState
import com.example.model.SubscriptionTier
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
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
fun PremiumMembershipCard(
  entitlement: AccountEntitlementState,
  onManageSubscription: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val creditFraction = (entitlement.creditsRemaining.toFloat() / entitlement.creditsTotal.coerceAtLeast(1))
    .coerceIn(0f, 1f)
  val imageFraction = if (entitlement.imagesLimit >= 9999) 1f else {
    ((entitlement.imagesLimit - entitlement.imagesUsed).toFloat() / entitlement.imagesLimit.coerceAtLeast(1))
      .coerceIn(0f, 1f)
  }
  val videoFraction = ((entitlement.videosLimit - entitlement.videosUsed).toFloat() / entitlement.videosLimit.coerceAtLeast(1))
    .coerceIn(0f, 1f)

  Surface(
    shape = RoundedCornerShape(26.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.5.dp,
        brush = Brush.linearGradient(listOf(StudioPurpleGlow, StudioGoldBright, StudioOrange)),
        shape = RoundedCornerShape(26.dp),
      )
      .testTag("premium_membership_card"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .drawBehind {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(StudioPurpleGlow.copy(alpha = 0.28f), Color.Transparent),
              center = Offset(size.width * 0.5f, size.height * 0.14f),
              radius = size.maxDimension * 0.55f,
            ),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * 0.5f, size.height * 0.14f),
          )
        }
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Crown Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(54.dp)
              .clip(CircleShape)
              .background(
                Brush.radialGradient(
                  colors = listOf(StudioPurpleGlow, StudioBlack),
                ),
              )
              .border(1.5.dp, Brush.linearGradient(listOf(StudioGoldBright, StudioPurpleGlow)), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.WorkspacePremium,
              contentDescription = "Membership Emblem",
              tint = StudioGoldBright,
              modifier = Modifier.size(28.dp),
            )
          }

          Column {
            Text(
              text = entitlement.activeTier.displayName,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioTextPrimary,
            )
            Text(
              text = if (entitlement.isVerifiedSubscription) {
                "${entitlement.billingCycle.displayName} · Verified Active"
              } else {
                "Standard Free Access"
              },
              style = MaterialTheme.typography.labelMedium,
              color = if (entitlement.isVerifiedSubscription) StudioSuccess else StudioGoldBright,
            )
          }
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(StudioSurfaceElevated)
            .border(
              1.dp,
              if (entitlement.activeTier == SubscriptionTier.FREE) StudioGold.copy(alpha = 0.45f) else StudioSuccess,
              RoundedCornerShape(50),
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
          Text(
            text = entitlement.activeTier.badgeLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (entitlement.activeTier == SubscriptionTier.FREE) StudioGoldBright else StudioSuccess,
          )
        }
      }

      // AI Credits Balance Gauge
      UsageMeterRow(
        label = "AI Credits Balance",
        valueText = "${entitlement.creditsRemaining} / ${entitlement.creditsTotal} credits",
        progress = creditFraction,
        barColor = StudioGoldBright,
      )

      // Image & Video Generation Limits
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        LimitMetricCard(
          label = "Image Limits",
          value = if (entitlement.imagesLimit >= 9999) "Unlimited*" else "${entitlement.imagesUsed} / ${entitlement.imagesLimit}",
          progress = imageFraction,
          accentColor = StudioPurpleGlow,
          modifier = Modifier.weight(1f),
        )
        LimitMetricCard(
          label = "Video Limits",
          value = "${entitlement.videosUsed} / ${entitlement.videosLimit}",
          progress = videoFraction,
          accentColor = StudioBlueGlow,
          modifier = Modifier.weight(1f),
        )
      }

      // Premium Tools Access Row
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, StudioCardBorder, RoundedCornerShape(14.dp)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.AutoAwesome,
              contentDescription = null,
              tint = StudioGoldBright,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Premium Tools Access",
              style = MaterialTheme.typography.labelMedium,
              color = StudioTextPrimary,
            )
          }
          Text(
            text = "${entitlement.toolsUnlockedCount} / ${entitlement.totalToolsCount} Tools",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (entitlement.toolsUnlockedCount >= entitlement.totalToolsCount) StudioSuccess else StudioGoldBright,
          )
        }
      }

      // Manage Subscription Button
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(StudioSurfaceElevated)
          .border(
            1.dp,
            Brush.horizontalGradient(listOf(StudioPurpleGlow.copy(alpha = 0.65f), StudioGold.copy(alpha = 0.65f))),
            RoundedCornerShape(14.dp),
          )
          .clickable(onClick = onManageSubscription)
          .padding(horizontal = 14.dp, vertical = 12.dp)
          .testTag("manage_subscription_button"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = null,
            tint = StudioGoldBright,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = stringResource(R.string.premium_manage_subscription),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = StudioTextPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun UsageMeterRow(
  label: String,
  valueText: String,
  progress: Float,
  barColor: Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(text = label, style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = barColor,
      )
    }
    LinearProgressIndicator(
      progress = { progress },
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp)
        .clip(RoundedCornerShape(50)),
      color = barColor,
      trackColor = StudioSurfaceElevated,
    )
  }
}

@Composable
private fun LimitMetricCard(
  label: String,
  value: String,
  progress: Float,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = StudioSurfaceElevated,
    modifier = modifier.border(1.dp, StudioCardBorder, RoundedCornerShape(14.dp)),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = StudioTextPrimary,
      )
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(50)),
        color = accentColor,
        trackColor = StudioBlack,
      )
    }
  }
}
