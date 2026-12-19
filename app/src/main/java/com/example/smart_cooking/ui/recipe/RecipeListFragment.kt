package com.example.smart_cooking.ui.recipe

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.smart_cooking.R
import com.example.smart_cooking.databinding.FragmentRecipeListBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RecipeListFragment : Fragment() {

    private var _binding: FragmentRecipeListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var adapter: RecipeAdapter

    // Tạo giao diện tab Khám phá
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeListBinding.inflate(inflater, container, false)
        return binding.root
    }

    // Khởi tạo danh sách, bộ lọc, tìm kiếm và nút thêm món
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupCategoryChips()
        setupSearch()
        setupFab()
        observeData()
    }

    // Dựng lưới công thức 2 cột và xử lý bấm vào món, nút yêu thích
    private fun setupRecyclerView() {
        adapter = RecipeAdapter(
            onItemClick = { recipe ->
                val intent = Intent(requireContext(), RecipeDetailActivity::class.java).apply {
                    putExtra("RECIPE_ID", recipe.id)
                }
                startActivity(intent)
            },
            onFavoriteClick = { recipe ->
                viewModel.toggleFavorite(recipe)
            }
        )
        binding.rvRecipes.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvRecipes.adapter = adapter
    }

    // Lọc danh sách khi chọn danh mục
    private fun setupCategoryChips() {
        binding.chipGroupCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: R.id.chipAll
            val category = when (checkedId) {
                R.id.chipFavorite -> "Yêu thích"
                R.id.chipMain -> "Món chính"
                R.id.chipStir -> "Món xào"
                R.id.chipSoup -> "Món canh"
                R.id.chipDiet -> "Ăn kiêng"
                R.id.chipVegan -> "Món chay"
                R.id.chipDessert -> "Tráng miệng"
                else -> "Tất cả"
            }
            viewModel.setCategory(category)
        }
    }

    // Tìm kiếm khi người dùng gõ từ khóa
    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            // Không dùng: bắt buộc khai báo của TextWatcher
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            // Gửi từ khóa mới cho ViewModel để lọc lại
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            // Không dùng: bắt buộc khai báo của TextWatcher
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // Mở màn thêm công thức khi bấm nút "Thêm món"
    private fun setupFab() {
        binding.fabAddRecipe.setOnClickListener {
            val intent = Intent(requireContext(), AddEditRecipeActivity::class.java)
            startActivity(intent)
        }
    }

    // Theo dõi danh sách đã lọc: hiện số món hoặc màn trống
    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.recipes.collectLatest { list ->
                adapter.submitList(list)
                binding.tvRecipeCount.text = "Danh sách công thức (${list.size})"
                if (list.isEmpty()) {
                    binding.layoutEmpty.visibility = View.VISIBLE
                    binding.rvRecipes.visibility = View.GONE
                } else {
                    binding.layoutEmpty.visibility = View.GONE
                    binding.rvRecipes.visibility = View.VISIBLE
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
