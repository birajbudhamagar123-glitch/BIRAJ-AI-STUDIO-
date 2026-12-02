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

@Composable
fun RenderPreviewPart4(toolType: CreativeToolType, modifier: Modifier): Boolean {
  when (toolType) {
    CreativeToolType.AI_WRITING_ASSISTANT -> Preview61WritingWorkspace(modifier)
    CreativeToolType.AI_STORY_WRITER -> Preview62StoryBook(modifier)
    CreativeToolType.AI_POETRY_MAKER -> Preview63PoetryPage(modifier)
    CreativeToolType.AI_EMAIL_WRITER -> Preview64EmailCompose(modifier)
    CreativeToolType.AI_RESUME_MAKER -> Preview65ResumeCV(modifier)
    CreativeToolType.AI_PRESENTATION_MAKER -> Preview66SlidesDeck(modifier)
    CreativeToolType.AI_PDF_MAKER -> Preview67PdfDocument(modifier)
    CreativeToolType.AI_TEXT_SUMMARIZER -> Preview68TextSummarizer(modifier)
    CreativeToolType.AI_TRANSLATOR -> Preview69Translator(modifier)
    CreativeToolType.AI_GRAMMAR_CHECKER -> Preview70GrammarChecker(modifier)
    CreativeToolType.AI_CODE_GENERATOR -> Preview71CodeEditor(modifier)
    CreativeToolType.AI_WEBSITE_BUILDER -> Preview72WebsitePreview(modifier)
    CreativeToolType.AI_APP_BUILDER -> Preview73AppInterface(modifier)
    CreativeToolType.AI_HTML_GENERATOR -> Preview74HtmlSplit(modifier)
    CreativeToolType.AI_PYTHON_ASSISTANT -> Preview75PythonEditor(modifier)
    CreativeToolType.AI_BUG_FIXER -> Preview76BugFixer(modifier)
    CreativeToolType.AI_CODE_EXPLAINER -> Preview77CodeExplainer(modifier)
    CreativeToolType.AI_UI_DESIGNER -> Preview78UiDesigner(modifier)
    CreativeToolType.AI_DATABASE_DESIGNER -> Preview79DatabaseDiagram(modifier)
    CreativeToolType.AI_API_ASSISTANT -> Preview80ApiDiagram(modifier)
    else -> return false
  }
  return true
}

@Composable
private fun Preview61WritingWorkspace(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0C0A12))) {
    drawRoundRect(Color(0xFF171422), Offset(size.width * 0.14f, size.height * 0.14f), Size(size.width * 0.72f, size.height * 0.72f), CornerRadius(10f, 10f))
    drawLine(StudioGoldBright, Offset(size.width * 0.22f, size.height * 0.28f), Offset(size.width * 0.56f, size.height * 0.28f), 5f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.7f), Offset(size.width * 0.22f, size.height * 0.44f), Offset(size.width * 0.74f, size.height * 0.44f), 3.5f, StrokeCap.Round)
    drawLine(StudioPurpleGlow, Offset(size.width * 0.22f, size.height * 0.58f), Offset(size.width * 0.66f, size.height * 0.58f), 3.5f, StrokeCap.Round)
    // Glowing pen nib
    val nib = Path().apply {
      moveTo(size.width * 0.68f, size.height * 0.68f)
      lineTo(size.width * 0.84f, size.height * 0.48f)
      lineTo(size.width * 0.88f, size.height * 0.54f)
      close()
    }
    drawPath(nib, StudioGoldBright)
  }
}

@Composable
private fun Preview62StoryBook(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0B0816))) {
    // Open storybook pages emitting magic stars
    val leftPage = Path().apply {
      moveTo(size.width * 0.5f, size.height * 0.8f)
      lineTo(size.width * 0.14f, size.height * 0.72f)
      lineTo(size.width * 0.14f, size.height * 0.46f)
      lineTo(size.width * 0.5f, size.height * 0.54f)
      close()
    }
    val rightPage = Path().apply {
      moveTo(size.width * 0.5f, size.height * 0.8f)
      lineTo(size.width * 0.86f, size.height * 0.72f)
      lineTo(size.width * 0.86f, size.height * 0.46f)
      lineTo(size.width * 0.5f, size.height * 0.54f)
      close()
    }
    drawPath(leftPage, Color(0xFF231D36))
    drawPath(rightPage, Color(0xFF2B2242))
    drawPath(leftPage, StudioGold, style = Stroke(2f))
    drawPath(rightPage, StudioGold, style = Stroke(2f))
    drawCircle(StudioGoldBright, 7f, Offset(size.width * 0.5f, size.height * 0.26f))
    drawCircle(StudioPurpleGlow, 5f, Offset(size.width * 0.36f, size.height * 0.34f))
    drawCircle(StudioOrange, 5f, Offset(size.width * 0.64f, size.height * 0.32f))
  }
}

