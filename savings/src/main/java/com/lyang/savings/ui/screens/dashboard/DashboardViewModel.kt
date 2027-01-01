package com.lyang.savings.ui.screens.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyang.savings.data.local.entity.ActivityLog
import com.lyang.savings.data.local.entity.SavingAccountWithBank
import com.lyang.savings.data.repository.ActivityLogRepository
import com.lyang.savings.data.repository.BankRepository
import com.lyang.savings.data.repository.SavingAccountRepository
import com.lyang.savings.utils.DateUtils
import com.lyang.savings.widget.SavingsSummaryWidget
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class BankDistributionInfo(
    val amount: Double,
    val percentage: Double,
    val accountCount: Int = 1
)

data class MonthlyMaturityForecast(
    val yearMonth: YearMonth,
    val label: String,
    val totalPayout: Double,
    val accountCount: Int
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: SavingAccountRepository,
    private val bankRepository: BankRepository,
    private val logRepository: ActivityLogRepository,
    private val userPreferences: com.lyang.savings.data.local.UserPreferences,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _userName = MutableStateFlow(userPreferences.getUserName())
    val userName = _userName.asStateFlow()

    private val _avatarUri = MutableStateFlow(userPreferences.getAvatarUri())
    val avatarUri = _avatarUri.asStateFlow()

    val recentLogs: StateFlow<List<ActivityLog>> = logRepository.getRecentLogs(20)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            bankRepository.syncBanks()
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllAccountsWithBank().collectLatest { list ->
                val active = list.filter { !it.account.isSettled }
                val today = LocalDate.now()
                val totalBal = active.sumOf { it.account.principalAmount }
                val dailyInt = active.sumOf {
                    (it.account.principalAmount * (it.account.interestRate / 100.0)) / 365.0
                }
                val accruedInt = active.sumOf { item ->
                    val deposit = DateUtils.toLocalDate(item.account.depositDate)
                    val maturity = DateUtils.toLocalDate(item.account.maturityDate)
                    val totalDays = ChronoUnit.DAYS.between(deposit, maturity).coerceAtLeast(1L)
                    val elapsedDays = ChronoUnit.DAYS.between(deposit, today).coerceIn(0L, totalDays)
                    item.account.expectedInterest * (elapsedDays.toDouble() / totalDays.toDouble())
                }
                val nextAcc = active
                    .filter { !DateUtils.isMatured(it.account.maturityDate) }
                    .minByOrNull { DateUtils.startOfDayMillis(it.account.maturityDate) }

                userPreferences.saveWidgetSnapshot(
                    totalBalance = totalBal,
                    dailyInterest = dailyInt,
                    accruedInterest = accruedInt,
                    activeCount = active.size,
                    nextBankName = nextAcc?.bank?.shortName ?: "",
                    nextDaysLeft = nextAcc?.let { DateUtils.remainingDaysUntil(it.account.maturityDate) } ?: 0L,
                    nextPayout = nextAcc?.let { it.account.principalAmount + it.account.expectedInterest } ?: 0.0,
                    hasNextMaturity = nextAcc != null
                )
                SavingsSummaryWidget.refreshAll(appContext)
            }
        }
    }

    fun refreshProfile() {
        _userName.value = userPreferences.getUserName()
        _avatarUri.value = userPreferences.getAvatarUri()
    }

    val accounts: StateFlow<List<SavingAccountWithBank>> = repository.getAllAccountsWithBank()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeAccountCount: StateFlow<Int> = accounts.map { list ->
        list.count { !it.account.isSettled }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalBalance: StateFlow<Double> = accounts.map { list ->
        list.filter { !it.account.isSettled }.sumOf { it.account.principalAmount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpectedInterest: StateFlow<Double> = accounts.map { list ->
        list.filter { !it.account.isSettled }.sumOf { it.account.expectedInterest }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val accruedInterestToDate: StateFlow<Double> = accounts.map { list ->
        val today = LocalDate.now()
        list.filter { !it.account.isSettled }.sumOf { item ->
            val deposit = DateUtils.toLocalDate(item.account.depositDate)
            val maturity = DateUtils.toLocalDate(item.account.maturityDate)
            val totalDays = ChronoUnit.DAYS.between(deposit, maturity).coerceAtLeast(1L)
            val elapsedDays = ChronoUnit.DAYS.between(deposit, today).coerceIn(0L, totalDays)
            item.account.expectedInterest * (elapsedDays.toDouble() / totalDays.toDouble())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val averageDailyInterest: StateFlow<Double> = accounts.map { list ->
        list.filter { !it.account.isSettled }.sumOf {
            (it.account.principalAmount * (it.account.interestRate / 100.0)) / 365.0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val averageMonthlyInterest: StateFlow<Double> = accounts.map { list ->
        list.filter { !it.account.isSettled }.sumOf {
            (it.account.principalAmount * (it.account.interestRate / 100.0)) / 12.0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val averageInterestRate: StateFlow<Double> = accounts.map { list ->
        val active = list.filter { !it.account.isSettled }
        val totalPrincipal = active.sumOf { it.account.principalAmount }
        if (totalPrincipal == 0.0) 0.0
        else active.sumOf { it.account.principalAmount * it.account.interestRate } / totalPrincipal
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalProgress: StateFlow<Float> = accounts.map { list ->
        val activeAccounts = list.filter { !it.account.isSettled }
        if (activeAccounts.isEmpty()) 0f
        else {
            val totalPrincipal = activeAccounts.sumOf { it.account.principalAmount }
            if (totalPrincipal == 0.0) 0f
            else {
                val totalWeightedProgress = activeAccounts.sumOf { item ->
                    val progress = DateUtils.calculateDayProgress(
                        item.account.depositDate,
                        item.account.maturityDate
                    ).toDouble()
                    item.account.principalAmount * progress
                }
                (totalWeightedProgress / totalPrincipal).toFloat()
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val bestRateAccount: StateFlow<SavingAccountWithBank?> = accounts.map { list ->
        list.filter { !it.account.isSettled }.maxByOrNull { it.account.interestRate }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val nextMaturityAccount: StateFlow<SavingAccountWithBank?> = accounts.map { list ->
        list.filter { !it.account.isSettled && !DateUtils.isMatured(it.account.maturityDate) }
            .minByOrNull { DateUtils.startOfDayMillis(it.account.maturityDate) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val maturityForecast: StateFlow<List<MonthlyMaturityForecast>> = accounts.map { list ->
        val active = list.filter { !it.account.isSettled }
        val currentMonth = YearMonth.now()
        (0L until 6L).map { offset ->
            val ym = currentMonth.plusMonths(offset)
            val matching = active.filter {
                YearMonth.from(DateUtils.toLocalDate(it.account.maturityDate)) == ym
            }
            MonthlyMaturityForecast(
                yearMonth = ym,
                label = "T${ym.monthValue}",
                totalPayout = matching.sumOf { it.account.principalAmount + it.account.expectedInterest },
                accountCount = matching.size
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bankDistribution: StateFlow<Map<String, BankDistributionInfo>> = accounts.map { list ->
        val active = list.filter { !it.account.isSettled }
        if (active.isEmpty()) emptyMap()
        else {
            val total = active.sumOf { it.account.principalAmount }
            if (total == 0.0) emptyMap()
            else active.groupBy { it.bank.shortName }
                .mapValues { (_, bankAccounts) ->
                    val amount = bankAccounts.sumOf { it.account.principalAmount }
                    BankDistributionInfo(
                        amount = amount,
                        percentage = (amount / total) * 100.0,
                        accountCount = bankAccounts.size
                    )
                }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
}
