package com.example.ui.tools.components

import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.FlashcardItem
import com.example.data.MindMapBranch
import com.example.data.PlannerSlot
import com.example.data.QuizQuestionItem
import com.example.data.ToolsExportHelper
import com.example.model.resolveStudioDrawable
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.tools.ChatMessageItem
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun BeforeAfterComparisonPreview(
  sourceImageUri: String?,
  demoDrawableName: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  var splitFraction by remember { mutableFloatStateOf(0.5f) }
  val animatedSplit by animateFloatAsState(targetValue = splitFraction, label = "beforeAfterSplit")
  val grayscaleMatrix = remember { ColorMatrix().apply { setToSaturation(0f) } }

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(4f / 3f)
        .clip(RoundedCornerShape(18.dp))
        .border(1.dp, StudioGold.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
    ) {
      // Enhanced / After Full Layer
      PreviewMediaLayer(
        sourceImageUri = sourceImageUri,
        demoDrawableName = demoDrawableName,
        contentDescription = contentDescription,
        colorFilter = null,
        modifier = Modifier.fillMaxSize(),
      )

      // Before Grayscale Clipped Layer
      Box(
        modifier = Modifier
          .fillMaxWidth(animatedSplit.coerceIn(0.05f, 0.95f))
          .fillMaxHeight()
          .clipToBounds(),
      ) {
        PreviewMediaLayer(
          sourceImageUri = sourceImageUri,
          demoDrawableName = demoDrawableName,
          contentDescription = "$contentDescription before",
          colorFilter = ColorFilter.colorMatrix(grayscaleMatrix),
          modifier = Modifier.fillMaxSize(),
        )
      }

      // Vertical Divider Handle
      Canvas(modifier = Modifier.fillMaxSize()) {
        val x = size.width * animatedSplit.coerceIn(0.05f, 0.95f)
        drawLine(
          brush = Brush.verticalGradient(listOf(StudioGoldBright, StudioOrange)),
          start = Offset(x, 0f),
          end = Offset(x, size.height),
          strokeWidth = 4f,
        )
        drawCircle(color = StudioGoldBright, radius = 14f, center = Offset(x, size.height / 2f))
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        ComparisonTag("BEFORE")
        ComparisonTag("AFTER · DEMO")
      }
    }

    Slider(
      value = splitFraction,
      onValueChange = { splitFraction = it },
      valueRange = 0.08f..0.92f,
      colors = SliderDefaults.colors(
        thumbColor = StudioGoldBright,
        activeTrackColor = StudioGold,
        inactiveTrackColor = StudioSurfaceElevated,
      ),
      modifier = Modifier.testTag("before_after_slider"),
    )
  }
}

@Composable
private fun ComparisonTag(label: String) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(StudioBlack.copy(alpha = 0.78f))
      .border(1.dp, StudioCardBorder, RoundedCornerShape(50))
      .padding(horizontal = 9.dp, vertical = 4.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = StudioGoldBright,
    )
  }
}

@Composable
private fun PreviewMediaLayer(
  sourceImageUri: String?,
  demoDrawableName: String,
  contentDescription: String,
  colorFilter: ColorFilter?,
  modifier: Modifier = Modifier,
) {
  if (!sourceImageUri.isNullOrBlank()) {
    AsyncImage(
      model = sourceImageUri,
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      colorFilter = colorFilter,
      modifier = modifier,
    )
  } else {
    val resId = resolveStudioDrawable(demoDrawableName)
    if (resId != null) {
      Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        colorFilter = colorFilter,
        modifier = modifier,
      )
    } else {
      Box(
        modifier = modifier.background(Brush.linearGradient(listOf(StudioPurpleGlow, StudioOrange))),
      )
    }
  }
}

