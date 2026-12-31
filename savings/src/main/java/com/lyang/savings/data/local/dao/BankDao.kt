package com.lyang.savings.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lyang.savings.data.local.entity.Bank
import kotlinx.coroutines.flow.Flow

@Dao
interface BankDao {
    @Query("SELECT * FROM banks ORDER BY name ASC")
    fun getAllBanks(): Flow<List<Bank>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBanks(banks: List<Bank>)
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBank(bank: Bank)

    @Update
    suspend fun updateBank(bank: Bank)

    @Delete
    suspend fun deleteBank(bank: Bank)
}
