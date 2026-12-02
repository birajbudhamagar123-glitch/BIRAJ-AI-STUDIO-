package com.example.data

import android.content.Context
import com.example.BuildConfig
import com.example.model.AccountEntitlementState
import com.example.model.BillingCycle
import com.example.model.EsewaConfigState
import com.example.model.EsewaEnvironment
import com.example.model.EsewaSignedCheckoutSession
import com.example.model.PaymentHistoryRecord
import com.example.model.PaymentRecordStatus
import com.example.model.PremiumCatalog
import com.example.model.SubscriptionTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

sealed interface BillingVerificationResult {
  data class Verified(
    val transactionId: String,
    val receiptToken: String,
    val planTier: SubscriptionTier,
    val billingCycle: BillingCycle,
    val chargedAmountDisplay: String,
    val verifiedAtEpochMs: Long,
  ) : BillingVerificationResult

  data class Failed(val reason: String) : BillingVerificationResult

  data object BillingNotConfigured : BillingVerificationResult
}

sealed interface EsewaInitiationResult {
  data class SignedSession(val session: EsewaSignedCheckoutSession) : EsewaInitiationResult
  data class Failed(val reason: String) : EsewaInitiationResult
  data object BackendNotConfigured : EsewaInitiationResult
}

sealed interface EsewaVerificationResult {
  data class Verified(
    val transactionId: String,
    val refId: String,
    val planTier: SubscriptionTier,
    val billingCycle: BillingCycle,
    val chargedAmountDisplay: String,
    val verifiedAtEpochMs: Long,
  ) : EsewaVerificationResult

  data class Pending(
    val transactionUuid: String,
    val message: String,
  ) : EsewaVerificationResult

  data class Failed(val reason: String) : EsewaVerificationResult

  data object BackendNotConfigured : EsewaVerificationResult
}

object EsewaConfigParser {
  fun parse(
    environmentRaw: String,
    backendBaseUrlRaw: String,
    proMonthlyNprRaw: String,
    proYearlyNprRaw: String,
    premiumMonthlyNprRaw: String,
    premiumYearlyNprRaw: String,
  ): EsewaConfigState {
    val env = when (environmentRaw.trim().uppercase()) {
      "PRODUCTION", "PROD" -> EsewaEnvironment.PRODUCTION
      else -> EsewaEnvironment.SANDBOX
    }

    val cleanedUrl = sanitizeConfiguredValue(backendBaseUrlRaw)?.trimEnd('/')
    val validUrl = cleanedUrl?.takeIf { url ->
      url.startsWith("https://", ignoreCase = true) ||
        url.startsWith("http://localhost", ignoreCase = true) ||
        url.startsWith("http://10.0.2.2", ignoreCase = true)
    }

    val priceMap = buildMap<Pair<SubscriptionTier, BillingCycle>, Int?> {
      put(SubscriptionTier.PRO to BillingCycle.MONTHLY, parsePositiveNpr(proMonthlyNprRaw))
      put(SubscriptionTier.PRO to BillingCycle.YEARLY, parsePositiveNpr(proYearlyNprRaw))
      put(SubscriptionTier.PREMIUM to BillingCycle.MONTHLY, parsePositiveNpr(premiumMonthlyNprRaw))
      put(SubscriptionTier.PREMIUM to BillingCycle.YEARLY, parsePositiveNpr(premiumYearlyNprRaw))
    }

    return EsewaConfigState(
      environment = env,
      backendBaseUrl = validUrl,
      configuredNprPrices = priceMap,
    )
  }

  fun fromBuildConfig(): EsewaConfigState = parse(
    environmentRaw = BuildConfig.ESEWA_ENVIRONMENT,
    backendBaseUrlRaw = BuildConfig.ESEWA_BACKEND_BASE_URL,
    proMonthlyNprRaw = BuildConfig.ESEWA_PRO_MONTHLY_NPR,
    proYearlyNprRaw = BuildConfig.ESEWA_PRO_YEARLY_NPR,
    premiumMonthlyNprRaw = BuildConfig.ESEWA_PREMIUM_MONTHLY_NPR,
    premiumYearlyNprRaw = BuildConfig.ESEWA_PREMIUM_YEARLY_NPR,
  )

  private fun sanitizeConfiguredValue(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    if (trimmed.equals("UNCONFIGURED", ignoreCase = true)) return null
    if (trimmed.startsWith("MY_", ignoreCase = true)) return null
    return trimmed
  }

