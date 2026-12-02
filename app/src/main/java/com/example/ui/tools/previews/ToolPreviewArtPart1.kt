package com.example.ui.tools.previews

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.CreativeToolType
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RenderPreviewPart1(toolType: CreativeToolType, modifier: Modifier): Boolean {
  when (toolType) {
    CreativeToolType.AI_IMAGE_GENERATOR -> Preview01Landscape(modifier)
    CreativeToolType.AI_VIDEO_GENERATOR -> Preview02VideoScene(modifier)
    CreativeToolType.IMAGE_TO_VIDEO -> Preview03ImageToVideo(modifier)
    CreativeToolType.AI_PHOTO_ENHANCER -> Preview04PhotoEnhancer(modifier)
    CreativeToolType.BACKGROUND_REMOVER -> Preview05BgRemover(modifier)
    CreativeToolType.BACKGROUND_CHANGER -> Preview06BgChanger(modifier)
    CreativeToolType.PHOTO_RESTORATION -> Preview07PhotoRestore(modifier)
    CreativeToolType.AI_ANIME_MAKER -> Preview08AnimeCharacter(modifier)
    CreativeToolType.AI_3D_ART_MAKER -> Preview09ThreeDObject(modifier)
    CreativeToolType.AI_PORTRAIT_MAKER -> Preview10Portrait(modifier)
    CreativeToolType.AI_FACE_SWAP -> Preview11FaceSwap(modifier)
    CreativeToolType.AI_AVATAR_MAKER -> Preview12Avatar(modifier)
    CreativeToolType.AI_CARTOON_MAKER -> Preview13Cartoon(modifier)
    CreativeToolType.AI_LOGO_MAKER -> Preview14LogoDesign(modifier)
    CreativeToolType.AI_POSTER_MAKER -> Preview15Poster(modifier)
    CreativeToolType.AI_THUMBNAIL_MAKER -> Preview16Thumbnail(modifier)
    CreativeToolType.AI_FASHION_DESIGNER -> Preview17Fashion(modifier)
    CreativeToolType.AI_ROOM_DESIGNER -> Preview18RoomInterior(modifier)
    CreativeToolType.AI_LANDSCAPE_MAKER -> Preview19LandscapeMaker(modifier)
    CreativeToolType.AI_PRODUCT_PHOTO_MAKER -> Preview20ProductPhoto(modifier)
    else -> return false
  }
  return true
}

@Composable
private fun Preview01Landscape(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0618))) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1F1147), StudioPurpleGlow.copy(alpha = 0.5f), StudioOrange.copy(alpha = 0.45f), Color(0xFF090612))))
    drawCircle(Brush.radialGradient(listOf(StudioGoldBright, StudioOrange, Color.Transparent)), size.minDimension * 0.24f, Offset(size.width * 0.68f, size.height * 0.28f))
    val farMtn = Path().apply {
      moveTo(0f, size.height * 0.66f)
      lineTo(size.width * 0.28f, size.height * 0.36f)
      lineTo(size.width * 0.56f, size.height * 0.55f)
      lineTo(size.width * 0.82f, size.height * 0.33f)
      lineTo(size.width, size.height * 0.6f)
      lineTo(size.width, size.height)
      lineTo(0f, size.height)
      close()
    }
    drawPath(farMtn, Color(0xFF1B1238))
    val nearMtn = Path().apply {
      moveTo(0f, size.height * 0.72f)
      lineTo(size.width * 0.42f, size.height * 0.48f)
      lineTo(size.width * 0.74f, size.height * 0.7f)
      lineTo(size.width, size.height * 0.56f)
      lineTo(size.width, size.height)
      lineTo(0f, size.height)
      close()
    }
    drawPath(nearMtn, Color(0xFF0C0918))
    drawRect(Brush.verticalGradient(listOf(StudioGoldBright.copy(alpha = 0.3f), Color(0xFF07050F))), Offset(0f, size.height * 0.72f), Size(size.width, size.height * 0.28f))
    for (i in 0..3) {
      val y = size.height * (0.76f + i * 0.05f)
      drawLine(StudioGoldBright.copy(alpha = 0.45f - i * 0.09f), Offset(size.width * (0.5f - i * 0.08f), y), Offset(size.width * (0.85f - i * 0.05f), y), strokeWidth = 2.5f)
    }
  }
}

