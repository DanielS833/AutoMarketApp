package com.example.tiendarecyclerview.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendarecyclerview.data.repository.SessionManager
import com.example.tiendarecyclerview.data.repository.UserRepository
import com.example.tiendarecyclerview.domain.models.UpdateUserRequest
import com.example.tiendarecyclerview.domain.models.UploadImageResponse
import com.example.tiendarecyclerview.domain.models.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    fun loadProfile() {
        val userId = sessionManager.getUserId() ?: return

        viewModelScope.launch {
            _loading.value = true
            try {
                val u = userRepository.getUserById(userId)
                _user.value = u
                persistSession(u)
            } catch (e: Exception) {
                Log.e("ProfileVM", "Error cargando perfil", e)
                _error.value = e.message
            }
            _loading.value = false
        }
    }

    fun saveProfile(username: String?, description: String?, phone: String?) {
        val userId = sessionManager.getUserId() ?: return

        viewModelScope.launch {
            _loading.value = true
            try {
                val updated = userRepository.updateUser(
                    userId,
                    UpdateUserRequest(
                        username = username?.ifBlank { null },
                        description = description?.ifBlank { null },
                        phone = phone?.ifBlank { null }
                    )
                )
                _user.value = updated
                persistSession(updated)
            } catch (e: Exception) {
                Log.e("ProfileVM", "Error guardando perfil", e)
                _error.value = e.message
            }
            _loading.value = false
        }
    }

    fun uploadProfileImage(part: MultipartBody.Part) {
        val userId = sessionManager.getUserId() ?: return

        viewModelScope.launch {
            _loading.value = true
            try {
                val upload = userRepository.uploadProfileImage(userId, part)

                val updated = userRepository.updateUser(
                    userId,
                    UpdateUserRequest(urlImage = upload.url)
                )

                _user.value = updated
                persistSession(updated)

            } catch (e: Exception) {
                Log.e("ProfileVM", "Error subiendo imagen", e)
                _error.value = e.message
            }
            _loading.value = false
        }
    }

    fun clearError() { _error.value = null }

    private fun persistSession(u: User) {
        sessionManager.saveUsername(u.username)
        sessionManager.saveUserEmail(u.email)
        sessionManager.saveUserImage(u.urlImage)
    }
}
