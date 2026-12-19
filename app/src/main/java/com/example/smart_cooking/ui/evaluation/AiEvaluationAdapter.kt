package com.example.smart_cooking.ui.evaluation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.data.local.entity.AiEvaluationLogEntity
import com.example.smart_cooking.databinding.ItemAiEvaluationLogBinding

class AiEvaluationAdapter : ListAdapter<AiEvaluationLogEntity, AiEvaluationAdapter.LogViewHolder>(DiffCallback) {

    // Tạo ô hiển thị một lần đánh giá AI
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemAiEvaluationLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogViewHolder(binding)
    }

    // Gắn nhật ký đánh giá vào ô ở vị trí tương ứng
    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LogViewHolder(private val binding: ItemAiEvaluationLogBinding) :
        RecyclerView.ViewHolder(binding.root) {

        // Hiện kết quả một lần đánh giá: tình huống, món tạo ra, tỷ lệ khớp, độ trễ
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
            // So sánh hai bản ghi có phải cùng một lần đánh giá không
            override fun areItemsTheSame(oldItem: AiEvaluationLogEntity, newItem: AiEvaluationLogEntity): Boolean {
                return oldItem.id == newItem.id
            }

            // So sánh nội dung hai bản ghi để biết có cần vẽ lại ô không
            override fun areContentsTheSame(oldItem: AiEvaluationLogEntity, newItem: AiEvaluationLogEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
