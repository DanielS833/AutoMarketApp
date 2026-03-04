package com.example.tiendarecyclerview.domain.models

import com.google.gson.annotations.SerializedName

data class Coche(
    @SerializedName("id") val id: String,
    @SerializedName("marca") val marca: String,
    @SerializedName("modelo") val modelo: String,
    @SerializedName("año") val ano: Int,
    @SerializedName("precio") val precio: Double,
    @SerializedName("kilometros") val kilometros: Int,
    @SerializedName("potencia") val potencia: Int,
    @SerializedName("imagen") val image: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("userId") val userId: String
)