package com.example.ui.commerce

import androidx.compose.runtime.Composable
import com.example.model.TokenPackageSpec

@Composable
fun TokenMenuScreen(
  uiState: CommerceUiState,
  onBack: () -> Unit,
  onSelectTab: (TokenMenuTab) -> Unit,
  onBuyPackage: (TokenPackageSpec) -> Unit,
  onVerifyPendingOrder: (String) -> Unit,
) {
  TokenStoreScreen(
    uiState = uiState,
    isDemoPreview = false,
    onBack = onBack,
    onSelectTab = onSelectTab,
    onBuyPackage = onBuyPackage,
    onVerifyPendingOrder = onVerifyPendingOrder,
  )
}
