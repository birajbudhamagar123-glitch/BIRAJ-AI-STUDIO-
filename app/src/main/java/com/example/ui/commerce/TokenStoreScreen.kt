package com.example.ui.commerce

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PaymentVerificationStatus
import com.example.model.TokenBalanceState
import com.example.model.TokenCatalog
import com.example.model.TokenPackageSpec
import com.example.model.TokenPurchaseRecord
import com.example.model.TokenTier
import com.example.model.TokenTransactionType
import com.example.model.TokenUsageTransaction
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

/**
 * Sample preview state explicitly marked as Demo Preview when [TokenStoreScreen]
 * is rendered standalone without live Room persistence.
 */
fun tokenStoreDemoPreviewState(): CommerceUiState {
  val now = System.currentTimeMillis()
  return CommerceUiState(
    tokenBalance = TokenBalanceState(
      availableTokens = 58_400L,
      hasUnlimitedLifetime = false,
      totalPurchasedTokens = 50_000L,
      totalUsedTokens = 1_600L,
    ),
    tokenPurchases = listOf(
      TokenPurchaseRecord(
        purchaseId = "DEMO-TK-101",
        userId = "demo_preview",
        tier = TokenTier.BASIC,
        packageName = "BASIC",
        tokensCredited = 50_000L,
        tokenLabel = "50K Tokens",
        isUnlimitedPackage = false,
        priceNpr = 999L,
        paymentMethod = "eSewa Demo Preview",
        transactionReference = "ESW-DEMO-001",
        status = PaymentVerificationStatus.VERIFIED,
        note = "Demo preview sample purchase record",
        createdAtEpochMs = now - 86_400_000L,
        verifiedAtEpochMs = now - 86_300_000L,
      ),
    ),
    tokenTransactions = listOf(
      TokenUsageTransaction(
        transactionId = "demo_tx_2",
        userId = "demo_preview",
        type = TokenTransactionType.TOOL_USAGE_DEBIT,
        title = "AI Image Generator (#1)",
        tokenDelta = -1_600L,
        balanceAfter = 58_400L,
        relatedToolNumber = 1,
        isUnlimitedMode = false,
        note = "Demo preview usage entry",
        createdAtEpochMs = now - 3_600_000L,
      ),
      TokenUsageTransaction(
        transactionId = "demo_tx_1",
        userId = "demo_preview",
        type = TokenTransactionType.PURCHASE_CREDIT,
        title = "BASIC Package Credit (+50K Tokens)",
        tokenDelta = 50_000L,
        balanceAfter = 60_000L,
        relatedToolNumber = null,
        isUnlimitedMode = false,
        note = "Demo preview credit entry",
        createdAtEpochMs = now - 86_300_000L,
      ),
    ),
  )
}