@Composable
private fun Preview02VideoScene(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF050814))) {
    drawRect(Brush.radialGradient(listOf(StudioBlueGlow.copy(alpha = 0.45f), StudioPurpleGlow.copy(alpha = 0.25f), Color.Transparent), Offset(size.width * 0.52f, size.height * 0.4f), size.maxDimension * 0.7f))
    drawRoundRect(Brush.horizontalGradient(listOf(StudioBlueGlow, StudioPurpleGlow)), Offset(size.width * 0.08f, size.height * 0.16f), Size(size.width * 0.84f, size.height * 0.54f), CornerRadius(12f, 12f), style = Stroke(3f))
    drawCircle(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange)), size.minDimension * 0.14f, Offset(size.width * 0.5f, size.height * 0.43f))
    val play = Path().apply {
      moveTo(size.width * 0.47f, size.height * 0.36f)
      lineTo(size.width * 0.58f, size.height * 0.43f)
      lineTo(size.width * 0.47f, size.height * 0.5f)
      close()
    }
    drawPath(play, Color(0xFF09080E))
    drawLine(Color(0xFF282B3A), Offset(size.width * 0.12f, size.height * 0.8f), Offset(size.width * 0.88f, size.height * 0.8f), 6f, StrokeCap.Round)
    drawLine(StudioGoldBright, Offset(size.width * 0.12f, size.height * 0.8f), Offset(size.width * 0.62f, size.height * 0.8f), 6f, StrokeCap.Round)
    drawCircle(StudioGoldBright, 7f, Offset(size.width * 0.62f, size.height * 0.8f))
  }
}

@Composable
private fun Preview03ImageToVideo(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF090712))) {
    drawRoundRect(Color(0xFF181428), Offset(size.width * 0.08f, size.height * 0.22f), Size(size.width * 0.36f, size.height * 0.54f), CornerRadius(10f, 10f))
    drawRoundRect(StudioPurpleGlow, Offset(size.width * 0.08f, size.height * 0.22f), Size(size.width * 0.36f, size.height * 0.54f), CornerRadius(10f, 10f), style = Stroke(2.5f))
    drawCircle(StudioGoldBright, size.minDimension * 0.06f, Offset(size.width * 0.26f, size.height * 0.36f))
    drawRoundRect(Brush.linearGradient(listOf(Color(0xFF1D1336), Color(0xFF2A1810))), Offset(size.width * 0.54f, size.height * 0.22f), Size(size.width * 0.38f, size.height * 0.54f), CornerRadius(10f, 10f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.54f, size.height * 0.22f), Size(size.width * 0.38f, size.height * 0.54f), CornerRadius(10f, 10f), style = Stroke(3f))
    val play = Path().apply {
      moveTo(size.width * 0.69f, size.height * 0.4f)
      lineTo(size.width * 0.81f, size.height * 0.49f)
      lineTo(size.width * 0.69f, size.height * 0.58f)
      close()
    }
    drawPath(play, StudioGoldBright)
    for (i in 0..2) {
      val y = size.height * (0.4f + i * 0.09f)
      drawLine(StudioBlueGlow, Offset(size.width * 0.43f, y), Offset(size.width * 0.55f, y), 3f, StrokeCap.Round)
    }
  }
}

