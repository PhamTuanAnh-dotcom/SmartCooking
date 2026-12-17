# Dữ liệu: ERD, Entity, quan hệ

Database `smart_cooking_db`, version **4**, `exportSchema = false`, `fallbackToDestructiveMigration()`.

## 1. ERD

**Schema không khai báo `ForeignKey` hay `Index` nào.** Mọi đường nối dưới đây là quan hệ **logic**, suy ra từ tên cột và cách code truy vấn. SQLite không ép buộc chúng, nên vẽ bằng nét đứt.

```mermaid
erDiagram
    users ||..o{ recipes : "authorId"
    users ||..o{ likes : "userId"
    recipes ||..o{ likes : "recipeId"
    recipes ||..o{ comments : "recipeId"
    recipes ||..o{ meal_plans : "recipeId"
    recipes |o..o{ shopping_items : "recipeId (nullable)"

    users {
        INTEGER id PK
        TEXT username
        TEXT email
        TEXT passwordHash
        TEXT fullName
        TEXT avatarUri
        TEXT role
        INTEGER isLocked
        INTEGER createdAt
    }
    recipes {
        INTEGER id PK
        TEXT title
        TEXT description
        TEXT category
        INTEGER prepTimeMinutes
        INTEGER cookTimeMinutes
        INTEGER servings
        INTEGER calories
        TEXT difficulty
        TEXT ingredients
        TEXT instructions
        TEXT iconEmoji
        TEXT imageUrl
        INTEGER authorId
        TEXT authorName
        TEXT authorAvatar
        INTEGER isPublic
        INTEGER likeCount
        INTEGER isFavorite
        INTEGER isAiGenerated
        INTEGER createdAt
    }
    likes {
        INTEGER id PK
        INTEGER recipeId
        INTEGER userId
    }
    comments {
        INTEGER id PK
        INTEGER recipeId
        TEXT userName
        TEXT commentText
        INTEGER ratingScore
        INTEGER createdAt
    }
    meal_plans {
        INTEGER id PK
        TEXT dayOfWeek
        TEXT mealType
        INTEGER recipeId
        TEXT recipeTitle
        TEXT iconEmoji
    }
    shopping_items {
        INTEGER id PK
        TEXT name
        TEXT quantity
        TEXT category
        INTEGER isChecked
        INTEGER recipeId
        INTEGER createdAt
    }
    ai_evaluation_logs {
        INTEGER id PK
        TEXT scenarioName
        TEXT inputIngredients
        TEXT userRequirement
        TEXT outputTitle
        INTEGER matchPercentage
        INTEGER latencyMs
        INTEGER isApproved
        TEXT evaluationNotes
        INTEGER timestamp
    }
```

`ai_evaluation_logs` đứng độc lập.

## 2. Entity

Quy ước: `Int`, `Long`, `Boolean` lưu thành `INTEGER`, `String` thành `TEXT`. Mọi cột đều NOT NULL trừ `shopping_items.recipeId`. Mọi `id` là `@PrimaryKey(autoGenerate = true)`, mặc định `0`. Cột "Mặc định" là giá trị mặc định **trong Kotlin**, không phải `DEFAULT` của SQL. "–" nghĩa là bắt buộc truyền.

### 2.1 `UserEntity` → `users`

| Thuộc tính | Kiểu | Mặc định | Ý nghĩa |
|---|---|---|---|
| id | Int | 0 | Khoá chính |
| username | String | – | Tên đăng nhập, trùng được kiểm tra ở `UserRepository.register` |
| email | String | – | Màn đăng ký tự điền `<username>@gmail.com` nếu để trống |
| passwordHash | String | – | ⚠ Thực tế lưu **mật khẩu dạng chữ thường**, không hash |
| fullName | String | – | Tên hiển thị |
| avatarUri | String | `""` | Emoji đại diện |
| role | String | `"USER"` | `USER` hoặc `ADMIN` |
| isLocked | Boolean | false | Bị khoá thì không đăng nhập được |
| createdAt | Long | now | Epoch ms |

### 2.2 `RecipeEntity` → `recipes`

