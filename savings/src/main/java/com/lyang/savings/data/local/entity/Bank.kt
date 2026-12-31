package com.lyang.savings.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "banks",
    indices = [Index(value = ["shortName"], unique = true)]
)
data class Bank(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val shortName: String,
    val colorHex: String? = null,
    val logoUrl: String? = null
)