@Composable
private fun Preview04PhotoEnhancer(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D0D12))) {
    // Low-res pixelated left half
    val cell = size.minDimension / 9f
    for (r in 0..9) {
      for (c in 0..4) {
        val shade = 0x16 + ((r * 7 + c * 11) % 18)
        drawRect(Color(shade, shade, shade + 6), Offset(c * cell, r * cell), Size(cell, cell))
      }
    }
    // Crisp high-res glowing right half
    drawRect(Brush.radialGradient(listOf(StudioGoldBright.copy(alpha = 0.6f), StudioPurpleGlow.copy(alpha = 0.35f), Color(0xFF0D0D14)), Offset(size.width * 0.76f, size.height * 0.46f), size.maxDimension * 0.6f), Offset(size.width * 0.5f, 0f), Size(size.width * 0.5f, size.height))
    drawCircle(StudioGoldBright, size.minDimension * 0.16f, Offset(size.width * 0.74f, size.height * 0.45f), style = Stroke(3f))
    drawLine(StudioGoldBright, Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height), 4f)
    drawCircle(StudioGoldBright, 9f, Offset(size.width * 0.5f, size.height * 0.5f))
  }
}

@Composable
private fun Preview05BgRemover(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0A0E))) {
    val cell = size.minDimension / 7f
    for (r in 0..8) {
      for (c in 0..8) {
        if ((r + c) % 2 == 0) drawRect(Color(0xFF171720), Offset(c * cell, r * cell), Size(cell, cell))
      }
    }
    val headCenter = Offset(size.width * 0.5f, size.height * 0.36f)
    drawCircle(Brush.radialGradient(listOf(StudioPurpleGlow.copy(alpha = 0.7f), Color.Transparent)), size.minDimension * 0.36f, Offset(size.width * 0.5f, size.height * 0.5f))
    drawCircle(Color(0xFF151320), size.minDimension * 0.15f, headCenter)
    drawArc(Color(0xFF151320), 180f, 180f, true, Offset(size.width * 0.25f, size.height * 0.52f), Size(size.width * 0.5f, size.height * 0.62f))
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
    drawCircle(StudioGoldBright, size.minDimension * 0.165f, headCenter, style = Stroke(3f, pathEffect = dash))
  }
}

@Composable
private fun Preview06BgChanger(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF090616))) {
    drawRect(Brush.verticalGradient(listOf(StudioPurpleGlow.copy(alpha = 0.55f), StudioOrange.copy(alpha = 0.5f), Color(0xFF0A0712))))
    // Skyline buildings in replaced background
    for (i in 0..5) {
      val h = size.height * (0.24f + ((i * 17) % 25) / 100f)
      drawRect(Color(0xFF18102D), Offset(i * size.width * 0.17f, size.height - h), Size(size.width * 0.14f, h))
    }
    // Person silhouette standing in foreground
    drawCircle(StudioGoldBright, size.minDimension * 0.13f, Offset(size.width * 0.5f, size.height * 0.38f), style = Stroke(3f))
    drawCircle(Color(0xFF0E0B14), size.minDimension * 0.125f, Offset(size.width * 0.5f, size.height * 0.38f))
    drawArc(Color(0xFF0E0B14), 180f, 180f, true, Offset(size.width * 0.26f, size.height * 0.54f), Size(size.width * 0.48f, size.height * 0.65f))
  }
}

@Composable
private fun Preview07PhotoRestore(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF15110C))) {
    // Old scratched sepia side
    drawRect(Color(0xFF282016), Offset.Zero, Size(size.width * 0.5f, size.height))
    drawLine(Color(0xFF544634), Offset(size.width * 0.14f, size.height * 0.15f), Offset(size.width * 0.42f, size.height * 0.7f), 2f)
    drawLine(Color(0xFF544634), Offset(size.width * 0.35f, size.height * 0.2f), Offset(size.width * 0.15f, size.height * 0.85f), 2f)
    // Restored warm radiant portrait side
    drawRect(Brush.radialGradient(listOf(StudioGoldBright.copy(alpha = 0.45f), Color(0xFF12101A)), Offset(size.width * 0.75f, size.height * 0.45f), size.maxDimension * 0.55f), Offset(size.width * 0.5f, 0f), Size(size.width * 0.5f, size.height))
    drawCircle(StudioGoldBright, size.minDimension * 0.22f, Offset(size.width * 0.5f, size.height * 0.46f), style = Stroke(3.5f))
    drawLine(StudioGoldBright, Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height), 4f)
  }
}