@Composable
fun TokenStoreScreen(
  uiState: CommerceUiState = tokenStoreDemoPreviewState(),
  isDemoPreview: Boolean = false,
  onBack: () -> Unit = {},
  onSelectTab: (TokenMenuTab) -> Unit = {},
  onBuyPackage: (TokenPackageSpec) -> Unit = {},
  onVerifyPendingOrder: (String) -> Unit = {},
) {
  BackHandler(onBack = onBack)
  var localTabOverride by rememberSaveable { mutableStateOf<TokenMenuTab?>(null) }
  val activeTab = localTabOverride ?: uiState.selectedTokenTab

  Scaffold(containerColor = StudioBlack) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(StudioBlack)
        .drawBehind {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(StudioPurpleGlow.copy(alpha = 0.24f), StudioGold.copy(alpha = 0.1f), Color.Transparent),
              center = Offset(size.width * 0.85f, size.height * 0.08f),
              radius = size.maxDimension * 0.6f,
            ),
            radius = size.maxDimension * 0.6f,
            center = Offset(size.width * 0.85f, size.height * 0.08f),
          )
        }
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(bottom = innerPadding.calculateBottomPadding())
        .testTag("token_store_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 860.dp)
          .fillMaxSize(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioCardBorder, CircleShape)
              .testTag("token_menu_back"),
          ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = StudioTextPrimary)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "TOKEN MENU",
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
            Text(
              text = "Token Store & Credits",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioTextPrimary,
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioGold.copy(alpha = 0.65f), RoundedCornerShape(50))
              .padding(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Text(
              text = TokenCatalog.formatTokenCount(
                uiState.tokenBalance.availableTokens,
                uiState.tokenBalance.hasUnlimitedLifetime,
              ),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TokenMenuTab.entries.forEach { tab ->
            val selected = activeTab == tab
            Box(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(50))
                .background(
                  if (selected) Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange))
                  else Brush.horizontalGradient(listOf(StudioSurfaceElevated, StudioSurfaceElevated)),
                )
                .border(1.dp, if (selected) StudioGoldBright else StudioCardBorder, RoundedCornerShape(50))
                .clickable {
                  localTabOverride = null
                  onSelectTab(tab)
                }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("token_tab_${tab.name.lowercase()}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = tab.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) StudioBlack else StudioTextPrimary,
              )
            }
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          when (activeTab) {
            TokenMenuTab.STORE -> {
              item(key = "token_balance_banner") {
                TokenBalanceSummaryCard(uiState = uiState, isDemoPreview = isDemoPreview)
              }
              item(key = "token_table_header") {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = StudioSurfaceElevated,
                  modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioCardBorder, RoundedCornerShape(14.dp)),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text("Plan", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright, modifier = Modifier.weight(1.1f))
                    Text("Token Balance", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright, modifier = Modifier.weight(1f))
                    Text("Price (NPR)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright, modifier = Modifier.weight(1f))
                    Text("Action", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StudioGoldBright)
                  }
                }
              }
              items(items = uiState.tokenPackages, key = { it.tier.name }) { pkg ->
                TokenPackageRowCard(pkg = pkg, onBuyNow = { onBuyPackage(pkg) })
              }
              item(key = "lifetime_disclaimer") {
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = StudioSurface,
                  modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioPurpleGlow.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                ) {
                  Text(
                    text = "* ${TokenCatalog.LIFETIME_QUOTA_DISCLAIMER}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioTextSecondary,
                    modifier = Modifier.padding(14.dp),
                  )
                }
              }
            }

            TokenMenuTab.BALANCE -> {
              item(key = "my_token_balance") {
                TokenBalanceSummaryCard(uiState = uiState, isDemoPreview = isDemoPreview)
              }
              item(key = "token_isolation_note") {
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = StudioSurface,
                  modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioCardBorder, RoundedCornerShape(18.dp)),
                ) {
                  Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                      text = "How Token Credits Work",
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = StudioTextPrimary,
                    )
                    Text(
                      text = "• Every account starts with 10K FREE starter tokens.\n" +
                        "• Verified Token Store purchases automatically credit your token balance.\n" +
                        "• AI tools deduct tokens automatically per execution and log every deduction.\n" +
                        "• Token packages have no daily/weekly/monthly expiry labels.\n" +
                        "• Buying Tokens never unlocks locked AI tools (use Tool Unlock Store for tool plans).",
                      style = MaterialTheme.typography.bodyMedium,
                      color = StudioTextSecondary,
                    )
                  }
                }
              }
            }

            TokenMenuTab.PURCHASES -> {
              if (uiState.tokenPurchases.isEmpty()) {
                item(key = "empty_token_purchases") {
                  EmptyCommerceStateCard(
                    icon = Icons.Outlined.ReceiptLong,
                    title = "No Token Purchases Yet",
                    subtitle = "Token package orders appear here in PENDING status until payment is verified.",
                  )
                }
              } else {
                items(items = uiState.tokenPurchases, key = { it.purchaseId }) { record ->
                  TokenPurchaseHistoryCard(
                    record = record,
                    canCheckBackend = uiState.isPaymentBackendConfigured,
                    onVerifyPending = { onVerifyPendingOrder(record.purchaseId) },
                  )
                }
              }
            }

            TokenMenuTab.USAGE -> {
              if (uiState.tokenTransactions.isEmpty()) {
                item(key = "empty_token_usage") {
                  EmptyCommerceStateCard(
                    icon = Icons.Outlined.History,
                    title = "No Token Activity Yet",
                    subtitle = "Starter grants, verified token credits, and AI tool deductions appear here.",
                  )
                }
              } else {
                items(items = uiState.tokenTransactions, key = { it.transactionId }) { tx ->
                  TokenUsageTransactionCard(tx)
                }
              }
            }
          }
        }
      }
    }
  }
}
