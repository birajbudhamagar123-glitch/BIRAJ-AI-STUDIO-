package com.example.ui.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LibraryTab
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun LibraryTabs(
  selectedTab: LibraryTab,
  totalCount: Int,
  imageCount: Int,
  videoCount: Int,
  favoriteCount: Int,
  onTabSelected: (LibraryTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tabs = listOf(
    Triple(LibraryTab.ALL, stringResource(R.string.tab_all), totalCount),
    Triple(LibraryTab.IMAGES, stringResource(R.string.tab_images), imageCount),
    Triple(LibraryTab.VIDEOS, stringResource(R.string.tab_videos), videoCount),
    Triple(LibraryTab.FAVORITES, stringResource(R.string.tab_favorites), favoriteCount),
  )

  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState())
      .padding(horizontal = 20.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    tabs.forEach { (tab, label, count) ->
      val isSelected = tab == selectedTab
      val tag = when (tab) {
        LibraryTab.ALL -> "tab_all"
        LibraryTab.IMAGES -> "tab_images"
        LibraryTab.VIDEOS -> "tab_videos"
        LibraryTab.FAVORITES -> "tab_favorites"
      }

      Box(
        modifier = Modifier
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(50))
          .then(
            if (isSelected) {
              Modifier.background(
                Brush.linearGradient(colors = listOf(StudioGold, StudioOrange)),
              )
            } else {
              Modifier
                .background(StudioSurfaceElevated)
                .border(1.dp, StudioCardBorder, RoundedCornerShape(50))
            },
          )
          .clickable { onTabSelected(tab) }
          .padding(horizontal = 16.dp, vertical = 10.dp)
          .testTag(tag),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (isSelected) StudioBlack else StudioTextPrimary,
          )
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(
                if (isSelected) StudioBlack.copy(alpha = 0.16f)
                else Color.White.copy(alpha = 0.08f),
              )
              .padding(horizontal = 7.dp, vertical = 2.dp),
          ) {
            Text(
              text = count.toString(),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (isSelected) StudioBlack else StudioTextSecondary,
            )
          }
        }
      }
    }
  }
}
