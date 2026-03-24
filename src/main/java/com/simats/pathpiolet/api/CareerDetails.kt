package com.simats.pathpiolet.api

import com.google.gson.annotations.SerializedName

data class CareerDetails(
    @SerializedName("id") val id: Int,
    @SerializedName("page_name") val pageName: String,
    @SerializedName("title") val title: String,
    @SerializedName("overview") val overview: String?,
    @SerializedName("technical_skills") val technicalSkills: String?,
    @SerializedName("soft_skills") val softSkills: String?,
    @SerializedName("roadmap") val roadmap: String?,
    @SerializedName("projects") val projects: String?,
    @SerializedName("salary") val salary: String?,
    @SerializedName("growth") val growth: String?,
    @SerializedName("recruiters") val recruiters: String?
)
