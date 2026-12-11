package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class YouTubeOEmbedResponse(
  val title: String = "",
  @Json(name = "author_name") val authorName: String = "",
  @Json(name = "thumbnail_url") val thumbnailUrl: String = "",
)

interface YouTubeOEmbedService {
  @GET("oembed")
  suspend fun fetchOEmbed(
    @Query("url") videoUrl: String,
    @Query("format") format: String = "json",
  ): YouTubeOEmbedResponse

  companion object {
    fun create(): YouTubeOEmbedService {
      val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
      val client =
        OkHttpClient.Builder()
          .connectTimeout(8, TimeUnit.SECONDS)
          .readTimeout(8, TimeUnit.SECONDS)
          .build()
      return Retrofit.Builder()
        .baseUrl("https://www.youtube.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(YouTubeOEmbedService::class.java)
    }
  }
}
