package com.example.tiendarecyclerview.data.repository

import com.example.tiendarecyclerview.domain.models.LoginRequest
import com.example.tiendarecyclerview.domain.models.RegisterRequest
import com.example.tiendarecyclerview.domain.models.UpdateUserRequest
import com.example.tiendarecyclerview.domain.models.UploadImageResponse
import com.example.tiendarecyclerview.domain.models.User
import okhttp3.MultipartBody
import retrofit2.HttpException
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val api: UserApi,
    private val sessionManager: SessionManager
) {

    suspend fun login(email: String, password: String): User {
        val request = LoginRequest(email, password)
        val response = api.login(request)
        if (!response.isSuccessful) throw HttpException(response)
        return response.body() ?: throw Exception("Respuesta vacía")
    }

    suspend fun register(request: RegisterRequest): User {
        val requestWithId = if (request.id.isBlank()) {
            request.copy(id = java.util.UUID.randomUUID().toString())
        } else request

        val response = api.register(requestWithId)
        if (!response.isSuccessful) throw HttpException(response)
        return response.body() ?: throw Exception("Respuesta vacía")
    }

    suspend fun getUsers(): List<User> {
        val token = sessionManager.getToken() ?: throw Exception("Usuario no logueado")
        val response = api.getUsers("Bearer $token")
        if (!response.isSuccessful) throw HttpException(response)
        return response.body() ?: emptyList()
    }

    suspend fun getUserById(userId: String): User {
        val response = api.getUserById(userId)
        if (!response.isSuccessful) throw HttpException(response)
        return response.body() ?: throw Exception("Respuesta vacía")
    }

    suspend fun updateUser(userId: String, update: UpdateUserRequest): User {
        val response = api.updateUser(userId, update)
        if (!response.isSuccessful) throw HttpException(response)
        return response.body() ?: throw Exception("Respuesta vacía")
    }

    suspend fun uploadProfileImage(userId: String, part: MultipartBody.Part): UploadImageResponse {
        return api.uploadProfileImage(userId, part)
    }
}
