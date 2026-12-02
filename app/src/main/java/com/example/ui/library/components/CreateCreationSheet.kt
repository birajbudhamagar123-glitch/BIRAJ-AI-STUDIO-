package com.example.ui.library.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldBright
import com.example.ui.theme.StudioOrange
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCreationSheet(
  hasDemoItems: Boolean,
  onDismiss: () -> Unit,
  onSaveImportedArtwork: (title: String, prompt: String, style: String, uri: Uri) -> Unit,
  onRestoreDemoSamples: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var pickedUri by remember { mutableStateOf<Uri?>(null) }
  var title by remember { mutableStateOf("") }
  var prompt by remember { mutableStateOf("") }
  var styleModel by remember { mutableStateOf("Biraj Studio Pro") }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      pickedUri = uri
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = StudioSurface,
    contentColor = StudioTextPrimary,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = stringResource(R.string.create_sheet_title),
        style = MaterialTheme.typography.headlineMedium,
        color = StudioTextPrimary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.create_sheet_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = StudioTextSecondary,
      )

      Spacer(modifier = Modifier.height(18.dp))

      // Zero-permission Android Photo Picker Tile
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, StudioGold.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
          .clip(RoundedCornerShape(18.dp))
          .clickable {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
          }
          .testTag("pick_local_artwork_button"),
      ) {
        if (pickedUri == null) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                  Brush.linearGradient(colors = listOf(StudioGold, StudioOrange)),
                ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.AddPhotoAlternate,
                contentDescription = null,
                tint = StudioBlack,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.create_import_photo),
                style = MaterialTheme.typography.titleMedium,
                color = StudioTextPrimary,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.create_import_photo_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = StudioTextSecondary,
              )
            }
          }
        } else {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AsyncImage(
              model = pickedUri,
              contentDescription = "Selected artwork",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Artwork Selected",
                style = MaterialTheme.typography.titleSmall,
                color = StudioGoldBright,
              )
              Text(
                text = "Tap to choose a different image",
                style = MaterialTheme.typography.bodyMedium,
                color = StudioTextSecondary,
              )
            }
          }
        }
      }

      if (pickedUri != null) {
        Spacer(modifier = Modifier.height(14.dp))
        val textFieldColors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = StudioGold,
          unfocusedBorderColor = StudioCardBorder,
          focusedLabelColor = StudioGoldBright,
          unfocusedLabelColor = StudioTextSecondary,
          cursorColor = StudioGold,
          focusedTextColor = StudioTextPrimary,
          unfocusedTextColor = StudioTextPrimary,
        )

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(stringResource(R.string.create_field_title)) },
          singleLine = true,
          colors = textFieldColors,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("import_title_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = prompt,
          onValueChange = { prompt = it },
          label = { Text(stringResource(R.string.create_field_prompt)) },
          maxLines = 3,
          colors = textFieldColors,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("import_prompt_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = styleModel,
          onValueChange = { styleModel = it },
          label = { Text(stringResource(R.string.create_field_style)) },
          singleLine = true,
          colors = textFieldColors,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
              Brush.horizontalGradient(colors = listOf(StudioGoldBright, StudioGold, StudioOrange)),
            )
            .clickable {
              pickedUri?.let { uri ->
                onSaveImportedArtwork(title, prompt, styleModel, uri)
              }
            }
            .padding(vertical = 14.dp)
            .testTag("save_imported_metadata_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.create_save_metadata),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = StudioBlack,
          )
        }
      }

      if (!hasDemoItems) {
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(
          onClick = onRestoreDemoSamples,
          modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .minimumInteractiveComponentSize()
            .testTag("sheet_restore_demo_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.AutoFixHigh,
            contentDescription = null,
            tint = StudioGold,
            modifier = Modifier
              .size(18.dp)
              .padding(end = 4.dp),
          )
          Text(
            text = stringResource(R.string.action_restore_demo),
            style = MaterialTheme.typography.labelLarge,
            color = StudioGold,
          )
        }
      }
    }
  }
}
