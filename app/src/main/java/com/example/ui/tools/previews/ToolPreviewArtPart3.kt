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
fun RenderPreviewPart3(toolType: CreativeToolType, modifier: Modifier): Boolean {
  when (toolType) {
    CreativeToolType.AI_VIDEO_BACKGROUND_REMOVER -> Preview41VideoBgRemover(modifier)
    CreativeToolType.AI_VIDEO_ENHANCER -> Preview42VideoEnhancer(modifier)
    CreativeToolType.AI_SLOW_MOTION_MAKER -> Preview43SlowMotion(modifier)
    CreativeToolType.AI_ANIMATION_MAKER -> Preview44AnimationMaker(modifier)
    CreativeToolType.AI_VIDEO_EFFECTS -> Preview45VideoEffects(modifier)
    CreativeToolType.AI_AUTO_SUBTITLE -> Preview46AutoSubtitle(modifier)
    CreativeToolType.AI_VIDEO_COLOR_GRADING -> Preview47VideoColorGrading(modifier)
    CreativeToolType.AI_MUSIC_VISUALIZER -> Preview48MusicVisualizer(modifier)
    CreativeToolType.AI_INTRO_MAKER -> Preview49IntroMaker(modifier)
    CreativeToolType.AI_OUTRO_MAKER -> Preview50OutroMaker(modifier)
    CreativeToolType.AI_TEXT_TO_SPEECH -> Preview51TextToSpeech(modifier)
    CreativeToolType.AI_VOICE_GENERATOR -> Preview52VoiceGenerator(modifier)
    CreativeToolType.AI_MUSIC_GENERATOR -> Preview53MusicGenerator(modifier)
    CreativeToolType.AI_SONG_MAKER -> Preview54SongMaker(modifier)
    CreativeToolType.AI_SOUND_EFFECTS -> Preview55SoundEffects(modifier)
    CreativeToolType.AI_NOISE_REMOVER -> Preview56NoiseRemover(modifier)
    CreativeToolType.AI_AUDIO_ENHANCER -> Preview57AudioEnhancer(modifier)
    CreativeToolType.AI_SPEECH_TO_TEXT -> Preview58SpeechToText(modifier)
    CreativeToolType.AI_AUDIO_TRANSLATOR -> Preview59AudioTranslator(modifier)
    CreativeToolType.AI_PODCAST_MAKER -> Preview60PodcastMaker(modifier)
    else -> return false
  }
  return true
}

@Composable
private fun Preview41VideoBgRemover(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080A12))) {
    val cell = size.minDimension / 8f
    for (r in 0..8) for (c in 0..8) {
      if ((r + c) % 2 == 0) drawRect(Color(0xFF141824), Offset(c * cell, r * cell), Size(cell, cell))
    }
    drawCircle(StudioBlueGlow, size.minDimension * 0.14f, Offset(size.width * 0.5f, size.height * 0.36f), style = Stroke(3f))
    drawArc(StudioBlueGlow, 180f, 180f, false, Offset(size.width * 0.3f, size.height * 0.5f), Size(size.width * 0.4f, size.height * 0.3f), style = Stroke(3f))
    drawRoundRect(StudioPurpleGlow, Offset(size.width * 0.1f, size.height * 0.78f), Size(size.width * 0.8f, size.height * 0.1f), CornerRadius(6f, 6f))
  }
}

@Composable
private fun Preview42VideoEnhancer(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF070A12))) {
    drawRect(Color(0xFF1A1C24), Offset(size.width * 0.08f, size.height * 0.18f), Size(size.width * 0.42f, size.height * 0.6f))
    drawRect(Brush.linearGradient(listOf(StudioBlueGlow.copy(alpha = 0.45f), StudioGold.copy(alpha = 0.4f))), Offset(size.width * 0.5f, size.height * 0.18f), Size(size.width * 0.42f, size.height * 0.6f))
    drawLine(StudioGoldBright, Offset(size.width * 0.5f, size.height * 0.15f), Offset(size.width * 0.5f, size.height * 0.82f), 3.5f)
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.62f, size.height * 0.24f), Size(size.width * 0.22f, size.height * 0.11f), CornerRadius(6f, 6f))
  }
}

