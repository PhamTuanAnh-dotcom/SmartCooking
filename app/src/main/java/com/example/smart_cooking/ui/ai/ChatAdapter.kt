package com.example.smart_cooking.ui.ai

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.shape.ShapeAppearanceModel

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val recipeToSave: RecipeEntity? = null,
    val suggestedRecipes: List<RecipeEntity> = emptyList(),
    // Đánh dấu đã bấm để không lưu trùng
    var isRecipeSaved: Boolean = false
)

class ChatAdapter(
    private val messages: List<ChatMessage>,
    private val onSaveRecipeClick: (ChatMessage) -> Unit,
    private val onOpenRecipeClick: (RecipeEntity) -> Unit
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    // Tạo ô hiển thị một tin nhắn
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_chat_message,
            parent,
            false
        )
        return ChatViewHolder(view)
    }

    // Gắn tin nhắn vào ô ở vị trí tương ứng
    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    // Số tin nhắn trong khung chat
    override fun getItemCount(): Int = messages.size

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvChatMessageText: TextView = itemView.findViewById(R.id.tvChatMessageText)
        private val cardChatMessage: MaterialCardView = itemView.findViewById(R.id.cardChatMessage)
        private val layoutChatContainer: LinearLayout = itemView.findViewById(R.id.layoutChatContainer)
        private val btnSaveChatRecipe: MaterialButton = itemView.findViewById(R.id.btnSaveChatRecipe)
        private val layoutSuggestedRecipes: LinearLayout = itemView.findViewById(R.id.layoutSuggestedRecipes)
        private val ivBotAvatar: ImageView = itemView.findViewById(R.id.ivBotAvatar)

        // Vẽ bong bóng chat theo người gửi, kèm nút lưu công thức và các món gợi ý
        fun bind(msg: ChatMessage) {
            tvChatMessageText.text = msg.text
            val context = itemView.context
            val density = context.resources.displayMetrics.density
            val round = 20 * density
            val tail = 6 * density
            val wideGap = (40 * density).toInt()

            // Bong bóng có một góc nhọn hướng về phía người gửi
            val params = cardChatMessage.layoutParams as ViewGroup.MarginLayoutParams
            if (msg.isUser) {
                layoutChatContainer.gravity = Gravity.END or Gravity.BOTTOM
                ivBotAvatar.visibility = View.GONE
                params.marginStart = wideGap
                params.marginEnd = 0
                cardChatMessage.setCardBackgroundColor(ContextCompat.getColor(context, R.color.primary))
                tvChatMessageText.setTextColor(ContextCompat.getColor(context, R.color.white))
                cardChatMessage.shapeAppearanceModel = ShapeAppearanceModel.builder()
                    .setAllCornerSizes(round)
                    .setBottomRightCornerSize(tail)
                    .build()
            } else {
                layoutChatContainer.gravity = Gravity.START or Gravity.BOTTOM
                ivBotAvatar.visibility = View.VISIBLE
                params.marginStart = 0
                params.marginEnd = wideGap
                cardChatMessage.setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
                tvChatMessageText.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                cardChatMessage.shapeAppearanceModel = ShapeAppearanceModel.builder()
                    .setAllCornerSizes(round)
                    .setBottomLeftCornerSize(tail)
                    .build()
            }
            cardChatMessage.layoutParams = params

            // ViewHolder được tái sử dụng nên phải đặt lại trạng thái mọi nút
            val recipe = msg.recipeToSave
            btnSaveChatRecipe.visibility = if (recipe != null) View.VISIBLE else View.GONE
            if (recipe != null) {
                btnSaveChatRecipe.isEnabled = !msg.isRecipeSaved
                btnSaveChatRecipe.text =
                    if (msg.isRecipeSaved) "✅ Đã lưu công thức" else "💾 Lưu công thức: ${recipe.title}"
                btnSaveChatRecipe.setOnClickListener { onSaveRecipeClick(msg) }
            }

            layoutSuggestedRecipes.removeAllViews()
            msg.suggestedRecipes.forEach { suggested ->
                val button = MaterialButton(
                    itemView.context,
                    null,
                    com.google.android.material.R.attr.materialButtonOutlinedStyle
                ).apply {
                    text = "📖 ${suggested.title}"
                    isAllCaps = false
                    textSize = 12f
                    setOnClickListener { onOpenRecipeClick(suggested) }
                }
                layoutSuggestedRecipes.addView(button)
            }
        }
    }
}
