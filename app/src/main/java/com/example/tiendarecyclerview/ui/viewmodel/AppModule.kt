package com.example.tiendarecyclerview.ui.viewmodel

import com.example.tiendarecyclerview.data.local.dao.VehicleCacheDao
import com.example.tiendarecyclerview.data.repository.CocheRepositoryImpl
import com.example.tiendarecyclerview.data.repository.CochesApi
import com.example.tiendarecyclerview.domain.repository.CocheRepository
import com.example.tiendarecyclerview.domain.usecase.AddCocheUseCase
import com.example.tiendarecyclerview.domain.usecase.DeleteCocheUseCase
import com.example.tiendarecyclerview.domain.usecase.GetCochesUseCase
import com.example.tiendarecyclerview.domain.usecase.UpdateCocheUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideRepository(api: CochesApi, cacheDao: VehicleCacheDao): CocheRepository {
        return CocheRepositoryImpl(api, cacheDao)
    }

    @Provides
    @Singleton
    fun provideGetCochesUseCase(repository: CocheRepository): GetCochesUseCase =
        GetCochesUseCase(repository)

    @Provides
    @Singleton
    fun provideAddCocheUseCase(repository: CocheRepository): AddCocheUseCase =
        AddCocheUseCase(repository)

    @Provides
    @Singleton
    fun provideDeleteCocheUseCase(repository: CocheRepository): DeleteCocheUseCase =
        DeleteCocheUseCase(repository)

    @Provides
    @Singleton
    fun provideUpdateCocheUseCase(repository: CocheRepository): UpdateCocheUseCase =
        UpdateCocheUseCase(repository)
}
