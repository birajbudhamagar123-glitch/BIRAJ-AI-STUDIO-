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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.PaymentMethodChoice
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

@Composable
fun PaymentVerificationDialog(
  target: PendingCheckoutTarget,
  dialogState: PaymentVerificationUiState,
  isBackendConfigured: Boolean,
  errorMessage: String?,
  onDismiss: () -> Unit,
  onSubmit: (PaymentMethodChoice, String, String) -> Unit,
  onVerifyStatus: (String, Boolean) -> Unit,
  onRetry: () -> Unit,
) {
  val isTokenTarget = target is PendingCheckoutTarget.TokenPackage
  val storeBadge = if (isTokenTarget) "TOKEN STORE · TOKENS ONLY" else "TOOL ACCESS STORE · TOOLS ONLY"
  val itemTitle = when (target) {
    is PendingCheckoutTarget.TokenPackage -> "${target.pkg.planName} · ${target.pkg.tokenBalanceLabel}"
    is PendingCheckoutTarget.ToolAccessPlan ->
      "${target.plan.tier.title} (${target.plan.durationLabel}) · ${target.plan.accessSummary}"
  }
  val priceText = when (target) {
    is PendingCheckoutTarget.TokenPackage -> target.pkg.priceDisplay
    is PendingCheckoutTarget.ToolAccessPlan -> target.plan.formattedPrice
  }
  val separationNote = if (isTokenTarget) {
    "Strict Separation: Token purchases credit tokens only and do not unlock extra AI tools."
  } else {
    "Strict Separation: Tool Access plans unlock AI tools only and do not add token credits."
  }

  PaymentVerificationDialog(
    state = dialogState,
    itemTitle = itemTitle,
    priceText = priceText,
    storeBadge = storeBadge,
    separationNote = separationNote,
    isBackendConfigured = isBackendConfigured,
    errorMessage = errorMessage,
    onSubmitTransactionId = onSubmit,
    onCheckStatus = {
      if (dialogState is PaymentVerificationUiState.Pending) {
        onVerifyStatus(dialogState.purchaseId, dialogState.isTokenOrder)
      }
    },
    onRetry = onRetry,
    onDismiss = onDismiss,
  )
}

