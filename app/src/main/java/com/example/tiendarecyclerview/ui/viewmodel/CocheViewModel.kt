package com.example.tiendarecyclerview.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendarecyclerview.data.repository.SessionManager
import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.domain.repository.CocheRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

@HiltViewModel
class CocheViewModel @Inject constructor(
    private val repository: CocheRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private fun getUserId(): String? = sessionManager.getUserId()

    // --- Publish state (para navegar a Mi Garaje al publicar) ---
    sealed class PublishState {
        object Idle : PublishState()
        object Loading : PublishState()
        object Success : PublishState()
        data class Error(val msg: String) : PublishState()
    }

    private val _publishState = MutableLiveData<PublishState>(PublishState.Idle)
    val publishState: LiveData<PublishState> = _publishState

    fun resetPublishState() {
        _publishState.value = PublishState.Idle
    }

    // --- Mis coches ---
    private val _coches = MutableLiveData<List<Coche>>(emptyList())
    val coches: LiveData<List<Coche>> = _coches

    fun cargarCoches() {
        val userId = getUserId() ?: return

        viewModelScope.launch {
            try {
                _coches.value = repository.getCoches(userId)
            } catch (e: Exception) {
                Log.e("CocheVM", "Error cargando coches", e)
            }
        }
    }

    // --- Mercado ---
    private val _mercadoCoches = MutableLiveData<List<Coche>>(emptyList())
    val mercadoCoches: LiveData<List<Coche>> = _mercadoCoches

    // --- Detalle por ID ---
    private val _selectedCoche = MutableLiveData<Coche?>(null)
    val selectedCoche: LiveData<Coche?> = _selectedCoche

    fun cargarCochePorId(vehicleId: String) {
        viewModelScope.launch {
            try {
                _selectedCoche.value = repository.getCocheById(vehicleId)
            } catch (e: Exception) {
                Log.e("CocheVM", "Error cargando coche por id", e)
            }
        }
    }

    fun cargarTodosCoches(
        q: String? = null,
        brand: String? = null,
        status: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null
    ) {
        viewModelScope.launch {
            try {
                _mercadoCoches.value = repository
                    .getAllCoches(q, brand, status, minPrice, maxPrice)
                    .filter { it.status != "No publicado" }
            } catch (e: Exception) {
                Log.e("CocheVM", "Error cargando mercado", e)
            }
        }
    }

    // --- Crear / Update / Delete ---

    fun agregarCoche(coche: Coche) {
        val userId = getUserId() ?: return

        viewModelScope.launch {
            try {
                repository.addCoche(userId, coche)
                cargarCoches()
                cargarTodosCoches()
            } catch (e: Exception) {
                Log.e("CocheVM", "Error al crear coche", e)
            }
        }
    }

    fun agregarCocheConImagen(coche: Coche, imagePart: MultipartBody.Part?) {
        val userId = getUserId() ?: return

        viewModelScope.launch {
            _publishState.value = PublishState.Loading

            try {
                // 1) Crear vehículo (si esto falla, no hay nada que hacer)
                repository.addCoche(userId, coche)

                // 2) Intentar subir imagen (si falla, el coche ya existe)
                if (imagePart != null) {
                    try {
                        val upload = repository.uploadVehicleImage(userId, coche.id, imagePart)
                        val actualizado = coche.copy(image = upload.url)
                        repository.updateCoche(userId, actualizado)
                    } catch (e: Exception) {
                        Log.e("CocheVM", "Publicado pero falló la subida de imagen", e)
                    }
                }

                // 3) Refrescar listados
                cargarCoches()
                cargarTodosCoches()

                _publishState.value = PublishState.Success
            } catch (e: Exception) {
                Log.e("CocheVM", "Error al crear coche con imagen", e)
                _publishState.value = PublishState.Error(e.message ?: "Error publicando")
            }
        }
    }

    fun actualizarCoche(coche: Coche) {
        val userId = getUserId() ?: return

        viewModelScope.launch {
            try {
                repository.updateCoche(userId, coche)
                cargarCoches()
                cargarTodosCoches()
            } catch (e: Exception) {
                Log.e("CocheVM", "Error actualizando coche", e)
            }
        }
    }

    fun eliminarCoche(cocheId: String) {
        val userId = getUserId() ?: return

        viewModelScope.launch {
            try {
                repository.deleteCoche(userId, cocheId)
                cargarCoches()
                cargarTodosCoches()
            } catch (e: Exception) {
                Log.e("CocheVM", "Error eliminando coche", e)
            }
        }
    }

    // --- Favoritos ---

    private val _favoriteIds = MutableLiveData<Set<String>>(emptySet())
    val favoriteIds: LiveData<Set<String>> = _favoriteIds

    private val _favorites = MutableLiveData<List<Coche>>(emptyList())
    val favorites: LiveData<List<Coche>> = _favorites

    fun cargarFavoritosIds() {
        val userId = getUserId() ?: return

        viewModelScope.launch {
            try {
                _favoriteIds.value = repository.getFavoriteIds(userId).toSet()
            } catch (e: Exception) {
                Log.e("CocheVM", "Error cargando favoritos ids", e)
            }
        }
    }

    fun cargarFavoritos() {
        val userId = getUserId() ?: return

        viewModelScope.launch {
            try {
                _favorites.value = repository.getFavorites(userId)
            } catch (e: Exception) {
                Log.e("CocheVM", "Error cargando favoritos", e)
            }
        }
    }

    fun toggleFavorito(vehicleId: String) {
        val userId = getUserId() ?: return

        val current = _favoriteIds.value ?: emptySet()
        val isFav = current.contains(vehicleId)

        viewModelScope.launch {
            try {
                if (isFav) repository.removeFavorite(userId, vehicleId)
                else repository.addFavorite(userId, vehicleId)

                // refrescar ids
                _favoriteIds.value = repository.getFavoriteIds(userId).toSet()
            } catch (e: Exception) {
                Log.e("CocheVM", "Error toggle favorito", e)
            }
        }
    }

    fun isFavorite(id: String): Boolean = _favoriteIds.value?.contains(id) == true
}