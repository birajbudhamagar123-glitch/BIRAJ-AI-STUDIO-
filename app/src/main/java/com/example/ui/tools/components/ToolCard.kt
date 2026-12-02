package com.example.ui.tools.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FilterHdr
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.HideImage
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VideoCameraBack
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CreativeToolSpec
import com.example.model.CreativeToolType
import com.example.model.ToolCategory
import com.example.model.ToolOutputType
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun CreativeToolCard(
  tool: CreativeToolSpec,
  onOpenTool: () -> Unit,
  onToggleFavorite: () -> Unit,
  isUnlocked: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val outputColor = when (tool.outputType) {
    ToolOutputType.VIDEO -> StudioBlueGlow
    ToolOutputType.AUDIO -> StudioOrange
    ToolOutputType.CODE -> StudioSuccess
    ToolOutputType.TEXT -> StudioPurpleGlow
    ToolOutputType.IMAGE -> StudioGoldBright
  }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
          colors = listOf(
            StudioPurpleGlow.copy(alpha = 0.55f),
            StudioGold.copy(alpha = 0.25f),
            StudioCardBorder,
          ),
        ),
        shape = RoundedCornerShape(22.dp),
      )
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = onOpenTool)
      .testTag("tool_card_${tool.number}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(1.06f)
          .padding(6.dp)
          .clip(RoundedCornerShape(16.dp)),
      ) {
        ToolThumbnailArtwork(
          toolType = tool.type,
          toolNumber = tool.number,
          category = tool.category,
          modifier = Modifier.fillMaxSize(),
        )

        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Black.copy(alpha = 0.18f),
                  Color.Transparent,
                  Color.Black.copy(alpha = 0.72f),
                ),
              ),
            ),
        )

        // Number badge (#1 .. #100) + Locked/Unlocked status badge
        Row(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(StudioBlack.copy(alpha = 0.82f))
              .border(1.dp, StudioGold.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
              .padding(horizontal = 7.dp, vertical = 3.dp),
          ) {
            Text(
              text = "#${tool.number}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = StudioGoldBright,
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(StudioBlack.copy(alpha = 0.82f))
              .border(
                1.dp,
                if (isUnlocked) StudioSuccess.copy(alpha = 0.65f) else StudioOrange.copy(alpha = 0.7f),
                RoundedCornerShape(8.dp),
              )
              .padding(horizontal = 6.dp, vertical = 3.dp),
          ) {
            Text(
              text = if (isUnlocked) "UNLOCKED" else "LOCKED",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (isUnlocked) StudioSuccess else StudioOrange,
            )
          }
        }

        // Favorite toggle button (48.dp touch target)
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .minimumInteractiveComponentSize()
            .testTag("favorite_tool_${tool.number}"),
        ) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(StudioBlack.copy(alpha = 0.72f))
              .border(
                1.dp,
                if (tool.isFavorite) StudioGoldBright else StudioCardBorder,
                CircleShape,
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (tool.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = if (tool.isFavorite) "Remove favorite" else "Favorite tool",
              tint = if (tool.isFavorite) StudioGoldBright else StudioTextSecondary,
              modifier = Modifier.size(16.dp),
            )
          }
        }

        // Bottom-left tool icon pill + Bottom-right Preview label
        Row(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth()
            .padding(8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(30.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(
                Brush.linearGradient(
                  colors = listOf(StudioPurpleGlow.copy(alpha = 0.82f), StudioBlack.copy(alpha = 0.85f)),
                ),
              )
              .border(1.dp, StudioGold.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = iconForTool(tool),
              contentDescription = null,
              tint = StudioGoldBright,
              modifier = Modifier.size(16.dp),
            )
          }

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(StudioBlack.copy(alpha = 0.8f))
              .border(1.dp, outputColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
              .padding(horizontal = 7.dp, vertical = 3.dp),
          ) {
            Text(
              text = "PREVIEW · ${tool.outputType.name}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = outputColor,
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 6.dp),
      ) {
        Text(
          text = tool.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = tool.shortDescription,
          style = MaterialTheme.typography.labelSmall,
          color = StudioTextSecondary,
          maxLines = 2,
          minLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 10.dp)
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(
            Brush.horizontalGradient(
              colors = listOf(StudioPurpleGlow.copy(alpha = 0.35f), StudioGold.copy(alpha = 0.25f)),
            ),
          )
          .border(
            1.dp,
            Brush.horizontalGradient(
              colors = listOf(StudioPurpleGlow.copy(alpha = 0.65f), StudioGold.copy(alpha = 0.7f)),
            ),
            RoundedCornerShape(12.dp),
          )
          .clickable(onClick = onOpenTool)
          .padding(horizontal = 12.dp, vertical = 10.dp)
          .testTag("open_tool_${tool.number}"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.tools_open_tool),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = StudioGoldBright,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

fun iconForTool(tool: CreativeToolSpec): ImageVector =
  when (tool.type) {
    CreativeToolType.AI_IMAGE_GENERATOR -> Icons.Outlined.Palette
    CreativeToolType.AI_VIDEO_GENERATOR -> Icons.Outlined.MovieCreation
    CreativeToolType.IMAGE_TO_VIDEO -> Icons.Outlined.VideoCameraBack
    CreativeToolType.AI_PHOTO_ENHANCER -> Icons.Outlined.AutoFixHigh
    CreativeToolType.BACKGROUND_REMOVER -> Icons.Outlined.HideImage
    CreativeToolType.BACKGROUND_CHANGER -> Icons.Outlined.FilterHdr
    CreativeToolType.PHOTO_RESTORATION -> Icons.Outlined.Restore
    CreativeToolType.AI_ANIME_MAKER -> Icons.Outlined.AutoAwesome
    CreativeToolType.AI_3D_ART_MAKER -> Icons.Outlined.ViewInAr
    CreativeToolType.AI_PORTRAIT_MAKER -> Icons.Outlined.Face
    else -> when (tool.category) {
      ToolCategory.IMAGE_DESIGN -> Icons.Outlined.Palette
      ToolCategory.PHOTO_EDIT -> Icons.Outlined.AutoFixHigh
      ToolCategory.VIDEO -> Icons.Outlined.MovieCreation
      ToolCategory.AUDIO -> Icons.Outlined.GraphicEq
      ToolCategory.WRITING_DOCS -> Icons.Outlined.Description
      ToolCategory.CODE_DEV -> Icons.Outlined.Code
      ToolCategory.STUDY_PLANNER -> Icons.Outlined.School
      ToolCategory.BUSINESS_SMART -> Icons.Outlined.BusinessCenter
      else -> Icons.Outlined.AutoAwesome
    }
  }
