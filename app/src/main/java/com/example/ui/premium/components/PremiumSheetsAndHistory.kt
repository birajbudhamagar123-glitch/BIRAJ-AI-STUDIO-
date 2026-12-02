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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AccountEntitlementState
import com.example.model.BillingCycle
import com.example.model.EsewaConfigState
import com.example.model.PaymentFlowScreenState
import com.example.model.PaymentHistoryRecord
import com.example.model.PaymentRecordStatus
import com.example.model.SubscriptionPlanSpec
import com.example.model.SubscriptionTier
import com.example.ui.premium.PremiumOperationState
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
fun PaymentHistorySection(
  records: List<PaymentHistoryRecord>,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, StudioCardBorder, RoundedCornerShape(22.dp))
      .testTag("payment_history_section"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.ReceiptLong,
          contentDescription = null,
          tint = StudioGoldBright,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = stringResource(R.string.premium_payment_history),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = StudioTextPrimary,
        )
      }

      if (records.isEmpty()) {
        Text(
          text = stringResource(R.string.premium_empty_history),
          style = MaterialTheme.typography.bodyMedium,
          color = StudioTextSecondary,
        )
      } else {
        records.forEach { rec ->
          val statusColor = when (rec.status) {
            PaymentRecordStatus.VERIFIED -> StudioSuccess
            PaymentRecordStatus.PENDING -> StudioGoldBright
            PaymentRecordStatus.FAILED -> StudioDanger
            PaymentRecordStatus.CANCELED -> StudioTextSecondary
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, StudioCardBorder, RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${rec.planTitle} · ${rec.billingCycleLabel}",
                  style = MaterialTheme.typography.titleSmall,
                  color = StudioTextPrimary,
                )
                Text(
                  text = "${formatTimestamp(rec.timestampEpochMs)} · ${rec.referenceNote}",
                  style = MaterialTheme.typography.labelSmall,
                  color = StudioTextSecondary,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = rec.amountDisplay,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = StudioGoldBright,
                )
                Text(
                  text = rec.status.name,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = statusColor,
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurePaymentCheckoutSheet(
  plan: SubscriptionPlanSpec,
  billingCycle: BillingCycle,
  configuredPrice: String?,
  esewaConfig: EsewaConfigState,
  paymentFlowState: PaymentFlowScreenState,
  onContinueToPayment: () -> Unit,
  onEsewaWebSuccess: (transactionUuid: String, encodedData: String?) -> Unit,
  onEsewaWebFailure: (transactionUuid: String, reason: String) -> Unit,
  onEsewaWebCanceled: (transactionUuid: String) -> Unit,
  onRecheckPendingStatus: (transactionUuid: String) -> Unit,
  onRetryCheckout: () -> Unit,
  onDismiss: () -> Unit,
) {
  if (paymentFlowState is PaymentFlowScreenState.WebCheckout) {
    EsewaCheckoutWebDialog(
      session = paymentFlowState.session,
      onSuccessRedirect = onEsewaWebSuccess,
      onFailureRedirect = onEsewaWebFailure,
      onCancel = onEsewaWebCanceled,
    )
    return
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = StudioSurface,
    contentColor = StudioTextPrimary,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp)
        .testTag("secure_payment_checkout_sheet"),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      when (paymentFlowState) {
        PaymentFlowScreenState.CheckoutSummary -> {
          val canContinue = esewaConfig.isBackendConfigured && !configuredPrice.isNullOrBlank()
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.VerifiedUser,
              contentDescription = null,
              tint = StudioGoldBright,
              modifier = Modifier.size(24.dp),
            )
            Text(
              text = "eSewa Secure Checkout",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioTextPrimary,
            )
          }

          Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, StudioPurpleGlow.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${plan.title} · ${billingCycle.displayName}",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = StudioGoldBright,
                )
                Text(
                  text = configuredPrice ?: stringResource(R.string.premium_price_unconfigured),
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (!configuredPrice.isNullOrBlank()) StudioTextPrimary else StudioTextSecondary,
                )
              }
              Text(
                text = "Includes ${plan.monthlyCredits} monthly AI credits & ${plan.premiumToolsAccessLabel}. Unlocks only after backend eSewa verification.",
                style = MaterialTheme.typography.bodyMedium,
                color = StudioTextSecondary,
              )
            }
          }

          // eSewa Payment Option Card
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.5.dp, StudioSuccess.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
              .testTag("checkout_esewa_option_card"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(StudioSuccess.copy(alpha = 0.16f))
                  .border(1.dp, StudioSuccess.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AccountBalanceWallet,
                  contentDescription = stringResource(R.string.premium_esewa_name),
                  tint = StudioSuccess,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.premium_esewa_name),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = StudioTextPrimary,
                )
                Text(
                  text = stringResource(R.string.premium_esewa_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = StudioTextSecondary,
                )
              }
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(50))
                  .background(StudioBlack)
                  .border(1.dp, StudioGold.copy(alpha = 0.5f), RoundedCornerShape(50))
                  .padding(horizontal = 8.dp, vertical = 4.dp),
              ) {
                Text(
                  text = esewaConfig.environment.label.uppercase(),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = StudioGoldBright,
                )
              }
            }
          }

          if (!canContinue) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = StudioDanger.copy(alpha = 0.14f),
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, StudioDanger.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                .testTag("checkout_error_banner"),
            ) {
              Text(
                text = stringResource(R.string.premium_backend_required),
                style = MaterialTheme.typography.bodyMedium,
                color = StudioDanger,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                if (canContinue) {
                  Brush.horizontalGradient(listOf(StudioGoldBright, StudioGold, StudioOrange))
                } else {
                  Brush.horizontalGradient(listOf(StudioSurfaceElevated, StudioSurfaceElevated))
                },
              )
              .border(
                1.dp,
                if (canContinue) Color.Transparent else StudioCardBorder,
                RoundedCornerShape(14.dp),
              )
              .clickable(enabled = canContinue, onClick = onContinueToPayment)
              .padding(vertical = 14.dp)
              .testTag("continue_to_payment_button"),
            contentAlignment = Alignment.Center,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = if (canContinue) StudioBlack else StudioTextSecondary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = stringResource(R.string.premium_continue_to_payment),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (canContinue) StudioBlack else StudioTextSecondary,
              )
            }
          }
        }

        is PaymentFlowScreenState.Initiating,
        is PaymentFlowScreenState.Verifying -> {
          val msg = when (paymentFlowState) {
            is PaymentFlowScreenState.Initiating -> paymentFlowState.message
            is PaymentFlowScreenState.Verifying -> paymentFlowState.message
            else -> ""
          }
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 24.dp)
              .testTag("payment_loading_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            CircularProgressIndicator(color = StudioGoldBright, strokeWidth = 3.dp)
            Text(
              text = msg,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
              color = StudioTextPrimary,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Validating official eSewa Merchant transaction status via secure backend…",
              style = MaterialTheme.typography.bodySmall,
              color = StudioTextSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }

        is PaymentFlowScreenState.Pending -> {
          PaymentResultScreenCard(
            icon = Icons.Rounded.HourglassTop,
            accentColor = StudioGoldBright,
            title = stringResource(R.string.premium_payment_pending_title),
            subtitle = "${paymentFlowState.planTitle} · ${paymentFlowState.billingCycleLabel} · ${paymentFlowState.amountDisplay}",
            detail = "${paymentFlowState.message}\n\nTransaction UUID: ${paymentFlowState.transactionUuid}",
            primaryButtonText = stringResource(R.string.premium_check_payment_status),
            onPrimaryClick = { onRecheckPendingStatus(paymentFlowState.transactionUuid) },
            secondaryButtonText = stringResource(R.string.action_close),
            onSecondaryClick = onDismiss,
            tag = "payment_pending_screen",
          )
        }

        is PaymentFlowScreenState.Success -> {
          PaymentResultScreenCard(
            icon = Icons.Rounded.CheckCircle,
            accentColor = StudioSuccess,
            title = stringResource(R.string.premium_payment_success_title),
            subtitle = "${paymentFlowState.planTitle} · ${paymentFlowState.billingCycleLabel} · ${paymentFlowState.amountDisplay}",
            detail = "eSewa payment verified securely on backend.\nUnlocked ${paymentFlowState.creditsGranted} AI credits & all 100 tools.\nTransaction ID: ${paymentFlowState.transactionId}",
            primaryButtonText = stringResource(R.string.premium_done_start_creating),
            onPrimaryClick = onDismiss,
            tag = "payment_success_screen",
          )
        }

        is PaymentFlowScreenState.Failed -> {
          PaymentResultScreenCard(
            icon = Icons.Rounded.ErrorOutline,
            accentColor = StudioDanger,
            title = stringResource(R.string.premium_payment_failed_title),
            subtitle = "${paymentFlowState.planTitle} · ${paymentFlowState.amountDisplay}",
            detail = paymentFlowState.reason + (paymentFlowState.transactionUuid?.let { "\nTx: $it" } ?: ""),
            primaryButtonText = stringResource(R.string.premium_try_again),
            onPrimaryClick = onRetryCheckout,
            secondaryButtonText = stringResource(R.string.action_close),
            onSecondaryClick = onDismiss,
            tag = "payment_failed_screen",
          )
        }

        is PaymentFlowScreenState.WebCheckout -> Unit
      }
    }
  }
}