@Composable
private fun Preview08AnimeCharacter(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D061E))) {
    drawRect(Brush.radialGradient(listOf(StudioPurpleGlow.copy(alpha = 0.6f), Color.Transparent), Offset(size.width * 0.5f, size.height * 0.45f), size.maxDimension * 0.7f))
    // Stylized anime hair spikes + face
    val hair = Path().apply {
      moveTo(size.width * 0.22f, size.height * 0.58f)
      lineTo(size.width * 0.3f, size.height * 0.22f)
      lineTo(size.width * 0.5f, size.height * 0.14f)
      lineTo(size.width * 0.7f, size.height * 0.22f)
      lineTo(size.width * 0.78f, size.height * 0.58f)
      close()
    }
    drawPath(hair, StudioPurpleGlow)
    drawCircle(Color(0xFFFFDFC4), size.minDimension * 0.18f, Offset(size.width * 0.5f, size.height * 0.46f))
    // Large sparkling anime eyes
    drawOval(Color(0xFF281252), Offset(size.width * 0.39f, size.height * 0.42f), Size(size.width * 0.08f, size.height * 0.09f))
    drawOval(Color(0xFF281252), Offset(size.width * 0.53f, size.height * 0.42f), Size(size.width * 0.08f, size.height * 0.09f))
    drawCircle(Color.White, 3.5f, Offset(size.width * 0.42f, size.height * 0.45f))
    drawCircle(Color.White, 3.5f, Offset(size.width * 0.56f, size.height * 0.45f))
    drawCircle(StudioGoldBright, size.minDimension * 0.05f, Offset(size.width * 0.8f, size.height * 0.22f))
  }
}

@Composable
private fun Preview09ThreeDObject(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF08070C))) {
    drawRect(Brush.radialGradient(listOf(StudioGold.copy(alpha = 0.45f), StudioPurpleGlow.copy(alpha = 0.25f), Color.Transparent), Offset(size.width * 0.5f, size.height * 0.48f), size.maxDimension * 0.65f))
    val cx = size.width * 0.5f
    val cy = size.height * 0.46f
    val r = size.minDimension * 0.25f
    val hex = Path().apply {
      for (i in 0..5) {
        val a = (i * 60f - 30f) * (Math.PI / 180.0)
        val px = cx + (cos(a) * r).toFloat()
        val py = cy + (sin(a) * r).toFloat()
        if (i == 0) moveTo(px, py) else lineTo(px, py)
      }
      close()
    }
    drawPath(hex, Brush.linearGradient(listOf(StudioGoldBright, StudioOrange, StudioPurpleGlow)))
    drawLine(Color.Black.copy(alpha = 0.5f), Offset(cx, cy), Offset(cx, cy + r), 3f)
    drawLine(Color.White.copy(alpha = 0.5f), Offset(cx, cy), Offset(cx - r * 0.86f, cy - r * 0.5f), 2.5f)
    drawLine(Color.White.copy(alpha = 0.5f), Offset(cx, cy), Offset(cx + r * 0.86f, cy - r * 0.5f), 2.5f)
    drawOval(Color.Black.copy(alpha = 0.65f), Offset(size.width * 0.28f, size.height * 0.77f), Size(size.width * 0.44f, size.height * 0.08f))
  }
}

@Composable
private fun Preview10Portrait(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0810))) {
    drawCircle(Brush.radialGradient(listOf(StudioGoldBright.copy(alpha = 0.5f), StudioPurpleGlow.copy(alpha = 0.3f), Color.Transparent)), size.minDimension * 0.4f, Offset(size.width * 0.5f, size.height * 0.44f))
    drawCircle(StudioGoldBright, size.minDimension * 0.28f, Offset(size.width * 0.5f, size.height * 0.45f), style = Stroke(3.5f))
    drawCircle(Color(0xFF20182E), size.minDimension * 0.14f, Offset(size.width * 0.5f, size.height * 0.37f))
    drawArc(Color(0xFF20182E), 180f, 180f, true, Offset(size.width * 0.28f, size.height * 0.53f), Size(size.width * 0.44f, size.height * 0.4f))
    drawCircle(StudioGoldBright.copy(alpha = 0.7f), 5f, Offset(size.width * 0.22f, size.height * 0.25f))
    drawCircle(StudioPurpleGlow.copy(alpha = 0.7f), 7f, Offset(size.width * 0.8f, size.height * 0.3f))
  }
}

