package com.example.tiendarecyclerview.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.tiendarecyclerview.data.local.entity.VehicleCacheEntity

@Dao
interface VehicleCacheDao {

    @Query("SELECT * FROM vehicle_cache WHERE cacheType = 'market' ORDER BY precio DESC")
    suspend fun getMarket(): List<VehicleCacheEntity>

    @Query("SELECT * FROM vehicle_cache WHERE cacheType = 'user' AND ownerUserId = :userId ORDER BY precio DESC")
    suspend fun getUserVehicles(userId: String): List<VehicleCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(list: List<VehicleCacheEntity>)

    @Query("DELETE FROM vehicle_cache WHERE cacheType = 'market'")
    suspend fun clearMarket()

    @Query("DELETE FROM vehicle_cache WHERE cacheType = 'user' AND ownerUserId = :userId")
    suspend fun clearUserVehicles(userId: String)
}
