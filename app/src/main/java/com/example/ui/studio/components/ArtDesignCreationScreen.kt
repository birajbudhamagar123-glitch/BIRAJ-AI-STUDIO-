package com.example.ui.studio.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.DemoGeneratedPreview
import com.example.model.QuickStyleCategory
import com.example.model.StudioCatalog
import com.example.model.StudioModelOption
import com.example.ui.studio.ArtDesignUiState
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun ArtDesignCreationScreen(
  state: ArtDesignUiState,
  onBack: () -> Unit,
  onPromptChange: (String) -> Unit,
  onSelectModel: (StudioModelOption) -> Unit,
  onSelectAspectRatio: (String) -> Unit,
  onSelectStyle: (String) -> Unit,
  onSelectQuality: (String) -> Unit,
  onSelectCount: (Int) -> Unit,
  onGenerateClick: () -> Unit,
  onOpenPreviewModal: (DemoGeneratedPreview) -> Unit,
  onClosePreviewModal: () -> Unit,
) {
  BackHandler(onBack = onBack)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(StudioBlack)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              StudioOrange.copy(alpha = 0.14f),
              StudioPurpleGlow.copy(alpha = 0.12f),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.5f, size.height * 0.35f),
            radius = size.maxDimension * 0.72f,
          ),
          radius = size.maxDimension * 0.72f,
          center = Offset(size.width * 0.5f, size.height * 0.35f),
        )
      }
      .statusBarsPadding()
      .navigationBarsPadding()
      .testTag("art_design_screen"),
  ) {
    // Top Header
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
          .testTag("art_design_back"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          tint = StudioTextPrimary,
        )
      }

      Text(
        text = stringResource(R.string.studio_art_design_title),
        style = MaterialTheme.typography.titleLarge,
        color = StudioTextPrimary,
      )

      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(StudioSurfaceElevated)
          .border(1.dp, StudioGold.copy(alpha = 0.45f), RoundedCornerShape(50))
          .padding(horizontal = 10.dp, vertical = 5.dp),
      ) {
        Text(
          text = "DEMO",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioGoldBright,
        )
      }
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(bottom = 24.dp),
    ) {
      // Prompt Box ("Describe your image")
      Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        OutlinedTextField(
          value = state.prompt,
          onValueChange = onPromptChange,
          label = { Text(stringResource(R.string.studio_describe_image)) },
          minLines = 3,
          maxLines = 4,
          trailingIcon = {
            Icon(
              imageVector = Icons.Outlined.Tune,
              contentDescription = null,
              tint = StudioGold,
            )
          },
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
            .testTag("art_design_prompt_input"),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Model Selector Row
      Text(
        text = stringResource(R.string.studio_model_label),
        style = MaterialTheme.typography.titleMedium,
        color = StudioTextPrimary,
        modifier = Modifier.padding(horizontal = 20.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))

      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(StudioCatalog.models, key = { it.id }) { model ->
          val isSelected = model.id == state.selectedModel.id
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioSurface,
            modifier = Modifier
              .width(126.dp)
              .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                brush = if (isSelected) {
                  Brush.linearGradient(colors = listOf(StudioGoldBright, StudioOrange))
                } else {
                  Brush.linearGradient(colors = listOf(StudioCardBorder, StudioCardBorder))
                },
                shape = RoundedCornerShape(16.dp),
              )
              .clip(RoundedCornerShape(16.dp))
              .clickable { onSelectModel(model) }
              .testTag("model_card_${model.id}"),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(112.dp),
            ) {
              StudioThumbnailArtwork(
                kind = model.thumbnailKind,
                contentDescription = model.name,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)),
                    ),
                  ),
              )
              if (isSelected) {
                Box(
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(StudioGoldBright),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = StudioBlack,
                    modifier = Modifier.size(14.dp),
                  )
                }
              }
              Column(
                modifier = Modifier
                  .align(Alignment.BottomStart)
                  .padding(10.dp),
              ) {
                Text(
                  text = model.name,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = StudioTextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = model.version,
                  style = MaterialTheme.typography.labelSmall,
                  color = StudioTextSecondary,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Settings Chips Row (Aspect ratio, Style, Quality, Images)
      Text(
        text = stringResource(R.string.studio_settings_label),
        style = MaterialTheme.typography.titleMedium,
        color = StudioTextPrimary,
        modifier = Modifier.padding(horizontal = 20.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SettingDropdownChip(
          label = "Ratio",
          value = state.aspectRatio,
          options = listOf("16:9", "3:4", "1:1", "9:16"),
          onSelect = onSelectAspectRatio,
          modifier = Modifier.weight(1f),
        )
        SettingDropdownChip(
          label = "Style",
          value = state.selectedStyleName,
          options = QuickStyleCategory.entries.map { it.label },
          onSelect = onSelectStyle,
          modifier = Modifier.weight(1f),
        )
        SettingDropdownChip(
          label = "Quality",
          value = state.quality,
          options = listOf("High", "Ultra"),
          onSelect = onSelectQuality,
          modifier = Modifier.weight(1f),
        )
        SettingDropdownChip(
          label = "Images",
          value = state.imageCount.toString(),
          options = listOf("2", "4"),
          onSelect = { onSelectCount(it.toIntOrNull() ?: 4) },
          modifier = Modifier.weight(0.85f),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Generate Images CTA
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .heightIn(min = 52.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(
            Brush.horizontalGradient(colors = listOf(StudioGoldBright, StudioGold, StudioOrange)),
          )
          .clickable(enabled = !state.isGenerating, onClick = onGenerateClick)
          .padding(vertical = 14.dp)
          .testTag("generate_images_button"),
        contentAlignment = Alignment.Center,
      ) {
        if (state.isGenerating) {
          CircularProgressIndicator(
            color = StudioBlack,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(20.dp),
          )
        } else {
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
              text = stringResource(R.string.studio_generate_images),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = StudioBlack,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      // Generated Demo Previews Section
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.studio_generated_label),
          style = MaterialTheme.typography.titleMedium,
          color = StudioTextPrimary,
        )
        Text(
          text = stringResource(R.string.studio_demo_preview_notice),
          style = MaterialTheme.typography.labelSmall,
          color = StudioTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(start = 12.dp),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // 2-column grid of demo previews (rendered cleanly inside scrollable column)
      val rows = state.generatedPreviews.chunked(2)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        rows.forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            rowItems.forEach { item ->
              Box(
                modifier = Modifier
                  .weight(1f)
                  .aspectRatio(1.25f)
                  .clip(RoundedCornerShape(16.dp))
                  .border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp))
                  .clickable { onOpenPreviewModal(item) }
                  .testTag("generated_demo_preview_${item.id}"),
              ) {
                StudioThumbnailArtwork(
                  kind = item.thumbnailKind,
                  contentDescription = item.title,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StudioBlack.copy(alpha = 0.72f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                  Text(
                    text = "DEMO",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioGoldBright,
                  )
                }
              }
            }
            if (rowItems.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }

  state.previewModalItem?.let { item ->
    Dialog(
      onDismissRequest = onClosePreviewModal,
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(StudioBlack.copy(alpha = 0.96f))
          .padding(20.dp),
      ) {
        IconButton(
          onClick = onClosePreviewModal,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .statusBarsPadding()
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(StudioSurfaceElevated),
        ) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = "Close preview",
            tint = StudioTextPrimary,
          )
        }

        Column(
          modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(1f)
              .clip(RoundedCornerShape(24.dp))
              .border(
                1.dp,
                Brush.linearGradient(colors = listOf(StudioPurpleGlow, StudioBlueGlow, StudioGold)),
                RoundedCornerShape(24.dp),
              ),
          ) {
            StudioThumbnailArtwork(
              kind = item.thumbnailKind,
              contentDescription = item.title,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = "${item.title} · ${item.modelName} · ${item.aspectRatio}",
            style = MaterialTheme.typography.titleMedium,
            color = StudioGoldBright,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.studio_demo_preview_notice),
            style = MaterialTheme.typography.bodyMedium,
            color = StudioTextSecondary,
          )
        }
      }
    }
  }
}

@Composable
private fun SettingDropdownChip(
  label: String,
  value: String,
  options: List<String>,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = StudioSurface,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .border(1.dp, StudioCardBorder, RoundedCornerShape(14.dp))
        .clip(RoundedCornerShape(14.dp))
        .clickable { expanded = true },
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = StudioTextSecondary,
          maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = StudioTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = StudioGold,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.background(StudioSurfaceElevated),
    ) {
      options.forEach { option ->
        DropdownMenuItem(
          text = {
            Text(
              text = option,
              style = MaterialTheme.typography.bodyMedium,
              color = if (option == value) StudioGoldBright else StudioTextPrimary,
            )
          },
          onClick = {
            expanded = false
            onSelect(option)
          },
        )
      }
    }
  }
}
