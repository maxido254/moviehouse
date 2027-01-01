package com.maxido.moviehouse.data

import com.google.gson.JsonObject
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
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

    @Headers("Accept: application/json")
    @GET("wefeed-mobile-bff/subject-api/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): JsonObject

    @GET("wefeed-mobile-bff/subject-api/get")
    suspend fun detail(
        @Query("subjectId") subjectId: String,
        @Query("host") host: String = "api6.aoneroom.com"
    ): JsonObject

    @GET("wefeed-mobile-bff/subject-api/play-info")
    suspend fun playInfo(
        @Query("subjectId") subjectId: String,
        @Query("se") season: Int = 1,
        @Query("ep") episode: Int = 1,
        @Query("quality") quality: String = "1080p",
        @Query("resourceId") resourceId: String? = null
    ): JsonObject

    companion object {
        private const val BASE_URL = "https://api6.aoneroom.com/"

        fun create(): MovieBoxApi {
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("Accept", "application/json")
                        .header("User-Agent", "MovieHouse/1.2 (Android)")
                        .build()
                    chain.proceed(request)
                }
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