@Composable
private fun Preview63PoetryPage(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0E0A14))) {
    drawRoundRect(Color(0xFF1A1424), Offset(size.width * 0.2f, size.height * 0.12f), Size(size.width * 0.6f, size.height * 0.76f), CornerRadius(10f, 10f))
    // Centered stanza rhythm lines + quill arc
    listOf(0.36f, 0.48f, 0.32f, 0.44f).forEachIndexed { idx, w ->
      val y = size.height * (0.28f + idx * 0.12f)
      drawLine(StudioGoldBright.copy(alpha = 0.85f), Offset(size.width * (0.5f - w * 0.5f), y), Offset(size.width * (0.5f + w * 0.5f), y), 3.5f, StrokeCap.Round)
    }
    drawArc(StudioPurpleGlow, 220f, 120f, false, Offset(size.width * 0.58f, size.height * 0.56f), Size(size.width * 0.26f, size.height * 0.24f), style = Stroke(4f, cap = StrokeCap.Round))
  }
}

@Composable
private fun Preview64EmailCompose(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0B12))) {
    drawRoundRect(Color(0xFF161926), Offset(size.width * 0.12f, size.height * 0.16f), Size(size.width * 0.76f, size.height * 0.68f), CornerRadius(12f, 12f))
    drawLine(StudioBlueGlow, Offset(size.width * 0.18f, size.height * 0.28f), Offset(size.width * 0.62f, size.height * 0.28f), 4f, StrokeCap.Round)
    drawLine(Color(0xFF2B2F42), Offset(size.width * 0.18f, size.height * 0.38f), Offset(size.width * 0.82f, size.height * 0.38f), 2f)
    drawLine(Color.White.copy(alpha = 0.75f), Offset(size.width * 0.18f, size.height * 0.5f), Offset(size.width * 0.78f, size.height * 0.5f), 3.5f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.65f), Offset(size.width * 0.18f, size.height * 0.6f), Offset(size.width * 0.64f, size.height * 0.6f), 3.5f, StrokeCap.Round)
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.58f, size.height * 0.7f), Size(size.width * 0.24f, size.height * 0.09f), CornerRadius(10f, 10f))
  }
}

@Composable
private fun Preview65ResumeCV(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0B0B10))) {
    drawRoundRect(Color(0xFF181A24), Offset(size.width * 0.18f, size.height * 0.1f), Size(size.width * 0.64f, size.height * 0.8f), CornerRadius(10f, 10f))
    // Left sidebar column + circular avatar
    drawRect(Color(0xFF232234), Offset(size.width * 0.18f, size.height * 0.1f), Size(size.width * 0.22f, size.height * 0.8f))
    drawCircle(StudioGoldBright, size.minDimension * 0.07f, Offset(size.width * 0.29f, size.height * 0.24f))
    drawLine(StudioGoldBright, Offset(size.width * 0.45f, size.height * 0.22f), Offset(size.width * 0.75f, size.height * 0.22f), 5f, StrokeCap.Round)
    for (i in 0..3) {
      drawLine(Color.White.copy(alpha = 0.65f), Offset(size.width * 0.45f, size.height * (0.38f + i * 0.12f)), Offset(size.width * 0.74f, size.height * (0.38f + i * 0.12f)), 3.5f, StrokeCap.Round)
    }
  }
}

