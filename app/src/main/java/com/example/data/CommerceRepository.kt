package com.example.data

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
import com.example.model.EsewaConfigState
import com.example.model.PaymentMethodChoice
import com.example.model.PaymentVerificationStatus
import com.example.model.TokenBalanceState
import com.example.model.TokenCatalog
import com.example.model.TokenPackageOverride
import com.example.model.TokenPackageSpec
import com.example.model.TokenPurchaseRecord
import com.example.model.TokenTier
import com.example.model.TokenTransactionType
import com.example.model.TokenUsageTransaction
import com.example.model.ToolAccessCatalog
import com.example.model.ToolAccessCategoryTier
import com.example.model.ToolAccessDurationUnit
import com.example.model.ToolAccessOverride
import com.example.model.ToolAccessPlanSpec
import com.example.model.ToolAccessPurchaseRecord
import com.example.model.UserProfileData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

sealed interface PurchaseSubmissionResult {
  data class SubmittedPending(val purchaseId: String, val message: String) : PurchaseSubmissionResult
  data class Rejected(val reason: String) : PurchaseSubmissionResult
}

sealed interface BackendPaymentCheckResult {
  data class Verified(val message: String) : BackendPaymentCheckResult
  data class StillPending(val message: String) : BackendPaymentCheckResult
  data class Rejected(val message: String) : BackendPaymentCheckResult
  data object BackendNotConfigured : BackendPaymentCheckResult
}

sealed interface AdminActionResult {
  data class Success(val message: String) : AdminActionResult
  data class Denied(val reason: String) : AdminActionResult
  data object BackendAuthRequired : AdminActionResult
}

sealed interface TokenDebitResult {
  data class Allowed(val costDeducted: Long, val remainingBalance: Long, val unlimited: Boolean) : TokenDebitResult
  data class InsufficientTokens(val requiredTokens: Long, val availableTokens: Long) : TokenDebitResult
}

data class UserEntitlementSnapshot(
  val userId: String,
  val tokenBalance: TokenBalanceState,
  val toolUnlockSummary: com.example.model.ToolUnlockSummary,
)

interface AdminAuthGateway {
  fun isBackendConfigured(): Boolean
  fun isAuthorizedSession(): Boolean
  fun currentAdminLabel(): String?
  suspend fun authenticateWithBackend(passcodeOrToken: String): AdminActionResult
  fun signOutAdminSession()
}

/**
 * Verifies admin authorization strictly against a configured backend service.
 * Never embeds hardcoded admin secrets, passwords, or merchant credentials in client code.
 */
class BackendAdminAuthGateway(
  private val configProvider: () -> EsewaConfigState = { EsewaConfigParser.fromBuildConfig() },
) : AdminAuthGateway {
  @Volatile private var sessionTokenInMemory: String? = null
  @Volatile private var verifiedOperatorLabel: String? = null

  override fun isBackendConfigured(): Boolean = configProvider().isBackendConfigured

  override fun isAuthorizedSession(): Boolean =
    isBackendConfigured() && !sessionTokenInMemory.isNullOrBlank()

  override fun currentAdminLabel(): String? = if (isAuthorizedSession()) verifiedOperatorLabel else null

  override suspend fun authenticateWithBackend(passcodeOrToken: String): AdminActionResult =
    withContext(Dispatchers.IO) {
      val baseUrl = configProvider().backendBaseUrl
        ?: return@withContext AdminActionResult.BackendAuthRequired
      val cleaned = passcodeOrToken.trim()
      if (cleaned.length < 6) {
        return@withContext AdminActionResult.Denied("Enter a valid backend-issued admin credential.")
      }

      runCatching {
        val url = URL("$baseUrl/admin/auth/session")
        val conn = (url.openConnection() as HttpURLConnection).apply {
          requestMethod = "POST"
          connectTimeout = 15_000
          readTimeout = 20_000
          doOutput = true
          setRequestProperty("Content-Type", "application/json; charset=UTF-8")
          setRequestProperty("Accept", "application/json")
        }
        try {
          val payload = JSONObject().put("adminCredential", cleaned)
          OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
            writer.write(payload.toString())
            writer.flush()
          }
          val code = conn.responseCode
          val stream = if (code in 200..299) conn.inputStream else conn.errorStream
          val body = stream?.bufferedReader(Charsets.UTF_8)?.use(BufferedReader::readText).orEmpty()
          val json = if (body.isBlank()) JSONObject() else JSONObject(body)
          val authorized = code in 200..299 && json.optBoolean("authorized", false)
          val sessionToken = json.optString("sessionToken")
          if (authorized && sessionToken.isNotBlank()) {
            sessionTokenInMemory = sessionToken
            verifiedOperatorLabel = json.optString("adminEmail").ifBlank { "Verified Backend Admin" }
            AdminActionResult.Success("Admin backend session verified.")
          } else {
            AdminActionResult.Denied(
              json.optString("error").ifBlank { "Backend rejected admin authorization (HTTP $code)." },
            )
          }
        } finally {
          conn.disconnect()
        }
      }.getOrElse { err ->
        AdminActionResult.Denied(err.message ?: "Unable to verify admin session with backend.")
      }
    }

  override fun signOutAdminSession() {
    sessionTokenInMemory = null
    verifiedOperatorLabel = null
  }
}

