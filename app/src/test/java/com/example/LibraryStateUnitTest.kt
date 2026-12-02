package com.example

import com.example.model.LibraryCreation
import com.example.model.LibraryTab
import com.example.ui.library.LibraryUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryStateUnitTest {
  private val demoImage = LibraryCreation.ImageItem(
    id = "img_1",
    title = "Himalayan Sky Sanctuary",
    prompt = "Floating sanctuary",
    styleModel = "Studio Flux",
    aspectRatio = "3:4",
    resolution = "2048x2730",
    drawableName = "img_demo_cyber_temple",
    localUri = null,
    createdAtEpochMs = 1700000000000L,
    isFavorite = true,
    isDemoSample = true,
    isSavedToDevice = false,
  )

  private val userImage = LibraryCreation.ImageItem(
    id = "img_2",
    title = "User Portrait",
    prompt = "Imported portrait",
    styleModel = "Local Import",
    aspectRatio = "3:4",
    resolution = "1080x1440",
    drawableName = null,
    localUri = "file:///tmp/test.jpg",
    createdAtEpochMs = 1700000100000L,
    isFavorite = false,
    isDemoSample = false,
    isSavedToDevice = false,
  )

  private val demoVideo = LibraryCreation.VideoItem(
    id = "vid_1",
    title = "Solar Eclipse Horizon",
    prompt = "Golden eclipse",
    styleModel = "Cinematix v2",
    durationSeconds = 8,
    fps = 24,
    resolution = "1920x1080",
    thumbnailDrawableName = "img_demo_video_nebula",
    localUri = null,
    createdAtEpochMs = 1700000200000L,
    isFavorite = true,
    isDemoSample = true,
    isSavedToDevice = false,
  )

  @Test
  fun `all tab separates images and videos while reporting total count`() {
    val state = LibraryUiState(
      selectedTab = LibraryTab.ALL,
      images = listOf(demoImage, userImage),
      videos = listOf(demoVideo),
    )

    assertEquals(3, state.totalCount)
    assertEquals(2, state.visibleImages.size)
    assertEquals(1, state.visibleVideos.size)
    assertFalse(state.isCurrentTabEmpty)
  }

  @Test
  fun `images and videos tabs isolate media types`() {
    val imagesState = LibraryUiState(
      selectedTab = LibraryTab.IMAGES,
      images = listOf(demoImage),
      videos = listOf(demoVideo),
    )
    assertEquals(1, imagesState.visibleImages.size)
    assertTrue(imagesState.visibleVideos.isEmpty())

    val videosState = imagesState.copy(selectedTab = LibraryTab.VIDEOS)
    assertTrue(videosState.visibleImages.isEmpty())
    assertEquals(1, videosState.visibleVideos.size)
  }

  @Test
  fun `favorites tab filters favorited images and videos separately`() {
    val state = LibraryUiState(
      selectedTab = LibraryTab.FAVORITES,
      images = listOf(demoImage, userImage),
      videos = listOf(demoVideo),
    )

    assertEquals(2, state.favoritesCount)
    assertEquals(listOf(demoImage), state.visibleImages)
    assertEquals(listOf(demoVideo), state.visibleVideos)
  }

  @Test
  fun `empty library reports empty state`() {
    val state = LibraryUiState(selectedTab = LibraryTab.ALL)
    assertEquals(0, state.totalCount)
    assertTrue(state.isCurrentTabEmpty)
    assertFalse(state.hasDemoItems)
  }
}
