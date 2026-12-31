package com.lyang.savings.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lyang.savings.data.local.dao.BankDao
import com.lyang.savings.data.local.dao.SavingAccountDao
import com.lyang.savings.data.local.dao.SavingGoalDao
import com.lyang.savings.data.local.entity.Bank
import com.lyang.savings.data.local.entity.SavingAccount
import com.lyang.savings.data.local.entity.SavingGoal

@Database(
    entities = [Bank::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SavingsDatabase : RoomDatabase() {
    abstract val bankDao: BankDao
    
    companion object {
        const val DATABASE_NAME = "savings_db"
    }
}
