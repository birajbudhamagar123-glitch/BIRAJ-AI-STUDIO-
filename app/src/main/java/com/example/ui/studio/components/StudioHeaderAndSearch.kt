package com.example.ui.studio.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBlueGlow
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun StudioHeaderAndSearch(
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(
            Brush.linearGradient(colors = listOf(StudioGoldBright, StudioOrange)),
          ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = stringResource(R.string.studio_brand_name),
          tint = StudioBlack,
          modifier = Modifier.size(18.dp),
        )
      }
      Text(
        text = stringResource(R.string.studio_brand_name),
        style = MaterialTheme.typography.labelMedium.copy(
          letterSpacing = 1.6.sp,
          fontWeight = FontWeight.Bold,
        ),
        color = StudioGold,
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = stringResource(R.string.studio_title),
      style = MaterialTheme.typography.displaySmall,
      color = StudioTextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = stringResource(R.string.studio_subtitle),
      style = MaterialTheme.typography.bodyLarge,
      color = StudioTextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Glowing Search Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(StudioSurfaceElevated)
        .border(
          width = 1.dp,
          brush = Brush.horizontalGradient(
            colors = listOf(
              StudioPurpleGlow.copy(alpha = if (searchQuery.isNotEmpty()) 0.7f else 0.35f),
              StudioBlueGlow.copy(alpha = if (searchQuery.isNotEmpty()) 0.65f else 0.25f),
              StudioGold.copy(alpha = 0.28f),
            ),
          ),
          shape = RoundedCornerShape(16.dp),
        )
        .padding(start = 14.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.Search,
        contentDescription = null,
        tint = StudioGoldBright,
        modifier = Modifier.size(20.dp),
      )

      Box(modifier = Modifier.weight(1f)) {
        if (searchQuery.isEmpty()) {
          Text(
            text = stringResource(R.string.studio_search_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = StudioTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = searchQuery,
          onValueChange = onSearchQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = StudioTextPrimary),
          cursorBrush = SolidColor(StudioGold),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("studio_search_input"),
        )
      }

      if (searchQuery.isNotEmpty()) {
        IconButton(
          onClick = { onSearchQueryChange("") },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .testTag("studio_search_clear"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = "Clear search",
            tint = StudioTextSecondary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
