package com.example.ui.commerce

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminActionResult
import com.example.data.BackendPaymentCheckResult
import com.example.data.CommerceRepository
import com.example.data.PurchaseSubmissionResult
import com.example.data.SettingsPreferences
import com.example.data.local.LibraryDatabase
import com.example.data.local.UserAccountEntity
import com.example.model.DEFAULT_LOCAL_USER_ID
import com.example.model.PaymentMethodChoice
import com.example.model.TokenBalanceState
import com.example.model.TokenCatalog
import com.example.model.TokenPackageSpec
import com.example.model.TokenPurchaseRecord
import com.example.model.TokenTier
import com.example.model.TokenUsageTransaction
import com.example.model.ToolAccessCatalog
import com.example.model.ToolAccessDurationUnit
import com.example.model.ToolAccessPlanSpec
import com.example.model.ToolAccessPurchaseRecord
import com.example.model.ToolEntitlementEvaluator
import com.example.model.ToolUnlockSummary
import com.example.model.UserProfileData
import com.example.ui.components.AppNotificationBus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TokenMenuTab(val label: String) {
  STORE("Token Store"),
  BALANCE("My Token Balance"),
  PURCHASES("Purchase History"),
  USAGE("Token Usage History"),
}

enum class ToolAccessMenuTab(val label: String) {
  STORE("Tool Unlock Store"),
  UNLOCKED_TOOLS("My Unlocked Tools"),
  ACTIVE_PLANS("Active Plans"),
  PURCHASES("Purchase History"),
}

enum class AdminMenuTab(val label: String) {
  VERIFICATIONS("Verifications"),
  TOKEN_PRICES("Token Prices"),
  TOOL_PLANS("Tool Plans"),
  USERS("Users & Access"),
}

sealed interface PendingCheckoutTarget {
  data class TokenPackage(val pkg: TokenPackageSpec) : PendingCheckoutTarget
  data class ToolAccessPlan(val plan: ToolAccessPlanSpec) : PendingCheckoutTarget
}

sealed interface PaymentVerificationUiState {
  data object Form : PaymentVerificationUiState
  data class Pending(
    val purchaseId: String,
    val transactionReference: String,
    val itemTitle: String,
    val amountDisplay: String,
    val isTokenOrder: Boolean,
    val message: String,
  ) : PaymentVerificationUiState

  data class Success(
    val purchaseId: String,
    val transactionReference: String,
    val itemTitle: String,
    val amountDisplay: String,
    val message: String,
  ) : PaymentVerificationUiState

  data class Failure(
    val reason: String,
    val purchaseId: String? = null,
    val transactionReference: String = "",
    val itemTitle: String = "",
    val amountDisplay: String = "",
  ) : PaymentVerificationUiState
}

data class CommerceUiState(
  val activeUserId: String = DEFAULT_LOCAL_USER_ID,
  val userProfile: UserProfileData = UserProfileData(),
  val isPaymentBackendConfigured: Boolean = false,
  val isAdminAuthorized: Boolean = false,
  val adminOperatorLabel: String? = null,
  val tokenPackages: List<TokenPackageSpec> = TokenCatalog.defaultPackages,
  val tokenBalance: TokenBalanceState = TokenBalanceState(),
  val tokenPurchases: List<TokenPurchaseRecord> = emptyList(),
  val tokenTransactions: List<TokenUsageTransaction> = emptyList(),
  val toolAccessPlans: List<ToolAccessPlanSpec> = ToolAccessCatalog.allDefaultPlans,
  val toolUnlockSummary: ToolUnlockSummary = ToolEntitlementEvaluator.evaluate(emptyList()),
  val toolAccessPurchases: List<ToolAccessPurchaseRecord> = emptyList(),
  val allUserAccounts: List<UserAccountEntity> = emptyList(),
  val allUserBalances: List<TokenBalanceState> = emptyList(),
  val allTokenPurchases: List<TokenPurchaseRecord> = emptyList(),
  val allToolPurchases: List<ToolAccessPurchaseRecord> = emptyList(),
  val selectedTokenTab: TokenMenuTab = TokenMenuTab.STORE,
  val selectedToolTab: ToolAccessMenuTab = ToolAccessMenuTab.STORE,
  val selectedAdminTab: AdminMenuTab = AdminMenuTab.VERIFICATIONS,
  val checkoutTarget: PendingCheckoutTarget? = null,
  val paymentDialogState: PaymentVerificationUiState = PaymentVerificationUiState.Form,
  val isGlobalLoading: Boolean = false,
  val loadingTitle: String = "Processing…",
  val loadingSubtitle: String? = null,
  val submissionError: String? = null,
)

