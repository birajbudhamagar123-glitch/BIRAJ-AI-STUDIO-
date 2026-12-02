package com.example.ui.studio.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.model.StudioThumbnailKind
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow

@Composable
fun StudioThumbnailArtwork(
  kind: StudioThumbnailKind,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  when (kind) {
    StudioThumbnailKind.DRAWABLE_CYBER_TEMPLE -> {
      Image(
        painter = painterResource(id = R.drawable.img_demo_cyber_temple),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
      )
    }

    StudioThumbnailKind.DRAWABLE_OBSIDIAN_KOI -> {
      Image(
        painter = painterResource(id = R.drawable.img_demo_obsidian_koi),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
      )
    }

    StudioThumbnailKind.DRAWABLE_SOLAR_NEBULA -> {
      Image(
        painter = painterResource(id = R.drawable.img_demo_video_nebula),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
      )
    }

    StudioThumbnailKind.DRAWABLE_LUMINOUS_FRAME -> {
      Image(
        painter = painterResource(id = R.drawable.img_empty_library),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
      )
    }

    StudioThumbnailKind.ART_PORTRAIT_AURORA -> PortraitAuroraCanvas(modifier)
    StudioThumbnailKind.ART_ANIME_CYBER -> AnimeCyberCanvas(modifier)
    StudioThumbnailKind.ART_THREE_D_SCULPTURE -> ThreeDSculptureCanvas(modifier)
    StudioThumbnailKind.ART_REALISTIC_CABIN -> RealisticMountainCabinCanvas(modifier)
    StudioThumbnailKind.ART_NATURE_GLOW -> NatureBioluminescentCanvas(modifier)
    StudioThumbnailKind.ART_ARCHITECTURE_MONOLITH -> ArchitectureMonolithCanvas(modifier)
  }
}

@Composable
private fun PortraitAuroraCanvas(modifier: Modifier) {
  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF07070D)),
  ) {
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(
          StudioPurpleGlow.copy(alpha = 0.55f),
          StudioBlueGlow.copy(alpha = 0.28f),
          Color.Transparent,
        ),
        center = Offset(size.width * 0.25f, size.height * 0.35f),
        radius = size.maxDimension * 0.72f,
      ),
    )
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(
          StudioGold.copy(alpha = 0.52f),
          StudioOrange.copy(alpha = 0.22f),
          Color.Transparent,
        ),
        center = Offset(size.width * 0.78f, size.height * 0.4f),
        radius = size.maxDimension * 0.58f,
      ),
    )
    // Stylized silhouette bust with glowing gold rim halo
    drawCircle(
      brush = Brush.linearGradient(colors = listOf(StudioGoldBright, StudioOrange)),
      radius = size.minDimension * 0.2f,
      center = Offset(size.width * 0.5f, size.height * 0.38f),
      style = Stroke(width = 5f),
    )
    drawCircle(
      color = Color(0xFF101018),
      radius = size.minDimension * 0.19f,
      center = Offset(size.width * 0.5f, size.height * 0.38f),
    )
    val shoulders = Path().apply {
      moveTo(size.width * 0.18f, size.height)
      cubicTo(
        size.width * 0.25f,
        size.height * 0.6f,
        size.width * 0.75f,
        size.height * 0.6f,
        size.width * 0.82f,
        size.height,
      )
      close()
    }
    drawPath(shoulders, color = Color(0xFF0E0E15))
    drawPath(
      shoulders,
      brush = Brush.horizontalGradient(colors = listOf(StudioBlueGlow, StudioGoldBright)),
      style = Stroke(width = 4f),
    )
  }
}

@Composable
private fun AnimeCyberCanvas(modifier: Modifier) {
  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF080514)),
  ) {
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(
          Color(0xFF1D1042),
          StudioPurpleGlow.copy(alpha = 0.45f),
          StudioOrange.copy(alpha = 0.32f),
        ),
      ),
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(StudioGoldBright, StudioOrange.copy(alpha = 0.4f), Color.Transparent),
      ),
      radius = size.minDimension * 0.34f,
      center = Offset(size.width * 0.55f, size.height * 0.38f),
    )
    // City skyline silhouettes
    val skyline = listOf(0.12f to 0.52f, 0.28f to 0.42f, 0.45f to 0.58f, 0.64f to 0.38f, 0.82f to 0.48f)
    skyline.forEachIndexed { idx, (xFrac, hFrac) ->
      val w = size.width * 0.16f
      val x = size.width * xFrac - w / 2f
      val top = size.height * hFrac
      drawRect(
        color = Color(0xFF0A0812),
        topLeft = Offset(x, top),
        size = Size(w, size.height - top),
      )
      drawLine(
        color = if (idx % 2 == 0) StudioBlueGlow else StudioGold,
        start = Offset(x + w * 0.2f, top + 14f),
        end = Offset(x + w * 0.8f, top + 14f),
        strokeWidth = 3f,
      )
    }
  }
}

