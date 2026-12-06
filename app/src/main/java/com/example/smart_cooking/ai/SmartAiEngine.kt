
package com.example.smart_cooking.ai

import android.util.Log
import com.example.smart_cooking.data.local.entity.RecipeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import com.example.smart_cooking.BuildConfig

data class AiRecipeSuggestion(
    val title: String,
    val description: String,
    val category: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val calories: Int,
    val difficulty: String,
    val ingredients: String,
    val missingIngredients: List<String>,
    val instructions: String,
    val matchPercentage: Int,
    val healthTip: String,
    val latencyMs: Long,
    val iconEmoji: String = "🤖"
)

data class BenchmarkScenario(
    val name: String,
    val inputIngredients: String,
    val requirement: String,
    val expectedKeywords: List<String>
)

class SmartAiEngine {

    companion object {
        private const val TAG = "GEMINI_API"


        private val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY

        private const val GEMINI_MODEL = "gemini-3.5-flash-lite"

        private const val GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_MODEL:generateContent"
    }

    val benchmarkScenarios = listOf(
        BenchmarkScenario(
            name = "Tình huống 1: Nguyên liệu sẵn có tối thiểu",
            inputIngredients = "Trứng gà, Cà chua",
            requirement = "Món ăn đơn giản dưới 15 phút",
            expectedKeywords = listOf("Trứng", "Cà chua")
        ),
        BenchmarkScenario(
            name = "Tình huống 2: Chế độ ăn kiêng / Eat Clean",
            inputIngredients = "Ức gà, Xà lách, Dưa chuột",
            requirement = "Ít chất béo, giàu Protein dưới 300 kcal",
            expectedKeywords = listOf("Ức gà", "Salad")
        ),
        BenchmarkScenario(
            name = "Tình huống 3: Tủ lạnh hỗn hợp (Thịt & Hải sản)",
            inputIngredients = "Thịt ba chỉ, Tôm tươi, Hành tây",
            requirement = "Món mặn ăn với cơm tối",
            expectedKeywords = listOf("Thịt", "Tôm")
        ),
        BenchmarkScenario(
            name = "Tình huống 4: Món canh thanh mát ngày hè",
            inputIngredients = "Bắp cải, Thịt băm, Hành lá",
            requirement = "Món canh nhanh gọn",
            expectedKeywords = listOf("Canh", "Bắp cải")
        )
    )

    suspend fun generateRecipeSuggestion(
        inputIngredientsStr: String,
        userRequirement: String,
        existingRecipes: List<RecipeEntity> = emptyList()
    ): AiRecipeSuggestion {

        val startTime = System.currentTimeMillis()

        // 1. Thử gọi Gemini API trước
        val onlineSuggestion = tryFetchFromGemini(
            inputIngredientsStr,
            userRequirement
        )

        if (onlineSuggestion != null) {
            val totalLatency = System.currentTimeMillis() - startTime

            Log.d(TAG, "Sử dụng kết quả từ Gemini API")

            return onlineSuggestion.copy(
                latencyMs = totalLatency
            )
        }

        // 2. Nếu Gemini thất bại, sử dụng AI Offline
        Log.w(TAG, "Gemini thất bại. Chuyển sang AI Offline.")

        delay(250)

        val userIngredientsList = inputIngredientsStr
            .split(",", ";", "\n")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }

        val normalizedRequirement = userRequirement.lowercase()

        val hasEgg = userIngredientsList.any {
            it.contains("trứng") || it.contains("egg")
        }

        val hasTomato = userIngredientsList.any {
            it.contains("cà chua") || it.contains("tomato")
        }

        val hasPork = userIngredientsList.any {
            it.contains("lợn") ||
                    it.contains("heo") ||
                    it.contains("pork") ||
                    it.contains("ba chỉ")
        }

        val hasChicken = userIngredientsList.any {
            it.contains("gà") ||
                    it.contains("chicken") ||
                    it.contains("ức gà")
        }

        val hasShrimp = userIngredientsList.any {
            it.contains("tôm") || it.contains("shrimp")
        }

        val hasBeef = userIngredientsList.any {
            it.contains("bò") || it.contains("beef")
        }

