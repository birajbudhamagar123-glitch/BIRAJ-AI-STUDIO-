package com.example.ui.premium

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.PremiumCatalog
import com.example.model.SubscriptionTier
import com.example.ui.components.GlobalLoadingOverlay
import com.example.ui.premium.components.BillingCycleToggle
import com.example.ui.premium.components.ManageSubscriptionSheet
import com.example.ui.premium.components.PaymentHistorySection
import com.example.ui.premium.components.PlanComparisonTableCard
import com.example.ui.premium.components.PremiumMembershipCard
import com.example.ui.premium.components.SecurePaymentCheckoutSheet
import com.example.ui.premium.components.SubscriptionPlanCard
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
fun PremiumScreen(
  viewModel: PremiumViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val selectedPlan = PremiumCatalog.planFor(uiState.selectedPlanTier)
  val selectedPrice = uiState.configuredPrices[uiState.selectedPlanTier to uiState.selectedBillingCycle]

  Scaffold(
    containerColor = StudioBlack,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(StudioBlack)
        .drawBehind {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(StudioPurpleGlow.copy(alpha = 0.25f), StudioGold.copy(alpha = 0.08f), Color.Transparent),
              center = Offset(size.width * 0.5f, size.height * 0.08f),
              radius = size.maxDimension * 0.65f,
            ),
            radius = size.maxDimension * 0.65f,
            center = Offset(size.width * 0.5f, size.height * 0.08f),
          )
        }
        .statusBarsPadding()
        .padding(bottom = innerPadding.calculateBottomPadding()),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 860.dp)
          .fillMaxSize()
          .testTag("premium_screen"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        item(key = "premium_header") {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange))),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = stringResource(R.string.studio_brand_name),
                    tint = StudioBlack,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Text(
                  text = stringResource(R.string.studio_brand_name),
                  style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                  color = StudioGold,
                )
              }

              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(50))
                  .background(StudioSurfaceElevated)
                  .border(1.dp, StudioPurpleGlow.copy(alpha = 0.55f), RoundedCornerShape(50))
                  .padding(horizontal = 10.dp, vertical = 4.dp),
              ) {
                Text(
                  text = uiState.entitlement.activeTier.displayName.uppercase(),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = StudioGoldBright,
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.premium_title),
              style = MaterialTheme.typography.displaySmall,
              color = StudioTextPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(R.string.premium_subtitle),
              style = MaterialTheme.typography.bodyLarge,
              color = StudioTextSecondary,
            )
          }
        }

        if (!uiState.isBillingConfigured) {
          item(key = "billing_config_notice") {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = StudioSurface,
              modifier = Modifier
                .fillMaxWidth()
                .border(
                  1.dp,
                  Brush.horizontalGradient(listOf(StudioPurpleGlow.copy(alpha = 0.5f), StudioGold.copy(alpha = 0.45f))),
                  RoundedCornerShape(14.dp),
                )
                .testTag("billing_unconfigured_banner"),
            ) {
              Text(
                text = stringResource(R.string.premium_billing_unconfigured_banner),
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextSecondary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              )
            }
          }
        }

        if (uiState.operationState !is PremiumOperationState.Idle) {
          item(key = "operation_banner") {
            OperationStatusBanner(
              state = uiState.operationState,
              onDismiss = viewModel::dismissOperationState,
            )
          }
        }

        item(key = "membership_card") {
          PremiumMembershipCard(
            entitlement = uiState.entitlement,
            onManageSubscription = viewModel::openManageSubscriptionSheet,
          )
        }

        item(key = "billing_cycle_toggle") {
          BillingCycleToggle(
            selectedCycle = uiState.selectedBillingCycle,
            onSelectCycle = viewModel::selectBillingCycle,
          )
        }

        items(
          items = uiState.plans,
          key = { it.tier.name },
        ) { plan ->
          SubscriptionPlanCard(
            plan = plan,
            billingCycle = uiState.selectedBillingCycle,
            configuredPrice = uiState.configuredPrices[plan.tier to uiState.selectedBillingCycle],
            isBackendConfigured = uiState.esewaConfig.isBackendConfigured,
            esewaEnvironmentLabel = uiState.esewaConfig.environment.label,
            isSelected = uiState.selectedPlanTier == plan.tier,
            isCurrentActivePlan = uiState.entitlement.activeTier == plan.tier,
            onSelect = { viewModel.selectPlanTier(plan.tier) },
            onBuyPlan = { viewModel.buyPlan(plan.tier) },
          )
        }

        item(key = "upgrade_now_cta") {
          val canUpgrade = uiState.esewaConfig.isBackendConfigured &&
            !selectedPrice.isNullOrBlank() &&
            uiState.selectedPlanTier != SubscriptionTier.FREE &&
            uiState.selectedPlanTier != uiState.entitlement.activeTier
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 54.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(
                if (canUpgrade) {
                  Brush.horizontalGradient(listOf(StudioGoldBright, StudioGold, StudioOrange))
                } else {
                  Brush.horizontalGradient(listOf(StudioSurfaceElevated, StudioSurfaceElevated))
                },
              )
              .border(
                1.dp,
                if (canUpgrade) Color.Transparent else StudioCardBorder,
                RoundedCornerShape(16.dp),
              )
              .clickable(enabled = canUpgrade, onClick = viewModel::openPaymentCheckoutSheet)
              .padding(vertical = 14.dp)
              .testTag("upgrade_now_button"),
            contentAlignment = Alignment.Center,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = if (canUpgrade) StudioBlack else StudioTextSecondary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = when {
                  uiState.selectedPlanTier == uiState.entitlement.activeTier -> stringResource(R.string.premium_current_plan_label)
                  uiState.selectedPlanTier == SubscriptionTier.FREE -> "Select Pro or Premium to Upgrade"
                  canUpgrade -> "${stringResource(R.string.premium_upgrade_now)} · ${selectedPlan.title} via ${stringResource(R.string.premium_esewa_name)}"
                  else -> "${selectedPlan.title} · Backend Not Configured"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (canUpgrade) StudioBlack else StudioTextSecondary,
              )
            }
          }
        }

        item(key = "plan_comparison") {
          PlanComparisonTableCard(rows = uiState.comparisonRows)
        }

        item(key = "payment_history") {
          PaymentHistorySection(records = uiState.paymentHistory)
        }
      }
    }
  }

  if (uiState.showPaymentCheckoutSheet) {
    SecurePaymentCheckoutSheet(
      plan = selectedPlan,
      billingCycle = uiState.selectedBillingCycle,
      configuredPrice = selectedPrice,
      esewaConfig = uiState.esewaConfig,
      paymentFlowState = uiState.paymentFlowState,
      onContinueToPayment = viewModel::continueToEsewaPayment,
      onEsewaWebSuccess = viewModel::onEsewaWebSuccess,
      onEsewaWebFailure = viewModel::onEsewaWebFailure,
      onEsewaWebCanceled = viewModel::onEsewaWebCanceled,
      onRecheckPendingStatus = viewModel::recheckPendingPaymentStatus,
      onRetryCheckout = viewModel::retryEsewaCheckout,
      onDismiss = viewModel::dismissPaymentCheckoutSheet,
    )
  }

  if (uiState.showManageSubscriptionSheet) {
    ManageSubscriptionSheet(
      entitlement = uiState.entitlement,
      isBillingConfigured = uiState.isBillingConfigured,
      operationState = uiState.operationState,
      onRestorePurchases = viewModel::restorePurchases,
      onDowngradeToFree = viewModel::downgradeToFreePlan,
      onDismiss = viewModel::dismissManageSubscriptionSheet,
    )
  }

  val loadingState = uiState.operationState as? PremiumOperationState.Loading
  GlobalLoadingOverlay(
    visible = loadingState != null,
    title = loadingState?.message ?: "Processing…",
    subtitle = "Please wait while we verify securely.",
  )
}

@Composable
private fun OperationStatusBanner(
  state: PremiumOperationState,
  onDismiss: () -> Unit,
) {
  val (bg, border, textColor, label) = when (state) {
    is PremiumOperationState.Loading -> listOf(
      StudioSurfaceElevated,
      StudioPurpleGlow,
      StudioTextPrimary,
      state.message,
    )
    is PremiumOperationState.Success -> listOf(
      StudioSuccess.copy(alpha = 0.14f),
      StudioSuccess,
      StudioSuccess,
      state.message,
    )
    is PremiumOperationState.Error -> listOf(
      StudioDanger.copy(alpha = 0.14f),
      StudioDanger,
      StudioDanger,
      state.message,
    )
    PremiumOperationState.Idle -> return
  }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bg as Color,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, (border as Color).copy(alpha = 0.7f), RoundedCornerShape(14.dp))
      .clickable(enabled = state !is PremiumOperationState.Loading, onClick = onDismiss)
      .testTag("premium_operation_banner"),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (state is PremiumOperationState.Loading) {
        CircularProgressIndicator(color = StudioGoldBright, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
      }
      Text(
        text = label as String,
        style = MaterialTheme.typography.bodyMedium,
        color = textColor as Color,
      )
    }
  }
}