@Composable
private fun Preview43SlowMotion(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF070914))) {
    // Trailing ghost echoes showing slow motion
    drawCircle(StudioBlueGlow.copy(alpha = 0.2f), size.minDimension * 0.13f, Offset(size.width * 0.25f, size.height * 0.52f))
    drawCircle(StudioPurpleGlow.copy(alpha = 0.45f), size.minDimension * 0.14f, Offset(size.width * 0.44f, size.height * 0.46f))
    drawCircle(StudioGoldBright, size.minDimension * 0.16f, Offset(size.width * 0.68f, size.height * 0.4f))
    drawArc(StudioBlueGlow, 190f, 140f, false, Offset(size.width * 0.16f, size.height * 0.25f), Size(size.width * 0.65f, size.height * 0.45f), style = Stroke(3f))
  }
}

@Composable
private fun Preview44AnimationMaker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0816))) {
    val arc = Path().apply {
      moveTo(size.width * 0.16f, size.height * 0.62f)
      cubicTo(size.width * 0.35f, size.height * 0.15f, size.width * 0.65f, size.height * 0.15f, size.width * 0.84f, size.height * 0.62f)
    }
    drawPath(arc, StudioPurpleGlow, style = Stroke(3.5f, cap = StrokeCap.Round))
    drawCircle(StudioGoldBright, size.minDimension * 0.13f, Offset(size.width * 0.5f, size.height * 0.28f))
    // Keyframe diamonds on timeline
    drawLine(Color(0xFF282B3A), Offset(size.width * 0.12f, size.height * 0.8f), Offset(size.width * 0.88f, size.height * 0.8f), 4f)
    listOf(0.2f, 0.5f, 0.8f).forEach { kx ->
      val p = Path().apply {
        moveTo(size.width * kx, size.height * 0.74f)
        lineTo(size.width * kx + 8f, size.height * 0.8f)
        lineTo(size.width * kx, size.height * 0.86f)
        lineTo(size.width * kx - 8f, size.height * 0.8f)
        close()
      }
      drawPath(p, StudioGoldBright)
    }
  }
}

@Composable
private fun Preview45VideoEffects(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080514))) {
    val bolt = Path().apply {
      moveTo(size.width * 0.56f, size.height * 0.16f)
      lineTo(size.width * 0.38f, size.height * 0.5f)
      lineTo(size.width * 0.52f, size.height * 0.5f)
      lineTo(size.width * 0.42f, size.height * 0.84f)
    }
    drawPath(bolt, StudioPurpleGlow, style = Stroke(12f, cap = StrokeCap.Round))
    drawPath(bolt, StudioGoldBright, style = Stroke(5f, cap = StrokeCap.Round))
    drawCircle(StudioBlueGlow, 5f, Offset(size.width * 0.24f, size.height * 0.34f))
    drawCircle(StudioOrange, 6f, Offset(size.width * 0.76f, size.height * 0.64f))
  }
}

@Composable
private fun Preview46AutoSubtitle(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080A12))) {
    drawRoundRect(Color(0xFF141826), Offset(size.width * 0.08f, size.height * 0.14f), Size(size.width * 0.84f, size.height * 0.72f), CornerRadius(12f, 12f))
    drawCircle(StudioPurpleGlow, size.minDimension * 0.14f, Offset(size.width * 0.5f, size.height * 0.36f))
    // Subtitle bar with highlighted word
    drawRoundRect(Color.Black.copy(alpha = 0.85f), Offset(size.width * 0.15f, size.height * 0.66f), Size(size.width * 0.7f, size.height * 0.14f), CornerRadius(6f, 6f))
    drawLine(Color.White, Offset(size.width * 0.22f, size.height * 0.73f), Offset(size.width * 0.48f, size.height * 0.73f), 5f, StrokeCap.Round)
    drawLine(StudioGoldBright, Offset(size.width * 0.54f, size.height * 0.73f), Offset(size.width * 0.78f, size.height * 0.73f), 6f, StrokeCap.Round)
  }
}

@Composable
private fun Preview47VideoColorGrading(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF090A10))) {
    drawRoundRect(Brush.horizontalGradient(listOf(StudioBlueGlow, StudioPurpleGlow, StudioOrange)), Offset(size.width * 0.1f, size.height * 0.18f), Size(size.width * 0.8f, size.height * 0.42f), CornerRadius(10f, 10f))
    // Film LUT strip below
    val lutColors = listOf(Color(0xFF1B3B4B), StudioPurpleGlow, StudioGold, StudioOrange, Color(0xFF34D399))
    lutColors.forEachIndexed { idx, col ->
      drawRoundRect(col, Offset(size.width * (0.1f + idx * 0.165f), size.height * 0.68f), Size(size.width * 0.13f, size.height * 0.14f), CornerRadius(5f, 5f))
    }
  }
}

