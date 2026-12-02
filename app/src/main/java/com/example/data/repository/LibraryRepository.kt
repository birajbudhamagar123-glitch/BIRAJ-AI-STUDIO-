package com.example.data.repository

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.local.ImageCreationDao
import com.example.data.local.ImageCreationEntity
import com.example.data.local.VideoCreationDao
import com.example.data.local.VideoCreationEntity
import com.example.model.LibraryCreation
import com.example.model.resolveStudioDrawable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class LibraryRepository(
  private val context: Context,
  private val imageDao: ImageCreationDao,
  private val videoDao: VideoCreationDao,
) {
  private val prefs = context.getSharedPreferences("biraj_library_prefs", Context.MODE_PRIVATE)

  val imagesFlow: Flow<List<LibraryCreation.ImageItem>> =
    imageDao.observeAll().map { entities -> entities.map { it.toDomain() } }

  val videosFlow: Flow<List<LibraryCreation.VideoItem>> =
    videoDao.observeAll().map { entities -> entities.map { it.toDomain() } }

  suspend fun seedInitialDemoDataIfNeeded() {
    withContext(Dispatchers.IO) {
      val alreadySeeded = prefs.getBoolean(KEY_DEMO_SEEDED, false)
      if (!alreadySeeded) {
        insertDemoSamples()
        prefs.edit().putBoolean(KEY_DEMO_SEEDED, true).apply()
      }
    }
  }

  suspend fun restoreDemoSamples() {
    withContext(Dispatchers.IO) {
      insertDemoSamples()
      prefs.edit().putBoolean(KEY_DEMO_SEEDED, true).apply()
    }
  }

  private suspend fun insertDemoSamples() {
    val now = System.currentTimeMillis()
    val hourMs = 3_600_000L
    val dayMs = 86_400_000L

    val demoImages = listOf(
      ImageCreationEntity(
        id = "demo_img_sanctuary",
        title = "Himalayan Sky Sanctuary",
        prompt = "Floating golden-hour citadel piercing dramatic obsidian storm clouds with amber lantern glow",
        styleModel = "Studio Flux · Concept Art",
        aspectRatio = "3:4",
        resolution = "2048 × 2730",
        drawableName = "img_demo_cyber_temple",
        localUri = null,
        createdAtEpochMs = now - (2 * hourMs),
        isFavorite = true,
        isDemoSample = true,
        isSavedToDevice = false,
      ),
      ImageCreationEntity(
        id = "demo_img_koi",
        title = "Molten Gold Koi",
        prompt = "Sculptural liquid gold and ember-orange cybernetic koi gliding through glossy black obsidian water",
        styleModel = "Obsidian 3D Render",
        aspectRatio = "3:4",
        resolution = "2048 × 2730",
        drawableName = "img_demo_obsidian_koi",
        localUri = null,
        createdAtEpochMs = now - (1 * dayMs),
        isFavorite = false,
        isDemoSample = true,
        isSavedToDevice = false,
      ),
    )

    val demoVideos = listOf(
      VideoCreationEntity(
        id = "demo_vid_eclipse",
        title = "Solar Eclipse Horizon",
        prompt = "Radiant golden eclipse and fiery cosmic dust nebula swirling above a dark volcanic ridge",
        styleModel = "Cinematix Motion v2",
        durationSeconds = 8,
        fps = 24,
        resolution = "1920 × 1080",
        thumbnailDrawableName = "img_demo_video_nebula",
        localUri = null,
        createdAtEpochMs = now - (5 * hourMs),
        isFavorite = true,
        isDemoSample = true,
        isSavedToDevice = false,
      ),
      VideoCreationEntity(
        id = "demo_vid_prism",
        title = "Amber Prism Motion Reel",
        prompt = "Slow orbital camera sweep through refracting 24k gold light ribbons in deep pitch-black space",
        styleModel = "Studio Motion Pro",
        durationSeconds = 12,
        fps = 60,
        resolution = "2560 × 1440",
        thumbnailDrawableName = PROCEDURAL_PRISM_KEY,
        localUri = null,
        createdAtEpochMs = now - (2 * dayMs),
        isFavorite = false,
        isDemoSample = true,
        isSavedToDevice = false,
      ),
    )

    imageDao.insertAll(demoImages)
    videoDao.insertAll(demoVideos)
  }

  suspend fun toggleFavorite(creation: LibraryCreation) {
    withContext(Dispatchers.IO) {
      when (creation) {
        is LibraryCreation.ImageItem -> imageDao.updateFavorite(creation.id, !creation.isFavorite)
        is LibraryCreation.VideoItem -> videoDao.updateFavorite(creation.id, !creation.isFavorite)
      }
    }
  }

  suspend fun deleteCreation(creation: LibraryCreation) {
    withContext(Dispatchers.IO) {
      when (creation) {
        is LibraryCreation.ImageItem -> imageDao.deleteById(creation.id)
        is LibraryCreation.VideoItem -> videoDao.deleteById(creation.id)
      }
    }
  }

  suspend fun clearAllDemoSamples() {
    withContext(Dispatchers.IO) {
      imageDao.deleteAllDemoSamples()
      videoDao.deleteAllDemoSamples()
    }
  }

  suspend fun saveLocalUserImageCreation(
    title: String,
    prompt: String,
    styleModel: String,
    sourceUri: Uri,
  ) {
    withContext(Dispatchers.IO) {
      val id = "user_img_${UUID.randomUUID()}"
      val copiedPath = copyUriToInternalLibrary(sourceUri, "$id.jpg")
      val entity = ImageCreationEntity(
        id = id,
        title = title.ifBlank { "Untitled Artwork" },
        prompt = prompt.ifBlank { "Imported local artwork metadata" },
        styleModel = styleModel.ifBlank { "Local Studio Import" },
        aspectRatio = "3:4",
        resolution = "HD Local",
        drawableName = null,
        localUri = copiedPath ?: sourceUri.toString(),
        createdAtEpochMs = System.currentTimeMillis(),
        isFavorite = false,
        isDemoSample = false,
        isSavedToDevice = false,
      )
      imageDao.insert(entity)
    }
  }

  suspend fun exportCreationToDeviceGallery(creation: LibraryCreation): Result<String> {
    return withContext(Dispatchers.IO) {
      runCatching {
        val bitmap = loadCreationBitmap(creation)
          ?: error("Unable to load creation media bitmap")
        val safeName = creation.title
          .lowercase()
          .replace(Regex("[^a-z0-9]+"), "_")
          .trim('_')
          .ifBlank { "creation" }
        val fileName = "biraj_studio_${safeName}_${System.currentTimeMillis()}.png"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(
              MediaStore.Images.Media.RELATIVE_PATH,
              "${Environment.DIRECTORY_PICTURES}/Biraj AI Studio",
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
          }
          val resolver = context.contentResolver
          val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Failed to create MediaStore entry")

          resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
          } ?: error("Failed to open output stream")

          values.clear()
          values.put(MediaStore.Images.Media.IS_PENDING, 0)
          resolver.update(uri, values, null, null)
        } else {
          val targetDir = File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "Biraj AI Studio",
          ).apply { mkdirs() }
          val outFile = File(targetDir, fileName)
          FileOutputStream(outFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
          }
        }

        when (creation) {
          is LibraryCreation.ImageItem -> imageDao.updateSavedToDevice(creation.id, true)
          is LibraryCreation.VideoItem -> videoDao.updateSavedToDevice(creation.id, true)
        }
        fileName
      }
    }
  }

  fun createShareIntent(creation: LibraryCreation): Intent {
    val label = if (creation.isDemoSample) "[Demo Sample] ${creation.title}" else creation.title
    val shareText = buildString {
      append("$label — Biraj AI Studio\n")
      append("Style: ${creation.styleModel}\n")
      append("Prompt: ${creation.prompt}")
    }
    return Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, label)
      putExtra(Intent.EXTRA_TEXT, shareText)
    }
  }

  private fun copyUriToInternalLibrary(uri: Uri, targetName: String): String? {
    return runCatching {
      val dir = File(context.filesDir, "library_media").apply { mkdirs() }
      val dest = File(dir, targetName)
      context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(dest).use { output -> input.copyTo(output) }
      }
      Uri.fromFile(dest).toString()
    }.getOrNull()
  }

  private fun loadCreationBitmap(creation: LibraryCreation): Bitmap? {
    val drawableName = when (creation) {
      is LibraryCreation.ImageItem -> creation.drawableName
      is LibraryCreation.VideoItem -> creation.thumbnailDrawableName
    }
    val localUri = when (creation) {
      is LibraryCreation.ImageItem -> creation.localUri
      is LibraryCreation.VideoItem -> creation.localUri
    }

    if (drawableName == PROCEDURAL_PRISM_KEY) {
      return renderProceduralPrismBitmap()
    }

    val resId = resolveStudioDrawable(drawableName)
    if (resId != null) {
      return BitmapFactory.decodeResource(context.resources, resId)
    }

    if (!localUri.isNullOrBlank()) {
      return context.contentResolver.openInputStream(Uri.parse(localUri))?.use { stream ->
        BitmapFactory.decodeStream(stream)
      }
    }
    return null
  }

  private fun renderProceduralPrismBitmap(): Bitmap {
    val width = 1280
    val height = 720
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.rgb(6, 6, 9))

    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = RadialGradient(
        width * 0.5f,
        height * 0.48f,
        width * 0.48f,
        intArrayOf(
          android.graphics.Color.argb(140, 255, 109, 31),
          android.graphics.Color.argb(70, 245, 183, 49),
          android.graphics.Color.TRANSPARENT,
        ),
        floatArrayOf(0f, 0.45f, 1f),
        Shader.TileMode.CLAMP,
      )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)

    val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 10f
      shader = LinearGradient(
        0f,
        0f,
        width.toFloat(),
        height.toFloat(),
        intArrayOf(
          android.graphics.Color.rgb(255, 216, 117),
          android.graphics.Color.rgb(245, 183, 49),
          android.graphics.Color.rgb(255, 109, 31),
        ),
        null,
        Shader.TileMode.CLAMP,
      )
    }
    val path = Path().apply {
      moveTo(width * 0.1f, height * 0.65f)
      cubicTo(
        width * 0.35f,
        height * 0.15f,
        width * 0.65f,
        height * 0.85f,
        width * 0.9f,
        height * 0.3f,
      )
    }
    canvas.drawPath(path, ribbonPaint)
    return bitmap
  }

  private fun ImageCreationEntity.toDomain() =
    LibraryCreation.ImageItem(
      id = id,
      title = title,
      prompt = prompt,
      styleModel = styleModel,
      aspectRatio = aspectRatio,
      resolution = resolution,
      drawableName = drawableName,
      localUri = localUri,
      createdAtEpochMs = createdAtEpochMs,
      isFavorite = isFavorite,
      isDemoSample = isDemoSample,
      isSavedToDevice = isSavedToDevice,
    )

  private fun VideoCreationEntity.toDomain() =
    LibraryCreation.VideoItem(
      id = id,
      title = title,
      prompt = prompt,
      styleModel = styleModel,
      durationSeconds = durationSeconds,
      fps = fps,
      resolution = resolution,
      thumbnailDrawableName = thumbnailDrawableName,
      localUri = localUri,
      createdAtEpochMs = createdAtEpochMs,
      isFavorite = isFavorite,
      isDemoSample = isDemoSample,
      isSavedToDevice = isSavedToDevice,
    )

  companion object {
    private const val KEY_DEMO_SEEDED = "demo_seeded_v1"
    const val PROCEDURAL_PRISM_KEY = "procedural_amber_prism"
  }
}
