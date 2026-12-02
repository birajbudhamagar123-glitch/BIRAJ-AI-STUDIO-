package com.example.ui.studio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StudioPreferences
import com.example.model.DemoGeneratedPreview
import com.example.model.ExploreCategory
import com.example.model.QuickStyleCategory
import com.example.model.StudioCatalog
import com.example.model.StudioModelOption
import com.example.model.StudioStyle
import com.example.model.StudioThumbnailKind
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArtDesignUiState(
  val prompt: String,
  val selectedModel: StudioModelOption,
  val aspectRatio: String,
  val selectedStyleName: String,
  val quality: String,
  val imageCount: Int,
  val isGenerating: Boolean = false,
  val generatedPreviews: List<DemoGeneratedPreview> = emptyList(),
  val previewModalItem: DemoGeneratedPreview? = null,
)

data class StudioUiState(
  val searchQuery: String = "",
  val selectedExploreCategory: ExploreCategory? = null,
  val selectedQuickFilter: QuickStyleCategory? = null,
  val styles: List<StudioStyle> = StudioCatalog.initialStyles,
  val selectedStyleForDetail: StudioStyle? = null,
  val showAllQuickStylesSheet: Boolean = false,
  val artDesignState: ArtDesignUiState? = null,
) {
  val filteredStyles: List<StudioStyle>
    get() = styles.filter { style ->
      val matchesSearch = if (searchQuery.isBlank()) {
        true
      } else {
        val q = searchQuery.trim().lowercase()
        style.name.lowercase().contains(q) ||
          style.quickCategory.label.lowercase().contains(q) ||
          style.tagline.lowercase().contains(q) ||
          style.description.lowercase().contains(q)
      }
      val matchesExplore = selectedExploreCategory == null ||
        style.exploreCategories.contains(selectedExploreCategory)
      val matchesQuick = selectedQuickFilter == null ||
        style.quickCategory == selectedQuickFilter
      matchesSearch && matchesExplore && matchesQuick
    }

  val hasActiveFilters: Boolean
    get() = searchQuery.isNotBlank() ||
      selectedExploreCategory != null ||
      selectedQuickFilter != null
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = StudioPreferences(application)

  private val _uiState = MutableStateFlow(loadInitialState())
  val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

  private fun loadInitialState(): StudioUiState {
    val favoriteIds = prefs.getFavoriteStyleIds()
    val hydrated = StudioCatalog.initialStyles.map { style ->
      style.copy(isFavorite = favoriteIds.contains(style.id))
    }
    return StudioUiState(styles = hydrated)
  }

  fun onSearchQueryChange(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun onSelectExploreCategory(category: ExploreCategory) {
    _uiState.update { current ->
      val next = if (current.selectedExploreCategory == category) null else category
      current.copy(selectedExploreCategory = next)
    }
  }

  fun onSelectQuickFilter(category: QuickStyleCategory?) {
    _uiState.update { current ->
      val next = if (current.selectedQuickFilter == category) null else category
      current.copy(selectedQuickFilter = next)
    }
  }

  fun onClearFilters() {
    _uiState.update {
      it.copy(
        searchQuery = "",
        selectedExploreCategory = null,
        selectedQuickFilter = null,
      )
    }
  }

  fun onToggleStyleFavorite(styleId: String) {
    val updatedFavorites = prefs.toggleFavoriteStyle(styleId)
    _uiState.update { current ->
      val updatedStyles = current.styles.map {
        it.copy(isFavorite = updatedFavorites.contains(it.id))
      }
      val updatedDetail = current.selectedStyleForDetail?.let { detail ->
        updatedStyles.firstOrNull { it.id == detail.id }
      }
      current.copy(styles = updatedStyles, selectedStyleForDetail = updatedDetail)
    }
  }

  fun onOpenStyleDetail(style: StudioStyle) {
    _uiState.update {
      it.copy(
        selectedStyleForDetail = style,
        showAllQuickStylesSheet = false,
      )
    }
  }

  fun onOpenStyleDetailForQuickCategory(category: QuickStyleCategory) {
    val match = _uiState.value.styles.firstOrNull { it.quickCategory == category } ?: return
    onOpenStyleDetail(match)
  }

  fun onCloseStyleDetail() {
    _uiState.update { it.copy(selectedStyleForDetail = null) }
  }

  fun onOpenSeeAllQuickStyles() {
    _uiState.update { it.copy(showAllQuickStylesSheet = true) }
  }

  fun onCloseSeeAllQuickStyles() {
    _uiState.update { it.copy(showAllQuickStylesSheet = false) }
  }

  fun onOpenArtDesignFromFeatured() {
    val featured = StudioCatalog.featuredCreation
    openArtDesignWith(
      prompt = featured.prompt,
      styleName = featured.styleName,
      modelName = "Vision Pro",
      aspectRatio = "16:9",
      thumbnailHint = featured.thumbnailKind,
    )
  }

  fun onUseStyleInArtDesign(style: StudioStyle) {
    openArtDesignWith(
      prompt = style.samplePrompt,
      styleName = style.quickCategory.label,
      modelName = style.recommendedModel,
      aspectRatio = style.defaultAspectRatio,
      thumbnailHint = style.thumbnailKind,
    )
  }

  private fun openArtDesignWith(
    prompt: String,
    styleName: String,
    modelName: String,
    aspectRatio: String,
    thumbnailHint: StudioThumbnailKind,
  ) {
    val matchedModel = StudioCatalog.models.firstOrNull { it.name == modelName }
      ?: StudioCatalog.models.first()
    val initialPreviews = buildDemoPreviews(
      prompt = prompt,
      modelName = matchedModel.name,
      styleName = styleName,
      aspectRatio = aspectRatio,
      quality = "High",
      count = 4,
      primaryKind = thumbnailHint,
    )
    _uiState.update {
      it.copy(
        selectedStyleForDetail = null,
        showAllQuickStylesSheet = false,
        artDesignState = ArtDesignUiState(
          prompt = prompt,
          selectedModel = matchedModel,
          aspectRatio = aspectRatio,
          selectedStyleName = styleName,
          quality = "High",
          imageCount = 4,
          generatedPreviews = initialPreviews,
        ),
      )
    }
  }

  fun onCloseArtDesign() {
    _uiState.update { it.copy(artDesignState = null) }
  }

  fun onUpdateArtDesignPrompt(prompt: String) {
    _uiState.update { current ->
      current.copy(artDesignState = current.artDesignState?.copy(prompt = prompt))
    }
  }

  fun onSelectArtDesignModel(model: StudioModelOption) {
    _uiState.update { current ->
      current.copy(artDesignState = current.artDesignState?.copy(selectedModel = model))
    }
  }

  fun onSelectArtDesignAspectRatio(ratio: String) {
    _uiState.update { current ->
      current.copy(artDesignState = current.artDesignState?.copy(aspectRatio = ratio))
    }
  }

  fun onSelectArtDesignStyle(styleName: String) {
    _uiState.update { current ->
      current.copy(artDesignState = current.artDesignState?.copy(selectedStyleName = styleName))
    }
  }

  fun onSelectArtDesignQuality(quality: String) {
    _uiState.update { current ->
      current.copy(artDesignState = current.artDesignState?.copy(quality = quality))
    }
  }

  fun onSelectArtDesignCount(count: Int) {
    _uiState.update { current ->
      current.copy(artDesignState = current.artDesignState?.copy(imageCount = count))
    }
  }

  fun onOpenDemoPreviewModal(preview: DemoGeneratedPreview) {
    _uiState.update { current ->
      current.copy(artDesignState = current.artDesignState?.copy(previewModalItem = preview))
    }
  }

  fun onCloseDemoPreviewModal() {
    _uiState.update { current ->
      current.copy(artDesignState = current.artDesignState?.copy(previewModalItem = null))
    }
  }

  fun onGenerateDemoPreviews() {
    val active = _uiState.value.artDesignState ?: return
    if (active.isGenerating) return

    _uiState.update { current ->
      current.copy(artDesignState = current.artDesignState?.copy(isGenerating = true))
    }

    viewModelScope.launch {
      delay(650)
      val latest = _uiState.value.artDesignState ?: return@launch
      val primaryKind = StudioCatalog.initialStyles
        .firstOrNull { it.quickCategory.label == latest.selectedStyleName }
        ?.thumbnailKind ?: latest.selectedModel.thumbnailKind
      val previews = buildDemoPreviews(
        prompt = latest.prompt.ifBlank { "Atmospheric studio creation" },
        modelName = latest.selectedModel.name,
        styleName = latest.selectedStyleName,
        aspectRatio = latest.aspectRatio,
        quality = latest.quality,
        count = latest.imageCount,
        primaryKind = primaryKind,
      )
      _uiState.update { current ->
        current.copy(
          artDesignState = current.artDesignState?.copy(
            isGenerating = false,
            generatedPreviews = previews,
          ),
        )
      }
    }
  }

  private fun buildDemoPreviews(
    prompt: String,
    modelName: String,
    styleName: String,
    aspectRatio: String,
    quality: String,
    count: Int,
    primaryKind: StudioThumbnailKind,
  ): List<DemoGeneratedPreview> {
    val kindsPool = listOf(
      primaryKind,
      StudioThumbnailKind.ART_REALISTIC_CABIN,
      StudioThumbnailKind.DRAWABLE_CYBER_TEMPLE,
      StudioThumbnailKind.DRAWABLE_SOLAR_NEBULA,
      StudioThumbnailKind.DRAWABLE_OBSIDIAN_KOI,
      StudioThumbnailKind.ART_PORTRAIT_AURORA,
    ).distinct()

    return (0 until count).map { idx ->
      val kind = kindsPool[idx % kindsPool.size]
      DemoGeneratedPreview(
        id = "demo_gen_${idx}_${System.currentTimeMillis()}",
        title = "$styleName Preview #${idx + 1}",
        prompt = prompt,
        modelName = modelName,
        styleName = styleName,
        aspectRatio = aspectRatio,
        quality = quality,
        thumbnailKind = kind,
      )
    }
  }
}
