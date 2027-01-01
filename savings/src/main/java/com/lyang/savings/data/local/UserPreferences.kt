package com.lyang.savings.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    fun saveUserName(name: String) {
        sharedPreferences.edit().putString("user_name", name).apply()
    }

    fun getUserName(): String {
        return sharedPreferences.getString("user_name", "Lyang") ?: "Lyang"
    }

    fun saveAvatarUri(uri: String?): String? {
        if (uri == null) {
            sharedPreferences.edit().remove("avatar_uri").apply()
            return null
        }

        // If it's already an internal file, just save it
        if (uri.startsWith("file://") && uri.contains(context.packageName)) {
            sharedPreferences.edit().putString("avatar_uri", uri).apply()
            return uri
        }

        // Otherwise, copy to internal storage to persist access
        var savedUri = uri
        try {
            val contentUri = android.net.Uri.parse(uri)
            val inputStream = context.contentResolver.openInputStream(contentUri)
            val fileName = "avatar_${System.currentTimeMillis()}.jpg"
            val file = java.io.File(context.filesDir, fileName)
            
            // Delete old avatars first to save space
            context.filesDir.listFiles { _, name -> name.startsWith("avatar_") }?.forEach { it.delete() }
            
            inputStream?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            savedUri = android.net.Uri.fromFile(file).toString()
            sharedPreferences.edit().putString("avatar_uri", savedUri).apply()
        } catch (e: Exception) {
            android.util.Log.e("UserPreferences", "Error saving avatar: ${e.message}")
            sharedPreferences.edit().putString("avatar_uri", uri).apply()
        }
        return savedUri
    }

    fun getAvatarUri(): String? {
        return sharedPreferences.getString("avatar_uri", null)
    }

    /**
     * Copies a picked receipt/savings-book image URI to internal storage so it persists across restarts.
     */
    fun persistReceiptImage(uri: String?): String? {
        if (uri.isNullOrBlank()) return null
        if (uri.startsWith("file://") && uri.contains(context.packageName)) {
            return uri
        }
        return try {
            val contentUri = android.net.Uri.parse(uri)
            val inputStream = context.contentResolver.openInputStream(contentUri)
            val receiptsDir = java.io.File(context.filesDir, "receipts").apply { mkdirs() }
            val file = java.io.File(receiptsDir, "receipt_${System.currentTimeMillis()}.jpg")
            inputStream?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            android.net.Uri.fromFile(file).toString()
        } catch (e: Exception) {
            android.util.Log.e("UserPreferences", "Error saving receipt image: ${e.message}")
            uri
        }
    }

    fun saveWidgetSnapshot(
        totalBalance: Double,
        dailyInterest: Double,
        accruedInterest: Double,
        activeCount: Int,
        nextBankName: String,
        nextDaysLeft: Long,
        nextPayout: Double,
        hasNextMaturity: Boolean
    ) {
        sharedPreferences.edit()
            .putLong("widget_total_balance", totalBalance.toLong())
            .putLong("widget_daily_interest", dailyInterest.toLong())
            .putLong("widget_accrued_interest", accruedInterest.toLong())
            .putInt("widget_active_count", activeCount)
            .putString("widget_next_bank", nextBankName)
            .putLong("widget_next_days_left", nextDaysLeft)
            .putLong("widget_next_payout", nextPayout.toLong())
            .putBoolean("widget_has_next", hasNextMaturity)
            .putLong("widget_updated_at", System.currentTimeMillis())
            .apply()
    }

    fun isWidgetBalanceHidden(): Boolean =
        sharedPreferences.getBoolean("widget_hide_balance", false)

    fun toggleWidgetBalanceHidden(): Boolean {
        val next = !isWidgetBalanceHidden()
        sharedPreferences.edit().putBoolean("widget_hide_balance", next).apply()
        return next
    }
}

