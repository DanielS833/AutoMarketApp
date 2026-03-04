package com.example.tiendarecyclerview.domain.models

import java.util.UUID


data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val vehicleId: String,
    val fromUserId: String,
    val toUserId: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)