@Composable
private fun ThreeDSculptureCanvas(modifier: Modifier) {
  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF0A0A0E)),
  ) {
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(
          StudioBlueGlow.copy(alpha = 0.25f),
          StudioPurpleGlow.copy(alpha = 0.22f),
          Color.Transparent,
        ),
        center = Offset(size.width * 0.5f, size.height * 0.45f),
        radius = size.maxDimension * 0.65f,
      ),
    )
    // Orbital 3D gold rings + obsidian sphere
    drawOval(
      brush = Brush.linearGradient(colors = listOf(StudioGoldBright, StudioOrange)),
      topLeft = Offset(size.width * 0.14f, size.height * 0.34f),
      size = Size(size.width * 0.72f, size.height * 0.32f),
      style = Stroke(width = 7f),
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFF343440), Color(0xFF101016), Color(0xFF050507)),
        center = Offset(size.width * 0.42f, size.height * 0.38f),
        radius = size.minDimension * 0.3f,
      ),
      radius = size.minDimension * 0.24f,
      center = Offset(size.width * 0.5f, size.height * 0.48f),
    )
    drawCircle(
      brush = Brush.linearGradient(colors = listOf(StudioGoldBright.copy(alpha = 0.85f), Color.Transparent)),
      radius = size.minDimension * 0.24f,
      center = Offset(size.width * 0.5f, size.height * 0.48f),
      style = Stroke(width = 3f),
    )
  }
}

@Composable
private fun RealisticMountainCabinCanvas(modifier: Modifier) {
  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF0C0A09)),
  ) {
    // Sunset mountain sky matching reference screenshot
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(
          Color(0xFF1B1928),
          StudioOrange.copy(alpha = 0.62f),
          StudioGoldBright.copy(alpha = 0.75f),
          Color(0xFF1A1412),
        ),
      ),
    )
    // Sun glow
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFFFFF0C2), StudioGold, Color.Transparent),
      ),
      radius = size.minDimension * 0.28f,
      center = Offset(size.width * 0.62f, size.height * 0.42f),
    )
    // Mountain ridge
    val mountain = Path().apply {
      moveTo(0f, size.height * 0.68f)
      lineTo(size.width * 0.24f, size.height * 0.44f)
      lineTo(size.width * 0.48f, size.height * 0.62f)
      lineTo(size.width * 0.76f, size.height * 0.36f)
      lineTo(size.width, size.height * 0.6f)
      lineTo(size.width, size.height)
      lineTo(0f, size.height)
      close()
    }
    drawPath(mountain, color = Color(0xFF121014))
    // Cabin warm window glow
    val cabinX = size.width * 0.36f
    val cabinY = size.height * 0.66f
    drawRect(
      color = Color(0xFF0A0809),
      topLeft = Offset(cabinX, cabinY),
      size = Size(size.width * 0.28f, size.height * 0.16f),
    )
    drawRoundRect(
      color = StudioGoldBright,
      topLeft = Offset(cabinX + size.width * 0.08f, cabinY + size.height * 0.05f),
      size = Size(size.width * 0.06f, size.height * 0.055f),
      cornerRadius = CornerRadius(4f, 4f),
    )
    drawRoundRect(
      color = StudioOrange,
      topLeft = Offset(cabinX + size.width * 0.17f, cabinY + size.height * 0.05f),
      size = Size(size.width * 0.05f, size.height * 0.055f),
      cornerRadius = CornerRadius(4f, 4f),
    )
  }
}

@Composable
private fun NatureBioluminescentCanvas(modifier: Modifier) {
  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF050A12)),
  ) {
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(
          StudioBlueGlow.copy(alpha = 0.5f),
          StudioPurpleGlow.copy(alpha = 0.3f),
          Color.Transparent,
        ),
        center = Offset(size.width * 0.48f, size.height * 0.56f),
        radius = size.maxDimension * 0.65f,
      ),
    )
    // Glowing canopy arcs & firefly orbs
    for (i in 0..5) {
      val x = size.width * (0.14f + i * 0.15f)
      val y = size.height * (0.28f + (i % 3) * 0.16f)
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            if (i % 2 == 0) StudioBlueGlow else StudioGoldBright,
            Color.Transparent,
          ),
        ),
        radius = size.minDimension * 0.09f,
        center = Offset(x, y),
      )
    }
    val hill = Path().apply {
      moveTo(0f, size.height * 0.78f)
      cubicTo(
        size.width * 0.35f,
        size.height * 0.62f,
        size.width * 0.65f,
        size.height * 0.86f,
        size.width,
        size.height * 0.72f,
      )
      lineTo(size.width, size.height)
      lineTo(0f, size.height)
      close()
    }
    drawPath(hill, color = Color(0xFF080D14))
  }
}

@Composable
private fun ArchitectureMonolithCanvas(modifier: Modifier) {
  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF06060A)),
  ) {
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(
          StudioPurpleGlow.copy(alpha = 0.28f),
          StudioBlueGlow.copy(alpha = 0.16f),
          Color(0xFF08080C),
        ),
      ),
    )
    val monolith = Path().apply {
      moveTo(size.width * 0.24f, size.height)
      lineTo(size.width * 0.34f, size.height * 0.2f)
      lineTo(size.width * 0.66f, size.height * 0.14f)
      lineTo(size.width * 0.76f, size.height)
      close()
    }
    drawPath(monolith, color = Color(0xFF121218))
    drawLine(
      brush = Brush.verticalGradient(colors = listOf(StudioGoldBright, StudioOrange)),
      start = Offset(size.width * 0.5f, size.height * 0.22f),
      end = Offset(size.width * 0.5f, size.height * 0.92f),
      strokeWidth = 6f,
      cap = StrokeCap.Round,
    )
  }
}
