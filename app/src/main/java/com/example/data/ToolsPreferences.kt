package com.example.data

import android.content.Context

class ToolsPreferences(context: Context) {
  private val prefs = context.getSharedPreferences("biraj_tools_prefs", Context.MODE_PRIVATE)

  fun getFavoriteToolNumbers(): Set<Int> {
    return prefs.getStringSet(KEY_FAVORITE_TOOLS, emptySet())
      ?.mapNotNull { it.toIntOrNull() }
      ?.toSet()
      ?: emptySet()
  }

  fun toggleFavoriteTool(toolNumber: Int): Set<Int> {
    val current = getFavoriteToolNumbers().toMutableSet()
    if (!current.add(toolNumber)) {
      current.remove(toolNumber)
    }
    prefs.edit()
      .putStringSet(KEY_FAVORITE_TOOLS, current.map { it.toString() }.toSet())
      .apply()
    return current
  }

  companion object {
    private const val KEY_FAVORITE_TOOLS = "favorite_tool_numbers_v1"
  }
}