  private fun parsePositiveNpr(raw: String): Int? {
    val cleaned = sanitizeConfiguredValue(raw) ?: return null
    val parsed = cleaned.toIntOrNull() ?: return null
    return parsed.takeIf { it > 0 }
  }
}

interface EsewaMerchantGateway {
  fun getConfig(): EsewaConfigState
  suspend fun initiateCheckout(tier: SubscriptionTier, cycle: BillingCycle): EsewaInitiationResult
  suspend fun verifyTransactionOnBackend(
    tier: SubscriptionTier,
    cycle: BillingCycle,
    transactionUuid: String,
    encodedCallbackData: String?,
  ): EsewaVerificationResult
}

/**
 * Official eSewa Merchant API (ePay v2) client delegating HMAC signature generation
 * and server-to-server `/api/epay/transaction/status/` verification to the configured backend.
 * Never fabricates credentials, prices, or successful payments.
 */
class OfficialEsewaMerchantGateway(
  private val configProvider: () -> EsewaConfigState = { EsewaConfigParser.fromBuildConfig() },
) : EsewaMerchantGateway {

  override fun getConfig(): EsewaConfigState = configProvider()

  override suspend fun initiateCheckout(
    tier: SubscriptionTier,
    cycle: BillingCycle,
  ): EsewaInitiationResult = withContext(Dispatchers.IO) {
    val config = getConfig()
    val baseUrl = config.backendBaseUrl ?: return@withContext EsewaInitiationResult.BackendNotConfigured
    val nprAmount = config.rawNprAmount(tier, cycle)
      ?: return@withContext EsewaInitiationResult.Failed("NPR price is not configured for ${tier.displayName} (${cycle.displayName}).")

    runCatching {
      val payload = JSONObject().apply {
        put("planTier", tier.name)
        put("billingCycle", cycle.name)
        put("amountNpr", nprAmount)
        put("environment", config.environment.name)
        put("officialFormUrl", config.environment.formEndpointUrl)
      }
      val responseJson = postJson("$baseUrl/payments/esewa/initiate", payload)
      val formUrl = responseJson.optString("formUrl").ifBlank { config.environment.formEndpointUrl }
      val transactionUuid = responseJson.optString("transaction_uuid")
      val productCode = responseJson.optString("product_code")
      val totalAmount = responseJson.optString("total_amount")
      val signature = responseJson.optString("signature")

      if (transactionUuid.isBlank() || productCode.isBlank() || totalAmount.isBlank() || signature.isBlank()) {
        return@withContext EsewaInitiationResult.Failed(
          responseJson.optString("error").ifBlank { "Backend did not return a signed eSewa ePay v2 session." },
        )
      }

      EsewaInitiationResult.SignedSession(
        EsewaSignedCheckoutSession(
          formUrl = formUrl,
          amount = responseJson.optString("amount", totalAmount),
          taxAmount = responseJson.optString("tax_amount", "0"),
          totalAmount = totalAmount,
          transactionUuid = transactionUuid,
          productCode = productCode,
          productServiceCharge = responseJson.optString("product_service_charge", "0"),
          productDeliveryCharge = responseJson.optString("product_delivery_charge", "0"),
          successUrl = responseJson.getString("success_url"),
          failureUrl = responseJson.getString("failure_url"),
          signedFieldNames = responseJson.optString("signed_field_names", "total_amount,transaction_uuid,product_code"),
          signature = signature,
          environment = config.environment,
        ),
      )
    }.getOrElse { err ->
      EsewaInitiationResult.Failed(err.message ?: "Unable to connect to payment backend.")
    }
  }

  override suspend fun verifyTransactionOnBackend(
    tier: SubscriptionTier,
    cycle: BillingCycle,
    transactionUuid: String,
    encodedCallbackData: String?,
  ): EsewaVerificationResult = withContext(Dispatchers.IO) {
    val config = getConfig()
    val baseUrl = config.backendBaseUrl ?: return@withContext EsewaVerificationResult.BackendNotConfigured
    val nprAmount = config.rawNprAmount(tier, cycle)

    runCatching {
      val payload = JSONObject().apply {
        put("planTier", tier.name)
        put("billingCycle", cycle.name)
        put("transaction_uuid", transactionUuid)
        put("environment", config.environment.name)
        put("officialStatusUrl", config.environment.statusCheckBaseUrl)
        if (!encodedCallbackData.isNullOrBlank()) put("data", encodedCallbackData)
        if (nprAmount != null) put("expectedAmountNpr", nprAmount)
      }
      val responseJson = postJson("$baseUrl/payments/esewa/verify", payload)
      val status = responseJson.optString("status").uppercase()
      val verified = responseJson.optBoolean("verified", false)
      val refId = responseJson.optString("ref_id")
        .ifBlank { responseJson.optString("transaction_code") }
        .ifBlank { transactionUuid }

      when {
        verified && status == "COMPLETE" -> {
          val priceDisplay = responseJson.optString("amountDisplay")
            .ifBlank { config.formattedPrice(tier, cycle) ?: "NPR" }
          EsewaVerificationResult.Verified(
            transactionId = transactionUuid,
            refId = refId,
            planTier = tier,
            billingCycle = cycle,
            chargedAmountDisplay = priceDisplay,
            verifiedAtEpochMs = System.currentTimeMillis(),
          )
        }
        status == "PENDING" || status == "AMBIGUOUS" -> {
          EsewaVerificationResult.Pending(
            transactionUuid = transactionUuid,
            message = responseJson.optString("message")
              .ifBlank { "eSewa payment is pending bank confirmation. Your plan remains locked until verified COMPLETE." },
          )
        }
        else -> {
          EsewaVerificationResult.Failed(
            responseJson.optString("message")
              .ifBlank { responseJson.optString("error") }
              .ifBlank { "eSewa verification failed (status: ${status.ifBlank { "UNVERIFIED" }})." },
          )
        }
      }
    }.getOrElse { err ->
      EsewaVerificationResult.Failed(err.message ?: "Unable to verify payment with backend.")
    }
  }

  private fun postJson(endpointUrl: String, payload: JSONObject): JSONObject {
    val connection = (URL(endpointUrl).openConnection() as HttpURLConnection).apply {
      requestMethod = "POST"
      connectTimeout = 15_000
      readTimeout = 20_000
      doOutput = true
      setRequestProperty("Content-Type", "application/json; charset=UTF-8")
      setRequestProperty("Accept", "application/json")
    }
    return try {
      OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
        writer.write(payload.toString())
        writer.flush()
      }
      val code = connection.responseCode
      val stream = if (code in 200..299) connection.inputStream else connection.errorStream
      val body = stream?.bufferedReader(Charsets.UTF_8)?.use(BufferedReader::readText).orEmpty()
      if (body.isBlank()) {
        JSONObject().put("error", "HTTP $code empty response from payment backend")
      } else {
        JSONObject(body)
      }
    } finally {
      connection.disconnect()
    }
  }
}

