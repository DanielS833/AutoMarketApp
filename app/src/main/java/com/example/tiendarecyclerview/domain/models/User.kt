package com.example.tiendarecyclerview.domain.models

data class User(
    val id: String,
    val username: String,
    val email: String,
    val token: String,
    val description: String? = null,
    val phone: String? = null,
    val urlImage: String? = null
)