@Composable
private fun Preview66SlidesDeck(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0912))) {
    // Back deck slide
    drawRoundRect(Color(0xFF1E1930), Offset(size.width * 0.22f, size.height * 0.14f), Size(size.width * 0.64f, size.height * 0.44f), CornerRadius(10f, 10f))
    // Front main slide with bar chart
    drawRoundRect(Color(0xFF141828), Offset(size.width * 0.12f, size.height * 0.34f), Size(size.width * 0.68f, size.height * 0.5f), CornerRadius(10f, 10f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.12f, size.height * 0.34f), Size(size.width * 0.68f, size.height * 0.5f), CornerRadius(10f, 10f), style = Stroke(2.5f))
    drawRect(StudioPurpleGlow, Offset(size.width * 0.22f, size.height * 0.58f), Size(size.width * 0.1f, size.height * 0.18f))
    drawRect(StudioGoldBright, Offset(size.width * 0.36f, size.height * 0.48f), Size(size.width * 0.1f, size.height * 0.28f))
    drawRect(StudioOrange, Offset(size.width * 0.5f, size.height * 0.54f), Size(size.width * 0.1f, size.height * 0.22f))
  }
}

@Composable
private fun Preview67PdfDocument(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0D080C))) {
    drawRoundRect(Color(0xFF1B1922), Offset(size.width * 0.22f, size.height * 0.12f), Size(size.width * 0.56f, size.height * 0.76f), CornerRadius(10f, 10f))
    drawRoundRect(StudioDanger, Offset(size.width * 0.28f, size.height * 0.2f), Size(size.width * 0.24f, size.height * 0.12f), CornerRadius(6f, 6f))
    for (i in 0..2) {
      drawLine(Color.White.copy(alpha = 0.7f), Offset(size.width * 0.28f, size.height * (0.44f + i * 0.11f)), Offset(size.width * 0.7f, size.height * (0.44f + i * 0.11f)), 3.5f, StrokeCap.Round)
    }
    drawCircle(StudioGoldBright, 7f, Offset(size.width * 0.66f, size.height * 0.76f))
  }
}

@Composable
private fun Preview68TextSummarizer(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0A12))) {
    // Dense lines left -> 3 crisp bullet highlights right
    for (i in 0..5) {
      drawLine(Color(0xFF4B4E64), Offset(size.width * 0.1f, size.height * (0.2f + i * 0.11f)), Offset(size.width * 0.42f, size.height * (0.2f + i * 0.11f)), 3f, StrokeCap.Round)
    }
    drawLine(StudioGoldBright, Offset(size.width * 0.46f, size.height * 0.5f), Offset(size.width * 0.56f, size.height * 0.5f), 4f, StrokeCap.Round)
    for (i in 0..2) {
      val y = size.height * (0.3f + i * 0.2f)
      drawCircle(StudioGoldBright, 4.5f, Offset(size.width * 0.62f, y))
      drawLine(StudioSuccess, Offset(size.width * 0.68f, y), Offset(size.width * 0.88f, y), 4.5f, StrokeCap.Round)
    }
  }
}

@Composable
private fun Preview69Translator(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080A14))) {
    drawRoundRect(Color(0xFF1A1D2E), Offset(size.width * 0.1f, size.height * 0.18f), Size(size.width * 0.36f, size.height * 0.42f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF241B30), Offset(size.width * 0.54f, size.height * 0.4f), Size(size.width * 0.36f, size.height * 0.42f), CornerRadius(10f, 10f))
    drawLine(StudioBlueGlow, Offset(size.width * 0.16f, size.height * 0.36f), Offset(size.width * 0.38f, size.height * 0.36f), 5f, StrokeCap.Round)
    drawLine(StudioGoldBright, Offset(size.width * 0.6f, size.height * 0.58f), Offset(size.width * 0.82f, size.height * 0.58f), 5f, StrokeCap.Round)
    drawCircle(StudioPurpleGlow, size.minDimension * 0.08f, Offset(size.width * 0.5f, size.height * 0.26f), style = Stroke(2.5f))
  }
}