        val isQuick =
            normalizedRequirement.contains("nhanh") ||
                    normalizedRequirement.contains("15") ||
                    normalizedRequirement.contains("bận")

        val isEatClean =
            normalizedRequirement.contains("eat clean") ||
                    normalizedRequirement.contains("ăn kiêng") ||
                    normalizedRequirement.contains("calo") ||
                    normalizedRequirement.contains("gym")

        val suggestion: AiRecipeSuggestion

        if (hasChicken || isEatClean) {

            suggestion = AiRecipeSuggestion(
                title = "Salad Ức Gà Sốt Sữa Chua Chanh Dây (Offline AI)",
                description = "Món ăn Eat Clean kết hợp ức gà giàu protein và rau xanh, phù hợp với chế độ ăn lành mạnh.",
                category = "Ăn kiêng",
                prepTimeMinutes = 8,
                cookTimeMinutes = 10,
                calories = 260,
                difficulty = "Dễ",
                ingredients = """
                    • 250g Ức gà tươi
                    • 100g Xà lách, dưa chuột
                    • 1 hũ Sữa chua không đường
                    • 1 quả Chanh dây
                    • Dầu olive, muối tiêu
                """.trimIndent(),
                missingIngredients = listOf(
                    "Sữa chua không đường",
                    "Chanh dây"
                ),
                instructions = """
                    Bước 1: Ức gà áp chảo chín tới với muối tiêu.
                    Bước 2: Trộn sữa chua với nước cốt chanh dây làm sốt.
                    Bước 3: Thái lát ức gà, xếp lên đĩa cùng rau xanh và rưới sốt.
                """.trimIndent(),
                matchPercentage = 88,
                healthTip = "Ức gà là nguồn protein tốt. Có thể thay mayonnaise bằng sữa chua không đường để giảm lượng chất béo.",
                latencyMs = 0,
                iconEmoji = "🥗"
            )

        } else if (hasEgg && hasTomato) {

            suggestion = AiRecipeSuggestion(
                title = "Súp Trứng Cà Chua Đậu Phụ (Offline AI)",
                description = "Món canh kết hợp vị chua thanh của cà chua và vị mềm béo của trứng gà.",
                category = "Món canh",
                prepTimeMinutes = 5,
                cookTimeMinutes = 8,
                calories = 180,
                difficulty = "Dễ",
                ingredients = """
                    • 3 quả Trứng gà
                    • 2 quả Cà chua chín
                    • 1 bìa Đậu phụ non
                    • Hành lá, cần tây
                    • Gia vị: Hạt nêm, nước mắm, tiêu
                """.trimIndent(),
                missingIngredients = listOf(
                    "Đậu phụ non",
                    "Cần tây"
                ),
                instructions = """
                    Bước 1: Đun sôi 600ml nước, xào nhẹ cà chua để tạo màu.
                    Bước 2: Cho đậu phụ non cắt khối vuông vào đun sôi 3 phút.
                    Bước 3: Đánh tan trứng, rưới đều vào nồi.
                    Bước 4: Nêm vừa vị và rắc hành lá, cần tây.
                """.trimIndent(),
                matchPercentage = 95,
                healthTip = "Cà chua cung cấp lycopene và trứng cung cấp protein cùng nhiều dưỡng chất.",
                latencyMs = 0,
                iconEmoji = "🍲"
            )

        } else if (hasPork || hasBeef) {

            suggestion = AiRecipeSuggestion(
                title = "Thịt Xào Sốt Tiêu Đen Hành Tây (Offline AI)",
                description = "Món xào đậm đà, thích hợp dùng trong bữa cơm gia đình.",
                category = "Món xào",
                prepTimeMinutes = 10,
                cookTimeMinutes = 12,
                calories = 360,
                difficulty = "Dễ",
                ingredients = """
                    • 350g Thịt lợn hoặc thịt bò
                    • 1 củ Hành tây
                    • 1 thìa Tiêu đen
                    • Tỏi, nước mắm, dầu hào, đường
                """.trimIndent(),
                missingIngredients = listOf(
                    "Hành tây",
                    "Tiêu đen"
                ),
                instructions = """
                    Bước 1: Thịt thái mỏng, ướp dầu hào và tỏi băm.
                    Bước 2: Làm nóng chảo, xào thịt đến khi chín.
                    Bước 3: Xào hành tây, cho thịt và tiêu đen vào đảo đều.
                """.trimIndent(),
                matchPercentage = 92,
                healthTip = "Nên ăn kèm rau xanh và hạn chế sử dụng quá nhiều dầu khi xào.",
                latencyMs = 0,
                iconEmoji = "🥩"
            )

        } else if (hasShrimp) {

            suggestion = AiRecipeSuggestion(
                title = "Tôm Rim Tỏi Ớt Chua Ngọt (Offline AI)",
                description = "Món tôm rim đậm đà với hương vị tỏi ớt và nước sốt chua ngọt.",
                category = "Món chính",
                prepTimeMinutes = 8,
                cookTimeMinutes = 10,
                calories = 240,
                difficulty = "Dễ",
                ingredients = """
                    • 300g Tôm tươi
                    • 3 tép Tỏi băm
                    • 1 quả Ớt
                    • Nước mắm, đường, chanh
                    • Hành lá
                """.trimIndent(),
                missingIngredients = listOf(
                    "Chanh tươi",
                    "Ớt"
                ),
                instructions = """
                    Bước 1: Tôm rửa sạch và cắt bỏ râu.
                    Bước 2: Phi thơm tỏi, cho tôm vào đảo săn.
                    Bước 3: Thêm hỗn hợp nước mắm, đường và chanh.
                    Bước 4: Rim lửa nhỏ đến khi nước sốt sánh lại.
                """.trimIndent(),
                matchPercentage = 90,
                healthTip = "Tôm cung cấp protein và nhiều khoáng chất. Nên chú ý lượng muối trong nước sốt.",
                latencyMs = 0,
                iconEmoji = "🍤"
            )

        } else {

            val mainIngredientName =
                if (userIngredientsList.isNotEmpty()) {
                    userIngredientsList.first().replaceFirstChar {
                        it.uppercase()
                    }
                } else {
                    "Nguyên Liệu Tổng Hợp"
                }

            suggestion = AiRecipeSuggestion(
                title = "Món Ngon Sáng Tạo Từ $mainIngredientName (Offline AI)",
                description = "Gợi ý công thức dựa trên nguyên liệu: $inputIngredientsStr và yêu cầu: $userRequirement.",
                category = if (isQuick) "Món nhanh" else "Món chính",
                prepTimeMinutes = 10,
                cookTimeMinutes = 15,
                calories = 310,
                difficulty = "Trung bình",
                ingredients = """
                    • Nguyên liệu chính: $inputIngredientsStr
                    • Gia vị: Nước mắm, hạt nêm, hành, tỏi, tiêu
                """.trimIndent(),
                missingIngredients = listOf(
                    "Tỏi băm",
                    "Hành khô"
                ),
                instructions = """
                    Bước 1: Sơ chế sạch nguyên liệu.
                    Bước 2: Phi thơm tỏi, cho nguyên liệu chính vào chế biến.
                    Bước 3: Nêm nếm gia vị theo yêu cầu.
                    Bước 4: Trình bày món ăn và thưởng thức khi còn nóng.
                """.trimIndent(),
                matchPercentage = 85,
                healthTip = "Bạn có thể thêm rau xanh để tăng chất xơ và cân bằng dinh dưỡng.",
                latencyMs = 0,
                iconEmoji = "✨"
            )
        }

