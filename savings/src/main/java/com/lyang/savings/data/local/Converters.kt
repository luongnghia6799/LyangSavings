package com.lyang.savings.data.local

import androidx.room.TypeConverter
import com.lyang.savings.data.local.entity.RenewalOption

class Converters {
    @TypeConverter
    fun toRenewalOption(value: String) = enumValueOf<RenewalOption>(value)

    @TypeConverter
    fun fromRenewalOption(value: RenewalOption) = value.name
}
