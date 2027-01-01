package com.lyang.savings.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyang.savings.data.local.entity.ActivityLog
import com.lyang.savings.data.local.entity.ActivityType
import com.lyang.savings.data.local.entity.SavingAccountWithBank
import com.lyang.savings.data.local.entity.SavingGoal
import com.lyang.savings.data.repository.ActivityLogRepository
import com.lyang.savings.data.repository.SavingAccountRepository
import com.lyang.savings.data.repository.SavingGoalRepository
import com.lyang.savings.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class GoalWithLinkedAccounts(
    val goal: SavingGoal,
    val linkedAccounts: List<SavingAccountWithBank>,
    val linkedPrincipal: Double,
    val linkedAccruedInterest: Double
) {
    val totalEffectiveAmount: Double
        get() = goal.currentAmount + linkedPrincipal + linkedAccruedInterest
}

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val repository: SavingGoalRepository,
    private val accountRepository: SavingAccountRepository,
    private val logRepository: ActivityLogRepository,
) : ViewModel() {

    private val allAccountsWithBank = accountRepository.getAllAccountsWithBank()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAccounts: StateFlow<List<SavingAccountWithBank>> = allAccountsWithBank
        .map { list -> list.filter { !it.account.isSettled } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<List<SavingGoal>> = repository.getAllGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goalsWithAccounts: StateFlow<List<GoalWithLinkedAccounts>> = combine(
        goals,
        activeAccounts
    ) { goalList, activeList ->
        val today = LocalDate.now()
        goalList.map { goal ->
            val linked = activeList.filter { it.account.goalId == goal.id }
            val linkedPrincipal = linked.sumOf { it.account.principalAmount }
            val linkedAccrued = linked.sumOf { item ->
                val deposit = DateUtils.toLocalDate(item.account.depositDate)
                val maturity = DateUtils.toLocalDate(item.account.maturityDate)
                val totalDays = ChronoUnit.DAYS.between(deposit, maturity).coerceAtLeast(1L)
                val elapsedDays = ChronoUnit.DAYS.between(deposit, today).coerceIn(0L, totalDays)
                item.account.expectedInterest * (elapsedDays.toDouble() / totalDays.toDouble())
            }
            GoalWithLinkedAccounts(
                goal = goal,
                linkedAccounts = linked,
                linkedPrincipal = linkedPrincipal,
                linkedAccruedInterest = linkedAccrued
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _celebrationGoalTitle = MutableStateFlow<String?>(null)
    val celebrationGoalTitle: StateFlow<String?> = _celebrationGoalTitle.asStateFlow()

    fun dismissCelebration() {
        _celebrationGoalTitle.value = null
    }

    fun onAddGoal(title: String, target: Double, color: String, monthly: Double = 0.0) {
        viewModelScope.launch {
            val goal = SavingGoal(
                title = title,
                targetAmount = target,
                colorHex = color,
                monthlyContribution = monthly
            )
            repository.insertGoal(goal)
            logRepository.logActivity(
                ActivityLog(
                    type = ActivityType.GOAL_CREATED,
                    title = "Tạo mục tiêu mới",
                    description = "Đã bắt đầu mục tiêu: $title",
                    amount = target
                )
            )
        }
    }

    fun onContribute(item: GoalWithLinkedAccounts, amount: Double) {
        viewModelScope.launch {
            val wasCompleted = item.goal.targetAmount > 0 && item.totalEffectiveAmount >= item.goal.targetAmount
            val updatedGoal = item.goal.copy(currentAmount = item.goal.currentAmount + amount)
            repository.insertGoal(updatedGoal)
            logRepository.logActivity(
                ActivityLog(
                    type = ActivityType.GOAL_CONTRIBUTED,
                    title = "Đóng góp mục tiêu",
                    description = "Đã tích lũy thêm vào ${item.goal.title}",
                    amount = amount
                )
            )
            val isNowCompleted = item.goal.targetAmount > 0 &&
                (item.totalEffectiveAmount + amount) >= item.goal.targetAmount
            if (!wasCompleted && isNowCompleted) {
                _celebrationGoalTitle.value = item.goal.title
            }
        }
    }

    fun onToggleLinkAccount(item: GoalWithLinkedAccounts, accountWithBank: SavingAccountWithBank) {
        viewModelScope.launch {
            val account = accountWithBank.account
            val isCurrentlyLinked = account.goalId == item.goal.id
            val wasCompleted = item.goal.targetAmount > 0 && item.totalEffectiveAmount >= item.goal.targetAmount

            val updatedAccount = account.copy(
                goalId = if (isCurrentlyLinked) null else item.goal.id
            )
            accountRepository.updateAccount(updatedAccount)

            if (!isCurrentlyLinked && !wasCompleted && item.goal.targetAmount > 0) {
                val projectedTotal = item.totalEffectiveAmount + account.principalAmount
                if (projectedTotal >= item.goal.targetAmount) {
                    _celebrationGoalTitle.value = item.goal.title
                }
            }
        }
    }

    fun onDeleteGoal(goal: SavingGoal) {
        viewModelScope.launch {
            // Unlink any accounts referencing this goal
            allAccountsWithBank.value
                .filter { it.account.goalId == goal.id }
                .forEach { linked ->
                    accountRepository.updateAccount(linked.account.copy(goalId = null))
                }

            repository.deleteGoal(goal)
            logRepository.logActivity(
                ActivityLog(
                    type = ActivityType.GOAL_DELETED,
                    title = "Xóa mục tiêu",
                    description = "Đã xóa mục tiêu: ${goal.title}",
                    amount = goal.currentAmount
                )
            )
        }
    }
}
