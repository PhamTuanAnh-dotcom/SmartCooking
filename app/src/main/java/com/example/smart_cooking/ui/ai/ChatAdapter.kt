package com.example.smart_cooking.ui.ai

import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val recipeToSave: RecipeEntity? = null
)

class ChatAdapter(
    private val messages: List<ChatMessage>,
    private val onSaveRecipeClick: (RecipeEntity) -> Unit
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_chat_message,
            parent,
            false
        )
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount(): Int = messages.size

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvChatMessageText: TextView = itemView.findViewById(R.id.tvChatMessageText)
        private val cardChatMessage: MaterialCardView = itemView.findViewById(R.id.cardChatMessage)
        private val layoutChatContainer: LinearLayout = itemView.findViewById(R.id.layoutChatContainer)
        private val btnSaveChatRecipe: MaterialButton = itemView.findViewById(R.id.btnSaveChatRecipe)

        fun bind(msg: ChatMessage) {
            tvChatMessageText.text = msg.text
            val layoutParams = cardChatMessage.layoutParams as LinearLayout.LayoutParams

            if (msg.isUser) {
                layoutChatContainer.gravity = Gravity.END
                cardChatMessage.setCardBackgroundColor(Color.parseColor("#DCFCE7"))
                tvChatMessageText.setTextColor(Color.parseColor("#15803D"))
                btnSaveChatRecipe.visibility = View.GONE
            } else {
                layoutChatContainer.gravity = Gravity.START
                cardChatMessage.setCardBackgroundColor(Color.parseColor("#F3E8FF"))
                tvChatMessageText.setTextColor(Color.parseColor("#6B21A8"))

                if (msg.recipeToSave != null) {
                    btnSaveChatRecipe.visibility = View.VISIBLE
                    btnSaveChatRecipe.setOnClickListener {
                        onSaveRecipeClick(msg.recipeToSave)
                    }
                } else {
                    btnSaveChatRecipe.visibility = View.GONE
                }
            }
            cardChatMessage.layoutParams = layoutParams
        }
    }
}
