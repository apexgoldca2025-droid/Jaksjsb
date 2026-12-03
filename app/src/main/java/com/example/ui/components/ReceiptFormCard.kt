package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.SubmissionResult
import com.example.ui.PaymentUiState

@Composable
fun ReceiptFormCard(
  uiState: PaymentUiState,
  onPayerNameChange: (String) -> Unit,
  onPayerPhoneChange: (String) -> Unit,
  onReceiptSelected: (Uri) -> Unit,
  onRemoveReceipt: () -> Unit,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isSubmitting = uiState.submissionResult is SubmissionResult.Submitting

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = uiState.payerName,
          onValueChange = onPayerNameChange,
          label = { Text("Tu nombre *") },
          placeholder = { Text("Ej. María González") },
          leadingIcon = {
            Icon(
              Icons.Filled.PersonOutline,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          isError = uiState.payerNameError != null,
          supportingText = uiState.payerNameError?.let { { Text(it) } },
          singleLine = true,
          enabled = !isSubmitting,
          keyboardOptions =
            KeyboardOptions(
              capitalization = KeyboardCapitalization.Words,
              imeAction = ImeAction.Next,
            ),
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.weight(1.15f).testTag("payer_name_input"),
        )

        OutlinedTextField(
          value = uiState.payerPhone,
          onValueChange = onPayerPhoneChange,
          label = { Text("Teléfono") },
          placeholder = { Text("0412...") },
          leadingIcon = {
            Icon(
              Icons.Filled.Phone,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          singleLine = true,
          enabled = !isSubmitting,
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.weight(0.85f).testTag("payer_phone_input"),
        )
      }

      ReceiptPickerSection(
        selectedReceipt = uiState.selectedReceipt,
        receiptError = uiState.receiptError,
        isValidating = uiState.isValidatingReceipt,
        onUriPicked = onReceiptSelected,
        onRemoveReceipt = onRemoveReceipt,
        modifier = Modifier.weight(1f),
      )

      Button(
        onClick = onSubmit,
        enabled = !isSubmitting && !uiState.isValidatingReceipt,
        shape = MaterialTheme.shapes.small,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .height(50.dp)
            .minimumInteractiveComponentSize()
            .testTag("submit_receipt_button"),
      ) {
        if (isSubmitting) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            strokeWidth = 2.5.dp,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Enviando comprobante...",
            style = MaterialTheme.typography.labelLarge,
          )
        } else {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Enviar Comprobante",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}
