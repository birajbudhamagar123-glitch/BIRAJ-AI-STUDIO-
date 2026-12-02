package com.example.ui.library.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun LibraryHeader(
  totalCount: Int,
  imageCount: Int,
  videoCount: Int,
  hasDemoItems: Boolean,
  onClearDemoClick: () -> Unit,
  onAddClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
              Brush.linearGradient(colors = listOf(StudioGoldBright, StudioOrange)),
            ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = stringResource(R.string.studio_brand_name),
            tint = StudioBlack,
            modifier = Modifier.size(18.dp),
          )
        }
        Text(
          text = stringResource(R.string.studio_brand_name),
          style = MaterialTheme.typography.labelMedium.copy(
            letterSpacing = 1.6.sp,
            fontWeight = FontWeight.Bold,
          ),
          color = StudioGold,
        )
      }

      IconButton(
        onClick = onAddClick,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .background(StudioSurfaceElevated)
          .border(1.dp, StudioCardBorder, CircleShape)
          .testTag("header_add_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.AddPhotoAlternate,
          contentDescription = stringResource(R.string.create_import_photo),
          tint = StudioGoldBright,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Bottom,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.library_title),
          style = MaterialTheme.typography.displaySmall,
          color = StudioTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.library_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = StudioTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      // Total Creations Count Badge
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .border(
            width = 1.dp,
            brush = Brush.linearGradient(
              colors = listOf(StudioGold.copy(alpha = 0.55f), StudioOrange.copy(alpha = 0.4f)),
            ),
            shape = RoundedCornerShape(16.dp),
          )
          .testTag("total_creations_badge"),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.End,
        ) {
          Text(
            text = totalCount.toString(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
          Text(
            text = if (totalCount == 1) "Creation" else "Creations",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Separated Image & Video Counts Summary Strip
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MediaCountPill(
        icon = Icons.Outlined.Collections,
        label = "$imageCount ${if (imageCount == 1) "Image" else "Images"}",
        accentColor = StudioGold,
      )
      MediaCountPill(
        icon = Icons.Outlined.Videocam,
        label = "$videoCount ${if (videoCount == 1) "Video" else "Videos"}",
        accentColor = StudioOrange,
      )
    }

    AnimatedVisibility(visible = hasDemoItems) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioSurface,
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp)
          .border(1.dp, StudioGold.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(StudioGold),
            )
            Text(
              text = stringResource(R.string.demo_banner_label),
              style = MaterialTheme.typography.labelSmall,
              color = StudioTextSecondary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
          TextButton(
            onClick = onClearDemoClick,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("clear_demo_button"),
          ) {
            Text(
              text = stringResource(R.string.action_clear_demo),
              style = MaterialTheme.typography.labelMedium,
              color = StudioOrange,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MediaCountPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  accentColor: androidx.compose.ui.graphics.Color,
) {
  Row(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(StudioSurfaceElevated)
      .border(1.dp, StudioCardBorder, RoundedCornerShape(50))
      .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = accentColor,
      modifier = Modifier.size(14.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = StudioTextPrimary,
    )
  }
}