@Composable
private fun Preview70GrammarChecker(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0B10))) {
    drawRoundRect(Color(0xFF161822), Offset(size.width * 0.12f, size.height * 0.18f), Size(size.width * 0.76f, size.height * 0.64f), CornerRadius(12f, 12f))
    drawLine(Color.White.copy(alpha = 0.7f), Offset(size.width * 0.2f, size.height * 0.34f), Offset(size.width * 0.72f, size.height * 0.34f), 4f, StrokeCap.Round)
    // Corrected red squiggly -> green checkmark
    drawLine(StudioDanger, Offset(size.width * 0.2f, size.height * 0.42f), Offset(size.width * 0.44f, size.height * 0.42f), 3f)
    drawLine(StudioSuccess, Offset(size.width * 0.2f, size.height * 0.56f), Offset(size.width * 0.65f, size.height * 0.56f), 4.5f, StrokeCap.Round)
    drawCircle(StudioSuccess, size.minDimension * 0.09f, Offset(size.width * 0.75f, size.height * 0.68f))
  }
}

@Composable
private fun Preview71CodeEditor(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF060910))) {
    drawRoundRect(Color(0xFF0F1420), Offset(size.width * 0.08f, size.height * 0.14f), Size(size.width * 0.84f, size.height * 0.72f), CornerRadius(10f, 10f))
    // Traffic light dots
    drawCircle(StudioDanger, 4f, Offset(size.width * 0.15f, size.height * 0.22f))
    drawCircle(StudioGoldBright, 4f, Offset(size.width * 0.21f, size.height * 0.22f))
    drawCircle(StudioSuccess, 4f, Offset(size.width * 0.27f, size.height * 0.22f))
    val colors = listOf(StudioPurpleGlow, StudioBlueGlow, StudioSuccess, StudioGoldBright)
    for (i in 0..3) {
      val y = size.height * (0.36f + i * 0.12f)
      drawLine(colors[i], Offset(size.width * (0.16f + (i % 2) * 0.08f), y), Offset(size.width * (0.76f - i * 0.07f), y), 4.5f, StrokeCap.Round)
    }
  }
}

@Composable
private fun Preview72WebsitePreview(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF070A14))) {
    drawRoundRect(Color(0xFF131828), Offset(size.width * 0.08f, size.height * 0.14f), Size(size.width * 0.84f, size.height * 0.72f), CornerRadius(10f, 10f))
    // Browser nav bar + hero gradient + CTA
    drawRect(Color(0xFF1E2438), Offset(size.width * 0.08f, size.height * 0.14f), Size(size.width * 0.84f, size.height * 0.12f))
    drawRoundRect(Brush.horizontalGradient(listOf(StudioPurpleGlow, StudioBlueGlow)), Offset(size.width * 0.14f, size.height * 0.32f), Size(size.width * 0.72f, size.height * 0.26f), CornerRadius(8f, 8f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.14f, size.height * 0.66f), Size(size.width * 0.28f, size.height * 0.11f), CornerRadius(8f, 8f))
  }
}

@Composable
private fun Preview73AppInterface(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080812))) {
    drawRoundRect(Color(0xFF1E1E2E), Offset(size.width * 0.3f, size.height * 0.08f), Size(size.width * 0.4f, size.height * 0.84f), CornerRadius(18f, 18f))
    drawRoundRect(Color(0xFF0B0C14), Offset(size.width * 0.33f, size.height * 0.12f), Size(size.width * 0.34f, size.height * 0.76f), CornerRadius(14f, 14f))
    drawRoundRect(StudioPurpleGlow, Offset(size.width * 0.36f, size.height * 0.2f), Size(size.width * 0.28f, size.height * 0.2f), CornerRadius(8f, 8f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.36f, size.height * 0.45f), Size(size.width * 0.13f, size.height * 0.18f), CornerRadius(6f, 6f))
    drawRoundRect(StudioBlueGlow, Offset(size.width * 0.51f, size.height * 0.45f), Size(size.width * 0.13f, size.height * 0.18f), CornerRadius(6f, 6f))
    drawCircle(StudioOrange, 7f, Offset(size.width * 0.6f, size.height * 0.77f))
  }
}

