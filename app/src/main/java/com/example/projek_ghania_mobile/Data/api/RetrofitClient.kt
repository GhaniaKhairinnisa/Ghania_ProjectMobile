package com.example.projek_ghania_mobile.Data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    const val BASE_URL =
        "https://ktwqmutsudtrmsehavfe.supabase.co/rest/v1/"

    const val API_KEY = "sb_publishable_QMlPq4xDLfFJqIBDCsE3DA_5KQEMZ9I"

    val service: PopKrafApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PopKrafApiService::class.java)
    }
}