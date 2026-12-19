package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.MealPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {

    // Lấy toàn bộ kế hoạch bữa ăn
    @Query("SELECT * FROM meal_plans ORDER BY id ASC")
    fun getAllMealPlans(): Flow<List<MealPlanEntity>>

    // Thêm một kế hoạch bữa ăn
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlan(plan: MealPlanEntity): Long

    // Xóa một kế hoạch bữa ăn
    @Delete
    suspend fun deleteMealPlan(plan: MealPlanEntity)

    // Xóa toàn bộ kế hoạch bữa ăn
    @Query("DELETE FROM meal_plans")
    suspend fun clearAllMealPlans()
}
