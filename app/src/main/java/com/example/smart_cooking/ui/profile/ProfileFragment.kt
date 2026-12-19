package com.example.smart_cooking.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.local.session.SessionManager
import com.example.smart_cooking.data.repository.RecipeRepository
import com.example.smart_cooking.databinding.FragmentProfileBinding
import com.example.smart_cooking.ui.auth.LoginActivity
import com.example.smart_cooking.ui.recipe.RecipeAdapter
import com.example.smart_cooking.ui.recipe.RecipeDetailActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var recipeRepo: RecipeRepository
    private lateinit var adapter: RecipeAdapter

    // Image Picker from Phone Gallery
    private val getGalleryImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val imageUriString = uri.toString()
            sessionManager.updateAvatar(imageUriString)
            binding.ivProfilePhoto.setImageURI(uri)
            binding.ivProfilePhoto.visibility = View.VISIBLE
            binding.tvProfileAvatarEmoji.visibility = View.GONE
            Toast.makeText(requireContext(), "📸 Đã cập nhật ảnh đại diện từ thư viện!", Toast.LENGTH_SHORT).show()
        }
    }

    // Tạo giao diện tab Tài khoản
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    // Khởi tạo thông tin, danh sách và sự kiện sau khi giao diện đã tạo
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        val db = SmartCookingDatabase.getDatabase(requireContext().applicationContext)
        recipeRepo = RecipeRepository(db.recipeDao())

        bindUserInfo()
        setupRecyclerView()
        setupListeners()
        observeMyRecipes()
    }

    // Hiện thông tin người dùng đang đăng nhập
    private fun bindUserInfo() {
        binding.tvProfileFullName.text = sessionManager.getFullName()
        binding.tvProfileRoleEmail.text = "${sessionManager.getRole()} • ${sessionManager.getEmail()}"

        val avatarUriStr = sessionManager.getAvatar()
        if (avatarUriStr.startsWith("content://") || avatarUriStr.startsWith("file://")) {
            try {
                binding.ivProfilePhoto.setImageURI(Uri.parse(avatarUriStr))
                binding.ivProfilePhoto.visibility = View.VISIBLE
                binding.tvProfileAvatarEmoji.visibility = View.GONE
            } catch (e: Exception) {
                binding.tvProfileAvatarEmoji.text = "👨‍🍳"
            }
        } else {
            binding.tvProfileAvatarEmoji.text = avatarUriStr.ifBlank { "👨‍🍳" }
        }
    }

    // Dựng lưới công thức của tôi
    private fun setupRecyclerView() {
        adapter = RecipeAdapter(
            onItemClick = { recipe ->
                val intent = Intent(requireContext(), RecipeDetailActivity::class.java).apply {
                    putExtra("RECIPE_ID", recipe.id)
                }
                startActivity(intent)
            },
            onFavoriteClick = { recipe ->
                lifecycleScope.launch {
                    recipeRepo.toggleFavorite(recipe.id, recipe.isFavorite)
                }
            }
        )
        binding.rvMyRecipes.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvMyRecipes.adapter = adapter
    }

    // Gắn sự kiện cho nút đổi ảnh đại diện và nút đăng xuất
    private fun setupListeners() {
        binding.fabChangeAvatar.setOnClickListener {
            // Pick photo from phone gallery
            getGalleryImageLauncher.launch("image/*")
        }

        binding.btnLogout.setOnClickListener {
            sessionManager.logout()
            Toast.makeText(requireContext(), "Đã đăng xuất tài khoản!", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
        }
    }

    // Theo dõi và hiện các công thức do tôi đăng
    private fun observeMyRecipes() {
        val currentUserId = sessionManager.getUserId()
        viewLifecycleOwner.lifecycleScope.launch {
            recipeRepo.getRecipesByAuthor(currentUserId).collectLatest { list ->
                adapter.submitList(list)
            }
        }
    }

    // Giải phóng binding khi giao diện bị hủy
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
