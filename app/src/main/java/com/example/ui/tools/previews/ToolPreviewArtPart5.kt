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
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RenderPreviewPart5(toolType: CreativeToolType, modifier: Modifier): Boolean {
  when (toolType) {
    CreativeToolType.AI_STUDY_ASSISTANT -> Preview81StudyDashboard(modifier)
    CreativeToolType.AI_MATH_SOLVER -> Preview82MathSolver(modifier)
    CreativeToolType.AI_QUIZ_MAKER -> Preview83QuizScreen(modifier)
    CreativeToolType.AI_FLASHCARD_MAKER -> Preview84Flashcards(modifier)
    CreativeToolType.AI_RESEARCH_ASSISTANT -> Preview85ResearchSources(modifier)
    CreativeToolType.AI_PDF_READER -> Preview86PdfReader(modifier)
    CreativeToolType.AI_NOTES_MAKER -> Preview87DigitalNotes(modifier)
    CreativeToolType.AI_MIND_MAP_MAKER -> Preview88MindMap(modifier)
    CreativeToolType.AI_PLANNER -> Preview89DailyCalendar(modifier)
    CreativeToolType.AI_IDEA_GENERATOR -> Preview90IdeaCards(modifier)
    CreativeToolType.AI_BUSINESS_PLANNER -> Preview91BusinessGrowth(modifier)
    CreativeToolType.AI_MARKETING_ASSISTANT -> Preview92MarketingFunnel(modifier)
    CreativeToolType.AI_CONTENT_PLANNER -> Preview93ContentCalendar(modifier)
    CreativeToolType.AI_HASHTAG_GENERATOR -> Preview94Hashtags(modifier)
    CreativeToolType.AI_PRODUCT_DESCRIPTION -> Preview95EcommerceProduct(modifier)
    CreativeToolType.AI_AD_COPY_MAKER -> Preview96AdBillboard(modifier)
    CreativeToolType.AI_CHAT_ASSISTANT -> Preview97ChatBubbles(modifier)
    CreativeToolType.AI_IMAGE_TO_TEXT -> Preview98ImageOcr(modifier)
    CreativeToolType.AI_QR_CODE_MAKER -> Preview99QrCode(modifier)
    CreativeToolType.AI_SMART_CREATOR -> Preview100SmartCreator(modifier)
    else -> return false
  }
  return true
}

@Composable
private fun Preview81StudyDashboard(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF090A16))) {
    // Graduation cap + progress ring
    drawCircle(Color(0xFF1B1C30), size.minDimension * 0.25f, Offset(size.width * 0.5f, size.height * 0.52f), style = Stroke(8f))
    drawArc(StudioGoldBright, -90f, 260f, false, Offset(size.width * 0.5f - size.minDimension * 0.25f, size.height * 0.52f - size.minDimension * 0.25f), Size(size.minDimension * 0.5f, size.minDimension * 0.5f), style = Stroke(8f, cap = StrokeCap.Round))
    val cap = Path().apply {
      moveTo(size.width * 0.5f, size.height * 0.24f)
      lineTo(size.width * 0.7f, size.height * 0.34f)
      lineTo(size.width * 0.5f, size.height * 0.44f)
      lineTo(size.width * 0.3f, size.height * 0.34f)
      close()
    }
    drawPath(cap, StudioPurpleGlow)
  }
}

@Composable
private fun Preview82MathSolver(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0D12))) {
    drawRoundRect(Color(0xFF131922), Offset(size.width * 0.1f, size.height * 0.14f), Size(size.width * 0.8f, size.height * 0.72f), CornerRadius(10f, 10f))
    // Coordinate axes + parabola curve
    drawLine(Color(0xFF343C50), Offset(size.width * 0.18f, size.height * 0.68f), Offset(size.width * 0.82f, size.height * 0.68f), 2f)
    drawLine(Color(0xFF343C50), Offset(size.width * 0.5f, size.height * 0.22f), Offset(size.width * 0.5f, size.height * 0.78f), 2f)
    val parabola = Path().apply {
      moveTo(size.width * 0.24f, size.height * 0.28f)
      quadraticTo(size.width * 0.5f, size.height * 0.84f, size.width * 0.76f, size.height * 0.28f)
    }
    drawPath(parabola, StudioGoldBright, style = Stroke(4f, cap = StrokeCap.Round))
    drawRoundRect(StudioSuccess, Offset(size.width * 0.62f, size.height * 0.66f), Size(size.width * 0.22f, size.height * 0.12f), CornerRadius(6f, 6f))
  }
}

