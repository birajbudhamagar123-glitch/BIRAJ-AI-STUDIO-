package com.example.ui.library.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.data.repository.LibraryRepository
import com.example.model.LibraryCreation
import com.example.model.resolveStudioDrawable
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioSurfaceElevated
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CreationMediaArtwork(
  creation: LibraryCreation,
  modifier: Modifier = Modifier,
) {
  val drawableName = when (creation) {
    is LibraryCreation.ImageItem -> creation.drawableName
    is LibraryCreation.VideoItem -> creation.thumbnailDrawableName
  }
  val localUri = when (creation) {
    is LibraryCreation.ImageItem -> creation.localUri
    is LibraryCreation.VideoItem -> creation.localUri
  }

  when {
    drawableName == LibraryRepository.PROCEDURAL_PRISM_KEY -> {
      AmberPrismMotionArtwork(modifier = modifier)
    }

    else -> {
      val resId = resolveStudioDrawable(drawableName)
      if (resId != null) {
        Image(
          painter = painterResource(id = resId),
          contentDescription = creation.title,
          contentScale = ContentScale.Crop,
          modifier = modifier,
        )
      } else if (!localUri.isNullOrBlank()) {
        AsyncImage(
          model = localUri,
          contentDescription = creation.title,
          contentScale = ContentScale.Crop,
          modifier = modifier,
        )
      } else {
        Box(
          modifier = modifier.background(
            Brush.linearGradient(
              colors = listOf(StudioSurfaceElevated, StudioBlack),
            ),
          ),
        )
      }
    }
  }
}

@Composable
private fun AmberPrismMotionArtwork(modifier: Modifier = Modifier) {
  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF070609)),
  ) {
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(
          StudioOrange.copy(alpha = 0.42f),
          StudioGold.copy(alpha = 0.16f),
          Color.Transparent,
        ),
        center = Offset(size.width * 0.52f, size.height * 0.48f),
        radius = size.maxDimension * 0.62f,
      ),
    )

    val ribbonBrush = Brush.linearGradient(
      colors = listOf(StudioGoldBright, StudioGold, StudioOrange),
      start = Offset(0f, size.height * 0.7f),
      end = Offset(size.width, size.height * 0.2f),
    )

    for (layer in 0..4) {
      val offsetY = (layer - 2) * (size.height * 0.055f)
      val alpha = 0.92f - (layer * 0.14f)
      val path = Path().apply {
        moveTo(size.width * 0.04f, size.height * 0.68f + offsetY)
        cubicTo(
          size.width * 0.34f,
          size.height * 0.12f - offsetY,
          size.width * 0.66f,
          size.height * 0.88f + offsetY,
          size.width * 0.96f,
          size.height * 0.28f - offsetY,
        )
      }
      drawPath(
        path = path,
        brush = ribbonBrush,
        alpha = alpha.coerceIn(0.18f, 1f),
        style = Stroke(width = (6f - layer * 0.9f).coerceAtLeast(1.5f), cap = StrokeCap.Round),
      )
    }

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(StudioGoldBright.copy(alpha = 0.8f), Color.Transparent),
      ),
      radius = size.minDimension * 0.09f,
      center = Offset(size.width * 0.5f, size.height * 0.49f),
    )
  }
}

fun formatCreationDate(epochMs: Long): String {
  val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
  return formatter.format(Date(epochMs))
}

fun formatCreationDateTime(epochMs: Long): String {
  val formatter = SimpleDateFormat("MMM dd, yyyy · h:mm a", Locale.getDefault())
  return formatter.format(Date(epochMs))
}