@Composable
private fun Preview74HtmlSplit(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF070A12))) {
    // Left HTML code + Right live preview
    drawRoundRect(Color(0xFF121622), Offset(size.width * 0.08f, size.height * 0.16f), Size(size.width * 0.4f, size.height * 0.68f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF1A1E2E), Offset(size.width * 0.52f, size.height * 0.16f), Size(size.width * 0.4f, size.height * 0.68f), CornerRadius(8f, 8f))
    drawLine(StudioOrange, Offset(size.width * 0.13f, size.height * 0.32f), Offset(size.width * 0.4f, size.height * 0.32f), 4f, StrokeCap.Round)
    drawLine(StudioBlueGlow, Offset(size.width * 0.16f, size.height * 0.48f), Offset(size.width * 0.42f, size.height * 0.48f), 4f, StrokeCap.Round)
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.58f, size.height * 0.28f), Size(size.width * 0.28f, size.height * 0.18f), CornerRadius(6f, 6f))
    drawLine(Color.White.copy(alpha = 0.8f), Offset(size.width * 0.58f, size.height * 0.58f), Offset(size.width * 0.84f, size.height * 0.58f), 4f, StrokeCap.Round)
  }
}

@Composable
private fun Preview75PythonEditor(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF060C14))) {
    drawRoundRect(Color(0xFF101926), Offset(size.width * 0.1f, size.height * 0.14f), Size(size.width * 0.8f, size.height * 0.72f), CornerRadius(12f, 12f))
    // Python dual blue-and-gold interlocking capsule motif + def lines
    drawRoundRect(StudioBlueGlow, Offset(size.width * 0.18f, size.height * 0.24f), Size(size.width * 0.16f, size.height * 0.18f), CornerRadius(10f, 10f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.26f, size.height * 0.34f), Size(size.width * 0.16f, size.height * 0.18f), CornerRadius(10f, 10f))
    drawLine(StudioSuccess, Offset(size.width * 0.48f, size.height * 0.32f), Offset(size.width * 0.82f, size.height * 0.32f), 4.5f, StrokeCap.Round)
    drawLine(StudioBlueGlow, Offset(size.width * 0.18f, size.height * 0.66f), Offset(size.width * 0.74f, size.height * 0.66f), 4.5f, StrokeCap.Round)
  }
}

@Composable
private fun Preview76BugFixer(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0812))) {
    drawRoundRect(Color(0xFF151622), Offset(size.width * 0.1f, size.height * 0.16f), Size(size.width * 0.8f, size.height * 0.68f), CornerRadius(10f, 10f))
    // Red error line replaced by green fixed line
    drawLine(StudioDanger, Offset(size.width * 0.18f, size.height * 0.34f), Offset(size.width * 0.58f, size.height * 0.34f), 5f, StrokeCap.Round)
    drawCircle(StudioDanger, 8f, Offset(size.width * 0.72f, size.height * 0.34f))
    drawLine(StudioSuccess, Offset(size.width * 0.18f, size.height * 0.64f), Offset(size.width * 0.66f, size.height * 0.64f), 5f, StrokeCap.Round)
    drawCircle(StudioSuccess, 9f, Offset(size.width * 0.76f, size.height * 0.64f))
  }
}

@Composable
private fun Preview77CodeExplainer(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF080A14))) {
    drawRoundRect(Color(0xFF111626), Offset(size.width * 0.08f, size.height * 0.18f), Size(size.width * 0.38f, size.height * 0.64f), CornerRadius(8f, 8f))
    drawLine(StudioBlueGlow, Offset(size.width * 0.14f, size.height * 0.34f), Offset(size.width * 0.4f, size.height * 0.34f), 4f, StrokeCap.Round)
    drawLine(StudioPurpleGlow, Offset(size.width * 0.14f, size.height * 0.52f), Offset(size.width * 0.38f, size.height * 0.52f), 4f, StrokeCap.Round)
    // Connector + Explanation card on right
    drawLine(StudioGoldBright, Offset(size.width * 0.46f, size.height * 0.44f), Offset(size.width * 0.54f, size.height * 0.44f), 3f)
    drawRoundRect(Color(0xFF1F1B2C), Offset(size.width * 0.54f, size.height * 0.22f), Size(size.width * 0.38f, size.height * 0.56f), CornerRadius(10f, 10f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.54f, size.height * 0.22f), Size(size.width * 0.38f, size.height * 0.56f), CornerRadius(10f, 10f), style = Stroke(2f))
    drawLine(Color.White, Offset(size.width * 0.6f, size.height * 0.4f), Offset(size.width * 0.85f, size.height * 0.4f), 3.5f, StrokeCap.Round)
    drawLine(StudioGoldBright, Offset(size.width * 0.6f, size.height * 0.56f), Offset(size.width * 0.78f, size.height * 0.56f), 3.5f, StrokeCap.Round)
  }
}