interface BillingGateway {
  fun isStoreConfigured(): Boolean
  fun getConfiguredPrice(tier: SubscriptionTier, cycle: BillingCycle): String?
  suspend fun verifyAndPurchase(tier: SubscriptionTier, cycle: BillingCycle): BillingVerificationResult
  suspend fun restoreVerifiedSubscription(): BillingVerificationResult
}

/**
 * Safe placeholder for Google Play Billing / verified server-side checkout.
 * Does not fabricate live store prices and never pretends an unverified payment succeeded.
 */
class PlaceholderPlayBillingGateway : BillingGateway {
  override fun isStoreConfigured(): Boolean = false

  override fun getConfiguredPrice(tier: SubscriptionTier, cycle: BillingCycle): String? {
    return if (tier == SubscriptionTier.FREE) "Free" else null
  }

  override suspend fun verifyAndPurchase(
    tier: SubscriptionTier,
    cycle: BillingCycle,
  ): BillingVerificationResult {
    delay(650)
    if (tier == SubscriptionTier.FREE) {
      return BillingVerificationResult.Failed("You are already eligible for the Free Plan without payment.")
    }
    return BillingVerificationResult.BillingNotConfigured
  }

  override suspend fun restoreVerifiedSubscription(): BillingVerificationResult {
    delay(550)
    return BillingVerificationResult.BillingNotConfigured
  }
}

class PremiumPreferences(context: Context) {
  private val prefs = context.getSharedPreferences("biraj_premium_prefs", Context.MODE_PRIVATE)

