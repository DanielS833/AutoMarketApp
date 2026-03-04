package com.example.tiendarecyclerview.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.WorkerParameters
import com.example.tiendarecyclerview.data.repository.SessionManager
import com.example.tiendarecyclerview.domain.repository.CocheRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject


@HiltWorker
class AlertsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: CocheRepository,
    private val sessionManager: SessionManager
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val userId = sessionManager.getUserId() ?: return Result.success()

        return try {
            val favorites = repository.getFavorites(userId)

            if (favorites.isNotEmpty()) {
                NotificationUtils.notify(
                    applicationContext,
                    title = "Tienes favoritos",
                    text = "Tienes ${favorites.size} coches en favoritos. Échales un ojo por si alguno vuela.",
                    notificationId = 1001
                )
            }

            Result.success()
        } catch (_: Exception) {
            Result.success()
        }
    }

    companion object {
        fun defaultConstraints(): Constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
    }
}
