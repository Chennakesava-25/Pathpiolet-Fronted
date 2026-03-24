package com.simats.pathpiolet.data

import com.google.gson.annotations.SerializedName

data class AiCollegeRecommendation(
    @SerializedName("Name") val name: String,
    @SerializedName("State") val state: String,
    @SerializedName("Approx Fees") val approxFees: String,
    @SerializedName("Average Salary") val averageSalary: String,
    @SerializedName("Website") val website: String?,
    @SerializedName("match_percentage") val matchPercentage: Double
)