@Composable
private fun Preview78UiDesigner(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF0A0814))) {
    // Artboard canvas + palette swatches
    drawRoundRect(Color(0xFF161524), Offset(size.width * 0.14f, size.height * 0.14f), Size(size.width * 0.52f, size.height * 0.72f), CornerRadius(12f, 12f))
    drawRoundRect(StudioPurpleGlow, Offset(size.width * 0.2f, size.height * 0.22f), Size(size.width * 0.4f, size.height * 0.22f), CornerRadius(8f, 8f))
    drawCircle(StudioGoldBright, 9f, Offset(size.width * 0.8f, size.height * 0.28f))
    drawCircle(StudioPurpleGlow, 9f, Offset(size.width * 0.8f, size.height * 0.48f))
    drawCircle(StudioBlueGlow, 9f, Offset(size.width * 0.8f, size.height * 0.68f))
  }
}

@Composable
private fun Preview79DatabaseDiagram(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF060B12))) {
    // 3 linked Entity tables
    drawLine(StudioGoldBright, Offset(size.width * 0.36f, size.height * 0.34f), Offset(size.width * 0.64f, size.height * 0.34f), 3f)
    drawLine(StudioBlueGlow, Offset(size.width * 0.5f, size.height * 0.34f), Offset(size.width * 0.5f, size.height * 0.68f), 3f)
    drawRoundRect(Color(0xFF151E2E), Offset(size.width * 0.1f, size.height * 0.2f), Size(size.width * 0.32f, size.height * 0.28f), CornerRadius(8f, 8f))
    drawRoundRect(StudioBlueGlow, Offset(size.width * 0.1f, size.height * 0.2f), Size(size.width * 0.32f, size.height * 0.28f), CornerRadius(8f, 8f), style = Stroke(2.5f))
    drawRoundRect(Color(0xFF151E2E), Offset(size.width * 0.58f, size.height * 0.2f), Size(size.width * 0.32f, size.height * 0.28f), CornerRadius(8f, 8f))
    drawRoundRect(StudioGoldBright, Offset(size.width * 0.58f, size.height * 0.2f), Size(size.width * 0.32f, size.height * 0.28f), CornerRadius(8f, 8f), style = Stroke(2.5f))
    drawRoundRect(Color(0xFF151E2E), Offset(size.width * 0.32f, size.height * 0.62f), Size(size.width * 0.36f, size.height * 0.26f), CornerRadius(8f, 8f))
    drawRoundRect(StudioPurpleGlow, Offset(size.width * 0.32f, size.height * 0.62f), Size(size.width * 0.36f, size.height * 0.26f), CornerRadius(8f, 8f), style = Stroke(2.5f))
  }
}

@Composable
private fun Preview80ApiDiagram(modifier: Modifier) {
  Canvas(modifier = modifier.fillMaxSize().background(Color(0xFF070A12))) {
    drawLine(StudioSuccess, Offset(size.width * 0.26f, size.height * 0.42f), Offset(size.width * 0.74f, size.height * 0.42f), 4f)
    drawLine(StudioBlueGlow, Offset(size.width * 0.74f, size.height * 0.58f), Offset(size.width * 0.26f, size.height * 0.58f), 4f)
    drawCircle(StudioGoldBright, size.minDimension * 0.14f, Offset(size.width * 0.22f, size.height * 0.5f))
    drawCircle(StudioPurpleGlow, size.minDimension * 0.14f, Offset(size.width * 0.78f, size.height * 0.5f))
    drawRoundRect(Color(0xFF121826), Offset(size.width * 0.4f, size.height * 0.38f), Size(size.width * 0.2f, size.height * 0.24f), CornerRadius(8f, 8f))
    drawRoundRect(StudioSuccess, Offset(size.width * 0.4f, size.height * 0.38f), Size(size.width * 0.2f, size.height * 0.24f), CornerRadius(8f, 8f), style = Stroke(2.5f))
  }
}
