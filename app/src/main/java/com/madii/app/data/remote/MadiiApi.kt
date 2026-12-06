package com.madii.app.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Firebase covers auth and data. Retrofit handles what Firebase can't: link previews,
 * server-side media processing / moderation, and push-token registration.
 */
interface MadiiApi {
    @GET("v1/link-preview")
    suspend fun linkPreview(@Query("url") url: String): LinkPreviewDto
}

@Serializable
data class LinkPreviewDto(
    val url: String,
    val title: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
)
