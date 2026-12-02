package com.example.ui.studio.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.StudioStyle
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StyleDetailScreen(
  style: StudioStyle,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onUseThisStyle: () -> Unit,
) {
  BackHandler(onBack = onBack)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(StudioBlack)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              StudioPurpleGlow.copy(alpha = 0.22f),
              StudioBlueGlow.copy(alpha = 0.1f),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.2f, size.height * 0.12f),
            radius = size.maxDimension * 0.6f,
          ),
          radius = size.maxDimension * 0.6f,
          center = Offset(size.width * 0.2f, size.height * 0.12f),
        )
      }
      .statusBarsPadding()
      .navigationBarsPadding()
      .testTag("style_detail_screen"),
  ) {
    // Top Navigation Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .background(StudioSurfaceElevated)
          .border(1.dp, StudioCardBorder, CircleShape)
          .testTag("style_detail_back"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          tint = StudioTextPrimary,
        )
      }

      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(StudioSurfaceElevated)
          .border(1.dp, StudioPurpleGlow.copy(alpha = 0.45f), RoundedCornerShape(50))
          .padding(horizontal = 12.dp, vertical = 5.dp),
      ) {
        Text(
          text = style.quickCategory.label.uppercase(),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = StudioGoldBright,
        )
      }

      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .background(StudioSurfaceElevated)
          .border(
            1.dp,
            if (style.isFavorite) StudioOrange.copy(alpha = 0.7f) else StudioCardBorder,
            CircleShape,
          )
          .testTag("style_detail_favorite"),
      ) {
        Icon(
          imageVector = if (style.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
          contentDescription = "Favorite style",
          tint = if (style.isFavorite) StudioOrange else StudioTextPrimary,
        )
      }
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp),
    ) {
      // Glowing Hero Style Preview
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(0.95f)
          .clip(RoundedCornerShape(26.dp))
          .border(
            width = 1.5.dp,
            brush = Brush.linearGradient(
              colors = listOf(StudioPurpleGlow, StudioBlueGlow, StudioGold),
            ),
            shape = RoundedCornerShape(26.dp),
          ),
      ) {
        StudioThumbnailArtwork(
          kind = style.thumbnailKind,
          contentDescription = style.name,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
              ),
            ),
        )
        Box(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(StudioBlack.copy(alpha = 0.78f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
          Text(
            text = "DEMO STYLE PREVIEW",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = style.name,
        style = MaterialTheme.typography.displaySmall,
        color = StudioTextPrimary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = style.description,
        style = MaterialTheme.typography.bodyLarge,
        color = StudioTextSecondary,
      )

      Spacer(modifier = Modifier.height(14.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DetailTagPill(label = "Model: ${style.recommendedModel}", glowColor = StudioGold)
        DetailTagPill(label = "Aspect: ${style.defaultAspectRatio}", glowColor = StudioBlueGlow)
        style.exploreCategories.forEach { cat ->
          DetailTagPill(label = cat.label, glowColor = StudioPurpleGlow)
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, StudioCardBorder, RoundedCornerShape(18.dp)),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "STARTER PROMPT RECIPE",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioGold,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = style.samplePrompt,
            style = MaterialTheme.typography.bodyMedium,
            color = StudioTextPrimary,
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }

    // Bottom CTA Dock
    Surface(
      color = StudioSurface,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, StudioCardBorder, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 14.dp)
          .heightIn(min = 54.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(
            Brush.horizontalGradient(colors = listOf(StudioGoldBright, StudioGold, StudioOrange)),
          )
          .clickable(onClick = onUseThisStyle)
          .padding(vertical = 14.dp)
          .testTag("use_this_style_button"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = StudioBlack,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.studio_use_this_style),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = StudioBlack,
          )
        }
      }
    }
  }
}

@Composable
private fun DetailTagPill(
  label: String,
  glowColor: Color,
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .background(StudioSurfaceElevated)
      .border(1.dp, glowColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
      .padding(horizontal = 10.dp, vertical = 6.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = StudioTextPrimary,
    )
  }
}
