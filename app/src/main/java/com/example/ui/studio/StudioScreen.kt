package com.example.ui.studio

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.QuickStyleCategory
import com.example.model.StudioCatalog
import com.example.ui.studio.components.ArtDesignCreationScreen
import com.example.ui.studio.components.ExploreCategoriesSection
import com.example.ui.studio.components.FeaturedCreationSection
import com.example.ui.studio.components.QuickStylesSection
import com.example.ui.studio.components.StudioHeaderAndSearch
import com.example.ui.studio.components.StudioThumbnailArtwork
import com.example.ui.studio.components.StyleDetailScreen
import com.example.ui.studio.components.StyleGalleryCard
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
fun StudioScreen(
  viewModel: StudioViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  val activeRoute = when {
    uiState.artDesignState != null -> "art_design"
    uiState.selectedStyleForDetail != null -> "style_detail_${uiState.selectedStyleForDetail?.id}"
    else -> "studio_home"
  }

  AnimatedContent(
    targetState = activeRoute,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "studioNavigation",
  ) { route ->
    when {
      route == "art_design" -> {
        val artState = uiState.artDesignState
        if (artState != null) {
          ArtDesignCreationScreen(
            state = artState,
            onBack = viewModel::onCloseArtDesign,
            onPromptChange = viewModel::onUpdateArtDesignPrompt,
            onSelectModel = viewModel::onSelectArtDesignModel,
            onSelectAspectRatio = viewModel::onSelectArtDesignAspectRatio,
            onSelectStyle = viewModel::onSelectArtDesignStyle,
            onSelectQuality = viewModel::onSelectArtDesignQuality,
            onSelectCount = viewModel::onSelectArtDesignCount,
            onGenerateClick = viewModel::onGenerateDemoPreviews,
            onOpenPreviewModal = viewModel::onOpenDemoPreviewModal,
            onClosePreviewModal = viewModel::onCloseDemoPreviewModal,
          )
        }
      }

      route.startsWith("style_detail_") -> {
        val detail = uiState.selectedStyleForDetail
        if (detail != null) {
          StyleDetailScreen(
            style = detail,
            onBack = viewModel::onCloseStyleDetail,
            onToggleFavorite = { viewModel.onToggleStyleFavorite(detail.id) },
            onUseThisStyle = { viewModel.onUseStyleInArtDesign(detail) },
          )
        }
      }

      else -> {
        StudioHomeContent(
          uiState = uiState,
          onSearchQueryChange = viewModel::onSearchQueryChange,
          onQuickStyleClick = viewModel::onOpenStyleDetailForQuickCategory,
          onSeeAllQuickStyles = viewModel::onOpenSeeAllQuickStyles,
          onFeaturedCreateClick = viewModel::onOpenArtDesignFromFeatured,
          onSelectExploreCategory = viewModel::onSelectExploreCategory,
          onClearFilters = viewModel::onClearFilters,
          onStyleCardClick = viewModel::onOpenStyleDetail,
          onToggleStyleFavorite = viewModel::onToggleStyleFavorite,
        )
      }
    }
  }

  if (uiState.showAllQuickStylesSheet) {
    AllQuickStylesSheet(
      uiState = uiState,
      onDismiss = viewModel::onCloseSeeAllQuickStyles,
      onQuickStyleClick = viewModel::onOpenStyleDetailForQuickCategory,
    )
  }
}

