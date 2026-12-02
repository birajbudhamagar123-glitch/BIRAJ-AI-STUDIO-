package com.example.ui.commerce

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.model.TokenPurchaseRecord
import com.example.model.ToolAccessPurchaseRecord
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import java.text.DateFormat
import java.util.Date

private enum class HistoryStoreFilter(val label: String) {
  ALL("All Orders"),
  TOKENS("Token Store"),
  TOOL_ACCESS("Tool Access"),
}

private sealed class UnifiedPurchaseHistoryItem(
  val keyId: String,
  val purchaseId: String,
  val isTokenOrder: Boolean,
  val status: PaymentVerificationStatus,
  val createdAtEpochMs: Long,
) {
  class Token(val record: TokenPurchaseRecord) : UnifiedPurchaseHistoryItem(
    keyId = "tok_${record.purchaseId}",
    purchaseId = record.purchaseId,
    isTokenOrder = true,
    status = record.status,
    createdAtEpochMs = record.createdAtEpochMs,
  )

  class ToolAccess(val record: ToolAccessPurchaseRecord) : UnifiedPurchaseHistoryItem(
    keyId = "tool_${record.purchaseId}",
    purchaseId = record.purchaseId,
    isTokenOrder = false,
    status = record.status,
    createdAtEpochMs = record.createdAtEpochMs,
  )
}

