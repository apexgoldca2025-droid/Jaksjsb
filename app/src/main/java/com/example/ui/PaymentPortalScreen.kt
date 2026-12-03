package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.PaymentRecipientConfig
import com.example.model.SubmissionResult
import com.example.ui.components.PaymentRecipientCard
import com.example.ui.components.ReceiptFormCard
import com.example.ui.components.SubmissionSuccessCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.launch

@Composable
fun PaymentPortalScreen(
  viewModel: PaymentViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  fun copyToClipboard(label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(
        message = "Copiado: $label",
        duration = SnackbarDuration.Short,
      )
    }
  }

  fun copyAllPagoMovil() {
    val summary =
      buildString {
        appendLine("Pago Móvil - ${PaymentRecipientConfig.RECIPIENT_BANK} (${PaymentRecipientConfig.RECIPIENT_BANK_CODE})")
        appendLine("Teléfono: ${PaymentRecipientConfig.RECIPIENT_PHONE}")
        appendLine("Cédula: ${PaymentRecipientConfig.RECIPIENT_ID}")
        append("Titular: ${PaymentRecipientConfig.RECIPIENT_NAME}")
      }
    copyToClipboard("Datos Pago Móvil", summary)
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      val isWideScreen = maxWidth >= 840.dp
      val isTinyHeight = maxHeight < 510.dp

      if (isWideScreen) {
        Column(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          CompactHeaderBar(modifier = Modifier.widthIn(max = 1100.dp))
          Row(
            modifier = Modifier.widthIn(max = 1100.dp).weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.Top,
          ) {
            PaymentRecipientCard(
              onCopyField = ::copyToClipboard,
              onCopyAll = ::copyAllPagoMovil,
              modifier = Modifier.weight(1f),
            )
            MainSubmissionArea(
              uiState = uiState,
              viewModel = viewModel,
              context = context,
              modifier = Modifier.weight(1.1f).fillMaxSize(),
            )
          }
        }
      } else if (isTinyHeight) {
        // Fallback scroll only on ultra-small split-screen windows
        Column(
          modifier =
            Modifier.fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 14.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CompactHeaderBar()
          PaymentRecipientCard(
            onCopyField = ::copyToClipboard,
            onCopyAll = ::copyAllPagoMovil,
          )
          MainSubmissionArea(
            uiState = uiState,
            viewModel = viewModel,
            context = context,
            modifier = Modifier.height(340.dp),
          )
        }
      } else {
        // Standard phone: 100% fits on a single screen without scrolling
        Box(
          modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
          contentAlignment = Alignment.TopCenter,
        ) {
          Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CompactHeaderBar()
            PaymentRecipientCard(
              onCopyField = ::copyToClipboard,
              onCopyAll = ::copyAllPagoMovil,
            )
            MainSubmissionArea(
              uiState = uiState,
              viewModel = viewModel,
              context = context,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }

  when (val result = uiState.submissionResult) {
    is SubmissionResult.MissingApiKey -> {
      AlertDialog(
        onDismissRequest = { viewModel.dismissSubmissionFeedback() },
        icon = {
          Icon(
            imageVector = Icons.Filled.VpnKey,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        title = { Text("Falta clave de servicio de correo") },
        text = {
          Text(
            "${result.message}\n\nEl correo destino ya está fijado de forma segura en ${PaymentRecipientConfig.AUTHORIZED_RECIPIENT_EMAIL}."
          )
        },
        confirmButton = {
          TextButton(
            onClick = { viewModel.dismissSubmissionFeedback() },
            modifier = Modifier.testTag("dismiss_missing_key_dialog"),
          ) {
            Text("Entendido")
          }
        },
      )
    }

    is SubmissionResult.Error -> {
      AlertDialog(
        onDismissRequest = { viewModel.dismissSubmissionFeedback() },
        icon = {
          Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
          )
        },
        title = { Text("No se pudo enviar el comprobante") },
        text = { Text(result.message) },
        confirmButton = {
          TextButton(
            onClick = { viewModel.dismissSubmissionFeedback() },
            modifier = Modifier.testTag("dismiss_error_dialog"),
          ) {
            Text("Cerrar")
          }
        },
      )
    }

    else -> Unit
  }
}

@Composable
private fun CompactHeaderBar(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Shield,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = "PagoSeguro",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    Surface(
      color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
      shape = RoundedCornerShape(50),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Lock,
          contentDescription = "Destino fijo",
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(12.dp),
        )
        Text(
          text = PaymentRecipientConfig.AUTHORIZED_RECIPIENT_EMAIL,
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.SemiBold,
            ),
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun MainSubmissionArea(
  uiState: PaymentUiState,
  viewModel: PaymentViewModel,
  context: Context,
  modifier: Modifier = Modifier,
) {
  val success = uiState.submissionResult as? SubmissionResult.Success
  if (success != null) {
    SubmissionSuccessCard(
      success = success,
      onStartNew = { viewModel.startNewSubmission() },
      modifier = modifier,
    )
  } else {
    ReceiptFormCard(
      uiState = uiState,
      onPayerNameChange = viewModel::onPayerNameChange,
      onPayerPhoneChange = viewModel::onPayerPhoneChange,
      onReceiptSelected = { uri -> viewModel.onReceiptSelected(context, uri) },
      onRemoveReceipt = viewModel::removeReceipt,
      onSubmit = viewModel::submitPayment,
      modifier = modifier,
    )
  }
}
