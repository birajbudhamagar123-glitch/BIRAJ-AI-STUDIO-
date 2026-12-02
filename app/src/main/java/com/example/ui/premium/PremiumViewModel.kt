package com.example.ui.premium

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.BillingGateway
import com.example.data.BillingVerificationResult
import com.example.data.EsewaInitiationResult
import com.example.data.EsewaMerchantGateway
import com.example.data.EsewaVerificationResult
import com.example.data.OfficialEsewaMerchantGateway
import com.example.data.PlaceholderPlayBillingGateway
import com.example.data.PremiumPreferences
import com.example.model.AccountEntitlementState
import com.example.model.BillingCycle
import com.example.model.EsewaConfigState
import com.example.model.PaymentFlowScreenState
import com.example.model.PaymentHistoryRecord
import com.example.model.PaymentMethodOption
import com.example.model.PaymentRecordStatus
import com.example.model.PlanComparisonRow
import com.example.model.PremiumCatalog
import com.example.model.SubscriptionPlanSpec
import com.example.model.SubscriptionTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PremiumOperationState {
  data object Idle : PremiumOperationState
  data class Loading(val message: String) : PremiumOperationState
  data class Success(val message: String) : PremiumOperationState
  data class Error(val message: String) : PremiumOperationState
}

data class PremiumUiState(
  val selectedPlanTier: SubscriptionTier = SubscriptionTier.PRO,
  val selectedBillingCycle: BillingCycle = BillingCycle.MONTHLY,
  val selectedPaymentMethod: PaymentMethodOption = PaymentMethodOption.ESEWA,
  val isBillingConfigured: Boolean = false,
  val esewaConfig: EsewaConfigState = EsewaConfigState(),
  val plans: List<SubscriptionPlanSpec> = PremiumCatalog.plans,
  val comparisonRows: List<PlanComparisonRow> = PremiumCatalog.comparisonRows,
  val configuredPrices: Map<Pair<SubscriptionTier, BillingCycle>, String?> = emptyMap(),
  val entitlement: AccountEntitlementState = AccountEntitlementState(),
  val paymentHistory: List<PaymentHistoryRecord> = emptyList(),
  val operationState: PremiumOperationState = PremiumOperationState.Idle,
  val paymentFlowState: PaymentFlowScreenState = PaymentFlowScreenState.CheckoutSummary,
  val showManageSubscriptionSheet: Boolean = false,
  val showPaymentCheckoutSheet: Boolean = false,
)

data class VerificationOutcome(
  val unlocked: Boolean,
  val updatedEntitlement: AccountEntitlementState,
  val recordedPayment: PaymentHistoryRecord?,
  val operationState: PremiumOperationState,
)

data class EsewaFlowOutcome(
  val unlocked: Boolean,
  val verifiedResult: BillingVerificationResult.Verified? = null,
  val updatedEntitlement: AccountEntitlementState,
  val recordedPayment: PaymentHistoryRecord?,
  val flowState: PaymentFlowScreenState,
  val operationState: PremiumOperationState,
)

/**
 * Pure business rules ensuring paid tiers unlock ONLY when BillingVerificationResult.Verified is returned.
 */
object PremiumVerificationEvaluator {
  fun evaluatePurchaseResult(
    currentEntitlement: AccountEntitlementState,
    requestedTier: SubscriptionTier,
    requestedCycle: BillingCycle,
    result: BillingVerificationResult,
    unconfiguredErrorMessage: String,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): VerificationOutcome {
    return when (result) {
      is BillingVerificationResult.Verified -> {
        val spec = PremiumCatalog.planFor(result.planTier)
        val newEntitlement = AccountEntitlementState(
          activeTier = result.planTier,
          billingCycle = result.billingCycle,
          creditsRemaining = spec.monthlyCredits,
          creditsTotal = spec.monthlyCredits,
          imagesUsed = 0,
          imagesLimit = spec.monthlyImageLimit,
          videosUsed = 0,
          videosLimit = spec.monthlyVideoLimit,
          toolsUnlockedCount = spec.toolsUnlockedCount,
          totalToolsCount = 100,
          isVerifiedSubscription = result.planTier != SubscriptionTier.FREE,
          lastTransactionId = result.transactionId,
        )
        val record = PaymentHistoryRecord(
          id = result.transactionId,
          planTitle = spec.title,
          billingCycleLabel = result.billingCycle.displayName,
          amountDisplay = result.chargedAmountDisplay,
          timestampEpochMs = result.verifiedAtEpochMs,
          status = PaymentRecordStatus.VERIFIED,
          referenceNote = "Verified receipt ${result.receiptToken.take(10)}",
        )
        VerificationOutcome(
          unlocked = true,
          updatedEntitlement = newEntitlement,
          recordedPayment = record,
          operationState = PremiumOperationState.Success(
            "${spec.title} (${result.billingCycle.displayName}) verified and unlocked.",
          ),
        )
      }

      is BillingVerificationResult.Failed -> {
        val record = PaymentHistoryRecord(
          id = "attempt_${nowEpochMs}",
          planTitle = requestedTier.displayName,
          billingCycleLabel = requestedCycle.displayName,
          amountDisplay = "Not charged",
          timestampEpochMs = nowEpochMs,
          status = PaymentRecordStatus.FAILED,
          referenceNote = result.reason,
        )
        VerificationOutcome(
          unlocked = false,
          updatedEntitlement = currentEntitlement,
          recordedPayment = record,
          operationState = PremiumOperationState.Error(result.reason),
        )
      }

      BillingVerificationResult.BillingNotConfigured -> {
        VerificationOutcome(
          unlocked = false,
          updatedEntitlement = currentEntitlement,
          recordedPayment = null,
          operationState = PremiumOperationState.Error(unconfiguredErrorMessage),
        )
      }
    }
  }
}