@Composable
private fun Preview48MusicVisualizer(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF070512))) {
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    val baseR = size.minDimension * 0.18f
    for (i in 0 until 24) {
      val a = (i * 15f) * (Math.PI / 180.0)
      val len = baseR + size.minDimension * (0.06f + ((i * 19) % 15) / 100f)
      drawLine(
        brush = Brush.linearGradient(listOf(StudioGoldBright, StudioPurpleGlow, StudioBlueGlow)),
        start = Offset(c.x + (cos(a) * baseR).toFloat(), c.y + (sin(a) * baseR).toFloat()),
        end = Offset(c.x + (cos(a) * len).toFloat(), c.y + (sin(a) * len).toFloat()),
        strokeWidth = 4f,
        cap = StrokeCap.Round,
      )
    }
    drawCircle(StudioGoldBright, baseR * 0.6f, c)
  }
}

@Composable
private fun Preview49IntroMaker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF07060C))) {
    // Cinema letterbox bars + radiant burst
    drawRect(Color.Black, Offset.Zero, Size(size.width, size.height * 0.16f))
    drawRect(Color.Black, Offset(0f, size.height * 0.84f), Size(size.width, size.height * 0.16f))
    drawCircle(Brush.radialGradient(listOf(StudioGoldBright.copy(alpha = 0.65f), StudioOrange.copy(alpha = 0.25f), Color.Transparent)), size.minDimension * 0.36f, Offset(size.width * 0.5f, size.height * 0.5f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.22f, size.height * 0.42f), Size(size.width * 0.56f, size.height * 0.16f), CornerRadius(8f, 8f), style = Stroke(3.5f))
    drawLine(Color.White, Offset(size.width * 0.32f, size.height * 0.5f), Offset(size.width * 0.68f, size.height * 0.5f), 6f, StrokeCap.Round)
  }
}

@Composable
private fun Preview50OutroMaker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF090810))) {
    drawRoundRect(StudioPurpleGlow.copy(alpha = 0.35f), Offset(size.width * 0.1f, size.height * 0.2f), Size(size.width * 0.36f, size.height * 0.34f), CornerRadius(8f, 8f), style = Stroke(2.5f))
    drawRoundRect(StudioBlueGlow.copy(alpha = 0.35f), Offset(size.width * 0.54f, size.height * 0.2f), Size(size.width * 0.36f, size.height * 0.34f), CornerRadius(8f, 8f), style = Stroke(2.5f))
    drawCircle(StudioGoldBright, size.minDimension * 0.11f, Offset(size.width * 0.5f, size.height * 0.72f))
    drawRoundRect(StudioDanger, Offset(size.width * 0.28f, size.height * 0.66f), Size(size.width * 0.44f, size.height * 0.14f), CornerRadius(20f, 20f))
  }
}

@Composable
private fun Preview51TextToSpeech(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0C0712))) {
    // Text lines on left -> waveform bars on right
    for (i in 0..2) {
      val y = size.height * (0.34f + i * 0.14f)
      drawLine(Color.White.copy(alpha = 0.85f), Offset(size.width * 0.12f, y), Offset(size.width * 0.36f, y), 5f, StrokeCap.Round)
    }
    drawLine(StudioGoldBright, Offset(size.width * 0.41f, size.height * 0.48f), Offset(size.width * 0.51f, size.height * 0.48f), 3.5f, StrokeCap.Round)
    listOf(0.24f, 0.5f, 0.38f, 0.58f, 0.28f).forEachIndexed { idx, h ->
      val x = size.width * (0.56f + idx * 0.08f)
      drawLine(StudioOrange, Offset(x, size.height * (0.5f - h * 0.5f)), Offset(x, size.height * (0.5f + h * 0.5f)), 6f, StrokeCap.Round)
    }
  }
}

