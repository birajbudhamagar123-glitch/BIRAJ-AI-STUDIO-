package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
  @PrimaryKey val userId: String,
  val displayName: String,
  val handle: String,
  val emailHint: String,
  val isSignedIn: Boolean,
  val updatedAtEpochMs: Long,
)

@Entity(tableName = "token_balances")
data class TokenBalanceEntity(
  @PrimaryKey val userId: String,
  val availableTokens: Long,
  val hasUnlimitedLifetime: Boolean,
  val totalPurchasedTokens: Long,
  val totalUsedTokens: Long,
  val updatedAtEpochMs: Long,
)

@Entity(tableName = "token_transactions")
data class TokenUsageTransactionEntity(
  @PrimaryKey val transactionId: String,
  val userId: String,
  val typeName: String,
  val title: String,
  val tokenDelta: Long,
  val balanceAfter: Long,
  val relatedToolNumber: Int?,
  val isUnlimitedMode: Boolean,
  val note: String,
  val createdAtEpochMs: Long,
)

@Entity(tableName = "token_purchases")
data class TokenPurchaseEntity(
  @PrimaryKey val purchaseId: String,
  val userId: String,
  val tierName: String,
  val packageName: String,
  val tokenLabel: String,
  val tokensCredited: Long,
  val isUnlimitedPackage: Boolean,
  val priceNpr: Long,
  val paymentMethod: String,
  val transactionReference: String,
  val statusName: String,
  val note: String,
  val createdAtEpochMs: Long,
  val verifiedAtEpochMs: Long?,
)

@Entity(tableName = "tool_access_purchases")
data class ToolAccessPurchaseEntity(
  @PrimaryKey val purchaseId: String,
  val userId: String,
  val planId: String,
  val tierName: String,
  val durationLabel: String,
  val additionalTools: Int,
  val grantsLifetimeAll100: Boolean,
  val priceNpr: Long,
  val paymentMethod: String,
  val transactionReference: String,
  val statusName: String,
  val note: String,
  val createdAtEpochMs: Long,
  val verifiedAtEpochMs: Long?,
)

@Entity(tableName = "tool_entitlements")
data class ToolAccessPlanEntity(
  @PrimaryKey val entitlementId: String,
  val userId: String,
  val purchaseId: String,
  val planId: String,
  val tierName: String,
  val durationLabel: String,
  val additionalTools: Int,
  val grantsLifetimeAll100: Boolean,
  val purchasedAtEpochMs: Long,
  val expiresAtEpochMs: Long?,
  val revokedByAdmin: Boolean,
)

@Entity(tableName = "token_package_overrides")
data class TokenPackageOverrideEntity(
  @PrimaryKey val tierName: String,
  val customTokenAmount: Long,
  val customTokenLabel: String,
  val customPriceNpr: Long,
  val customPriceDisplay: String,
  val updatedAtEpochMs: Long,
)

@Entity(tableName = "tool_access_overrides")
data class ToolAccessOverrideEntity(
  @PrimaryKey val planId: String,
  val customDurationLabel: String,
  val customDurationCount: Int,
  val customDurationUnitName: String,
  val customPriceNpr: Long,
  val customAdditionalTools: Int,
  val updatedAtEpochMs: Long,
)
