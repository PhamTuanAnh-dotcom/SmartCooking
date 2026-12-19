package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.AiEvaluationDao
import com.example.smart_cooking.data.local.entity.AiEvaluationLogEntity
import kotlinx.coroutines.flow.Flow

class AiEvaluationRepository(private val aiEvaluationDao: AiEvaluationDao) {

    val allLogs: Flow<List<AiEvaluationLogEntity>> = aiEvaluationDao.getAllEvaluationLogs()

    // Lưu một lần đánh giá AI
    suspend fun insertLog(log: AiEvaluationLogEntity): Long {
        return aiEvaluationDao.insertLog(log)
    }

    // Xóa toàn bộ nhật ký đánh giá AI
    suspend fun clearLogs() {
        aiEvaluationDao.clearLogs()
    }

    // Lấy độ trễ trung bình, trả 0 nếu chưa có dữ liệu
    suspend fun getAverageLatency(): Double {
        return aiEvaluationDao.getAverageLatency() ?: 0.0
    }

    // Lấy tỷ lệ khớp trung bình, trả 0 nếu chưa có dữ liệu
    suspend fun getAverageMatchPercentage(): Double {
        return aiEvaluationDao.getAverageMatchPercentage() ?: 0.0
    }
}
