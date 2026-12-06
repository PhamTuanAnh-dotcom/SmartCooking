package com.example.smart_cooking.ui.shopping

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smart_cooking.databinding.FragmentShoppingBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ShoppingFragment : Fragment() {

    private var _binding: FragmentShoppingBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ShoppingViewModel by viewModels()
    private lateinit var adapter: ShoppingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShoppingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = ShoppingAdapter(
            onToggleCheck = { item ->
                viewModel.toggleChecked(item)
            },
            onDelete = { item ->
                viewModel.deleteItem(item)
            }
        )
        binding.rvShopping.layoutManager = LinearLayoutManager(requireContext())
        binding.rvShopping.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnAddItem.setOnClickListener {
            val name = binding.etNewItemName.text.toString().trim()
            if (name.isNotBlank()) {
                viewModel.addItem(name)
                binding.etNewItemName.setText("")
            } else {
                Toast.makeText(requireContext(), "Vui lòng nhập tên nguyên liệu", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnClearCompleted.setOnClickListener {
            viewModel.clearCompleted()
            Toast.makeText(requireContext(), "Đã xóa các món đã mua!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.items.collectLatest { list ->
                adapter.submitList(list)

                val completedCount = list.count { it.isChecked }
                val totalCount = list.size
                val progressPercent = if (totalCount > 0) (completedCount * 100 / totalCount) else 0

                binding.tvShoppingProgressText.text = "🛒 Danh Sách Mua Sắm (Đã xong $completedCount/$totalCount)"
                binding.progressBarShopping.progress = progressPercent

                if (list.isEmpty()) {
                    binding.layoutShoppingEmpty.visibility = View.VISIBLE
                    binding.rvShopping.visibility = View.GONE
                } else {
                    binding.layoutShoppingEmpty.visibility = View.GONE
                    binding.rvShopping.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