sealed interface CommerceEffect {
  data class ShowMessage(val message: String) : CommerceEffect
}

class CommerceViewModel(application: Application) : AndroidViewModel(application) {
  private val db = LibraryDatabase.getInstance(application)
  private val settingsPrefs = SettingsPreferences(application)
  val repository = CommerceRepository(db.commerceDao())

  private val _uiState = MutableStateFlow(
    CommerceUiState(
      userProfile = settingsPrefs.getProfile(),
      isPaymentBackendConfigured = repository.isPaymentBackendConfigured(),
      isAdminAuthorized = repository.isAdminAuthorized(),
      adminOperatorLabel = repository.currentAdminLabel(),
    ),
  )
  val uiState: StateFlow<CommerceUiState> = _uiState.asStateFlow()

  private val _effects = MutableSharedFlow<CommerceEffect>()
  val effects: SharedFlow<CommerceEffect> = _effects.asSharedFlow()

  init {
    viewModelScope.launch {
      repository.ensureUserInitialized(settingsPrefs.getProfile(), DEFAULT_LOCAL_USER_ID)
    }

    viewModelScope.launch {
      combine(
        repository.observeTokenBalance(DEFAULT_LOCAL_USER_ID),
        repository.observeTokenPurchases(DEFAULT_LOCAL_USER_ID),
        repository.observeTokenTransactions(DEFAULT_LOCAL_USER_ID),
        repository.observeTokenPackageOverrides(),
      ) { balance, purchases, txs, overrides ->
        Quad(balance, purchases, txs, TokenCatalog.applyOverrides(overrides))
      }.collect { (balance, purchases, txs, packages) ->
        _uiState.update {
          it.copy(
            tokenBalance = balance,
            tokenPurchases = purchases,
            tokenTransactions = txs,
            tokenPackages = packages,
          )
        }
      }
    }

    viewModelScope.launch {
      combine(
        repository.observeToolEntitlements(DEFAULT_LOCAL_USER_ID),
        repository.observeToolAccessPurchases(DEFAULT_LOCAL_USER_ID),
        repository.observeToolAccessOverrides(),
      ) { entitlements, purchases, overrides ->
        Triple(
          ToolEntitlementEvaluator.evaluate(entitlements, System.currentTimeMillis()),
          purchases,
          ToolAccessCatalog.applyOverrides(overrides),
        )
      }.collect { (summary, purchases, plans) ->
        _uiState.update {
          it.copy(
            toolUnlockSummary = summary,
            toolAccessPurchases = purchases,
            toolAccessPlans = plans,
          )
        }
      }
    }

    viewModelScope.launch {
      combine(
        repository.observeUserAccounts(),
        repository.observeAllTokenBalances(),
        repository.observeAllTokenPurchases(),
        repository.observeAllToolAccessPurchases(),
      ) { accounts, balances, allTokenOrders, allToolOrders ->
        Quad(accounts, balances, allTokenOrders, allToolOrders)
      }.collect { (accounts, balances, allTokenOrders, allToolOrders) ->
        _uiState.update {
          it.copy(
            allUserAccounts = accounts,
            allUserBalances = balances,
            allTokenPurchases = allTokenOrders,
            allToolPurchases = allToolOrders,
          )
        }
      }
    }
  }

  fun syncUserProfile(profile: UserProfileData) {
    _uiState.update { it.copy(userProfile = profile) }
    viewModelScope.launch {
      repository.ensureUserInitialized(profile, DEFAULT_LOCAL_USER_ID)
    }
  }

