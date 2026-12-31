package com.lyang.savings.di

import com.lyang.savings.data.repository.SavingAccountRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerEntryPoint {
    fun savingAccountRepository(): SavingAccountRepository
}
