package com.example.ui.library

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.LibraryDatabase
import com.example.data.repository.LibraryRepository
import com.example.model.LibraryCreation
import com.example.model.LibraryTab
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
  val selectedTab: LibraryTab = LibraryTab.ALL,
  val images: List<LibraryCreation.ImageItem> = emptyList(),
  val videos: List<LibraryCreation.VideoItem> = emptyList(),
  val previewItem: LibraryCreation? = null,
  val pendingDeleteItem: LibraryCreation? = null,
  val showClearDemoDialog: Boolean = false,
  val showCreateSheet: Boolean = false,
  val isSavingToDevice: Boolean = false,
) {
  val totalCount: Int get() = images.size + videos.size
  val favoritesImages: List<LibraryCreation.ImageItem> get() = images.filter { it.isFavorite }
  val favoritesVideos: List<LibraryCreation.VideoItem> get() = videos.filter { it.isFavorite }
  val favoritesCount: Int get() = favoritesImages.size + favoritesVideos.size
  val hasDemoItems: Boolean get() = images.any { it.isDemoSample } || videos.any { it.isDemoSample }

  val visibleImages: List<LibraryCreation.ImageItem>
    get() = when (selectedTab) {
      LibraryTab.ALL, LibraryTab.IMAGES -> images
      LibraryTab.VIDEOS -> emptyList()
      LibraryTab.FAVORITES -> favoritesImages
    }

  val visibleVideos: List<LibraryCreation.VideoItem>
    get() = when (selectedTab) {
      LibraryTab.ALL, LibraryTab.VIDEOS -> videos
      LibraryTab.IMAGES -> emptyList()
      LibraryTab.FAVORITES -> favoritesVideos
    }

  val isCurrentTabEmpty: Boolean
    get() = visibleImages.isEmpty() && visibleVideos.isEmpty()
}

sealed interface LibraryEffect {
  data class ShowMessage(val message: String) : LibraryEffect
  data class LaunchShare(val intent: Intent) : LibraryEffect
}

class LibraryViewModel(application: Application) : AndroidViewModel(application) {
  private val database = LibraryDatabase.getInstance(application)
  private val repository = LibraryRepository(
    context = application,
    imageDao = database.imageCreationDao(),
    videoDao = database.videoCreationDao(),
  )

  private val selectedTab = MutableStateFlow(LibraryTab.ALL)
  private val previewItemId = MutableStateFlow<String?>(null)
  private val pendingDeleteItem = MutableStateFlow<LibraryCreation?>(null)
  private val showClearDemoDialog = MutableStateFlow(false)
  private val showCreateSheet = MutableStateFlow(false)
  private val isSavingToDevice = MutableStateFlow(false)

  private val _effects = MutableSharedFlow<LibraryEffect>()
  val effects: SharedFlow<LibraryEffect> = _effects.asSharedFlow()

  private val modalStateFlow = combine(
    previewItemId,
    pendingDeleteItem,
    showClearDemoDialog,
    showCreateSheet,
    isSavingToDevice,
  ) { previewId, pendingDelete, clearDemo, createSheet, saving ->
    ModalState(previewId, pendingDelete, clearDemo, createSheet, saving)
  }

  val uiState: StateFlow<LibraryUiState> = combine(
    selectedTab,
    repository.imagesFlow,
    repository.videosFlow,
    modalStateFlow,
  ) { tab, images, videos, modals ->
    val resolvedPreview = modals.previewId?.let { id ->
      images.firstOrNull { it.id == id } ?: videos.firstOrNull { it.id == id }
    }
    LibraryUiState(
      selectedTab = tab,
      images = images,
      videos = videos,
      previewItem = resolvedPreview,
      pendingDeleteItem = modals.pendingDelete,
      showClearDemoDialog = modals.clearDemo,
      showCreateSheet = modals.createSheet,
      isSavingToDevice = modals.saving,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = LibraryUiState(),
  )

  init {
    viewModelScope.launch {
      repository.seedInitialDemoDataIfNeeded()
    }
  }

  fun selectTab(tab: LibraryTab) {
    selectedTab.value = tab
  }

  fun openPreview(item: LibraryCreation) {
    previewItemId.value = item.id
  }

  fun closePreview() {
    previewItemId.value = null
  }

  fun toggleFavorite(item: LibraryCreation) {
    viewModelScope.launch {
      repository.toggleFavorite(item)
    }
  }

  fun requestDelete(item: LibraryCreation) {
    pendingDeleteItem.value = item
  }

  fun dismissDeleteDialog() {
    pendingDeleteItem.value = null
  }

  fun confirmDelete() {
    val target = pendingDeleteItem.value ?: return
    pendingDeleteItem.value = null
    if (previewItemId.value == target.id) {
      previewItemId.value = null
    }
    viewModelScope.launch {
      repository.deleteCreation(target)
      _effects.emit(
        LibraryEffect.ShowMessage(getApplication<Application>().getString(R.string.snackbar_deleted)),
      )
    }
  }

  fun saveToDevice(item: LibraryCreation) {
    if (isSavingToDevice.value) return
    viewModelScope.launch {
      isSavingToDevice.value = true
      val result = repository.exportCreationToDeviceGallery(item)
      isSavingToDevice.value = false
      val app = getApplication<Application>()
      val msg = if (result.isSuccess) {
        app.getString(R.string.snackbar_saved_device)
      } else {
        app.getString(R.string.snackbar_save_failed)
      }
      _effects.emit(LibraryEffect.ShowMessage(msg))
    }
  }

  fun shareCreation(item: LibraryCreation) {
    viewModelScope.launch {
      _effects.emit(LibraryEffect.LaunchShare(repository.createShareIntent(item)))
    }
  }

  fun requestClearDemoSamples() {
    showClearDemoDialog.value = true
  }

  fun dismissClearDemoDialog() {
    showClearDemoDialog.value = false
  }

  fun confirmClearDemoSamples() {
    showClearDemoDialog.value = false
    previewItemId.value = null
    viewModelScope.launch {
      repository.clearAllDemoSamples()
      _effects.emit(
        LibraryEffect.ShowMessage(
          getApplication<Application>().getString(R.string.snackbar_demo_cleared),
        ),
      )
    }
  }

  fun restoreDemoSamples() {
    showCreateSheet.value = false
    viewModelScope.launch {
      repository.restoreDemoSamples()
      _effects.emit(
        LibraryEffect.ShowMessage(
          getApplication<Application>().getString(R.string.snackbar_demo_restored),
        ),
      )
    }
  }

  fun openCreateSheet() {
    showCreateSheet.value = true
  }

  fun closeCreateSheet() {
    showCreateSheet.value = false
  }

  fun saveImportedArtwork(title: String, prompt: String, styleModel: String, uri: Uri) {
    showCreateSheet.value = false
    viewModelScope.launch {
      repository.saveLocalUserImageCreation(title, prompt, styleModel, uri)
      _effects.emit(
        LibraryEffect.ShowMessage(
          getApplication<Application>().getString(R.string.snackbar_imported),
        ),
      )
    }
  }

  private data class ModalState(
    val previewId: String?,
    val pendingDelete: LibraryCreation?,
    val clearDemo: Boolean,
    val createSheet: Boolean,
    val saving: Boolean,
  )
}