@Composable
private fun Preview83QuizScreen(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0914))) {
    drawLine(Color.White, Offset(size.width * 0.16f, size.height * 0.22f), Offset(size.width * 0.84f, size.height * 0.22f), 5f, StrokeCap.Round)
    val optionColors = listOf(Color(0xFF1E1E2C), StudioSuccess, Color(0xFF1E1E2C))
    optionColors.forEachIndexed { idx, col ->
      val y = size.height * (0.34f + idx * 0.18f)
      drawRoundRect(col, Offset(size.width * 0.16f, y), Size(size.width * 0.68f, size.height * 0.12f), CornerRadius(8f, 8f))
    }
    drawCircle(StudioGoldBright, 6f, Offset(size.width * 0.22f, size.height * 0.58f))
  }
}

@Composable
private fun Preview84Flashcards(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0814))) {
    drawRoundRect(StudioPurpleGlow.copy(alpha = 0.45f), Offset(size.width * 0.24f, size.height * 0.16f), Size(size.width * 0.58f, size.height * 0.56f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF1B1928), Offset(size.width * 0.16f, size.height * 0.28f), Size(size.width * 0.58f, size.height * 0.56f), CornerRadius(14f, 14f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.16f, size.height * 0.28f), Size(size.width * 0.58f, size.height * 0.56f), CornerRadius(14f, 14f), style = Stroke(3f))
    drawLine(StudioGoldBright, Offset(size.width * 0.26f, size.height * 0.54f), Offset(size.width * 0.64f, size.height * 0.54f), 5f, StrokeCap.Round)
  }
}

@Composable
private fun Preview85ResearchSources(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF090A14))) {
    drawRoundRect(Color(0xFF1A1E2E), Offset(size.width * 0.14f, size.height * 0.18f), Size(size.width * 0.52f, size.height * 0.64f), CornerRadius(10f, 10f))
    drawLine(StudioBlueGlow, Offset(size.width * 0.22f, size.height * 0.34f), Offset(size.width * 0.56f, size.height * 0.34f), 4f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.7f), Offset(size.width * 0.22f, size.height * 0.5f), Offset(size.width * 0.54f, size.height * 0.5f), 3.5f, StrokeCap.Round)
    // Magnifying glass over research citations
    drawCircle(StudioGoldBright, size.minDimension * 0.15f, Offset(size.width * 0.66f, size.height * 0.54f), style = Stroke(4f))
    drawLine(StudioGoldBright, Offset(size.width * 0.76f, size.height * 0.65f), Offset(size.width * 0.88f, size.height * 0.78f), 5f, StrokeCap.Round)
  }
}

@Composable
private fun Preview86PdfReader(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0C0A10))) {
    drawRoundRect(Color(0xFF1C1924), Offset(size.width * 0.18f, size.height * 0.12f), Size(size.width * 0.64f, size.height * 0.76f), CornerRadius(10f, 10f))
    // Highlighted passage + bookmark ribbon
    drawRect(StudioGoldBright.copy(alpha = 0.45f), Offset(size.width * 0.25f, size.height * 0.42f), Size(size.width * 0.48f, size.height * 0.11f))
    drawLine(Color.White.copy(alpha = 0.8f), Offset(size.width * 0.25f, size.height * 0.28f), Offset(size.width * 0.68f, size.height * 0.28f), 4f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.8f), Offset(size.width * 0.25f, size.height * 0.64f), Offset(size.width * 0.62f, size.height * 0.64f), 4f, StrokeCap.Round)
    drawRect(StudioOrange, Offset(size.width * 0.68f, size.height * 0.12f), Size(size.width * 0.08f, size.height * 0.22f))
  }
}