@Composable
private fun Preview11FaceSwap(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0B0814))) {
    drawCircle(StudioPurpleGlow, size.minDimension * 0.16f, Offset(size.width * 0.28f, size.height * 0.42f), style = Stroke(3.5f))
    drawCircle(Color(0xFF23183A), size.minDimension * 0.15f, Offset(size.width * 0.28f, size.height * 0.42f))
    drawCircle(StudioGoldBright, size.minDimension * 0.16f, Offset(size.width * 0.72f, size.height * 0.58f), style = Stroke(3.5f))
    drawCircle(Color(0xFF2B2012), size.minDimension * 0.15f, Offset(size.width * 0.72f, size.height * 0.58f))
    // Curved swap arrows
    drawArc(StudioGoldBright, 200f, 120f, false, Offset(size.width * 0.3f, size.height * 0.2f), Size(size.width * 0.44f, size.height * 0.32f), style = Stroke(3.5f, cap = StrokeCap.Round))
    drawArc(StudioBlueGlow, 20f, 120f, false, Offset(size.width * 0.26f, size.height * 0.48f), Size(size.width * 0.44f, size.height * 0.32f), style = Stroke(3.5f, cap = StrokeCap.Round))
  }
}

@Composable
private fun Preview12Avatar(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF070816))) {
    drawCircle(Brush.linearGradient(listOf(StudioBlueGlow, StudioPurpleGlow, StudioGoldBright)), size.minDimension * 0.34f, Offset(size.width * 0.5f, size.height * 0.48f), style = Stroke(5f))
    drawCircle(Color(0xFF141830), size.minDimension * 0.31f, Offset(size.width * 0.5f, size.height * 0.48f))
    drawCircle(Color(0xFF2B2E4A), size.minDimension * 0.13f, Offset(size.width * 0.5f, size.height * 0.4f))
    // Cyber visor across avatar eyes
    drawRoundRect(Brush.horizontalGradient(listOf(StudioBlueGlow, StudioGoldBright)), Offset(size.width * 0.36f, size.height * 0.37f), Size(size.width * 0.28f, size.height * 0.08f), CornerRadius(8f, 8f))
    drawArc(StudioPurpleGlow, 180f, 180f, true, Offset(size.width * 0.28f, size.height * 0.56f), Size(size.width * 0.44f, size.height * 0.32f))
  }
}

@Composable
private fun Preview13Cartoon(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF120B1C))) {
    drawCircle(StudioOrange.copy(alpha = 0.28f), size.minDimension * 0.38f, Offset(size.width * 0.5f, size.height * 0.5f))
    drawCircle(Color(0xFFFFCA64), size.minDimension * 0.24f, Offset(size.width * 0.5f, size.height * 0.48f))
    drawCircle(Color.Black, size.minDimension * 0.24f, Offset(size.width * 0.5f, size.height * 0.48f), style = Stroke(4.5f))
    drawCircle(Color.White, size.minDimension * 0.065f, Offset(size.width * 0.41f, size.height * 0.44f))
    drawCircle(Color.White, size.minDimension * 0.065f, Offset(size.width * 0.59f, size.height * 0.44f))
    drawCircle(Color.Black, size.minDimension * 0.03f, Offset(size.width * 0.42f, size.height * 0.44f))
    drawCircle(Color.Black, size.minDimension * 0.03f, Offset(size.width * 0.6f, size.height * 0.44f))
    drawArc(Color.Black, 15f, 150f, false, Offset(size.width * 0.38f, size.height * 0.48f), Size(size.width * 0.24f, size.height * 0.15f), style = Stroke(4f, cap = StrokeCap.Round))
  }
}

