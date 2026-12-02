package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoCreationDao {
  @Query("SELECT * FROM video_creations ORDER BY createdAtEpochMs DESC")
  fun observeAll(): Flow<List<VideoCreationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<VideoCreationEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: VideoCreationEntity)

  @Query("UPDATE video_creations SET isFavorite = :isFavorite WHERE id = :id")
  suspend fun updateFavorite(id: String, isFavorite: Boolean)

  @Query("UPDATE video_creations SET isSavedToDevice = :saved WHERE id = :id")
  suspend fun updateSavedToDevice(id: String, saved: Boolean)

  @Query("DELETE FROM video_creations WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM video_creations WHERE isDemoSample = 1")
  suspend fun deleteAllDemoSamples()
}
