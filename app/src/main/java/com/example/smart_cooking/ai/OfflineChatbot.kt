package com.example.smart_cooking.ai

import com.example.smart_cooking.data.local.entity.RecipeEntity
import java.text.Normalizer

//d
object OfflineChatbot {

    private const val PREFIX = "📴 Chế độ offline\n"

    private val STOP_WORDS = setOf(
        "tôi", "mình", "bạn", "có", "còn", "thì", "là", "và", "với", "hay", "hoặc", "nấu", "làm",
        "gì", "nào", "món", "ăn", "một", "vài", "ít", "các", "những", "công", "thức", "về", "từ",
        "cho", "của", "giúp", "đang", "muốn", "nên", "gợi", "ý", "tìm", "kiếm", "xin", "chào",
        "được", "không", "ko", "nhà", "trong", "tủ", "lạnh", "nhé", "ạ", "đi", "ra", "thế",
        "sao", "cách", "bao", "nhiêu", "lâu", "này", "đó", "biết", "hỏi"
    )

    // Đơn vị đo lường: "2 quả trứng" chỉ giữ lại "trứng"
    private val UNIT_WORDS = setOf(
        "quả", "trái", "g", "gr", "gram", "kg", "ml", "l", "lít", "muỗng", "thìa", "củ", "tép",
        "miếng", "lát", "chén", "bát", "hộp", "gói", "nhánh", "bìa"
    )

    // Bỏ dấu thì trùng với nguyên liệu thật (cua, cháo, tim, đỗ), nên không coi là từ đệm
    private val PLAIN_COLLISIONS = setOf("cua", "chao", "tim", "do")

    private val PLAIN_IGNORED = (STOP_WORDS + UNIT_WORDS).map(::stripAccents).toSet() - PLAIN_COLLISIONS
    private val ACCENTED_IGNORED = STOP_WORDS + UNIT_WORDS

    private val CATEGORIES = mapOf(
        "món canh" to "Món canh",
        "món xào" to "Món xào",
        "món chính" to "Món chính",
        "ăn kiêng" to "Ăn kiêng"
    )

    /**
     * Câu hỏi đã chuẩn hóa. Nếu người dùng gõ không dấu thì mọi phép so khớp
     * (câu hỏi, tên món, nguyên liệu) đều được bỏ dấu để so cho đều.
     */
    private class Query(message: String) {
        private val normalized = normalize(message)
        val plain = normalized == stripAccents(normalized)
        val text = normalized

        // Chuẩn hóa một chuỗi theo cùng kiểu với câu hỏi (bỏ dấu nếu câu hỏi gõ không dấu)
        fun fold(value: String): String = normalize(value).let { if (plain) stripAccents(it) else it }

        // Kiểm tra câu hỏi có chứa một trong các cụm từ cho trước không
        // fold() đệm khoảng trắng hai đầu nên chỉ khớp trọn từ
        fun has(vararg phrases: String): Boolean =
            phrases.map(::fold).any { it.isNotBlank() && text.contains(it) }

        // Kiểm tra một từ có phải từ bỏ qua khi tìm nguyên liệu không (số, đơn vị, từ nối)
        fun ignored(word: String): Boolean =
            word.all { it.isDigit() } || word in (if (plain) PLAIN_IGNORED else ACCENTED_IGNORED)
    }

    // Trả lời câu hỏi khi không gọi được Gemini, dựa trên luật và công thức có sẵn
    fun reply(
        message: String,
        recipes: List<RecipeEntity>,
        focusRecipe: RecipeEntity? = null
    ): SmartAiEngine.ChatbotReply {
        val query = Query(message)

        if (query.has("thay thế", "thay bằng", "thay")) {
            return answer("Gợi ý thay thế nguyên liệu cần kết nối AI. Bạn thử lại khi có mạng nhé.")
        }

        // Món được nhắc tên trong câu hỏi được ưu tiên hơn món đang xem
        val namedRecipe = recipes
            .filter { query.has(shortTitle(it)) }
            .maxByOrNull { shortTitle(it).length }
        val target = namedRecipe ?: focusRecipe

        if (target != null) {
            describe(query, target)?.let { return it }
        }
        if (namedRecipe != null) {
            return answer("Tôi tìm thấy món này trong ứng dụng:", listOf(namedRecipe))
        }

        if (query.has("yêu thích")) {
            return list("Các món bạn đã yêu thích:", "Bạn chưa đánh dấu yêu thích món nào.",
                recipes.filter { it.isFavorite })
        }

        CATEGORIES.entries.firstOrNull { query.has(it.key) }?.let { (_, category) ->
            return list("Các món thuộc nhóm $category:", "Chưa có món nào thuộc nhóm $category.",
                recipes.filter { it.category.equals(category, ignoreCase = true) })
        }

        val keywords = keywords(query)
        if (keywords.isNotEmpty()) {
            val found = recipes
                .map { recipe ->
                    val content = query.fold("${recipe.title} ${recipe.ingredients}")
                    recipe to keywords.sumOf { matchedWords(it, content) }
                }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
                .map { it.first }
            if (found.isNotEmpty()) {
                return list("Món phù hợp với \"${keywords.joinToString(", ")}\":", "", found)
            }
        }

        return answer(
            "Tôi chưa tìm thấy dữ liệu phù hợp. Khi offline bạn có thể hỏi:\n" +
                "• Tên nguyên liệu, ví dụ \"trứng và cà chua\"\n" +
                "• \"món canh\", \"món yêu thích\"\n" +
                "• Nguyên liệu, cách nấu, thời gian, calo của một món"
        )
    }

