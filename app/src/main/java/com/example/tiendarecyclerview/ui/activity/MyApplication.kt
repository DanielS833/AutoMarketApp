package com.example.tiendarecyclerview.ui.activity

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.tiendarecyclerview.worker.AlertsWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()

        val request = PeriodicWorkRequestBuilder<AlertsWorker>(12, TimeUnit.HOURS)
            .setConstraints(AlertsWorker.defaultConstraints())
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "vehicle_alerts",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
