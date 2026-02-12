package com.ieselgrao.prueba_examen_api.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET

private const val BASE_URL = "https://ghibliapi.vercel.app"

private val json = Json {
    ignoreUnknownKeys = true
}

private val retrofit = Retrofit.Builder()
    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
    .baseUrl(BASE_URL)
    .build()

interface GhibliApiService {
    @GET("/films")
    suspend fun getAnimes(): List<Ghibli>

    @GET("/people")
    suspend fun getPeople(): List<Person>
}

object GhibliApi {
    val retrofitService: GhibliApiService by lazy {
        retrofit.create(GhibliApiService::class.java)
    }
}