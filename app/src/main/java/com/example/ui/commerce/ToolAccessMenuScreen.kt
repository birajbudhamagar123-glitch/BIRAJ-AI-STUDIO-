package com.example.ui.commerce

import androidx.compose.runtime.Composable
import com.example.model.CreativeToolSpec
import com.example.model.ToolAccessPlanSpec

@Composable
fun ToolAccessMenuScreen(
  uiState: CommerceUiState,
  onBack: () -> Unit,
  onSelectTab: (ToolAccessMenuTab) -> Unit,
  onBuyPlan: (ToolAccessPlanSpec) -> Unit,
  onVerifyPendingOrder: (String) -> Unit,
  onOpenUnlockedTool: ((CreativeToolSpec) -> Unit)? = null,
) {
  ToolAccessStoreScreen(
    uiState = uiState,
    onBack = onBack,
    onSelectTab = onSelectTab,
    onBuyPlan = onBuyPlan,
    onVerifyPendingOrder = onVerifyPendingOrder,
    onOpenUnlockedTool = onOpenUnlockedTool,
  )
}