| Thuộc tính | Kiểu | Mặc định | Ý nghĩa |
|---|---|---|---|
| id | Int | 0 | Khoá chính |
| title | String | – | Tên món |
| description | String | – | Mô tả |
| category | String | – | Chuỗi tự do (chip lọc: Món chính, Món xào, Món canh, Ăn kiêng) |
| prepTimeMinutes | Int | – | Thời gian chuẩn bị |
| cookTimeMinutes | Int | – | Thời gian nấu |
| servings | Int | 2 | Số người ăn |
| calories | Int | 250 | kcal |
| difficulty | String | `"Dễ"` | Dễ / Trung bình / Khó |
| ingredients | String | – | Văn bản nhiều dòng, không tách bảng |
| instructions | String | – | Mỗi dòng là một bước trong chế độ nấu |
| iconEmoji | String | `"🍲"` | Emoji minh hoạ |
| imageUrl | String | `""` | URI `content://` ảnh chọn từ thư viện |
| authorId | Int | **1** | Trỏ logic tới `users.id` |
| authorName | String | `"Đầu bếp Smart Cooking"` | Bản sao tên tác giả |
| authorAvatar | String | `"👨‍🍳"` | Bản sao avatar tác giả |
| isPublic | Boolean | **true** | Hiện trong feed cộng đồng |
| likeCount | Int | 0 | Bộ đếm phi chuẩn hoá của `likes` |
| isFavorite | Boolean | false | ⚠ Cờ chung cho mọi user |
| isAiGenerated | Boolean | false | Hiện huy hiệu AI |
| createdAt | Long | now | Epoch ms |

### 2.3 `LikeEntity` → `likes`

| Thuộc tính | Kiểu | Mặc định | Ý nghĩa |
|---|---|---|---|
| id | Int | 0 | Khoá chính |
| recipeId | Int | – | Công thức |
| userId | Int | – | Người thả tim |

Không có ràng buộc unique cho cặp `(recipeId, userId)`.

### 2.4 `CommentEntity` → `comments`

| Thuộc tính | Kiểu | Mặc định | Ý nghĩa |
|---|---|---|---|
| id | Int | 0 | Khoá chính |
| recipeId | Int | – | Công thức |
| userName | String | – | Tên hiển thị người viết, **không có userId** |
| commentText | String | – | Nội dung |
| ratingScore | Int | 5 | UI không cho nhập nên luôn là 5 |
| createdAt | Long | now | Epoch ms |

### 2.5 `ShoppingItemEntity` → `shopping_items`

| Thuộc tính | Kiểu | Mặc định | Ý nghĩa |
|---|---|---|---|
| id | Int | 0 | Khoá chính |
| name | String | – | Tên nguyên liệu |
| quantity | String | `"1"` | Chuỗi tự do |
| category | String | `"Nguyên liệu"` | Nhóm |
| isChecked | Boolean | false | Đã mua |
| recipeId | Int? | null | Không code nào gán giá trị |
| createdAt | Long | now | Epoch ms |

Không có `userId`.

### 2.6 `MealPlanEntity` → `meal_plans` (chưa được dùng)

| Thuộc tính | Kiểu | Mặc định | Ý nghĩa |
|---|---|---|---|
| id | Int | 0 | Khoá chính |
| dayOfWeek | String | – | "Thứ 2" … "Chủ Nhật" (theo comment trong code) |
| mealType | String | – | Bữa Sáng / Trưa / Tối |
| recipeId | Int | – | Công thức |
| recipeTitle | String | – | Bản sao tên món |
| iconEmoji | String | `"🍲"` | Emoji |

### 2.7 `AiEvaluationLogEntity` → `ai_evaluation_logs`

| Thuộc tính | Kiểu | Mặc định | Ý nghĩa |
|---|---|---|---|
| id | Int | 0 | Khoá chính |
| scenarioName | String | – | Tên kịch bản hoặc "Gợi ý người dùng live" |
| inputIngredients | String | – | Đầu vào |
| userRequirement | String | – | Yêu cầu |
| outputTitle | String | – | Tên món AI trả về |
| matchPercentage | Int | – | Số gán cứng theo nguồn, không phải số đo |
| latencyMs | Long | – | Thời gian phản hồi |
| isApproved | Boolean | true | Code luôn gán true |
| evaluationNotes | String | – | Ghi chú sinh tự động |
| timestamp | Long | now | Epoch ms |

