package com.example.ui.library.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LibraryCreation
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun ImageGalleryCard(
  item: LibraryCreation.ImageItem,
  onPreview: () -> Unit,
  onToggleFavorite: () -> Unit,
  onSaveToDevice: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val heartScale by animateFloatAsState(
    targetValue = if (item.isFavorite) 1.12f else 1.0f,
    animationSpec = spring(dampingRatio = 0.55f),
    label = "favoriteScale",
  )

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, StudioCardBorder, RoundedCornerShape(20.dp))
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onPreview)
      .testTag("image_card_${item.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(0.82f)
          .padding(6.dp)
          .clip(RoundedCornerShape(15.dp)),
      ) {
        CreationMediaArtwork(
          creation = item,
          modifier = Modifier.fillMaxSize(),
        )

        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Black.copy(alpha = 0.36f),
                  Color.Transparent,
                  Color.Black.copy(alpha = 0.55f),
                ),
              ),
            ),
        )

        // Top Left Badge: DEMO vs LOCAL
        OriginBadge(
          isDemo = item.isDemoSample,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp),
        )

        // Top Right Favorite Action
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .minimumInteractiveComponentSize()
            .padding(2.dp)
            .testTag("favorite_button_${item.id}"),
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(StudioBlack.copy(alpha = 0.62f))
              .border(
                1.dp,
                if (item.isFavorite) StudioOrange.copy(alpha = 0.7f)
                else Color.White.copy(alpha = 0.14f),
                CircleShape,
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = stringResource(
                if (item.isFavorite) R.string.action_unfavorite else R.string.action_favorite,
              ),
              tint = if (item.isFavorite) StudioOrange else StudioTextPrimary,
              modifier = Modifier
                .size(18.dp)
                .scale(heartScale),
            )
          }
        }

        // Bottom Left Aspect Badge
        Box(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(StudioBlack.copy(alpha = 0.68f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(
            text = item.aspectRatio,
            style = MaterialTheme.typography.labelSmall,
            color = StudioGoldBright,
          )
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 6.dp),
      ) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.titleSmall,
          color = StudioTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.CalendarToday,
            contentDescription = null,
            tint = StudioTextSecondary,
            modifier = Modifier.size(11.dp),
          )
          Text(
            text = formatCreationDate(item.createdAtEpochMs),
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Action Toolbar: Preview, Save/Download, Delete
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onPreview,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("preview_button_${item.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Visibility,
            contentDescription = stringResource(R.string.action_preview),
            tint = StudioGold,
            modifier = Modifier.size(19.dp),
          )
        }

        IconButton(
          onClick = onSaveToDevice,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("save_button_${item.id}"),
        ) {
          Icon(
            imageVector = if (item.isSavedToDevice) Icons.Rounded.CheckCircle else Icons.Outlined.Download,
            contentDescription = stringResource(
              if (item.isSavedToDevice) R.string.action_saved else R.string.action_save,
            ),
            tint = if (item.isSavedToDevice) StudioSuccess else StudioTextPrimary,
            modifier = Modifier.size(19.dp),
          )
        }

        IconButton(
          onClick = onDelete,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("delete_button_${item.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = stringResource(R.string.action_delete),
            tint = StudioDanger.copy(alpha = 0.85f),
            modifier = Modifier.size(19.dp),
          )
        }
      }
    }
  }
}

