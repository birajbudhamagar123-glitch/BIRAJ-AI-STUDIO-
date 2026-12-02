package com.example.ui.tools.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

private val KeywordRegex = Regex(
  "\\b(fun|val|var|data|class|return|if|else|when|from|import|def|CREATE|TABLE|NOT|NULL|PRIMARY|KEY|DEFAULT|INDEX|ON|DESC|EXISTS|IF|INTEGER|TEXT|section|button|span)\\b",
)
private val CommentRegex = Regex("(//.*|#.*|--.*|<!--.*?-->)")
private val StringRegex = Regex("\"[^\"]*\"")
private val NumberRegex = Regex("\\b\\d+(\\.\\d+)?\\b")

fun highlightCodeSyntax(code: String): AnnotatedString = buildAnnotatedString {
  append(code)

  KeywordRegex.findAll(code).forEach { match ->
    addStyle(
      style = SpanStyle(color = StudioPurpleGlow, fontWeight = FontWeight.SemiBold),
      start = match.range.first,
      end = match.range.last + 1,
    )
  }

  NumberRegex.findAll(code).forEach { match ->
    addStyle(
      style = SpanStyle(color = StudioOrange),
      start = match.range.first,
      end = match.range.last + 1,
    )
  }

  StringRegex.findAll(code).forEach { match ->
    addStyle(
      style = SpanStyle(color = StudioSuccess),
      start = match.range.first,
      end = match.range.last + 1,
    )
  }

  CommentRegex.findAll(code).forEach { match ->
    addStyle(
      style = SpanStyle(color = StudioTextSecondary),
      start = match.range.first,
      end = match.range.last + 1,
    )
  }
}

@Composable
fun CodeStudioViewer(
  code: String,
  language: String,
  modifier: Modifier = Modifier,
) {
  val highlighted = remember(code) { highlightCodeSyntax(code) }
  val lineCount = remember(code) { code.lines().size }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = Color(0xFF07080D),
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, StudioBlueGlow.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
      .testTag("code_studio_viewer"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(StudioSurfaceElevated)
              .border(1.dp, StudioBlueGlow.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
              .padding(horizontal = 8.dp, vertical = 3.dp),
          ) {
            Text(
              text = language.uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = StudioBlueGlow,
            )
          }
          Text(
            text = "$lineCount lines",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary,
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(StudioBlack)
            .border(1.dp, StudioCardBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(
            text = "PREVIEW ONLY · SAFE",
            style = MaterialTheme.typography.labelSmall,
            color = StudioGoldBright,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(StudioBlack)
          .border(1.dp, StudioCardBorder, RoundedCornerShape(12.dp))
          .horizontalScroll(rememberScrollState())
          .padding(12.dp),
      ) {
        Text(
          text = highlighted,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 18.sp,
          ),
          color = StudioTextPrimary,
        )
      }
    }
  }
}