@Composable
private fun Preview14LogoDesign(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF07070A))) {
    // Vector blueprint grid
    for (i in 1..4) {
      drawLine(Color(0xFF1A1A24), Offset(i * size.width * 0.2f, 0f), Offset(i * size.width * 0.2f, size.height), 1.5f)
      drawLine(Color(0xFF1A1A24), Offset(0f, i * size.height * 0.2f), Offset(size.width, i * size.height * 0.2f), 1.5f)
    }
    val crown = Path().apply {
      moveTo(size.width * 0.25f, size.height * 0.65f)
      lineTo(size.width * 0.22f, size.height * 0.34f)
      lineTo(size.width * 0.39f, size.height * 0.48f)
      lineTo(size.width * 0.5f, size.height * 0.26f)
      lineTo(size.width * 0.61f, size.height * 0.48f)
      lineTo(size.width * 0.78f, size.height * 0.34f)
      lineTo(size.width * 0.75f, size.height * 0.65f)
      close()
    }
    drawPath(crown, Brush.linearGradient(listOf(StudioGoldBright, StudioOrange)))
    drawCircle(StudioBlueGlow, 5f, Offset(size.width * 0.5f, size.height * 0.26f))
    drawCircle(StudioBlueGlow, 5f, Offset(size.width * 0.22f, size.height * 0.34f))
    drawCircle(StudioBlueGlow, 5f, Offset(size.width * 0.78f, size.height * 0.34f))
  }
}

@Composable
private fun Preview15Poster(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0612))) {
    drawRoundRect(Brush.verticalGradient(listOf(StudioPurpleGlow, Color(0xFF1A0F2E), StudioOrange.copy(alpha = 0.7f))), Offset(size.width * 0.2f, size.height * 0.1f), Size(size.width * 0.6f, size.height * 0.8f), CornerRadius(10f, 10f))
    drawCircle(StudioGoldBright, size.minDimension * 0.14f, Offset(size.width * 0.5f, size.height * 0.45f))
    drawLine(Color.White, Offset(size.width * 0.3f, size.height * 0.22f), Offset(size.width * 0.7f, size.height * 0.22f), 6f, StrokeCap.Round)
    drawLine(StudioGoldBright, Offset(size.width * 0.34f, size.height * 0.74f), Offset(size.width * 0.66f, size.height * 0.74f), 4f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.7f), Offset(size.width * 0.38f, size.height * 0.82f), Offset(size.width * 0.62f, size.height * 0.82f), 3f, StrokeCap.Round)
  }
}

@Composable
private fun Preview16Thumbnail(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D0810))) {
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFF281140), Color(0xFF36140C))), Offset(size.width * 0.07f, size.height * 0.2f), Size(size.width * 0.86f, size.height * 0.56f), CornerRadius(12f, 12f))
    drawCircle(StudioGoldBright, size.minDimension * 0.14f, Offset(size.width * 0.3f, size.height * 0.48f))
    // Big bold diagonal arrow & badge
    drawLine(StudioDanger, Offset(size.width * 0.52f, size.height * 0.62f), Offset(size.width * 0.74f, size.height * 0.35f), 6f, StrokeCap.Round)
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.5f, size.height * 0.28f), Size(size.width * 0.32f, size.height * 0.13f), CornerRadius(6f, 6f))
    drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(size.width * 0.5f, size.height * 0.58f), Size(size.width * 0.34f, size.height * 0.08f), CornerRadius(4f, 4f))
  }
}

