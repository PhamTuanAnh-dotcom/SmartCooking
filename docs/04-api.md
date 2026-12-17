# API

Ứng dụng không cung cấp REST API. Phần này gồm API ngoài (Gemini) và API nội bộ (Repository). Nguồn: `ai/SmartAiEngine.kt`.

## 1. Gemini API

| Mục | Giá trị |
|---|---|
| URL | `POST https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent` |
| Header | `Content-Type: application/json`, `x-goog-api-key: <BuildConfig.GEMINI_API_KEY>` |
| Timeout | connect 15 s, read 30 s |
| Thread | `Dispatchers.IO` |
| Retry | Không |

Tên model lấy nguyên từ code, chưa được kiểm chứng bằng cách gọi thử.

### 1.1 Gợi ý công thức (`tryFetchFromGemini`)

```json
{
  "contents": [{ "parts": [{ "text": "<prompt: vai đầu bếp + nguyên liệu + yêu cầu + khuôn JSON>" }] }],
  "generationConfig": { "responseMimeType": "application/json", "temperature": 0.7 }
}
```

Đọc `candidates[0].content.parts[0].text`, bỏ code fence, parse JSON:

| Field JSON | Field `AiRecipeSuggestion` | Fallback |
|---|---|---|
| title | title | "Món ăn Gemini" |
| description | description | "Công thức được tạo bởi Gemini AI" |
| category | category | "Món chính" |
| prepTime | prepTimeMinutes | 10 |
| cookTime | cookTimeMinutes | 15 |
| calories | calories | 300 |
| difficulty | difficulty | "Dễ" |
| ingredients | ingredients | chuỗi nguyên liệu đầu vào |
| missingIngredients[] | missingIngredients | rỗng |
| instructions | instructions | "Chưa có hướng dẫn nấu ăn" |
| healthTip | healthTip | "Đảm bảo vệ sinh an toàn thực phẩm" |

`matchPercentage` gán cứng 95, `iconEmoji` = "🤖". Mọi lỗi đều trả `null` và chuyển sang offline.

### 1.2 Chatbot (`chatWithAi`)

Cùng URL, body chỉ có `contents`.

| Tình huống | Câu trả lời |
|---|---|
| Key trống | "API Key chưa được cấu hình." |
| HTTP khác 200 | "Xin lỗi, hiện tại tôi chưa thể kết nối với Gemini…" |
| Không có candidates | "Gemini chưa tạo được câu trả lời…" |
| Text rỗng | "Gemini chưa trả về nội dung." |
| Exception | "Không thể kết nối AI lúc này…" |

## 2. AI offline

Đầu vào được tách theo `,` `;` xuống dòng và chuyển chữ thường. Các luật xét **theo thứ tự**, luật khớp đầu tiên thắng:

```mermaid
flowchart TD
    A{"có chứa 'gà'/chicken hoặc yêu cầu ăn kiêng?"} -->|Có| S["Salad Ức Gà - 88%"]
    A -->|Không| B{"có trứng và cà chua?"}
    B -->|Có| T["Súp Trứng Cà Chua Đậu Phụ - 95%"]
    B -->|Không| C{"có lợn/heo/ba chỉ/bò?"}
    C -->|Có| P["Thịt Xào Sốt Tiêu Đen - 92%"]
    C -->|Không| D{"có tôm?"}
    D -->|Có| H["Tôm Rim Tỏi Ớt - 90%"]
    D -->|Không| K["Món Sáng Tạo Từ nguyên liệu đầu - 85%"]
```

"Trứng gà" chứa chữ "gà", nên chọn "Trứng gà + Cà chua" sẽ ra **salad ức gà** chứ không phải súp trứng.

Từ khoá ăn kiêng: "eat clean", "ăn kiêng", "calo", "gym". Từ khoá nhanh ("nhanh", "15", "bận") chỉ đổi category của món mặc định thành "Món nhanh".

## 3. API nội bộ: Repository

| Repository | Thành viên (⚠ = không được gọi) |
|---|---|
| `UserRepository` | allUsers, login, register, toggleUserLock, getUserById ⚠, updateUser ⚠ |
| `RecipeRepository` | allRecipes, getRecipesByAuthor, insertRecipe, deleteRecipe, toggleFavorite, getRecipeById ⚠, updateRecipe ⚠, searchRecipes ⚠, getRecipesByCategory ⚠, favoriteRecipes ⚠, aiGeneratedRecipes ⚠ |
| `CommunityRepository` | publicFeed, getComments, addComment, toggleLike, deleteRecipeIfAuthor, isLikedByUser ⚠ |
| `CommentRepository` ⚠ | getCommentsByRecipeId, addComment, getAverageRating |
| `ShoppingRepository` | allShoppingItems, insertItem, toggleChecked, deleteItem, deleteCheckedItems (chỉ từ màn hình không tới được), insertAll, updateItem ⚠, deleteAllItems ⚠ |
| `AiEvaluationRepository` | insertLog, allLogs, clearLogs, getAverageLatency ⚠, getAverageMatchPercentage ⚠ |
| `MealPlanRepository` ⚠ | allMealPlans, addMealPlan, deleteMealPlan, clearAll |

`insertAll` chỉ được gọi bởi `addMissingIngredientsToShoppingList`, hàm này cũng chưa có nơi gọi.