@Composable
fun VideoGalleryCard(
  item: LibraryCreation.VideoItem,
  onPreview: () -> Unit,
  onToggleFavorite: () -> Unit,
  onSaveToDevice: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val heartScale by animateFloatAsState(
    targetValue = if (item.isFavorite) 1.12f else 1.0f,
    animationSpec = spring(dampingRatio = 0.55f),
    label = "videoFavoriteScale",
  )

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, StudioCardBorder, RoundedCornerShape(22.dp))
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = onPreview)
      .testTag("video_card_${item.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .padding(8.dp)
          .clip(RoundedCornerShape(16.dp)),
      ) {
        CreationMediaArtwork(
          creation = item,
          modifier = Modifier.fillMaxSize(),
        )

        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Black.copy(alpha = 0.4f),
                  Color.Black.copy(alpha = 0.12f),
                  Color.Black.copy(alpha = 0.65f),
                ),
              ),
            ),
        )

        // Top Left Badges: DEMO + FPS
        Row(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(10.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OriginBadge(isDemo = item.isDemoSample)
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(StudioBlack.copy(alpha = 0.7f))
              .border(1.dp, StudioOrange.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
              .padding(horizontal = 8.dp, vertical = 3.dp),
          ) {
            Text(
              text = "${item.fps} FPS",
              style = MaterialTheme.typography.labelSmall,
              color = StudioOrange,
            )
          }
        }

        // Top Right Favorite Action
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .minimumInteractiveComponentSize()
            .padding(4.dp)
            .testTag("favorite_button_${item.id}"),
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(StudioBlack.copy(alpha = 0.65f))
              .border(
                1.dp,
                if (item.isFavorite) StudioOrange.copy(alpha = 0.75f)
                else Color.White.copy(alpha = 0.16f),
                CircleShape,
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = stringResource(
                if (item.isFavorite) R.string.action_unfavorite else R.string.action_favorite,
              ),
              tint = if (item.isFavorite) StudioOrange else StudioTextPrimary,
              modifier = Modifier
                .size(19.dp)
                .scale(heartScale),
            )
          }
        }

        // Center Play Icon Overlay
        Box(
          modifier = Modifier
            .align(Alignment.Center)
            .size(56.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(colors = listOf(StudioGold, StudioOrange)),
            )
            .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = stringResource(R.string.action_preview),
            tint = StudioBlack,
            modifier = Modifier.size(32.dp),
          )
        }

        // Bottom Right Duration Pill
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(10.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(StudioBlack.copy(alpha = 0.78f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
          Text(
            text = item.formattedDuration,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = StudioTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(3.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.CalendarToday,
              contentDescription = null,
              tint = StudioTextSecondary,
              modifier = Modifier.size(12.dp),
            )
            Text(
              text = "${formatCreationDate(item.createdAtEpochMs)} · ${item.styleModel}",
              style = MaterialTheme.typography.bodyMedium,
              color = StudioTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onPreview,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("preview_button_${item.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Visibility,
              contentDescription = stringResource(R.string.action_preview),
              tint = StudioGold,
              modifier = Modifier.size(20.dp),
            )
          }

          IconButton(
            onClick = onSaveToDevice,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("save_button_${item.id}"),
          ) {
            Icon(
              imageVector = if (item.isSavedToDevice) Icons.Rounded.CheckCircle else Icons.Outlined.Download,
              contentDescription = stringResource(
                if (item.isSavedToDevice) R.string.action_saved else R.string.action_save,
              ),
              tint = if (item.isSavedToDevice) StudioSuccess else StudioTextPrimary,
              modifier = Modifier.size(20.dp),
            )
          }

          IconButton(
            onClick = onDelete,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("delete_button_${item.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = stringResource(R.string.action_delete),
              tint = StudioDanger.copy(alpha = 0.85f),
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun OriginBadge(
  isDemo: Boolean,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(
        if (isDemo) StudioBlack.copy(alpha = 0.78f)
        else StudioSurfaceElevated.copy(alpha = 0.88f),
      )
      .border(
        width = 1.dp,
        color = if (isDemo) StudioGold.copy(alpha = 0.55f) else StudioSuccess.copy(alpha = 0.5f),
        shape = RoundedCornerShape(8.dp),
      )
      .padding(horizontal = 7.dp, vertical = 3.dp),
  ) {
    Text(
      text = if (isDemo) stringResource(R.string.badge_demo) else "SAVED",
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = if (isDemo) StudioGoldBright else StudioSuccess,
    )
  }
}
