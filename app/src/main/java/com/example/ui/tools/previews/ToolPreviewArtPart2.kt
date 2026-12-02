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
import androidx.compose.ui.graphics.drawscope.rotate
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
fun RenderPreviewPart2(toolType: CreativeToolType, modifier: Modifier): Boolean {
  when (toolType) {
    CreativeToolType.AI_TATTOO_DESIGNER -> Preview21Tattoo(modifier)
    CreativeToolType.AI_BOOK_COVER_MAKER -> Preview22BookCover(modifier)
    CreativeToolType.AI_INVITATION_MAKER -> Preview23Invitation(modifier)
    CreativeToolType.AI_SOCIAL_POST_MAKER -> Preview24SocialPost(modifier)
    CreativeToolType.AI_BANNER_MAKER -> Preview25Banner(modifier)
    CreativeToolType.AI_TEXT_ART_MAKER -> Preview26TextArt(modifier)
    CreativeToolType.AI_STICKER_MAKER -> Preview27Stickers(modifier)
    CreativeToolType.AI_EMOJI_MAKER -> Preview28Emojis(modifier)
    CreativeToolType.AI_WALLPAPER_MAKER -> Preview29Wallpaper(modifier)
    CreativeToolType.AI_GREETING_CARD_MAKER -> Preview30GreetingCard(modifier)
    CreativeToolType.AI_PHOTO_COLORIZER -> Preview31Colorizer(modifier)
    CreativeToolType.AI_OBJECT_REMOVER -> Preview32ObjectRemover(modifier)
    CreativeToolType.AI_IMAGE_EXPANDER -> Preview33ImageExpander(modifier)
    CreativeToolType.AI_PHOTO_RELIGHTER -> Preview34Relighter(modifier)
    CreativeToolType.AI_COLOR_GRADING -> Preview35ColorGrading(modifier)
    CreativeToolType.AI_BACKGROUND_BLUR -> Preview36BackgroundBlur(modifier)
    CreativeToolType.AI_SKETCH_MAKER -> Preview37SketchMaker(modifier)
    CreativeToolType.AI_PAINTING_MAKER -> Preview38PaintingMaker(modifier)
    CreativeToolType.AI_DOUBLE_EXPOSURE -> Preview39DoubleExposure(modifier)
    CreativeToolType.AI_PHOTO_COLLAGE_MAKER -> Preview40CollageMaker(modifier)
    else -> return false
  }
  return true
}

@Composable
private fun Preview21Tattoo(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D0B0E))) {
    val c = Offset(size.width * 0.5f, size.height * 0.48f)
    drawCircle(StudioGoldBright, size.minDimension * 0.28f, c, style = Stroke(2.5f))
    drawCircle(StudioGold, size.minDimension * 0.16f, c, style = Stroke(2f))
    for (i in 0..7) {
      val a = (i * 45f) * (Math.PI / 180.0)
      drawLine(StudioGoldBright, c, Offset(c.x + (cos(a) * size.minDimension * 0.34f).toFloat(), c.y + (sin(a) * size.minDimension * 0.34f).toFloat()), 2.5f)
    }
    drawCircle(Color(0xFF0D0B0E), size.minDimension * 0.06f, c)
    drawCircle(StudioOrange, size.minDimension * 0.04f, c)
  }
}

@Composable
private fun Preview22BookCover(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080712))) {
    drawRoundRect(StudioGold, Offset(size.width * 0.24f, size.height * 0.14f), Size(size.width * 0.07f, size.height * 0.72f), CornerRadius(6f, 6f))
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF281448), Color(0xFF140D22))), Offset(size.width * 0.3f, size.height * 0.12f), Size(size.width * 0.46f, size.height * 0.74f), CornerRadius(8f, 8f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.3f, size.height * 0.12f), Size(size.width * 0.46f, size.height * 0.74f), CornerRadius(8f, 8f), style = Stroke(2.5f))
    drawCircle(StudioGoldBright, size.minDimension * 0.1f, Offset(size.width * 0.53f, size.height * 0.45f))
    drawLine(Color.White, Offset(size.width * 0.37f, size.height * 0.25f), Offset(size.width * 0.69f, size.height * 0.25f), 4f, StrokeCap.Round)
    drawLine(StudioGold, Offset(size.width * 0.41f, size.height * 0.74f), Offset(size.width * 0.65f, size.height * 0.74f), 3f, StrokeCap.Round)
  }
}

