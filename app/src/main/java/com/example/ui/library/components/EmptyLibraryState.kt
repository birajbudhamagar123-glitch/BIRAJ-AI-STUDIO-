package com.example.ui.library.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LibraryTab
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun EmptyLibraryState(
  selectedTab: LibraryTab,
  totalLibraryCount: Int,
  onCreateNow: () -> Unit,
  onRestoreDemo: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isLibraryCompletelyEmpty = totalLibraryCount == 0 || selectedTab == LibraryTab.ALL
  val title = when {
    isLibraryCompletelyEmpty -> stringResource(R.string.empty_title)
    selectedTab == LibraryTab.IMAGES -> stringResource(R.string.empty_images_title)
    selectedTab == LibraryTab.VIDEOS -> stringResource(R.string.empty_videos_title)
    else -> stringResource(R.string.empty_favorites_title)
  }
  val subtitle = when {
    isLibraryCompletelyEmpty -> stringResource(R.string.empty_subtitle)
    selectedTab == LibraryTab.IMAGES -> stringResource(R.string.empty_images_subtitle)
    selectedTab == LibraryTab.VIDEOS -> stringResource(R.string.empty_videos_subtitle)
    else -> stringResource(R.string.empty_favorites_subtitle)
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp, vertical = 20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = StudioSurface,
      modifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxWidth()
        .border(
          width = 1.dp,
          brush = Brush.verticalGradient(
            colors = listOf(
              StudioGold.copy(alpha = 0.28f),
              StudioCardBorder,
            ),
          ),
          shape = RoundedCornerShape(28.dp),
        )
        .testTag("empty_state_card"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier
            .size(188.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
              Brush.radialGradient(
                colors = listOf(
                  StudioOrange.copy(alpha = 0.2f),
                  Color.Transparent,
                ),
              ),
            ),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_empty_library),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(180.dp)
              .clip(RoundedCornerShape(22.dp))
              .border(1.dp, StudioGold.copy(alpha = 0.22f), RoundedCornerShape(22.dp)),
          )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = StudioTextPrimary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyLarge,
          color = StudioTextSecondary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(26.dp))

        // Primary Create Now Button
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
              Brush.horizontalGradient(colors = listOf(StudioGoldBright, StudioGold, StudioOrange)),
            )
            .clickable(onClick = onCreateNow)
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .testTag("create_now_button"),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = StudioBlack,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.empty_button_create),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioBlack,
            )
          }
        }

        if (totalLibraryCount == 0) {
          Spacer(modifier = Modifier.height(10.dp))
          TextButton(
            onClick = onRestoreDemo,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("restore_demo_button"),
          ) {
            Text(
              text = stringResource(R.string.action_restore_demo),
              style = MaterialTheme.typography.labelLarge,
              color = StudioGold,
            )
          }
        }
      }
    }
  }
}
