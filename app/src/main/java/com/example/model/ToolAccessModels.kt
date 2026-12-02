package com.example.model

import java.text.NumberFormat
import java.util.Locale

enum class ToolAccessCategoryTier(val title: String, val subtitle: String) {
  FREE("FREE", "Permanent base toolset for every user"),
  BASIC("BASIC", "Daily short-term additional tool passes"),
  PRO("PRO", "Weekly multi-tool studio access"),
  PREMIUM("PREMIUM", "Monthly expanded AI suite plans"),
  ULTRA_PREMIUM("ULTRA PREMIUM", "Multi-year full power creator plans"),
  LIFETIME("LIFETIME", "All 100 Tools unlocked forever"),
}

enum class ToolAccessDurationUnit {
  LIFETIME,
  DAYS,
  WEEKS,
  MONTHS,
  YEARS,
}

data class ToolAccessPlanSpec(
  val id: String,
  val tier: ToolAccessCategoryTier,
  val durationLabel: String,
  val durationCount: Int,
  val durationUnit: ToolAccessDurationUnit,
  val priceNpr: Long,
  val additionalTools: Int,
  val isLifetimeAllTools: Boolean = false,
) {
  val isFreePlan: Boolean get() = tier == ToolAccessCategoryTier.FREE

  val formattedPrice: String
    get() = if (priceNpr <= 0L) "FREE" else "NPR ${NumberFormat.getIntegerInstance(Locale.US).format(priceNpr)}"

  val accessSummary: String
    get() = when {
      tier == ToolAccessCategoryTier.FREE -> "5 Tools"
      isLifetimeAllTools -> "All 100 Tools"
      else -> "+$additionalTools Tools"
    }

  fun computeExpiryEpochMs(purchaseEpochMs: Long): Long? {
    val dayMs = 86_400_000L
    return when (durationUnit) {
      ToolAccessDurationUnit.LIFETIME -> null
      ToolAccessDurationUnit.DAYS -> purchaseEpochMs + durationCount * dayMs
      ToolAccessDurationUnit.WEEKS -> purchaseEpochMs + durationCount * 7L * dayMs
      ToolAccessDurationUnit.MONTHS -> purchaseEpochMs + durationCount * 30L * dayMs
      ToolAccessDurationUnit.YEARS -> purchaseEpochMs + durationCount * 365L * dayMs
    }
  }
}

data class ToolAccessOverride(
  val planId: String,
  val customDurationLabel: String,
  val customDurationCount: Int,
  val customDurationUnit: ToolAccessDurationUnit,
  val customPriceNpr: Long,
  val customAdditionalTools: Int,
  val updatedAtEpochMs: Long,
)

data class ToolAccessPurchaseRecord(
  val purchaseId: String,
  val userId: String,
  val planId: String,
  val tier: ToolAccessCategoryTier,
  val durationLabel: String,
  val additionalTools: Int,
  val grantsLifetimeAll100: Boolean,
  val priceNpr: Long,
  val paymentMethod: String,
  val transactionReference: String,
  val status: PaymentVerificationStatus,
  val note: String,
  val createdAtEpochMs: Long,
  val verifiedAtEpochMs: Long? = null,
)

data class ActiveToolPlanEntitlement(
  val entitlementId: String,
  val userId: String,
  val purchaseId: String,
  val planId: String,
  val tier: ToolAccessCategoryTier,
  val durationLabel: String,
  val additionalTools: Int,
  val grantsLifetimeAll100: Boolean,
  val purchasedAtEpochMs: Long,
  val expiresAtEpochMs: Long?,
  val revokedByAdmin: Boolean = false,
) {
  fun isActiveAt(nowEpochMs: Long): Boolean {
    if (revokedByAdmin) return false
    val expiry = expiresAtEpochMs ?: return true
    return nowEpochMs < expiry
  }
}

data class ToolUnlockSummary(
  val permanentFreeTools: Set<Int> = ToolEntitlementEvaluator.PERMANENT_FREE_TOOL_NUMBERS,
  val unlockedToolNumbers: Set<Int> = ToolEntitlementEvaluator.PERMANENT_FREE_TOOL_NUMBERS,
  val totalTools: Int = 100,
  val activeAdditionalPaidTools: Int = 0,
  val hasLifetimeAllTools: Boolean = false,
  val activePlans: List<ActiveToolPlanEntitlement> = emptyList(),
  val expiredPlans: List<ActiveToolPlanEntitlement> = emptyList(),
) {
  val unlockedCount: Int get() = unlockedToolNumbers.size
  fun isToolUnlocked(toolNumber: Int): Boolean = toolNumber in unlockedToolNumbers
}

object ToolAccessCatalog {
  val freePlan: ToolAccessPlanSpec = ToolAccessPlanSpec(
    id = "free_lifetime",
    tier = ToolAccessCategoryTier.FREE,
    durationLabel = "Lifetime",
    durationCount = 0,
    durationUnit = ToolAccessDurationUnit.LIFETIME,
    priceNpr = 0L,
    additionalTools = 0,
  )

