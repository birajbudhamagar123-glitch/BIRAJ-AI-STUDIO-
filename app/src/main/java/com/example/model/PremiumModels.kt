package com.example.model

enum class SubscriptionTier(val displayName: String, val badgeLabel: String) {
  FREE("Free Plan", "STARTER"),
  PRO("Pro Plan", "POPULAR"),
  PREMIUM("Premium Plan", "ULTIMATE"),
}

enum class BillingCycle(val displayName: String, val subtitle: String) {
  MONTHLY("Monthly", "Billed every month · Cancel anytime"),
  YEARLY("Yearly", "Annual billing cycle · Priority perks"),
}

enum class PaymentRecordStatus {
  VERIFIED,
  PENDING,
  FAILED,
  CANCELED,
}

enum class PaymentMethodOption(val displayName: String) {
  ESEWA("eSewa"),
}

enum class EsewaEnvironment(
  val label: String,
  val formEndpointUrl: String,
  val statusCheckBaseUrl: String,
) {
  SANDBOX(
    label = "Sandbox Testing",
    formEndpointUrl = "https://rc-epay.esewa.com.np/api/epay/main/v2/form",
    statusCheckBaseUrl = "https://rc-epay.esewa.com.np/api/epay/transaction/status/",
  ),
  PRODUCTION(
    label = "Production",
    formEndpointUrl = "https://epay.esewa.com.np/api/epay/main/v2/form",
    statusCheckBaseUrl = "https://epay.esewa.com.np/api/epay/transaction/status/",
  ),
}

data class EsewaConfigState(
  val environment: EsewaEnvironment = EsewaEnvironment.SANDBOX,
  val backendBaseUrl: String? = null,
  val configuredNprPrices: Map<Pair<SubscriptionTier, BillingCycle>, Int?> = emptyMap(),
) {
  val isBackendConfigured: Boolean
    get() = !backendBaseUrl.isNullOrBlank()

  fun formattedPrice(tier: SubscriptionTier, cycle: BillingCycle): String? {
    if (tier == SubscriptionTier.FREE) return "Free"
    val npr = configuredNprPrices[tier to cycle] ?: return null
    return "NPR $npr"
  }

  fun rawNprAmount(tier: SubscriptionTier, cycle: BillingCycle): Int? =
    configuredNprPrices[tier to cycle]
}

data class EsewaSignedCheckoutSession(
  val formUrl: String,
  val amount: String,
  val taxAmount: String,
  val totalAmount: String,
  val transactionUuid: String,
  val productCode: String,
  val productServiceCharge: String,
  val productDeliveryCharge: String,
  val successUrl: String,
  val failureUrl: String,
  val signedFieldNames: String,
  val signature: String,
  val environment: EsewaEnvironment,
) {
  fun toOrderedFormFields(): Map<String, String> = linkedMapOf(
    "amount" to amount,
    "tax_amount" to taxAmount,
    "total_amount" to totalAmount,
    "transaction_uuid" to transactionUuid,
    "product_code" to productCode,
    "product_service_charge" to productServiceCharge,
    "product_delivery_charge" to productDeliveryCharge,
    "success_url" to successUrl,
    "failure_url" to failureUrl,
    "signed_field_names" to signedFieldNames,
    "signature" to signature,
  )
}

sealed interface PaymentFlowScreenState {
  data object CheckoutSummary : PaymentFlowScreenState

  data class Initiating(val message: String) : PaymentFlowScreenState

  data class WebCheckout(val session: EsewaSignedCheckoutSession) : PaymentFlowScreenState

  data class Verifying(
    val transactionUuid: String,
    val message: String,
  ) : PaymentFlowScreenState

  data class Pending(
    val transactionUuid: String,
    val planTitle: String,
    val billingCycleLabel: String,
    val amountDisplay: String,
    val message: String,
  ) : PaymentFlowScreenState

  data class Success(
    val transactionId: String,
    val planTitle: String,
    val billingCycleLabel: String,
    val amountDisplay: String,
    val creditsGranted: Int,
  ) : PaymentFlowScreenState

  data class Failed(
    val reason: String,
    val planTitle: String,
    val amountDisplay: String,
    val transactionUuid: String? = null,
  ) : PaymentFlowScreenState
}

