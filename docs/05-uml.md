# Biểu đồ UML

Sequence diagram nằm ở [03-luong-nghiep-vu.md](03-luong-nghiep-vu.md).

## 1. Use case (chỉ gồm chức năng truy cập được)

```mermaid
flowchart LR
    Guest(("Khách"))
    User(("USER"))
    Admin(("ADMIN"))
    Gemini(("Gemini API"))

    Guest --> U1(["Đăng ký"])
    Guest --> U2(["Đăng nhập"])
    User --> U3(["Xem, tìm, lọc công thức"])
    User --> U4(["Đăng công thức"])
    User --> U5(["Nấu từng bước"])
    User --> U6(["Yêu thích"])
    User --> U7(["Thả tim, bình luận"])
    User --> U8(["Xoá công thức của mình"])
    User --> U9(["Gợi ý món bằng AI"])
    User --> U10(["Chat với AI"])
    User --> U11(["Đổi avatar, đăng xuất"])
    Admin --> A1(["Khoá / mở khoá tài khoản"])
    Admin --> A2(["Xem thống kê"])
    Admin --> A3(["Xoá mọi công thức"])
    U9 --> Gemini
    U10 --> Gemini
```

Admin dùng được các chức năng của USER khi ở `MainActivity`.

## 2. Class diagram: tầng dữ liệu

```mermaid
classDiagram
    class SmartCookingDatabase {
        +getDatabase(context) SmartCookingDatabase
        +recipeDao() RecipeDao
        +userDao() UserDao
        +likeDao() LikeDao
        +commentDao() CommentDao
        +shoppingDao() ShoppingDao
        +mealPlanDao() MealPlanDao
        +aiEvaluationDao() AiEvaluationDao
    }
    class UserRepository
    class RecipeRepository
    class CommunityRepository
    class CommentRepository
    class ShoppingRepository
    class MealPlanRepository
    class AiEvaluationRepository

    UserRepository --> UserDao
    RecipeRepository --> RecipeDao
    CommunityRepository --> RecipeDao
    CommunityRepository --> CommentDao
    CommunityRepository --> LikeDao
    CommentRepository --> CommentDao
    ShoppingRepository --> ShoppingDao
    MealPlanRepository --> MealPlanDao
    AiEvaluationRepository --> AiEvaluationDao
    SmartCookingDatabase ..> UserDao
    SmartCookingDatabase ..> RecipeDao
    SmartCookingDatabase ..> CommentDao
    SmartCookingDatabase ..> LikeDao
    SmartCookingDatabase ..> ShoppingDao
    SmartCookingDatabase ..> MealPlanDao
    SmartCookingDatabase ..> AiEvaluationDao
```

## 3. Class diagram: ViewModel và AI

```mermaid
classDiagram
    class RecipeViewModel {
        +recipes StateFlow
        +setCategory(category)
        +setSearchQuery(query)
        +toggleFavorite(recipe)
        +insertRecipe(recipe)
        +deleteRecipe(recipe)
    }
    class AiSuggestViewModel {
        +aiResult StateFlow
        +isLoading StateFlow
        +statusMessage StateFlow
        +generateAiSuggestion(ingredients, requirement)
        +updateCurrentAiResult(updated)
        +saveAiRecipeToDatabase(suggestion)
        +addMissingIngredientsToShoppingList(list, title)
        +clearStatusMessage()
    }
    class ShoppingViewModel {
        +items StateFlow
        +addItem(name)
        +toggleChecked(item)
        +deleteItem(item)
        +clearCompleted()
    }
    class AiEvaluationViewModel {
        +logs StateFlow
        +avgLatency StateFlow
        +avgMatchScore StateFlow
        +runLiveBenchmarkSuite()
        +clearAllLogs()
    }
    class SmartAiEngine {
        +benchmarkScenarios List
        +generateRecipeSuggestion(ingredients, requirement, existing) AiRecipeSuggestion
        +chatWithAi(message) ChatbotReply
        -tryFetchFromGemini(ingredients, requirement) AiRecipeSuggestion
    }
    RecipeViewModel --> RecipeRepository
    AiSuggestViewModel --> SmartAiEngine
    AiSuggestViewModel --> RecipeRepository
    AiSuggestViewModel --> ShoppingRepository
    AiSuggestViewModel --> AiEvaluationRepository
    ShoppingViewModel --> ShoppingRepository
    AiEvaluationViewModel --> SmartAiEngine
    AiEvaluationViewModel --> AiEvaluationRepository
```

## 4. Adapter

| Adapter | Item | Màn hình |
|---|---|---|
| `RecipeAdapter` | RecipeEntity | RecipeList, Profile |
| `CommunityAdapter` | RecipeEntity | Community |
| `CommentAdapter` | CommentEntity | dialog bình luận |
| `ChatAdapter` | ChatMessage | Chatbot |
| `AdminUserAdapter` | UserEntity | Admin |
| `ShoppingAdapter` | ShoppingItemEntity | Shopping |
| `AiEvaluationAdapter` | AiEvaluationLogEntity | AiEvaluation |

`ChatAdapter` dùng `RecyclerView.Adapter`, còn lại dùng `ListAdapter` + `DiffUtil`.

## 5. Component / triển khai

```mermaid
flowchart LR
    subgraph Device["Thiết bị Android, API 24+"]
        APK["Smart Cooking APK"]
        DB[("Room / SQLite")]
        SP[("SharedPreferences")]
        GAL["Thư viện ảnh"]
        APK --- DB
        APK --- SP
        APK --- GAL
    end
    APK -->|"HTTPS, quyền INTERNET"| G["Google Gemini API"]
```
