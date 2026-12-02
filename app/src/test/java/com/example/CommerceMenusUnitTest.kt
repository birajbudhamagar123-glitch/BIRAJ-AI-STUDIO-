package com.example

import com.example.data.AdminActionResult
import com.example.data.AdminAuthGateway
import com.example.data.CommerceRepository
import com.example.data.PurchaseSubmissionResult
import com.example.data.TokenDebitResult
import com.example.data.local.CommerceDao
import com.example.data.local.TokenBalanceEntity
import com.example.data.local.TokenPackageOverrideEntity
import com.example.data.local.TokenPurchaseEntity
import com.example.data.local.TokenUsageTransactionEntity
import com.example.data.local.ToolAccessOverrideEntity
import com.example.data.local.ToolAccessPlanEntity
import com.example.data.local.ToolAccessPurchaseEntity
import com.example.data.local.UserAccountEntity
import com.example.model.ActiveToolPlanEntitlement
import com.example.model.DEFAULT_LOCAL_USER_ID
import com.example.model.PaymentMethodChoice
import com.example.model.PaymentVerificationStatus
import com.example.model.TokenCatalog
import com.example.model.TokenTier
import com.example.model.ToolAccessCatalog
import com.example.model.ToolAccessCategoryTier
import com.example.model.ToolEntitlementEvaluator
import com.example.model.ToolsCatalog
import com.example.model.UserProfileData
import com.example.ui.components.AppNotificationBus
import com.example.ui.components.AppNotificationType
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CommerceMenusUnitTest {

  @Test
  fun tokenCatalogMatchesExactPricingTableAndHasNoDurations() {
    val pkgs = TokenCatalog.defaultPackages
    assertEquals(7, pkgs.size)

    assertEquals(TokenTier.FREE to (10_000L to 0L), pkgs[0].tier to (pkgs[0].tokenAmount to pkgs[0].priceNpr))
    assertEquals(TokenTier.BASIC to (50_000L to 999L), pkgs[1].tier to (pkgs[1].tokenAmount to pkgs[1].priceNpr))
    assertEquals(TokenTier.PRO to (100_000L to 2_499L), pkgs[2].tier to (pkgs[2].tokenAmount to pkgs[2].priceNpr))
    assertEquals(TokenTier.PRO_MAX to (500_000L to 5_999L), pkgs[3].tier to (pkgs[3].tokenAmount to pkgs[3].priceNpr))
    assertEquals(TokenTier.PREMIUM to (10_000_000L to 19_999L), pkgs[4].tier to (pkgs[4].tokenAmount to pkgs[4].priceNpr))
    assertEquals(TokenTier.PREMIUM_MAX to (500_000_000L to 99_999L), pkgs[5].tier to (pkgs[5].tokenAmount to pkgs[5].priceNpr))
    assertTrue(pkgs[6].isUnlimited)
    assertEquals(1_000_000L, pkgs[6].priceNpr)
    assertEquals("NPR 10,00,000", pkgs[6].priceDisplay)

    val durationWordRegex = Regex("\\b(1D|2D|7D|1W|2W|1M|2M|1Y|2Y|day|days|week|weeks|month|months|year|years)\\b", RegexOption.IGNORE_CASE)
    pkgs.forEach { pkg ->
      assertFalse(durationWordRegex.containsMatchIn(pkg.planName))
      assertFalse(durationWordRegex.containsMatchIn(pkg.tokenBalanceLabel))
      assertFalse(durationWordRegex.containsMatchIn(pkg.description))
    }
  }

  @Test
  fun toolAccessCatalogMatchesAll37ExactTiersAndPrices() {
    assertEquals(1, listOf(ToolAccessCatalog.freePlan).size)
    assertEquals(7, ToolAccessCatalog.basicPlans.size)
    assertEquals(7, ToolAccessCatalog.proPlans.size)
    assertEquals(11, ToolAccessCatalog.premiumPlans.size)
    assertEquals(10, ToolAccessCatalog.ultraPremiumPlans.size)
    assertEquals(37, ToolAccessCatalog.allDefaultPlans.size)

    // Spot-check exact boundaries across every tier
    assertEquals(25L to 7, ToolAccessCatalog.basicPlans.first().priceNpr to ToolAccessCatalog.basicPlans.first().additionalTools)
    assertEquals(120L to 23, ToolAccessCatalog.basicPlans.last().priceNpr to ToolAccessCatalog.basicPlans.last().additionalTools)
    assertEquals(150L to 25, ToolAccessCatalog.proPlans.first().priceNpr to ToolAccessCatalog.proPlans.first().additionalTools)
    assertEquals(750L to 41, ToolAccessCatalog.proPlans.last().priceNpr to ToolAccessCatalog.proPlans.last().additionalTools)
    assertEquals(1_000L to 43, ToolAccessCatalog.premiumPlans.first().priceNpr to ToolAccessCatalog.premiumPlans.first().additionalTools)
    assertEquals(10_000L to 67, ToolAccessCatalog.premiumPlans.last().priceNpr to ToolAccessCatalog.premiumPlans.last().additionalTools)
    assertEquals(12_000L to 69, ToolAccessCatalog.ultraPremiumPlans.first().priceNpr to ToolAccessCatalog.ultraPremiumPlans.first().additionalTools)
    assertEquals(100_000L to 100, ToolAccessCatalog.ultraPremiumPlans.last().priceNpr to ToolAccessCatalog.ultraPremiumPlans.last().additionalTools)
    assertEquals(500_000L, ToolAccessCatalog.lifetimePlan.priceNpr)
    assertTrue(ToolAccessCatalog.lifetimePlan.isLifetimeAllTools)
    assertNull(ToolAccessCatalog.lifetimePlan.computeExpiryEpochMs(1_000_000L))
  }

  @Test
  fun toolEntitlementsPreserve5FreeToolsCapAt100AndLockOnlyExpiredPlans() {
    val now = 1_700_000_000_000L
    val expiredBasic = ActiveToolPlanEntitlement(
      entitlementId = "ent_expired",
      userId = DEFAULT_LOCAL_USER_ID,
      purchaseId = "TA-1",
      planId = "basic_1d",
      tier = ToolAccessCategoryTier.BASIC,
      durationLabel = "1D",
      additionalTools = 7,
      grantsLifetimeAll100 = false,
      purchasedAtEpochMs = now - 200_000_000L,
      expiresAtEpochMs = now - 1_000L,
    )
    val activePro = ActiveToolPlanEntitlement(
      entitlementId = "ent_active_pro",
      userId = DEFAULT_LOCAL_USER_ID,
      purchaseId = "TA-2",
      planId = "pro_1w",
      tier = ToolAccessCategoryTier.PRO,
      durationLabel = "1W",
      additionalTools = 25,
      grantsLifetimeAll100 = false,
      purchasedAtEpochMs = now - 10_000L,
      expiresAtEpochMs = now + 500_000_000L,
    )

    val evaluated = ToolEntitlementEvaluator.evaluate(listOf(expiredBasic, activePro), now)
    // 5 permanent free + 25 active pro = 30 unlocked (expired basic's 7 tools are locked)
    assertEquals(30, evaluated.unlockedCount)
    assertTrue((1..5).all { evaluated.isToolUnlocked(it) })
    assertTrue(evaluated.isToolUnlocked(30))
    assertFalse(evaluated.isToolUnlocked(31))

    // Stacking past 100 must cap strictly at 100
    val stacked = activePro.copy(entitlementId = "ent_stack", additionalTools = 150)
    val capped = ToolEntitlementEvaluator.evaluate(listOf(activePro, stacked), now)
    assertEquals(100, capped.unlockedCount)
  }

  @Test
  fun pendingSubmissionNeverCreditsOrUnlocksAndBlocksDuplicateReferences() = runTest {
    val dao = FakeCommerceDao()
    val adminAuth = FakeAdminAuthGateway(configured = true, authorized = true)
    val repo = CommerceRepository(dao = dao, adminAuthGateway = adminAuth)
    repo.ensureUserInitialized(UserProfileData(), DEFAULT_LOCAL_USER_ID)

    val basicTokenPkg = TokenCatalog.defaultPackages.first { it.tier == TokenTier.BASIC }
    val submit1 = repo.submitTokenPurchaseRequest(
      pkg = basicTokenPkg,
      paymentMethod = PaymentMethodChoice.ESEWA_MANUAL_REF,
      transactionReference = "ESW-REF-991122",
    )
    assertTrue(submit1 is PurchaseSubmissionResult.SubmittedPending)

    // Balance must NOT increase on submission!
    val balBeforeVerify = repo.observeTokenBalance(DEFAULT_LOCAL_USER_ID).first()
    assertEquals(TokenCatalog.FREE_STARTER_TOKENS, balBeforeVerify.availableTokens)

    // Duplicate transaction reference must be rejected in BOTH stores
    val dupInToolStore = repo.submitToolAccessPurchaseRequest(
      plan = ToolAccessCatalog.basicPlans.first(),
      paymentMethod = PaymentMethodChoice.ESEWA_MANUAL_REF,
      transactionReference = "esw-ref-991122",
    )
    assertTrue(dupInToolStore is PurchaseSubmissionResult.Rejected)

    // Approve token purchase via admin: credits tokens ONLY, NEVER unlocks tools!
    val orderId = (submit1 as PurchaseSubmissionResult.SubmittedPending).purchaseId
    val approveRes = repo.approveTokenPurchaseByAdmin(orderId)
    assertTrue(approveRes is AdminActionResult.Success)

    val balAfterVerify = repo.observeTokenBalance(DEFAULT_LOCAL_USER_ID).first()
    assertEquals(10_000L + 50_000L, balAfterVerify.availableTokens)

    val entitlementsAfterTokenBuy = repo.observeToolEntitlements(DEFAULT_LOCAL_USER_ID).first()
    assertTrue(entitlementsAfterTokenBuy.isEmpty())

    // Tool usage deducts tokens cleanly
    val tool6 = ToolsCatalog.allTools.first { it.number == 6 }
    val cost = ToolEntitlementEvaluator.tokenCostForTool(tool6)
    val debit = repo.deductTokensForToolRun(
      userId = DEFAULT_LOCAL_USER_ID,
      toolNumber = tool6.number,
      toolTitle = tool6.title,
      cost = cost,
    )
    assertTrue(debit is TokenDebitResult.Allowed)
    val balAfterToolRun = repo.observeTokenBalance(DEFAULT_LOCAL_USER_ID).first()
    assertEquals(60_000L - cost, balAfterToolRun.availableTokens)

    // Now submit & verify Tool Access purchase: unlocks tools ONLY, does NOT add tokens!
    val toolSubmit = repo.submitToolAccessPurchaseRequest(
      plan = ToolAccessCatalog.basicPlans.first(),
      paymentMethod = PaymentMethodChoice.BANK_TRANSFER,
      transactionReference = "BNK-88224411",
    )
    assertTrue(toolSubmit is PurchaseSubmissionResult.SubmittedPending)
    val toolOrderId = (toolSubmit as PurchaseSubmissionResult.SubmittedPending).purchaseId
    val toolApprove = repo.approveToolPurchaseByAdmin(toolOrderId)
    assertTrue(toolApprove is AdminActionResult.Success)

    val balAfterToolBuy = repo.observeTokenBalance(DEFAULT_LOCAL_USER_ID).first()
    assertEquals(60_000L - cost, balAfterToolBuy.availableTokens)

    val summary = ToolEntitlementEvaluator.evaluate(repo.observeToolEntitlements(DEFAULT_LOCAL_USER_ID).first())
    assertEquals(12, summary.unlockedCount)
  }

  @Test
  fun unconfiguredAdminBackendBlocksPrivilegedMutations() = runTest {
    val dao = FakeCommerceDao()
    val adminAuth = FakeAdminAuthGateway(configured = false, authorized = false)
    val repo = CommerceRepository(dao = dao, adminAuthGateway = adminAuth)

    val res = repo.approveTokenPurchaseByAdmin("TK-MISSING")
    assertEquals(AdminActionResult.BackendAuthRequired, res)
  }

  @Test
  fun paymentVerificationDialogStatesAndDemoPreviewAreConsistent() = runTest {
    val demo = com.example.ui.commerce.tokenStoreDemoPreviewState()
    assertEquals(58_400L, demo.tokenBalance.availableTokens)
    assertTrue(demo.tokenPurchases.isNotEmpty())
    assertTrue(demo.tokenTransactions.isNotEmpty())

    val pendingState = com.example.ui.commerce.PaymentVerificationUiState.Pending(
      purchaseId = "TK-100",
      transactionReference = "ESW-778899",
      itemTitle = "BASIC · 50K Tokens",
      amountDisplay = "NPR 999",
      isTokenOrder = true,
      message = "Order stored in PENDING status.",
    )
    assertTrue(pendingState.isTokenOrder)

    val successState = com.example.ui.commerce.PaymentVerificationUiState.Success(
      purchaseId = pendingState.purchaseId,
      transactionReference = pendingState.transactionReference,
      itemTitle = pendingState.itemTitle,
      amountDisplay = pendingState.amountDisplay,
      message = "Verified",
    )
    assertEquals("TK-100", successState.purchaseId)

    val failureState = com.example.ui.commerce.PaymentVerificationUiState.Failure(
      reason = "Reference not found",
      purchaseId = pendingState.purchaseId,
      transactionReference = pendingState.transactionReference,
      itemTitle = pendingState.itemTitle,
      amountDisplay = pendingState.amountDisplay,
    )
    assertEquals("Reference not found", failureState.reason)
  }

  @Test
  fun safeTokenDeductionChecksUnlockStatusAndUpdatesEntitlementSnapshot() = runTest {
    val dao = FakeCommerceDao()
    val adminAuth = FakeAdminAuthGateway(configured = true, authorized = true)
    val repo = CommerceRepository(dao = dao, adminAuthGateway = adminAuth)
    repo.ensureUserInitialized(UserProfileData(), DEFAULT_LOCAL_USER_ID)

    // Tool #1 (permanent FREE) is unlocked; Tool #6 is locked initially
    assertTrue(repo.isToolUnlocked(DEFAULT_LOCAL_USER_ID, 1))
    assertFalse(repo.isToolUnlocked(DEFAULT_LOCAL_USER_ID, 6))
    assertTrue(repo.hasEnoughTokens(DEFAULT_LOCAL_USER_ID, 100L))
    assertFalse(repo.hasEnoughTokens(DEFAULT_LOCAL_USER_ID, 50_000L))

    val lockedAttempt = repo.safeDeductTokensForToolUsage(
      userId = DEFAULT_LOCAL_USER_ID,
      toolNumber = 6,
      toolTitle = "Locked Tool",
      cost = 100L,
      requireToolUnlocked = true,
    )
    assertTrue(lockedAttempt is TokenDebitResult.InsufficientTokens)

    val freeAttempt = repo.safeDeductTokensForToolUsage(
      userId = DEFAULT_LOCAL_USER_ID,
      toolNumber = 1,
      toolTitle = "Free Tool #1",
      cost = 250L,
      requireToolUnlocked = true,
    )
    assertTrue(freeAttempt is TokenDebitResult.Allowed)

    val snapshot = repo.getUserEntitlementSnapshot(DEFAULT_LOCAL_USER_ID)
    val observedSnapshot = repo.observeUserEntitlementSnapshot(DEFAULT_LOCAL_USER_ID).first()
    assertEquals(TokenCatalog.FREE_STARTER_TOKENS - 250L, snapshot.tokenBalance.availableTokens)
    assertEquals(5, snapshot.toolUnlockSummary.unlockedCount)
    assertEquals(snapshot.tokenBalance.availableTokens, observedSnapshot.tokenBalance.availableTokens)
  }

  @Test
  fun adminCanSaveAndResetTokenAndToolPriceOverrides() = runTest {
    val dao = FakeCommerceDao()
    val adminAuth = FakeAdminAuthGateway(configured = true, authorized = true)
    val repo = CommerceRepository(dao = dao, adminAuthGateway = adminAuth)

    val saveTokenRes = repo.saveTokenPackageOverrideByAdmin(
      tier = TokenTier.BASIC,
      tokenAmount = 65_000L,
      tokenLabel = "65K Tokens",
      priceNpr = 1_199L,
      priceDisplay = "NPR 1,199",
    )
    assertTrue(saveTokenRes is AdminActionResult.Success)
    assertEquals(1, repo.observeTokenPackageOverrides().first().size)

    val resetTokenRes = repo.resetTokenPackageOverrideByAdmin(TokenTier.BASIC)
    assertTrue(resetTokenRes is AdminActionResult.Success)
    assertTrue(repo.observeTokenPackageOverrides().first().isEmpty())

    val basicPlan = ToolAccessCatalog.basicPlans.first()
    val saveToolRes = repo.saveToolAccessOverrideByAdmin(
      plan = basicPlan,
      durationLabel = basicPlan.durationLabel,
      durationCount = basicPlan.durationCount,
      durationUnit = basicPlan.durationUnit,
      priceNpr = 35L,
      additionalTools = 9,
    )
    assertTrue(saveToolRes is AdminActionResult.Success)
    assertEquals(1, repo.observeToolAccessOverrides().first().size)

    val resetToolRes = repo.resetToolAccessOverrideByAdmin(basicPlan.id)
    assertTrue(resetToolRes is AdminActionResult.Success)
    assertTrue(repo.observeToolAccessOverrides().first().isEmpty())
  }

  @Test
  fun globalNotificationBusEmitsTokenDeductionsAndPurchaseSuccesses() = runTest {
    val firstEvent = async { AppNotificationBus.events.first() }
    kotlinx.coroutines.yield()
    AppNotificationBus.postTokenDeduction(
      costDeducted = 120L,
      remainingBalance = 9_880L,
      unlimited = false,
      toolTitle = "#1 AI Image Generator",
    )
    val tokenEvt = firstEvent.await()
    assertEquals(AppNotificationType.TOKEN_DEDUCTION, tokenEvt.type)
    assertTrue(tokenEvt.message.contains("120"))

    val secondEvent = async { AppNotificationBus.events.first() }
    kotlinx.coroutines.yield()
    AppNotificationBus.postPurchaseSuccess("Tool access purchase verified!")
    val purchaseEvt = secondEvent.await()
    assertEquals(AppNotificationType.PURCHASE_SUCCESS, purchaseEvt.type)
    assertTrue(purchaseEvt.message.contains("verified"))
  }

  @Test
  fun userDashboardToolGridCoversAll100ToolsWithPositiveTokenCosts() {
    val allTools = ToolsCatalog.allTools
    assertEquals(100, allTools.size)
    allTools.forEach { tool ->
      val cost = ToolEntitlementEvaluator.tokenCostForTool(tool)
      assertTrue("Expected positive token cost for tool #${tool.number}", cost > 0L)
    }
  }
}

