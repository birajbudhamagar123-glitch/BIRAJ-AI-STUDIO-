package com.example.model

enum class TokenTier(val displayName: String) {
  FREE("FREE"),
  BASIC("BASIC"),
  PRO("PRO"),
  PRO_MAX("PRO MAX"),
  PREMIUM("PREMIUM"),
  PREMIUM_MAX("PREMIUM MAX"),
  LIFETIME("LIFETIME"),
}

data class TokenPackageSpec(
  val tier: TokenTier,
  val planName: String,
  val tokenBalanceLabel: String,
  val tokenAmount: Long,
  val isUnlimited: Boolean = false,
  val priceNpr: Long,
  val priceDisplay: String,
  val badge: String? = null,
  val description: String,
) {
  val isFreeTier: Boolean get() = tier == TokenTier.FREE
}

enum class PaymentVerificationStatus(val label: String) {
  PENDING("Pending"),
  VERIFIED("Verified"),
  REJECTED("Rejected"),
}

enum class PaymentMethodChoice(
  val id: String,
  val displayName: String,
  val subtitle: String,
) {
  ESEWA_MERCHANT(
    id = "esewa_merchant",
    displayName = "eSewa Merchant API",
    subtitle = "Official ePay v2 verification when backend is configured",
  ),
  ESEWA_MANUAL_REF(
    id = "esewa_manual",
    displayName = "eSewa Reference Submission",
    subtitle = "Submit your eSewa Transaction ID for verification",
  ),
  BANK_TRANSFER(
    id = "bank_transfer",
    displayName = "Bank / QR Transfer Reference",
    subtitle = "Submit bank or mobile banking voucher reference",
  ),
}

enum class TokenTransactionType(val label: String) {
  STARTER_GRANT("Starter Grant"),
  PURCHASE_CREDIT("Token Purchase Credit"),
  TOOL_USAGE_DEBIT("AI Tool Usage"),
  ADMIN_ADJUSTMENT("Admin Balance Adjustment"),
}

data class TokenBalanceState(
  val userId: String = DEFAULT_LOCAL_USER_ID,
  val availableTokens: Long = TokenCatalog.FREE_STARTER_TOKENS,
  val hasUnlimitedLifetime: Boolean = false,
  val totalPurchasedTokens: Long = 0L,
  val totalUsedTokens: Long = 0L,
  val updatedAtEpochMs: Long = 0L,
)

data class TokenPurchaseRecord(
  val purchaseId: String,
  val userId: String,
  val tier: TokenTier,
  val packageName: String,
  val tokenLabel: String,
  val tokensCredited: Long,
  val isUnlimitedPackage: Boolean,
  val priceNpr: Long,
  val paymentMethod: String,
  val transactionReference: String,
  val status: PaymentVerificationStatus,
  val note: String,
  val createdAtEpochMs: Long,
  val verifiedAtEpochMs: Long? = null,
)

data class TokenUsageTransaction(
  val transactionId: String,
  val userId: String,
  val type: TokenTransactionType,
  val title: String,
  val tokenDelta: Long,
  val balanceAfter: Long,
  val relatedToolNumber: Int? = null,
  val isUnlimitedMode: Boolean = false,
  val note: String = "",
  val createdAtEpochMs: Long,
)

data class TokenPackageOverride(
  val tier: TokenTier,
  val customTokenAmount: Long,
  val customTokenLabel: String,
  val customPriceNpr: Long,
  val customPriceDisplay: String,
  val updatedAtEpochMs: Long,
)

const val DEFAULT_LOCAL_USER_ID = "local_biraj_creator"

object TokenCatalog {
  const val FREE_STARTER_TOKENS = 10_000L
  const val LIFETIME_QUOTA_DISCLAIMER =
    "Lifetime token usage remains subject to actual AI provider quotas, infrastructure and service limits."

