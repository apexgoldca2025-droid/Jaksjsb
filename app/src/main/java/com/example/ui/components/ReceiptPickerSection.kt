package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ReceiptValidator
import com.example.model.PaymentRecipientConfig
import com.example.model.ValidatedReceipt
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ReceiptPickerSection(
  selectedReceipt: ValidatedReceipt?,
  receiptError: String?,
  isValidating: Boolean,
  onUriPicked: (Uri) -> Unit,
  onRemoveReceipt: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showFullPreview by remember { mutableStateOf(false) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
      onResult = { uri ->
        if (uri != null) {
          onUriPicked(uri)
        }
      },
    )

  fun launchPicker() {
    photoPickerLauncher.launch(
      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    )
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Comprobante de pago *",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "JPG / PNG • Máx. ${PaymentRecipientConfig.MAX_RECEIPT_SIZE_MB} MB",
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (selectedReceipt == null) {
      val borderColor =
        if (receiptError != null) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.outline

      Box(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .clickable(enabled = !isValidating) { launchPicker() }
            .testTag("select_receipt_button"),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.matchParentSize()) {
          drawRoundRect(
            color = borderColor,
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style =
              Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f),
              ),
          )
        }

        Column(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (isValidating) {
            CircularProgressIndicator(
              modifier = Modifier.size(32.dp),
              color = MaterialTheme.colorScheme.primary,
              strokeWidth = 3.dp,
            )
            Text(
              text = "Validando imagen...",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = CircleShape,
              modifier = Modifier.size(44.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.AddPhotoAlternate,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Text(
              text = "Toca para cargar captura del pago",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            FilledTonalButton(
              onClick = { launchPicker() },
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.height(40.dp).minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Filled.ImageSearch,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Seleccionar imagen", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    } else {
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { showFullPreview = true }
                .testTag("receipt_preview_image"),
          ) {
            AsyncImage(
              model = Uri.parse(selectedReceipt.uriString),
              contentDescription = context.getString(R.string.receipt_preview_desc),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Surface(
              color = MaterialTheme.colorScheme.secondary,
              shape = RoundedCornerShape(50),
              modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = "Validado",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
            Surface(
              color = Color(0xBB0F172A),
              shape = RoundedCornerShape(50),
              modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.ZoomIn,
                  contentDescription = "Ampliar vista previa",
                  tint = Color.White,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "Ampliar",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val formatLabel = if (selectedReceipt.mimeType == "image/png") "PNG" else "JPG"
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = selectedReceipt.fileName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  "$formatLabel • ${ReceiptValidator.formatFileSize(selectedReceipt.sizeBytes)} • ${selectedReceipt.widthPx}×${selectedReceipt.heightPx}",
                style =
                  MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            OutlinedButton(
              onClick = { launchPicker() },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
              shape = MaterialTheme.shapes.small,
              modifier =
                Modifier.height(38.dp)
                  .minimumInteractiveComponentSize()
                  .testTag("replace_receipt_button"),
            ) {
              Text("Cambiar", style = MaterialTheme.typography.labelMedium)
            }
            IconButton(
              onClick = onRemoveReceipt,
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("remove_receipt_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Quitar imagen",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }
    }

    AnimatedVisibility(
      visible = receiptError != null,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      if (receiptError != null) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("receipt_error_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.ErrorOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = receiptError,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
              fontWeight = FontWeight.Medium,
            )
          }
        }
      }
    }
  }

  if (showFullPreview && selectedReceipt != null) {
    Dialog(
      onDismissRequest = { showFullPreview = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      BackHandler { showFullPreview = false }
      Box(
        modifier = Modifier.fillMaxSize().background(Color(0xEE050A14)),
      ) {
        AsyncImage(
          model = Uri.parse(selectedReceipt.uriString),
          contentDescription = context.getString(R.string.receipt_preview_desc),
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize().padding(16.dp),
        )
        IconButton(
          onClick = { showFullPreview = false },
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(20.dp)
              .minimumInteractiveComponentSize()
              .background(Color(0x88000000), CircleShape)
              .testTag("close_preview_dialog_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Cerrar vista previa",
            tint = Color.White,
          )
        }
      }
    }
  }
}
