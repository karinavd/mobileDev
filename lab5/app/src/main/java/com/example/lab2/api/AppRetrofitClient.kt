package com.example.lab2.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AppRetrofitClient {
    private const val BASE_URL = "https://swapi.info/api/"

    val instance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
