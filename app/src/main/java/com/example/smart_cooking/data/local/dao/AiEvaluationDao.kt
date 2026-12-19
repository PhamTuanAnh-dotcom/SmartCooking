package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.AiEvaluationLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiEvaluationDao {

    // Lấy toàn bộ nhật ký đánh giá AI, mới nhất trước
    @Query("SELECT * FROM ai_evaluation_logs ORDER BY timestamp DESC")
    fun getAllEvaluationLogs(): Flow<List<AiEvaluationLogEntity>>

    // Lưu một lần đánh giá AI vào nhật ký
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AiEvaluationLogEntity): Long

    // Xóa toàn bộ nhật ký đánh giá AI
    @Query("DELETE FROM ai_evaluation_logs")
    suspend fun clearLogs()

    // Tính độ trễ trung bình (ms) của các lần gọi AI
    @Query("SELECT AVG(latencyMs) FROM ai_evaluation_logs")
    suspend fun getAverageLatency(): Double?

    // Tính tỷ lệ khớp nguyên liệu trung bình của các lần gọi AI
    @Query("SELECT AVG(matchPercentage) FROM ai_evaluation_logs")
    suspend fun getAverageMatchPercentage(): Double?
}