@Composable
private fun Preview23Invitation(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0E0B10))) {
    drawRoundRect(Color(0xFF1C1722), Offset(size.width * 0.18f, size.height * 0.22f), Size(size.width * 0.64f, size.height * 0.56f), CornerRadius(12f, 12f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.18f, size.height * 0.22f), Size(size.width * 0.64f, size.height * 0.56f), CornerRadius(12f, 12f), style = Stroke(2.5f))
    val flap = Path().apply {
      moveTo(size.width * 0.18f, size.height * 0.24f)
      lineTo(size.width * 0.5f, size.height * 0.52f)
      lineTo(size.width * 0.82f, size.height * 0.24f)
    }
    drawPath(flap, StudioGold, style = Stroke(2.5f))
    drawCircle(StudioOrange, size.minDimension * 0.08f, Offset(size.width * 0.5f, size.height * 0.52f))
    drawCircle(StudioGoldBright, size.minDimension * 0.05f, Offset(size.width * 0.5f, size.height * 0.52f))
  }
}

@Composable
private fun Preview24SocialPost(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080A12))) {
    drawRoundRect(Color(0xFF141724), Offset(size.width * 0.18f, size.height * 0.12f), Size(size.width * 0.64f, size.height * 0.76f), CornerRadius(12f, 12f))
    drawCircle(StudioGoldBright, 9f, Offset(size.width * 0.26f, size.height * 0.2f))
    drawLine(Color.White.copy(alpha = 0.8f), Offset(size.width * 0.34f, size.height * 0.2f), Offset(size.width * 0.64f, size.height * 0.2f), 4f, StrokeCap.Round)
    drawRoundRect(Brush.linearGradient(listOf(StudioPurpleGlow, StudioOrange)), Offset(size.width * 0.23f, size.height * 0.28f), Size(size.width * 0.54f, size.height * 0.4f), CornerRadius(8f, 8f))
    drawCircle(StudioDanger, 6f, Offset(size.width * 0.27f, size.height * 0.76f))
    drawCircle(StudioBlueGlow, 6f, Offset(size.width * 0.36f, size.height * 0.76f))
  }
}

@Composable
private fun Preview25Banner(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A080E))) {
    drawRoundRect(Brush.horizontalGradient(listOf(StudioPurpleGlow, StudioOrange, StudioGold)), Offset(size.width * 0.06f, size.height * 0.28f), Size(size.width * 0.88f, size.height * 0.42f), CornerRadius(12f, 12f))
    drawLine(Color.Black, Offset(size.width * 0.14f, size.height * 0.43f), Offset(size.width * 0.56f, size.height * 0.43f), 6f, StrokeCap.Round)
    drawRoundRect(Color.Black, Offset(size.width * 0.14f, size.height * 0.54f), Size(size.width * 0.24f, size.height * 0.09f), CornerRadius(8f, 8f))
    drawCircle(Color.White.copy(alpha = 0.35f), size.minDimension * 0.12f, Offset(size.width * 0.77f, size.height * 0.49f))
  }
}

@Composable
private fun Preview26TextArt(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0C0714))) {
    // 3D stylized "A" monogram with offset neon shadow
    val aShadow = Path().apply {
      moveTo(size.width * 0.34f, size.height * 0.76f)
      lineTo(size.width * 0.52f, size.height * 0.24f)
      lineTo(size.width * 0.7f, size.height * 0.76f)
    }
    drawPath(aShadow, StudioPurpleGlow, style = Stroke(12f, cap = StrokeCap.Round))
    val aFront = Path().apply {
      moveTo(size.width * 0.3f, size.height * 0.72f)
      lineTo(size.width * 0.48f, size.height * 0.2f)
      lineTo(size.width * 0.66f, size.height * 0.72f)
    }
    drawPath(aFront, Brush.linearGradient(listOf(StudioGoldBright, StudioOrange)), style = Stroke(10f, cap = StrokeCap.Round))
    drawLine(StudioGoldBright, Offset(size.width * 0.38f, size.height * 0.54f), Offset(size.width * 0.58f, size.height * 0.54f), 8f, StrokeCap.Round)
  }
}

