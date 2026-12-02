package com.example.ui.tools.components

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CreativeToolSpec
import com.example.model.CreativeToolType
import com.example.model.ToolOutputType
import com.example.model.resolveStudioDrawable
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.tools.ToolGeneratedResult
import com.example.ui.tools.ToolsUiState
import kotlinx.coroutines.delay

@Composable
fun ToolResultPreviewCard(
  tool: CreativeToolSpec,
  result: ToolGeneratedResult,
  uiState: ToolsUiState,
  onQuizOptionSelected: (Int, Int) -> Unit,
  onToggleFlashcard: (Int) -> Unit,
  onSelectPlannerDay: (Int) -> Unit,
  onCopyResult: () -> Unit,
  onDownloadResult: () -> Unit,
  onExportPdf: () -> Unit,
  onSaveToLibrary: () -> Unit,
) {
  var isPlaying by remember(result.id) { mutableStateOf(false) }
  var videoProgress by remember(result.id) { mutableFloatStateOf(0f) }

  if (result.outputType == ToolOutputType.VIDEO && isPlaying) {
    LaunchedEffect(result.id, isPlaying) {
      while (isPlaying) {
        delay(80)
        videoProgress = if (videoProgress >= 1f) 0f else videoProgress + 0.015f
      }
    }
  }

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = 1.5.dp,
        brush = Brush.linearGradient(colors = listOf(StudioPurpleGlow, StudioGoldBright)),
        shape = RoundedCornerShape(24.dp),
      )
      .testTag("tool_result_preview_card"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.tools_result_preview),
          style = MaterialTheme.typography.titleMedium,
          color = StudioTextPrimary,
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(StudioSurfaceElevated)
            .border(1.dp, StudioGold.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 3.dp),
        ) {
          Text(
            text = if (result.isDemoModeResult) "DEMO PREVIEW" else "AI OUTPUT",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
        }
      }

      when {
        result.qrPayload != null -> {
          QrCodePreviewCard(payload = result.qrPayload)
        }

        result.outputType == ToolOutputType.CODE -> {
          CodeStudioViewer(
            code = result.payload.codeOutput,
            language = result.payload.codeLanguage,
          )
        }

        result.outputType == ToolOutputType.AUDIO -> {
          AudioStudioPlayerCard(
            title = result.toolTitle,
            transcript = result.payload.audioTranscript,
            spokenText = result.promptUsed,
            languageLabel = uiState.selectedLanguage,
            voiceLabel = uiState.selectedVoice,
          )
        }

        result.payload.quizQuestions.isNotEmpty() -> {
          InteractiveQuizView(
            questions = result.payload.quizQuestions,
            selections = uiState.quizSelections,
            onSelectOption = onQuizOptionSelected,
          )
        }

        result.payload.flashcards.isNotEmpty() -> {
          FlipFlashcardsView(
            flashcards = result.payload.flashcards,
            flippedIndices = uiState.flippedFlashcards,
            onToggleFlip = onToggleFlashcard,
          )
        }

        result.payload.mindMapBranches.isNotEmpty() -> {
          MindMapView(branches = result.payload.mindMapBranches)
        }

        result.payload.plannerSlots.isNotEmpty() -> {
          PlannerScheduleView(
            slots = result.payload.plannerSlots,
            selectedDayIndex = uiState.selectedPlannerDay,
            onSelectDay = onSelectPlannerDay,
          )
        }

        tool.type == CreativeToolType.AI_CHAT_ASSISTANT -> {
          ChatAssistantThread(messages = uiState.chatMessages)
        }

        result.outputType == ToolOutputType.TEXT -> {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
          ) {
            Text(
              text = result.payload.textOutput,
              style = MaterialTheme.typography.bodyMedium,
              color = StudioTextPrimary,
              modifier = Modifier.padding(14.dp),
            )
          }
        }

        tool.supportsBeforeAfter -> {
          BeforeAfterComparisonPreview(
            sourceImageUri = result.sourceImageUri,
            demoDrawableName = result.demoDrawableName,
            contentDescription = result.toolTitle,
          )
        }

        else -> {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(if (result.outputType == ToolOutputType.VIDEO) 16f / 9f else 4f / 3f)
              .clip(RoundedCornerShape(18.dp))
              .then(
                if (result.outputType == ToolOutputType.VIDEO) {
                  Modifier.clickable { isPlaying = !isPlaying }
                } else {
                  Modifier
                },
              ),
          ) {
            if (!result.sourceImageUri.isNullOrBlank()) {
              AsyncImage(
                model = result.sourceImageUri,
                contentDescription = result.toolTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              val resId = resolveStudioDrawable(result.demoDrawableName)
              if (resId != null) {
                Image(
                  painter = painterResource(id = resId),
                  contentDescription = result.toolTitle,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
              } else {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(StudioPurpleGlow, StudioOrange))),
                )
              }
            }

            if (result.outputType == ToolOutputType.VIDEO) {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(Color.Black.copy(alpha = 0.28f)),
              )
              Box(
                modifier = Modifier
                  .align(Alignment.Center)
                  .size(54.dp)
                  .clip(CircleShape)
                  .background(Brush.linearGradient(listOf(StudioGold, StudioOrange))),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                  contentDescription = "Play video preview",
                  tint = StudioBlack,
                  modifier = Modifier.size(30.dp),
                )
              }
              LinearProgressIndicator(
                progress = { videoProgress },
                modifier = Modifier
                  .align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .height(4.dp),
                color = StudioGoldBright,
                trackColor = Color.White.copy(alpha = 0.25f),
              )
            }
          }
        }
      }

      if (result.outputType == ToolOutputType.IMAGE || result.outputType == ToolOutputType.VIDEO) {
        Text(
          text = result.promptUsed,
          style = MaterialTheme.typography.bodyMedium,
          color = StudioTextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      // Secondary action buttons: Copy / Download / Export PDF
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (result.outputType != ToolOutputType.IMAGE && result.outputType != ToolOutputType.VIDEO) {
          SecondaryResultButton(
            label = stringResource(R.string.tools_copy),
            icon = Icons.Outlined.ContentCopy,
            onClick = onCopyResult,
            modifier = Modifier
              .weight(1f)
              .testTag("tool_copy_button"),
          )
        }
        SecondaryResultButton(
          label = stringResource(R.string.tools_download),
          icon = Icons.Outlined.Download,
          onClick = onDownloadResult,
          modifier = Modifier
            .weight(1f)
            .testTag("tool_download_button"),
        )
        if (tool.supportsPdfExport) {
          SecondaryResultButton(
            label = stringResource(R.string.tools_export_pdf),
            icon = Icons.Outlined.PictureAsPdf,
            onClick = onExportPdf,
            modifier = Modifier
              .weight(1f)
              .testTag("tool_export_pdf_button"),
          )
        }
      }

      // Save to Library CTA
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(
            if (uiState.isSavedToLibrary) {
              Brush.horizontalGradient(listOf(StudioSuccess.copy(alpha = 0.25f), StudioSuccess.copy(alpha = 0.2f)))
            } else {
              Brush.horizontalGradient(listOf(StudioPurpleGlow, StudioGold))
            },
          )
          .border(
            1.dp,
            if (uiState.isSavedToLibrary) StudioSuccess.copy(alpha = 0.7f) else Color.Transparent,
            RoundedCornerShape(14.dp),
          )
          .clickable(
            enabled = !uiState.isSavingToLibrary && !uiState.isSavedToLibrary,
            onClick = onSaveToLibrary,
          )
          .padding(vertical = 12.dp)
          .testTag("tool_save_to_library_button"),
        contentAlignment = Alignment.Center,
      ) {
        if (uiState.isSavingToLibrary) {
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
              imageVector = if (uiState.isSavedToLibrary) Icons.Rounded.BookmarkAdded else Icons.Outlined.BookmarkAdd,
              contentDescription = null,
              tint = if (uiState.isSavedToLibrary) StudioSuccess else StudioBlack,
              modifier = Modifier.size(19.dp),
            )
            Text(
              text = stringResource(
                if (uiState.isSavedToLibrary) R.string.tools_saved_to_library else R.string.tools_save_to_library,
              ),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = if (uiState.isSavedToLibrary) StudioSuccess else StudioBlack,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SecondaryResultButton(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(StudioSurfaceElevated)
      .border(1.dp, StudioBlueGlow.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = StudioGoldBright,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = StudioTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
