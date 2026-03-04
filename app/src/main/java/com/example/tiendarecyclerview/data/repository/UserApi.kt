package com.example.tiendarecyclerview.data.repository

import com.example.tiendarecyclerview.domain.models.LoginRequest
import com.example.tiendarecyclerview.domain.models.RegisterRequest
import com.example.tiendarecyclerview.domain.models.UpdateUserRequest
import com.example.tiendarecyclerview.domain.models.UploadImageResponse
import com.example.tiendarecyclerview.domain.models.User
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface UserApi {

    @POST("login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<User>

    @POST("register")
    suspend fun register(@Body registerRequest: RegisterRequest): Response<User>

    @GET("users")
    suspend fun getUsers(@Header("Authorization") token: String): Response<List<User>>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: String): Response<User>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: String,
        @Body update: UpdateUserRequest
    ): Response<User>

    @Multipart
    @POST("upload/{id}")
    suspend fun uploadProfileImage(
        @Path("id") id: String,
        @Part image: MultipartBody.Part
    ): UploadImageResponse
}
