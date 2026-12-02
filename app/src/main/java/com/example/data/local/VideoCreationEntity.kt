package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video_creations")
data class VideoCreationEntity(
  @PrimaryKey val id: String,
  val title: String,
  val prompt: String,
  val styleModel: String,
  val durationSeconds: Int,
  val fps: Int,
  val resolution: String,
  val thumbnailDrawableName: String?,
  val localUri: String?,
  val createdAtEpochMs: Long,
  val isFavorite: Boolean,
  val isDemoSample: Boolean,
  val isSavedToDevice: Boolean,
)