/**
 * Pure evaluator for eSewa Merchant API backend verification responses.
 * Unlocks the plan strictly when backend confirms status == COMPLETE; never unlocks on Pending/Failed.
 */
object EsewaVerificationEvaluator {
  fun evaluateVerificationResult(
    currentEntitlement: AccountEntitlementState,
    requestedTier: SubscriptionTier,
    requestedCycle: BillingCycle,
    amountDisplay: String,
    result: EsewaVerificationResult,
    unconfiguredErrorMessage: String,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): EsewaFlowOutcome {
    val spec = PremiumCatalog.planFor(requestedTier)
    return when (result) {
      is EsewaVerificationResult.Verified -> {
        val billingVerified = BillingVerificationResult.Verified(
          transactionId = result.transactionId,
          receiptToken = result.refId,
          planTier = result.planTier,
          billingCycle = result.billingCycle,
          chargedAmountDisplay = result.chargedAmountDisplay,
          verifiedAtEpochMs = result.verifiedAtEpochMs,
        )
        val outcome = PremiumVerificationEvaluator.evaluatePurchaseResult(
          currentEntitlement = currentEntitlement,
          requestedTier = requestedTier,
          requestedCycle = requestedCycle,
          result = billingVerified,
          unconfiguredErrorMessage = unconfiguredErrorMessage,
          nowEpochMs = nowEpochMs,
        )
        EsewaFlowOutcome(
          unlocked = true,
          verifiedResult = billingVerified,
          updatedEntitlement = outcome.updatedEntitlement,
          recordedPayment = outcome.recordedPayment,
          flowState = PaymentFlowScreenState.Success(
            transactionId = result.transactionId,
            planTitle = spec.title,
            billingCycleLabel = result.billingCycle.displayName,
            amountDisplay = result.chargedAmountDisplay,
            creditsGranted = spec.monthlyCredits,
          ),
          operationState = outcome.operationState,
        )
      }

      is EsewaVerificationResult.Pending -> {
        val pendingRecord = PaymentHistoryRecord(
          id = result.transactionUuid,
          planTitle = spec.title,
          billingCycleLabel = requestedCycle.displayName,
          amountDisplay = amountDisplay,
          timestampEpochMs = nowEpochMs,
          status = PaymentRecordStatus.PENDING,
          referenceNote = "eSewa pending (${result.transactionUuid.take(10)})",
        )
        EsewaFlowOutcome(
          unlocked = false,
          updatedEntitlement = currentEntitlement,
          recordedPayment = pendingRecord,
          flowState = PaymentFlowScreenState.Pending(
            transactionUuid = result.transactionUuid,
            planTitle = spec.title,
            billingCycleLabel = requestedCycle.displayName,
            amountDisplay = amountDisplay,
            message = result.message,
          ),
          operationState = PremiumOperationState.Idle,
        )
      }

      is EsewaVerificationResult.Failed -> {
        val failedRecord = PaymentHistoryRecord(
          id = "esewa_fail_$nowEpochMs",
          planTitle = spec.title,
          billingCycleLabel = requestedCycle.displayName,
          amountDisplay = amountDisplay,
          timestampEpochMs = nowEpochMs,
          status = PaymentRecordStatus.FAILED,
          referenceNote = result.reason,
        )
        EsewaFlowOutcome(
          unlocked = false,
          updatedEntitlement = currentEntitlement,
          recordedPayment = failedRecord,
          flowState = PaymentFlowScreenState.Failed(
            reason = result.reason,
            planTitle = spec.title,
            amountDisplay = amountDisplay,
          ),
          operationState = PremiumOperationState.Error(result.reason),
        )
      }

      EsewaVerificationResult.BackendNotConfigured -> {
        EsewaFlowOutcome(
          unlocked = false,
          updatedEntitlement = currentEntitlement,
          recordedPayment = null,
          flowState = PaymentFlowScreenState.Failed(
            reason = unconfiguredErrorMessage,
            planTitle = spec.title,
            amountDisplay = amountDisplay,
          ),
          operationState = PremiumOperationState.Error(unconfiguredErrorMessage),
        )
      }
    }
  }
}

