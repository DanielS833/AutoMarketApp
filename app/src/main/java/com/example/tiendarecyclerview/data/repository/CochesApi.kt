package com.example.tiendarecyclerview.data.repository

import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.domain.models.UploadImageResponse
import com.example.tiendarecyclerview.domain.models.VehicleUpdateDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface CochesApi {

    // --- Listados ---

    @GET("users/{userId}/vehicles")
    suspend fun getCochesByUser(
        @Path("userId") userId: String
    ): List<Coche>

    @GET("vehicles")
    suspend fun getAllVehicles(
        @Query("q") q: String? = null,
        @Query("brand") brand: String? = null,
        @Query("status") status: String? = null,
        @Query("minPrice") minPrice: Double? = null,
        @Query("maxPrice") maxPrice: Double? = null
    ): List<Coche>

    @GET("vehicle/{vehicleId}")
    suspend fun getVehicleById(
        @Path("vehicleId") vehicleId: String
    ): Coche

    // --- CRUD ---

    @POST("users/{userId}/vehicles")
    suspend fun addCoche(
        @Path("userId") userId: String,
        @Body coche: Coche
    ): Response<Unit>

    @PUT("users/{userId}/vehicles/{vehicleId}")
    suspend fun updateCoche(
        @Path("userId") userId: String,
        @Path("vehicleId") vehicleId: String,
        @Body update: VehicleUpdateDto
    ): Response<Unit>

    @DELETE("users/{userId}/vehicles/{vehicleId}")
    suspend fun deleteCoche(
        @Path("userId") userId: String,
        @Path("vehicleId") cocheId: String
    ): Response<Unit>

    // --- Favoritos ---

    @GET("users/{userId}/favorites/ids")
    suspend fun getFavoriteIds(@Path("userId") userId: String): List<String>

    @GET("users/{userId}/favorites")
    suspend fun getFavorites(@Path("userId") userId: String): List<Coche>

    @POST("users/{userId}/favorites/{vehicleId}")
    suspend fun addFavorite(
        @Path("userId") userId: String,
        @Path("vehicleId") vehicleId: String
    ): Response<Unit>

    @DELETE("users/{userId}/favorites/{vehicleId}")
    suspend fun removeFavorite(
        @Path("userId") userId: String,
        @Path("vehicleId") vehicleId: String
    ): Response<Unit>

    // --- Upload imagen vehículo ---

    @Multipart
    @POST("users/{userId}/vehicles/{vehicleId}/upload")
    suspend fun uploadVehicleImage(
        @Path("userId") userId: String,
        @Path("vehicleId") vehicleId: String,
        @Part image: MultipartBody.Part
    ): UploadImageResponse
}