private class FakeAdminAuthGateway(
  private val configured: Boolean,
  private val authorized: Boolean,
) : AdminAuthGateway {
  override fun isBackendConfigured(): Boolean = configured
  override fun isAuthorizedSession(): Boolean = configured && authorized
  override fun currentAdminLabel(): String? = if (authorized) "Test Admin" else null
  override suspend fun authenticateWithBackend(passcodeOrToken: String): AdminActionResult =
    if (!configured) AdminActionResult.BackendAuthRequired else AdminActionResult.Success("OK")
  override fun signOutAdminSession() = Unit
}

private class FakeCommerceDao : CommerceDao {
  private val accounts = MutableStateFlow<List<UserAccountEntity>>(emptyList())
  private val balances = MutableStateFlow<List<TokenBalanceEntity>>(emptyList())
  private val txs = MutableStateFlow<List<TokenUsageTransactionEntity>>(emptyList())
  private val tokenPurchases = MutableStateFlow<List<TokenPurchaseEntity>>(emptyList())
  private val toolPurchases = MutableStateFlow<List<ToolAccessPurchaseEntity>>(emptyList())
  private val toolPlans = MutableStateFlow<List<ToolAccessPlanEntity>>(emptyList())
  private val tokenOverrides = MutableStateFlow<List<TokenPackageOverrideEntity>>(emptyList())
  private val toolOverrides = MutableStateFlow<List<ToolAccessOverrideEntity>>(emptyList())

