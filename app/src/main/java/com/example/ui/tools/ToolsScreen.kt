package com.example.ui.tools

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.CreativeToolSpec
import com.example.model.ToolCategory
import com.example.ui.commerce.CommerceUiState
import com.example.ui.commerce.ToolsCommerceQuickPills
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.tools.components.CreativeToolCard
import com.example.ui.tools.components.ToolDetailScreen

@Composable
fun ToolsScreen(
  viewModel: ToolsViewModel = viewModel(),
  commerceState: CommerceUiState? = null,
  onOpenTokenMenu: () -> Unit = {},
  onOpenToolAccessMenu: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.effects.collect { effect ->
      when (effect) {
        is ToolsEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
      }
    }
  }

  Scaffold(
    containerColor = StudioBlack,
    snackbarHost = {
      SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = StudioSurfaceElevated,
          contentColor = StudioTextPrimary,
          actionColor = StudioGoldBright,
          shape = RoundedCornerShape(14.dp),
        )
      }
    },
  ) { innerPadding ->
    val activeTool = uiState.selectedTool
    AnimatedContent(
      targetState = activeTool?.type?.name ?: "tools_grid",
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      modifier = Modifier
        .fillMaxSize()
        .padding(bottom = innerPadding.calculateBottomPadding()),
      label = "toolsNavigation",
    ) { route ->
      if (route != "tools_grid" && activeTool != null) {
        ToolDetailScreen(
          tool = activeTool,
          uiState = uiState,
          onBack = viewModel::closeTool,
          onToggleFavorite = { viewModel.toggleFavorite(activeTool.number) },
          onImagePicked = viewModel::onImageUploaded,
          onMultipleImagesPicked = viewModel::onMultipleImagesUploaded,
          onVideoPicked = viewModel::onVideoUploaded,
          onAudioPicked = viewModel::onAudioUploaded,
          onDocumentPicked = viewModel::onDocumentUploaded,
          onClearMedia = viewModel::clearUploadedMedia,
          onPromptChanged = viewModel::onPromptChanged,
          onSamplePromptClick = viewModel::applySamplePrompt,
          onIntensityChanged = viewModel::onIntensityChanged,
          onLanguageSelected = viewModel::onLanguageSelected,
          onVoiceSelected = viewModel::onVoiceSelected,
          onCodeActionSelected = viewModel::onCodeActionSelected,
          onQuizOptionSelected = viewModel::onQuizOptionSelected,
          onToggleFlashcard = viewModel::onToggleFlashcard,
          onSelectPlannerDay = viewModel::onSelectPlannerDay,
          onDismissError = viewModel::dismissError,
          onGenerate = viewModel::generate,
          onCopyResult = viewModel::copyGeneratedText,
          onDownloadResult = viewModel::downloadResult,
          onExportPdf = viewModel::exportPdf,
          onSaveToLibrary = viewModel::saveResultToLibrary,
          onOpenTokenMenu = onOpenTokenMenu,
          onOpenToolAccessMenu = onOpenToolAccessMenu,
        )
      } else {
        ToolsGridContent(
          tools = uiState.filteredTools,
          totalCount = uiState.allTools.size,
          favoritesCount = uiState.favoriteNumbers.size,
          searchQuery = uiState.searchQuery,
          selectedCategory = uiState.selectedCategory,
          isRealAiConfigured = uiState.isRealAiConfigured,
          unlockedToolNumbers = uiState.unlockedToolNumbers,
          commerceState = commerceState,
          onSearchQueryChanged = viewModel::onSearchQueryChanged,
          onSelectCategory = viewModel::onSelectCategory,
          onResetFilters = viewModel::resetFilters,
          onOpenTool = viewModel::openTool,
          onToggleFavorite = viewModel::toggleFavorite,
          onOpenTokenMenu = onOpenTokenMenu,
          onOpenToolAccessMenu = onOpenToolAccessMenu,
        )
      }
    }
  }
}

