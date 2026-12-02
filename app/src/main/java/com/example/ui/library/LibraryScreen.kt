package com.example.ui.library

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.LibraryTab
import com.example.ui.library.components.CreateCreationSheet
import com.example.ui.library.components.DeleteConfirmationDialog
import com.example.ui.library.components.EmptyLibraryState
import com.example.ui.library.components.ImageGalleryCard
import com.example.ui.library.components.LibraryHeader
import com.example.ui.library.components.LibraryTabs
import com.example.ui.library.components.PreviewCreationDialog
import com.example.ui.library.components.VideoGalleryCard
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun LibraryScreen(
  viewModel: LibraryViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(Unit) {
    viewModel.effects.collect { effect ->
      when (effect) {
        is LibraryEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
        is LibraryEffect.LaunchShare -> {
          context.startActivity(android.content.Intent.createChooser(effect.intent, null))
        }
      }
    }
  }

  Scaffold(
    containerColor = StudioBlack,
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      ) { data ->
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
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(StudioBlack)
        .drawBehind {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                StudioGold.copy(alpha = 0.14f),
                StudioOrange.copy(alpha = 0.06f),
                Color.Transparent,
              ),
              center = Offset(size.width * 0.85f, size.height * 0.06f),
              radius = size.maxDimension * 0.55f,
            ),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * 0.85f, size.height * 0.06f),
          )
        }
        .padding(top = innerPadding.calculateTopPadding())
        .statusBarsPadding(),
    ) {
      BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        val gridColumns = if (maxWidth >= 680.dp) 3 else 2

        Column(
          modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxSize(),
        ) {
          Spacer(modifier = Modifier.height(12.dp))

          LibraryHeader(
            totalCount = uiState.totalCount,
            imageCount = uiState.images.size,
            videoCount = uiState.videos.size,
            hasDemoItems = uiState.hasDemoItems,
            onClearDemoClick = viewModel::requestClearDemoSamples,
            onAddClick = viewModel::openCreateSheet,
          )

          Spacer(modifier = Modifier.height(18.dp))

          LibraryTabs(
            selectedTab = uiState.selectedTab,
            totalCount = uiState.totalCount,
            imageCount = uiState.images.size,
            videoCount = uiState.videos.size,
            favoriteCount = uiState.favoritesCount,
            onTabSelected = viewModel::selectTab,
          )

          Spacer(modifier = Modifier.height(14.dp))

          if (uiState.isCurrentTabEmpty) {
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding(),
              contentAlignment = Alignment.Center,
            ) {
              EmptyLibraryState(
                selectedTab = uiState.selectedTab,
                totalLibraryCount = uiState.totalCount,
                onCreateNow = viewModel::openCreateSheet,
                onRestoreDemo = viewModel::restoreDemoSamples,
              )
            }
          } else {
            LazyVerticalGrid(
              columns = GridCells.Fixed(gridColumns),
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
              contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = innerPadding.calculateBottomPadding() + 28.dp,
              ),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              // Separated Images Section (2-column grid)
              if (uiState.visibleImages.isNotEmpty()) {
                item(
                  key = "header_images",
                  span = { GridItemSpan(maxLineSpan) },
                ) {
                  SectionHeaderRow(
                    title = stringResource(R.string.section_images),
                    count = uiState.visibleImages.size,
                    accentColor = StudioGold,
                  )
                }

                items(
                  items = uiState.visibleImages,
                  key = { "img_${it.id}" },
                ) { imageItem ->
                  ImageGalleryCard(
                    item = imageItem,
                    onPreview = { viewModel.openPreview(imageItem) },
                    onToggleFavorite = { viewModel.toggleFavorite(imageItem) },
                    onSaveToDevice = { viewModel.saveToDevice(imageItem) },
                    onDelete = { viewModel.requestDelete(imageItem) },
                  )
                }
              }

              // Separated Videos Section (thumbnail + play icon)
              if (uiState.visibleVideos.isNotEmpty()) {
                item(
                  key = "header_videos",
                  span = { GridItemSpan(maxLineSpan) },
                ) {
                  SectionHeaderRow(
                    title = stringResource(R.string.section_videos),
                    count = uiState.visibleVideos.size,
                    accentColor = StudioOrange,
                    modifier = Modifier.padding(
                      top = if (uiState.visibleImages.isNotEmpty()) 10.dp else 0.dp,
                    ),
                  )
                }

                items(
                  items = uiState.visibleVideos,
                  key = { "vid_${it.id}" },
                  span = { GridItemSpan(maxLineSpan) },
                ) { videoItem ->
                  VideoGalleryCard(
                    item = videoItem,
                    onPreview = { viewModel.openPreview(videoItem) },
                    onToggleFavorite = { viewModel.toggleFavorite(videoItem) },
                    onSaveToDevice = { viewModel.saveToDevice(videoItem) },
                    onDelete = { viewModel.requestDelete(videoItem) },
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  uiState.previewItem?.let { preview ->
    PreviewCreationDialog(
      creation = preview,
      isSavingToDevice = uiState.isSavingToDevice,
      onDismiss = viewModel::closePreview,
      onToggleFavorite = { viewModel.toggleFavorite(preview) },
      onSaveToDevice = { viewModel.saveToDevice(preview) },
      onShare = { viewModel.shareCreation(preview) },
      onDelete = { viewModel.requestDelete(preview) },
    )
  }

  uiState.pendingDeleteItem?.let { target ->
    DeleteConfirmationDialog(
      title = stringResource(R.string.delete_dialog_title),
      message = stringResource(R.string.delete_dialog_message, target.title),
      confirmLabel = stringResource(R.string.delete_dialog_confirm),
      onConfirm = viewModel::confirmDelete,
      onDismiss = viewModel::dismissDeleteDialog,
    )
  }

  if (uiState.showClearDemoDialog) {
    DeleteConfirmationDialog(
      title = stringResource(R.string.clear_demo_dialog_title),
      message = stringResource(R.string.clear_demo_dialog_message),
      confirmLabel = stringResource(R.string.clear_demo_dialog_confirm),
      onConfirm = viewModel::confirmClearDemoSamples,
      onDismiss = viewModel::dismissClearDemoDialog,
    )
  }

  if (uiState.showCreateSheet) {
    CreateCreationSheet(
      hasDemoItems = uiState.hasDemoItems,
      onDismiss = viewModel::closeCreateSheet,
      onSaveImportedArtwork = viewModel::saveImportedArtwork,
      onRestoreDemoSamples = viewModel::restoreDemoSamples,
    )
  }
}

@Composable
private fun SectionHeaderRow(
  title: String,
  count: Int,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(accentColor),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = StudioTextPrimary,
      )
    }
    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(50))
        .background(StudioSurfaceElevated)
        .padding(horizontal = 10.dp, vertical = 3.dp),
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.labelMedium,
        color = StudioTextSecondary,
      )
    }
  }
}
