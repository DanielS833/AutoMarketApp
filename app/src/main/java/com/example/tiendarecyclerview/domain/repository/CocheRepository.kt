package com.example.tiendarecyclerview.domain.repository

import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.domain.models.UploadImageResponse
import okhttp3.MultipartBody

interface CocheRepository {

    suspend fun getCoches(userId: String): List<Coche>

    suspend fun getAllCoches(
        q: String? = null,
        brand: String? = null,
        status: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null
    ): List<Coche>

    suspend fun getCocheById(vehicleId: String): Coche

    suspend fun addCoche(userId: String, coche: Coche)

    suspend fun updateCoche(userId: String, coche: Coche)

    suspend fun deleteCoche(userId: String, cocheId: String)

    // Favoritos (backend)
    suspend fun getFavoriteIds(userId: String): List<String>
    suspend fun getFavorites(userId: String): List<Coche>
    suspend fun addFavorite(userId: String, vehicleId: String)
    suspend fun removeFavorite(userId: String, vehicleId: String)

    // Upload imagen vehículo
    suspend fun uploadVehicleImage(userId: String, vehicleId: String, imagePart: MultipartBody.Part): UploadImageResponse
}