object PurchaseReferenceValidator {
  fun validate(rawReference: String): String? {
    val normalized = rawReference.trim()
    if (normalized.length < 6) return "Enter a valid payment reference / transaction ID (at least 6 characters)."
    if (normalized.length > 64) return "Transaction reference is too long."
    val allowed = Regex("^[A-Za-z0-9_\\-.:/]+$")
    if (!allowed.matches(normalized)) {
      return "Reference may contain letters, digits, '-', '_', '.', ':' or '/'."
    }
    return null
  }
}

class CommerceRepository(
  private val dao: CommerceDao,
  private val adminAuthGateway: AdminAuthGateway = BackendAdminAuthGateway(),
  private val configProvider: () -> EsewaConfigState = { EsewaConfigParser.fromBuildConfig() },
) {
  private val tokenMutationMutex = Mutex()

  fun isPaymentBackendConfigured(): Boolean = configProvider().isBackendConfigured
  fun isAdminAuthorized(): Boolean = adminAuthGateway.isAuthorizedSession()
  fun currentAdminLabel(): String? = adminAuthGateway.currentAdminLabel()

  suspend fun authenticateAdmin(credential: String): AdminActionResult =
    adminAuthGateway.authenticateWithBackend(credential)

  fun signOutAdmin() {
    adminAuthGateway.signOutAdminSession()
  }

  suspend fun ensureUserInitialized(
    profile: UserProfileData,
    userId: String = DEFAULT_LOCAL_USER_ID,
  ) = withContext(Dispatchers.IO) {
    val now = System.currentTimeMillis()
    dao.upsertUserAccount(
      UserAccountEntity(
        userId = userId,
        displayName = profile.displayName,
        handle = profile.handle,
        emailHint = profile.emailHint,
        isSignedIn = profile.isSignedIn,
        updatedAtEpochMs = now,
      ),
    )

    if (dao.getTokenBalance(userId) == null) {
      dao.upsertTokenBalance(
        TokenBalanceEntity(
          userId = userId,
          availableTokens = TokenCatalog.FREE_STARTER_TOKENS,
          hasUnlimitedLifetime = false,
          totalPurchasedTokens = 0L,
          totalUsedTokens = 0L,
          updatedAtEpochMs = now,
        ),
      )
      dao.insertTokenTransaction(
        TokenUsageTransactionEntity(
          transactionId = "tx_starter_$userId",
          userId = userId,
          typeName = TokenTransactionType.STARTER_GRANT.name,
          title = "FREE Starter Allocation (10K Tokens)",
          tokenDelta = TokenCatalog.FREE_STARTER_TOKENS,
          balanceAfter = TokenCatalog.FREE_STARTER_TOKENS,
          relatedToolNumber = null,
          isUnlimitedMode = false,
          note = "Automatic starter allocation for every new account",
          createdAtEpochMs = now,
        ),
      )
    }
  }

  fun observeUserAccounts(): Flow<List<UserAccountEntity>> = dao.observeUserAccounts()

  fun observeAllTokenBalances(): Flow<List<TokenBalanceState>> =
    dao.observeAllTokenBalances().map { list -> list.map { it.toModel() } }

  fun observeTokenBalance(userId: String = DEFAULT_LOCAL_USER_ID): Flow<TokenBalanceState> =
    dao.observeTokenBalance(userId).map { entity ->
      entity?.toModel() ?: TokenBalanceState(userId = userId)
    }

  fun observeTokenTransactions(userId: String = DEFAULT_LOCAL_USER_ID): Flow<List<TokenUsageTransaction>> =
    dao.observeTokenTransactions(userId).map { list -> list.map { it.toModel() } }

  fun observeTokenPurchases(userId: String = DEFAULT_LOCAL_USER_ID): Flow<List<TokenPurchaseRecord>> =
    dao.observeTokenPurchases(userId).map { list -> list.map { it.toModel() } }

  fun observeAllTokenPurchases(): Flow<List<TokenPurchaseRecord>> =
    dao.observeAllTokenPurchases().map { list -> list.map { it.toModel() } }

  fun observeToolAccessPurchases(userId: String = DEFAULT_LOCAL_USER_ID): Flow<List<ToolAccessPurchaseRecord>> =
    dao.observeToolAccessPurchases(userId).map { list -> list.map { it.toModel() } }

  fun observeAllToolAccessPurchases(): Flow<List<ToolAccessPurchaseRecord>> =
    dao.observeAllToolAccessPurchases().map { list -> list.map { it.toModel() } }

  fun observeToolEntitlements(userId: String = DEFAULT_LOCAL_USER_ID): Flow<List<ActiveToolPlanEntitlement>> =
    dao.observeToolEntitlements(userId).map { list -> list.map { it.toModel() } }

  fun observeAllToolEntitlements(): Flow<List<ActiveToolPlanEntitlement>> =
    dao.observeAllToolEntitlements().map { list -> list.map { it.toModel() } }

  fun observeTokenPackageOverrides(): Flow<List<TokenPackageOverride>> =
    dao.observeTokenPackageOverrides().map { list -> list.map { it.toModel() } }

  fun observeToolAccessOverrides(): Flow<List<ToolAccessOverride>> =
    dao.observeToolAccessOverrides().map { list -> list.map { it.toModel() } }

  /**
   * Combined reactive Room snapshot of the user's current token balance and unlocked AI tools.
   */
  fun observeUserEntitlementSnapshot(
    userId: String = DEFAULT_LOCAL_USER_ID,
  ): Flow<UserEntitlementSnapshot> = combine(
    observeTokenBalance(userId),
    observeToolEntitlements(userId),
  ) { balance, entitlements ->
    UserEntitlementSnapshot(
      userId = userId,
      tokenBalance = balance,
      toolUnlockSummary = com.example.model.ToolEntitlementEvaluator.evaluate(
        entitlements = entitlements,
        nowEpochMs = System.currentTimeMillis(),
      ),
    )
  }

  /**
   * Reads a point-in-time entitlement snapshot directly from Room.
   */
  suspend fun getUserEntitlementSnapshot(
    userId: String = DEFAULT_LOCAL_USER_ID,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): UserEntitlementSnapshot = withContext(Dispatchers.IO) {
    val balance = dao.getTokenBalance(userId)?.toModel() ?: TokenBalanceState(userId = userId)
    val entitlements = dao.getToolEntitlementsForUser(userId).map { it.toModel() }
    UserEntitlementSnapshot(
      userId = userId,
      tokenBalance = balance,
      toolUnlockSummary = com.example.model.ToolEntitlementEvaluator.evaluate(entitlements, nowEpochMs),
    )
  }

  suspend fun isToolUnlocked(
    userId: String = DEFAULT_LOCAL_USER_ID,
    toolNumber: Int,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): Boolean = withContext(Dispatchers.IO) {
    val entitlements = dao.getToolEntitlementsForUser(userId).map { it.toModel() }
    com.example.model.ToolEntitlementEvaluator.evaluate(entitlements, nowEpochMs).isToolUnlocked(toolNumber)
  }

  suspend fun hasEnoughTokens(
    userId: String = DEFAULT_LOCAL_USER_ID,
    requiredTokens: Long,
  ): Boolean = withContext(Dispatchers.IO) {
    val balance = dao.getTokenBalance(userId) ?: return@withContext requiredTokens <= TokenCatalog.FREE_STARTER_TOKENS
    balance.hasUnlimitedLifetime || balance.availableTokens >= requiredTokens.coerceAtLeast(0L)
  }

  /**
   * Submits a Token Store order strictly in PENDING status.
   * Never credits tokens on submission and blocks duplicate transaction IDs across both stores.
   */
  suspend fun submitTokenPurchaseRequest(
    userId: String = DEFAULT_LOCAL_USER_ID,
    pkg: TokenPackageSpec,
    paymentMethod: PaymentMethodChoice,
    transactionReference: String,
    userNote: String = "",
    nowEpochMs: Long = System.currentTimeMillis(),
  ): PurchaseSubmissionResult = withContext(Dispatchers.IO) {
    if (pkg.isFreeTier) {
      return@withContext PurchaseSubmissionResult.Rejected("FREE 10K Starter Tokens are included automatically.")
    }
    val validationErr = PurchaseReferenceValidator.validate(transactionReference)
    if (validationErr != null) {
      return@withContext PurchaseSubmissionResult.Rejected(validationErr)
    }
    val normalizedRef = transactionReference.trim()
    val duplicateInTokens = dao.countTokenPurchasesByReference(normalizedRef)
    val duplicateInTools = dao.countToolPurchasesByReference(normalizedRef)
    if (duplicateInTokens > 0 || duplicateInTools > 0) {
      return@withContext PurchaseSubmissionResult.Rejected(
        "Duplicate transaction reference \"$normalizedRef\". Each payment reference may only be submitted once.",
      )
    }

    val purchaseId = "TK-${UUID.randomUUID().toString().take(8).uppercase()}"
    dao.upsertTokenPurchase(
      TokenPurchaseEntity(
        purchaseId = purchaseId,
        userId = userId,
        tierName = pkg.tier.name,
        packageName = pkg.planName,
        tokenLabel = pkg.tokenBalanceLabel,
        tokensCredited = pkg.tokenAmount,
        isUnlimitedPackage = pkg.isUnlimited,
        priceNpr = pkg.priceNpr,
        paymentMethod = paymentMethod.displayName,
        transactionReference = normalizedRef,
        statusName = PaymentVerificationStatus.PENDING.name,
        note = userNote.trim().ifBlank { "Awaiting payment verification" },
        createdAtEpochMs = nowEpochMs,
        verifiedAtEpochMs = null,
      ),
    )
    PurchaseSubmissionResult.SubmittedPending(
      purchaseId = purchaseId,
      message = "Token order $purchaseId submitted in PENDING status. Tokens credit only after verification.",
    )
  }

  /**
   * Submits a Tool Access Store order strictly in PENDING status.
   * Never unlocks tools on submission and blocks duplicate transaction IDs across both stores.
   */
  suspend fun submitToolAccessPurchaseRequest(
    userId: String = DEFAULT_LOCAL_USER_ID,
    plan: ToolAccessPlanSpec,
    paymentMethod: PaymentMethodChoice,
    transactionReference: String,
    userNote: String = "",
    nowEpochMs: Long = System.currentTimeMillis(),
  ): PurchaseSubmissionResult = withContext(Dispatchers.IO) {
    if (plan.isFreePlan) {
      return@withContext PurchaseSubmissionResult.Rejected("FREE 5 Tools are already unlocked permanently.")
    }
    val validationErr = PurchaseReferenceValidator.validate(transactionReference)
    if (validationErr != null) {
      return@withContext PurchaseSubmissionResult.Rejected(validationErr)
    }
    val normalizedRef = transactionReference.trim()
    val duplicateInTokens = dao.countTokenPurchasesByReference(normalizedRef)
    val duplicateInTools = dao.countToolPurchasesByReference(normalizedRef)
    if (duplicateInTokens > 0 || duplicateInTools > 0) {
      return@withContext PurchaseSubmissionResult.Rejected(
        "Duplicate transaction reference \"$normalizedRef\". Each payment reference may only be submitted once.",
      )
    }

    val purchaseId = "TA-${UUID.randomUUID().toString().take(8).uppercase()}"
    dao.upsertToolAccessPurchase(
      ToolAccessPurchaseEntity(
        purchaseId = purchaseId,
        userId = userId,
        planId = plan.id,
        tierName = plan.tier.name,
        durationLabel = plan.durationLabel,
        additionalTools = plan.additionalTools,
        grantsLifetimeAll100 = plan.isLifetimeAllTools,
        priceNpr = plan.priceNpr,
        paymentMethod = paymentMethod.displayName,
        transactionReference = normalizedRef,
        statusName = PaymentVerificationStatus.PENDING.name,
        note = userNote.trim().ifBlank { "Awaiting payment verification" },
        createdAtEpochMs = nowEpochMs,
        verifiedAtEpochMs = null,
      ),
    )
    PurchaseSubmissionResult.SubmittedPending(
      purchaseId = purchaseId,
      message = "Tool Access order $purchaseId submitted in PENDING status. Tools unlock only after verification.",
    )
  }

  /**
   * Verifies an existing PENDING Token or Tool Access purchase via the configured backend API.
   * Never invents or simulates success when the backend URL is UNCONFIGURED.
   */
  suspend fun verifyPendingOrderWithBackend(
    purchaseId: String,
    isTokenOrder: Boolean,
  ): BackendPaymentCheckResult = withContext(Dispatchers.IO) {
    val baseUrl = configProvider().backendBaseUrl ?: return@withContext BackendPaymentCheckResult.BackendNotConfigured

    val reference: String
    val amountNpr: Long
    if (isTokenOrder) {
      val row = dao.getTokenPurchaseById(purchaseId)
        ?: return@withContext BackendPaymentCheckResult.Rejected("Token purchase not found.")
      reference = row.transactionReference
      amountNpr = row.priceNpr
    } else {
      val row = dao.getToolAccessPurchaseById(purchaseId)
        ?: return@withContext BackendPaymentCheckResult.Rejected("Tool Access purchase not found.")
      reference = row.transactionReference
      amountNpr = row.priceNpr
    }

    runCatching {
      val conn = (URL("$baseUrl/payments/commerce/verify").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 15_000
        readTimeout = 20_000
        doOutput = true
        setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        setRequestProperty("Accept", "application/json")
      }
      try {
        val payload = JSONObject().apply {
          put("purchaseId", purchaseId)
          put("storeType", if (isTokenOrder) "TOKEN_STORE" else "TOOL_ACCESS_STORE")
          put("transactionReference", reference)
          put("expectedAmountNpr", amountNpr)
        }
        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val body = stream?.bufferedReader(Charsets.UTF_8)?.use(BufferedReader::readText).orEmpty()
        val json = if (body.isBlank()) JSONObject() else JSONObject(body)
        val status = json.optString("status").uppercase()
        val verified = code in 200..299 && json.optBoolean("verified", false) && status == "COMPLETE"
        when {
          verified -> {
            val now = System.currentTimeMillis()
            if (isTokenOrder) {
              applyVerifiedTokenPurchaseInternal(purchaseId, "Backend verified ($reference)", now)
            } else {
              applyVerifiedToolPurchaseInternal(purchaseId, "Backend verified ($reference)", now)
            }
            BackendPaymentCheckResult.Verified("Payment verified by backend and activated.")
          }
          status == "PENDING" -> {
            BackendPaymentCheckResult.StillPending(
              json.optString("message").ifBlank { "Payment is still pending confirmation." },
            )
          }
          else -> {
            BackendPaymentCheckResult.Rejected(
              json.optString("error").ifBlank { "Payment not verified (status: ${status.ifBlank { "HTTP $code" }})." },
            )
          }
        }
      } finally {
        conn.disconnect()
      }
    }.getOrElse { err ->
      BackendPaymentCheckResult.Rejected(err.message ?: "Unable to connect to verification backend.")
    }
  }

  /**
   * Atomically validates tool unlock entitlement (when [requireToolUnlocked] is true),
   * checks token sufficiency, deducts tokens safely without negative balances,
   * and logs a transaction row in `token_transactions`.
   */
  suspend fun safeDeductTokensForToolUsage(
    userId: String = DEFAULT_LOCAL_USER_ID,
    toolNumber: Int,
    toolTitle: String,
    cost: Long,
    requireToolUnlocked: Boolean = true,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): TokenDebitResult = withContext(Dispatchers.IO) {
    val safeCost = cost.coerceAtLeast(0L)
    if (requireToolUnlocked) {
      val entitlements = dao.getToolEntitlementsForUser(userId).map { it.toModel() }
      val summary = com.example.model.ToolEntitlementEvaluator.evaluate(entitlements, nowEpochMs)
      if (!summary.isToolUnlocked(toolNumber)) {
        val currentBal = dao.getTokenBalance(userId)?.availableTokens ?: TokenCatalog.FREE_STARTER_TOKENS
        return@withContext TokenDebitResult.InsufficientTokens(
          requiredTokens = safeCost,
          availableTokens = currentBal,
        )
      }
    }
    deductTokensForToolRun(
      userId = userId,
      toolNumber = toolNumber,
      toolTitle = toolTitle,
      cost = safeCost,
      nowEpochMs = nowEpochMs,
    )
  }

  /**
   * Deducts tokens for an AI tool run under a mutex lock and records an audit entry in token_transactions.
   */
  suspend fun deductTokensForToolRun(
    userId: String = DEFAULT_LOCAL_USER_ID,
    toolNumber: Int,
    toolTitle: String,
    cost: Long,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): TokenDebitResult = withContext(Dispatchers.IO) {
    val safeCost = cost.coerceAtLeast(0L)
    tokenMutationMutex.withLock {
      val current = dao.getTokenBalance(userId) ?: TokenBalanceEntity(
        userId = userId,
        availableTokens = TokenCatalog.FREE_STARTER_TOKENS,
        hasUnlimitedLifetime = false,
        totalPurchasedTokens = 0L,
        totalUsedTokens = 0L,
        updatedAtEpochMs = nowEpochMs,
      )

      if (current.hasUnlimitedLifetime) {
        val updated = current.copy(
          totalUsedTokens = current.totalUsedTokens + safeCost,
          updatedAtEpochMs = nowEpochMs,
        )
        dao.upsertTokenBalance(updated)
        dao.insertTokenTransaction(
          TokenUsageTransactionEntity(
            transactionId = "use_${UUID.randomUUID().toString().take(10)}",
            userId = userId,
            typeName = TokenTransactionType.TOOL_USAGE_DEBIT.name,
            title = "#$toolNumber $toolTitle",
            tokenDelta = 0L,
            balanceAfter = updated.availableTokens,
            relatedToolNumber = toolNumber,
            isUnlimitedMode = true,
            note = "Unlimited* allowance used (~$safeCost quota units)",
            createdAtEpochMs = nowEpochMs,
          ),
        )
        return@withLock TokenDebitResult.Allowed(
          costDeducted = 0L,
          remainingBalance = updated.availableTokens,
          unlimited = true,
        )
      }

      if (current.availableTokens < safeCost) {
        return@withLock TokenDebitResult.InsufficientTokens(
          requiredTokens = safeCost,
          availableTokens = current.availableTokens,
        )
      }

      val remaining = (current.availableTokens - safeCost).coerceAtLeast(0L)
      val updated = current.copy(
        availableTokens = remaining,
        totalUsedTokens = current.totalUsedTokens + safeCost,
        updatedAtEpochMs = nowEpochMs,
      )
      dao.upsertTokenBalance(updated)
      dao.insertTokenTransaction(
        TokenUsageTransactionEntity(
          transactionId = "use_${UUID.randomUUID().toString().take(10)}",
          userId = userId,
          typeName = TokenTransactionType.TOOL_USAGE_DEBIT.name,
          title = "#$toolNumber $toolTitle",
          tokenDelta = -safeCost,
          balanceAfter = remaining,
          relatedToolNumber = toolNumber,
          isUnlimitedMode = false,
          note = "AI tool execution deduction",
          createdAtEpochMs = nowEpochMs,
        ),
      )
      TokenDebitResult.Allowed(costDeducted = safeCost, remainingBalance = remaining, unlimited = false)
    }
  }

  // ---- ADMIN-ONLY OPERATIONS (Strictly gated by AdminAuthGateway) ----

  suspend fun approveTokenPurchaseByAdmin(
    purchaseId: String,
    adminNote: String = "Approved by verified admin",
    nowEpochMs: Long = System.currentTimeMillis(),
  ): AdminActionResult = withContext(Dispatchers.IO) {
    if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
    if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
    val applied = applyVerifiedTokenPurchaseInternal(purchaseId, adminNote, nowEpochMs)
    if (applied) AdminActionResult.Success("Token purchase $purchaseId verified and balance credited.")
    else AdminActionResult.Denied("Unable to approve token purchase $purchaseId.")
  }

  suspend fun rejectTokenPurchaseByAdmin(
    purchaseId: String,
    reason: String,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): AdminActionResult = withContext(Dispatchers.IO) {
    if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
    if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
    val row = dao.getTokenPurchaseById(purchaseId)
      ?: return@withContext AdminActionResult.Denied("Token purchase $purchaseId not found.")
    if (row.statusName != PaymentVerificationStatus.PENDING.name) {
      return@withContext AdminActionResult.Denied("Only PENDING requests can be rejected.")
    }
    dao.upsertTokenPurchase(
      row.copy(
        statusName = PaymentVerificationStatus.REJECTED.name,
        note = reason.trim().ifBlank { "Rejected during verification" },
        verifiedAtEpochMs = nowEpochMs,
      ),
    )
    AdminActionResult.Success("Token purchase $purchaseId marked REJECTED.")
  }

  suspend fun approveToolPurchaseByAdmin(
    purchaseId: String,
    adminNote: String = "Approved by verified admin",
    nowEpochMs: Long = System.currentTimeMillis(),
  ): AdminActionResult = withContext(Dispatchers.IO) {
    if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
    if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
    val applied = applyVerifiedToolPurchaseInternal(purchaseId, adminNote, nowEpochMs)
    if (applied) AdminActionResult.Success("Tool Access purchase $purchaseId verified and plan activated.")
    else AdminActionResult.Denied("Unable to approve tool access purchase $purchaseId.")
  }

  suspend fun rejectToolPurchaseByAdmin(
    purchaseId: String,
    reason: String,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): AdminActionResult = withContext(Dispatchers.IO) {
    if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
    if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
    val row = dao.getToolAccessPurchaseById(purchaseId)
      ?: return@withContext AdminActionResult.Denied("Tool Access purchase $purchaseId not found.")
    if (row.statusName != PaymentVerificationStatus.PENDING.name) {
      return@withContext AdminActionResult.Denied("Only PENDING requests can be rejected.")
    }
    dao.upsertToolAccessPurchase(
      row.copy(
        statusName = PaymentVerificationStatus.REJECTED.name,
        note = reason.trim().ifBlank { "Rejected during verification" },
        verifiedAtEpochMs = nowEpochMs,
      ),
    )
    AdminActionResult.Success("Tool Access purchase $purchaseId marked REJECTED.")
  }

  suspend fun adjustTokenBalanceByAdmin(
    userId: String = DEFAULT_LOCAL_USER_ID,
    deltaTokens: Long,
    setUnlimitedLifetime: Boolean? = null,
    note: String = "Admin adjustment",
    nowEpochMs: Long = System.currentTimeMillis(),
  ): AdminActionResult = withContext(Dispatchers.IO) {
    if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
    if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
    val current = dao.getTokenBalance(userId) ?: TokenBalanceEntity(
      userId = userId,
      availableTokens = TokenCatalog.FREE_STARTER_TOKENS,
      hasUnlimitedLifetime = false,
      totalPurchasedTokens = 0L,
      totalUsedTokens = 0L,
      updatedAtEpochMs = nowEpochMs,
    )
    val nextBalance = (current.availableTokens + deltaTokens).coerceAtLeast(0L)
    val nextUnlimited = setUnlimitedLifetime ?: current.hasUnlimitedLifetime
    dao.upsertTokenBalance(
      current.copy(
        availableTokens = nextBalance,
        hasUnlimitedLifetime = nextUnlimited,
        updatedAtEpochMs = nowEpochMs,
      ),
    )
    dao.insertTokenTransaction(
      TokenUsageTransactionEntity(
        transactionId = "adm_${UUID.randomUUID().toString().take(8)}",
        userId = userId,
        typeName = TokenTransactionType.ADMIN_ADJUSTMENT.name,
        title = "Admin Token Adjustment",
        tokenDelta = deltaTokens,
        balanceAfter = nextBalance,
        relatedToolNumber = null,
        isUnlimitedMode = nextUnlimited,
        note = note,
        createdAtEpochMs = nowEpochMs,
      ),
    )
    AdminActionResult.Success("Updated user token balance.")
  }

  suspend fun revokeToolEntitlementByAdmin(entitlementId: String): AdminActionResult =
    withContext(Dispatchers.IO) {
      if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
      if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
      val row = dao.getToolEntitlementById(entitlementId)
        ?: return@withContext AdminActionResult.Denied("Entitlement not found.")
      dao.upsertToolEntitlement(row.copy(revokedByAdmin = true))
      AdminActionResult.Success("Revoked tool access entitlement $entitlementId.")
    }

  suspend fun saveTokenPackageOverrideByAdmin(
    tier: TokenTier,
    tokenAmount: Long,
    tokenLabel: String,
    priceNpr: Long,
    priceDisplay: String,
  ): AdminActionResult = withContext(Dispatchers.IO) {
    if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
    if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
    dao.upsertTokenPackageOverride(
      TokenPackageOverrideEntity(
        tierName = tier.name,
        customTokenAmount = tokenAmount.coerceAtLeast(0L),
        customTokenLabel = tokenLabel.trim(),
        customPriceNpr = priceNpr.coerceAtLeast(0L),
        customPriceDisplay = priceDisplay.trim(),
        updatedAtEpochMs = System.currentTimeMillis(),
      ),
    )
    AdminActionResult.Success("Updated ${tier.displayName} Token pricing.")
  }

  suspend fun saveToolAccessOverrideByAdmin(
    plan: ToolAccessPlanSpec,
    durationLabel: String,
    durationCount: Int,
    durationUnit: ToolAccessDurationUnit,
    priceNpr: Long,
    additionalTools: Int,
  ): AdminActionResult = withContext(Dispatchers.IO) {
    if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
    if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
    dao.upsertToolAccessOverride(
      ToolAccessOverrideEntity(
        planId = plan.id,
        customDurationLabel = durationLabel.trim(),
        customDurationCount = durationCount.coerceAtLeast(0),
        customDurationUnitName = durationUnit.name,
        customPriceNpr = priceNpr.coerceAtLeast(0L),
        customAdditionalTools = additionalTools.coerceIn(0, 100),
        updatedAtEpochMs = System.currentTimeMillis(),
      ),
    )
    AdminActionResult.Success("Updated ${plan.tier.title} (${plan.durationLabel}) pricing.")
  }

  suspend fun resetTokenPackageOverrideByAdmin(tier: TokenTier): AdminActionResult =
    withContext(Dispatchers.IO) {
      if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
      if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
      dao.deleteTokenPackageOverride(tier.name)
      AdminActionResult.Success("Reset ${tier.displayName} Token pricing to default.")
    }

  suspend fun resetToolAccessOverrideByAdmin(planId: String): AdminActionResult =
    withContext(Dispatchers.IO) {
      if (!adminAuthGateway.isBackendConfigured()) return@withContext AdminActionResult.BackendAuthRequired
      if (!adminAuthGateway.isAuthorizedSession()) return@withContext AdminActionResult.Denied("Admin authorization required.")
      dao.deleteToolAccessOverride(planId)
      AdminActionResult.Success("Reset tool plan $planId pricing to default.")
    }

  private suspend fun applyVerifiedTokenPurchaseInternal(
    purchaseId: String,
    note: String,
    nowEpochMs: Long,
  ): Boolean {
    val purchase = dao.getTokenPurchaseById(purchaseId) ?: return false
    if (purchase.statusName != PaymentVerificationStatus.PENDING.name) return false

    val currentBalance = dao.getTokenBalance(purchase.userId) ?: TokenBalanceEntity(
      userId = purchase.userId,
      availableTokens = TokenCatalog.FREE_STARTER_TOKENS,
      hasUnlimitedLifetime = false,
      totalPurchasedTokens = 0L,
      totalUsedTokens = 0L,
      updatedAtEpochMs = nowEpochMs,
    )

    val nextAvailable = if (purchase.isUnlimitedPackage) {
      currentBalance.availableTokens
    } else {
      currentBalance.availableTokens + purchase.tokensCredited
    }
    val nextPurchased = currentBalance.totalPurchasedTokens + purchase.tokensCredited
    val nextUnlimited = currentBalance.hasUnlimitedLifetime || purchase.isUnlimitedPackage

    dao.upsertTokenPurchase(
      purchase.copy(
        statusName = PaymentVerificationStatus.VERIFIED.name,
        note = note,
        verifiedAtEpochMs = nowEpochMs,
      ),
    )
    dao.upsertTokenBalance(
      currentBalance.copy(
        availableTokens = nextAvailable,
        hasUnlimitedLifetime = nextUnlimited,
        totalPurchasedTokens = nextPurchased,
        updatedAtEpochMs = nowEpochMs,
      ),
    )
    dao.insertTokenTransaction(
      TokenUsageTransactionEntity(
        transactionId = "cred_${UUID.randomUUID().toString().take(8)}",
        userId = purchase.userId,
        typeName = TokenTransactionType.PURCHASE_CREDIT.name,
        title = "${purchase.packageName} (${purchase.tokenLabel})",
        tokenDelta = if (purchase.isUnlimitedPackage) 0L else purchase.tokensCredited,
        balanceAfter = nextAvailable,
        relatedToolNumber = null,
        isUnlimitedMode = purchase.isUnlimitedPackage,
        note = "Verified purchase $purchaseId (Ref: ${purchase.transactionReference})",
        createdAtEpochMs = nowEpochMs,
      ),
    )
    return true
  }

  private suspend fun applyVerifiedToolPurchaseInternal(
    purchaseId: String,
    note: String,
    nowEpochMs: Long,
  ): Boolean {
    val purchase = dao.getToolAccessPurchaseById(purchaseId) ?: return false
    if (purchase.statusName != PaymentVerificationStatus.PENDING.name) return false

    val planSpec = ToolAccessCatalog.allDefaultPlans.firstOrNull { it.id == purchase.planId }
    val expiryEpoch = planSpec?.computeExpiryEpochMs(nowEpochMs)
      ?: computeFallbackExpiry(purchase.durationLabel, purchase.grantsLifetimeAll100, nowEpochMs)

    dao.upsertToolAccessPurchase(
      purchase.copy(
        statusName = PaymentVerificationStatus.VERIFIED.name,
        note = note,
        verifiedAtEpochMs = nowEpochMs,
      ),
    )
    dao.upsertToolEntitlement(
      ToolAccessPlanEntity(
        entitlementId = "ent_${UUID.randomUUID().toString().take(8)}",
        userId = purchase.userId,
        purchaseId = purchase.purchaseId,
        planId = purchase.planId,
        tierName = purchase.tierName,
        durationLabel = purchase.durationLabel,
        additionalTools = purchase.additionalTools,
        grantsLifetimeAll100 = purchase.grantsLifetimeAll100,
        purchasedAtEpochMs = nowEpochMs,
        expiresAtEpochMs = if (purchase.grantsLifetimeAll100) null else expiryEpoch,
        revokedByAdmin = false,
      ),
    )
    return true
  }

  private fun computeFallbackExpiry(label: String, isLifetime: Boolean, startMs: Long): Long? {
    if (isLifetime || label.equals("Lifetime", ignoreCase = true)) return null
    val num = label.filter { it.isDigit() }.toIntOrNull() ?: 1
    val dayMs = 86_400_000L
    return when {
      label.endsWith("D", ignoreCase = true) -> startMs + num * dayMs
      label.endsWith("W", ignoreCase = true) -> startMs + num * 7L * dayMs
      label.endsWith("M", ignoreCase = true) -> startMs + num * 30L * dayMs
      label.endsWith("Y", ignoreCase = true) -> startMs + num * 365L * dayMs
      else -> startMs + num * dayMs
    }
  }
}