@Composable
private fun Preview27Stickers(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF100E16))) {
    // Die-cut white-bordered stickers
    drawCircle(Color.White, size.minDimension * 0.17f, Offset(size.width * 0.32f, size.height * 0.38f))
    drawCircle(StudioPurpleGlow, size.minDimension * 0.14f, Offset(size.width * 0.32f, size.height * 0.38f))
    drawCircle(Color.White, size.minDimension * 0.18f, Offset(size.width * 0.68f, size.height * 0.44f))
    drawCircle(StudioGoldBright, size.minDimension * 0.15f, Offset(size.width * 0.68f, size.height * 0.44f))
    drawRoundRect(Color.White, Offset(size.width * 0.34f, size.height * 0.62f), Size(size.width * 0.34f, size.height * 0.22f), CornerRadius(14f, 14f))
    drawRoundRect(StudioOrange, Offset(size.width * 0.37f, size.height * 0.65f), Size(size.width * 0.28f, size.height * 0.16f), CornerRadius(10f, 10f))
  }
}

@Composable
private fun Preview28Emojis(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0912))) {
    // Glossy 3D emoji face
    drawCircle(Brush.radialGradient(listOf(StudioGoldBright, StudioOrange), Offset(size.width * 0.45f, size.height * 0.38f)), size.minDimension * 0.3f, Offset(size.width * 0.5f, size.height * 0.48f))
    // Cool dark sunglasses
    drawRoundRect(Color(0xFF101018), Offset(size.width * 0.32f, size.height * 0.39f), Size(size.width * 0.16f, size.height * 0.1f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF101018), Offset(size.width * 0.52f, size.height * 0.39f), Size(size.width * 0.16f, size.height * 0.1f), CornerRadius(6f, 6f))
    drawLine(Color(0xFF101018), Offset(size.width * 0.46f, size.height * 0.43f), Offset(size.width * 0.54f, size.height * 0.43f), 4f)
    drawArc(Color(0xFF281204), 15f, 150f, false, Offset(size.width * 0.39f, size.height * 0.5f), Size(size.width * 0.22f, size.height * 0.13f), style = Stroke(4f, cap = StrokeCap.Round))
  }
}

@Composable
private fun Preview29Wallpaper(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF07070C))) {
    drawRoundRect(Color(0xFF1E1E2C), Offset(size.width * 0.3f, size.height * 0.1f), Size(size.width * 0.4f, size.height * 0.8f), CornerRadius(18f, 18f))
    drawRoundRect(Brush.verticalGradient(listOf(StudioPurpleGlow, StudioBlueGlow, StudioGold)), Offset(size.width * 0.33f, size.height * 0.14f), Size(size.width * 0.34f, size.height * 0.72f), CornerRadius(14f, 14f))
    drawLine(Color.White, Offset(size.width * 0.43f, size.height * 0.25f), Offset(size.width * 0.57f, size.height * 0.25f), 6f, StrokeCap.Round)
    drawCircle(Color.Black.copy(alpha = 0.28f), size.minDimension * 0.09f, Offset(size.width * 0.5f, size.height * 0.6f))
  }
}

@Composable
private fun Preview30GreetingCard(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D0814))) {
    drawRoundRect(Brush.linearGradient(listOf(StudioPurpleGlow, StudioOrange)), Offset(size.width * 0.22f, size.height * 0.18f), Size(size.width * 0.56f, size.height * 0.64f), CornerRadius(12f, 12f))
    drawCircle(StudioGoldBright, 6f, Offset(size.width * 0.3f, size.height * 0.28f))
    drawCircle(Color.White, 5f, Offset(size.width * 0.7f, size.height * 0.3f))
    drawCircle(StudioGoldBright, size.minDimension * 0.11f, Offset(size.width * 0.5f, size.height * 0.46f))
    drawLine(Color.White, Offset(size.width * 0.34f, size.height * 0.66f), Offset(size.width * 0.66f, size.height * 0.66f), 4f, StrokeCap.Round)
  }
}

@Composable
private fun Preview31Colorizer(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF101014))) {
    // B&W left vs rich full color right
    drawRect(Color(0xFF28282D), Offset.Zero, Size(size.width * 0.5f, size.height))
    drawCircle(Color(0xFF55555E), size.minDimension * 0.22f, Offset(size.width * 0.5f, size.height * 0.5f))
    drawRect(Brush.linearGradient(listOf(StudioBlueGlow.copy(alpha = 0.5f), StudioSuccess.copy(alpha = 0.45f), StudioGold.copy(alpha = 0.45f))), Offset(size.width * 0.5f, 0f), Size(size.width * 0.5f, size.height))
    drawArc(StudioOrange, 270f, 180f, true, Offset(size.width * 0.5f - size.minDimension * 0.22f, size.height * 0.5f - size.minDimension * 0.22f), Size(size.minDimension * 0.44f, size.minDimension * 0.44f))
    drawLine(StudioGoldBright, Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height), 4f)
  }
}