  fun loadEntitlement(): AccountEntitlementState {
    val isVerified = prefs.getBoolean(KEY_VERIFIED, false)
    val savedTierName = prefs.getString(KEY_TIER, SubscriptionTier.FREE.name)
    val tier = runCatching { SubscriptionTier.valueOf(savedTierName ?: SubscriptionTier.FREE.name) }
      .getOrDefault(SubscriptionTier.FREE)

    // Safety invariant: paid tiers can ONLY be active if backed by a verified transaction.
    val effectiveTier = if (isVerified) tier else SubscriptionTier.FREE
    val spec = PremiumCatalog.planFor(effectiveTier)
    val cycleName = prefs.getString(KEY_CYCLE, BillingCycle.MONTHLY.name)
    val cycle = runCatching { BillingCycle.valueOf(cycleName ?: BillingCycle.MONTHLY.name) }
      .getOrDefault(BillingCycle.MONTHLY)

    return AccountEntitlementState(
      activeTier = effectiveTier,
      billingCycle = cycle,
      creditsRemaining = prefs.getInt(KEY_CREDITS_REMAINING, spec.monthlyCredits),
      creditsTotal = spec.monthlyCredits,
      imagesUsed = prefs.getInt(KEY_IMAGES_USED, 0),
      imagesLimit = spec.monthlyImageLimit,
      videosUsed = prefs.getInt(KEY_VIDEOS_USED, 0),
      videosLimit = spec.monthlyVideoLimit,
      toolsUnlockedCount = spec.toolsUnlockedCount,
      totalToolsCount = 100,
      isVerifiedSubscription = isVerified && effectiveTier != SubscriptionTier.FREE,
      lastTransactionId = prefs.getString(KEY_LAST_TX_ID, null),
    )
  }

  fun saveVerifiedEntitlement(verified: BillingVerificationResult.Verified): AccountEntitlementState {
    val spec = PremiumCatalog.planFor(verified.planTier)
    prefs.edit()
      .putBoolean(KEY_VERIFIED, true)
      .putString(KEY_TIER, verified.planTier.name)
      .putString(KEY_CYCLE, verified.billingCycle.name)
      .putInt(KEY_CREDITS_REMAINING, spec.monthlyCredits)
      .putInt(KEY_IMAGES_USED, 0)
      .putInt(KEY_VIDEOS_USED, 0)
      .putString(KEY_LAST_TX_ID, verified.transactionId)
      .apply()
    return loadEntitlement()
  }

  fun resetToFreePlan(): AccountEntitlementState {
    val freeSpec = PremiumCatalog.planFor(SubscriptionTier.FREE)
    prefs.edit()
      .putBoolean(KEY_VERIFIED, false)
      .putString(KEY_TIER, SubscriptionTier.FREE.name)
      .putString(KEY_CYCLE, BillingCycle.MONTHLY.name)
      .putInt(KEY_CREDITS_REMAINING, freeSpec.monthlyCredits)
      .putInt(KEY_IMAGES_USED, 0)
      .putInt(KEY_VIDEOS_USED, 0)
      .remove(KEY_LAST_TX_ID)
      .apply()
    return loadEntitlement()
  }

  fun loadPaymentHistory(): List<PaymentHistoryRecord> {
    val raw = prefs.getString(KEY_PAYMENT_HISTORY, "").orEmpty()
    if (raw.isBlank()) return emptyList()
    return raw.lines().mapNotNull { line ->
      val parts = line.split("||")
      if (parts.size < 7) return@mapNotNull null
      val status = runCatching { PaymentRecordStatus.valueOf(parts[5]) }
        .getOrDefault(PaymentRecordStatus.FAILED)
      PaymentHistoryRecord(
        id = parts[0],
        planTitle = parts[1],
        billingCycleLabel = parts[2],
        amountDisplay = parts[3],
        timestampEpochMs = parts[4].toLongOrNull() ?: 0L,
        status = status,
        referenceNote = parts[6],
      )
    }
  }

  fun appendPaymentRecord(record: PaymentHistoryRecord): List<PaymentHistoryRecord> {
    val existing = loadPaymentHistory()
    val updated = (listOf(record) + existing).take(20)
    val serialized = updated.joinToString("\n") { r ->
      listOf(
        r.id.replace("||", " "),
        r.planTitle.replace("||", " "),
        r.billingCycleLabel.replace("||", " "),
        r.amountDisplay.replace("||", " "),
        r.timestampEpochMs.toString(),
        r.status.name,
        r.referenceNote.replace("||", " "),
      ).joinToString("||")
    }
    prefs.edit().putString(KEY_PAYMENT_HISTORY, serialized).apply()
    return updated
  }

  companion object {
    private const val KEY_VERIFIED = "premium_verified_v1"
    private const val KEY_TIER = "premium_tier_v1"
    private const val KEY_CYCLE = "premium_cycle_v1"
    private const val KEY_CREDITS_REMAINING = "premium_credits_remaining_v1"
    private const val KEY_IMAGES_USED = "premium_images_used_v1"
    private const val KEY_VIDEOS_USED = "premium_videos_used_v1"
    private const val KEY_LAST_TX_ID = "premium_last_tx_id_v1"
    private const val KEY_PAYMENT_HISTORY = "premium_payment_history_v1"
  }
}
