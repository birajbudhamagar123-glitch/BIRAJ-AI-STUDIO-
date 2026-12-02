package com.example.ui.library.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun DeleteConfirmationDialog(
  title: String,
  message: String,
  confirmLabel: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
    shape = RoundedCornerShape(24.dp),
    icon = {
      Icon(
        imageVector = Icons.Outlined.DeleteOutline,
        contentDescription = null,
        tint = StudioDanger,
      )
    },
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = StudioTextPrimary,
      )
    },
    text = {
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = StudioTextSecondary,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(
          containerColor = StudioDanger,
          contentColor = StudioTextPrimary,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .padding(start = 4.dp)
          .testTag("confirm_delete_button"),
      ) {
        Text(text = confirmLabel, style = MaterialTheme.typography.labelLarge)
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        border = BorderStroke(1.dp, StudioCardBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.testTag("cancel_delete_button"),
      ) {
        Text(
          text = stringResource(R.string.delete_dialog_cancel),
          style = MaterialTheme.typography.labelLarge,
          color = StudioTextSecondary,
        )
      }
    },
  )
}
