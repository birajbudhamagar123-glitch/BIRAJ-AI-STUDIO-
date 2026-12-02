package com.example.ui.commerce

import androidx.compose.runtime.Composable
import com.example.model.PaymentMethodChoice

@Composable
fun PurchaseVerificationDialog(
  target: PendingCheckoutTarget,
  isBackendConfigured: Boolean,
  errorMessage: String?,
  onDismiss: () -> Unit,
  onSubmit: (PaymentMethodChoice, String, String) -> Unit,
  dialogState: PaymentVerificationUiState = PaymentVerificationUiState.Form,
  onVerifyStatus: (String, Boolean) -> Unit = { _, _ -> },
  onRetry: () -> Unit = {},
) {
  PaymentVerificationDialog(
    target = target,
    dialogState = dialogState,
    isBackendConfigured = isBackendConfigured,
    errorMessage = errorMessage,
    onDismiss = onDismiss,
    onSubmit = onSubmit,
    onVerifyStatus = onVerifyStatus,
    onRetry = onRetry,
  )
}
