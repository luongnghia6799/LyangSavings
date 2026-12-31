package com.lyang.savings.ui.screens.banklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyang.savings.data.local.entity.Bank
import com.lyang.savings.data.repository.BankRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class BankListViewModel @Inject constructor(
    repository: BankRepository
) : ViewModel() {

    val banks: StateFlow<List<Bank>> = repository.getAllBanks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
