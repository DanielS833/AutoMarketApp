package com.example.tiendarecyclerview.data.repository

import android.util.Log
import com.example.tiendarecyclerview.data.local.VehicleCacheMapper
import com.example.tiendarecyclerview.data.local.dao.VehicleCacheDao
import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.domain.models.UploadImageResponse
import com.example.tiendarecyclerview.domain.models.VehicleUpdateDto
import com.example.tiendarecyclerview.domain.repository.CocheRepository
import okhttp3.MultipartBody
import retrofit2.HttpException
import javax.inject.Inject

class CocheRepositoryImpl @Inject constructor(
    private val api: CochesApi,
    private val cacheDao: VehicleCacheDao
) : CocheRepository {

    override suspend fun getCoches(userId: String): List<Coche> {
        return try {
            val remote = api.getCochesByUser(userId)
            cacheDao.clearUserVehicles(userId)
            cacheDao.upsertAll(remote.map { VehicleCacheMapper.fromCoche(it, "user", userId) })
            remote
        } catch (e: Exception) {
            Log.e("CocheRepository", "Fallo red (user vehicles), uso cache", e)
            cacheDao.getUserVehicles(userId).map { VehicleCacheMapper.toCoche(it) }
        }
    }

    override suspend fun getAllCoches(
        q: String?,
        brand: String?,
        status: String?,
        minPrice: Double?,
        maxPrice: Double?
    ): List<Coche> {
        return try {
            val remote = api.getAllVehicles(q, brand, status, minPrice, maxPrice)
            cacheDao.clearMarket()
            cacheDao.upsertAll(remote.map { VehicleCacheMapper.fromCoche(it, "market", "*") })
            remote
        } catch (e: Exception) {
            Log.e("CocheRepository", "Fallo red (market), uso cache", e)
            cacheDao.getMarket().map { VehicleCacheMapper.toCoche(it) }
        }
    }

    override suspend fun getCocheById(vehicleId: String): Coche {
        // Intenta backend. Si falla, busca en cache market primero y luego user.
        return try {
            api.getVehicleById(vehicleId)
        } catch (e: Exception) {
            val market = cacheDao.getMarket().firstOrNull { it.id == vehicleId }
            if (market != null) return VehicleCacheMapper.toCoche(market)
            throw e
        }
    }

    override suspend fun addCoche(userId: String, coche: Coche) {
        val response = api.addCoche(userId, coche)
        if (!response.isSuccessful) throw HttpException(response)
    }

    override suspend fun deleteCoche(userId: String, cocheId: String) {
        val response = api.deleteCoche(userId, cocheId)
        if (!response.isSuccessful) throw HttpException(response)
    }

    override suspend fun updateCoche(userId: String, coche: Coche) {
        val dto = VehicleUpdateDto(
            precio = coche.precio,
            kilometros = coche.kilometros,
            marca = coche.marca,
            modelo = coche.modelo,
            imagen = coche.image,
            status = coche.status
        )

        val response = api.updateCoche(userId, coche.id, dto)
        if (!response.isSuccessful) throw HttpException(response)
    }

    override suspend fun getFavoriteIds(userId: String): List<String> {
        return api.getFavoriteIds(userId)
    }

    override suspend fun getFavorites(userId: String): List<Coche> {
        return api.getFavorites(userId)
    }

    override suspend fun addFavorite(userId: String, vehicleId: String) {
        val response = api.addFavorite(userId, vehicleId)
        if (!response.isSuccessful) throw HttpException(response)
    }

    override suspend fun removeFavorite(userId: String, vehicleId: String) {
        val response = api.removeFavorite(userId, vehicleId)
        if (!response.isSuccessful) throw HttpException(response)
    }

    override suspend fun uploadVehicleImage(
        userId: String,
        vehicleId: String,
        imagePart: MultipartBody.Part
    ): UploadImageResponse {
        return api.uploadVehicleImage(userId, vehicleId, imagePart)
    }
}