@Composable
private fun Preview87DigitalNotes(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0C0A12))) {
    drawRoundRect(Color(0xFF191726), Offset(size.width * 0.16f, size.height * 0.12f), Size(size.width * 0.68f, size.height * 0.76f), CornerRadius(10f, 10f))
    // Cornell margin + color sticky tabs
    drawLine(StudioPurpleGlow, Offset(size.width * 0.34f, size.height * 0.12f), Offset(size.width * 0.34f, size.height * 0.88f), 2.5f)
    drawRect(StudioGoldBright, Offset(size.width * 0.82f, size.height * 0.22f), Size(size.width * 0.08f, size.height * 0.14f))
    drawRect(StudioBlueGlow, Offset(size.width * 0.82f, size.height * 0.42f), Size(size.width * 0.08f, size.height * 0.14f))
    drawLine(Color.White.copy(alpha = 0.75f), Offset(size.width * 0.4f, size.height * 0.32f), Offset(size.width * 0.74f, size.height * 0.32f), 4f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.65f), Offset(size.width * 0.4f, size.height * 0.52f), Offset(size.width * 0.7f, size.height * 0.52f), 4f, StrokeCap.Round)
  }
}

@Composable
private fun Preview88MindMap(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080714))) {
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    val nodeColors = listOf(StudioGoldBright, StudioPurpleGlow, StudioBlueGlow, StudioOrange, StudioSuccess)
    for (i in 0 until 5) {
      val a = (i * 72f - 18f) * (Math.PI / 180.0)
      val p = Offset(c.x + (cos(a) * size.minDimension * 0.32f).toFloat(), c.y + (sin(a) * size.minDimension * 0.32f).toFloat())
      drawLine(nodeColors[i].copy(alpha = 0.8f), c, p, 3.5f)
      drawCircle(nodeColors[i], size.minDimension * 0.085f, p)
    }
    drawCircle(StudioGoldBright, size.minDimension * 0.13f, c)
  }
}

@Composable
private fun Preview89DailyCalendar(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0A14))) {
    drawRoundRect(Color(0xFF161826), Offset(size.width * 0.14f, size.height * 0.14f), Size(size.width * 0.72f, size.height * 0.72f), CornerRadius(12f, 12f))
    drawRect(StudioPurpleGlow, Offset(size.width * 0.14f, size.height * 0.14f), Size(size.width * 0.72f, size.height * 0.16f))
    for (r in 0..2) {
      for (c in 0..3) {
        val highlight = (r == 1 && c == 2)
        drawRoundRect(
          if (highlight) StudioGoldBright else Color(0xFF232638),
          Offset(size.width * (0.2f + c * 0.16f), size.height * (0.38f + r * 0.15f)),
          Size(size.width * 0.12f, size.height * 0.1f),
          CornerRadius(5f, 5f),
        )
      }
    }
  }
}

@Composable
private fun Preview90IdeaCards(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0C0814))) {
    // Glowing lightbulb + rays
    drawCircle(Brush.radialGradient(listOf(StudioGoldBright.copy(alpha = 0.65f), Color.Transparent)), size.minDimension * 0.38f, Offset(size.width * 0.5f, size.height * 0.42f))
    drawCircle(StudioGoldBright, size.minDimension * 0.18f, Offset(size.width * 0.5f, size.height * 0.42f))
    drawRoundRect(StudioOrange, Offset(size.width * 0.43f, size.height * 0.6f), Size(size.width * 0.14f, size.height * 0.12f), CornerRadius(4f, 4f))
    for (i in 0..4) {
      val a = (i * 45f - 180f) * (Math.PI / 180.0)
      drawLine(StudioGoldBright, Offset(size.width * 0.5f + (cos(a) * size.minDimension * 0.24f).toFloat(), size.height * 0.42f + (sin(a) * size.minDimension * 0.24f).toFloat()), Offset(size.width * 0.5f + (cos(a) * size.minDimension * 0.34f).toFloat(), size.height * 0.42f + (sin(a) * size.minDimension * 0.34f).toFloat()), 3.5f, StrokeCap.Round)
    }
  }
}

@Composable
private fun Preview91BusinessGrowth(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF090A10))) {
    // Ascending growth line chart over bars
    val heights = listOf(0.22f, 0.36f, 0.48f, 0.66f)
    heights.forEachIndexed { idx, h ->
      drawRoundRect(StudioPurpleGlow.copy(alpha = 0.6f), Offset(size.width * (0.16f + idx * 0.18f), size.height * (0.82f - h)), Size(size.width * 0.11f, size.height * h), CornerRadius(6f, 6f))
    }
    val trend = Path().apply {
      moveTo(size.width * 0.16f, size.height * 0.66f)
      lineTo(size.width * 0.38f, size.height * 0.52f)
      lineTo(size.width * 0.58f, size.height * 0.38f)
      lineTo(size.width * 0.82f, size.height * 0.18f)
    }
    drawPath(trend, StudioGoldBright, style = Stroke(4.5f, cap = StrokeCap.Round))
    drawCircle(StudioGoldBright, 7f, Offset(size.width * 0.82f, size.height * 0.18f))
  }
}

