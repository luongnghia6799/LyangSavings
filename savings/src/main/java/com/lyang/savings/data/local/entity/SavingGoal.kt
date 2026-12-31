package com.lyang.savings.data.local.entity

import com.google.firebase.firestore.DocumentId

data class SavingGoal(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val monthlyContribution: Double = 0.0, // Đóng góp hàng tháng dự kiến
    val colorHex: String = "",
    val iconName: String = "Star",
    val createdAt: Long = System.currentTimeMillis()
)
