package com.example

import com.example.data.EmailRepository
import com.example.data.PaymentFormValidator
import com.example.data.ReceiptValidator
import com.example.data.ResendEmailApi
import com.example.data.ResendEmailRequest
import com.example.data.ResendEmailResponse
import com.example.model.PaymentRecipientConfig
import com.example.model.SubmissionResult
import com.example.model.ValidatedReceipt
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class PaymentValidationTest {

  @Test
  fun validateMetadata_acceptsValidJpgAndPngUnderLimit() {
    assertNull(ReceiptValidator.validateMetadata("pago.jpg", "image/jpeg", 1024L * 500L))
    assertNull(ReceiptValidator.validateMetadata("comprobante.png", "image/png", 2L * 1024L * 1024L))
  }

  @Test
  fun validateMetadata_rejectsInvalidTypeAndOversizedFile() {
    val badType = ReceiptValidator.validateMetadata("doc.pdf", "application/pdf", 1024L)
    assertNotNull(badType)

    val oversized =
      ReceiptValidator.validateMetadata(
        "grande.png",
        "image/png",
        PaymentRecipientConfig.MAX_RECEIPT_SIZE_BYTES + 1,
      )
    assertNotNull(oversized)
  }

  @Test
  fun detectImageMimeBySignature_validatesMagicBytes() {
    val jpegHeader = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 0, 0, 0, 0)
    val pngHeader = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
    val pdfHeader = "%PDF-1.7".toByteArray()

    assertEquals("image/jpeg", ReceiptValidator.detectImageMimeBySignature(jpegHeader))
    assertEquals("image/png", ReceiptValidator.detectImageMimeBySignature(pngHeader))
    assertNull(ReceiptValidator.detectImageMimeBySignature(pdfHeader))
  }

  @Test
  fun formValidators_enforcePayerName() {
    assertNotNull(PaymentFormValidator.validatePayerName(""))
    assertNotNull(PaymentFormValidator.validatePayerName("Al"))
    assertNull(PaymentFormValidator.validatePayerName("Carlos Pérez"))
  }

  @Test
  fun emailRepository_returnsMissingKeyWhenPlaceholder() = runTest {
    val repo = EmailRepository(apiKeyProvider = { "MY_RESEND_API_KEY" })
    val result =
      repo.submitReceipt(
        payerName = "Ana",
        payerPhone = "04121234567",
        receipt =
          ValidatedReceipt(
            uriString = "content://test/1",
            fileName = "cap.jpg",
            mimeType = "image/jpeg",
            sizeBytes = 1000L,
            widthPx = 100,
            heightPx = 100,
            base64Content = "AAAA",
          ),
      )
    assertTrue(result is SubmissionResult.MissingApiKey)
  }

  @Test
  fun emailRepository_alwaysTargetsAuthorizedRecipientEmail() = runTest {
    var capturedRequest: ResendEmailRequest? = null
    val fakeApi =
      object : ResendEmailApi {
        override suspend fun sendEmail(
          authorization: String,
          request: ResendEmailRequest,
        ): Response<ResendEmailResponse> {
          capturedRequest = request
          return Response.success(ResendEmailResponse(id = "msg_123"))
        }
      }

    val repo = EmailRepository(apiKeyProvider = { "re_test_valid_key" }, api = fakeApi)
    val result =
      repo.submitReceipt(
        payerName = "Luis Rojas",
        payerPhone = "04141112233",
        receipt =
          ValidatedReceipt(
            uriString = "content://test/2",
            fileName = "capture.png",
            mimeType = "image/png",
            sizeBytes = 2048L,
            widthPx = 400,
            heightPx = 800,
            base64Content = "BBBB",
          ),
      )

    assertTrue(result is SubmissionResult.Success)
    assertEquals(listOf("alfredobelandria70@gmail.com"), capturedRequest?.to)
    assertEquals(1, capturedRequest?.attachments?.size)
  }
}
