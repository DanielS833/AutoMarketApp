package com.example.tiendarecyclerview.domain.models

data class VehicleUpdateDto(
    val precio: Double?,
    val kilometros: Int?,
    val marca: String?,
    val modelo: String?,
    val imagen: String?,
    val status: String?
)