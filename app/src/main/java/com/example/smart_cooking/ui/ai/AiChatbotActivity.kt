package com.example.smart_cooking.ui.ai

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.ai.SmartAiEngine
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.local.session.SessionManager
import com.example.smart_cooking.data.repository.RecipeRepository
import com.example.smart_cooking.ui.recipe.RecipeDetailActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AiChatbotActivity : AppCompatActivity() {

    private val messages = mutableListOf<ChatMessage>()
    // Chỉ gồm các lượt hỏi đáp thành công, dùng làm ngữ cảnh gửi cho AI
    private val history = mutableListOf<SmartAiEngine.ChatTurn>()
    private lateinit var adapter: ChatAdapter
    private lateinit var rvChatMessages: RecyclerView
    private val aiEngine = SmartAiEngine()

    private lateinit var sessionManager: SessionManager
    private lateinit var recipeRepo: RecipeRepository
    private var focusRecipeId = -1

    // Dựng màn chatbot: danh sách tin nhắn, ô nhập và nút gửi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_chatbot)

        val db = SmartCookingDatabase.getDatabase(applicationContext)
        recipeRepo = RecipeRepository(db.recipeDao())
        sessionManager = SessionManager(applicationContext)
        focusRecipeId = intent.getIntExtra("RECIPE_ID", -1)

        val toolbarChatbot: MaterialToolbar = findViewById(R.id.toolbarChatbot)
        val etChatMessage: EditText = findViewById(R.id.etChatMessage)
        val btnSendChat: MaterialButton = findViewById(R.id.btnSendChat)
        rvChatMessages = findViewById(R.id.rvChatMessages)

        toolbarChatbot.setNavigationOnClickListener {
            finish()
        }

        adapter = ChatAdapter(
            messages = messages,
            onSaveRecipeClick = ::saveRecipe,
            onOpenRecipeClick = { recipe ->
                startActivity(
                    Intent(this, RecipeDetailActivity::class.java).putExtra("RECIPE_ID", recipe.id)
                )
            }
        )
        rvChatMessages.layoutManager = LinearLayoutManager(this)
        rvChatMessages.adapter = adapter

        showWelcomeMessage()

        btnSendChat.setOnClickListener {
            val userText = etChatMessage.text.toString().trim()
            if (userText.isNotBlank()) {
                etChatMessage.setText("")
                btnSendChat.isEnabled = false
                addMessage(ChatMessage(text = userText, isUser = true))
                addMessage(ChatMessage(text = "✍️ Đầu bếp AI đang soạn câu trả lời…", isUser = false))

                lifecycleScope.launch {
                    try {
                        sendToAi(userText)
                    } finally {
                        btnSendChat.isEnabled = true
                    }
                }
            }
        }
    }

    // Hiện lời chào đầu tiên của đầu bếp AI
    private fun showWelcomeMessage() {
        lifecycleScope.launch {
            val focusRecipe = recipeRepo.getRecipeById(focusRecipeId)
            val text = if (focusRecipe != null) {
                "👨‍🍳 Bạn đang xem món \"${focusRecipe.title}\". Bạn muốn hỏi về thay thế nguyên liệu, đổi khẩu phần hay cách nấu?"
            } else {
                "👨‍🍳 Xin chào bạn! Tôi là Trợ lý Đầu bếp AI Smart Cooking. Hôm nay bạn muốn ăn gì, cần tư vấn công thức hay thay thế nguyên liệu nào?"
            }
            // Chèn lên đầu để không bị xếp sau câu hỏi nếu người dùng gửi rất nhanh
            messages.add(0, ChatMessage(text = text, isUser = false))
            adapter.notifyItemInserted(0)
        }
    }

    // Gửi câu hỏi cho AI kèm lịch sử chat và món trong app, rồi hiện câu trả lời
    private suspend fun sendToAi(userText: String) {
        val userId = sessionManager.getUserId()
        val appRecipes = recipeRepo.allRecipes.first()
            .filter { it.isPublic || it.authorId == userId }
        val focusRecipe = recipeRepo.getRecipeById(focusRecipeId)

        val reply = aiEngine.chatWithAi(userText, history.toList(), appRecipes, focusRecipe)
        val suggested = reply.suggestedRecipeIds.mapNotNull { id -> appRecipes.find { it.id == id } }

        // Bỏ dòng "đang soạn"
        val typingIndex = messages.lastIndex
        messages.removeAt(typingIndex)
        adapter.notifyItemRemoved(typingIndex)

        addMessage(
            ChatMessage(
                text = reply.replyText,
                isUser = false,
                recipeToSave = reply.recipeToSave,
                suggestedRecipes = suggested
            )
        )

        history.add(SmartAiEngine.ChatTurn(isUser = true, text = userText))
        // Kèm công thức vào ngữ cảnh để hiểu các câu như "món đó nấu bao lâu?"
        val recipeContext = reply.recipeToSave?.let {
            "\nCông thức đã đưa ra: ${it.title}\n${it.ingredients}\n${it.instructions}"
        }.orEmpty()
        history.add(SmartAiEngine.ChatTurn(isUser = false, text = reply.replyText + recipeContext))
    }

    // Thêm một tin nhắn vào danh sách và cuộn xuống cuối
    private fun addMessage(message: ChatMessage) {
        messages.add(message)
        adapter.notifyItemInserted(messages.lastIndex)
        rvChatMessages.smoothScrollToPosition(messages.lastIndex)
    }

    // Lưu công thức AI đưa ra thành công thức riêng của người dùng
    private fun saveRecipe(message: ChatMessage) {
        val recipe: RecipeEntity = message.recipeToSave ?: return
        if (message.isRecipeSaved) return
        message.isRecipeSaved = true
        adapter.notifyItemChanged(messages.indexOf(message))

        val avatar = sessionManager.getAvatar()
        val isPhoto = avatar.startsWith("content://") || avatar.startsWith("file://")

        lifecycleScope.launch {
            recipeRepo.insertRecipe(
                recipe.copy(
                    authorId = sessionManager.getUserId(),
                    authorName = sessionManager.getFullName(),
                    authorAvatar = if (isPhoto) "👨‍🍳" else avatar,
                    // Lưu cho riêng mình, không tự đăng lên cộng đồng
                    isPublic = false
                )
            )
            Toast.makeText(this@AiChatbotActivity, "✅ Đã lưu công thức '${recipe.title}'!", Toast.LENGTH_LONG).show()
        }
    }
}