  fun refreshEntitlementSnapshot() {
    viewModelScope.launch {
      repository.observeToolEntitlements(DEFAULT_LOCAL_USER_ID).collect { list ->
        _uiState.update {
          it.copy(toolUnlockSummary = ToolEntitlementEvaluator.evaluate(list, System.currentTimeMillis()))
        }
        return@collect
      }
    }
  }

  fun selectTokenTab(tab: TokenMenuTab) {
    _uiState.update { it.copy(selectedTokenTab = tab) }
  }

  fun selectToolTab(tab: ToolAccessMenuTab) {
    _uiState.update { it.copy(selectedToolTab = tab) }
  }

  fun selectAdminTab(tab: AdminMenuTab) {
    _uiState.update { it.copy(selectedAdminTab = tab) }
  }

  fun startTokenPackageCheckout(pkg: TokenPackageSpec) {
    if (pkg.isFreeTier) return
    _uiState.update {
      it.copy(
        checkoutTarget = PendingCheckoutTarget.TokenPackage(pkg),
        paymentDialogState = PaymentVerificationUiState.Form,
        submissionError = null,
      )
    }
  }

  fun startToolAccessCheckout(plan: ToolAccessPlanSpec) {
    if (plan.isFreePlan) return
    _uiState.update {
      it.copy(
        checkoutTarget = PendingCheckoutTarget.ToolAccessPlan(plan),
        paymentDialogState = PaymentVerificationUiState.Form,
        submissionError = null,
      )
    }
  }

  fun retryCheckoutSubmission() {
    _uiState.update {
      it.copy(
        paymentDialogState = PaymentVerificationUiState.Form,
        submissionError = null,
      )
    }
  }

  fun dismissCheckoutSheet() {
    _uiState.update {
      it.copy(
        checkoutTarget = null,
        paymentDialogState = PaymentVerificationUiState.Form,
        submissionError = null,
      )
    }
  }

  fun submitPendingPurchase(
    paymentMethod: PaymentMethodChoice,
    transactionReference: String,
    note: String,
  ) {
    val target = _uiState.value.checkoutTarget ?: return
    val isTokenOrder = target is PendingCheckoutTarget.TokenPackage
    val itemTitle = when (target) {
      is PendingCheckoutTarget.TokenPackage -> "${target.pkg.planName} · ${target.pkg.tokenBalanceLabel}"
      is PendingCheckoutTarget.ToolAccessPlan -> "${target.plan.tier.title} (${target.plan.durationLabel}) · ${target.plan.accessSummary}"
    }
    val amountDisplay = when (target) {
      is PendingCheckoutTarget.TokenPackage -> target.pkg.priceDisplay
      is PendingCheckoutTarget.ToolAccessPlan -> target.plan.formattedPrice
    }

    _uiState.update {
      it.copy(
        isGlobalLoading = true,
        loadingTitle = "Submitting Payment Reference…",
        loadingSubtitle = "Saving verification record in PENDING status",
        submissionError = null,
      )
    }
    viewModelScope.launch {
      val result = when (target) {
        is PendingCheckoutTarget.TokenPackage -> repository.submitTokenPurchaseRequest(
          userId = _uiState.value.activeUserId,
          pkg = target.pkg,
          paymentMethod = paymentMethod,
          transactionReference = transactionReference,
          userNote = note,
        )
        is PendingCheckoutTarget.ToolAccessPlan -> repository.submitToolAccessPurchaseRequest(
          userId = _uiState.value.activeUserId,
          plan = target.plan,
          paymentMethod = paymentMethod,
          transactionReference = transactionReference,
          userNote = note,
        )
      }
      when (result) {
        is PurchaseSubmissionResult.SubmittedPending -> {
          _uiState.update {
            it.copy(
              isGlobalLoading = false,
              submissionError = null,
              paymentDialogState = PaymentVerificationUiState.Pending(
                purchaseId = result.purchaseId,
                transactionReference = transactionReference.trim(),
                itemTitle = itemTitle,
                amountDisplay = amountDisplay,
                isTokenOrder = isTokenOrder,
                message = result.message,
              ),
            )
          }
          _effects.emit(CommerceEffect.ShowMessage(result.message))
          AppNotificationBus.postInfo(result.message)
        }
        is PurchaseSubmissionResult.Rejected -> {
          _uiState.update {
            it.copy(
              isGlobalLoading = false,
              submissionError = result.reason,
            )
          }
        }
      }
    }
  }

