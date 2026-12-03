package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class ResendAttachment(
  val filename: String,
  val content: String,
  @Json(name = "content_type") val contentType: String,
)

@JsonClass(generateAdapter = true)
data class ResendEmailRequest(
  val from: String,
  val to: List<String>,
  @Json(name = "reply_to") val replyTo: String? = null,
  val subject: String,
  val html: String,
  val attachments: List<ResendAttachment>,
)

@JsonClass(generateAdapter = true)
data class ResendEmailResponse(
  val id: String,
)

@JsonClass(generateAdapter = true)
data class ResendErrorResponse(
  val statusCode: Int? = null,
  val name: String? = null,
  val message: String? = null,
)

interface ResendEmailApi {
  @POST("emails")
  suspend fun sendEmail(
    @Header("Authorization") authorization: String,
    @Body request: ResendEmailRequest,
  ): Response<ResendEmailResponse>
}
