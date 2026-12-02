package com.example.ui.commerce

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.PaymentVerificationStatus
import com.example.model.TokenPackageSpec
import com.example.model.ToolAccessDurationUnit
import com.example.model.ToolAccessPlanSpec
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
internal fun AdminOrderReviewCard(
  storeLabel: String,
  title: String,
  subtitle: String,
  status: PaymentVerificationStatus,
  modifier: Modifier = Modifier,
  onApprove: () -> Unit,
  onReject: () -> Unit,
) {
  val targetStatusColor = when (status) {
    PaymentVerificationStatus.VERIFIED -> StudioSuccess
    PaymentVerificationStatus.PENDING -> StudioGoldBright
    PaymentVerificationStatus.REJECTED -> StudioDanger
  }
  val statusColor by animateColorAsState(
    targetValue = targetStatusColor,
    animationSpec = tween(240),
    label = "adminOrderStatusColor",
  )
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = storeLabel,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioGold,
        )
        AnimatedContent(
          targetState = status,
          transitionSpec = {
            (fadeIn(tween(200)) + scaleIn(animationSpec = tween(200), initialScale = 0.9f)) togetherWith fadeOut(tween(150))
          },
          label = "adminOrderStatusBadge",
        ) { animatedStatus ->
          Text(
            text = animatedStatus.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = statusColor,
          )
        }
      }
      Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
      AnimatedVisibility(
        visible = status == PaymentVerificationStatus.PENDING,
        enter = fadeIn(tween(200)) + expandVertically(tween(200)),
        exit = fadeOut(tween(160)) + shrinkVertically(tween(160)),
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          AdminCompactActionButton("Approve", accent = StudioSuccess, onClick = onApprove)
          AdminCompactActionButton("Reject", accent = StudioDanger, onClick = onReject)
        }
      }
    }
  }
}

@Composable
internal fun AdminCompactActionButton(
  label: String,
  accent: Color = StudioGoldBright,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .heightIn(min = 42.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(StudioSurfaceElevated)
      .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = accent)
  }
}

@Composable
internal fun EditTokenPackagePriceDialog(
  pkg: TokenPackageSpec,
  onDismiss: () -> Unit,
  onResetDefault: () -> Unit,
  onSave: (Long, String, Long, String) -> Unit,
) {
  var amountText by rememberSaveable(pkg.tier.name) { mutableStateOf(pkg.tokenAmount.toString()) }
  var labelText by rememberSaveable(pkg.tier.name) { mutableStateOf(pkg.tokenBalanceLabel) }
  var priceText by rememberSaveable(pkg.tier.name) { mutableStateOf(pkg.priceNpr.toString()) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = StudioSurface,
      modifier = Modifier.fillMaxWidth().border(1.dp, StudioGold, RoundedCornerShape(20.dp)),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Edit ${pkg.planName}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
        if (!pkg.isUnlimited) {
          OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Token Amount") },
            singleLine = true,
            colors = adminDialogFieldColors(),
          )
          OutlinedTextField(
            value = labelText,
            onValueChange = { labelText = it },
            label = { Text("Display Balance Label") },
            singleLine = true,
            colors = adminDialogFieldColors(),
          )
        }
        OutlinedTextField(
          value = priceText,
          onValueChange = { priceText = it },
          label = { Text("Price (NPR)") },
          singleLine = true,
          colors = adminDialogFieldColors(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          AdminCompactActionButton("Cancel", accent = StudioTextSecondary, onClick = onDismiss)
          AdminCompactActionButton("Reset", accent = StudioDanger, onClick = onResetDefault)
          AdminCompactActionButton("Save", accent = StudioGoldBright) {
            val amount = amountText.toLongOrNull() ?: pkg.tokenAmount
            val price = priceText.toLongOrNull() ?: pkg.priceNpr
            onSave(amount, labelText, price, "NPR $price")
          }
        }
      }
    }
  }
}

@Composable
internal fun EditToolPlanPriceDialog(
  plan: ToolAccessPlanSpec,
  onDismiss: () -> Unit,
  onResetDefault: () -> Unit,
  onSave: (String, Int, ToolAccessDurationUnit, Long, Int) -> Unit,
) {
  var durationLabel by rememberSaveable(plan.id) { mutableStateOf(plan.durationLabel) }
  var durationCount by rememberSaveable(plan.id) { mutableStateOf(plan.durationCount.toString()) }
  var priceText by rememberSaveable(plan.id) { mutableStateOf(plan.priceNpr.toString()) }
  var additionalToolsText by rememberSaveable(plan.id) { mutableStateOf(plan.additionalTools.toString()) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = StudioSurface,
      modifier = Modifier.fillMaxWidth().border(1.dp, StudioGold, RoundedCornerShape(20.dp)),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Edit ${plan.tier.title} (${plan.durationLabel})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
        OutlinedTextField(
          value = durationLabel,
          onValueChange = { durationLabel = it },
          label = { Text("Duration Label") },
          singleLine = true,
          colors = adminDialogFieldColors(),
        )
        OutlinedTextField(
          value = durationCount,
          onValueChange = { durationCount = it },
          label = { Text("Duration Count") },
          singleLine = true,
          colors = adminDialogFieldColors(),
        )
        OutlinedTextField(
          value = priceText,
          onValueChange = { priceText = it },
          label = { Text("Price (NPR)") },
          singleLine = true,
          colors = adminDialogFieldColors(),
        )
        OutlinedTextField(
          value = additionalToolsText,
          onValueChange = { additionalToolsText = it },
          label = { Text("Additional Tools") },
          singleLine = true,
          colors = adminDialogFieldColors(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          AdminCompactActionButton("Cancel", accent = StudioTextSecondary, onClick = onDismiss)
          AdminCompactActionButton("Reset", accent = StudioDanger, onClick = onResetDefault)
          AdminCompactActionButton("Save", accent = StudioGoldBright) {
            onSave(
              durationLabel,
              durationCount.toIntOrNull() ?: plan.durationCount,
              plan.durationUnit,
              priceText.toLongOrNull() ?: plan.priceNpr,
              additionalToolsText.toIntOrNull() ?: plan.additionalTools,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun adminDialogFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedContainerColor = StudioBlack,
  unfocusedContainerColor = StudioBlack,
  focusedBorderColor = StudioGoldBright,
  unfocusedBorderColor = StudioCardBorder,
  focusedTextColor = StudioTextPrimary,
  unfocusedTextColor = StudioTextPrimary,
  cursorColor = StudioGoldBright,
)
