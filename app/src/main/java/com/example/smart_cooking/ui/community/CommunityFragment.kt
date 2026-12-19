package com.example.smart_cooking.ui.community

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.CommentEntity
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.local.session.SessionManager
import com.example.smart_cooking.data.repository.CommunityRepository
import com.example.smart_cooking.databinding.FragmentCommunityBinding
import com.example.smart_cooking.ui.recipe.AddEditRecipeActivity
import com.example.smart_cooking.ui.recipe.RecipeDetailActivity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CommunityFragment : Fragment() {

    private var _binding: FragmentCommunityBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var communityRepo: CommunityRepository
    private lateinit var adapter: CommunityAdapter

    // Tạo giao diện tab Cộng đồng
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCommunityBinding.inflate(inflater, container, false)
        return binding.root
    }

    // Khởi tạo danh sách, sự kiện và dữ liệu sau khi giao diện đã tạo
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        val db = SmartCookingDatabase.getDatabase(requireContext().applicationContext)
        communityRepo = CommunityRepository(db.recipeDao(), db.commentDao(), db.likeDao())

        setupRecyclerView()
        setupListeners()
        observeData()
    }

    // Dựng danh sách bài đăng và xử lý thích, bình luận, xóa, mở chi tiết
    private fun setupRecyclerView() {
        val currentUserId = sessionManager.getUserId()
        val isUserAdmin = sessionManager.getRole() == "ADMIN"

        adapter = CommunityAdapter(
            currentUserId = currentUserId,
            isUserAdmin = isUserAdmin,
            onItemClick = { recipe ->
                val intent = Intent(requireContext(), RecipeDetailActivity::class.java).apply {
                    putExtra("RECIPE_ID", recipe.id)
                }
                startActivity(intent)
            },
            onLikeClick = { recipe ->
                lifecycleScope.launch {
                    val isLikedNow = communityRepo.toggleLike(recipe.id, currentUserId)
                    val statusMsg = if (isLikedNow) "❤️ Đã thả tim!" else "🤍 Đã bỏ thả tim"
                    Toast.makeText(requireContext(), statusMsg, Toast.LENGTH_SHORT).show()
                }
            },
            onCommentClick = { recipe ->
                showCommentsDialog(recipe)
            },
            onDeleteClick = { recipe ->
                lifecycleScope.launch {
                    val deleted = communityRepo.deleteRecipeIfAuthor(recipe, currentUserId, isUserAdmin)
                    if (deleted) {
                        Toast.makeText(requireContext(), "Đã xóa bài viết!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Bạn không có quyền xóa bài viết của người khác!", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
        binding.rvCommunityPosts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCommunityPosts.adapter = adapter
    }

    // Gắn sự kiện cho các nút của tab Cộng đồng
    private fun setupListeners() {
        binding.fabPostRecipe.setOnClickListener {
            val intent = Intent(requireContext(), AddEditRecipeActivity::class.java)
            startActivity(intent)
        }
    }

    // Theo dõi danh sách công thức công khai và hiển thị
    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            communityRepo.publicFeed.collectLatest { list ->
                adapter.submitList(list)
            }
        }
    }

    // Mở hộp thoại xem và viết bình luận cho một bài đăng
    private fun showCommentsDialog(recipe: RecipeEntity) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_comments, null)
        val rvCommentsList: RecyclerView = dialogView.findViewById(R.id.rvCommentsList)
        val etNewComment: EditText = dialogView.findViewById(R.id.etNewComment)
        val btnSendComment: MaterialButton = dialogView.findViewById(R.id.btnSendComment)

        val commentAdapter = CommentAdapter()
        rvCommentsList.layoutManager = LinearLayoutManager(requireContext())
        rvCommentsList.adapter = commentAdapter

        lifecycleScope.launch {
            communityRepo.getComments(recipe.id).collectLatest { comments ->
                commentAdapter.submitList(comments)
            }
        }

        val alertDialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        btnSendComment.setOnClickListener {
            val text = etNewComment.text.toString().trim()
            if (text.isNotBlank()) {
                val newComment = CommentEntity(
                    recipeId = recipe.id,
                    userName = sessionManager.getFullName(),
                    commentText = text
                )
                lifecycleScope.launch {
                    communityRepo.addComment(newComment)
                    etNewComment.setText("")
                    Toast.makeText(requireContext(), "Đã gửi bình luận!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        alertDialog.show()
    }

    // Giải phóng binding khi giao diện bị hủy
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