@Composable
fun PaymentVerificationDialog(
  state: PaymentVerificationUiState,
  itemTitle: String,
  priceText: String,
  storeBadge: String = "BIRAJ AI STUDIO · PAYMENT VERIFICATION",
  separationNote: String? = null,
  isBackendConfigured: Boolean = false,
  errorMessage: String? = null,
  onSubmitTransactionId: (PaymentMethodChoice, String, String) -> Unit,
  onCheckStatus: (() -> Unit)? = null,
  onRetry: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  var selectedMethod by rememberSaveable { mutableStateOf(PaymentMethodChoice.ESEWA_MANUAL_REF) }
  var referenceId by rememberSaveable(itemTitle) { mutableStateOf("") }
  var paymentNote by rememberSaveable(itemTitle) { mutableStateOf("") }

  val borderColors = when (state) {
    is PaymentVerificationUiState.Success -> listOf(StudioSuccess, StudioGoldBright)
    is PaymentVerificationUiState.Failure -> listOf(StudioDanger, StudioOrange)
    is PaymentVerificationUiState.Pending -> listOf(StudioGoldBright, StudioOrange)
    PaymentVerificationUiState.Form -> listOf(StudioPurpleGlow, StudioGoldBright)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = StudioSurface,
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 520.dp)
        .padding(horizontal = 18.dp, vertical = 24.dp)
        .border(1.5.dp, Brush.linearGradient(borderColors), RoundedCornerShape(24.dp))
        .testTag("payment_verification_dialog"),
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        DialogHeaderRow(
          storeBadge = storeBadge,
          heading = when (state) {
            PaymentVerificationUiState.Form -> "Submit Payment Verification"
            is PaymentVerificationUiState.Pending -> "Verification Pending"
            is PaymentVerificationUiState.Success -> "Payment Verified"
            is PaymentVerificationUiState.Failure -> "Verification Failed"
          },
          onDismiss = onDismiss,
        )

        when (state) {
          PaymentVerificationUiState.Form -> {
            OrderSummaryBox(
              itemTitle = itemTitle,
              priceText = priceText,
              separationNote = separationNote,
            )
            BackendHonestyBanner(isBackendConfigured = isBackendConfigured)
            PaymentMethodSelector(
              selectedMethod = selectedMethod,
              isBackendConfigured = isBackendConfigured,
              onSelectMethod = { selectedMethod = it },
            )
            OutlinedTextField(
              value = referenceId,
              onValueChange = { referenceId = it },
              label = { Text("Payment Reference / Transaction ID *") },
              placeholder = { Text("e.g. ESW-92837465 or Bank Voucher ID") },
              singleLine = true,
              colors = darkGoldFieldColors(focusedColor = StudioGoldBright),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("checkout_reference_input"),
            )
            OutlinedTextField(
              value = paymentNote,
              onValueChange = { paymentNote = it },
              label = { Text("Payer Note (Optional)") },
              placeholder = { Text("Sender name or remarks") },
              singleLine = true,
              colors = darkGoldFieldColors(focusedColor = StudioGold),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("checkout_note_input"),
            )
            if (!errorMessage.isNullOrBlank()) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioDanger.copy(alpha = 0.14f),
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, StudioDanger.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                  .testTag("payment_form_error"),
              ) {
                Text(
                  text = errorMessage,
                  style = MaterialTheme.typography.bodySmall,
                  color = StudioDanger,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(2.dp))
            GoldPrimaryDialogButton(
              label = "Submit Transaction ID",
              testTag = "submit_pending_payment_btn",
              onClick = { onSubmitTransactionId(selectedMethod, referenceId, paymentNote) },
            )
          }

          is PaymentVerificationUiState.Pending -> {
            VerificationStatusContent(
              icon = Icons.Outlined.HourglassTop,
              accentColor = StudioGoldBright,
              statusBadge = "PENDING VERIFICATION",
              title = "Awaiting Payment Confirmation",
              description = state.message,
              itemTitle = state.itemTitle,
              amountDisplay = state.amountDisplay,
              purchaseId = state.purchaseId,
              transactionReference = state.transactionReference,
              testTag = "payment_state_pending",
            )
            if (onCheckStatus != null) {
              OutlinedDialogButton(
                label = if (isBackendConfigured) "Check Verification Status" else "Recheck Backend Status",
                accentColor = StudioGoldBright,
                testTag = "check_payment_status_btn",
                onClick = onCheckStatus,
              )
            }
            GoldPrimaryDialogButton(
              label = "Done",
              testTag = "pending_done_btn",
              onClick = onDismiss,
            )
          }

          is PaymentVerificationUiState.Success -> {
            VerificationStatusContent(
              icon = Icons.Outlined.CheckCircle,
              accentColor = StudioSuccess,
              statusBadge = "VERIFIED & CREDITED",
              title = "Payment Verified Successfully",
              description = state.message,
              itemTitle = state.itemTitle,
              amountDisplay = state.amountDisplay,
              purchaseId = state.purchaseId,
              transactionReference = state.transactionReference,
              testTag = "payment_state_success",
            )
            GoldPrimaryDialogButton(
              label = "Continue to Studio",
              testTag = "success_continue_btn",
              onClick = onDismiss,
            )
          }

          is PaymentVerificationUiState.Failure -> {
            VerificationStatusContent(
              icon = Icons.Outlined.ErrorOutline,
              accentColor = StudioDanger,
              statusBadge = "VERIFICATION FAILED",
              title = "Could Not Verify Payment",
              description = state.reason,
              itemTitle = state.itemTitle.ifBlank { itemTitle },
              amountDisplay = state.amountDisplay.ifBlank { priceText },
              purchaseId = state.purchaseId ?: "Not Assigned",
              transactionReference = state.transactionReference.ifBlank { "—" },
              testTag = "payment_state_failure",
            )
            GoldPrimaryDialogButton(
              label = "Try Another Transaction ID",
              testTag = "failure_retry_btn",
              onClick = onRetry,
            )
            OutlinedDialogButton(
              label = "Close",
              accentColor = StudioTextSecondary,
              testTag = "failure_close_btn",
              onClick = onDismiss,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DialogHeaderRow(
  storeBadge: String,
  heading: String,
  onDismiss: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = storeBadge,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
        color = StudioGoldBright,
      )
      Text(
        text = heading,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = StudioTextPrimary,
      )
    }
    IconButton(
      onClick = onDismiss,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("close_checkout_dialog"),
    ) {
      Icon(imageVector = Icons.Outlined.Close, contentDescription = "Close dialog", tint = StudioTextSecondary)
    }
  }
}

@Composable
private fun OrderSummaryBox(
  itemTitle: String,
  priceText: String,
  separationNote: String?,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = StudioSurfaceElevated,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(text = itemTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
      Text(text = "Amount Payable: $priceText", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright)
      if (!separationNote.isNullOrBlank()) {
        Text(text = separationNote, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
      }
    }
  }
}

@Composable
private fun BackendHonestyBanner(isBackendConfigured: Boolean) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = StudioBlack,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, StudioPurpleGlow.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = if (isBackendConfigured) Icons.Outlined.VerifiedUser else Icons.Outlined.Info,
        contentDescription = null,
        tint = StudioGoldBright,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = if (isBackendConfigured) {
          "Complete payment via eSewa or bank transfer, then enter your Transaction Reference ID. Orders remain PENDING until verified."
        } else {
          "Automatic verification backend is not configured yet. Submitting your transaction ID stores the order in PENDING status; entitlements activate only after verification."
        },
        style = MaterialTheme.typography.bodySmall,
        color = StudioTextSecondary,
      )
    }
  }
}

