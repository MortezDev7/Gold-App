package com.morteza.goldapp.remote.time

import com.morteza.goldapp.remote.dataModel.DateModel

interface TimeRequest {

    fun onSuccess(data: DateModel)

    fun onNotSuccess(message: String)

    fun onError(error: String)

}