@Composable
private fun Preview92MarketingFunnel(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D0812))) {
    // Megaphone + radiating campaign waves
    val horn = Path().apply {
      moveTo(size.width * 0.24f, size.height * 0.44f)
      lineTo(size.width * 0.6f, size.height * 0.26f)
      lineTo(size.width * 0.6f, size.height * 0.68f)
      lineTo(size.width * 0.24f, size.height * 0.54f)
      close()
    }
    drawPath(horn, Brush.linearGradient(listOf(StudioOrange, StudioGoldBright)))
    drawArc(StudioPurpleGlow, -45f, 90f, false, Offset(size.width * 0.55f, size.height * 0.28f), Size(size.width * 0.28f, size.height * 0.38f), style = Stroke(3.5f, cap = StrokeCap.Round))
    drawArc(StudioGoldBright, -45f, 90f, false, Offset(size.width * 0.62f, size.height * 0.2f), Size(size.width * 0.32f, size.height * 0.54f), style = Stroke(3.5f, cap = StrokeCap.Round))
  }
}

@Composable
private fun Preview93ContentCalendar(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF090814))) {
    val badges = listOf(StudioPurpleGlow, StudioGoldBright, StudioBlueGlow, StudioOrange, StudioSuccess, StudioPurpleGlow)
    for (r in 0..1) {
      for (c in 0..2) {
        val x = size.width * (0.14f + c * 0.25f)
        val y = size.height * (0.24f + r * 0.3f)
        drawRoundRect(Color(0xFF191B2C), Offset(x, y), Size(size.width * 0.21f, size.height * 0.23f), CornerRadius(8f, 8f))
        drawCircle(badges[r * 3 + c], 6f, Offset(x + size.width * 0.1f, y + size.height * 0.11f))
      }
    }
  }
}

@Composable
private fun Preview94Hashtags(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0814))) {
    // Bold glowing "#" hashtag grid
    drawLine(StudioGoldBright, Offset(size.width * 0.38f, size.height * 0.22f), Offset(size.width * 0.32f, size.height * 0.78f), 7f, StrokeCap.Round)
    drawLine(StudioGoldBright, Offset(size.width * 0.66f, size.height * 0.22f), Offset(size.width * 0.6f, size.height * 0.78f), 7f, StrokeCap.Round)
    drawLine(StudioPurpleGlow, Offset(size.width * 0.2f, size.height * 0.4f), Offset(size.width * 0.8f, size.height * 0.4f), 7f, StrokeCap.Round)
    drawLine(StudioBlueGlow, Offset(size.width * 0.18f, size.height * 0.6f), Offset(size.width * 0.78f, size.height * 0.6f), 7f, StrokeCap.Round)
  }
}

@Composable
private fun Preview95EcommerceProduct(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A090E))) {
    drawRoundRect(Color(0xFF171620), Offset(size.width * 0.14f, size.height * 0.14f), Size(size.width * 0.72f, size.height * 0.72f), CornerRadius(12f, 12f))
    // Product box + 5 gold review stars + description lines
    drawRoundRect(Brush.linearGradient(listOf(StudioPurpleGlow, StudioGoldBright)), Offset(size.width * 0.22f, size.height * 0.22f), Size(size.width * 0.28f, size.height * 0.36f), CornerRadius(8f, 8f))
    for (i in 0..4) drawCircle(StudioGoldBright, 4f, Offset(size.width * (0.56f + i * 0.055f), size.height * 0.28f))
    drawLine(Color.White, Offset(size.width * 0.55f, size.height * 0.42f), Offset(size.width * 0.78f, size.height * 0.42f), 4f, StrokeCap.Round)
    drawLine(StudioGoldBright, Offset(size.width * 0.22f, size.height * 0.7f), Offset(size.width * 0.76f, size.height * 0.7f), 4f, StrokeCap.Round)
  }
}

