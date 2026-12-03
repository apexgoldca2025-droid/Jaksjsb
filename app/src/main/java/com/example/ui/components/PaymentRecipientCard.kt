package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PaymentRecipientConfig
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun PaymentRecipientCard(
  onCopyField: (label: String, value: String) -> Unit,
  onCopyAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column {
      // Compact Hero Strip with Copy All Action
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_payment_header_1796339690254),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(Color(0xDD0B1D3A), Color(0xCC133A6D))
                )
              )
        )
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Filled.VerifiedUser,
              contentDescription = null,
              tint = Color(0xFF5EEAD4),
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "PAGO MÓVIL • ${PaymentRecipientConfig.RECIPIENT_BANK_CODE}",
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          FilledTonalButton(
            onClick = onCopyAll,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            shape = RoundedCornerShape(50),
            colors =
              ButtonDefaults.filledTonalButtonColors(
                containerColor = Color(0x33FFFFFF),
                contentColor = Color.White,
              ),
            modifier =
              Modifier.height(34.dp)
                .minimumInteractiveComponentSize()
                .testTag("copy_all_payment_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Copiar todo",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      // Compact 2x2 Grid of Copyable Payment Tiles
      Column(
        modifier = Modifier.padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CompactPaymentTile(
            label = "Titular",
            value = PaymentRecipientConfig.RECIPIENT_NAME,
            isMonospace = false,
            testTag = "copy_name_button",
            onClick = { onCopyField("Nombre", PaymentRecipientConfig.RECIPIENT_NAME) },
            modifier = Modifier.weight(1f),
          )
          CompactPaymentTile(
            label = "Cédula",
            value = "V-${PaymentRecipientConfig.RECIPIENT_ID}",
            isMonospace = true,
            testTag = "copy_id_button",
            onClick = { onCopyField("Cédula", PaymentRecipientConfig.RECIPIENT_ID) },
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CompactPaymentTile(
            label = "Teléfono",
            value = PaymentRecipientConfig.RECIPIENT_PHONE,
            isMonospace = true,
            testTag = "copy_phone_button",
            onClick = { onCopyField("Teléfono", PaymentRecipientConfig.RECIPIENT_PHONE) },
            modifier = Modifier.weight(1f),
          )
          CompactPaymentTile(
            label = "Banco",
            value = "Venezuela (${PaymentRecipientConfig.RECIPIENT_BANK_CODE})",
            isMonospace = false,
            testTag = "copy_bank_button",
            onClick = { onCopyField("Banco", PaymentRecipientConfig.RECIPIENT_BANK) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun CompactPaymentTile(
  label: String,
  value: String,
  isMonospace: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    shape = MaterialTheme.shapes.small,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      modifier
        .clip(MaterialTheme.shapes.small)
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize()
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
        Text(
          text = value,
          style =
            if (isMonospace) {
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
              )
            } else {
              MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              )
            },
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(4.dp))
      Icon(
        imageVector = Icons.Filled.ContentCopy,
        contentDescription = "Copiar $label",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(15.dp),
      )
    }
  }
}
