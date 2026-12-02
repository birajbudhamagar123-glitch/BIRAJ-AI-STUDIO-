package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

/**
 * Global non-dismissible loading overlay displayed during API calls,
 * authentication, cloud sync, or eSewa payment verification.
 */
@Composable
fun GlobalLoadingOverlay(
  visible: Boolean,
  title: String = "Processing…",
  subtitle: String? = null,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(),
    exit = fadeOut(),
    modifier = modifier.fillMaxSize(),
  ) {
    val blockerInteraction = remember { MutableInteractionSource() }
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(StudioBlack.copy(alpha = 0.78f))
        .clickable(
          interactionSource = blockerInteraction,
          indication = null,
          onClick = {},
        )
        .testTag("global_loading_overlay"),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .widthIn(min = 220.dp, max = 320.dp)
          .padding(horizontal = 24.dp)
          .border(
            1.5.dp,
            Brush.linearGradient(listOf(StudioPurpleGlow, StudioGoldBright)),
            RoundedCornerShape(24.dp),
          ),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CircularProgressIndicator(
            color = StudioGoldBright,
            trackColor = StudioPurpleGlow.copy(alpha = 0.25f),
            strokeWidth = 3.5.dp,
            modifier = Modifier
              .size(44.dp)
              .testTag("global_loading_spinner"),
          )
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = StudioTextPrimary,
            textAlign = TextAlign.Center,
          )
          if (!subtitle.isNullOrBlank()) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = StudioTextSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}
