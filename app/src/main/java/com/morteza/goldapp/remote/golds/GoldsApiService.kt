package com.morteza.goldapp.remote.golds

import com.morteza.goldapp.remote.dataModel.GoldModel
import retrofit2.Call
import retrofit2.http.GET

interface GoldsApiService {

    @GET("currencies")
    fun getGolds(): Call<GoldModel>

}