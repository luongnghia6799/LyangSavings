package com.lyang.savings.utils

import android.icu.util.ChineseCalendar
import android.icu.util.TimeZone
import android.icu.util.ULocale
import java.util.*

object LunarConverter {
    
    fun getLunarDateString(calendar: Calendar): String {
        // Sử dụng ChineseCalendar của Android ICU (hỗ trợ API 24+)
        // Vì Âm lịch Việt Nam và Trung Quốc giống nhau về thuật toán tính, 
        // chỉ khác biệt do múi giờ (VN là UTC+7, TQ là UTC+8).
        // Bằng cách set múi giờ Asia/Ho_Chi_Minh, ICU sẽ tự động tính đúng lịch Âm Việt Nam!
        val vnTimeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        val lunarCalendar = ChineseCalendar(vnTimeZone, ULocale("vi_VN"))
        lunarCalendar.timeInMillis = calendar.timeInMillis
        
        val lunarDay = lunarCalendar.get(ChineseCalendar.DAY_OF_MONTH)
        // Tháng trong ChineseCalendar bắt đầu từ 0
        val lunarMonth = lunarCalendar.get(ChineseCalendar.MONTH) + 1
        val isLeapMonth = lunarCalendar.get(ChineseCalendar.IS_LEAP_MONTH) == 1
        
        val leapText = if (isLeapMonth) " (Nhuận)" else ""
        return "$lunarDay/$lunarMonth$leapText Âm lịch"
    }
}