@Composable
private fun StudioHomeContent(
  uiState: StudioUiState,
  onSearchQueryChange: (String) -> Unit,
  onQuickStyleClick: (QuickStyleCategory) -> Unit,
  onSeeAllQuickStyles: () -> Unit,
  onFeaturedCreateClick: () -> Unit,
  onSelectExploreCategory: (com.example.model.ExploreCategory) -> Unit,
  onClearFilters: () -> Unit,
  onStyleCardClick: (com.example.model.StudioStyle) -> Unit,
  onToggleStyleFavorite: (String) -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(StudioBlack)
      .drawBehind {
        // Purple & Blue ambient top-left glow
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              StudioPurpleGlow.copy(alpha = 0.22f),
              StudioBlueGlow.copy(alpha = 0.1f),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.14f, size.height * 0.08f),
            radius = size.maxDimension * 0.56f,
          ),
          radius = size.maxDimension * 0.56f,
          center = Offset(size.width * 0.14f, size.height * 0.08f),
        )
        // Gold & Orange ambient top-right glow
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              StudioGold.copy(alpha = 0.14f),
              StudioOrange.copy(alpha = 0.08f),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.88f, size.height * 0.18f),
            radius = size.maxDimension * 0.48f,
          ),
          radius = size.maxDimension * 0.48f,
          center = Offset(size.width * 0.88f, size.height * 0.18f),
        )
      }
      .statusBarsPadding(),
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      val gridColumns = if (maxWidth >= 680.dp) 3 else 2

      LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        modifier = Modifier
          .widthIn(max = 840.dp)
          .fillMaxSize()
          .testTag("studio_gallery_grid"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item(key = "studio_header", span = { GridItemSpan(maxLineSpan) }) {
          StudioHeaderAndSearch(
            searchQuery = uiState.searchQuery,
            onSearchQueryChange = onSearchQueryChange,
          )
        }

        item(key = "section_quick_styles", span = { GridItemSpan(maxLineSpan) }) {
          QuickStylesSection(
            styles = uiState.styles,
            onQuickStyleClick = onQuickStyleClick,
            onSeeAllClick = onSeeAllQuickStyles,
            modifier = Modifier.padding(top = 6.dp),
          )
        }

        item(key = "section_featured", span = { GridItemSpan(maxLineSpan) }) {
          FeaturedCreationSection(
            featured = StudioCatalog.featuredCreation,
            onCreateNowClick = onFeaturedCreateClick,
            modifier = Modifier.padding(top = 6.dp),
          )
        }

        item(key = "section_explore", span = { GridItemSpan(maxLineSpan) }) {
          ExploreCategoriesSection(
            selectedCategory = uiState.selectedExploreCategory,
            hasActiveFilters = uiState.hasActiveFilters,
            onSelectCategory = onSelectExploreCategory,
            onClearFilters = onClearFilters,
            modifier = Modifier.padding(top = 6.dp),
          )
        }

        item(key = "section_gallery_header", span = { GridItemSpan(maxLineSpan) }) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(R.string.studio_section_gallery),
              style = MaterialTheme.typography.titleLarge,
              color = StudioTextPrimary,
            )
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(StudioSurfaceElevated)
                .padding(horizontal = 10.dp, vertical = 3.dp),
            ) {
              Text(
                text = uiState.filteredStyles.size.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = StudioGoldBright,
              )
            }
          }
        }

        if (uiState.filteredStyles.isEmpty()) {
          item(key = "empty_styles", span = { GridItemSpan(maxLineSpan) }) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = StudioSurface,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .border(1.dp, StudioCardBorder, RoundedCornerShape(20.dp)),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = stringResource(R.string.studio_no_matching_styles),
                  style = MaterialTheme.typography.titleMedium,
                  color = StudioTextPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                  onClick = onClearFilters,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Text(
                    text = stringResource(R.string.studio_clear_filters),
                    style = MaterialTheme.typography.labelLarge,
                    color = StudioGold,
                  )
                }
              }
            }
          }
        } else {
          items(
            items = uiState.filteredStyles,
            key = { it.id },
          ) { style ->
            val indexInFiltered = uiState.filteredStyles.indexOf(style)
            val isLeftCol = indexInFiltered % gridColumns == 0
            val isRightCol = indexInFiltered % gridColumns == gridColumns - 1
            StyleGalleryCard(
              style = style,
              onCardClick = { onStyleCardClick(style) },
              onToggleFavorite = { onToggleStyleFavorite(style.id) },
              modifier = Modifier.padding(
                start = if (isLeftCol) 20.dp else 0.dp,
                end = if (isRightCol) 20.dp else 0.dp,
              ),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AllQuickStylesSheet(
  uiState: StudioUiState,
  onDismiss: () -> Unit,
  onQuickStyleClick: (QuickStyleCategory) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = StudioSurface,
    contentColor = StudioTextPrimary,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = stringResource(R.string.studio_section_quick_styles),
        style = MaterialTheme.typography.headlineMedium,
        color = StudioTextPrimary,
      )
      Spacer(modifier = Modifier.height(14.dp))

      val rows = QuickStyleCategory.entries.chunked(2)
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            pair.forEach { category ->
              val match = uiState.styles.firstOrNull { it.quickCategory == category }
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurfaceElevated,
                modifier = Modifier
                  .weight(1f)
                  .border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp))
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { onQuickStyleClick(category) }
                  .testTag("sheet_quick_style_${category.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(46.dp)
                      .clip(RoundedCornerShape(12.dp)),
                  ) {
                    if (match != null) {
                      StudioThumbnailArtwork(
                        kind = match.thumbnailKind,
                        contentDescription = category.label,
                        modifier = Modifier.fillMaxSize(),
                      )
                    }
                  }
                  Text(
                    text = category.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = StudioTextPrimary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