private fun TokenBalanceEntity.toModel() = TokenBalanceState(
  userId = userId,
  availableTokens = availableTokens,
  hasUnlimitedLifetime = hasUnlimitedLifetime,
  totalPurchasedTokens = totalPurchasedTokens,
  totalUsedTokens = totalUsedTokens,
  updatedAtEpochMs = updatedAtEpochMs,
)

private fun TokenUsageTransactionEntity.toModel() = TokenUsageTransaction(
  transactionId = transactionId,
  userId = userId,
  type = runCatching { TokenTransactionType.valueOf(typeName) }.getOrDefault(TokenTransactionType.TOOL_USAGE_DEBIT),
  title = title,
  tokenDelta = tokenDelta,
  balanceAfter = balanceAfter,
  relatedToolNumber = relatedToolNumber,
  isUnlimitedMode = isUnlimitedMode,
  note = note,
  createdAtEpochMs = createdAtEpochMs,
)

private fun TokenPurchaseEntity.toModel() = TokenPurchaseRecord(
  purchaseId = purchaseId,
  userId = userId,
  tier = runCatching { TokenTier.valueOf(tierName) }.getOrDefault(TokenTier.BASIC),
  packageName = packageName,
  tokenLabel = tokenLabel,
  tokensCredited = tokensCredited,
  isUnlimitedPackage = isUnlimitedPackage,
  priceNpr = priceNpr,
  paymentMethod = paymentMethod,
  transactionReference = transactionReference,
  status = runCatching { PaymentVerificationStatus.valueOf(statusName) }.getOrDefault(PaymentVerificationStatus.PENDING),
  note = note,
  createdAtEpochMs = createdAtEpochMs,
  verifiedAtEpochMs = verifiedAtEpochMs,
)

