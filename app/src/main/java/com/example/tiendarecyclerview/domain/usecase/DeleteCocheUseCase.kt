package com.example.tiendarecyclerview.domain.usecase

import com.example.tiendarecyclerview.domain.repository.CocheRepository

class DeleteCocheUseCase(private val repository: CocheRepository) {

    suspend operator fun invoke(userId: String, cocheId: String) {
        repository.deleteCoche(userId, cocheId)
    }
}