@Composable
private fun PaymentResultScreenCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accentColor: Color,
  title: String,
  subtitle: String,
  detail: String,
  primaryButtonText: String,
  onPrimaryClick: () -> Unit,
  secondaryButtonText: String? = null,
  onSecondaryClick: (() -> Unit)? = null,
  tag: String,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag(tag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(64.dp)
        .clip(CircleShape)
        .background(accentColor.copy(alpha = 0.16f))
        .border(1.5.dp, accentColor, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(imageVector = icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(34.dp))
    }

    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
      color = StudioTextPrimary,
      textAlign = TextAlign.Center,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
      color = StudioGoldBright,
      textAlign = TextAlign.Center,
    )

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = StudioSurfaceElevated,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
    ) {
      Text(
        text = detail,
        style = MaterialTheme.typography.bodyMedium,
        color = StudioTextSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(14.dp),
      )
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 50.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(Brush.horizontalGradient(listOf(StudioGoldBright, StudioGold, StudioOrange)))
        .clickable(onClick = onPrimaryClick)
        .padding(vertical = 13.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = primaryButtonText,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = StudioBlack,
      )
    }

    if (secondaryButtonText != null && onSecondaryClick != null) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(StudioSurfaceElevated)
          .border(1.dp, StudioCardBorder, RoundedCornerShape(14.dp))
          .clickable(onClick = onSecondaryClick)
          .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = secondaryButtonText,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = StudioTextPrimary,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageSubscriptionSheet(
  entitlement: AccountEntitlementState,
  isBillingConfigured: Boolean,
  operationState: PremiumOperationState,
  onRestorePurchases: () -> Unit,
  onDowngradeToFree: () -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = StudioSurface,
    contentColor = StudioTextPrimary,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp)
        .testTag("manage_subscription_sheet"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(R.string.premium_manage_subscription),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = StudioTextPrimary,
      )

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Current Plan: ${entitlement.activeTier.displayName}", style = MaterialTheme.typography.titleSmall, color = StudioGoldBright)
          Text(
            text = if (isBillingConfigured) "eSewa Merchant Backend Connected" else "Payment Backend: Not Configured",
            style = MaterialTheme.typography.bodyMedium,
            color = StudioTextSecondary,
          )
          entitlement.lastTransactionId?.let { tx ->
            Text("Verified Tx: $tx", style = MaterialTheme.typography.labelSmall, color = StudioSuccess)
          }
        }
      }

      if (operationState is PremiumOperationState.Error) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = StudioDanger.copy(alpha = 0.14f),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, StudioDanger.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
        ) {
          Text(
            text = operationState.message,
            style = MaterialTheme.typography.bodyMedium,
            color = StudioDanger,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      val isLoading = operationState is PremiumOperationState.Loading
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(StudioSurfaceElevated)
          .border(1.dp, StudioPurpleGlow.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
          .clickable(enabled = !isLoading, onClick = onRestorePurchases)
          .padding(vertical = 12.dp)
          .testTag("restore_purchases_button"),
        contentAlignment = Alignment.Center,
      ) {
        if (isLoading) {
          CircularProgressIndicator(color = StudioGoldBright, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
        } else {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(imageVector = Icons.Outlined.Restore, contentDescription = null, tint = StudioGoldBright, modifier = Modifier.size(18.dp))
            Text(
              text = stringResource(R.string.premium_restore_purchases),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioTextPrimary,
            )
          }
        }
      }

      if (entitlement.activeTier != SubscriptionTier.FREE) {
        Spacer(modifier = Modifier.height(2.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(StudioDanger.copy(alpha = 0.14f))
            .border(1.dp, StudioDanger.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable(onClick = onDowngradeToFree)
            .padding(vertical = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Cancel Subscription (Return to Free)",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = StudioDanger,
          )
        }
      }
    }
  }
}

private fun formatTimestamp(epochMs: Long): String {
  if (epochMs <= 0L) return "Recent"
  return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMs))
}
