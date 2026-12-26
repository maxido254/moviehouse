package com.maxido.moviehouse.data

import com.maxido.moviehouse.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** One MovieBox source; the HTTPS base URL is injected at build time. */
interface MovieBoxApi {
    @GET("health") suspend fun health(): Map<String, Any?>
    @GET("home") suspend fun home(): Map<String, Any?>
    @GET("search") suspend fun search(@Query("q") query: String): Map<String, Any?>
    @GET("detail/{slug}") suspend fun detail(@Path("slug") slug: String): Map<String, Any?>
    @GET("api/stream/{subjectId}") suspend fun stream(@Path("subjectId") subjectId: String, @Query("detail_path") detailPath: String, @Query("se") season: Int = 0, @Query("ep") episode: Int = 0): Map<String, Any?>
    companion object {
        fun create(): MovieBoxApi {
            val base = BuildConfig.MOVIEHOUSE_API_BASE_URL
            require(base.startsWith("https://") && base.endsWith("/")) { "MovieHouse API must use HTTPS and end with /" }
            return Retrofit.Builder().baseUrl(base).addConverterFactory(GsonConverterFactory.create()).build().create(MovieBoxApi::class.java)
        }
    }
}
