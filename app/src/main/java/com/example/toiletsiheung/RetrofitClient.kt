package com.example.toiletsiheung

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    val ggToiletApi: GgToiletApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://openapi.gg.go.kr/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GgToiletApiService::class.java)
    }
}