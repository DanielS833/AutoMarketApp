package com.example.tiendarecyclerview.di

import android.content.Context
import androidx.room.Room
import com.example.tiendarecyclerview.data.local.AppDatabase
import com.example.tiendarecyclerview.data.local.dao.VehicleCacheDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "tienda_cache.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideVehicleCacheDao(db: AppDatabase): VehicleCacheDao = db.vehicleCacheDao()
}
