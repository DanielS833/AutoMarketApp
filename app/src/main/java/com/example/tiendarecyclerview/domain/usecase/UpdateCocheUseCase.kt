package com.example.tiendarecyclerview.domain.usecase

import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.domain.repository.CocheRepository

class UpdateCocheUseCase(private val repository: CocheRepository) {

    suspend operator fun invoke(userId: String, coche: Coche) {
        repository.updateCoche(userId, coche)
    }
}