    /** Trả về null nếu câu hỏi không hỏi chi tiết về món. */
    // Trả lời câu hỏi về chi tiết món đang xem (nguyên liệu, cách nấu, thời gian, calo…)
    private fun describe(query: Query, recipe: RecipeEntity): SmartAiEngine.ChatbotReply? {
        val title = recipe.title
        return when {
            // "cần mua gì" cũng được trả lời bằng danh sách nguyên liệu
            query.has("nguyên liệu", "cần gì", "mua") ->
                answer("Nguyên liệu món $title:\n${lines(recipe.ingredients)}", listOf(recipe))
            query.has("cách nấu", "cách làm", "các bước", "hướng dẫn", "nấu thế nào", "làm thế nào", "nấu sao", "làm sao") ->
                answer("Cách nấu món $title:\n${lines(recipe.instructions)}", listOf(recipe))
            query.has("bao lâu", "thời gian", "mấy phút") -> answer(
                "Món $title mất khoảng ${recipe.prepTimeMinutes + recipe.cookTimeMinutes} phút " +
                    "(chuẩn bị ${recipe.prepTimeMinutes}, nấu ${recipe.cookTimeMinutes}).",
                listOf(recipe)
            )
            query.has("calo", "kcal") ->
                answer("Món $title khoảng ${recipe.calories} kcal.", listOf(recipe))
            query.has("mấy người", "bao nhiêu người", "khẩu phần") ->
                answer("Món $title dành cho ${recipe.servings} người.", listOf(recipe))
            else -> null
        }
    }

    // Trả lời dạng danh sách món, hoặc câu báo không tìm thấy nếu rỗng
    private fun list(
        header: String,
        emptyMessage: String,
        found: List<RecipeEntity>
    ) = if (found.isEmpty()) answer(emptyMessage) else answer(header, found)

    // Đóng gói câu trả lời offline kèm tối đa 3 món gợi ý
    private fun answer(
        text: String,
        suggested: List<RecipeEntity> = emptyList()
    ) = SmartAiEngine.ChatbotReply(
        replyText = PREFIX + text,
        suggestedRecipeIds = suggested.take(3).map { it.id }
    )

    /** Chữ thường, bỏ dấu câu, đệm khoảng trắng hai đầu để so khớp trọn từ. */
    // Chuẩn hóa chuỗi: chữ thường, bỏ dấu câu, đệm khoảng trắng hai đầu
    private fun normalize(value: String): String {
        val words = Normalizer.normalize(value, Normalizer.Form.NFC)
            .lowercase()
            .split(Regex("[^\\p{L}\\p{M}\\p{N}]+"))
            .filter { it.isNotBlank() }
        return words.joinToString(" ", prefix = " ", postfix = " ")
    }

    /** "Trứng Cà Chua" -> "Trung Ca Chua", "đ" -> "d". */
    // Bỏ dấu tiếng Việt (kể cả đ -> d)
    private fun stripAccents(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace('đ', 'd')
            .replace('Đ', 'D')

    // "Canh Trứng Cà Chua (Canh Mây)" -> "canh trứng cà chua"
    // Rút gọn tên món để so khớp (bỏ phần trong ngoặc)
    private fun shortTitle(recipe: RecipeEntity): String =
        normalize(recipe.title.substringBefore("(")).trim()

    // Các từ liền nhau không phải từ đệm được ghép thành một cụm, ví dụ "cà chua"
    // Tách câu hỏi thành các từ khóa nguyên liệu
    private fun keywords(query: Query): List<String> {
        val result = mutableListOf<String>()
        val current = mutableListOf<String>()
        for (word in query.text.trim().split(" ") + "") {
            if (word.isBlank() || query.ignored(word)) {
                if (current.isNotEmpty()) result.add(current.joinToString(" "))
                current.clear()
            } else {
                current.add(word)
            }
        }
        return result.distinct()
    }

    /**
     * Số từ của cụm có mặt trong nội dung. Cụm không khớp nguyên vẹn thì tách thành
     * các cụm con, ưu tiên cụm dài: "trứng cà chua" -> "trứng" + "cà chua".
     */
    // Đếm số từ của từ khóa khớp với nội dung món (khớp cụm dài nhất trước)
    private fun matchedWords(keyword: String, content: String): Int {
        val words = keyword.split(" ")
        var matched = 0
        var start = 0
        while (start < words.size) {
            val length = (words.size - start downTo 1).firstOrNull { len ->
                content.contains(" ${words.subList(start, start + len).joinToString(" ")} ")
            }
            if (length != null) {
                matched += length
                start += length
            } else {
                start++
            }
        }
        return matched
    }

    // Đổi ký tự "
    private fun lines(value: String): String = value.replace("\\n", "\n")
}
