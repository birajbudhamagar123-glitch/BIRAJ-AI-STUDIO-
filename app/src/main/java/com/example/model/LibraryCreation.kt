package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class LibraryTab {
  ALL,
  IMAGES,
  VIDEOS,
  FAVORITES,
}

sealed interface LibraryCreation {
  val id: String
  val title: String
  val prompt: String
  val styleModel: String
  val resolution: String
  val createdAtEpochMs: Long
  val isFavorite: Boolean
  val isDemoSample: Boolean
  val isSavedToDevice: Boolean

  data class ImageItem(
    override val id: String,
    override val title: String,
    override val prompt: String,
    override val styleModel: String,
    val aspectRatio: String,
    override val resolution: String,
    val drawableName: String?,
    val localUri: String?,
    override val createdAtEpochMs: Long,
    override val isFavorite: Boolean,
    override val isDemoSample: Boolean,
    override val isSavedToDevice: Boolean,
  ) : LibraryCreation

  data class VideoItem(
    override val id: String,
    override val title: String,
    override val prompt: String,
    override val styleModel: String,
    val durationSeconds: Int,
    val fps: Int,
    override val resolution: String,
    val thumbnailDrawableName: String?,
    val localUri: String?,
    override val createdAtEpochMs: Long,
    override val isFavorite: Boolean,
    override val isDemoSample: Boolean,
    override val isSavedToDevice: Boolean,
  ) : LibraryCreation {
    val formattedDuration: String
      get() {
        val mins = durationSeconds / 60
        val secs = durationSeconds % 60
        return "%02d:%02d".format(mins, secs)
      }
  }
}

@DrawableRes
fun resolveStudioDrawable(name: String?): Int? =
  when (name) {
    "img_demo_cyber_temple" -> R.drawable.img_demo_cyber_temple
    "img_demo_obsidian_koi" -> R.drawable.img_demo_obsidian_koi
    "img_demo_video_nebula" -> R.drawable.img_demo_video_nebula
    else -> null
  }
