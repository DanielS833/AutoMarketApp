package com.example.tiendarecyclerview.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendarecyclerview.data.repository.UserRepository
import com.example.tiendarecyclerview.domain.models.RegisterRequest
import com.example.tiendarecyclerview.domain.models.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    // Ahora recibe directamente un RegisterRequest completo
    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val user = repository.register(request) // <<< repository espera RegisterRequest
                _user.value = user
            } catch (e: Exception) {
                _error.value = "Error al registrarse: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun onRegisterNavigated() {
        _user.value = null
    }

    fun clearError() {
        _error.value = null
    }
}