@Composable
private fun PaymentMethodSelector(
  selectedMethod: PaymentMethodChoice,
  isBackendConfigured: Boolean,
  onSelectMethod: (PaymentMethodChoice) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = "Select Payment Method",
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = StudioTextPrimary,
    )
    PaymentMethodChoice.entries.forEach { method ->
      val selected = selectedMethod == method
      val enabled = method != PaymentMethodChoice.ESEWA_MERCHANT || isBackendConfigured
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) StudioSurfaceElevated else StudioBlack,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            1.dp,
            when {
              !enabled -> StudioCardBorder.copy(alpha = 0.4f)
              selected -> StudioGoldBright
              else -> StudioCardBorder
            },
            RoundedCornerShape(14.dp),
          )
          .clip(RoundedCornerShape(14.dp))
          .clickable(enabled = enabled) { onSelectMethod(method) },
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = if (enabled) method.displayName else "${method.displayName} (Backend Unconfigured)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = if (enabled) {
              if (selected) StudioGoldBright else StudioTextPrimary
            } else {
              StudioTextSecondary.copy(alpha = 0.6f)
            },
          )
          Text(text = method.subtitle, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
        }
      }
    }
  }
}

@Composable
private fun VerificationStatusContent(
  icon: ImageVector,
  accentColor: Color,
  statusBadge: String,
  title: String,
  description: String,
  itemTitle: String,
  amountDisplay: String,
  purchaseId: String,
  transactionReference: String,
  testTag: String,
) {
  Column(
    modifier = Modifier.fillMaxWidth().testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(64.dp)
        .clip(CircleShape)
        .background(accentColor.copy(alpha = 0.14f))
        .border(1.5.dp, accentColor.copy(alpha = 0.7f), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(imageVector = icon, contentDescription = statusBadge, tint = accentColor, modifier = Modifier.size(34.dp))
    }

    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(50))
        .background(accentColor.copy(alpha = 0.16f))
        .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(50))
        .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
      Text(
        text = statusBadge,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
        color = accentColor,
      )
    }

    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      color = StudioTextPrimary,
      textAlign = TextAlign.Center,
    )

    Text(
      text = description,
      style = MaterialTheme.typography.bodySmall,
      color = StudioTextSecondary,
      textAlign = TextAlign.Center,
    )

    Surface(
      shape = RoundedCornerShape(16.dp),
      color = StudioBlack,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ReceiptMetaRow("Item", itemTitle)
        ReceiptMetaRow("Amount", amountDisplay)
        ReceiptMetaRow("Order ID", purchaseId)
        ReceiptMetaRow("Transaction ID", transactionReference)
      }
    }
  }
}

@Composable
private fun ReceiptMetaRow(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = StudioTextPrimary,
      modifier = Modifier.padding(start = 12.dp),
    )
  }
}

@Composable
private fun GoldPrimaryDialogButton(
  label: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 50.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.horizontalGradient(listOf(StudioGoldBright, StudioGold, StudioOrange)))
      .clickable(onClick = onClick)
      .padding(vertical = 12.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
      color = StudioBlack,
    )
  }
}

@Composable
private fun OutlinedDialogButton(
  label: String,
  accentColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(StudioSurfaceElevated)
      .border(1.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 12.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
      color = accentColor,
    )
  }
}

@Composable
private fun darkGoldFieldColors(focusedColor: Color) = OutlinedTextFieldDefaults.colors(
  focusedContainerColor = StudioBlack,
  unfocusedContainerColor = StudioBlack,
  focusedBorderColor = focusedColor,
  unfocusedBorderColor = StudioCardBorder,
  focusedTextColor = StudioTextPrimary,
  unfocusedTextColor = StudioTextPrimary,
  cursorColor = StudioGoldBright,
)