  fun verifyPendingOrderWithBackend(purchaseId: String, isTokenOrder: Boolean) {
    _uiState.update {
      it.copy(
        isGlobalLoading = true,
        loadingTitle = "Verifying Payment…",
        loadingSubtitle = "Contacting configured payment verification backend",
      )
    }
    viewModelScope.launch {
      val res = repository.verifyPendingOrderWithBackend(purchaseId, isTokenOrder)
      val currentDialog = _uiState.value.paymentDialogState
      val updatedDialogState = if (currentDialog is PaymentVerificationUiState.Pending && currentDialog.purchaseId == purchaseId) {
        when (res) {
          is BackendPaymentCheckResult.Verified -> PaymentVerificationUiState.Success(
            purchaseId = currentDialog.purchaseId,
            transactionReference = currentDialog.transactionReference,
            itemTitle = currentDialog.itemTitle,
            amountDisplay = currentDialog.amountDisplay,
            message = res.message,
          )
          is BackendPaymentCheckResult.StillPending -> currentDialog.copy(message = res.message)
          is BackendPaymentCheckResult.Rejected -> PaymentVerificationUiState.Failure(
            reason = res.message,
            purchaseId = currentDialog.purchaseId,
            transactionReference = currentDialog.transactionReference,
            itemTitle = currentDialog.itemTitle,
            amountDisplay = currentDialog.amountDisplay,
          )
          BackendPaymentCheckResult.BackendNotConfigured -> currentDialog.copy(
            message = "Payment verification backend is not configured yet. Order $purchaseId remains strictly PENDING until verified.",
          )
        }
      } else {
        currentDialog
      }

      _uiState.update {
        it.copy(
          isGlobalLoading = false,
          paymentDialogState = updatedDialogState,
        )
      }
      val msg = when (res) {
        is BackendPaymentCheckResult.Verified -> {
          val successMsg = if (isTokenOrder) {
            "Token purchase verified! Balance credited."
          } else {
            "Tool access purchase verified! Your tools are now unlocked."
          }
          AppNotificationBus.postPurchaseSuccess(successMsg)
          successMsg
        }
        is BackendPaymentCheckResult.StillPending -> {
          AppNotificationBus.postInfo(res.message)
          res.message
        }
        is BackendPaymentCheckResult.Rejected -> {
          AppNotificationBus.postWarning(res.message)
          res.message
        }
        BackendPaymentCheckResult.BackendNotConfigured -> {
          val pendingMsg = "Payment verification backend is not configured yet. Orders stay PENDING until verified."
          AppNotificationBus.postInfo(pendingMsg)
          pendingMsg
        }
      }
      _effects.emit(CommerceEffect.ShowMessage(msg))
    }
  }

  fun authenticateAdmin(credential: String) {
    _uiState.update {
      it.copy(
        isGlobalLoading = true,
        loadingTitle = "Verifying Admin Session…",
        loadingSubtitle = "Checking server-side administrator authorization",
      )
    }
    viewModelScope.launch {
      val res = repository.authenticateAdmin(credential)
      _uiState.update {
        it.copy(
          isGlobalLoading = false,
          isAdminAuthorized = repository.isAdminAuthorized(),
          adminOperatorLabel = repository.currentAdminLabel(),
        )
      }
      emitAdminMessage(res)
    }
  }

  fun signOutAdmin() {
    repository.signOutAdmin()
    _uiState.update {
      it.copy(
        isAdminAuthorized = false,
        adminOperatorLabel = null,
      )
    }
  }