  val basicPlans: List<ToolAccessPlanSpec> = listOf(
    plan("basic_1d", ToolAccessCategoryTier.BASIC, "1D", 1, ToolAccessDurationUnit.DAYS, 25, 7),
    plan("basic_2d", ToolAccessCategoryTier.BASIC, "2D", 2, ToolAccessDurationUnit.DAYS, 40, 10),
    plan("basic_3d", ToolAccessCategoryTier.BASIC, "3D", 3, ToolAccessDurationUnit.DAYS, 55, 13),
    plan("basic_4d", ToolAccessCategoryTier.BASIC, "4D", 4, ToolAccessDurationUnit.DAYS, 70, 15),
    plan("basic_5d", ToolAccessCategoryTier.BASIC, "5D", 5, ToolAccessDurationUnit.DAYS, 85, 17),
    plan("basic_6d", ToolAccessCategoryTier.BASIC, "6D", 6, ToolAccessDurationUnit.DAYS, 100, 19),
    plan("basic_7d", ToolAccessCategoryTier.BASIC, "7D", 7, ToolAccessDurationUnit.DAYS, 120, 23),
  )

  val proPlans: List<ToolAccessPlanSpec> = listOf(
    plan("pro_1w", ToolAccessCategoryTier.PRO, "1W", 1, ToolAccessDurationUnit.WEEKS, 150, 25),
    plan("pro_2w", ToolAccessCategoryTier.PRO, "2W", 2, ToolAccessDurationUnit.WEEKS, 250, 27),
    plan("pro_3w", ToolAccessCategoryTier.PRO, "3W", 3, ToolAccessDurationUnit.WEEKS, 350, 29),
    plan("pro_4w", ToolAccessCategoryTier.PRO, "4W", 4, ToolAccessDurationUnit.WEEKS, 450, 32),
    plan("pro_5w", ToolAccessCategoryTier.PRO, "5W", 5, ToolAccessDurationUnit.WEEKS, 550, 35),
    plan("pro_6w", ToolAccessCategoryTier.PRO, "6W", 6, ToolAccessDurationUnit.WEEKS, 650, 38),
    plan("pro_7w", ToolAccessCategoryTier.PRO, "7W", 7, ToolAccessDurationUnit.WEEKS, 750, 41),
  )

  val premiumPlans: List<ToolAccessPlanSpec> = listOf(
    plan("prem_1m", ToolAccessCategoryTier.PREMIUM, "1M", 1, ToolAccessDurationUnit.MONTHS, 1_000, 43),
    plan("prem_2m", ToolAccessCategoryTier.PREMIUM, "2M", 2, ToolAccessDurationUnit.MONTHS, 1_800, 45),
    plan("prem_3m", ToolAccessCategoryTier.PREMIUM, "3M", 3, ToolAccessDurationUnit.MONTHS, 2_600, 48),
    plan("prem_4m", ToolAccessCategoryTier.PREMIUM, "4M", 4, ToolAccessDurationUnit.MONTHS, 3_400, 50),
    plan("prem_5m", ToolAccessCategoryTier.PREMIUM, "5M", 5, ToolAccessDurationUnit.MONTHS, 4_200, 52),
    plan("prem_6m", ToolAccessCategoryTier.PREMIUM, "6M", 6, ToolAccessDurationUnit.MONTHS, 5_000, 55),
    plan("prem_7m", ToolAccessCategoryTier.PREMIUM, "7M", 7, ToolAccessDurationUnit.MONTHS, 6_000, 57),
    plan("prem_8m", ToolAccessCategoryTier.PREMIUM, "8M", 8, ToolAccessDurationUnit.MONTHS, 7_000, 59),
    plan("prem_9m", ToolAccessCategoryTier.PREMIUM, "9M", 9, ToolAccessDurationUnit.MONTHS, 8_000, 62),
    plan("prem_10m", ToolAccessCategoryTier.PREMIUM, "10M", 10, ToolAccessDurationUnit.MONTHS, 9_000, 64),
    plan("prem_11m", ToolAccessCategoryTier.PREMIUM, "11M", 11, ToolAccessDurationUnit.MONTHS, 10_000, 67),
  )

  val ultraPremiumPlans: List<ToolAccessPlanSpec> = listOf(
    plan("ultra_1y", ToolAccessCategoryTier.ULTRA_PREMIUM, "1Y", 1, ToolAccessDurationUnit.YEARS, 12_000, 69),
    plan("ultra_2y", ToolAccessCategoryTier.ULTRA_PREMIUM, "2Y", 2, ToolAccessDurationUnit.YEARS, 20_000, 72),
    plan("ultra_3y", ToolAccessCategoryTier.ULTRA_PREMIUM, "3Y", 3, ToolAccessDurationUnit.YEARS, 30_000, 74),
    plan("ultra_4y", ToolAccessCategoryTier.ULTRA_PREMIUM, "4Y", 4, ToolAccessDurationUnit.YEARS, 40_000, 77),
    plan("ultra_5y", ToolAccessCategoryTier.ULTRA_PREMIUM, "5Y", 5, ToolAccessDurationUnit.YEARS, 50_000, 79),
    plan("ultra_6y", ToolAccessCategoryTier.ULTRA_PREMIUM, "6Y", 6, ToolAccessDurationUnit.YEARS, 60_000, 81),
    plan("ultra_7y", ToolAccessCategoryTier.ULTRA_PREMIUM, "7Y", 7, ToolAccessDurationUnit.YEARS, 70_000, 85),
    plan("ultra_8y", ToolAccessCategoryTier.ULTRA_PREMIUM, "8Y", 8, ToolAccessDurationUnit.YEARS, 80_000, 89),
    plan("ultra_9y", ToolAccessCategoryTier.ULTRA_PREMIUM, "9Y", 9, ToolAccessDurationUnit.YEARS, 90_000, 95),
    plan("ultra_10y", ToolAccessCategoryTier.ULTRA_PREMIUM, "10Y", 10, ToolAccessDurationUnit.YEARS, 100_000, 100),
  )