class PremiumViewModel(application: Application) : AndroidViewModel(application) {
  private val billingGateway: BillingGateway = PlaceholderPlayBillingGateway()
  private val esewaGateway: EsewaMerchantGateway = OfficialEsewaMerchantGateway()
  private val preferences = PremiumPreferences(application)

  private val _uiState = MutableStateFlow(buildInitialState())
  val uiState: StateFlow<PremiumUiState> = _uiState.asStateFlow()

  private fun buildInitialState(): PremiumUiState {
    val esewaConfig = esewaGateway.getConfig()
    val priceMap = buildMap {
      SubscriptionTier.entries.forEach { tier ->
        BillingCycle.entries.forEach { cycle ->
          put(tier to cycle, esewaConfig.formattedPrice(tier, cycle))
        }
      }
    }
    val hasAnyConfiguredPaidPrice = listOf(
      SubscriptionTier.PRO to BillingCycle.MONTHLY,
      SubscriptionTier.PRO to BillingCycle.YEARLY,
      SubscriptionTier.PREMIUM to BillingCycle.MONTHLY,
      SubscriptionTier.PREMIUM to BillingCycle.YEARLY,
    ).any { key -> esewaConfig.configuredNprPrices[key] != null }

    return PremiumUiState(
      isBillingConfigured = esewaConfig.isBackendConfigured && hasAnyConfiguredPaidPrice,
      esewaConfig = esewaConfig,
      configuredPrices = priceMap,
      entitlement = preferences.loadEntitlement(),
      paymentHistory = preferences.loadPaymentHistory(),
    )
  }

  fun selectBillingCycle(cycle: BillingCycle) {
    _uiState.update { it.copy(selectedBillingCycle = cycle) }
  }

  fun selectPlanTier(tier: SubscriptionTier) {
    _uiState.update { it.copy(selectedPlanTier = tier, operationState = PremiumOperationState.Idle) }
  }

  fun buyPlan(tier: SubscriptionTier) {
    if (tier == SubscriptionTier.FREE) return
    val state = _uiState.value
    val price = state.configuredPrices[tier to state.selectedBillingCycle]
    if (!state.esewaConfig.isBackendConfigured || price.isNullOrBlank()) {
      val app = getApplication<Application>()
      _uiState.update {
        it.copy(
          selectedPlanTier = tier,
          operationState = PremiumOperationState.Error(app.getString(R.string.premium_payment_unverified_error)),
        )
      }
      return
    }
    _uiState.update {
      it.copy(
        selectedPlanTier = tier,
        selectedPaymentMethod = PaymentMethodOption.ESEWA,
        paymentFlowState = PaymentFlowScreenState.CheckoutSummary,
        showPaymentCheckoutSheet = true,
        operationState = PremiumOperationState.Idle,
      )
    }
  }

  fun openPaymentCheckoutSheet() {
    val state = _uiState.value
    buyPlan(state.selectedPlanTier)
  }

  fun dismissPaymentCheckoutSheet() {
    val flow = _uiState.value.paymentFlowState
    if (flow is PaymentFlowScreenState.Initiating || flow is PaymentFlowScreenState.Verifying) return
    _uiState.update {
      it.copy(
        showPaymentCheckoutSheet = false,
        paymentFlowState = PaymentFlowScreenState.CheckoutSummary,
      )
    }
  }

  fun openManageSubscriptionSheet() {
    _uiState.update {
      it.copy(
        showManageSubscriptionSheet = true,
        operationState = PremiumOperationState.Idle,
      )
    }
  }

  fun dismissManageSubscriptionSheet() {
    _uiState.update { it.copy(showManageSubscriptionSheet = false) }
  }

  fun dismissOperationState() {
    _uiState.update { it.copy(operationState = PremiumOperationState.Idle) }
  }

