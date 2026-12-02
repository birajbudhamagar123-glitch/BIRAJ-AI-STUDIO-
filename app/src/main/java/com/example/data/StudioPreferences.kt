package com.example.data

import android.content.Context

class StudioPreferences(context: Context) {
  private val prefs = context.getSharedPreferences("biraj_studio_prefs", Context.MODE_PRIVATE)

  fun getFavoriteStyleIds(): Set<String> {
    return prefs.getStringSet(KEY_FAVORITE_STYLE_IDS, emptySet()) ?: emptySet()
  }

  fun toggleFavoriteStyle(styleId: String): Set<String> {
    val updated = getFavoriteStyleIds().toMutableSet()
    if (!updated.add(styleId)) {
      updated.remove(styleId)
    }
    prefs.edit().putStringSet(KEY_FAVORITE_STYLE_IDS, updated).apply()
    return updated
  }

  companion object {
    private const val KEY_FAVORITE_STYLE_IDS = "favorite_style_ids_v1"
  }
}
