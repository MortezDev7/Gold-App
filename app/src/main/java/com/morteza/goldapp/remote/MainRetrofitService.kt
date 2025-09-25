package com.morteza.goldapp.remote

import com.morteza.goldapp.remote.golds.GoldsApiService
import com.morteza.goldapp.remote.time.TimeApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MainRetrofitService {

    private const val url = "https://tools.daneshjooyar.com/api/v1/"

    private val retrofit = Retrofit.Builder()
        .baseUrl(url)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: TimeApiService = retrofit.create(TimeApiService::class.java)

    val goldApiService: GoldsApiService = retrofit.create(GoldsApiService::class.java)

}