  fun continueToEsewaPayment() {
    val state = _uiState.value
    if (state.paymentFlowState is PaymentFlowScreenState.Initiating ||
      state.paymentFlowState is PaymentFlowScreenState.Verifying
    ) return

    val app = getApplication<Application>()
    val tier = state.selectedPlanTier
    val cycle = state.selectedBillingCycle
    val priceLabel = state.configuredPrices[tier to cycle] ?: app.getString(R.string.premium_price_unconfigured)

    if (!state.esewaConfig.isBackendConfigured || tier == SubscriptionTier.FREE) {
      val msg = app.getString(R.string.premium_payment_unverified_error)
      _uiState.update {
        it.copy(
          paymentFlowState = PaymentFlowScreenState.Failed(
            reason = msg,
            planTitle = tier.displayName,
            amountDisplay = priceLabel,
          ),
          operationState = PremiumOperationState.Error(msg),
        )
      }
      return
    }

    _uiState.update {
      it.copy(
        paymentFlowState = PaymentFlowScreenState.Initiating(app.getString(R.string.premium_initiating_payment)),
        operationState = PremiumOperationState.Loading(app.getString(R.string.premium_initiating_payment)),
      )
    }

    viewModelScope.launch {
      when (val initResult = esewaGateway.initiateCheckout(tier, cycle)) {
        is EsewaInitiationResult.SignedSession -> {
          _uiState.update {
            it.copy(
              paymentFlowState = PaymentFlowScreenState.WebCheckout(initResult.session),
              operationState = PremiumOperationState.Idle,
            )
          }
        }
        is EsewaInitiationResult.Failed -> {
          val record = PaymentHistoryRecord(
            id = "esewa_init_${System.currentTimeMillis()}",
            planTitle = tier.displayName,
            billingCycleLabel = cycle.displayName,
            amountDisplay = priceLabel,
            timestampEpochMs = System.currentTimeMillis(),
            status = PaymentRecordStatus.FAILED,
            referenceNote = initResult.reason,
          )
          val updatedHistory = preferences.appendPaymentRecord(record)
          _uiState.update {
            it.copy(
              paymentHistory = updatedHistory,
              paymentFlowState = PaymentFlowScreenState.Failed(
                reason = initResult.reason,
                planTitle = tier.displayName,
                amountDisplay = priceLabel,
              ),
              operationState = PremiumOperationState.Error(initResult.reason),
            )
          }
        }
        EsewaInitiationResult.BackendNotConfigured -> {
          val msg = app.getString(R.string.premium_payment_unverified_error)
          _uiState.update {
            it.copy(
              paymentFlowState = PaymentFlowScreenState.Failed(
                reason = msg,
                planTitle = tier.displayName,
                amountDisplay = priceLabel,
              ),
              operationState = PremiumOperationState.Error(msg),
            )
          }
        }
      }
    }
  }

  fun onEsewaWebSuccess(transactionUuid: String, encodedData: String?) {
    verifyEsewaPayment(transactionUuid = transactionUuid, encodedData = encodedData)
  }

  fun onEsewaWebFailure(transactionUuid: String, reason: String) {
    val state = _uiState.value
    val tier = state.selectedPlanTier
    val cycle = state.selectedBillingCycle
    val priceLabel = state.configuredPrices[tier to cycle] ?: "NPR"
    val failedRecord = PaymentHistoryRecord(
      id = transactionUuid.ifBlank { "esewa_fail_${System.currentTimeMillis()}" },
      planTitle = tier.displayName,
      billingCycleLabel = cycle.displayName,
      amountDisplay = priceLabel,
      timestampEpochMs = System.currentTimeMillis(),
      status = PaymentRecordStatus.FAILED,
      referenceNote = reason,
    )
    val updatedHistory = preferences.appendPaymentRecord(failedRecord)
    _uiState.update {
      it.copy(
        paymentHistory = updatedHistory,
        paymentFlowState = PaymentFlowScreenState.Failed(
          reason = reason,
          planTitle = tier.displayName,
          amountDisplay = priceLabel,
          transactionUuid = transactionUuid,
        ),
        operationState = PremiumOperationState.Error(reason),
      )
    }
  }

