package com.example.tiendarecyclerview.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "vehicle_cache",
    primaryKeys = ["id", "cacheType", "ownerUserId"]
)
data class VehicleCacheEntity(
    val id: String,
    val cacheType: String,          // "market" o "user"
    val ownerUserId: String,        // userId si cacheType=user, "*" si market

    val marca: String,
    val modelo: String,
    val ano: Int,
    val precio: Double,
    val kilometros: Int,
    val potencia: Int,
    val imagen: String?,
    val status: String?,
    val userId: String
)
