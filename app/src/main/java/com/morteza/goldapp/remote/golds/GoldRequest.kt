package com.morteza.goldapp.remote.golds

import com.morteza.goldapp.remote.dataModel.GoldModel

interface GoldRequest {

    fun onSuccess(data: GoldModel)

    fun onNotSuccess(message: String)

    fun onError(error: String)

}