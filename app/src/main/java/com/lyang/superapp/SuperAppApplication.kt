package com.lyang.superapp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.lyang.savings.worker.MaturityWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class SuperAppApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        scheduleMaturityCheck()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                MaturityWorker.CHANNEL_ID,
                MaturityWorker.CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo khi sổ tiết kiệm sắp tới ngày đáo hạn"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleMaturityCheck() {
        val workRequest = PeriodicWorkRequestBuilder<MaturityWorker>(
            24, TimeUnit.HOURS
        ).setInitialDelay(1, TimeUnit.HOURS) // Start a bit later
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "maturity_check",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
