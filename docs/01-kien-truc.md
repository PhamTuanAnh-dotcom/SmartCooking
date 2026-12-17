# Kiến trúc phần mềm

## 1. Phân lớp

Mô hình gần với MVVM nhưng **không đồng nhất**: một số màn hình dùng ViewModel, một số gọi thẳng Repository, vài chỗ gọi thẳng DAO.

```mermaid
flowchart TB
    subgraph UI["UI: Activity, Fragment, Adapter, Dialog"]
        A["Màn hình"]
    end
    subgraph VM["ViewModel"]
        V["Recipe, AiSuggest, Shopping, AiEvaluation"]
    end
    subgraph DOMAIN["AI"]
        E["SmartAiEngine"]
    end
    subgraph DATA["Data"]
        R["Repository"]
        D["DAO"]
        DB[("SQLite smart_cooking_db")]
        SP[("SharedPreferences smart_cooking_session")]
        S["SessionManager"]
    end
    G["Gemini API"]

    A --> V
    A --> R
    A -.->|"RecipeDetail, CookingStep"| D
    A --> S
    A -->|"AiChatbotActivity"| E
    V --> R
    V --> E
    R --> D
    D --> DB
    S --> SP
    E -->|HTTPS| G
```

## 2. Ai dùng gì

| Màn hình | ViewModel | Repository / DAO | Khác |
|---|---|---|---|
| `LoginActivity` | – | `UserRepository` | `SessionManager` |
| `RegisterActivity` | – | `UserRepository` | – |
| `MainActivity` | – | – | `SessionManager` |
| `RecipeListFragment` | `RecipeViewModel` | `RecipeRepository` | – |
| `RecipeDetailActivity` | `RecipeViewModel` | `recipeDao` (đọc trực tiếp) | `SessionManager` |
| `AddEditRecipeActivity` | `RecipeViewModel` | `RecipeRepository` | `SessionManager` |
| `CookingStepActivity` | – | `recipeDao` | `CountDownTimer` |
| `AiSuggestFragment` | `AiSuggestViewModel` | Recipe, Shopping, AiEvaluation | `SmartAiEngine` |
| `AiChatbotActivity` | – | `RecipeRepository` | `SmartAiEngine` |
| `CommunityFragment` | – | `CommunityRepository` | `SessionManager` |
| `ProfileFragment` | – | `RecipeRepository` | `SessionManager` |
| `AdminActivity` | – | User, Recipe | – |
| `ShoppingFragment` ⚠ | `ShoppingViewModel` | `ShoppingRepository` | không truy cập được |
| `AiEvaluationFragment` ⚠ | `AiEvaluationViewModel` | `AiEvaluationRepository` | không truy cập được |

`MealPlanRepository` không được nơi nào sử dụng.

## 3. Điều hướng màn hình

Bottom navigation có 4 mục: Khám phá, Hỏi AI, Cộng đồng, Tài khoản (`res/menu/bottom_nav_menu.xml`).

```mermaid
flowchart LR
    Launch(["Mở app"]) --> Main["MainActivity"]
    Main -->|"chưa đăng nhập"| Login["LoginActivity"]
    Login --> Register["RegisterActivity"]
    Login -->|USER| Main
    Login -->|ADMIN| Admin["AdminActivity"]
    Main --> RL["RecipeListFragment"]
    Main --> AI["AiSuggestFragment"]
    Main --> CM["CommunityFragment"]
    Main --> PF["ProfileFragment"]
    RL --> Detail["RecipeDetailActivity"]
    CM --> Detail
    PF --> Detail
    Detail --> Cook["CookingStepActivity"]
    RL --> Add["AddEditRecipeActivity"]
    CM --> Add
    AI --> Chat["AiChatbotActivity"]
    PF -->|"đăng xuất"| Login
```

Dữ liệu truyền giữa màn hình chỉ có extra `RECIPE_ID` (Int).

## 4. Cơ chế giao tiếp giữa các module

| Cơ chế | Dùng ở đâu |
|---|---|
| `Intent` + `RECIPE_ID` | mở chi tiết và chế độ nấu |
| Callback lambda | Adapter và `EditAiRecipeDialog` báo ngược về màn hình |
| `Flow` từ Room | tự phát lại danh sách khi bảng thay đổi |
| `StateFlow` | ViewModel → Fragment |
| `suspend` function | UI/ViewModel → Repository → DAO |
| SharedPreferences | chia sẻ phiên đăng nhập giữa các màn hình |

```mermaid
sequenceDiagram
    participant UI
    participant Repo as Repository
    participant DAO
    participant DB as SQLite
    UI->>Repo: collect Flow
    Repo->>DAO: query
    DAO->>DB: SELECT
    DB-->>UI: phát danh sách lần đầu
    UI->>Repo: suspend write
    Repo->>DAO: insert / update / delete
    DAO->>DB: ghi
    DB-->>UI: Room phát lại danh sách mới
```

`SmartCookingDatabase.getDatabase()` là singleton (double-checked locking). Repository được tạo mới ở mỗi màn hình hoặc ViewModel.
