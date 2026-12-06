package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.AiEvaluationLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiEvaluationDao {

    @Query("SELECT * FROM ai_evaluation_logs ORDER BY timestamp DESC")
    fun getAllEvaluationLogs(): Flow<List<AiEvaluationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AiEvaluationLogEntity): Long

    @Query("DELETE FROM ai_evaluation_logs")
    suspend fun clearLogs()

    @Query("SELECT AVG(latencyMs) FROM ai_evaluation_logs")
    suspend fun getAverageLatency(): Double?

    @Query("SELECT AVG(matchPercentage) FROM ai_evaluation_logs")
    suspend fun getAverageMatchPercentage(): Double?
}