data class SubscriptionPlanSpec(
  val tier: SubscriptionTier,
  val title: String,
  val tagline: String,
  val monthlyCredits: Int,
  val imageLimitLabel: String,
  val monthlyImageLimit: Int,
  val videoLimitLabel: String,
  val monthlyVideoLimit: Int,
  val premiumToolsAccessLabel: String,
  val toolsUnlockedCount: Int,
  val features: List<String>,
  val isRecommended: Boolean = false,
)

data class PlanComparisonRow(
  val feature: String,
  val freeValue: String,
  val proValue: String,
  val premiumValue: String,
)

data class PaymentHistoryRecord(
  val id: String,
  val planTitle: String,
  val billingCycleLabel: String,
  val amountDisplay: String,
  val timestampEpochMs: Long,
  val status: PaymentRecordStatus,
  val referenceNote: String,
)

data class AccountEntitlementState(
  val activeTier: SubscriptionTier = SubscriptionTier.FREE,
  val billingCycle: BillingCycle = BillingCycle.MONTHLY,
  val creditsRemaining: Int = 25,
  val creditsTotal: Int = 25,
  val imagesUsed: Int = 0,
  val imagesLimit: Int = 10,
  val videosUsed: Int = 0,
  val videosLimit: Int = 2,
  val toolsUnlockedCount: Int = 30,
  val totalToolsCount: Int = 100,
  val isVerifiedSubscription: Boolean = false,
  val lastTransactionId: String? = null,
)

object PremiumCatalog {
  val plans: List<SubscriptionPlanSpec> = listOf(
    SubscriptionPlanSpec(
      tier = SubscriptionTier.FREE,
      title = "Free Plan",
      tagline = "Essential creative toolkit to explore Biraj AI Studio",
      monthlyCredits = 25,
      imageLimitLabel = "10 / month",
      monthlyImageLimit = 10,
      videoLimitLabel = "2 / month",
      monthlyVideoLimit = 2,
      premiumToolsAccessLabel = "30 Standard Tools",
      toolsUnlockedCount = 30,
      features = listOf(
        "25 monthly AI credits",
        "Up to 10 image generations",
        "Up to 2 video previews",
        "Access to 30 core creative tools",
        "Local library & standard exports",
      ),
    ),
    SubscriptionPlanSpec(
      tier = SubscriptionTier.PRO,
      title = "Pro Plan",
      tagline = "High-capacity creation for daily designers and editors",
      monthlyCredits = 500,
      imageLimitLabel = "250 / month",
      monthlyImageLimit = 250,
      videoLimitLabel = "40 / month",
      monthlyVideoLimit = 40,
      premiumToolsAccessLabel = "All 100 Pro & Studio Tools",
      toolsUnlockedCount = 100,
      features = listOf(
        "500 monthly AI credits",
        "Up to 250 HD image generations",
        "Up to 40 cinematic video renders",
        "Full access to all 100 AI tools",
        "Priority PDF, code & audio exports",
      ),
      isRecommended = true,
    ),
    SubscriptionPlanSpec(
      tier = SubscriptionTier.PREMIUM,
      title = "Premium Plan",
      tagline = "Unlimited studio power, 4K pipelines & VIP priority",
      monthlyCredits = 2500,
      imageLimitLabel = "Unlimited*",
      monthlyImageLimit = 9999,
      videoLimitLabel = "200 / month",
      monthlyVideoLimit = 200,
      premiumToolsAccessLabel = "All 100 Tools + Early Access",
      toolsUnlockedCount = 100,
      features = listOf(
        "2,500 monthly AI credits",
        "Unlimited* image generations",
        "Up to 200 4K video & motion renders",
        "All 100 tools + priority queue",
        "Commercial license & VIP support",
      ),
    ),
  )

  val comparisonRows: List<PlanComparisonRow> = listOf(
    PlanComparisonRow("AI Credits Balance", "25 / mo", "500 / mo", "2,500 / mo"),
    PlanComparisonRow("Image Gen Limits", "10 / mo", "250 / mo", "Unlimited*"),
    PlanComparisonRow("Video Gen Limits", "2 / mo", "40 / mo", "200 / mo"),
    PlanComparisonRow("Premium Tools Access", "30 / 100", "100 / 100", "100 / 100 + VIP"),
    PlanComparisonRow("Export Resolution", "Standard HD", "Ultra HD", "4K Master"),
    PlanComparisonRow("Priority Processing", "Standard", "Fast Lane", "Instant VIP"),
  )

  fun planFor(tier: SubscriptionTier): SubscriptionPlanSpec =
    plans.first { it.tier == tier }
}
