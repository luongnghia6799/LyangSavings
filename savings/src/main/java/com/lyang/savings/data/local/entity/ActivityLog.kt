package com.lyang.savings.data.local.entity

import com.google.firebase.firestore.DocumentId

data class ActivityLog(
    @DocumentId
    val id: String = "",
    val type: ActivityType = ActivityType.OTHER,
    val title: String = "",
    val description: String = "",
    val amount: Double? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class ActivityType {
    ACCOUNT_OPENED,
    ACCOUNT_SETTLED,
    GOAL_CREATED,
    GOAL_CONTRIBUTED,
    GOAL_DELETED,
    OTHER
}
