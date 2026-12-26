package com.maxido.moviehouse.data

import com.google.gson.JsonObject
import com.maxido.moviehouse.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface MovieBoxApi {
 @GET("health") suspend fun health(): JsonObject
 @GET("home") suspend fun home(): JsonObject
 @GET("search") suspend fun search(@Query("q") q:String,@Query("page") page:Int=1):JsonObject
 @GET("detail/{slug}") suspend fun detail(@Path("slug") slug:String):JsonObject
 @GET("api/stream/{id}") suspend fun stream(@Path("id") id:String,@Query("detail_path") path:String,@Query("se") season:Int=1,@Query("ep") episode:Int=1):JsonObject
 companion object {
  fun create(url:String=BuildConfig.MOVIEHOUSE_API_BASE_URL):MovieBoxApi {
   require(url.startsWith("https://") && url.endsWith("/")) { "Enter an HTTPS API URL ending in /" }
   val client=OkHttpClient.Builder().connectTimeout(15,TimeUnit.SECONDS).readTimeout(60,TimeUnit.SECONDS).retryOnConnectionFailure(true).build()
   return Retrofit.Builder().baseUrl(url).client(client).addConverterFactory(GsonConverterFactory.create()).build().create(MovieBoxApi::class.java)
  }
 }
}
