package com.lyang.savings.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lyang.savings.data.local.entity.SavingAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingAccountDao {
    @Query("SELECT * FROM saving_accounts ORDER BY depositDate DESC")
    fun getAllAccounts(): Flow<List<SavingAccount>>

    @androidx.room.Transaction
    @Query("SELECT * FROM saving_accounts ORDER BY depositDate DESC")
    fun getAllAccountsWithBank(): Flow<List<com.lyang.savings.data.local.entity.SavingAccountWithBank>>

    @Query("SELECT * FROM saving_accounts WHERE bankId = :bankId")
    fun getAccountsByBank(bankId: Long): Flow<List<SavingAccount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: SavingAccount)

    @Update
    suspend fun updateAccount(account: SavingAccount)

    @Delete
    suspend fun deleteAccount(account: SavingAccount)
}
