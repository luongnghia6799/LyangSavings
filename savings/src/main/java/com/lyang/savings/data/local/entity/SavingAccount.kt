package com.lyang.savings.data.local.entity

import com.google.firebase.firestore.DocumentId

data class SavingAccount(
    @DocumentId
    val id: String = "",
    val bankId: Long = 0,
    val ownerName: String = "", // Tên người đứng tên
    val accountNumber: String = "", // Số sổ / số tài khoản tiết kiệm
    val note: String = "", // Ghi chú cá nhân
    val receiptImageUri: String? = null, // Ảnh chụp sổ tiết kiệm / biên lai
    val goalId: String? = null, // ID mục tiêu tiết kiệm liên kết
    val principalAmount: Double = 0.0, // Số tiền gửi ban đầu
    val interestRate: Double = 0.0, // Lãi suất %/năm
    val termMonths: Int = 0, // Kỳ hạn (tháng)
    val depositDate: Long = 0L, // Ngày gửi (timestamp)
    val maturityDate: Long = 0L, // Ngày đáo hạn (timestamp)
    val expectedInterest: Double = 0.0, // Tiền lãi dự kiến
    val isSettled: Boolean = false, // Đã tất toán hay chưa
    val renewalOption: RenewalOption = RenewalOption.NONE // Lựa chọn tái tục
)

enum class RenewalOption {
    PRINCIPAL_AND_INTEREST, // Tái tục gốc và lãi
    PRINCIPAL_ONLY, // Chỉ tái tục gốc, lãi chuyển vào tài khoản
    NONE // Không tái tục, tự động tất toán
}
