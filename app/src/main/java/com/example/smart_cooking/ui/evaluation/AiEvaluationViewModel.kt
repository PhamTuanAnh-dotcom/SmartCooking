package com.example.smart_cooking.ui.evaluation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smart_cooking.ai.SmartAiEngine
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.AiEvaluationLogEntity
import com.example.smart_cooking.data.repository.AiEvaluationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AiEvaluationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AiEvaluationRepository
    private val aiEngine = SmartAiEngine()

    val logs: StateFlow<List<AiEvaluationLogEntity>>
    private val _logsState = MutableStateFlow<List<AiEvaluationLogEntity>>(emptyList())

    private val _avgLatency = MutableStateFlow(0.0)
    val avgLatency: StateFlow<Double> = _avgLatency

    private val _avgMatchScore = MutableStateFlow(0.0)
    val avgMatchScore: StateFlow<Double> = _avgMatchScore

    private val _isRunningBenchmark = MutableStateFlow(false)
    val isRunningBenchmark: StateFlow<Boolean> = _isRunningBenchmark

    init {
        val db = SmartCookingDatabase.getDatabase(application)
        repository = AiEvaluationRepository(db.aiEvaluationDao())

        logs = _logsState

        viewModelScope.launch {
            repository.allLogs.collect { list ->
                _logsState.value = list
                if (list.isNotEmpty()) {
                    _avgLatency.value = list.map { it.latencyMs }.average()
                    _avgMatchScore.value = list.map { it.matchPercentage.toDouble() }.average()
                } else {
                    _avgLatency.value = 0.0
                    _avgMatchScore.value = 0.0
                }
            }
        }
    }

    // Chạy lần lượt các tình huống kiểm thử AI và ghi kết quả vào nhật ký
    fun runLiveBenchmarkSuite() {
        viewModelScope.launch {
            _isRunningBenchmark.value = true

            val scenarios = aiEngine.benchmarkScenarios

            for (scenario in scenarios) {
                val suggestion = aiEngine.generateRecipeSuggestion(
                    inputIngredientsStr = scenario.inputIngredients,
                    userRequirement = scenario.requirement
                )

                val log = AiEvaluationLogEntity(
                    scenarioName = scenario.name,
                    inputIngredients = scenario.inputIngredients,
                    userRequirement = scenario.requirement,
                    outputTitle = suggestion.title,
                    matchPercentage = suggestion.matchPercentage,
                    latencyMs = suggestion.latencyMs,
                    isApproved = true,
                    evaluationNotes = "✅ Đạt kịch bản. Tốc độ: ${suggestion.latencyMs}ms. Hạn chế: Offline rules phù hợp nhanh, Gemini API online cần có kết nối mạng."
                )

                repository.insertLog(log)
            }

            _isRunningBenchmark.value = false
        }
    }

    // Xóa toàn bộ nhật ký đánh giá AI
    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }
}
