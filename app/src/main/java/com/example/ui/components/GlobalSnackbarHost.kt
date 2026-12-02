package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.TokenCatalog
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

enum class AppNotificationType {
  INFO,
  TOKEN_DEDUCTION,
  PURCHASE_SUCCESS,
  WARNING,
}

data class AppNotificationEvent(
  val message: String,
  val type: AppNotificationType = AppNotificationType.INFO,
  val id: Long = System.nanoTime(),
)

/**
 * Process-wide notification bus for immediate global snackbar feedback across all screens
 * (Token deductions during AI tool execution, successful Tool Access / Token purchases, and warnings).
 */
object AppNotificationBus {
  private val _events = MutableSharedFlow<AppNotificationEvent>(extraBufferCapacity = 32)
  val events: SharedFlow<AppNotificationEvent> = _events.asSharedFlow()

  fun post(message: String, type: AppNotificationType = AppNotificationType.INFO) {
    _events.tryEmit(AppNotificationEvent(message = message, type = type))
  }

  fun postTokenDeduction(
    costDeducted: Long,
    remainingBalance: Long,
    unlimited: Boolean,
    toolTitle: String,
  ) {
    val msg = if (unlimited) {
      "$toolTitle · Unlimited* quota active (0 tokens deducted)"
    } else {
      val remLabel = TokenCatalog.formatTokenCount(remainingBalance)
      "-$costDeducted Tokens ($toolTitle) · Remaining: $remLabel"
    }
    post(message = msg, type = AppNotificationType.TOKEN_DEDUCTION)
  }

  fun postPurchaseSuccess(message: String) {
    post(message = message, type = AppNotificationType.PURCHASE_SUCCESS)
  }

  fun postWarning(message: String) {
    post(message = message, type = AppNotificationType.WARNING)
  }

  fun postInfo(message: String) {
    post(message = message, type = AppNotificationType.INFO)
  }
}

@Composable
fun GlobalNotificationSnackbarHost(
  hostState: SnackbarHostState,
  currentType: AppNotificationType,
  modifier: Modifier = Modifier,
) {
  val accentColor = when (currentType) {
    AppNotificationType.TOKEN_DEDUCTION -> StudioGoldBright
    AppNotificationType.PURCHASE_SUCCESS -> StudioSuccess
    AppNotificationType.WARNING -> StudioDanger
    AppNotificationType.INFO -> StudioPurpleGlow
  }
  val icon = when (currentType) {
    AppNotificationType.TOKEN_DEDUCTION -> Icons.Outlined.Bolt
    AppNotificationType.PURCHASE_SUCCESS -> Icons.Outlined.CheckCircle
    AppNotificationType.WARNING -> Icons.Outlined.WarningAmber
    AppNotificationType.INFO -> Icons.Outlined.Info
  }

  SnackbarHost(
    hostState = hostState,
    modifier = modifier.testTag("global_snackbar_host"),
  ) { data ->
    AnimatedContent(
      targetState = data.visuals.message,
      transitionSpec = {
        (fadeIn() + slideInVertically { it / 3 }) togetherWith (fadeOut() + slideOutVertically { it / 3 })
      },
      label = "globalSnackbarTransition",
    ) { message ->
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = StudioSurfaceElevated,
        shadowElevation = 10.dp,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            1.2.dp,
            Brush.horizontalGradient(listOf(accentColor, accentColor.copy(alpha = 0.45f))),
            RoundedCornerShape(16.dp),
          ),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = StudioTextPrimary,
            modifier = Modifier.weight(1f),
          )
          data.visuals.actionLabel?.let { actionLabel ->
            TextButton(onClick = { data.performAction() }) {
              Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
              )
            }
          } ?: TextButton(onClick = { data.dismiss() }) {
            Text(
              text = "OK",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = StudioBlack.takeIf { false } ?: accentColor,
            )
          }
        }
      }
    }
  }
}
