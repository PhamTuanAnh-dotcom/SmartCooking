package com.example.smart_cooking.ui.evaluation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smart_cooking.databinding.FragmentAiEvaluationBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale

class AiEvaluationFragment : Fragment() {

    private var _binding: FragmentAiEvaluationBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AiEvaluationViewModel by viewModels()
    private lateinit var adapter: AiEvaluationAdapter

    // Tạo giao diện màn đánh giá AI
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiEvaluationBinding.inflate(inflater, container, false)
        return binding.root
    }

    // Khởi tạo danh sách, sự kiện và dữ liệu sau khi giao diện đã tạo
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeData()
    }

    // Dựng danh sách nhật ký đánh giá
    private fun setupRecyclerView() {
        adapter = AiEvaluationAdapter()
        binding.rvEvaluationLogs.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEvaluationLogs.adapter = adapter
    }

    // Gắn sự kiện cho nút chạy kiểm thử và nút xóa nhật ký
    private fun setupListeners() {
        binding.btnRunBenchmark.setOnClickListener {
            viewModel.runLiveBenchmarkSuite()
            Toast.makeText(requireContext(), "🚀 Đang chạy kiểm thử 4 kịch bản live benchmark...", Toast.LENGTH_SHORT).show()
        }

        binding.btnClearLogs.setOnClickListener {
            viewModel.clearAllLogs()
            Toast.makeText(requireContext(), "Đã xóa nhật ký đánh giá!", Toast.LENGTH_SHORT).show()
        }
    }

    // Theo dõi nhật ký, số liệu trung bình và trạng thái đang chạy
    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.logs.collectLatest { list ->
                adapter.submitList(list)
                binding.tvTotalLogsCount.text = "${list.size} lượt"
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.avgLatency.collectLatest { avgMs ->
                binding.tvAvgLatency.text = String.format(Locale.US, "%.0f ms", avgMs)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.avgMatchScore.collectLatest { avgScore ->
                binding.tvAvgMatchScore.text = String.format(Locale.US, "%.1f%%", avgScore)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isRunningBenchmark.collectLatest { running ->
                if (running) {
                    binding.progressBarBenchmark.visibility = View.VISIBLE
                    binding.btnRunBenchmark.isEnabled = false
                } else {
                    binding.progressBarBenchmark.visibility = View.GONE
                    binding.btnRunBenchmark.isEnabled = true
                }
            }
        }
    }

    // Giải phóng binding khi giao diện bị hủy
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