  val defaultPackages: List<TokenPackageSpec> = listOf(
    TokenPackageSpec(
      tier = TokenTier.FREE,
      planName = "FREE",
      tokenBalanceLabel = "10K Tokens",
      tokenAmount = 10_000L,
      isUnlimited = false,
      priceNpr = 0L,
      priceDisplay = "FREE",
      badge = "Starter",
      description = "Included starter token allocation for trying AI workflows.",
    ),
    TokenPackageSpec(
      tier = TokenTier.BASIC,
      planName = "BASIC",
      tokenBalanceLabel = "50K Tokens",
      tokenAmount = 50_000L,
      isUnlimited = false,
      priceNpr = 999L,
      priceDisplay = "NPR 999",
      description = "Compact token boost for everyday image and text generations.",
    ),
    TokenPackageSpec(
      tier = TokenTier.PRO,
      planName = "PRO",
      tokenBalanceLabel = "100K Tokens",
      tokenAmount = 100_000L,
      isUnlimited = false,
      priceNpr = 2_499L,
      priceDisplay = "NPR 2,499",
      badge = "Popular",
      description = "Balanced studio token pack for regular multi-tool workflows.",
    ),
    TokenPackageSpec(
      tier = TokenTier.PRO_MAX,
      planName = "PRO MAX",
      tokenBalanceLabel = "500K Tokens",
      tokenAmount = 500_000L,
      isUnlimited = false,
      priceNpr = 5_999L,
      priceDisplay = "NPR 5,999",
      description = "High-volume token reserve for heavy creative production.",
    ),
    TokenPackageSpec(
      tier = TokenTier.PREMIUM,
      planName = "PREMIUM",
      tokenBalanceLabel = "10M Tokens",
      tokenAmount = 10_000_000L,
      isUnlimited = false,
      priceNpr = 19_999L,
      priceDisplay = "NPR 19,999",
      badge = "Best Value",
      description = "Studio-grade 10M token pack for high-throughput teams.",
    ),
    TokenPackageSpec(
      tier = TokenTier.PREMIUM_MAX,
      planName = "PREMIUM MAX",
      tokenBalanceLabel = "500M Tokens",
      tokenAmount = 500_000_000L,
      isUnlimited = false,
      priceNpr = 99_999L,
      priceDisplay = "NPR 99,999",
      description = "Enterprise-scale 500M token capacity across all AI engines.",
    ),
    TokenPackageSpec(
      tier = TokenTier.LIFETIME,
      planName = "LIFETIME",
      tokenBalanceLabel = "Unlimited*",
      tokenAmount = 0L,
      isUnlimited = true,
      priceNpr = 1_000_000L,
      priceDisplay = "NPR 10,00,000",
      badge = "Unlimited*",
      description = "Unlimited* token allowance with zero token expiry.",
    ),
  )

  fun applyOverrides(overrides: List<TokenPackageOverride>): List<TokenPackageSpec> {
    val map = overrides.associateBy { it.tier }
    return defaultPackages.map { base ->
      val override = map[base.tier] ?: return@map base
      base.copy(
        tokenAmount = if (base.isUnlimited) 0L else override.customTokenAmount.coerceAtLeast(0L),
        tokenBalanceLabel = if (base.isUnlimited) "Unlimited*" else override.customTokenLabel,
        priceNpr = override.customPriceNpr.coerceAtLeast(0L),
        priceDisplay = override.customPriceDisplay,
      )
    }
  }

  fun formatTokenCount(count: Long, isUnlimited: Boolean = false): String {
    if (isUnlimited) return "Unlimited*"
    return when {
      count >= 1_000_000_000L -> String.format("%.2fB", count / 1_000_000_000.0).removeSuffix(".00")
      count >= 1_000_000L -> {
        val m = count / 1_000_000.0
        if (count % 1_000_000L == 0L) "${count / 1_000_000L}M" else String.format("%.2fM", m)
      }
      count >= 1_000L && count % 1_000L == 0L -> "${count / 1_000L}K"
      else -> java.text.NumberFormat.getIntegerInstance().format(count)
    }
  }
}
