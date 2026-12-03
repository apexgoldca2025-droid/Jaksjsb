package com.example.data

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import com.example.model.PaymentRecipientConfig
import com.example.model.ReceiptValidationResult
import com.example.model.ValidatedReceipt
import java.io.ByteArrayOutputStream
import java.util.Locale

object ReceiptValidator {

  fun validateMetadata(
    fileName: String?,
    mimeType: String?,
    sizeBytes: Long,
  ): String? {
    val normalizedMime = mimeType?.lowercase(Locale.ROOT)?.trim()
    val extension = fileName?.substringAfterLast('.', "")?.lowercase(Locale.ROOT)?.trim()

    val mimeValid = normalizedMime != null && normalizedMime in PaymentRecipientConfig.ALLOWED_MIME_TYPES
    val extValid = extension != null && extension in PaymentRecipientConfig.ALLOWED_EXTENSIONS

    if (!mimeValid && !(normalizedMime == null && extValid)) {
      return "Formato no permitido. Solo se aceptan imágenes JPG o PNG."
    }

    if (sizeBytes <= 0L) {
      return "El archivo seleccionado está vacío o no se pudo leer."
    }

    if (sizeBytes > PaymentRecipientConfig.MAX_RECEIPT_SIZE_BYTES) {
      return "La imagen pesa ${formatFileSize(sizeBytes)} y supera el límite máximo de ${PaymentRecipientConfig.MAX_RECEIPT_SIZE_MB} MB."
    }

    return null
  }

  fun detectImageMimeBySignature(bytes: ByteArray): String? {
    if (bytes.size < 8) return null
    // JPEG magic: FF D8 FF
    val isJpeg =
      (bytes[0].toInt() and 0xFF) == 0xFF &&
        (bytes[1].toInt() and 0xFF) == 0xD8 &&
        (bytes[2].toInt() and 0xFF) == 0xFF
    if (isJpeg) return "image/jpeg"

    // PNG magic: 89 50 4E 47 0D 0A 1A 0A
    val isPng =
      (bytes[0].toInt() and 0xFF) == 0x89 &&
        bytes[1].toInt() == 0x50 &&
        bytes[2].toInt() == 0x4E &&
        bytes[3].toInt() == 0x47 &&
        bytes[4].toInt() == 0x0D &&
        bytes[5].toInt() == 0x0A &&
        bytes[6].toInt() == 0x1A &&
        bytes[7].toInt() == 0x0A
    if (isPng) return "image/png"

    return null
  }

  fun loadAndValidate(context: Context, uri: Uri): ReceiptValidationResult {
    val resolver = context.contentResolver
    val reportedMime = resolver.getType(uri)

    var displayName: String? = null
    var reportedSize = -1L

    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
      if (cursor.moveToFirst()) {
        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (nameIdx >= 0) displayName = cursor.getString(nameIdx)
        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) reportedSize = cursor.getLong(sizeIdx)
      }
    }

    if (reportedSize > PaymentRecipientConfig.MAX_RECEIPT_SIZE_BYTES) {
      return ReceiptValidationResult.Invalid(
        "La imagen pesa ${formatFileSize(reportedSize)} y supera el límite máximo de ${PaymentRecipientConfig.MAX_RECEIPT_SIZE_MB} MB."
      )
    }

    val bytes =
      try {
        resolver.openInputStream(uri)?.use { input ->
          val buffer = ByteArray(8192)
          val out = ByteArrayOutputStream()
          var totalRead = 0L
          while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            totalRead += read
            if (totalRead > PaymentRecipientConfig.MAX_RECEIPT_SIZE_BYTES) {
              return ReceiptValidationResult.Invalid(
                "La imagen supera el límite máximo permitido de ${PaymentRecipientConfig.MAX_RECEIPT_SIZE_MB} MB."
              )
            }
            out.write(buffer, 0, read)
          }
          out.toByteArray()
        }
      } catch (e: Exception) {
        return ReceiptValidationResult.Invalid("No se pudo leer la imagen seleccionada.")
      } ?: return ReceiptValidationResult.Invalid("No se pudo abrir la imagen seleccionada.")

    val actualSize = bytes.size.toLong()
    val signatureMime = detectImageMimeBySignature(bytes)
    if (signatureMime == null) {
      return ReceiptValidationResult.Invalid(
        "El contenido del archivo no corresponde a una imagen JPG o PNG válida."
      )
    }

    val metadataError = validateMetadata(displayName, reportedMime ?: signatureMime, actualSize)
    if (metadataError != null) {
      return ReceiptValidationResult.Invalid(metadataError)
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
      return ReceiptValidationResult.Invalid("La imagen está dañada o no se puede previsualizar.")
    }

    val safeFileName =
      displayName?.takeIf { it.isNotBlank() }
        ?: if (signatureMime == "image/png") "comprobante.png" else "comprobante.jpg"

    val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

    return ReceiptValidationResult.Valid(
      ValidatedReceipt(
        uriString = uri.toString(),
        fileName = safeFileName,
        mimeType = signatureMime,
        sizeBytes = actualSize,
        widthPx = bounds.outWidth,
        heightPx = bounds.outHeight,
        base64Content = base64,
      )
    )
  }

  fun formatFileSize(bytes: Long): String {
    return if (bytes >= 1024L * 1024L) {
      String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
    } else {
      val kb = (bytes / 1024.0).coerceAtLeast(1.0)
      String.format(Locale.US, "%.0f KB", kb)
    }
  }
}
