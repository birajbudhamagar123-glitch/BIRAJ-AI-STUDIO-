package com.example.ui.tools.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CreativeToolSpec
import com.example.model.TokenCatalog
import com.example.model.ToolEntitlementEvaluator
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.tools.ToolsUiState
import kotlin.math.roundToInt

private val SupportedLanguages = listOf("English", "Spanish", "French", "Hindi", "Nepali", "Japanese")
private val SupportedVoices = listOf("Warm Studio", "Crisp Narrator", "Energetic Host", "Deep Cinema")
private val CodeActions = listOf("Generate", "Explain", "Fix")

@Composable
fun ToolDetailScreen(
  tool: CreativeToolSpec,
  uiState: ToolsUiState,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onImagePicked: (Uri) -> Unit,
  onMultipleImagesPicked: (List<Uri>) -> Unit,
  onVideoPicked: (Uri) -> Unit,
  onAudioPicked: (Uri) -> Unit,
  onDocumentPicked: (Uri) -> Unit,
  onClearMedia: () -> Unit,
  onPromptChanged: (String) -> Unit,
  onSamplePromptClick: (String) -> Unit,
  onIntensityChanged: (Float) -> Unit,
  onLanguageSelected: (String) -> Unit,
  onVoiceSelected: (String) -> Unit,
  onCodeActionSelected: (String) -> Unit,
  onQuizOptionSelected: (Int, Int) -> Unit,
  onToggleFlashcard: (Int) -> Unit,
  onSelectPlannerDay: (Int) -> Unit,
  onDismissError: () -> Unit,
  onGenerate: () -> Unit,
  onCopyResult: () -> Unit,
  onDownloadResult: () -> Unit,
  onExportPdf: () -> Unit,
  onSaveToLibrary: () -> Unit,
  onOpenTokenMenu: () -> Unit = {},
  onOpenToolAccessMenu: () -> Unit = {},
) {
  BackHandler(onBack = onBack)

  val singleImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) onImagePicked(uri)
  }
  val multiImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(6)) { uris ->
    if (uris.isNotEmpty()) onMultipleImagesPicked(uris)
  }
  val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) onVideoPicked(uri)
  }
  val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) onAudioPicked(uri)
  }
  val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) onDocumentPicked(uri)
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(StudioBlack)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(StudioPurpleGlow.copy(alpha = 0.24f), StudioBlueGlow.copy(alpha = 0.1f), Color.Transparent),
            center = Offset(size.width * 0.18f, size.height * 0.1f),
            radius = size.maxDimension * 0.6f,
          ),
          radius = size.maxDimension * 0.6f,
          center = Offset(size.width * 0.18f, size.height * 0.1f),
        )
      }
      .statusBarsPadding()
      .navigationBarsPadding()
      .testTag("tool_detail_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 760.dp)
        .fillMaxSize(),
    ) {
      // Top Navigation Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(StudioSurfaceElevated)
            .border(1.dp, StudioCardBorder, CircleShape)
            .testTag("tool_detail_back"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            tint = StudioTextPrimary,
          )
        }

        Text(
          text = "#${tool.number} ${tool.title}",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = StudioTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 10.dp),
        )

        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("tool_detail_favorite"),
        ) {
          Icon(
            imageVector = if (tool.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (tool.isFavorite) "Remove favorite" else "Favorite tool",
            tint = if (tool.isFavorite) StudioGoldBright else StudioTextSecondary,
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(StudioSurfaceElevated)
            .border(
              1.dp,
              if (uiState.isRealAiConfigured) StudioSuccess.copy(alpha = 0.55f) else StudioGold.copy(alpha = 0.5f),
              RoundedCornerShape(50),
            )
            .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
          Text(
            text = if (uiState.isRealAiConfigured) "LIVE AI" else stringResource(R.string.tools_demo_badge),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (uiState.isRealAiConfigured) StudioSuccess else StudioGoldBright,
          )
        }
      }

      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Hero Card
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = StudioSurface,
          modifier = Modifier
            .fillMaxWidth()
            .border(
              1.dp,
              Brush.horizontalGradient(colors = listOf(StudioPurpleGlow.copy(alpha = 0.6f), StudioGold.copy(alpha = 0.5f))),
              RoundedCornerShape(22.dp),
            ),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp)),
            ) {
              ToolThumbnailArtwork(
                toolType = tool.type,
                toolNumber = tool.number,
                category = tool.category,
                modifier = Modifier.fillMaxSize(),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = tool.category.label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = StudioGoldBright,
              )
              Text(
                text = tool.shortDescription,
                style = MaterialTheme.typography.titleMedium,
                color = StudioTextPrimary,
              )
              Spacer(modifier = Modifier.height(3.dp))
              Text(
                text = tool.detailSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = StudioTextSecondary,
              )
            }
          }
        }

        // Token Cost & Tool Access Status Row
        val isToolUnlocked = tool.number in uiState.unlockedToolNumbers
        val toolTokenCost = ToolEntitlementEvaluator.tokenCostForTool(tool)
        val balText = TokenCatalog.formatTokenCount(uiState.availableTokens, uiState.hasUnlimitedTokens)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = StudioSurface,
            modifier = Modifier
              .weight(1f)
              .border(
                1.dp,
                if (isToolUnlocked) StudioSuccess.copy(alpha = 0.55f) else StudioOrange.copy(alpha = 0.7f),
                RoundedCornerShape(14.dp),
              )
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onOpenToolAccessMenu),
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = if (isToolUnlocked) "ACCESS: UNLOCKED" else "ACCESS: LOCKED",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isToolUnlocked) StudioSuccess else StudioOrange,
              )
              Text(
                text = if (isToolUnlocked) "Included in active plan" else "Tap to unlock in Tool Store",
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextSecondary,
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = StudioSurface,
            modifier = Modifier
              .weight(1f)
              .border(1.dp, StudioGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onOpenTokenMenu),
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = "COST: $toolTokenCost Tokens",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = StudioGoldBright,
              )
              Text(
                text = "Balance: $balText",
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextSecondary,
              )
            }
          }
        }

        // Media & Document Upload Pickers
        if (tool.requiresImageUpload || tool.allowsOptionalImageUpload || tool.allowsMultipleImages) {
          MediaUploadCard(
            title = if (tool.allowsMultipleImages) "Upload Photos (Multi-select)"
            else if (tool.requiresImageUpload) stringResource(R.string.tools_upload_image)
            else stringResource(R.string.tools_upload_image_optional),
            subtitle = if (uiState.uploadedMultipleImageUris.size > 1) {
              "${uiState.uploadedMultipleImageUris.size} photos selected"
            } else if (uiState.uploadedImageUri != null) {
              "Source Photo Ready"
            } else {
              stringResource(R.string.tools_upload_hint)
            },
            icon = Icons.Outlined.AddPhotoAlternate,
            previewImageUri = uiState.uploadedImageUri,
            hasAttachment = uiState.uploadedImageUri != null || uiState.uploadedMultipleImageUris.isNotEmpty(),
            onPickClick = {
              if (tool.allowsMultipleImages) {
                multiImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              } else {
                singleImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              }
            },
            onClear = onClearMedia,
            testTag = "tool_upload_image_button",
          )
        }

        if (tool.requiresVideoUpload || tool.allowsOptionalVideoUpload) {
          MediaUploadCard(
            title = if (tool.requiresVideoUpload) "Upload Source Video" else "Upload Video (Optional)",
            subtitle = if (uiState.uploadedVideoUri != null) "Video clip attached" else "Tap to pick a video clip",
            icon = Icons.Outlined.VideoLibrary,
            previewImageUri = null,
            hasAttachment = uiState.uploadedVideoUri != null,
            onPickClick = {
              videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
            },
            onClear = onClearMedia,
            testTag = "tool_upload_video_button",
          )
        }

        if (tool.requiresAudioUpload || tool.allowsOptionalAudioUpload) {
          MediaUploadCard(
            title = if (tool.requiresAudioUpload) "Upload Source Audio" else "Upload Audio (Optional)",
            subtitle = if (uiState.uploadedAudioUri != null) "Audio file ready" else "Tap to choose audio file",
            icon = Icons.Outlined.AudioFile,
            previewImageUri = null,
            hasAttachment = uiState.uploadedAudioUri != null,
            onPickClick = { audioPicker.launch(arrayOf("audio/*")) },
            onClear = onClearMedia,
            testTag = "tool_upload_audio_button",
          )
        }

        if (tool.allowsDocumentUpload) {
          MediaUploadCard(
            title = "Attach PDF or Text Document (Optional)",
            subtitle = uiState.uploadedDocumentSummary ?: "Tap to inspect PDF or text notes",
            icon = Icons.Outlined.Description,
            previewImageUri = null,
            hasAttachment = uiState.uploadedDocumentUri != null,
            onPickClick = { docPicker.launch(arrayOf("application/pdf", "text/*")) },
            onClear = onClearMedia,
            testTag = "tool_upload_document_button",
          )
        }

        // Editing Intensity Slider
        if (tool.supportsEditingSliders) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioSurface,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
          ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Intensity & Polish", style = MaterialTheme.typography.labelMedium, color = StudioTextPrimary)
                Text("${(uiState.intensitySlider * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = StudioGoldBright)
              }
              Slider(
                value = uiState.intensitySlider,
                onValueChange = onIntensityChanged,
                colors = SliderDefaults.colors(
                  thumbColor = StudioGoldBright,
                  activeTrackColor = StudioGold,
                  inactiveTrackColor = StudioSurfaceHighlight,
                  activeTickColor = Color.Transparent,
                  inactiveTickColor = Color.Transparent,
                ),
                modifier = Modifier.testTag("tool_intensity_slider"),
              )
            }
          }
        }

        // Language / Voice / Code Action Chip Selectors
        if (tool.supportsLanguageSelection) {
          ChipSelectorRow("Target Language", SupportedLanguages, uiState.selectedLanguage, onLanguageSelected)
        }
        if (tool.supportsVoiceSelection) {
          ChipSelectorRow("Voice Profile", SupportedVoices, uiState.selectedVoice, onVoiceSelected)
        }
        if (tool.supportsCodeActions) {
          ChipSelectorRow("Code Action", CodeActions, uiState.selectedCodeAction, onCodeActionSelected)
        }

        // Prompt Input
        if (tool.requiresPrompt || tool.samplePrompts.isNotEmpty() || tool.supportsBeforeAfter) {
          OutlinedTextField(
            value = uiState.promptInput,
            onValueChange = onPromptChanged,
            label = { Text(tool.promptLabel) },
            placeholder = { Text(tool.promptPlaceholder) },
            minLines = 3,
            maxLines = 5,
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = StudioSurface,
              unfocusedContainerColor = StudioSurface,
              focusedBorderColor = StudioGold,
              unfocusedBorderColor = StudioCardBorder,
              focusedLabelColor = StudioGoldBright,
              unfocusedLabelColor = StudioTextSecondary,
              focusedTextColor = StudioTextPrimary,
              unfocusedTextColor = StudioTextPrimary,
              cursorColor = StudioGold,
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("tool_prompt_input"),
          )

          if (tool.samplePrompts.isNotEmpty()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              tool.samplePrompts.forEach { sample ->
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(StudioSurfaceElevated)
                    .border(1.dp, StudioPurpleGlow.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .clickable { onSamplePromptClick(sample) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                  Text(
                    text = sample,
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        // Error State Banner
        uiState.errorMessage?.let { errorMsg ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = StudioDanger.copy(alpha = 0.14f),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, StudioDanger.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
              .clickable(onClick = onDismissError),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = errorMsg,
                style = MaterialTheme.typography.bodyMedium,
                color = StudioDanger,
                modifier = Modifier.weight(1f),
              )
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Dismiss error",
                tint = StudioDanger,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        // Primary CTA Button
        val ctaLabel = if (tool.supportsCodeActions) uiState.selectedCodeAction else tool.generateButtonLabel
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(colors = listOf(StudioGoldBright, StudioGold, StudioOrange)))
            .clickable(enabled = !uiState.isGenerating, onClick = onGenerate)
            .padding(vertical = 14.dp)
            .testTag("tool_generate_button"),
          contentAlignment = Alignment.Center,
        ) {
          if (uiState.isGenerating) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              CircularProgressIndicator(color = StudioBlack, strokeWidth = 2.5.dp, modifier = Modifier.size(18.dp))
              Text(
                text = stringResource(R.string.tools_generating),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = StudioBlack,
              )
            }
          } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(19.dp))
              Text(
                text = ctaLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = StudioBlack,
              )
            }
          }
        }

        // Loading Progress Card
        if (uiState.isGenerating) {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = StudioSurface,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, Brush.horizontalGradient(listOf(StudioPurpleGlow, StudioGold)), RoundedCornerShape(22.dp))
              .testTag("tool_loading_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(stringResource(R.string.tools_generating), style = MaterialTheme.typography.titleSmall, color = StudioTextPrimary)
              LinearProgressIndicator(
                progress = { uiState.generationProgress },
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                color = StudioGoldBright,
                trackColor = StudioSurfaceElevated,
              )
            }
          }
        }

        // Result Card
        uiState.generatedResult?.let { result ->
          if (!uiState.isGenerating) {
            ToolResultPreviewCard(
              tool = tool,
              result = result,
              uiState = uiState,
              onQuizOptionSelected = onQuizOptionSelected,
              onToggleFlashcard = onToggleFlashcard,
              onSelectPlannerDay = onSelectPlannerDay,
              onCopyResult = onCopyResult,
              onDownloadResult = onDownloadResult,
              onExportPdf = onExportPdf,
              onSaveToLibrary = onSaveToLibrary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MediaUploadCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  previewImageUri: String?,
  hasAttachment: Boolean,
  onPickClick: () -> Unit,
  onClear: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        Brush.linearGradient(colors = listOf(StudioPurpleGlow.copy(alpha = 0.6f), StudioGold.copy(alpha = 0.45f))),
        RoundedCornerShape(18.dp),
      )
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onPickClick)
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (!previewImageUri.isNullOrBlank()) {
        AsyncImage(
          model = previewImageUri,
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)),
        )
      } else {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(colors = listOf(StudioPurpleGlow, StudioBlueGlow))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(imageVector = icon, contentDescription = null, tint = Color.White)
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = if (hasAttachment) StudioGoldBright else StudioTextPrimary,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = StudioTextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (hasAttachment) {
        IconButton(onClick = onClear, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(imageVector = Icons.Outlined.Close, contentDescription = "Clear attachment", tint = StudioTextSecondary)
        }
      }
    }
  }
}

@Composable
private fun ChipSelectorRow(
  label: String,
  options: List<String>,
  selected: String,
  onSelect: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(text = label, style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      options.forEach { option ->
        val isSelected = option == selected
        Box(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(if (isSelected) StudioGoldBright else StudioSurfaceElevated)
            .border(1.dp, if (isSelected) StudioGold else StudioCardBorder, RoundedCornerShape(50))
            .clickable { onSelect(option) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = option,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (isSelected) StudioBlack else StudioTextPrimary,
          )
        }
      }
    }
  }
}
