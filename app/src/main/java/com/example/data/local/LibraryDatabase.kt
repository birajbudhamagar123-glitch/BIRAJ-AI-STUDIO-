package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    ImageCreationEntity::class,
    VideoCreationEntity::class,
    UserAccountEntity::class,
    TokenBalanceEntity::class,
    TokenUsageTransactionEntity::class,
    TokenPurchaseEntity::class,
    ToolAccessPurchaseEntity::class,
    ToolAccessPlanEntity::class,
    TokenPackageOverrideEntity::class,
    ToolAccessOverrideEntity::class,
  ],
  version = 2,
  exportSchema = false,
)
abstract class LibraryDatabase : RoomDatabase() {
  abstract fun imageCreationDao(): ImageCreationDao
  abstract fun videoCreationDao(): VideoCreationDao
  abstract fun commerceDao(): CommerceDao

  companion object {
    @Volatile private var INSTANCE: LibraryDatabase? = null

    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `user_accounts` (
            `userId` TEXT NOT NULL,
            `displayName` TEXT NOT NULL,
            `handle` TEXT NOT NULL,
            `emailHint` TEXT NOT NULL,
            `isSignedIn` INTEGER NOT NULL,
            `updatedAtEpochMs` INTEGER NOT NULL,
            PRIMARY KEY(`userId`)
          )
          """.trimIndent(),
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `token_balances` (
            `userId` TEXT NOT NULL,
            `availableTokens` INTEGER NOT NULL,
            `hasUnlimitedLifetime` INTEGER NOT NULL,
            `totalPurchasedTokens` INTEGER NOT NULL,
            `totalUsedTokens` INTEGER NOT NULL,
            `updatedAtEpochMs` INTEGER NOT NULL,
            PRIMARY KEY(`userId`)
          )
          """.trimIndent(),
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `token_transactions` (
            `transactionId` TEXT NOT NULL,
            `userId` TEXT NOT NULL,
            `typeName` TEXT NOT NULL,
            `title` TEXT NOT NULL,
            `tokenDelta` INTEGER NOT NULL,
            `balanceAfter` INTEGER NOT NULL,
            `relatedToolNumber` INTEGER,
            `isUnlimitedMode` INTEGER NOT NULL,
            `note` TEXT NOT NULL,
            `createdAtEpochMs` INTEGER NOT NULL,
            PRIMARY KEY(`transactionId`)
          )
          """.trimIndent(),
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `token_purchases` (
            `purchaseId` TEXT NOT NULL,
            `userId` TEXT NOT NULL,
            `tierName` TEXT NOT NULL,
            `packageName` TEXT NOT NULL,
            `tokenLabel` TEXT NOT NULL,
            `tokensCredited` INTEGER NOT NULL,
            `isUnlimitedPackage` INTEGER NOT NULL,
            `priceNpr` INTEGER NOT NULL,
            `paymentMethod` TEXT NOT NULL,
            `transactionReference` TEXT NOT NULL,
            `statusName` TEXT NOT NULL,
            `note` TEXT NOT NULL,
            `createdAtEpochMs` INTEGER NOT NULL,
            `verifiedAtEpochMs` INTEGER,
            PRIMARY KEY(`purchaseId`)
          )
          """.trimIndent(),
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `tool_access_purchases` (
            `purchaseId` TEXT NOT NULL,
            `userId` TEXT NOT NULL,
            `planId` TEXT NOT NULL,
            `tierName` TEXT NOT NULL,
            `durationLabel` TEXT NOT NULL,
            `additionalTools` INTEGER NOT NULL,
            `grantsLifetimeAll100` INTEGER NOT NULL,
            `priceNpr` INTEGER NOT NULL,
            `paymentMethod` TEXT NOT NULL,
            `transactionReference` TEXT NOT NULL,
            `statusName` TEXT NOT NULL,
            `note` TEXT NOT NULL,
            `createdAtEpochMs` INTEGER NOT NULL,
            `verifiedAtEpochMs` INTEGER,
            PRIMARY KEY(`purchaseId`)
          )
          """.trimIndent(),
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `tool_entitlements` (
            `entitlementId` TEXT NOT NULL,
            `userId` TEXT NOT NULL,
            `purchaseId` TEXT NOT NULL,
            `planId` TEXT NOT NULL,
            `tierName` TEXT NOT NULL,
            `durationLabel` TEXT NOT NULL,
            `additionalTools` INTEGER NOT NULL,
            `grantsLifetimeAll100` INTEGER NOT NULL,
            `purchasedAtEpochMs` INTEGER NOT NULL,
            `expiresAtEpochMs` INTEGER,
            `revokedByAdmin` INTEGER NOT NULL,
            PRIMARY KEY(`entitlementId`)
          )
          """.trimIndent(),
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `token_package_overrides` (
            `tierName` TEXT NOT NULL,
            `customTokenAmount` INTEGER NOT NULL,
            `customTokenLabel` TEXT NOT NULL,
            `customPriceNpr` INTEGER NOT NULL,
            `customPriceDisplay` TEXT NOT NULL,
            `updatedAtEpochMs` INTEGER NOT NULL,
            PRIMARY KEY(`tierName`)
          )
          """.trimIndent(),
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `tool_access_overrides` (
            `planId` TEXT NOT NULL,
            `customDurationLabel` TEXT NOT NULL,
            `customDurationCount` INTEGER NOT NULL,
            `customDurationUnitName` TEXT NOT NULL,
            `customPriceNpr` INTEGER NOT NULL,
            `customAdditionalTools` INTEGER NOT NULL,
            `updatedAtEpochMs` INTEGER NOT NULL,
            PRIMARY KEY(`planId`)
          )
          """.trimIndent(),
        )
      }
    }

    fun getInstance(context: Context): LibraryDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          LibraryDatabase::class.java,
          "biraj_ai_studio_library.db",
        )
          .addMigrations(MIGRATION_1_2)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