## 3. Quan hệ

| Cha → Con | Kiểu | Cột | Được code duy trì thế nào |
|---|---|---|---|
| users → recipes | 1–N | `recipes.authorId` | Gán khi đăng bài; dùng cho "công thức của tôi" và quyền xoá |
| recipes → likes | 1–N | `likes.recipeId` | `toggleLike` thêm/xoá và cập nhật `likeCount` |
| users → likes | 1–N | `likes.userId` | Như trên. Về logic, users–recipes là N–N qua `likes` |
| recipes → comments | 1–N | `comments.recipeId` | Thêm từ dialog bình luận |
| users → comments | không có khoá | `userName` chỉ là chuỗi | – |
| recipes → shopping_items | 0..1–N | `recipeId` | Không bao giờ được gán |
| recipes → meal_plans | 1–N | `recipeId` | Chưa dùng |

Xoá công thức **không** xoá `likes`, `comments`, `meal_plans` liên quan.

## 4. DAO

| DAO | Phương thức |
|---|---|
| `UserDao` | getUserByUsername, getUserByEmail, getUserById, getAllUsers, insertUser, updateUser, updateUserLockState, getUserCount |
| `RecipeDao` | getAllRecipes, getPublicCommunityRecipes, getFavoriteRecipes, getRecipesByCategory, getRecipesByAuthor, searchRecipes, getRecipeById, getAiGeneratedRecipes, insertRecipe, insertAll, updateRecipe, deleteRecipe, updateFavorite, updateLikeCount, getRecipeCount |
| `LikeDao` | hasUserLiked, insertLike, deleteLike, getLikeCountForRecipe |
| `CommentDao` | getCommentsByRecipeId, insertComment, getAverageRatingForRecipe |
| `ShoppingDao` | getAllShoppingItems, insertItem, insertAll, updateItem, deleteItem, updateChecked, deleteCheckedItems, deleteAllItems |
| `MealPlanDao` | getAllMealPlans, insertMealPlan, deleteMealPlan, clearAllMealPlans |
| `AiEvaluationDao` | getAllEvaluationLogs, insertLog, clearLogs, getAverageLatency, getAverageMatchPercentage |

Các lệnh insert dùng `OnConflictStrategy.REPLACE`.

Thứ tự sắp xếp chính: feed theo `likeCount DESC, createdAt DESC`; danh sách chung theo `likeCount DESC, isFavorite DESC, createdAt DESC`.

## 5. Dữ liệu mẫu (`seedInitialData`, chạy trong `onCreate` của database)

| Bảng | Dữ liệu |
|---|---|
| users | `admin` (ADMIN), `user` (USER) |
| recipes | Trứng Chiên Cà Chua (authorId 1, 15 tim), Canh Trứng Cà Chua (2, 8), Thịt Lợn Rang Cháy Cạnh (1, 24), Salad Ức Gà Sốt Chanh Dây (2, 12) |
| comments | 2 bình luận cho công thức 1 và 3 |

Số tim mẫu không có bản ghi tương ứng trong `likes`.

## 6. Dữ liệu ngoài Room: phiên đăng nhập

SharedPreferences `smart_cooking_session`: `is_logged_in`, `user_id`, `username`, `full_name`, `email`, `role`, `avatar_uri`. `logout()` xoá toàn bộ.

## 7. Model không lưu database

| Lớp | Thuộc tính |
|---|---|
| `AiRecipeSuggestion` | title, description, category: String; prepTimeMinutes, cookTimeMinutes, calories: Int; difficulty, ingredients: String; missingIngredients: List&lt;String&gt;; instructions: String; matchPercentage: Int; healthTip: String; latencyMs: Long; iconEmoji: String = "🤖" |
| `BenchmarkScenario` | name, inputIngredients, requirement: String; expectedKeywords: List&lt;String&gt; (không được dùng) |
| `SmartAiEngine.ChatbotReply` | replyText: String; recipeToSave: RecipeEntity? = null |
| `ChatMessage` | text: String; isUser: Boolean; recipeToSave: RecipeEntity? = null |
