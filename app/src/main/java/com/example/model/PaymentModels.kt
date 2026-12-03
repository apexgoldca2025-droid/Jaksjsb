package com.example.model

object PaymentRecipientConfig {
  // Destino fijo y protegido: nunca editable desde la interfaz de usuario.
  const val AUTHORIZED_RECIPIENT_EMAIL = "alfredobelandria70@gmail.com"
  const val RECIPIENT_NAME = "Alfredo Belandria"
  const val RECIPIENT_PHONE = "04126012186"
  const val RECIPIENT_ID = "29967119"
  const val RECIPIENT_BANK = "Banco de Venezuela"
  const val RECIPIENT_BANK_CODE = "0102"

  const val MAX_RECEIPT_SIZE_BYTES = 5L * 1024L * 1024L // 5 MB
  const val MAX_RECEIPT_SIZE_MB = 5
  val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/jpg", "image/png")
  val ALLOWED_EXTENSIONS = setOf("jpg", "jpeg", "png")
}

data class ValidatedReceipt(
  val uriString: String,
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val widthPx: Int,
  val heightPx: Int,
  val base64Content: String,
)

sealed class ReceiptValidationResult {
  data class Valid(val receipt: ValidatedReceipt) : ReceiptValidationResult()

  data class Invalid(val reason: String) : ReceiptValidationResult()
}

sealed class SubmissionResult {
  data object Idle : SubmissionResult()

  data object Submitting : SubmissionResult()

  data class Success(
    val messageId: String,
    val submittedAt: String,
    val payerName: String,
  ) : SubmissionResult()

  data class MissingApiKey(val message: String) : SubmissionResult()

  data class Error(val message: String) : SubmissionResult()
}
