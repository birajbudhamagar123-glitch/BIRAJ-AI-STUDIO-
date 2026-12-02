package com.example.ui.studio.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ExploreCategory
import com.example.model.FeaturedStudioCreation
import com.example.model.QuickStyleCategory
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

@Composable
fun QuickStylesSection(
  styles: List<StudioStyle>,
  onQuickStyleClick: (QuickStyleCategory) -> Unit,
  onSeeAllClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.studio_section_quick_styles),
        style = MaterialTheme.typography.titleLarge,
        color = StudioTextPrimary,
      )
      TextButton(
        onClick = onSeeAllClick,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("quick_styles_see_all"),
      ) {
        Text(
          text = stringResource(R.string.studio_see_all),
          style = MaterialTheme.typography.labelLarge,
          color = StudioGoldBright,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    LazyRow(
      contentPadding = PaddingValues(horizontal = 20.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(QuickStyleCategory.entries, key = { it.name }) { category ->
        val matchingStyle = styles.firstOrNull { it.quickCategory == category }
        QuickStyleCard(
          category = category,
          matchingStyle = matchingStyle,
          onClick = { onQuickStyleClick(category) },
        )
      }
    }
  }
}

@Composable
private fun QuickStyleCard(
  category: QuickStyleCategory,
  matchingStyle: StudioStyle?,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = StudioSurface,
    modifier = Modifier
      .width(108.dp)
      .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
          colors = listOf(
            StudioPurpleGlow.copy(alpha = 0.45f),
            StudioCardBorder,
          ),
        ),
        shape = RoundedCornerShape(18.dp),
      )
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("quick_style_${category.name.lowercase()}"),
  ) {
    Column(modifier = Modifier.padding(6.dp)) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(92.dp)
          .clip(RoundedCornerShape(13.dp)),
      ) {
        if (matchingStyle != null) {
          StudioThumbnailArtwork(
            kind = matchingStyle.thumbnailKind,
            contentDescription = category.label,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
              ),
            ),
        )
      }
      Spacer(modifier = Modifier.height(7.dp))
      Text(
        text = category.label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = StudioTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
          .padding(horizontal = 4.dp, vertical = 2.dp),
      )
    }
  }
}

