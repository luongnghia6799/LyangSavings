package com.lyang.savings.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyang.savings.data.PreferenceManager
import com.lyang.savings.data.repository.BankRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val bankRepository: BankRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    val themeMode = preferenceManager.themeMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "SYSTEM"
    )

    val fontFamily = preferenceManager.fontFamily.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "SPACE_GROTESK"
    )

    val onboardingCompleted = preferenceManager.onboardingCompleted.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )

    val useBiometrics = preferenceManager.useBiometrics.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )

    fun completeOnboarding() {
        viewModelScope.launch {
            preferenceManager.setOnboardingCompleted(true)
        }
    }

    init {
        syncBanks()
    }

    private fun syncBanks() {
        viewModelScope.launch(Dispatchers.IO) {
            bankRepository.syncBanks()
        }
    }
}