@Composable
private fun Preview96AdBillboard(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D080E))) {
    drawRoundRect(Brush.linearGradient(listOf(StudioOrange, StudioPurpleGlow)), Offset(size.width * 0.12f, size.height * 0.16f), Size(size.width * 0.76f, size.height * 0.68f), CornerRadius(12f, 12f))
    drawCircle(StudioGoldBright, size.minDimension * 0.14f, Offset(size.width * 0.72f, size.height * 0.34f))
    drawLine(Color.White, Offset(size.width * 0.2f, size.height * 0.42f), Offset(size.width * 0.54f, size.height * 0.42f), 6f, StrokeCap.Round)
    drawRoundRect(Color.Black, Offset(size.width * 0.2f, size.height * 0.58f), Size(size.width * 0.34f, size.height * 0.13f), CornerRadius(10f, 10f))
  }
}

@Composable
private fun Preview97ChatBubbles(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080914))) {
    // Bot reply bubble + User gold reply bubble + typing dots
    drawRoundRect(Color(0xFF1F1B33), Offset(size.width * 0.12f, size.height * 0.18f), Size(size.width * 0.58f, size.height * 0.22f), CornerRadius(14f, 14f))
    drawRoundRect(StudioGold.copy(alpha = 0.85f), Offset(size.width * 0.3f, size.height * 0.48f), Size(size.width * 0.58f, size.height * 0.2f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF1F1B33), Offset(size.width * 0.12f, size.height * 0.74f), Size(size.width * 0.32f, size.height * 0.13f), CornerRadius(12f, 12f))
    drawCircle(StudioGoldBright, 4f, Offset(size.width * 0.21f, size.height * 0.805f))
    drawCircle(StudioGoldBright, 4f, Offset(size.width * 0.28f, size.height * 0.805f))
    drawCircle(StudioGoldBright, 4f, Offset(size.width * 0.35f, size.height * 0.805f))
  }
}

@Composable
private fun Preview98ImageOcr(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF090A12))) {
    // Camera scan corners + laser beam + extracted text
    drawRoundRect(Color(0xFF1A1E2E), Offset(size.width * 0.2f, size.height * 0.14f), Size(size.width * 0.6f, size.height * 0.38f), CornerRadius(8f, 8f))
    drawLine(StudioGoldBright, Offset(size.width * 0.16f, size.height * 0.34f), Offset(size.width * 0.84f, size.height * 0.34f), 3.5f)
    drawLine(StudioSuccess, Offset(size.width * 0.2f, size.height * 0.64f), Offset(size.width * 0.76f, size.height * 0.64f), 4.5f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.8f), Offset(size.width * 0.2f, size.height * 0.76f), Offset(size.width * 0.62f, size.height * 0.76f), 4.5f, StrokeCap.Round)
  }
}

@Composable
private fun Preview99QrCode(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF07070A))) {
    val grid = 7
    val boxSize = size.minDimension * 0.66f
    val startX = (size.width - boxSize) / 2f
    val startY = (size.height - boxSize) / 2f
    val cell = boxSize / grid
    for (r in 0 until grid) {
      for (c in 0 until grid) {
        val finder = (r < 2 && c < 2) || (r < 2 && c >= grid - 2) || (r >= grid - 2 && c < 2)
        if (finder || ((r * 5 + c * 3) % 2 == 0)) {
          drawRoundRect(
            if (finder) StudioOrange else StudioGoldBright,
            Offset(startX + c * cell + 1.5f, startY + r * cell + 1.5f),
            Size(cell - 3f, cell - 3f),
            CornerRadius(3f, 3f),
          )
        }
      }
    }
  }
}

@Composable
private fun Preview100SmartCreator(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF070512))) {
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    drawCircle(Brush.radialGradient(listOf(StudioGoldBright.copy(alpha = 0.55f), StudioPurpleGlow.copy(alpha = 0.25f), Color.Transparent)), size.minDimension * 0.42f, c)
    drawCircle(StudioPurpleGlow, size.minDimension * 0.3f, c, style = Stroke(2.5f))
    val orbitColors = listOf(StudioGoldBright, StudioBlueGlow, StudioOrange, StudioSuccess)
    for (i in 0..3) {
      val a = (i * 90f + 45f) * (Math.PI / 180.0)
      drawCircle(orbitColors[i], size.minDimension * 0.07f, Offset(c.x + (cos(a) * size.minDimension * 0.3f).toFloat(), c.y + (sin(a) * size.minDimension * 0.3f).toFloat()))
    }
    drawCircle(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange)), size.minDimension * 0.13f, c)
  }
}