@Composable
fun AudioStudioPlayerCard(
  title: String,
  transcript: String,
  spokenText: String,
  languageLabel: String,
  voiceLabel: String,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var isPlaying by remember(title, transcript) { mutableStateOf(false) }
  var progress by remember(title, transcript) { mutableFloatStateOf(0f) }
  var ttsReady by remember { mutableStateOf(false) }
  var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

  DisposableEffect(context) {
    val engine = TextToSpeech(context) { status ->
      ttsReady = (status == TextToSpeech.SUCCESS)
    }
    engine.language = Locale.US
    ttsEngine = engine
    onDispose {
      engine.stop()
      engine.shutdown()
    }
  }

  LaunchedEffect(isPlaying) {
    if (isPlaying) {
      while (isPlaying) {
        delay(120)
        progress += 0.03f
        if (progress >= 1f) {
          progress = 0f
          isPlaying = false
        }
      }
    }
  }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurfaceElevated,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, StudioOrange.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
      .testTag("audio_player_card"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(StudioGoldBright, StudioOrange)))
            .clickable {
              if (isPlaying) {
                isPlaying = false
                ttsEngine?.stop()
              } else {
                isPlaying = true
                if (ttsReady) {
                  ttsEngine?.speak(
                    spokenText.take(240),
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "biraj_audio_preview",
                  )
                }
              }
            }
            .testTag("audio_play_toggle"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause audio" else "Play audio preview",
            tint = StudioBlack,
            modifier = Modifier.size(28.dp),
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioTextPrimary,
          )
          Text(
            text = "$voiceLabel · $languageLabel · Demo Audio",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary,
          )
        }
      }

      // Animated Waveform Bars
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(42.dp),
      ) {
        val barCount = 24
        val step = size.width / barCount
        for (i in 0 until barCount) {
          val waveFactor = 0.25f + (((i * 29 + (progress * 100).toInt()) % 70) / 100f)
          val barHeight = size.height * waveFactor
          val x = i * step + step * 0.5f
          val played = (i.toFloat() / barCount) <= progress
          drawLine(
            color = if (played) StudioGoldBright else StudioPurpleGlow.copy(alpha = 0.45f),
            start = Offset(x, (size.height - barHeight) / 2f),
            end = Offset(x, (size.height + barHeight) / 2f),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
          )
        }
      }

      if (transcript.isNotBlank()) {
        Text(
          text = transcript,
          style = MaterialTheme.typography.bodyMedium,
          color = StudioTextSecondary,
        )
      }
    }
  }
}

@Composable
fun InteractiveQuizView(
  questions: List<QuizQuestionItem>,
  selections: Map<Int, Int>,
  onSelectOption: (Int, Int) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    questions.forEachIndexed { qIdx, q ->
      val chosen = selections[qIdx]
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, StudioCardBorder, RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Q${qIdx + 1}. ${q.question}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioTextPrimary,
          )
          q.options.forEachIndexed { optIdx, opt ->
            val isSelected = chosen == optIdx
            val isCorrect = optIdx == q.correctIndex
            val borderColor = when {
              chosen == null -> StudioCardBorder
              isSelected && isCorrect -> StudioSuccess
              isSelected && !isCorrect -> StudioDanger
              isCorrect -> StudioSuccess.copy(alpha = 0.6f)
              else -> StudioCardBorder
            }
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioSurface)
                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                .clickable { onSelectOption(qIdx, optIdx) }
                .padding(horizontal = 12.dp, vertical = 10.dp),
              contentAlignment = Alignment.CenterStart,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = opt,
                  style = MaterialTheme.typography.bodyMedium,
                  color = StudioTextPrimary,
                  modifier = Modifier.weight(1f),
                )
                if (chosen != null && isCorrect) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Correct option",
                    tint = StudioSuccess,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun FlipFlashcardsView(
  flashcards: List<FlashcardItem>,
  flippedIndices: Set<Int>,
  onToggleFlip: (Int) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    flashcards.forEachIndexed { index, card ->
      val flipped = index in flippedIndices
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 96.dp)
          .border(
            1.dp,
            if (flipped) StudioGoldBright else StudioPurpleGlow.copy(alpha = 0.6f),
            RoundedCornerShape(16.dp),
          )
          .clip(RoundedCornerShape(16.dp))
          .clickable { onToggleFlip(index) }
          .testTag("flashcard_$index"),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (flipped) "ANSWER · CARD ${index + 1}" else "QUESTION · CARD ${index + 1}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (flipped) StudioGoldBright else StudioPurpleGlow,
            )
            Icon(
              imageVector = Icons.Rounded.Flip,
              contentDescription = "Flip flashcard",
              tint = StudioTextSecondary,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = if (flipped) card.back else card.front,
            style = MaterialTheme.typography.bodyLarge,
            color = StudioTextPrimary,
          )
        }
      }
    }
  }
}

