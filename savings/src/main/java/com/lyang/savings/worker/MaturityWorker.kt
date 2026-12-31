package com.lyang.savings.worker

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ListenableWorker.Result
import com.lyang.savings.MainActivity
import com.lyang.savings.R
import com.lyang.savings.di.WorkerEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MaturityWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "maturity_notifications"
        const val CHANNEL_NAME = "Thông báo đáo hạn"
    }

    override suspend fun doWork(): Result {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            WorkerEntryPoint::class.java
        )
        val repository = entryPoint.savingAccountRepository()
        
        try {
            val accounts = repository.getAllAccounts().first()
            val tomorrow = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            
            val nextDayEnd = tomorrow + TimeUnit.DAYS.toMillis(1)
            
            val maturingAccounts = accounts.filter { 
                !it.isSettled && (it.maturityDate in tomorrow until nextDayEnd)
            }
            
            if (maturingAccounts.isNotEmpty()) {
                sendNotification(maturingAccounts.size)
            }
            
            return Result.success()
        } catch (_: Exception) {
            return Result.retry()
        }
    }

    private fun sendNotification(count: Int) {
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 
            0, 
            intent, 
            PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle("Sắp tới hạn tất toán!")
            .setContentText("Bạn có $count sổ tiết kiệm sẽ đáo hạn vào ngày mai. Hãy kiểm tra ngay!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(applicationContext)) {
            if (android.Manifest.permission.POST_NOTIFICATIONS.let { 
                androidx.core.app.ActivityCompat.checkSelfPermission(applicationContext, it) == android.content.pm.PackageManager.PERMISSION_GRANTED 
            }) {
                notify(1001, builder.build())
            }
        }
    }
}
