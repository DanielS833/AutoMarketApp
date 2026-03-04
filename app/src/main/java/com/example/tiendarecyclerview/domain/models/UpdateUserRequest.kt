package com.example.tiendarecyclerview.domain.models

import com.google.gson.annotations.SerializedName

data class UpdateUserRequest(
    @SerializedName("username") val username: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("urlImage") val urlImage: String? = null
)
