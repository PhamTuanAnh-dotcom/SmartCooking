package com.example.smart_cooking

import com.example.smart_cooking.ai.OfflineChatbot
import com.example.smart_cooking.data.local.entity.RecipeEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineChatbotTest {

    // Tạo công thức giả để dùng trong test
    private fun recipe(id: Int, title: String, category: String, ingredients: String) = RecipeEntity(
        id = id, title = title, description = "", category = category,
        prepTimeMinutes = 5, cookTimeMinutes = 10,
        ingredients = ingredients, instructions = "Bước 1: Sơ chế.\nBước 2: Nấu."
    )

    private val eggs = recipe(1, "Trứng Chiên Cà Chua", "Món chính", "• 3 quả Trứng gà\n• 2 quả Cà chua")
    private val soup = recipe(2, "Canh Bí (Canh Mát)", "Món canh", "• 1 quả Bí đao\n• Đậu phụ")
    private val all = listOf(eggs, soup)

    // Hỏi chatbot offline với bộ món mẫu của test
    private fun ask(message: String, focus: RecipeEntity? = null) = OfflineChatbot.reply(message, all, focus)

    // Tìm được món khi nguyên liệu nằm trong cả câu hỏi
    @Test fun findsByIngredientInSentence() =
        assertEquals(listOf(1), ask("Tôi có trứng và cà chua thì nấu gì?").suggestedRecipeIds)

    // So khớp không phân biệt chữ hoa, chữ thường tiếng Việt
    @Test fun ignoresVietnameseUpperCase() =
        assertEquals(listOf(2), ask("đậu phụ").suggestedRecipeIds)

    // Chỉ khớp trọn từ: "cá" không được khớp với "cà"
    @Test fun matchesWholeWordsOnly() =
        assertTrue(ask("cá").suggestedRecipeIds.isEmpty())

    // Liệt kê được các món theo danh mục
    @Test fun listsCategory() =
        assertEquals(listOf(2), ask("có món canh nào không").suggestedRecipeIds)

    // Trả lời thời gian nấu khi hỏi theo tên món
    @Test fun answersAboutNamedRecipe() =
        assertTrue(ask("canh bí nấu bao lâu").replyText.contains("15 phút"))

    // Trả lời cách nấu của món đang xem
    @Test fun answersAboutFocusedRecipe() =
        assertTrue(ask("cách nấu thế nào", eggs).replyText.contains("Bước 2"))

    // Hỏi "cần mua gì" thì trả về danh sách nguyên liệu
    @Test fun answersWhatToBuyWithIngredients() =
        assertTrue(ask("cần mua gì", eggs).replyText.contains("2 quả Cà chua"))

    // Câu hỏi thay thế nguyên liệu thì báo cần kết nối AI
    @Test fun refusesSubstitution() =
        assertTrue(ask("thay trứng bằng gì", eggs).replyText.contains("cần kết nối AI"))

    // Tách được nhiều nguyên liệu gõ liền nhau không có từ nối
    @Test fun splitsIngredientsWithoutConnector() =
        assertEquals(listOf(1), ask("trứng cà chua").suggestedRecipeIds)

    // Bỏ qua số lượng và đơn vị khi tìm nguyên liệu
    @Test fun ignoresQuantitiesAndUnits() =
        assertEquals(listOf(1), ask("tôi còn 2 quả trứng").suggestedRecipeIds)

    // Món khớp nhiều nguyên liệu hơn được xếp lên trước
    @Test fun ranksRecipeMatchingMoreIngredientsFirst() {
        val boiled = recipe(3, "Trứng Luộc", "Món chính", "• 2 quả Trứng gà")
        val reply = OfflineChatbot.reply("trứng cà chua", listOf(boiled, eggs), null)
        assertEquals(listOf(1, 3), reply.suggestedRecipeIds)
    }

    // Tìm được món khi gõ nguyên liệu không dấu
    @Test fun findsIngredientsTypedWithoutAccents() =
        assertEquals(listOf(1), ask("trung ca chua").suggestedRecipeIds)

    // Gõ "d" không dấu vẫn khớp được chữ "đ"
    @Test fun findsDWithoutAccents() =
        assertEquals(listOf(2), ask("dau phu").suggestedRecipeIds)

    // Trả lời câu hỏi về món khi gõ không dấu
    @Test fun answersNamedRecipeWithoutAccents() =
        assertTrue(ask("canh bi nau bao lau").replyText.contains("15 phút"))

    // Liệt kê món theo danh mục khi gõ không dấu
    @Test fun listsCategoryWithoutAccents() =
        assertEquals(listOf(2), ask("co mon canh nao khong").suggestedRecipeIds)}
