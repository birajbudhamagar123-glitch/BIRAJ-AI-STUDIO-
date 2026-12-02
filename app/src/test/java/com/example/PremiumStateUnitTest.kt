package com.example

import com.example.data.BillingVerificationResult
import com.example.data.EsewaConfigParser
import com.example.data.EsewaVerificationResult
import com.example.data.PlaceholderPlayBillingGateway
import com.example.model.AccountEntitlementState
import com.example.model.BillingCycle
import com.example.model.EsewaEnvironment
import com.example.model.EsewaSignedCheckoutSession
import com.example.model.PaymentFlowScreenState
import com.example.model.PaymentRecordStatus
import com.example.model.PremiumCatalog
import com.example.model.SubscriptionTier
import com.example.ui.premium.EsewaVerificationEvaluator
import com.example.ui.premium.PremiumOperationState
import com.example.ui.premium.PremiumVerificationEvaluator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PremiumStateUnitTest {
  @Test
  fun `catalog defines Free Pro and Premium plans and comparison rows`() {
    assertEquals(3, PremiumCatalog.plans.size)
    assertEquals(
      listOf(SubscriptionTier.FREE, SubscriptionTier.PRO, SubscriptionTier.PREMIUM),
      PremiumCatalog.plans.map { it.tier },
    )
    assertTrue(PremiumCatalog.comparisonRows.size >= 5)
  }

  @Test
  fun `placeholder gateway hides prices when unconfigured and refuses to fake purchase success`() = runBlocking {
    val gateway = PlaceholderPlayBillingGateway()
    assertFalse(gateway.isStoreConfigured())
    assertEquals("Free", gateway.getConfiguredPrice(SubscriptionTier.FREE, BillingCycle.MONTHLY))
    assertNull(gateway.getConfiguredPrice(SubscriptionTier.PRO, BillingCycle.MONTHLY))
    assertNull(gateway.getConfiguredPrice(SubscriptionTier.PREMIUM, BillingCycle.YEARLY))

    val purchaseResult = gateway.verifyAndPurchase(SubscriptionTier.PRO, BillingCycle.MONTHLY)
    assertTrue(purchaseResult is BillingVerificationResult.BillingNotConfigured)

    val restoreResult = gateway.restoreVerifiedSubscription()
    assertTrue(restoreResult is BillingVerificationResult.BillingNotConfigured)
  }

  @Test
  fun `unconfigured or failed verification never unlocks paid plan`() {
    val initial = AccountEntitlementState()
    val unconfiguredOutcome = PremiumVerificationEvaluator.evaluatePurchaseResult(
      currentEntitlement = initial,
      requestedTier = SubscriptionTier.PREMIUM,
      requestedCycle = BillingCycle.YEARLY,
      result = BillingVerificationResult.BillingNotConfigured,
      unconfiguredErrorMessage = "Store not configured",
    )
    assertFalse(unconfiguredOutcome.unlocked)
    assertEquals(SubscriptionTier.FREE, unconfiguredOutcome.updatedEntitlement.activeTier)
    assertFalse(unconfiguredOutcome.updatedEntitlement.isVerifiedSubscription)
    assertTrue(unconfiguredOutcome.operationState is PremiumOperationState.Error)

    val failedOutcome = PremiumVerificationEvaluator.evaluatePurchaseResult(
      currentEntitlement = initial,
      requestedTier = SubscriptionTier.PRO,
      requestedCycle = BillingCycle.MONTHLY,
      result = BillingVerificationResult.Failed("Card declined"),
      unconfiguredErrorMessage = "Store not configured",
    )
    assertFalse(failedOutcome.unlocked)
    assertEquals(SubscriptionTier.FREE, failedOutcome.updatedEntitlement.activeTier)
    assertEquals(PaymentRecordStatus.FAILED, failedOutcome.recordedPayment?.status)
  }

  @Test
  fun `verified payment unlocks plan credits limits 100 tools and records payment history`() {
    val initial = AccountEntitlementState()
    val verified = BillingVerificationResult.Verified(
      transactionId = "GPA.1234-5678",
      receiptToken = "tok_verified_abc123",
      planTier = SubscriptionTier.PREMIUM,
      billingCycle = BillingCycle.YEARLY,
      chargedAmountDisplay = "NPR 9999",
      verifiedAtEpochMs = 1_732_800_000_000L,
    )

    val outcome = PremiumVerificationEvaluator.evaluatePurchaseResult(
      currentEntitlement = initial,
      requestedTier = SubscriptionTier.PREMIUM,
      requestedCycle = BillingCycle.YEARLY,
      result = verified,
      unconfiguredErrorMessage = "Store not configured",
    )

    assertTrue(outcome.unlocked)
    assertEquals(SubscriptionTier.PREMIUM, outcome.updatedEntitlement.activeTier)
    assertEquals(BillingCycle.YEARLY, outcome.updatedEntitlement.billingCycle)
    assertEquals(2500, outcome.updatedEntitlement.creditsRemaining)
    assertEquals(100, outcome.updatedEntitlement.toolsUnlockedCount)
    assertTrue(outcome.updatedEntitlement.isVerifiedSubscription)
    assertEquals(PaymentRecordStatus.VERIFIED, outcome.recordedPayment?.status)
    assertEquals("NPR 9999", outcome.recordedPayment?.amountDisplay)
    assertTrue(outcome.operationState is PremiumOperationState.Success)
  }

  @Test
  fun `esewa config defaults to Sandbox and refuses unconfigured backend or invented prices`() {
    val unconfigured = EsewaConfigParser.parse(
      environmentRaw = "SANDBOX",
      backendBaseUrlRaw = "UNCONFIGURED",
      proMonthlyNprRaw = "UNCONFIGURED",
      proYearlyNprRaw = "",
      premiumMonthlyNprRaw = "-10",
      premiumYearlyNprRaw = "abc",
    )
    assertEquals(EsewaEnvironment.SANDBOX, unconfigured.environment)
    assertEquals("https://rc-epay.esewa.com.np/api/epay/main/v2/form", unconfigured.environment.formEndpointUrl)
    assertEquals("https://rc-epay.esewa.com.np/api/epay/transaction/status/", unconfigured.environment.statusCheckBaseUrl)
    assertFalse(unconfigured.isBackendConfigured)
    assertEquals("Free", unconfigured.formattedPrice(SubscriptionTier.FREE, BillingCycle.MONTHLY))
    assertNull(unconfigured.formattedPrice(SubscriptionTier.PRO, BillingCycle.MONTHLY))
    assertNull(unconfigured.formattedPrice(SubscriptionTier.PREMIUM, BillingCycle.YEARLY))

    val configured = EsewaConfigParser.parse(
      environmentRaw = "SANDBOX",
      backendBaseUrlRaw = "https://payments.birajaistudio.example.com/",
      proMonthlyNprRaw = "499",
      proYearlyNprRaw = "4999",
      premiumMonthlyNprRaw = "1299",
      premiumYearlyNprRaw = "11999",
    )
    assertTrue(configured.isBackendConfigured)
    assertEquals("https://payments.birajaistudio.example.com", configured.backendBaseUrl)
    assertEquals("NPR 499", configured.formattedPrice(SubscriptionTier.PRO, BillingCycle.MONTHLY))
    assertEquals("NPR 11999", configured.formattedPrice(SubscriptionTier.PREMIUM, BillingCycle.YEARLY))
  }

  @Test
  fun `esewa evaluator renders Pending Failed and Verified states without unlocking prematurely`() {
    val initial = AccountEntitlementState()

    val pendingOutcome = EsewaVerificationEvaluator.evaluateVerificationResult(
      currentEntitlement = initial,
      requestedTier = SubscriptionTier.PRO,
      requestedCycle = BillingCycle.MONTHLY,
      amountDisplay = "NPR 499",
      result = EsewaVerificationResult.Pending("uuid-1", "Awaiting confirmation"),
      unconfiguredErrorMessage = "Backend not configured",
    )
    assertFalse(pendingOutcome.unlocked)
    assertEquals(SubscriptionTier.FREE, pendingOutcome.updatedEntitlement.activeTier)
    assertTrue(pendingOutcome.flowState is PaymentFlowScreenState.Pending)
    assertEquals(PaymentRecordStatus.PENDING, pendingOutcome.recordedPayment?.status)

    val failedOutcome = EsewaVerificationEvaluator.evaluateVerificationResult(
      currentEntitlement = initial,
      requestedTier = SubscriptionTier.PREMIUM,
      requestedCycle = BillingCycle.YEARLY,
      amountDisplay = "NPR 11999",
      result = EsewaVerificationResult.Failed("Signature mismatch"),
      unconfiguredErrorMessage = "Backend not configured",
    )
    assertFalse(failedOutcome.unlocked)
    assertEquals(SubscriptionTier.FREE, failedOutcome.updatedEntitlement.activeTier)
    assertTrue(failedOutcome.flowState is PaymentFlowScreenState.Failed)
    assertEquals(PaymentRecordStatus.FAILED, failedOutcome.recordedPayment?.status)

    val verifiedOutcome = EsewaVerificationEvaluator.evaluateVerificationResult(
      currentEntitlement = initial,
      requestedTier = SubscriptionTier.PRO,
      requestedCycle = BillingCycle.MONTHLY,
      amountDisplay = "NPR 499",
      result = EsewaVerificationResult.Verified(
        transactionId = "tx-esewa-99",
        refId = "0007ABC",
        planTier = SubscriptionTier.PRO,
        billingCycle = BillingCycle.MONTHLY,
        chargedAmountDisplay = "NPR 499",
        verifiedAtEpochMs = 1_732_900_000_000L,
      ),
      unconfiguredErrorMessage = "Backend not configured",
    )
    assertTrue(verifiedOutcome.unlocked)
    assertEquals(SubscriptionTier.PRO, verifiedOutcome.updatedEntitlement.activeTier)
    assertEquals(500, verifiedOutcome.updatedEntitlement.creditsRemaining)
    assertEquals(100, verifiedOutcome.updatedEntitlement.toolsUnlockedCount)
    assertTrue(verifiedOutcome.flowState is PaymentFlowScreenState.Success)
    assertEquals(PaymentRecordStatus.VERIFIED, verifiedOutcome.recordedPayment?.status)
  }

  @Test
  fun `esewa signed session exposes official ePay v2 form fields`() {
    val session = EsewaSignedCheckoutSession(
      formUrl = EsewaEnvironment.SANDBOX.formEndpointUrl,
      amount = "499",
      taxAmount = "0",
      totalAmount = "499",
      transactionUuid = "biraj-2026-001",
      productCode = "EPAYTEST",
      productServiceCharge = "0",
      productDeliveryCharge = "0",
      successUrl = "https://backend.example.com/esewa/success",
      failureUrl = "https://backend.example.com/esewa/failure",
      signedFieldNames = "total_amount,transaction_uuid,product_code",
      signature = "base64hmac==",
      environment = EsewaEnvironment.SANDBOX,
    )
    val fields = session.toOrderedFormFields()
    assertEquals(11, fields.size)
    assertEquals("499", fields["total_amount"])
    assertEquals("biraj-2026-001", fields["transaction_uuid"])
    assertEquals("total_amount,transaction_uuid,product_code", fields["signed_field_names"])
  }
}