private fun ToolAccessPurchaseEntity.toModel() = ToolAccessPurchaseRecord(
  purchaseId = purchaseId,
  userId = userId,
  planId = planId,
  tier = runCatching { ToolAccessCategoryTier.valueOf(tierName) }.getOrDefault(ToolAccessCategoryTier.BASIC),
  durationLabel = durationLabel,
  additionalTools = additionalTools,
  grantsLifetimeAll100 = grantsLifetimeAll100,
  priceNpr = priceNpr,
  paymentMethod = paymentMethod,
  transactionReference = transactionReference,
  status = runCatching { PaymentVerificationStatus.valueOf(statusName) }.getOrDefault(PaymentVerificationStatus.PENDING),
  note = note,
  createdAtEpochMs = createdAtEpochMs,
  verifiedAtEpochMs = verifiedAtEpochMs,
)

private fun ToolAccessPlanEntity.toModel() = ActiveToolPlanEntitlement(
  entitlementId = entitlementId,
  userId = userId,
  purchaseId = purchaseId,
  planId = planId,
  tier = runCatching { ToolAccessCategoryTier.valueOf(tierName) }.getOrDefault(ToolAccessCategoryTier.BASIC),
  durationLabel = durationLabel,
  additionalTools = additionalTools,
  grantsLifetimeAll100 = grantsLifetimeAll100,
  purchasedAtEpochMs = purchasedAtEpochMs,
  expiresAtEpochMs = expiresAtEpochMs,
  revokedByAdmin = revokedByAdmin,
)

private fun TokenPackageOverrideEntity.toModel() = TokenPackageOverride(
  tier = runCatching { TokenTier.valueOf(tierName) }.getOrDefault(TokenTier.BASIC),
  customTokenAmount = customTokenAmount,
  customTokenLabel = customTokenLabel,
  customPriceNpr = customPriceNpr,
  customPriceDisplay = customPriceDisplay,
  updatedAtEpochMs = updatedAtEpochMs,
)

private fun ToolAccessOverrideEntity.toModel() = ToolAccessOverride(
  planId = planId,
  customDurationLabel = customDurationLabel,
  customDurationCount = customDurationCount,
  customDurationUnit = runCatching { ToolAccessDurationUnit.valueOf(customDurationUnitName) }.getOrDefault(ToolAccessDurationUnit.DAYS),
  customPriceNpr = customPriceNpr,
  customAdditionalTools = customAdditionalTools,
  updatedAtEpochMs = updatedAtEpochMs,
)