@Composable
fun MindMapView(branches: List<MindMapBranch>) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    branches.forEach { branch ->
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, StudioPurpleGlow.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = branch.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            branch.children.forEach { node ->
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(50))
                  .background(StudioBlack)
                  .border(1.dp, StudioBlueGlow.copy(alpha = 0.45f), RoundedCornerShape(50))
                  .padding(horizontal = 10.dp, vertical = 6.dp),
              ) {
                Text(
                  text = node,
                  style = MaterialTheme.typography.labelSmall,
                  color = StudioTextPrimary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun PlannerScheduleView(
  slots: List<PlannerSlot>,
  selectedDayIndex: Int,
  onSelectDay: (Int) -> Unit,
) {
  val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      days.forEachIndexed { idx, day ->
        val selected = idx == selectedDayIndex
        Box(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) StudioGoldBright else StudioSurfaceElevated)
            .border(1.dp, if (selected) StudioGold else StudioCardBorder, RoundedCornerShape(12.dp))
            .clickable { onSelectDay(idx) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = day,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) StudioBlack else StudioTextPrimary,
          )
        }
      }
    }

    slots.forEach { slot ->
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, StudioCardBorder, RoundedCornerShape(14.dp)),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${days[selectedDayIndex]} · ${slot.timeRange}",
              style = MaterialTheme.typography.labelSmall,
              color = StudioGoldBright,
            )
            Text(
              text = slot.title,
              style = MaterialTheme.typography.titleSmall,
              color = StudioTextPrimary,
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(StudioBlack)
              .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = slot.focusTag,
              style = MaterialTheme.typography.labelSmall,
              color = StudioPurpleGlow,
            )
          }
        }
      }
    }
  }
}

@Composable
fun ChatAssistantThread(messages: List<ChatMessageItem>) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    messages.forEach { msg ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(0.86f)
            .clip(RoundedCornerShape(16.dp))
            .background(
              if (msg.isUser) StudioGold.copy(alpha = 0.2f) else StudioSurfaceElevated,
            )
            .border(
              1.dp,
              if (msg.isUser) StudioGold.copy(alpha = 0.5f) else StudioPurpleGlow.copy(alpha = 0.45f),
              RoundedCornerShape(16.dp),
            )
            .padding(12.dp),
        ) {
          Text(
            text = msg.text,
            style = MaterialTheme.typography.bodyMedium,
            color = StudioTextPrimary,
          )
        }
      }
    }
  }
}

@Composable
fun QrCodePreviewCard(payload: String, modifier: Modifier = Modifier) {
  val bitmap = remember(payload) { ToolsExportHelper.generateQrMatrixBitmap(payload, 520) }
  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Image(
      bitmap = bitmap.asImageBitmap(),
      contentDescription = "Generated QR Code preview",
      modifier = Modifier
        .size(220.dp)
        .clip(RoundedCornerShape(18.dp))
        .border(1.5.dp, StudioGoldBright, RoundedCornerShape(18.dp)),
    )
    Text(
      text = "Encoded: $payload",
      style = MaterialTheme.typography.labelSmall,
      color = StudioTextSecondary,
    )
  }
}