@Composable
private fun Preview32ObjectRemover(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0D16))) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1B2340), Color(0xFF2B1D14))), Offset.Zero, Size(size.width, size.height))
    // Dashed selection mask around object being erased
    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
    drawRoundRect(StudioDanger.copy(alpha = 0.3f), Offset(size.width * 0.36f, size.height * 0.36f), Size(size.width * 0.28f, size.height * 0.36f), CornerRadius(10f, 10f))
    drawRoundRect(StudioDanger, Offset(size.width * 0.36f, size.height * 0.36f), Size(size.width * 0.28f, size.height * 0.36f), CornerRadius(10f, 10f), style = Stroke(3f, pathEffect = dash))
    drawLine(StudioGoldBright, Offset(size.width * 0.6f, size.height * 0.3f), Offset(size.width * 0.78f, size.height * 0.16f), 4f, StrokeCap.Round)
  }
}

@Composable
private fun Preview33ImageExpander(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0812))) {
    // Expanded outer panorama
    drawRect(Brush.horizontalGradient(listOf(StudioPurpleGlow.copy(alpha = 0.35f), StudioGold.copy(alpha = 0.28f), StudioBlueGlow.copy(alpha = 0.35f))))
    // Inner original frame + outward arrows
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.28f, size.height * 0.2f), Size(size.width * 0.44f, size.height * 0.6f), CornerRadius(10f, 10f), style = Stroke(3f))
    drawLine(StudioGoldBright, Offset(size.width * 0.24f, size.height * 0.5f), Offset(size.width * 0.08f, size.height * 0.5f), 4f, StrokeCap.Round)
    drawLine(StudioGoldBright, Offset(size.width * 0.76f, size.height * 0.5f), Offset(size.width * 0.92f, size.height * 0.5f), 4f, StrokeCap.Round)
  }
}

@Composable
private fun Preview34Relighter(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF060609))) {
    val cone = Path().apply {
      moveTo(size.width * 0.22f, size.height * 0.14f)
      lineTo(size.width * 0.85f, size.height * 0.88f)
      lineTo(size.width * 0.25f, size.height * 0.9f)
      close()
    }
    drawPath(cone, Brush.radialGradient(listOf(StudioGoldBright.copy(alpha = 0.7f), StudioOrange.copy(alpha = 0.2f), Color.Transparent), Offset(size.width * 0.25f, size.height * 0.18f)))
    drawCircle(StudioGoldBright, 9f, Offset(size.width * 0.22f, size.height * 0.15f))
    drawCircle(Color(0xFF281F1A), size.minDimension * 0.15f, Offset(size.width * 0.54f, size.height * 0.56f))
  }
}

@Composable
private fun Preview35ColorGrading(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0810))) {
    drawRect(Brush.horizontalGradient(listOf(Color(0xFF0E3A4A), StudioOrange.copy(alpha = 0.55f))))
    val centers = listOf(0.26f, 0.5f, 0.74f)
    val colors = listOf(StudioBlueGlow, StudioPurpleGlow, StudioGoldBright)
    centers.forEachIndexed { idx, cx ->
      drawCircle(Color(0xFF101018), size.minDimension * 0.12f, Offset(size.width * cx, size.height * 0.72f))
      drawCircle(colors[idx], size.minDimension * 0.12f, Offset(size.width * cx, size.height * 0.72f), style = Stroke(4f))
    }
  }
}

@Composable
private fun Preview36BackgroundBlur(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0914))) {
    // Soft background bokeh circles
    drawCircle(StudioPurpleGlow.copy(alpha = 0.35f), size.minDimension * 0.16f, Offset(size.width * 0.2f, size.height * 0.28f))
    drawCircle(StudioOrange.copy(alpha = 0.35f), size.minDimension * 0.18f, Offset(size.width * 0.8f, size.height * 0.34f))
    drawCircle(StudioBlueGlow.copy(alpha = 0.3f), size.minDimension * 0.14f, Offset(size.width * 0.24f, size.height * 0.76f))
    // Razor-sharp foreground subject
    drawCircle(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange)), size.minDimension * 0.2f, Offset(size.width * 0.5f, size.height * 0.48f))
    drawCircle(Color.White, size.minDimension * 0.2f, Offset(size.width * 0.5f, size.height * 0.48f), style = Stroke(3f))
  }
}

