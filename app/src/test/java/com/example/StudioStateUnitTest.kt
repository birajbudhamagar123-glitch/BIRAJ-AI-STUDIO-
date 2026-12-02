package com.example

import com.example.model.ExploreCategory
import com.example.model.QuickStyleCategory
import com.example.model.StudioCatalog
import com.example.ui.studio.StudioUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioStateUnitTest {
  @Test
  fun `catalog contains all 8 quick style categories`() {
    val categoriesPresent = StudioCatalog.initialStyles.map { it.quickCategory }.toSet()
    assertEquals(QuickStyleCategory.entries.toSet(), categoriesPresent)
  }

  @Test
  fun `explore category filter narrows style gallery accurately`() {
    ExploreCategory.entries.forEach { category ->
      val state = StudioUiState(selectedExploreCategory = category)
      assertTrue(state.filteredStyles.isNotEmpty())
      assertTrue(state.filteredStyles.all { it.exploreCategories.contains(category) })
    }
  }

  @Test
  fun `search query filters styles by name or category`() {
    val animeState = StudioUiState(searchQuery = "anime")
    assertEquals(1, animeState.filteredStyles.size)
    assertEquals(QuickStyleCategory.ANIME, animeState.filteredStyles.first().quickCategory)

    val emptyState = StudioUiState(searchQuery = "nonexistent_xyz_style")
    assertTrue(emptyState.filteredStyles.isEmpty())
  }
}