@Composable
private fun Preview52VoiceGenerator(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0B0714))) {
    // Studio Condenser Microphone + radial sound rings
    drawCircle(StudioPurpleGlow.copy(alpha = 0.35f), size.minDimension * 0.3f, Offset(size.width * 0.5f, size.height * 0.42f), style = Stroke(2.5f))
    drawRoundRect(Brush.verticalGradient(listOf(StudioGoldBright, StudioOrange)), Offset(size.width * 0.41f, size.height * 0.24f), Size(size.width * 0.18f, size.height * 0.32f), CornerRadius(24f, 24f))
    drawArc(StudioGold, 0f, 180f, false, Offset(size.width * 0.35f, size.height * 0.34f), Size(size.width * 0.3f, size.height * 0.3f), style = Stroke(3.5f))
    drawLine(StudioGold, Offset(size.width * 0.5f, size.height * 0.64f), Offset(size.width * 0.5f, size.height * 0.78f), 4f)
    drawLine(StudioGold, Offset(size.width * 0.36f, size.height * 0.78f), Offset(size.width * 0.64f, size.height * 0.78f), 4f, StrokeCap.Round)
  }
}

@Composable
private fun Preview53MusicGenerator(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0814))) {
    // Piano roll DAW grid + colorful MIDI blocks
    for (r in 1..4) drawLine(Color(0xFF1A1828), Offset(0f, r * size.height * 0.2f), Offset(size.width, r * size.height * 0.2f), 1.5f)
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.12f, size.height * 0.24f), Size(size.width * 0.26f, size.height * 0.12f), CornerRadius(6f, 6f))
    drawRoundRect(StudioPurpleGlow, Offset(size.width * 0.32f, size.height * 0.44f), Size(size.width * 0.34f, size.height * 0.12f), CornerRadius(6f, 6f))
    drawRoundRect(StudioBlueGlow, Offset(size.width * 0.56f, size.height * 0.64f), Size(size.width * 0.3f, size.height * 0.12f), CornerRadius(6f, 6f))
    drawRoundRect(StudioOrange, Offset(size.width * 0.16f, size.height * 0.64f), Size(size.width * 0.22f, size.height * 0.12f), CornerRadius(6f, 6f))
  }
}

@Composable
private fun Preview54SongMaker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D0812))) {
    // Vinyl record + lyric sheet
    drawCircle(Color(0xFF18161E), size.minDimension * 0.28f, Offset(size.width * 0.6f, size.height * 0.48f))
    drawCircle(StudioGoldBright, size.minDimension * 0.28f, Offset(size.width * 0.6f, size.height * 0.48f), style = Stroke(2.5f))
    drawCircle(StudioOrange, size.minDimension * 0.1f, Offset(size.width * 0.6f, size.height * 0.48f))
    drawRoundRect(Color(0xFF1E1A2C), Offset(size.width * 0.14f, size.height * 0.2f), Size(size.width * 0.4f, size.height * 0.6f), CornerRadius(8f, 8f))
    for (i in 0..3) {
      drawLine(StudioGoldBright.copy(alpha = 0.8f), Offset(size.width * 0.2f, size.height * (0.34f + i * 0.11f)), Offset(size.width * 0.46f, size.height * (0.34f + i * 0.11f)), 3.5f, StrokeCap.Round)
    }
  }
}

@Composable
private fun Preview55SoundEffects(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D080A))) {
    // Impact shockwave circles + sharp spike waveform
    val c = Offset(size.width * 0.5f, size.height * 0.46f)
    drawCircle(StudioOrange.copy(alpha = 0.4f), size.minDimension * 0.34f, c, style = Stroke(3f))
    drawCircle(StudioGoldBright.copy(alpha = 0.7f), size.minDimension * 0.2f, c, style = Stroke(3.5f))
    val spike = Path().apply {
      moveTo(size.width * 0.1f, size.height * 0.5f)
      lineTo(size.width * 0.34f, size.height * 0.5f)
      lineTo(size.width * 0.44f, size.height * 0.16f)
      lineTo(size.width * 0.52f, size.height * 0.82f)
      lineTo(size.width * 0.62f, size.height * 0.34f)
      lineTo(size.width * 0.72f, size.height * 0.5f)
      lineTo(size.width * 0.9f, size.height * 0.5f)
    }
    drawPath(spike, StudioGoldBright, style = Stroke(4f, cap = StrokeCap.Round))
  }
}

