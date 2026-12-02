package com.example.ui.tools.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.model.CreativeToolType
import com.example.model.ToolCategory
import com.example.ui.tools.previews.RenderPreviewPart1
import com.example.ui.tools.previews.RenderPreviewPart2
import com.example.ui.tools.previews.RenderPreviewPart3
import com.example.ui.tools.previews.RenderPreviewPart4
import com.example.ui.tools.previews.RenderPreviewPart5

@Composable
fun ToolThumbnailArtwork(
  toolType: CreativeToolType,
  toolNumber: Int = 1,
  category: ToolCategory = ToolCategory.IMAGE_DESIGN,
  modifier: Modifier = Modifier,
) {
  if (RenderPreviewPart1(toolType, modifier)) return
  if (RenderPreviewPart2(toolType, modifier)) return
  if (RenderPreviewPart3(toolType, modifier)) return
  if (RenderPreviewPart4(toolType, modifier)) return
  RenderPreviewPart5(toolType, modifier)
}
