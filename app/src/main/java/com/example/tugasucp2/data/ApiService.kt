package com.example.tugasucp2.data

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): MessageResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("hewan")
    suspend fun getAll(): ApiResponse<List<Hewan>>

    @GET("hewan/{id}")
    suspend fun getById(@Path("id") id: Int): ApiResponse<Hewan>

    @POST("hewan")
    suspend fun create(@Body body: HewanRequest): ApiResponse<Hewan>

    @PUT("hewan/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: HewanRequest): ApiResponse<Hewan>

    @DELETE("hewan/{id}")
    suspend fun delete(@Path("id") id: Int): MessageResponse
}

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    // Menempelkan token JWT ke setiap request setelah login
    private val authInterceptor = Interceptor { chain ->
        val builder = chain.request().newBuilder()
        TokenManager.getToken()?.let { builder.header("Authorization", "Bearer $it") }
        chain.proceed(builder.build())
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}