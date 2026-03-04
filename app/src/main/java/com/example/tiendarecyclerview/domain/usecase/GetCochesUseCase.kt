package com.example.tiendarecyclerview.domain.usecase

import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.domain.repository.CocheRepository

class GetCochesUseCase(private val repository: CocheRepository) {

    suspend operator fun invoke(userId: String): List<Coche> {
        return repository.getCoches(userId)
    }
}