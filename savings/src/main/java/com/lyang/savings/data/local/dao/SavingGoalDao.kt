package com.lyang.savings.data.local.dao

import androidx.room.*
import com.lyang.savings.data.local.entity.SavingGoal
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingGoalDao {
    @Query("SELECT * FROM saving_goals ORDER BY createdAt DESC")
    fun getAllGoals(): Flow<List<SavingGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingGoal)

    @Delete
    suspend fun deleteGoal(goal: SavingGoal)
}
