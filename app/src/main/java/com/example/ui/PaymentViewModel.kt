package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EmailRepository
import com.example.data.PaymentFormValidator
import com.example.data.ReceiptValidator
import com.example.model.ReceiptValidationResult
import com.example.model.SubmissionResult
import com.example.model.ValidatedReceipt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PaymentUiState(
  val payerName: String = "",
  val payerNameError: String? = null,
  val payerPhone: String = "",
  val selectedReceipt: ValidatedReceipt? = null,
  val receiptError: String? = null,
  val isValidatingReceipt: Boolean = false,
  val isApiKeyConfigured: Boolean = false,
  val submissionResult: SubmissionResult = SubmissionResult.Idle,
)

class PaymentViewModel(
  private val emailRepository: EmailRepository = EmailRepository(),
) : ViewModel() {

  private val _uiState =
    MutableStateFlow(PaymentUiState(isApiKeyConfigured = emailRepository.isApiKeyConfigured()))
  val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

  fun onPayerNameChange(value: String) {
    _uiState.update { it.copy(payerName = value, payerNameError = null) }
  }

  fun onPayerPhoneChange(value: String) {
    val filtered = value.filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }.take(20)
    _uiState.update { it.copy(payerPhone = filtered) }
  }

  fun onReceiptSelected(context: Context, uri: Uri) {
    _uiState.update { it.copy(isValidatingReceipt = true, receiptError = null) }
    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          ReceiptValidator.loadAndValidate(context.applicationContext, uri)
        }
      when (result) {
        is ReceiptValidationResult.Valid -> {
          _uiState.update {
            it.copy(
              selectedReceipt = result.receipt,
              receiptError = null,
              isValidatingReceipt = false,
            )
          }
        }
        is ReceiptValidationResult.Invalid -> {
          _uiState.update {
            it.copy(
              selectedReceipt = null,
              receiptError = result.reason,
              isValidatingReceipt = false,
            )
          }
        }
      }
    }
  }

  fun removeReceipt() {
    _uiState.update { it.copy(selectedReceipt = null, receiptError = null) }
  }

  fun dismissSubmissionFeedback() {
    _uiState.update { it.copy(submissionResult = SubmissionResult.Idle) }
  }

  fun submitPayment() {
    val current = _uiState.value
    if (current.submissionResult is SubmissionResult.Submitting) return

    val nameError = PaymentFormValidator.validatePayerName(current.payerName)
    val receiptError =
      if (current.selectedReceipt == null) {
        current.receiptError ?: "Adjunta la imagen del comprobante (JPG o PNG, máx. 5 MB)."
      } else {
        null
      }

    if (nameError != null || receiptError != null) {
      _uiState.update {
        it.copy(
          payerNameError = nameError,
          receiptError = receiptError,
        )
      }
      return
    }

    val receipt = current.selectedReceipt ?: return
    _uiState.update { it.copy(submissionResult = SubmissionResult.Submitting) }

    viewModelScope.launch {
      val result =
        emailRepository.submitReceipt(
          payerName = current.payerName,
          payerPhone = current.payerPhone,
          receipt = receipt,
        )
      _uiState.update { it.copy(submissionResult = result) }
    }
  }

  fun startNewSubmission() {
    _uiState.update {
      PaymentUiState(isApiKeyConfigured = emailRepository.isApiKeyConfigured())
    }
  }
}
