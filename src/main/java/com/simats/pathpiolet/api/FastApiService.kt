package com.simats.pathpiolet.api

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import com.simats.pathpiolet.data.AiCollegeRecommendation

interface FastApiService {
    @POST("recommend")
    fun recommend(@Body request: KnnRequest): Call<List<AiCollegeRecommendation>>
}