@Composable
private fun Preview17Fashion(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D0712))) {
    val dress = Path().apply {
      moveTo(size.width * 0.43f, size.height * 0.22f)
      lineTo(size.width * 0.57f, size.height * 0.22f)
      lineTo(size.width * 0.54f, size.height * 0.42f)
      lineTo(size.width * 0.72f, size.height * 0.84f)
      lineTo(size.width * 0.28f, size.height * 0.84f)
      lineTo(size.width * 0.46f, size.height * 0.42f)
      close()
    }
    drawPath(dress, Brush.verticalGradient(listOf(StudioGoldBright, StudioPurpleGlow, Color(0xFF281048))))
    drawPath(dress, StudioGoldBright, style = Stroke(2.5f))
    drawCircle(StudioGoldBright, size.minDimension * 0.055f, Offset(size.width * 0.5f, size.height * 0.15f))
  }
}

@Composable
private fun Preview18RoomInterior(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D0B12))) {
    // Twilight window + floor
    drawRect(Brush.verticalGradient(listOf(StudioBlueGlow.copy(alpha = 0.4f), StudioPurpleGlow.copy(alpha = 0.45f))), Offset(size.width * 0.55f, size.height * 0.14f), Size(size.width * 0.32f, size.height * 0.42f))
    drawRect(Color(0xFF1A1520), Offset(0f, size.height * 0.68f), Size(size.width, size.height * 0.32f))
    // Modern sofa + pendant lamp
    drawRoundRect(StudioGold.copy(alpha = 0.78f), Offset(size.width * 0.14f, size.height * 0.54f), Size(size.width * 0.56f, size.height * 0.22f), CornerRadius(12f, 12f))
    drawLine(StudioGoldBright, Offset(size.width * 0.34f, 0f), Offset(size.width * 0.34f, size.height * 0.28f), 2.5f)
    drawArc(StudioGoldBright, 180f, 180f, true, Offset(size.width * 0.24f, size.height * 0.24f), Size(size.width * 0.2f, size.height * 0.14f))
  }
}

@Composable
private fun Preview19LandscapeMaker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080A18))) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1A2A52), StudioGold.copy(alpha = 0.45f), Color(0xFF0C1814))))
    drawCircle(StudioGoldBright, size.minDimension * 0.11f, Offset(size.width * 0.28f, size.height * 0.28f))
    val ridge = Path().apply {
      moveTo(0f, size.height * 0.58f)
      lineTo(size.width * 0.36f, size.height * 0.38f)
      lineTo(size.width * 0.68f, size.height * 0.54f)
      lineTo(size.width, size.height * 0.4f)
      lineTo(size.width, size.height)
      lineTo(0f, size.height)
      close()
    }
    drawPath(ridge, Color(0xFF13222A))
    // Winding river
    val river = Path().apply {
      moveTo(size.width * 0.54f, size.height * 0.56f)
      cubicTo(size.width * 0.35f, size.height * 0.7f, size.width * 0.75f, size.height * 0.82f, size.width * 0.45f, size.height)
    }
    drawPath(river, StudioBlueGlow, style = Stroke(8f, cap = StrokeCap.Round))
  }
}

@Composable
private fun Preview20ProductPhoto(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF09080A))) {
    drawCircle(Brush.radialGradient(listOf(StudioGoldBright.copy(alpha = 0.45f), Color.Transparent)), size.minDimension * 0.42f, Offset(size.width * 0.5f, size.height * 0.48f))
    // Pedestal cylinder
    drawRoundRect(Color(0xFF1D1B22), Offset(size.width * 0.24f, size.height * 0.68f), Size(size.width * 0.52f, size.height * 0.16f), CornerRadius(10f, 10f))
    // Luxury bottle
    drawRoundRect(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange)), Offset(size.width * 0.37f, size.height * 0.32f), Size(size.width * 0.26f, size.height * 0.38f), CornerRadius(10f, 10f))
    drawRect(StudioGold, Offset(size.width * 0.43f, size.height * 0.2f), Size(size.width * 0.14f, size.height * 0.12f))
    drawLine(Color.White.copy(alpha = 0.6f), Offset(size.width * 0.43f, size.height * 0.38f), Offset(size.width * 0.43f, size.height * 0.62f), 3f)
  }
}
