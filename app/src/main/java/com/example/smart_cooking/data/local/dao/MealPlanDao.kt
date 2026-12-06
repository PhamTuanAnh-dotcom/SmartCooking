package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.MealPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {

    @Query("SELECT * FROM meal_plans ORDER BY id ASC")
    fun getAllMealPlans(): Flow<List<MealPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlan(plan: MealPlanEntity): Long

    @Delete
    suspend fun deleteMealPlan(plan: MealPlanEntity)

    @Query("DELETE FROM meal_plans")
    suspend fun clearAllMealPlans()
}