  override fun observeUserAccounts(): Flow<List<UserAccountEntity>> = accounts
  override suspend fun getUserAccount(userId: String) = accounts.value.firstOrNull { it.userId == userId }
  override suspend fun upsertUserAccount(account: UserAccountEntity) {
    accounts.value = accounts.value.filterNot { it.userId == account.userId } + account
  }

  override fun observeTokenBalance(userId: String) =
    balances.map { list -> list.firstOrNull { it.userId == userId } }
  override fun observeAllTokenBalances() = balances
  override suspend fun getTokenBalance(userId: String) = balances.value.firstOrNull { it.userId == userId }
  override suspend fun upsertTokenBalance(balance: TokenBalanceEntity) {
    balances.value = balances.value.filterNot { it.userId == balance.userId } + balance
  }

  override fun observeTokenTransactions(userId: String) =
    txs.map { list -> list.filter { it.userId == userId } }
  override suspend fun insertTokenTransaction(tx: TokenUsageTransactionEntity) {
    txs.value = listOf(tx) + txs.value
  }

  override fun observeTokenPurchases(userId: String) =
    tokenPurchases.map { list -> list.filter { it.userId == userId } }
  override fun observeAllTokenPurchases() = tokenPurchases
  override suspend fun getTokenPurchaseById(purchaseId: String) =
    tokenPurchases.value.firstOrNull { it.purchaseId == purchaseId }
  override suspend fun countTokenPurchasesByReference(reference: String) =
    tokenPurchases.value.count { it.transactionReference.trim().equals(reference.trim(), ignoreCase = true) }
  override suspend fun upsertTokenPurchase(record: TokenPurchaseEntity) {
    tokenPurchases.value = tokenPurchases.value.filterNot { it.purchaseId == record.purchaseId } + record
  }