        val totalLatency = System.currentTimeMillis() - startTime

        Log.d(TAG, "Đã sử dụng AI Offline")

        return suggestion.copy(
            latencyMs = totalLatency
        )
    }

    private suspend fun tryFetchFromGemini(
        ingredients: String,
        requirement: String
    ): AiRecipeSuggestion? = withContext(Dispatchers.IO) {

        var conn: HttpURLConnection? = null

        try {

            if (
                GEMINI_API_KEY.isBlank() ||
                GEMINI_API_KEY == "YOUR_NEW_GEMINI_API_KEY"
            ) {
                Log.e(TAG, "Bạn chưa cấu hình Gemini API Key")
                return@withContext null
            }

            val promptText = """
                Bạn là chuyên gia đầu bếp AI của ứng dụng Smart Cooking.

                Hãy tạo một công thức nấu ăn dựa trên:

                Nguyên liệu người dùng có:
                $ingredients

                Yêu cầu của người dùng:
                $requirement

                Yêu cầu:
                1. Công thức phải thực tế và có thể nấu được.
                2. Ưu tiên sử dụng nguyên liệu người dùng đang có.
                3. Liệt kê nguyên liệu còn thiếu.
                4. Hướng dẫn nấu từng bước rõ ràng.
                5. Thời gian nấu và chuẩn bị tính bằng phút.
                6. Calo là giá trị ước tính.
                7. Chỉ trả về JSON hợp lệ, không thêm Markdown.

                Cấu trúc JSON:
                {
                    "title": "Tên món ăn",
                    "description": "Mô tả món ăn",
                    "category": "Danh mục",
                    "prepTime": 10,
                    "cookTime": 15,
                    "calories": 300,
                    "difficulty": "Dễ",
                    "ingredients": "Danh sách nguyên liệu",
                    "missingIngredients": ["Nguyên liệu thiếu"],
                    "instructions": "Hướng dẫn nấu ăn",
                    "healthTip": "Mẹo dinh dưỡng"
                }
            """.trimIndent()

            val jsonPayload = JSONObject().apply {

                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().apply {
                            put(
                                "parts",
                                JSONArray().put(
                                    JSONObject().put(
                                        "text",
                                        promptText
                                    )
                                )
                            )
                        }
                    )
                )

                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("responseMimeType", "application/json")
                        put("temperature", 0.7)
                    }
                )
            }

            val url = URL(GEMINI_URL)

            conn = url.openConnection() as HttpURLConnection

            conn.requestMethod = "POST"
            conn.setRequestProperty(
                "Content-Type",
                "application/json"
            )
            conn.setRequestProperty(
                "x-goog-api-key",
                GEMINI_API_KEY
            )

            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.doOutput = true

            conn.outputStream.use { output ->
                output.write(
                    jsonPayload.toString().toByteArray(Charsets.UTF_8)
                )
                output.flush()
            }

            val responseCode = conn.responseCode

            if (responseCode != HttpURLConnection.HTTP_OK) {

                val errorBody = conn.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    ?: "Không có nội dung lỗi"

                Log.e(
                    TAG,
                    "HTTP $responseCode: $errorBody"
                )

                return@withContext null
            }

            val responseStr = conn.inputStream
                .bufferedReader()
                .use { it.readText() }

            val rootJson = JSONObject(responseStr)

            val candidates = rootJson.optJSONArray("candidates")

            if (candidates == null || candidates.length() == 0) {
                Log.e(TAG, "Gemini không trả về candidates")
                return@withContext null
            }

            val candidate = candidates.getJSONObject(0)

            val content = candidate.optJSONObject("content")
                ?: return@withContext null

            val parts = content.optJSONArray("parts")
                ?: return@withContext null

            if (parts.length() == 0) {
                Log.e(TAG, "Gemini trả về parts rỗng")
                return@withContext null
            }

            val textContent = parts
                .getJSONObject(0)
                .optString("text", "")

            if (textContent.isBlank()) {
                Log.e(TAG, "Gemini trả về nội dung rỗng")
                return@withContext null
            }

            // Làm sạch Markdown nếu Gemini trả về code fence
            val cleanJsonStr = textContent
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val parsedJson = JSONObject(cleanJsonStr)

            val missingArray = parsedJson.optJSONArray(
                "missingIngredients"
            )

            val missingList = mutableListOf<String>()

            if (missingArray != null) {
                for (i in 0 until missingArray.length()) {
                    missingList.add(
                        missingArray.optString(i)
                    )
                }
            }

            val suggestion = AiRecipeSuggestion(
                title = parsedJson.optString(
                    "title",
                    "Món ăn Gemini"
                ),
                description = parsedJson.optString(
                    "description",
                    "Công thức được tạo bởi Gemini AI"
                ),
                category = parsedJson.optString(
                    "category",
                    "Món chính"
                ),
                prepTimeMinutes = parsedJson.optInt(
                    "prepTime",
                    10
                ),
                cookTimeMinutes = parsedJson.optInt(
                    "cookTime",
                    15
                ),
                calories = parsedJson.optInt(
                    "calories",
                    300
                ),
                difficulty = parsedJson.optString(
                    "difficulty",
                    "Dễ"
                ),
                ingredients = parsedJson.optString(
                    "ingredients",
                    ingredients
                ),
                missingIngredients = missingList,
                instructions = parsedJson.optString(
                    "instructions",
                    "Chưa có hướng dẫn nấu ăn"
                ),
                matchPercentage = 95,
                healthTip = parsedJson.optString(
                    "healthTip",
                    "Đảm bảo vệ sinh an toàn thực phẩm"
                ),
                latencyMs = 0,
                iconEmoji = "🤖"
            )

            Log.d(TAG, "GEMINI API SUCCESS")

            return@withContext suggestion

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Lỗi khi gọi Gemini API: ${e.message}",
                e
            )

            return@withContext null

        } finally {
            conn?.disconnect()
        }
    }
    data class ChatbotReply(
        val replyText: String,
        val recipeToSave: RecipeEntity? = null
    )

    suspend fun chatWithAi(userMessage: String): ChatbotReply {
        return withContext(Dispatchers.IO) {

            var conn: HttpURLConnection? = null

            try {
                Log.d(TAG, "Chatbot bắt đầu gọi Gemini")
                if (GEMINI_API_KEY.isBlank()) {
                    Log.e(TAG, "Gemini API Key đang trống")
                    return@withContext ChatbotReply(
                        replyText = "API Key chưa được cấu hình."
                    )
                }
                val payload = JSONObject().apply {
                    put(
                        "contents",
                        JSONArray().put(
                            JSONObject().apply {
                                put(
                                    "parts",
                                    JSONArray().put(
                                        JSONObject().put(
                                            "text",
                                            """
                                        Bạn là trợ lý đầu bếp AI của Smart Cooking.
                                        Hãy trả lời bằng tiếng Việt, thân thiện,
                                        ngắn gọn và hữu ích.

                                        Câu hỏi người dùng: $userMessage
                                        """.trimIndent()
                                        )
                                    )
                                )
                            }
                        )
                    )
                }

                conn = URL(GEMINI_URL).openConnection() as HttpURLConnection

                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("x-goog-api-key", GEMINI_API_KEY)
                conn.connectTimeout = 15000
                conn.readTimeout = 30000
                conn.doOutput = true

                conn.outputStream.use { output ->
                    output.write(payload.toString().toByteArray(Charsets.UTF_8))
                }

                val responseCode = conn.responseCode

                Log.d(TAG, "Chatbot HTTP Status: $responseCode")

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    val error = conn.errorStream
                        ?.bufferedReader()
                        ?.use { it.readText() }

                    Log.e(TAG, "Chatbot API Error: $error")

                    return@withContext ChatbotReply(
                        replyText = "Xin lỗi, hiện tại tôi chưa thể kết nối với Gemini. Bạn hãy thử lại sau nhé!"
                    )
                }

                val response = conn.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val candidates = JSONObject(response)
                    .optJSONArray("candidates")

                if (candidates == null || candidates.length() == 0) {
                    Log.e(TAG, "Chatbot không nhận được candidates")

                    return@withContext ChatbotReply(
                        replyText = "Gemini chưa tạo được câu trả lời. Bạn thử hỏi lại nhé!"
                    )
                }

                val parts = candidates
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")

                val replyText = parts
                    .getJSONObject(0)
                    .optString("text", "")

                Log.d(TAG, "Chatbot Gemini SUCCESS")

                ChatbotReply(
                    replyText = replyText.ifBlank {
                        "Gemini chưa trả về nội dung."
                    }
                )

            } catch (e: Exception) {
                Log.e(TAG, "Chatbot Gemini Exception", e)

                ChatbotReply(
                    replyText = "Không thể kết nối AI lúc này. Vui lòng kiểm tra Internet và thử lại."
                )

            } finally {
                conn?.disconnect()
            }
        }
    }
}
