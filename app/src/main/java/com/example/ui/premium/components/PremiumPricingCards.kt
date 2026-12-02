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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BillingCycle
import com.example.model.PlanComparisonRow
import com.example.model.SubscriptionPlanSpec
import com.example.model.SubscriptionTier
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
fun BillingCycleToggle(
  selectedCycle: BillingCycle,
  onSelectCycle: (BillingCycle) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Surface(
      shape = RoundedCornerShape(50),
      color = StudioSurface,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, StudioPurpleGlow.copy(alpha = 0.5f), RoundedCornerShape(50)),
    ) {
      Row(
        modifier = Modifier.padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        BillingCycle.entries.forEach { cycle ->
          val selected = cycle == selectedCycle
          Box(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(50))
              .background(
                if (selected) {
                  Brush.horizontalGradient(listOf(StudioPurpleGlow, StudioGold))
                } else {
                  Brush.horizontalGradient(listOf(StudioSurface, StudioSurface))
                },
              )
              .clickable { onSelectCycle(cycle) }
              .padding(vertical = 10.dp)
              .testTag("billing_cycle_${cycle.name.lowercase()}"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "${cycle.displayName} Subscription",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = if (selected) StudioBlack else StudioTextSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }

    Text(
      text = selectedCycle.subtitle,
      style = MaterialTheme.typography.labelSmall,
      color = StudioTextSecondary,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
fun SubscriptionPlanCard(
  plan: SubscriptionPlanSpec,
  billingCycle: BillingCycle,
  configuredPrice: String?,
  isBackendConfigured: Boolean,
  esewaEnvironmentLabel: String,
  isSelected: Boolean,
  isCurrentActivePlan: Boolean,
  onSelect: () -> Unit,
  onBuyPlan: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderBrush = when {
    isSelected -> Brush.linearGradient(listOf(StudioGoldBright, StudioOrange, StudioPurpleGlow))
    plan.isRecommended -> Brush.linearGradient(listOf(StudioPurpleGlow.copy(alpha = 0.7f), StudioGold.copy(alpha = 0.5f)))
    else -> Brush.linearGradient(listOf(StudioCardBorder, StudioCardBorder))
  }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = if (isSelected) StudioSurfaceElevated else StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(if (isSelected) 1.5.dp else 1.dp, borderBrush, RoundedCornerShape(22.dp))
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = onSelect)
      .testTag("plan_card_${plan.tier.name.lowercase()}"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = plan.title,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioTextPrimary,
            )
            if (isCurrentActivePlan) {
              PlanBadge(text = "ACTIVE", highlight = true)
            } else if (plan.isRecommended) {
              PlanBadge(text = "RECOMMENDED", highlight = false)
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = plan.tagline,
            style = MaterialTheme.typography.bodyMedium,
            color = StudioTextSecondary,
          )
        }

        Column(horizontalAlignment = Alignment.End) {
          if (plan.tier == SubscriptionTier.FREE) {
            Text(
              text = "Free",
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
            Text(
              text = stringResource(R.string.premium_free_no_payment),
              style = MaterialTheme.typography.labelSmall,
              color = StudioTextSecondary,
            )
          } else if (!configuredPrice.isNullOrBlank()) {
            Text(
              text = configuredPrice,
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
            Text(
              text = "/ ${billingCycle.displayName.lowercase()}",
              style = MaterialTheme.typography.labelSmall,
              color = StudioTextSecondary,
            )
          } else {
            Text(
              text = "NPR —",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
            Text(
              text = stringResource(R.string.premium_price_unconfigured),
              style = MaterialTheme.typography.labelSmall,
              color = StudioTextSecondary,
              textAlign = TextAlign.End,
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        plan.features.forEach { feat ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = if (isSelected) StudioGoldBright else StudioPurpleGlow,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = feat,
              style = MaterialTheme.typography.bodyMedium,
              color = StudioTextPrimary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(2.dp))

      if (plan.tier == SubscriptionTier.FREE) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isCurrentActivePlan) StudioSuccess.copy(alpha = 0.14f) else StudioSurfaceElevated)
            .border(
              1.dp,
              if (isCurrentActivePlan) StudioSuccess.copy(alpha = 0.65f) else StudioCardBorder,
              RoundedCornerShape(14.dp),
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("free_plan_status_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (isCurrentActivePlan) {
              stringResource(R.string.premium_current_plan_label)
            } else {
              stringResource(R.string.premium_free_no_payment)
            },
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (isCurrentActivePlan) StudioSuccess else StudioTextSecondary,
          )
        }
      } else {
        val canPurchase = isBackendConfigured && !configuredPrice.isNullOrBlank() && !isCurrentActivePlan
        val buyLabel = when {
          isCurrentActivePlan -> stringResource(R.string.premium_current_plan_label)
          plan.tier == SubscriptionTier.PRO -> stringResource(R.string.premium_buy_pro_plan)
          else -> stringResource(R.string.premium_buy_premium_plan)
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StudioBlack.copy(alpha = 0.55f))
            .border(1.dp, StudioCardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(StudioSuccess.copy(alpha = 0.18f))
                .border(1.dp, StudioSuccess.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
              Text(
                text = stringResource(R.string.premium_esewa_name),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = StudioSuccess,
              )
            }
            Text(
              text = esewaEnvironmentLabel,
              style = MaterialTheme.typography.labelSmall,
              color = StudioTextSecondary,
            )
          }

          Text(
            text = configuredPrice ?: stringResource(R.string.premium_price_unconfigured),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (!configuredPrice.isNullOrBlank()) StudioGoldBright else StudioTextSecondary,
          )
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
              if (canPurchase) {
                Brush.horizontalGradient(listOf(StudioGoldBright, StudioGold, StudioOrange))
              } else {
                Brush.horizontalGradient(listOf(StudioSurfaceElevated, StudioSurfaceElevated))
              },
            )
            .border(
              1.dp,
              if (canPurchase) StudioGoldBright.copy(alpha = 0.5f) else StudioCardBorder,
              RoundedCornerShape(14.dp),
            )
            .clickable(enabled = canPurchase, onClick = onBuyPlan)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("buy_${plan.tier.name.lowercase()}_plan_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = buyLabel,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (canPurchase) StudioBlack else StudioTextSecondary,
          )
        }
      }
    }
  }
}