  val lifetimePlan: ToolAccessPlanSpec = ToolAccessPlanSpec(
    id = "tool_lifetime_all",
    tier = ToolAccessCategoryTier.LIFETIME,
    durationLabel = "Lifetime",
    durationCount = 0,
    durationUnit = ToolAccessDurationUnit.LIFETIME,
    priceNpr = 500_000L,
    additionalTools = 95,
    isLifetimeAllTools = true,
  )

  val allDefaultPlans: List<ToolAccessPlanSpec> =
    listOf(freePlan) + basicPlans + proPlans + premiumPlans + ultraPremiumPlans + listOf(lifetimePlan)

  fun applyOverrides(overrides: List<ToolAccessOverride>): List<ToolAccessPlanSpec> {
    val map = overrides.associateBy { it.planId }
    return allDefaultPlans.map { base ->
      val override = map[base.id] ?: return@map base
      base.copy(
        durationLabel = override.customDurationLabel.ifBlank { base.durationLabel },
        durationCount = override.customDurationCount.coerceAtLeast(0),
        durationUnit = override.customDurationUnit,
        priceNpr = override.customPriceNpr.coerceAtLeast(0L),
        additionalTools = override.customAdditionalTools.coerceIn(0, 100),
      )
    }
  }

  private fun plan(
    id: String,
    tier: ToolAccessCategoryTier,
    durationLabel: String,
    durationCount: Int,
    unit: ToolAccessDurationUnit,
    priceNpr: Long,
    additionalTools: Int,
  ) = ToolAccessPlanSpec(
    id = id,
    tier = tier,
    durationLabel = durationLabel,
    durationCount = durationCount,
    durationUnit = unit,
    priceNpr = priceNpr,
    additionalTools = additionalTools,
    isLifetimeAllTools = false,
  )
}

/**
 * Pure domain evaluator enforcing:
 * - Every user keeps 5 permanent FREE tools (#1..#5) that are never locked.
 * - Active verified paid plans add additional tools capped strictly at 100 total tools.
 * - Expired paid plans lock only the tools granted by those expired plans.
 * - Lifetime Access never expires.
 * - Token purchases and Tool Access purchases stay 100% isolated.
 */
object ToolEntitlementEvaluator {
  const val TOTAL_TOOLS_COUNT = 100
  const val PERMANENT_FREE_TOOLS_COUNT = 5
  val PERMANENT_FREE_TOOL_NUMBERS: Set<Int> = (1..PERMANENT_FREE_TOOLS_COUNT).toSet()

  fun evaluate(
    entitlements: List<ActiveToolPlanEntitlement>,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): ToolUnlockSummary {
    val active = entitlements.filter { it.isActiveAt(nowEpochMs) }
    val expired = entitlements.filterNot { it.isActiveAt(nowEpochMs) }
    val hasLifetime = active.any { it.grantsLifetimeAll100 }

    val activePaidAdditional = if (hasLifetime) {
      TOTAL_TOOLS_COUNT - PERMANENT_FREE_TOOLS_COUNT
    } else {
      active.sumOf { it.additionalTools.coerceAtLeast(0) }
    }

    val totalUnlocked = minOf(TOTAL_TOOLS_COUNT, PERMANENT_FREE_TOOLS_COUNT + activePaidAdditional)
    val unlockedSet = (1..totalUnlocked).toSet()

    return ToolUnlockSummary(
      permanentFreeTools = PERMANENT_FREE_TOOL_NUMBERS,
      unlockedToolNumbers = unlockedSet,
      totalTools = TOTAL_TOOLS_COUNT,
      activeAdditionalPaidTools = activePaidAdditional.coerceAtMost(TOTAL_TOOLS_COUNT - PERMANENT_FREE_TOOLS_COUNT),
      hasLifetimeAllTools = hasLifetime,
      activePlans = active.sortedByDescending { it.purchasedAtEpochMs },
      expiredPlans = expired.sortedByDescending { it.purchasedAtEpochMs },
    )
  }

  fun tokenCostForTool(tool: CreativeToolSpec): Long =
    when (tool.outputType) {
      ToolOutputType.VIDEO -> 450L
      ToolOutputType.AUDIO -> 180L
      ToolOutputType.IMAGE -> 120L
      ToolOutputType.CODE -> 95L
      ToolOutputType.TEXT -> 75L
    }
}
