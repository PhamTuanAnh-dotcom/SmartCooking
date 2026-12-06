package com.example.smart_cooking.ui.evaluation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.data.local.entity.AiEvaluationLogEntity
import com.example.smart_cooking.databinding.ItemAiEvaluationLogBinding

class AiEvaluationAdapter : ListAdapter<AiEvaluationLogEntity, AiEvaluationAdapter.LogViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemAiEvaluationLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LogViewHolder(private val binding: ItemAiEvaluationLogBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(log: AiEvaluationLogEntity) {
            binding.tvScenarioName.text = log.scenarioName
            binding.tvLogLatency.text = "⚡ ${log.latencyMs} ms"
            binding.tvLogInput.text = "📥 Đầu vào: ${log.inputIngredients} | Yêu cầu: ${log.userRequirement}"
            binding.tvLogOutput.text = "📤 Đầu ra AI: ${log.outputTitle}"
            binding.tvLogMatchScore.text = "🎯 Khớp ${log.matchPercentage}%"

            if (log.isApproved) {
                binding.tvLogStatus.text = "✅ ĐẠT YÊU CẦU"
            } else {
                binding.tvLogStatus.text = "❌ CHƯA ĐẠT"
            }

            binding.tvLogNotes.text = "📝 Đánh giá & Hạn chế: ${log.evaluationNotes}"
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<AiEvaluationLogEntity>() {
            override fun areItemsTheSame(oldItem: AiEvaluationLogEntity, newItem: AiEvaluationLogEntity): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: AiEvaluationLogEntity, newItem: AiEvaluationLogEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