@Composable
private fun Preview56NoiseRemover(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0B0A12))) {
    // Noisy jagged wave on top
    val noisy = Path().apply {
      moveTo(size.width * 0.1f, size.height * 0.3f)
      for (i in 1..12) {
        val x = size.width * (0.1f + i * 0.065f)
        val y = size.height * (0.3f + (if (i % 2 == 0) -0.11f else 0.11f))
        lineTo(x, y)
      }
    }
    drawPath(noisy, StudioDanger, style = Stroke(3f, cap = StrokeCap.Round))
    drawLine(StudioPurpleGlow, Offset(size.width * 0.1f, size.height * 0.5f), Offset(size.width * 0.9f, size.height * 0.5f), 2f)
    // Clean smooth sine-like wave below
    val clean = Path().apply {
      moveTo(size.width * 0.1f, size.height * 0.72f)
      cubicTo(size.width * 0.35f, size.height * 0.58f, size.width * 0.65f, size.height * 0.86f, size.width * 0.9f, size.height * 0.72f)
    }
    drawPath(clean, StudioSuccess, style = Stroke(4.5f, cap = StrokeCap.Round))
  }
}

@Composable
private fun Preview57AudioEnhancer(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0C0910))) {
    // Equalizer dB sliders + glowing EQ curve
    val bars = listOf(0.45f, 0.65f, 0.82f, 0.55f, 0.75f, 0.4f)
    bars.forEachIndexed { idx, h ->
      val x = size.width * (0.16f + idx * 0.135f)
      drawLine(Color(0xFF242230), Offset(x, size.height * 0.2f), Offset(x, size.height * 0.82f), 5f, StrokeCap.Round)
      drawLine(StudioGoldBright, Offset(x, size.height * 0.82f), Offset(x, size.height * (0.88f - h * 0.62f)), 5f, StrokeCap.Round)
      drawCircle(StudioOrange, 6f, Offset(x, size.height * (0.88f - h * 0.62f)))
    }
  }
}

@Composable
private fun Preview58SpeechToText(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0914))) {
    listOf(0.2f, 0.36f, 0.25f, 0.4f, 0.22f).forEachIndexed { idx, h ->
      val x = size.width * (0.28f + idx * 0.11f)
      drawLine(StudioBlueGlow, Offset(x, size.height * (0.3f - h * 0.35f)), Offset(x, size.height * (0.3f + h * 0.35f)), 6f, StrokeCap.Round)
    }
    drawRoundRect(Color(0xFF1A1828), Offset(size.width * 0.14f, size.height * 0.52f), Size(size.width * 0.72f, size.height * 0.34f), CornerRadius(10f, 10f))
    drawLine(StudioGoldBright, Offset(size.width * 0.22f, size.height * 0.64f), Offset(size.width * 0.74f, size.height * 0.64f), 4f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.75f), Offset(size.width * 0.22f, size.height * 0.76f), Offset(size.width * 0.58f, size.height * 0.76f), 4f, StrokeCap.Round)
  }
}

@Composable
private fun Preview59AudioTranslator(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0814))) {
    drawRoundRect(StudioPurpleGlow.copy(alpha = 0.35f), Offset(size.width * 0.1f, size.height * 0.22f), Size(size.width * 0.36f, size.height * 0.34f), CornerRadius(12f, 12f))
    drawRoundRect(StudioGold.copy(alpha = 0.35f), Offset(size.width * 0.54f, size.height * 0.46f), Size(size.width * 0.36f, size.height * 0.34f), CornerRadius(12f, 12f))
    drawLine(StudioGoldBright, Offset(size.width * 0.18f, size.height * 0.39f), Offset(size.width * 0.38f, size.height * 0.39f), 5f, StrokeCap.Round)
    drawLine(StudioBlueGlow, Offset(size.width * 0.62f, size.height * 0.63f), Offset(size.width * 0.82f, size.height * 0.63f), 5f, StrokeCap.Round)
    drawArc(StudioGoldBright, 200f, 140f, false, Offset(size.width * 0.32f, size.height * 0.14f), Size(size.width * 0.38f, size.height * 0.32f), style = Stroke(3f))
  }
}

@Composable
private fun Preview60PodcastMaker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0E0810))) {
    // ON AIR badge + dual studio mics
    drawRoundRect(StudioDanger, Offset(size.width * 0.34f, size.height * 0.14f), Size(size.width * 0.32f, size.height * 0.12f), CornerRadius(6f, 6f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.22f, size.height * 0.4f), Size(size.width * 0.14f, size.height * 0.26f), CornerRadius(14f, 14f))
    drawRoundRect(StudioPurpleGlow, Offset(size.width * 0.64f, size.height * 0.4f), Size(size.width * 0.14f, size.height * 0.26f), CornerRadius(14f, 14f))
    drawLine(StudioGold, Offset(size.width * 0.12f, size.height * 0.78f), Offset(size.width * 0.88f, size.height * 0.78f), 4f, StrokeCap.Round)
  }
}
