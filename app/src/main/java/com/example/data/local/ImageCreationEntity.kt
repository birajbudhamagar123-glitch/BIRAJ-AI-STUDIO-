package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "image_creations")
data class ImageCreationEntity(
  @PrimaryKey val id: String,
  val title: String,
  val prompt: String,
  val styleModel: String,
  val aspectRatio: String,
  val resolution: String,
  val drawableName: String?,
  val localUri: String?,
  val createdAtEpochMs: Long,
  val isFavorite: Boolean,
  val isDemoSample: Boolean,
  val isSavedToDevice: Boolean,
)
