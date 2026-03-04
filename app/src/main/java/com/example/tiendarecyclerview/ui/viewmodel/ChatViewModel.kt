package com.example.tiendarecyclerview.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendarecyclerview.domain.models.ChatMessage
import com.example.tiendarecyclerview.ui.chat.ChatAutoReply
import com.example.tiendarecyclerview.ui.chat.ChatStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor() : ViewModel() {

    private val _messages = MutableLiveData<List<ChatMessage>>(emptyList())
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadChat(vehicleId: String) {
        _messages.value = ChatStore.getMessages(vehicleId)
    }

    fun sendMessage(vehicleId: String, fromUserId: String, toUserId: String, text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return

        try {
            val msg = ChatMessage(
                vehicleId = vehicleId,
                fromUserId = fromUserId,
                toUserId = toUserId,
                text = clean
            )
            ChatStore.addMessage(msg)
            _messages.value = ChatStore.getMessages(vehicleId)


            viewModelScope.launch {
                delay(650)
                val reply = ChatMessage(
                    vehicleId = vehicleId,
                    fromUserId = toUserId,
                    toUserId = fromUserId,
                    text = ChatAutoReply.pick(clean)
                )
                ChatStore.addMessage(reply)
                _messages.postValue(ChatStore.getMessages(vehicleId))
            }
        } catch (e: Exception) {
            _error.value = e.message ?: "Error enviando mensaje"
        }
    }

    fun clearError() {
        _error.value = null
    }
}