  fun adminApproveTokenOrder(purchaseId: String) {
    runAdminTask("Approving Token Purchase…", isPurchaseUnlock = true) {
      repository.approveTokenPurchaseByAdmin(purchaseId)
    }
  }

  fun adminRejectTokenOrder(purchaseId: String, reason: String) {
    runAdminTask("Updating Token Purchase…") {
      repository.rejectTokenPurchaseByAdmin(purchaseId, reason)
    }
  }

  fun adminApproveToolOrder(purchaseId: String) {
    runAdminTask("Activating Tool Access Plan…", isPurchaseUnlock = true) {
      repository.approveToolPurchaseByAdmin(purchaseId)
    }
  }

  fun adminRejectToolOrder(purchaseId: String, reason: String) {
    runAdminTask("Updating Tool Access Purchase…") {
      repository.rejectToolPurchaseByAdmin(purchaseId, reason)
    }
  }

  fun adminAdjustUserTokens(delta: Long, setUnlimited: Boolean?) {
    runAdminTask("Adjusting Token Balance…") {
      repository.adjustTokenBalanceByAdmin(
        userId = _uiState.value.activeUserId,
        deltaTokens = delta,
        setUnlimitedLifetime = setUnlimited,
      )
    }
  }

  fun adminRevokeEntitlement(entitlementId: String) {
    runAdminTask("Revoking Tool Entitlement…") {
      repository.revokeToolEntitlementByAdmin(entitlementId)
    }
  }

  fun adminSaveTokenOverride(
    tier: TokenTier,
    tokenAmount: Long,
    tokenLabel: String,
    priceNpr: Long,
    priceDisplay: String,
  ) {
    runAdminTask("Saving Token Package Override…") {
      repository.saveTokenPackageOverrideByAdmin(tier, tokenAmount, tokenLabel, priceNpr, priceDisplay)
    }
  }

  fun adminSaveToolPlanOverride(
    plan: ToolAccessPlanSpec,
    durationLabel: String,
    durationCount: Int,
    unit: ToolAccessDurationUnit,
    priceNpr: Long,
    additionalTools: Int,
  ) {
    runAdminTask("Saving Tool Plan Override…") {
      repository.saveToolAccessOverrideByAdmin(plan, durationLabel, durationCount, unit, priceNpr, additionalTools)
    }
  }

  fun adminResetTokenOverride(tier: TokenTier) {
    runAdminTask("Resetting Token Package Price…") {
      repository.resetTokenPackageOverrideByAdmin(tier)
    }
  }

  fun adminResetToolPlanOverride(planId: String) {
    runAdminTask("Resetting Tool Plan Price…") {
      repository.resetToolAccessOverrideByAdmin(planId)
    }
  }

  private fun runAdminTask(
    loadingMsg: String,
    isPurchaseUnlock: Boolean = false,
    block: suspend () -> AdminActionResult,
  ) {
    _uiState.update {
      it.copy(
        isGlobalLoading = true,
        loadingTitle = loadingMsg,
        loadingSubtitle = null,
      )
    }
    viewModelScope.launch {
      val res = block()
      _uiState.update { it.copy(isGlobalLoading = false) }
      emitAdminMessage(res, isPurchaseUnlock = isPurchaseUnlock)
    }
  }

  private suspend fun emitAdminMessage(res: AdminActionResult, isPurchaseUnlock: Boolean = false) {
    val msg = when (res) {
      is AdminActionResult.Success -> {
        if (isPurchaseUnlock) {
          AppNotificationBus.postPurchaseSuccess(res.message)
        } else {
          AppNotificationBus.postInfo(res.message)
        }
        res.message
      }
      is AdminActionResult.Denied -> {
        AppNotificationBus.postWarning(res.reason)
        res.reason
      }
      AdminActionResult.BackendAuthRequired -> {
        val text = "Admin backend is not configured. Configure ESEWA_BACKEND_BASE_URL & server admin auth first."
        AppNotificationBus.postWarning(text)
        text
      }
    }
    _effects.emit(CommerceEffect.ShowMessage(msg))
  }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
