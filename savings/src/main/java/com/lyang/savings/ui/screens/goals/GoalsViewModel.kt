package com.lyang.savings.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyang.savings.data.local.entity.ActivityLog
import com.lyang.savings.data.local.entity.ActivityType
import com.lyang.savings.data.local.entity.SavingGoal
import com.lyang.savings.data.repository.ActivityLogRepository
import com.lyang.savings.data.repository.SavingGoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val repository: SavingGoalRepository,
    private val logRepository: ActivityLogRepository,
) : ViewModel() {

    val goals: StateFlow<List<SavingGoal>> = repository.getAllGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

    fun onContribute(goal: SavingGoal, amount: Double) {
        viewModelScope.launch {
            val updatedGoal = goal.copy(currentAmount = goal.currentAmount + amount)
            repository.insertGoal(updatedGoal)
            logRepository.logActivity(
                ActivityLog(
                    type = ActivityType.GOAL_CONTRIBUTED,
                    title = "Đóng góp mục tiêu",
                    description = "Đã tích lũy thêm vào ${goal.title}",
                    amount = amount
                )
            )
        }
    }

    fun onDeleteGoal(goal: SavingGoal) {
        viewModelScope.launch {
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
