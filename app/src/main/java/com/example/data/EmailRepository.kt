package com.example.data

import com.example.BuildConfig
import com.example.model.PaymentRecipientConfig
import com.example.model.SubmissionResult
import com.example.model.ValidatedReceipt
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object PaymentFormValidator {
  fun validatePayerName(name: String): String? {
    val trimmed = name.trim()
    return when {
      trimmed.isEmpty() -> "Ingresa tu nombre."
      trimmed.length < 3 -> "Mínimo 3 caracteres."
      else -> null
    }
  }
}

class EmailRepository(
  private val apiKeyProvider: () -> String = { BuildConfig.RESEND_API_KEY },
  private val api: ResendEmailApi = createDefaultApi(),
) {

  fun isApiKeyConfigured(): Boolean {
    val key = apiKeyProvider().trim()
    return key.isNotEmpty() && key != "MY_RESEND_API_KEY"
  }

  suspend fun submitReceipt(
    payerName: String,
    payerPhone: String,
    receipt: ValidatedReceipt,
  ): SubmissionResult =
    withContext(Dispatchers.IO) {
      val apiKey = apiKeyProvider().trim()
      if (apiKey.isEmpty() || apiKey == "MY_RESEND_API_KEY") {
        return@withContext SubmissionResult.MissingApiKey(
          "Falta configurar RESEND_API_KEY en el panel Secrets de AI Studio para enviar correos reales."
        )
      }

      val formattedTimestamp =
        SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("es", "VE")).format(Date())

      val safeName = escapeHtml(payerName.trim())
      val safePhone = escapeHtml(payerPhone.trim().ifEmpty { "No indicado" })

      val htmlBody =
        """
        <div style="font-family: Arial, sans-serif; color: #0F172A; max-width: 600px; margin: 0 auto;">
          <div style="background: #133A6D; color: #FFFFFF; padding: 20px; border-radius: 12px 12px 0 0;">
            <h2 style="margin: 0;">Nuevo Comprobante de Pago</h2>
            <p style="margin: 6px 0 0 0; opacity: 0.9;">Destino autorizado: ${PaymentRecipientConfig.AUTHORIZED_RECIPIENT_EMAIL}</p>
          </div>
          <div style="border: 1px solid #E2E8F0; border-top: none; padding: 20px; border-radius: 0 0 12px 12px;">
            <table style="width: 100%; border-collapse: collapse;">
              <tr><td style="padding: 8px 0; color: #475569;"><strong>Pagador:</strong></td><td style="padding: 8px 0;">$safeName</td></tr>
              <tr><td style="padding: 8px 0; color: #475569;"><strong>Teléfono:</strong></td><td style="padding: 8px 0;">$safePhone</td></tr>
              <tr><td style="padding: 8px 0; color: #475569;"><strong>Fecha de envío:</strong></td><td style="padding: 8px 0;">$formattedTimestamp</td></tr>
              <tr><td style="padding: 8px 0; color: #475569;"><strong>Archivo adjunto:</strong></td><td style="padding: 8px 0;">${escapeHtml(receipt.fileName)} (${ReceiptValidator.formatFileSize(receipt.sizeBytes)})</td></tr>
            </table>
            <div style="margin-top: 16px; padding: 12px; background: #FEF3C7; border-left: 4px solid #D97706; border-radius: 6px; font-size: 13px;">
              <strong>Respaldo de verificación:</strong> Valida siempre este comprobante contra tu movimiento bancario real en <strong>${PaymentRecipientConfig.RECIPIENT_BANK}</strong> antes de liberar el producto o servicio.
            </div>
          </div>
        </div>
        """
          .trimIndent()

      val request =
        ResendEmailRequest(
          from = "PagoSeguro <onboarding@resend.dev>",
          // El correo destino está fijado de forma inmutable en la capa de datos.
          to = listOf(PaymentRecipientConfig.AUTHORIZED_RECIPIENT_EMAIL),
          subject = "Comprobante de Pago • $safeName",
          html = htmlBody,
          attachments =
            listOf(
              ResendAttachment(
                filename = receipt.fileName,
                content = receipt.base64Content,
                contentType = receipt.mimeType,
              )
            ),
        )

      try {
        val response = api.sendEmail(authorization = "Bearer $apiKey", request = request)
        if (response.isSuccessful) {
          val id = response.body()?.id ?: "enviado"
          SubmissionResult.Success(
            messageId = id,
            submittedAt = formattedTimestamp,
            payerName = payerName.trim(),
          )
        } else {
          val errorText = response.errorBody()?.string().orEmpty()
          val parsedMessage = parseResendError(errorText) ?: "Error HTTP ${response.code()} al enviar el correo."
          SubmissionResult.Error(parsedMessage)
        }
      } catch (e: IOException) {
        SubmissionResult.Error("Error de conexión. Verifica tu acceso a internet e intenta de nuevo.")
      } catch (e: Exception) {
        SubmissionResult.Error(e.message ?: "Ocurrió un error inesperado al enviar el comprobante.")
      }
    }

  private fun parseResendError(rawBody: String): String? {
    if (rawBody.isBlank()) return null
    return try {
      val adapter = Moshi.Builder().add(KotlinJsonAdapterFactory()).build().adapter(ResendErrorResponse::class.java)
      adapter.fromJson(rawBody)?.message
    } catch (_: Exception) {
      null
    }
  }

  private fun escapeHtml(input: String): String =
    input
      .replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
      .replace("'", "&#39;")

  companion object {
    private fun createDefaultApi(): ResendEmailApi {
      val client =
        OkHttpClient.Builder()
          .connectTimeout(25, TimeUnit.SECONDS)
          .readTimeout(30, TimeUnit.SECONDS)
          .writeTimeout(45, TimeUnit.SECONDS)
          .build()

      val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

      return Retrofit.Builder()
        .baseUrl("https://api.resend.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(ResendEmailApi::class.java)
    }
  }
}
