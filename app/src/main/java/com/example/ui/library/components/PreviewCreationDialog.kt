package com.example.ui.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreviewCreationDialog(
  creation: LibraryCreation,
  isSavingToDevice: Boolean,
  onDismiss: () -> Unit,
  onToggleFavorite: () -> Unit,
  onSaveToDevice: () -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
) {
  var isVideoPlaying by remember(creation.id) { mutableStateOf(false) }
  var playbackProgress by remember(creation.id) { mutableFloatStateOf(0f) }

  if (creation is LibraryCreation.VideoItem && isVideoPlaying) {
    LaunchedEffect(creation.id, isVideoPlaying) {
      val stepMs = 80L
      val totalMs = (creation.durationSeconds * 1000L).coerceAtLeast(1000L)
      val delta = stepMs.toFloat() / totalMs.toFloat()
      while (isVideoPlaying) {
        delay(stepMs)
        val next = playbackProgress + delta
        playbackProgress = if (next >= 1f) 0f else next
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      decorFitsSystemWindows = false,
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(StudioBlack)
        .statusBarsPadding()
        .navigationBarsPadding()
        .testTag("preview_dialog"),
    ) {
      // Top Control Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(StudioSurfaceElevated)
            .border(1.dp, StudioCardBorder, CircleShape)
            .testTag("preview_close_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = stringResource(R.string.action_close),
            tint = StudioTextPrimary,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OriginBadge(isDemo = creation.isDemoSample)
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioCardBorder, RoundedCornerShape(8.dp))
              .padding(horizontal = 9.dp, vertical = 3.dp),
          ) {
            Text(
              text = if (creation is LibraryCreation.ImageItem) "IMAGE" else "VIDEO",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (creation is LibraryCreation.ImageItem) StudioGold else StudioOrange,
            )
          }
        }

        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(StudioSurfaceElevated)
            .border(
              1.dp,
              if (creation.isFavorite) StudioOrange.copy(alpha = 0.65f) else StudioCardBorder,
              CircleShape,
            )
            .testTag("preview_favorite_button"),
        ) {
          Icon(
            imageVector = if (creation.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = stringResource(
              if (creation.isFavorite) R.string.action_unfavorite else R.string.action_favorite,
            ),
            tint = if (creation.isFavorite) StudioOrange else StudioTextPrimary,
          )
        }
      }

      // Scrollable Artwork + Saved Metadata
      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp),
      ) {
        val mediaAspectRatio = when (creation) {
          is LibraryCreation.ImageItem -> 3f / 4f
          is LibraryCreation.VideoItem -> 16f / 9f
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(mediaAspectRatio)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, StudioCardBorder, RoundedCornerShape(24.dp))
            .then(
              if (creation is LibraryCreation.VideoItem) {
                Modifier.clickable { isVideoPlaying = !isVideoPlaying }
              } else {
                Modifier
              },
            ),
        ) {
          CreationMediaArtwork(
            creation = creation,
            modifier = Modifier.fillMaxSize(),
          )

          if (creation is LibraryCreation.VideoItem) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      Color.Transparent,
                      Color.Black.copy(alpha = 0.65f),
                    ),
                  ),
                ),
            )

            Box(
              modifier = Modifier
                .align(Alignment.Center)
                .size(64.dp)
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(colors = listOf(StudioGold, StudioOrange)),
                )
                .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (isVideoPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isVideoPlaying) "Pause preview" else "Play preview",
                tint = StudioBlack,
                modifier = Modifier.size(34.dp),
              )
            }

            Column(
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(14.dp),
            ) {
              val currentSec = (playbackProgress * creation.durationSeconds).toInt()
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "%02d:%02d".format(currentSec / 60, currentSec % 60),
                  style = MaterialTheme.typography.labelSmall,
                  color = StudioGoldBright,
                )
                Text(
                  text = creation.formattedDuration,
                  style = MaterialTheme.typography.labelSmall,
                  color = StudioTextSecondary,
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              LinearProgressIndicator(
                progress = { playbackProgress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(4.dp)
                  .clip(RoundedCornerShape(2.dp)),
                color = StudioOrange,
                trackColor = Color.White.copy(alpha = 0.2f),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = creation.title,
          style = MaterialTheme.typography.headlineMedium,
          color = StudioTextPrimary,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.CalendarToday,
            contentDescription = null,
            tint = StudioGold,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = formatCreationDateTime(creation.createdAtEpochMs),
            style = MaterialTheme.typography.bodyMedium,
            color = StudioTextSecondary,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
          shape = RoundedCornerShape(18.dp),
          color = StudioSurface,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, StudioCardBorder, RoundedCornerShape(18.dp)),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "CREATION METADATA",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = StudioGold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = creation.prompt,
              style = MaterialTheme.typography.bodyLarge,
              color = StudioTextPrimary,
            )
            Spacer(modifier = Modifier.height(14.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              MetadataChip(label = "Engine", value = creation.styleModel)
              MetadataChip(label = "Resolution", value = creation.resolution)
              when (creation) {
                is LibraryCreation.ImageItem -> {
                  MetadataChip(label = "Aspect", value = creation.aspectRatio)
                }
                is LibraryCreation.VideoItem -> {
                  MetadataChip(label = "Duration", value = creation.formattedDuration)
                  MetadataChip(label = "Frame Rate", value = "${creation.fps} FPS")
                }
              }
              if (creation.isDemoSample) {
                MetadataChip(label = "Origin", value = "Local Demo Sample")
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))
      }

      // Bottom Action Dock
      Surface(
        color = StudioSurface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, StudioCardBorder, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Save / Download Primary Button
          Box(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                Brush.horizontalGradient(colors = listOf(StudioGold, StudioOrange)),
              )
              .clickable(enabled = !isSavingToDevice, onClick = onSaveToDevice)
              .padding(horizontal = 16.dp, vertical = 12.dp)
              .testTag("preview_save_button"),
            contentAlignment = Alignment.Center,
          ) {
            if (isSavingToDevice) {
              CircularProgressIndicator(
                color = StudioBlack,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
              )
            } else {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = if (creation.isSavedToDevice) Icons.Rounded.CheckCircle else Icons.Outlined.Download,
                  contentDescription = null,
                  tint = StudioBlack,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(
                    if (creation.isSavedToDevice) R.string.action_saved else R.string.action_save,
                  ),
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = StudioBlack,
                )
              }
            }
          }

          IconButton(
            onClick = onShare,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioCardBorder, RoundedCornerShape(14.dp))
              .testTag("preview_share_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = stringResource(R.string.action_share),
              tint = StudioGoldBright,
            )
          }

          IconButton(
            onClick = onDelete,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .background(StudioDanger.copy(alpha = 0.14f))
              .border(1.dp, StudioDanger.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
              .testTag("preview_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = stringResource(R.string.action_delete),
              tint = StudioDanger,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MetadataChip(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .background(StudioSurfaceElevated)
      .border(1.dp, StudioCardBorder, RoundedCornerShape(10.dp))
      .padding(horizontal = 10.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(5.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "$label:",
      style = MaterialTheme.typography.labelSmall,
      color = StudioTextSecondary,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = StudioTextPrimary,
    )
  }
}