  fun onEsewaWebCanceled(transactionUuid: String) {
    val state = _uiState.value
    val tier = state.selectedPlanTier
    val cycle = state.selectedBillingCycle
    val priceLabel = state.configuredPrices[tier to cycle] ?: "NPR"
    val canceledRecord = PaymentHistoryRecord(
      id = transactionUuid.ifBlank { "esewa_cancel_${System.currentTimeMillis()}" },
      planTitle = tier.displayName,
      billingCycleLabel = cycle.displayName,
      amountDisplay = priceLabel,
      timestampEpochMs = System.currentTimeMillis(),
      status = PaymentRecordStatus.CANCELED,
      referenceNote = "Checkout canceled before payment completion.",
    )
    val updatedHistory = preferences.appendPaymentRecord(canceledRecord)
    _uiState.update {
      it.copy(
        paymentHistory = updatedHistory,
        paymentFlowState = PaymentFlowScreenState.Failed(
          reason = "Payment was canceled before verification. Paid features remain locked.",
          planTitle = tier.displayName,
          amountDisplay = priceLabel,
          transactionUuid = transactionUuid,
        ),
        operationState = PremiumOperationState.Idle,
      )
    }
  }

  fun recheckPendingPaymentStatus(transactionUuid: String) {
    verifyEsewaPayment(transactionUuid = transactionUuid, encodedData = null)
  }

  fun retryEsewaCheckout() {
    _uiState.update {
      it.copy(
        paymentFlowState = PaymentFlowScreenState.CheckoutSummary,
        operationState = PremiumOperationState.Idle,
      )
    }
  }

  private fun verifyEsewaPayment(transactionUuid: String, encodedData: String?) {
    val app = getApplication<Application>()
    val state = _uiState.value
    val tier = state.selectedPlanTier
    val cycle = state.selectedBillingCycle
    val priceLabel = state.configuredPrices[tier to cycle] ?: "NPR"

    _uiState.update {
      it.copy(
        paymentFlowState = PaymentFlowScreenState.Verifying(
          transactionUuid = transactionUuid,
          message = app.getString(R.string.premium_verifying_payment),
        ),
        operationState = PremiumOperationState.Loading(app.getString(R.string.premium_verifying_payment)),
      )
    }

    viewModelScope.launch {
      val verifyResult = esewaGateway.verifyTransactionOnBackend(
        tier = tier,
        cycle = cycle,
        transactionUuid = transactionUuid,
        encodedCallbackData = encodedData,
      )
      val outcome = EsewaVerificationEvaluator.evaluateVerificationResult(
        currentEntitlement = _uiState.value.entitlement,
        requestedTier = tier,
        requestedCycle = cycle,
        amountDisplay = priceLabel,
        result = verifyResult,
        unconfiguredErrorMessage = app.getString(R.string.premium_payment_unverified_error),
      )

      val updatedEntitlement = if (outcome.verifiedResult != null) {
        preferences.saveVerifiedEntitlement(outcome.verifiedResult)
      } else {
        outcome.updatedEntitlement
      }

      val updatedHistory = outcome.recordedPayment?.let { rec ->
        preferences.appendPaymentRecord(rec)
      } ?: _uiState.value.paymentHistory

      _uiState.update {
        it.copy(
          entitlement = updatedEntitlement,
          paymentHistory = updatedHistory,
          paymentFlowState = outcome.flowState,
          operationState = outcome.operationState,
        )
      }
    }
  }

  fun confirmUpgradeNow() {
    continueToEsewaPayment()
  }

  fun restorePurchases() {
    if (_uiState.value.operationState is PremiumOperationState.Loading) return
    val app = getApplication<Application>()
    _uiState.update {
      it.copy(operationState = PremiumOperationState.Loading(app.getString(R.string.premium_restoring_purchases)))
    }

    viewModelScope.launch {
      val result = billingGateway.restoreVerifiedSubscription()
      val outcome = PremiumVerificationEvaluator.evaluatePurchaseResult(
        currentEntitlement = _uiState.value.entitlement,
        requestedTier = _uiState.value.selectedPlanTier,
        requestedCycle = _uiState.value.selectedBillingCycle,
        result = result,
        unconfiguredErrorMessage = app.getString(R.string.premium_restore_unverified_error),
      )
      val updatedEntitlement = if (result is BillingVerificationResult.Verified) {
        preferences.saveVerifiedEntitlement(result)
      } else {
        outcome.updatedEntitlement
      }
      val updatedHistory = outcome.recordedPayment?.let { rec ->
        preferences.appendPaymentRecord(rec)
      } ?: _uiState.value.paymentHistory

      _uiState.update {
        it.copy(
          entitlement = updatedEntitlement,
          paymentHistory = updatedHistory,
          operationState = outcome.operationState,
        )
      }
    }
  }

  fun downgradeToFreePlan() {
    val app = getApplication<Application>()
    val freeState = preferences.resetToFreePlan()
    _uiState.update {
      it.copy(
        entitlement = freeState,
        selectedPlanTier = SubscriptionTier.FREE,
        showManageSubscriptionSheet = false,
        operationState = PremiumOperationState.Success(app.getString(R.string.premium_downgraded_free)),
      )
    }
  }
}
