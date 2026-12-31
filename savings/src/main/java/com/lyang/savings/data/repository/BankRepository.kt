package com.lyang.savings.data.repository

import com.lyang.savings.data.local.dao.BankDao
import com.lyang.savings.data.local.entity.Bank
import com.lyang.savings.data.remote.VietQrApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BankRepository @Inject constructor(
    private val bankDao: BankDao,
    private val api: VietQrApi
) {
    fun getAllBanks(): Flow<List<Bank>> = bankDao.getAllBanks()

    suspend fun syncBanks() {
        try {
            val response = api.getBanks()
            if (response.code == "00" && response.data != null) {
                val banks = response.data.map { dto ->
                    Bank(
                        name = dto.name,
                        shortName = dto.shortName,
                        colorHex = null,
                        logoUrl = dto.logo
                    )
                }.distinctBy { it.shortName } // Ensure no duplicates in the list before inserting
                bankDao.insertBanks(banks)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Ignore error if offline, we'll just use what's in DB
        }
    }
}
