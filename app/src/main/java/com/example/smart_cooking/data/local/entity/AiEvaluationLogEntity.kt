package com.example.smart_cooking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_evaluation_logs")
data class AiEvaluationLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val scenarioName: String,
    val inputIngredients: String,
    val userRequirement: String,
    val outputTitle: String,
    val matchPercentage: Int,
    val latencyMs: Long,
    val isApproved: Boolean = true,
    val evaluationNotes: String,
    val timestamp: Long = System.currentTimeMillis()
)