@Composable
private fun ToolsGridContent(
  tools: List<CreativeToolSpec>,
  totalCount: Int,
  favoritesCount: Int,
  searchQuery: String,
  selectedCategory: ToolCategory,
  isRealAiConfigured: Boolean,
  unlockedToolNumbers: Set<Int>,
  commerceState: CommerceUiState?,
  onSearchQueryChanged: (String) -> Unit,
  onSelectCategory: (ToolCategory) -> Unit,
  onResetFilters: () -> Unit,
  onOpenTool: (CreativeToolSpec) -> Unit,
  onToggleFavorite: (Int) -> Unit,
  onOpenTokenMenu: () -> Unit,
  onOpenToolAccessMenu: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(StudioBlack)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(StudioPurpleGlow.copy(alpha = 0.24f), StudioGold.copy(alpha = 0.08f), Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.08f),
            radius = size.maxDimension * 0.6f,
          ),
          radius = size.maxDimension * 0.6f,
          center = Offset(size.width * 0.85f, size.height * 0.08f),
        )
      }
      .statusBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      val gridColumns = when {
        maxWidth >= 840.dp -> 4
        maxWidth >= 600.dp -> 3
        else -> 2
      }

      LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        modifier = Modifier
          .widthIn(max = 960.dp)
          .fillMaxSize()
          .testTag("tools_grid"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item(key = "tools_header", span = { GridItemSpan(maxLineSpan) }) {
          Column(modifier = Modifier.fillMaxWidth()) {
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
                    .background(Brush.linearGradient(colors = listOf(StudioGoldBright, StudioOrange))),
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

              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(50))
                  .background(StudioSurfaceElevated)
                  .border(1.dp, StudioPurpleGlow.copy(alpha = 0.55f), RoundedCornerShape(50))
                  .padding(horizontal = 10.dp, vertical = 4.dp),
              ) {
                Text(
                  text = "$totalCount TOOLS",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = StudioGoldBright,
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = stringResource(R.string.tools_title),
              style = MaterialTheme.typography.displaySmall,
              color = StudioTextPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(R.string.tools_subtitle),
              style = MaterialTheme.typography.bodyLarge,
              color = StudioTextSecondary,
            )

            if (!isRealAiConfigured) {
              Spacer(modifier = Modifier.height(10.dp))
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = StudioSurface,
                modifier = Modifier
                  .fillMaxWidth()
                  .border(
                    1.dp,
                    Brush.horizontalGradient(listOf(StudioPurpleGlow.copy(alpha = 0.45f), StudioGold.copy(alpha = 0.35f))),
                    RoundedCornerShape(14.dp),
                  ),
              ) {
                Text(
                  text = stringResource(R.string.tools_demo_firebase_note),
                  style = MaterialTheme.typography.labelSmall,
                  color = StudioTextSecondary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                )
              }
            }

            if (commerceState != null) {
              Spacer(modifier = Modifier.height(10.dp))
              ToolsCommerceQuickPills(
                commerceState = commerceState,
                onOpenTokenMenu = onOpenTokenMenu,
                onOpenToolAccessMenu = onOpenToolAccessMenu,
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search bar across all 100 tools
            OutlinedTextField(
              value = searchQuery,
              onValueChange = onSearchQueryChanged,
              placeholder = { Text(stringResource(R.string.tools_search_hint)) },
              singleLine = true,
              leadingIcon = {
                Icon(imageVector = Icons.Outlined.Search, contentDescription = "Search tools", tint = StudioGoldBright)
              },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(
                    onClick = { onSearchQueryChanged("") },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(imageVector = Icons.Outlined.Close, contentDescription = "Clear search", tint = StudioTextSecondary)
                  }
                }
              },
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = StudioSurface,
                unfocusedContainerColor = StudioSurface,
                focusedBorderColor = StudioGold,
                unfocusedBorderColor = StudioCardBorder,
                focusedTextColor = StudioTextPrimary,
                unfocusedTextColor = StudioTextPrimary,
                cursorColor = StudioGold,
              ),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("tools_search_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal category filter chips
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ToolCategory.entries.forEach { category ->
                val selected = category == selectedCategory
                val chipLabel = if (category == ToolCategory.FAVORITES) {
                  "${category.label} ($favoritesCount)"
                } else {
                  category.label
                }
                Box(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                      if (selected) {
                        Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange))
                      } else {
                        Brush.horizontalGradient(listOf(StudioSurfaceElevated, StudioSurfaceElevated))
                      },
                    )
                    .border(
                      1.dp,
                      if (selected) StudioGoldBright else StudioCardBorder,
                      RoundedCornerShape(50),
                    )
                    .clickable { onSelectCategory(category) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("category_chip_${category.name.lowercase()}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = chipLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) StudioBlack else StudioTextPrimary,
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Showing ${tools.size} of $totalCount tools",
              style = MaterialTheme.typography.labelSmall,
              color = StudioTextSecondary,
            )
          }
        }

        if (tools.isEmpty()) {
          item(key = "tools_empty", span = { GridItemSpan(maxLineSpan) }) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = StudioSurface,
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, StudioCardBorder, RoundedCornerShape(20.dp)),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = stringResource(R.string.tools_no_matches),
                  style = MaterialTheme.typography.titleMedium,
                  color = StudioTextPrimary,
                )
                Box(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.horizontalGradient(listOf(StudioGoldBright, StudioOrange)))
                    .clickable(onClick = onResetFilters)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = stringResource(R.string.tools_reset_filters),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = StudioBlack,
                  )
                }
              }
            }
          }
        } else {
          items(
            items = tools,
            key = { it.number },
          ) { tool ->
            CreativeToolCard(
              tool = tool,
              onOpenTool = { onOpenTool(tool) },
              onToggleFavorite = { onToggleFavorite(tool.number) },
              isUnlocked = tool.number in unlockedToolNumbers,
            )
          }
        }
      }
    }
  }
}
