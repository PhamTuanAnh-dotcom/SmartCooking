package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.MealPlanDao
import com.example.smart_cooking.data.local.entity.MealPlanEntity
import kotlinx.coroutines.flow.Flow

class MealPlanRepository(private val mealPlanDao: MealPlanDao) {

    val allMealPlans: Flow<List<MealPlanEntity>> = mealPlanDao.getAllMealPlans()

    suspend fun addMealPlan(plan: MealPlanEntity): Long {
        return mealPlanDao.insertMealPlan(plan)
    }

    suspend fun deleteMealPlan(plan: MealPlanEntity) {
        mealPlanDao.deleteMealPlan(plan)
    }

    suspend fun clearAll() {
        mealPlanDao.clearAllMealPlans()
    }
}