@Composable
private fun Preview37SketchMaker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF1D1B1A))) {
    drawRoundRect(Color(0xFFEDE6DA), Offset(size.width * 0.14f, size.height * 0.14f), Size(size.width * 0.72f, size.height * 0.72f), CornerRadius(10f, 10f))
    // Graphite cross-hatch circle sketch
    val c = Offset(size.width * 0.46f, size.height * 0.48f)
    drawCircle(Color(0xFF2D2A28), size.minDimension * 0.19f, c, style = Stroke(2.5f))
    for (i in -3..3) {
      drawLine(Color(0xFF5A5550), Offset(c.x - 24f, c.y + i * 7f), Offset(c.x + 24f, c.y + i * 7f - 10f), 1.5f)
    }
    rotate(-35f, Offset(size.width * 0.72f, size.height * 0.55f)) {
      drawRect(StudioGoldBright, Offset(size.width * 0.7f, size.height * 0.36f), Size(10f, size.height * 0.36f))
    }
  }
}

@Composable
private fun Preview38PaintingMaker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF100B12))) {
    drawRoundRect(Color(0xFF22162C), Offset(size.width * 0.18f, size.height * 0.14f), Size(size.width * 0.64f, size.height * 0.68f), CornerRadius(8f, 8f))
    val swirl = Path().apply {
      moveTo(size.width * 0.24f, size.height * 0.32f)
      cubicTo(size.width * 0.42f, size.height * 0.18f, size.width * 0.58f, size.height * 0.48f, size.width * 0.76f, size.height * 0.28f)
    }
    drawPath(swirl, StudioGoldBright, style = Stroke(8f, cap = StrokeCap.Round))
    val hill = Path().apply {
      moveTo(size.width * 0.18f, size.height * 0.68f)
      cubicTo(size.width * 0.4f, size.height * 0.5f, size.width * 0.6f, size.height * 0.7f, size.width * 0.82f, size.height * 0.56f)
      lineTo(size.width * 0.82f, size.height * 0.82f)
      lineTo(size.width * 0.18f, size.height * 0.82f)
      close()
    }
    drawPath(hill, StudioOrange)
  }
}

@Composable
private fun Preview39DoubleExposure(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0814))) {
    // Head profile silhouette filled with twilight forest/stars
    drawCircle(Brush.verticalGradient(listOf(StudioPurpleGlow, StudioGoldBright, Color(0xFF100B1A))), size.minDimension * 0.28f, Offset(size.width * 0.5f, size.height * 0.46f))
    val trees = Path().apply {
      moveTo(size.width * 0.34f, size.height * 0.66f)
      lineTo(size.width * 0.42f, size.height * 0.42f)
      lineTo(size.width * 0.5f, size.height * 0.58f)
      lineTo(size.width * 0.6f, size.height * 0.38f)
      lineTo(size.width * 0.68f, size.height * 0.66f)
      close()
    }
    drawPath(trees, Color(0xFF090612))
    drawCircle(StudioGoldBright, 4f, Offset(size.width * 0.45f, size.height * 0.3f))
  }
}

@Composable
private fun Preview40CollageMaker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF09080E))) {
    val g = 8f
    drawRoundRect(StudioPurpleGlow.copy(alpha = 0.7f), Offset(size.width * 0.1f, size.height * 0.12f), Size(size.width * 0.38f - g, size.height * 0.44f), CornerRadius(8f, 8f))
    drawRoundRect(StudioGoldBright.copy(alpha = 0.8f), Offset(size.width * 0.5f, size.height * 0.12f), Size(size.width * 0.4f, size.height * 0.28f), CornerRadius(8f, 8f))
    drawRoundRect(StudioOrange.copy(alpha = 0.8f), Offset(size.width * 0.1f, size.height * 0.6f), Size(size.width * 0.38f - g, size.height * 0.28f), CornerRadius(8f, 8f))
    drawRoundRect(StudioBlueGlow.copy(alpha = 0.75f), Offset(size.width * 0.5f, size.height * 0.44f), Size(size.width * 0.4f, size.height * 0.44f), CornerRadius(8f, 8f))
  }
}