@Composable
fun FeaturedCreationSection(
  featured: FeaturedStudioCreation,
  onCreateNowClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp),
  ) {
    Text(
      text = stringResource(R.string.studio_section_featured),
      style = MaterialTheme.typography.titleLarge,
      color = StudioTextPrimary,
    )

    Spacer(modifier = Modifier.height(12.dp))

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(StudioSurface)
        .border(
          width = 1.5.dp,
          brush = Brush.linearGradient(
            colors = listOf(
              StudioPurpleGlow.copy(alpha = 0.72f),
              StudioBlueGlow.copy(alpha = 0.52f),
              StudioGold.copy(alpha = 0.65f),
            ),
          ),
          shape = RoundedCornerShape(24.dp),
        )
        .clickable(onClick = onCreateNowClick)
        .testTag("featured_creation_card"),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(256.dp),
      ) {
        StudioThumbnailArtwork(
          kind = featured.thumbnailKind,
          contentDescription = featured.title,
          modifier = Modifier.fillMaxSize(),
        )

        // Cinematic dark + purple/blue edge glow scrim
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  StudioPurpleGlow.copy(alpha = 0.16f),
                  Color.Black.copy(alpha = 0.25f),
                  Color.Black.copy(alpha = 0.92f),
                ),
              ),
            ),
        )

        // Top badge
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(14.dp)
            .clip(RoundedCornerShape(50))
            .background(StudioBlack.copy(alpha = 0.78f))
            .border(
              1.dp,
              Brush.horizontalGradient(colors = listOf(StudioPurpleGlow, StudioBlueGlow)),
              RoundedCornerShape(50),
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
          Text(
            text = stringResource(R.string.studio_featured_badge),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioGoldBright,
          )
        }

        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth()
            .padding(16.dp),
        ) {
          Text(
            text = featured.title,
            style = MaterialTheme.typography.headlineMedium,
            color = StudioTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = featured.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = StudioTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(14.dp))

          // Create Now Gradient Button
          Box(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                Brush.horizontalGradient(
                  colors = listOf(StudioGoldBright, StudioGold, StudioOrange),
                ),
              )
              .clickable(onClick = onCreateNowClick)
              .padding(horizontal = 20.dp, vertical = 12.dp)
              .testTag("studio_create_now_button"),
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
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = stringResource(R.string.studio_create_now),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = StudioBlack,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun ExploreCategoriesSection(
  selectedCategory: ExploreCategory?,
  hasActiveFilters: Boolean,
  onSelectCategory: (ExploreCategory) -> Unit,
  onClearFilters: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.studio_section_explore),
        style = MaterialTheme.typography.titleLarge,
        color = StudioTextPrimary,
      )
      if (hasActiveFilters) {
        TextButton(
          onClick = onClearFilters,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("explore_clear_filters"),
        ) {
          Text(
            text = stringResource(R.string.studio_clear_filters),
            style = MaterialTheme.typography.labelMedium,
            color = StudioBlueGlow,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 20.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      ExploreCategory.entries.forEach { category ->
        val isSelected = category == selectedCategory
        Box(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .then(
              if (isSelected) {
                Modifier
                  .background(
                    Brush.horizontalGradient(
                      colors = listOf(StudioGold, StudioOrange),
                    ),
                  )
                  .border(
                    1.dp,
                    StudioGoldBright.copy(alpha = 0.65f),
                    RoundedCornerShape(50),
                  )
              } else {
                Modifier
                  .background(StudioSurfaceElevated)
                  .border(
                    1.dp,
                    Brush.horizontalGradient(
                      colors = listOf(
                        StudioPurpleGlow.copy(alpha = 0.35f),
                        StudioBlueGlow.copy(alpha = 0.28f),
                      ),
                    ),
                    RoundedCornerShape(50),
                  )
              },
            )
            .clickable { onSelectCategory(category) }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("explore_chip_${category.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = category.label,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (isSelected) StudioBlack else StudioTextPrimary,
          )
        }
      }
    }
  }
}

@Composable
fun StyleGalleryCard(
  style: StudioStyle,
  onCardClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val heartScale by animateFloatAsState(
    targetValue = if (style.isFavorite) 1.15f else 1.0f,
    animationSpec = spring(dampingRatio = 0.55f),
    label = "styleHeartScale",
  )

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = StudioSurface,
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
          colors = listOf(
            StudioPurpleGlow.copy(alpha = 0.36f),
            StudioCardBorder,
          ),
        ),
        shape = RoundedCornerShape(20.dp),
      )
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onCardClick)
      .testTag("style_gallery_card_${style.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(0.84f)
          .padding(6.dp)
          .clip(RoundedCornerShape(15.dp)),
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
                colors = listOf(
                  Color.Black.copy(alpha = 0.28f),
                  Color.Transparent,
                  Color.Black.copy(alpha = 0.65f),
                ),
              ),
            ),
        )

        // Category Tag
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(StudioBlack.copy(alpha = 0.72f))
            .border(1.dp, StudioBlueGlow.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(
            text = style.quickCategory.label,
            style = MaterialTheme.typography.labelSmall,
            color = StudioGoldBright,
          )
        }

        // Favorite Button
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .minimumInteractiveComponentSize()
            .padding(2.dp)
            .testTag("style_favorite_${style.id}"),
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(StudioBlack.copy(alpha = 0.65f))
              .border(
                1.dp,
                if (style.isFavorite) StudioOrange.copy(alpha = 0.8f)
                else Color.White.copy(alpha = 0.16f),
                CircleShape,
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (style.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Favorite ${style.name}",
              tint = if (style.isFavorite) StudioOrange else StudioTextPrimary,
              modifier = Modifier
                .size(18.dp)
                .scale(heartScale),
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        Text(
          text = style.name,
          style = MaterialTheme.typography.titleSmall,
          color = StudioTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = style.tagline,
          style = MaterialTheme.typography.labelSmall,
          color = StudioTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
