package com.example.smart_cooking.ui.ai

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.smart_cooking.ai.AiRecipeSuggestion
import com.example.smart_cooking.databinding.FragmentAiSuggestBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AiSuggestFragment : Fragment() {

    private var _binding: FragmentAiSuggestBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AiSuggestViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiSuggestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnOpenAiChatbot.setOnClickListener {
            val intent = Intent(requireContext(), AiChatbotActivity::class.java)
            startActivity(intent)
        }

        binding.btnGenerateAi.setOnClickListener {
            val selectedChips = mutableListOf<String>()
            for (i in 0 until binding.chipGroupIngredients.childCount) {
                val chip = binding.chipGroupIngredients.getChildAt(i) as? Chip
                if (chip != null && chip.isChecked) {
                    selectedChips.add(chip.text.toString())
                }
            }

            val customIngredients = binding.etCustomIngredients.text.toString().trim()
            val requirement = binding.etRequirement.text.toString().trim()

            val allIngredients = (selectedChips + listOfNotNull(customIngredients.takeIf { it.isNotBlank() }))
                .joinToString(", ")

            viewModel.generateAiSuggestion(allIngredients, requirement)
        }

        binding.btnEditAiResult.setOnClickListener {
            val current = viewModel.aiResult.value ?: return@setOnClickListener
            EditAiRecipeDialog(requireContext(), current) { updated ->
                viewModel.updateCurrentAiResult(updated)
                Toast.makeText(requireContext(), "Đã cập nhật công thức AI!", Toast.LENGTH_SHORT).show()
            }.show()
        }

        binding.btnConfirmSaveAi.setOnClickListener {
            val current = viewModel.aiResult.value ?: return@setOnClickListener
            viewModel.saveAiRecipeToDatabase(current)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collectLatest { loading ->
                if (loading) {
                    binding.progressBarAi.visibility = View.VISIBLE
                    binding.btnGenerateAi.isEnabled = false
                } else {
                    binding.progressBarAi.visibility = View.GONE
                    binding.btnGenerateAi.isEnabled = true
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.aiResult.collectLatest { suggestion ->
                if (suggestion != null) {
                    bindAiResult(suggestion)
                    binding.cardAiResult.visibility = View.VISIBLE
                } else {
                    binding.cardAiResult.visibility = View.GONE
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.statusMessage.collectLatest { msg ->
                if (msg != null) {
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                    viewModel.clearStatusMessage()
                }
            }
        }
    }

    private fun bindAiResult(s: AiRecipeSuggestion) {
        binding.tvMatchScore.text = "🎯 Khớp ${s.matchPercentage}%"
        binding.tvResultRecipeTitle.text = s.title
        binding.tvResultDescription.text = s.description.replace("\\n", "\n")
        binding.tvResultPrepTime.text = "⏱️ ${s.prepTimeMinutes + s.cookTimeMinutes} phút"
        binding.tvResultCalories.text = "🔥 ${s.calories} kcal"
        binding.tvResultLatency.text = "⚡ ${s.latencyMs}ms"
        binding.tvResultIngredients.text = s.ingredients.replace("\\n", "\n")

        if (s.missingIngredients.isNotEmpty()) {
            binding.tvResultMissingTitle.visibility = View.VISIBLE
            binding.tvResultMissingIngredients.visibility = View.VISIBLE
            binding.tvResultMissingIngredients.text = s.missingIngredients.joinToString(", ").replace("\\n", "\n")
        } else {
            binding.tvResultMissingTitle.visibility = View.GONE
            binding.tvResultMissingIngredients.visibility = View.GONE
        }

        binding.tvResultInstructions.text = s.instructions.replace("\\n", "\n")
        binding.tvResultHealthTip.text = s.healthTip.replace("\\n", "\n")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