@Composable
private fun PlanBadge(text: String, highlight: Boolean) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(if (highlight) StudioSuccess.copy(alpha = 0.2f) else StudioPurpleGlow.copy(alpha = 0.25f))
      .border(1.dp, if (highlight) StudioSuccess else StudioPurpleGlow, RoundedCornerShape(50))
      .padding(horizontal = 8.dp, vertical = 2.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = if (highlight) StudioSuccess else StudioGoldBright,
    )
  }
}

@Composable
fun PlanComparisonTableCard(
  rows: List<PlanComparisonRow>,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, StudioCardBorder, RoundedCornerShape(22.dp))
      .testTag("plan_comparison_card"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(
        text = stringResource(R.string.premium_plan_comparison),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = StudioTextPrimary,
      )

      // Header Row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(StudioSurfaceElevated)
          .padding(horizontal = 10.dp, vertical = 8.dp),
      ) {
        Text("Feature", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextSecondary, modifier = Modifier.weight(1.4f))
        Text("Free", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
        Text("Pro", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StudioPurpleGlow, textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
        Text("Premium", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
      }

      rows.forEach { row ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(row.feature, style = MaterialTheme.typography.labelMedium, color = StudioTextPrimary, modifier = Modifier.weight(1.4f))
          Text(row.freeValue, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
          Text(row.proValue, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = StudioTextPrimary, textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
          Text(row.premiumValue, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
        }
      }
    }
  }
}
