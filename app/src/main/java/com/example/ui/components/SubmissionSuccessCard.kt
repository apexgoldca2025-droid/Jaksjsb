package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.PaymentRecipientConfig
import com.example.model.SubmissionResult
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun SubmissionSuccessCard(
  success: SubmissionResult.Success,
  onStartNew: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onStartNew() }

  Card(
    modifier = modifier.fillMaxWidth().testTag("submission_success_card"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = CircleShape,
          modifier = Modifier.size(56.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = "Enviado correctamente",
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(32.dp),
            )
          }
        }

        Text(
          text = "¡Comprobante enviado!",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
        Text(
          text =
            "Tu captura fue enviada al correo autorizado de ${PaymentRecipientConfig.RECIPIENT_NAME}.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SuccessDetailRow("Destinatario", PaymentRecipientConfig.AUTHORIZED_RECIPIENT_EMAIL)
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          SuccessDetailRow("Pagador", success.payerName)
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          SuccessDetailRow("Fecha y hora", success.submittedAt)
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          SuccessDetailRow("ID de envío", success.messageId)
        }
      }

      Button(
        onClick = onStartNew,
        shape = MaterialTheme.shapes.small,
        modifier =
          Modifier.fillMaxWidth()
            .height(50.dp)
            .minimumInteractiveComponentSize()
            .testTag("new_submission_button"),
      ) {
        Text("Enviar otro comprobante", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
private fun SuccessDetailRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style =
        MaterialTheme.typography.bodySmall.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
        ),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
