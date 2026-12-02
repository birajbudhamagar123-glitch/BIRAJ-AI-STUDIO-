package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommerceDao {
  // User profile records
  @Query("SELECT * FROM user_accounts ORDER BY updatedAtEpochMs DESC")
  fun observeUserAccounts(): Flow<List<UserAccountEntity>>

  @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
  suspend fun getUserAccount(userId: String): UserAccountEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUserAccount(account: UserAccountEntity)

  // Token balance
  @Query("SELECT * FROM token_balances WHERE userId = :userId LIMIT 1")
  fun observeTokenBalance(userId: String): Flow<TokenBalanceEntity?>

  @Query("SELECT * FROM token_balances ORDER BY updatedAtEpochMs DESC")
  fun observeAllTokenBalances(): Flow<List<TokenBalanceEntity>>

  @Query("SELECT * FROM token_balances WHERE userId = :userId LIMIT 1")
  suspend fun getTokenBalance(userId: String): TokenBalanceEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTokenBalance(balance: TokenBalanceEntity)

  // Token usage & credit ledger
  @Query("SELECT * FROM token_transactions WHERE userId = :userId ORDER BY createdAtEpochMs DESC")
  fun observeTokenTransactions(userId: String): Flow<List<TokenUsageTransactionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTokenTransaction(tx: TokenUsageTransactionEntity)

  // Token purchases (strictly separate from tool access purchases)
  @Query("SELECT * FROM token_purchases WHERE userId = :userId ORDER BY createdAtEpochMs DESC")
  fun observeTokenPurchases(userId: String): Flow<List<TokenPurchaseEntity>>

  @Query("SELECT * FROM token_purchases ORDER BY createdAtEpochMs DESC")
  fun observeAllTokenPurchases(): Flow<List<TokenPurchaseEntity>>

  @Query("SELECT * FROM token_purchases WHERE purchaseId = :purchaseId LIMIT 1")
  suspend fun getTokenPurchaseById(purchaseId: String): TokenPurchaseEntity?

  @Query("SELECT COUNT(*) FROM token_purchases WHERE LOWER(TRIM(transactionReference)) = LOWER(TRIM(:reference))")
  suspend fun countTokenPurchasesByReference(reference: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTokenPurchase(record: TokenPurchaseEntity)

  // Tool access purchases (strictly separate from token purchases)
  @Query("SELECT * FROM tool_access_purchases WHERE userId = :userId ORDER BY createdAtEpochMs DESC")
  fun observeToolAccessPurchases(userId: String): Flow<List<ToolAccessPurchaseEntity>>

  @Query("SELECT * FROM tool_access_purchases ORDER BY createdAtEpochMs DESC")
  fun observeAllToolAccessPurchases(): Flow<List<ToolAccessPurchaseEntity>>

  @Query("SELECT * FROM tool_access_purchases WHERE purchaseId = :purchaseId LIMIT 1")
  suspend fun getToolAccessPurchaseById(purchaseId: String): ToolAccessPurchaseEntity?

  @Query("SELECT COUNT(*) FROM tool_access_purchases WHERE LOWER(TRIM(transactionReference)) = LOWER(TRIM(:reference))")
  suspend fun countToolPurchasesByReference(reference: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertToolAccessPurchase(record: ToolAccessPurchaseEntity)

  // Tool entitlements & active plans
  @Query("SELECT * FROM tool_entitlements WHERE userId = :userId ORDER BY purchasedAtEpochMs DESC")
  fun observeToolEntitlements(userId: String): Flow<List<ToolAccessPlanEntity>>

  @Query("SELECT * FROM tool_entitlements ORDER BY purchasedAtEpochMs DESC")
  fun observeAllToolEntitlements(): Flow<List<ToolAccessPlanEntity>>

  @Query("SELECT * FROM tool_entitlements WHERE userId = :userId ORDER BY purchasedAtEpochMs DESC")
  suspend fun getToolEntitlementsForUser(userId: String): List<ToolAccessPlanEntity>

  @Query("SELECT * FROM tool_entitlements WHERE entitlementId = :entitlementId LIMIT 1")
  suspend fun getToolEntitlementById(entitlementId: String): ToolAccessPlanEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertToolEntitlement(entity: ToolAccessPlanEntity)

  // Admin package overrides
  @Query("SELECT * FROM token_package_overrides")
  fun observeTokenPackageOverrides(): Flow<List<TokenPackageOverrideEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTokenPackageOverride(entity: TokenPackageOverrideEntity)

  @Query("DELETE FROM token_package_overrides WHERE tierName = :tierName")
  suspend fun deleteTokenPackageOverride(tierName: String)

  @Query("SELECT * FROM tool_access_overrides")
  fun observeToolAccessOverrides(): Flow<List<ToolAccessOverrideEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertToolAccessOverride(entity: ToolAccessOverrideEntity)

  @Query("DELETE FROM tool_access_overrides WHERE planId = :planId")
  suspend fun deleteToolAccessOverride(planId: String)
}
