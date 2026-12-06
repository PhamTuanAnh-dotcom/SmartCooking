package com.example.smart_cooking.ui.ai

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
import com.example.smart_cooking.data.repository.RecipeRepository
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class AiChatbotActivity : AppCompatActivity() {

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private val aiEngine = SmartAiEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_chatbot)

        val db = SmartCookingDatabase.getDatabase(applicationContext)
        val recipeRepo = RecipeRepository(db.recipeDao())

        val toolbarChatbot: MaterialToolbar = findViewById(R.id.toolbarChatbot)
        val rvChatMessages: RecyclerView = findViewById(R.id.rvChatMessages)
        val etChatMessage: EditText = findViewById(R.id.etChatMessage)
        val btnSendChat: MaterialButton = findViewById(R.id.btnSendChat)

        toolbarChatbot.setNavigationOnClickListener {
            finish()
        }

        adapter = ChatAdapter(
            messages = messages,
            onSaveRecipeClick = { recipe ->
                lifecycleScope.launch {
                    recipeRepo.insertRecipe(recipe)
                    Toast.makeText(this@AiChatbotActivity, "✅ Đã lưu công thức '${recipe.title}' vào Room DB!", Toast.LENGTH_LONG).show()
                }
            }
        )
        rvChatMessages.layoutManager = LinearLayoutManager(this)
        rvChatMessages.adapter = adapter

        // Initial AI Welcome Message
        messages.add(
            ChatMessage(
                text = "👨‍🍳 Xin chào bạn! Tôi là Trợ lý Đầu bếp AI Smart Cooking. Hôm nay bạn muốn ăn gì, cần tư vấn công thức hay thay thế nguyên liệu nào?",
                isUser = false
            )
        )
        adapter.notifyItemInserted(messages.size - 1)

        btnSendChat.setOnClickListener {
            val userText = etChatMessage.text.toString().trim()
            if (userText.isNotBlank()) {
                messages.add(ChatMessage(text = userText, isUser = true))
                adapter.notifyItemInserted(messages.size - 1)
                rvChatMessages.smoothScrollToPosition(messages.size - 1)
                etChatMessage.setText("")

                lifecycleScope.launch {
                    // Call Conversational Chatbot Engine
                    val reply = aiEngine.chatWithAi(userText)

                    messages.add(
                        ChatMessage(
                            text = reply.replyText,
                            isUser = false,
                            recipeToSave = reply.recipeToSave
                        )
                    )
                    adapter.notifyItemInserted(messages.size - 1)
                    rvChatMessages.smoothScrollToPosition(messages.size - 1)
                }
            }
        }
    }
}
