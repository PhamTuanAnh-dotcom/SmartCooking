package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.AiEvaluationDao
import com.example.smart_cooking.data.local.entity.AiEvaluationLogEntity
import kotlinx.coroutines.flow.Flow

class AiEvaluationRepository(private val aiEvaluationDao: AiEvaluationDao) {

    val allLogs: Flow<List<AiEvaluationLogEntity>> = aiEvaluationDao.getAllEvaluationLogs()

    suspend fun insertLog(log: AiEvaluationLogEntity): Long {
        return aiEvaluationDao.insertLog(log)
    }

    suspend fun clearLogs() {
        aiEvaluationDao.clearLogs()
    }

    suspend fun getAverageLatency(): Double {
        return aiEvaluationDao.getAverageLatency() ?: 0.0
    }

    suspend fun getAverageMatchPercentage(): Double {
        return aiEvaluationDao.getAverageMatchPercentage() ?: 0.0
    }
}
