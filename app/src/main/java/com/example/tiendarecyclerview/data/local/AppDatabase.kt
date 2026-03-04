package com.example.tiendarecyclerview.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.tiendarecyclerview.data.local.dao.VehicleCacheDao
import com.example.tiendarecyclerview.data.local.entity.VehicleCacheEntity

@Database(
    entities = [VehicleCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleCacheDao(): VehicleCacheDao
}
