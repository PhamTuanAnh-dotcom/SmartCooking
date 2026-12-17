package com.example.smart_cooking

import com.example.smart_cooking.ai.OfflineChatbot
import com.example.smart_cooking.data.local.entity.RecipeEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineChatbotTest {

    private fun recipe(id: Int, title: String, category: String, ingredients: String) = RecipeEntity(
        id = id, title = title, description = "", category = category,
        prepTimeMinutes = 5, cookTimeMinutes = 10,
        ingredients = ingredients, instructions = "Bước 1: Sơ chế.\nBước 2: Nấu."
    )

    private val eggs = recipe(1, "Trứng Chiên Cà Chua", "Món chính", "• 3 quả Trứng gà\n• 2 quả Cà chua")
    private val soup = recipe(2, "Canh Bí (Canh Mát)", "Món canh", "• 1 quả Bí đao\n• Đậu phụ")
    private val all = listOf(eggs, soup)

    private fun ask(message: String, focus: RecipeEntity? = null) = OfflineChatbot.reply(message, all, focus)

    @Test fun findsByIngredientInSentence() =
        assertEquals(listOf(1), ask("Tôi có trứng và cà chua thì nấu gì?").suggestedRecipeIds)

    @Test fun ignoresVietnameseUpperCase() =
        assertEquals(listOf(2), ask("đậu phụ").suggestedRecipeIds)

    @Test fun matchesWholeWordsOnly() =
        assertTrue(ask("cá").suggestedRecipeIds.isEmpty())

    @Test fun listsCategory() =
        assertEquals(listOf(2), ask("có món canh nào không").suggestedRecipeIds)

    @Test fun answersAboutNamedRecipe() =
        assertTrue(ask("canh bí nấu bao lâu").replyText.contains("15 phút"))

    @Test fun answersAboutFocusedRecipe() =
        assertTrue(ask("cách nấu thế nào", eggs).replyText.contains("Bước 2"))

    @Test fun answersWhatToBuyWithIngredients() =
        assertTrue(ask("cần mua gì", eggs).replyText.contains("2 quả Cà chua"))

    @Test fun refusesSubstitution() =
        assertTrue(ask("thay trứng bằng gì", eggs).replyText.contains("cần kết nối AI"))

    @Test fun splitsIngredientsWithoutConnector() =
        assertEquals(listOf(1), ask("trứng cà chua").suggestedRecipeIds)

    @Test fun ignoresQuantitiesAndUnits() =
        assertEquals(listOf(1), ask("tôi còn 2 quả trứng").suggestedRecipeIds)

    @Test fun ranksRecipeMatchingMoreIngredientsFirst() {
        val boiled = recipe(3, "Trứng Luộc", "Món chính", "• 2 quả Trứng gà")
        val reply = OfflineChatbot.reply("trứng cà chua", listOf(boiled, eggs), null)
        assertEquals(listOf(1, 3), reply.suggestedRecipeIds)
    }

    @Test fun findsIngredientsTypedWithoutAccents() =
        assertEquals(listOf(1), ask("trung ca chua").suggestedRecipeIds)

    @Test fun findsDWithoutAccents() =
        assertEquals(listOf(2), ask("dau phu").suggestedRecipeIds)

    @Test fun answersNamedRecipeWithoutAccents() =
        assertTrue(ask("canh bi nau bao lau").replyText.contains("15 phút"))

    @Test fun listsCategoryWithoutAccents() =
        assertEquals(listOf(2), ask("co mon canh nao khong").suggestedRecipeIds)}
