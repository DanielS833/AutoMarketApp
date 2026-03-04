package com.example.tiendarecyclerview.ui.chat

import com.example.tiendarecyclerview.domain.models.ChatMessage

object ChatStore {

    private val chats: MutableMap<String, MutableList<ChatMessage>> = mutableMapOf()

    @Synchronized
    fun getMessages(vehicleId: String): List<ChatMessage> {
        return chats[vehicleId]?.toList() ?: emptyList()
    }

    @Synchronized
    fun addMessage(message: ChatMessage) {
        val list = chats.getOrPut(message.vehicleId) { mutableListOf() }
        list.add(message)
    }

    @Synchronized
    fun clear(vehicleId: String) {
        chats.remove(vehicleId)
    }
}