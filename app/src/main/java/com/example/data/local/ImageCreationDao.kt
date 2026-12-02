package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ImageCreationDao {
  @Query("SELECT * FROM image_creations ORDER BY createdAtEpochMs DESC")
  fun observeAll(): Flow<List<ImageCreationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<ImageCreationEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: ImageCreationEntity)

  @Query("UPDATE image_creations SET isFavorite = :isFavorite WHERE id = :id")
  suspend fun updateFavorite(id: String, isFavorite: Boolean)

  @Query("UPDATE image_creations SET isSavedToDevice = :saved WHERE id = :id")
  suspend fun updateSavedToDevice(id: String, saved: Boolean)

  @Query("DELETE FROM image_creations WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM image_creations WHERE isDemoSample = 1")
  suspend fun deleteAllDemoSamples()
}
