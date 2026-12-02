package com.example.ui.commerce

import androidx.compose.runtime.Composable
import com.example.model.TokenTier
import com.example.model.ToolAccessDurationUnit
import com.example.model.ToolAccessPlanSpec

@Composable
fun AdminControlScreen(
  uiState: CommerceUiState,
  onBack: () -> Unit,
  onSelectTab: (AdminMenuTab) -> Unit,
  onAuthenticateAdmin: (String) -> Unit,
  onSignOutAdmin: () -> Unit,
  onApproveTokenOrder: (String) -> Unit,
  onRejectTokenOrder: (String, String) -> Unit,
  onApproveToolOrder: (String) -> Unit,
  onRejectToolOrder: (String, String) -> Unit,
  onAdjustUserTokens: (Long, Boolean?) -> Unit,
  onRevokeEntitlement: (String) -> Unit,
  onSaveTokenOverride: (TokenTier, Long, String, Long, String) -> Unit,
  onSaveToolPlanOverride: (ToolAccessPlanSpec, String, Int, ToolAccessDurationUnit, Long, Int) -> Unit,
  onResetTokenOverride: (TokenTier) -> Unit = {},
  onResetToolPlanOverride: (String) -> Unit = {},
) {
  AdminDashboardScreen(
    uiState = uiState,
    onBack = onBack,
    onSelectTab = onSelectTab,
    onAuthenticateAdmin = onAuthenticateAdmin,
    onSignOutAdmin = onSignOutAdmin,
    onApproveTokenOrder = onApproveTokenOrder,
    onRejectTokenOrder = onRejectTokenOrder,
    onApproveToolOrder = onApproveToolOrder,
    onRejectToolOrder = onRejectToolOrder,
    onAdjustUserTokens = onAdjustUserTokens,
    onRevokeEntitlement = onRevokeEntitlement,
    onSaveTokenOverride = onSaveTokenOverride,
    onResetTokenOverride = onResetTokenOverride,
    onSaveToolPlanOverride = onSaveToolPlanOverride,
    onResetToolPlanOverride = onResetToolPlanOverride,
  )
}