@Composable
fun PurchaseHistoryScreen(
  uiState: CommerceUiState = CommerceUiState(),
  onBack: () -> Unit = {},
  onVerifyPendingOrder: (purchaseId: String, isTokenOrder: Boolean) -> Unit = { _, _ -> },
) {
  BackHandler(onBack = onBack)

  var entered by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { entered = true }

  var storeFilter by rememberSaveable { mutableStateOf(HistoryStoreFilter.ALL) }
  var statusFilter by rememberSaveable { mutableStateOf<PaymentVerificationStatus?>(null) }

  val allCombined = remember(uiState.tokenPurchases, uiState.toolAccessPurchases) {
    (uiState.tokenPurchases.map { UnifiedPurchaseHistoryItem.Token(it) } +
      uiState.toolAccessPurchases.map { UnifiedPurchaseHistoryItem.ToolAccess(it) })
      .sortedByDescending { it.createdAtEpochMs }
  }

  val pendingCount by animateIntAsState(
    targetValue = allCombined.count { it.status == PaymentVerificationStatus.PENDING },
    animationSpec = tween(260),
    label = "historyPendingCount",
  )
  val verifiedCount by animateIntAsState(
    targetValue = allCombined.count { it.status == PaymentVerificationStatus.VERIFIED },
    animationSpec = tween(260),
    label = "historyVerifiedCount",
  )
  val rejectedCount by animateIntAsState(
    targetValue = allCombined.count { it.status == PaymentVerificationStatus.REJECTED },
    animationSpec = tween(260),
    label = "historyRejectedCount",
  )

  val filteredItems = remember(allCombined, storeFilter, statusFilter) {
    allCombined.filter { item ->
      val storeMatch = when (storeFilter) {
        HistoryStoreFilter.ALL -> true
        HistoryStoreFilter.TOKENS -> item.isTokenOrder
        HistoryStoreFilter.TOOL_ACCESS -> !item.isTokenOrder
      }
      val statusMatch = statusFilter == null || item.status == statusFilter
      storeMatch && statusMatch
    }
  }

  Scaffold(containerColor = StudioBlack) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(StudioBlack)
        .drawBehind {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(StudioPurpleGlow.copy(alpha = 0.24f), StudioGold.copy(alpha = 0.1f), Color.Transparent),
              center = Offset(size.width * 0.8f, size.height * 0.08f),
              radius = size.maxDimension * 0.6f,
            ),
            radius = size.maxDimension * 0.6f,
            center = Offset(size.width * 0.8f, size.height * 0.08f),
          )
        }
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(bottom = innerPadding.calculateBottomPadding())
        .testTag("purchase_history_screen"),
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
              .testTag("purchase_history_back"),
          ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = StudioTextPrimary)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "TRANSACTION LEDGER",
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
            Text(
              text = "Purchase History",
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
              text = "${allCombined.size} Orders",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item(key = "history_summary") {
            AnimatedVisibility(
              visible = entered,
              enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 6 },
            ) {
              PurchaseHistorySummaryBanner(
                pendingCount = pendingCount,
                verifiedCount = verifiedCount,
                rejectedCount = rejectedCount,
              )
            }
          }

          item(key = "store_filters") {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              HistoryStoreFilter.entries.forEach { filter ->
                StoreFilterPill(
                  label = filter.label,
                  selected = storeFilter == filter,
                  onClick = { storeFilter = filter },
                  testTag = "history_store_${filter.name.lowercase()}",
                )
              }
            }
          }

          item(key = "status_filters") {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              StoreFilterPill(
                label = "All Status",
                selected = statusFilter == null,
                onClick = { statusFilter = null },
                testTag = "history_status_all",
              )
              PaymentVerificationStatus.entries.forEach { st ->
                StoreFilterPill(
                  label = st.label,
                  selected = statusFilter == st,
                  onClick = { statusFilter = st },
                  testTag = "history_status_${st.name.lowercase()}",
                )
              }
            }
          }

          if (filteredItems.isEmpty()) {
            item(key = "empty_history") {
              EmptyCommerceStateCard(
                icon = Icons.Outlined.ReceiptLong,
                title = "No Matching Transactions",
                subtitle = "Submitted Token Store and Tool Access orders appear here with their real Pending, Verified, or Rejected status.",
                modifier = Modifier.animateItem(
                  fadeInSpec = tween(220),
                  fadeOutSpec = tween(160),
                ),
              )
            }
          } else {
            items(items = filteredItems, key = { it.keyId }) { item ->
              val itemAnimModifier = Modifier.animateItem(
                fadeInSpec = tween(220),
                placementSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                fadeOutSpec = tween(160),
              )
              when (item) {
                is UnifiedPurchaseHistoryItem.Token -> UnifiedPurchaseHistoryCard(
                  storeTag = "TOKEN STORE",
                  storeAccent = StudioGoldBright,
                  isTokenOrder = true,
                  title = "${item.record.packageName} · ${item.record.tokenLabel}",
                  purchaseId = item.record.purchaseId,
                  transactionRef = item.record.transactionReference,
                  priceDisplay = "NPR ${item.record.priceNpr}",
                  paymentMethod = item.record.paymentMethod,
                  status = item.record.status,
                  note = item.record.note,
                  createdAtEpochMs = item.record.createdAtEpochMs,
                  verifiedAtEpochMs = item.record.verifiedAtEpochMs,
                  canCheckBackend = uiState.isPaymentBackendConfigured,
                  modifier = itemAnimModifier,
                  onVerifyPending = { onVerifyPendingOrder(item.record.purchaseId, true) },
                )
                is UnifiedPurchaseHistoryItem.ToolAccess -> UnifiedPurchaseHistoryCard(
                  storeTag = "TOOL ACCESS STORE",
                  storeAccent = StudioBlueGlow,
                  isTokenOrder = false,
                  title = "${item.record.tier.title} · ${item.record.durationLabel}",
                  purchaseId = item.record.purchaseId,
                  transactionRef = item.record.transactionReference,
                  priceDisplay = "NPR ${item.record.priceNpr} · ${if (item.record.grantsLifetimeAll100) "All 100 Tools" else "+${item.record.additionalTools} Tools"}",
                  paymentMethod = item.record.paymentMethod,
                  status = item.record.status,
                  note = item.record.note,
                  createdAtEpochMs = item.record.createdAtEpochMs,
                  verifiedAtEpochMs = item.record.verifiedAtEpochMs,
                  canCheckBackend = uiState.isPaymentBackendConfigured,
                  modifier = itemAnimModifier,
                  onVerifyPending = { onVerifyPendingOrder(item.record.purchaseId, false) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PurchaseHistorySummaryBanner(
  pendingCount: Int,
  verifiedCount: Int,
  rejectedCount: Int,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, Brush.linearGradient(listOf(StudioPurpleGlow, StudioGoldBright)), RoundedCornerShape(22.dp)),
  ) {
    Column(
      modifier = Modifier
        .background(Brush.horizontalGradient(listOf(StudioPurpleGlow.copy(alpha = 0.2f), StudioGold.copy(alpha = 0.12f), Color.Transparent)))
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Unified Payment Verification Ledger",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = StudioTextPrimary,
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusCounterChip("Pending", pendingCount, StudioGoldBright, Modifier.weight(1f))
        StatusCounterChip("Verified", verifiedCount, StudioSuccess, Modifier.weight(1f))
        StatusCounterChip("Rejected", rejectedCount, StudioDanger, Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun StatusCounterChip(
  label: String,
  count: Int,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(color.copy(alpha = 0.12f))
      .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
      .padding(horizontal = 10.dp, vertical = 8.dp),
  ) {
    Text(text = count.toString(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
  }
}

@Composable
private fun UnifiedPurchaseHistoryCard(
  storeTag: String,
  storeAccent: Color,
  isTokenOrder: Boolean,
  title: String,
  purchaseId: String,
  transactionRef: String,
  priceDisplay: String,
  paymentMethod: String,
  status: PaymentVerificationStatus,
  note: String,
  createdAtEpochMs: Long,
  verifiedAtEpochMs: Long?,
  canCheckBackend: Boolean,
  modifier: Modifier = Modifier,
  onVerifyPending: () -> Unit,
) {
  val targetStatusColor = when (status) {
    PaymentVerificationStatus.VERIFIED -> StudioSuccess
    PaymentVerificationStatus.PENDING -> StudioGoldBright
    PaymentVerificationStatus.REJECTED -> StudioDanger
  }
  val statusColor by animateColorAsState(
    targetValue = targetStatusColor,
    animationSpec = tween(250),
    label = "historyStatusColor",
  )
  val createdStr = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(createdAtEpochMs))

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, statusColor.copy(alpha = 0.48f), RoundedCornerShape(18.dp))
      .testTag("history_card_$purchaseId"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(
            imageVector = if (isTokenOrder) Icons.Outlined.Bolt else Icons.Outlined.LockOpen,
            contentDescription = null,
            tint = storeAccent,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = storeTag,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
            color = storeAccent,
          )
        }
        AnimatedContent(
          targetState = status,
          transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(animationSpec = tween(220), initialScale = 0.9f)) togetherWith fadeOut(tween(150))
          },
          label = "historyStatusBadge",
        ) { animatedStatus ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(statusColor.copy(alpha = 0.16f))
              .border(1.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(50))
              .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = animatedStatus.label.uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = statusColor,
            )
          }
        }
      }

      Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
      Text(text = "$priceDisplay · $paymentMethod", style = MaterialTheme.typography.bodySmall, color = StudioGoldBright)
      Text(text = "Order: $purchaseId · Ref: $transactionRef", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
      Text(text = "Submitted: $createdStr", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
      if (verifiedAtEpochMs != null) {
        val verStr = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(verifiedAtEpochMs))
        Text(text = "Reviewed: $verStr", style = MaterialTheme.typography.labelSmall, color = statusColor)
      }
      if (note.isNotBlank()) {
        Text(text = note, style = MaterialTheme.typography.bodySmall, color = StudioTextPrimary)
      }

      AnimatedVisibility(
        visible = status == PaymentVerificationStatus.PENDING,
        enter = fadeIn(tween(200)) + expandVertically(tween(200)),
        exit = fadeOut(tween(160)) + shrinkVertically(tween(160)),
      ) {
        Column {
          Spacer(modifier = Modifier.height(2.dp))
          Box(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
              .clickable(onClick = onVerifyPending)
              .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (canCheckBackend) "Check Backend Verification" else "Pending Verification (Tap for Status)",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
          }
        }
      }
    }
  }
}
