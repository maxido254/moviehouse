package com.maxido.moviehouse.data

import com.google.gson.JsonObject
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * Direct, unsigned MovieBox client. It intentionally does not impersonate another
 * app/device or generate private API signatures. If MovieBox requires those,
 * the request fails visibly rather than attempting to bypass that requirement.
 */
interface MovieBoxApi {
    @GET("wefeed-mobile-bff/subject-api/trending/v2")
    suspend fun trending(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): JsonObject

    @POST("wefeed-mobile-bff/subject-api/search")
    suspend fun search(@Body body: Map<String, @JvmSuppressWildcards Any>): JsonObject

    @GET("wefeed-mobile-bff/subject-api/get")
    suspend fun detail(
        @Query("subjectId") subjectId: String,
        @Query("host") host: String = "apig.inmoviebox.com"
    ): JsonObject

    @GET("wefeed-mobile-bff/subject-api/play-info")
    suspend fun playInfo(
        @Query("subjectId") subjectId: String,
        @Query("se") season: Int = 1,
        @Query("ep") episode: Int = 1,
        @Query("quality") quality: String = "720p"
    ): JsonObject

    companion object {
        private const val BASE_URL = "https://apig.inmoviebox.com/"

        fun create(): MovieBoxApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .callTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(MovieBoxApi::class.java)
        }
    }
}