  override fun observeToolAccessPurchases(userId: String) =
    toolPurchases.map { list -> list.filter { it.userId == userId } }
  override fun observeAllToolAccessPurchases() = toolPurchases
  override suspend fun getToolAccessPurchaseById(purchaseId: String) =
    toolPurchases.value.firstOrNull { it.purchaseId == purchaseId }
  override suspend fun countToolPurchasesByReference(reference: String) =
    toolPurchases.value.count { it.transactionReference.trim().equals(reference.trim(), ignoreCase = true) }
  override suspend fun upsertToolAccessPurchase(record: ToolAccessPurchaseEntity) {
    toolPurchases.value = toolPurchases.value.filterNot { it.purchaseId == record.purchaseId } + record
  }

  override fun observeToolEntitlements(userId: String) =
    toolPlans.map { list -> list.filter { it.userId == userId } }
  override fun observeAllToolEntitlements() = toolPlans
  override suspend fun getToolEntitlementsForUser(userId: String) =
    toolPlans.value.filter { it.userId == userId }
  override suspend fun getToolEntitlementById(entitlementId: String) =
    toolPlans.value.firstOrNull { it.entitlementId == entitlementId }
  override suspend fun upsertToolEntitlement(entity: ToolAccessPlanEntity) {
    toolPlans.value = toolPlans.value.filterNot { it.entitlementId == entity.entitlementId } + entity
  }

  override fun observeTokenPackageOverrides() = tokenOverrides
  override suspend fun upsertTokenPackageOverride(entity: TokenPackageOverrideEntity) {
    tokenOverrides.value = tokenOverrides.value.filterNot { it.tierName == entity.tierName } + entity
  }
  override suspend fun deleteTokenPackageOverride(tierName: String) {
    tokenOverrides.value = tokenOverrides.value.filterNot { it.tierName == tierName }
  }

  override fun observeToolAccessOverrides() = toolOverrides
  override suspend fun upsertToolAccessOverride(entity: ToolAccessOverrideEntity) {
    toolOverrides.value = toolOverrides.value.filterNot { it.planId == entity.planId } + entity
  }
  override suspend fun deleteToolAccessOverride(planId: String) {
    toolOverrides.value = toolOverrides.value.filterNot { it.planId == planId }
  }
}
