# Luồng nghiệp vụ

## 1. Đăng nhập

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant L as LoginActivity
    participant R as UserRepository
    participant D as UserDao
    participant S as SessionManager
    U->>L: nhập username, password
    L->>L: kiểm tra không rỗng
    L->>R: login(username, password)
    R->>D: getUserByUsername
    D-->>R: UserEntity hoặc null
    R-->>L: user nếu mật khẩu khớp
    alt null
        L-->>U: Sai thông tin đăng nhập
    else isLocked
        L-->>U: Tài khoản bị khóa
    else hợp lệ
        L->>S: saveUserSession(...)
        alt role = ADMIN
            L->>U: mở AdminActivity
        else
            L->>U: mở MainActivity
        end
    end
```

- `MainActivity` là launcher. Nó chỉ kiểm tra đã đăng nhập chưa, **không kiểm tra role**. Admin tắt app rồi mở lại sẽ vào `MainActivity`.
- Nút demo điền sẵn tài khoản rồi gọi `btnLogin.performClick()`.

## 2. Đăng ký

```mermaid
flowchart TD
    A["Nhập họ tên, username, email, mật khẩu"] --> B{"Họ tên, username, mật khẩu có đủ?"}
    B -->|Không| X["Toast yêu cầu điền đủ"]
    B -->|Có| C["Tạo UserEntity role USER"]
    C --> D{"Username đã tồn tại?"}
    D -->|Có| Y["Toast đã được sử dụng"]
    D -->|Không| E["insertUser, quay lại đăng nhập"]
```

## 3. Đăng xuất

`ProfileFragment` → `SessionManager.logout()` → mở `LoginActivity` với `NEW_TASK | CLEAR_TASK`. `AdminActivity` không có nút đăng xuất.

## 4. Xem, lọc, tìm công thức

`RecipeViewModel` collect `allRecipes` rồi lọc **trong bộ nhớ** theo chip (Tất cả, Yêu thích, category) và từ khoá (tiêu đề hoặc nguyên liệu, không phân biệt hoa thường). Các truy vấn `searchRecipes` / `getRecipesByCategory` của DAO không được dùng ở luồng này.

## 5. Đăng công thức

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant A as AddEditRecipeActivity
    participant V as RecipeViewModel
    participant R as RecipeRepository
    participant DB as recipes
    U->>A: nhập thông tin, chọn emoji hoặc ảnh
    A->>A: bắt buộc có tên và nguyên liệu
    A->>V: insertRecipe(recipe)
    V->>R: insertRecipe
    R->>DB: INSERT
    A-->>U: Toast rồi đóng màn hình
    DB-->>U: danh sách và feed tự cập nhật
```

Giá trị tự gán: category trống thành "Món chính"; thời gian nhập (mặc định 15) chia đôi cho prep và cook; `calories = 280`, `servings = 2`, `difficulty = "Dễ"`, `isPublic = true`; tác giả lấy từ session.

Dù tên là "AddEdit", màn hình **chỉ thêm mới**, không sửa.

## 6. Chi tiết công thức

- Đọc bằng `recipeDao().getRecipeById`.
- **Yêu thích:** `toggleFavorite` đảo `recipes.isFavorite`.
- **Xoá:** nút chỉ hiện khi là tác giả hoặc ADMIN, kiểm tra lại khi bấm, không có hộp xác nhận.
- **Khẩu phần x1 → x2 → x3:** chỉ đổi nhãn. Nguyên liệu không được tính lại.

```mermaid
flowchart TD
    A["Bấm Xoá"] --> B{"authorId = userId hoặc ADMIN?"}
    B -->|Có| C["deleteRecipe, đóng màn hình"]
    B -->|Không| D["Toast không có quyền"]
```

## 7. Chế độ nấu từng bước

Tách `instructions` theo dòng, bỏ dòng trống. Nếu rỗng thì dùng 2 bước mặc định.

```mermaid
stateDiagram-v2
    [*] --> Dung
    Dung --> Chay: Bắt Đầu
    Chay --> Dung: Tạm Dừng
    Chay --> HetGio: đếm về 0
    Chay --> Dung: Reset hoặc đổi bước
    HetGio --> Dung: Reset hoặc đổi bước
```

Đồng hồ cố định 3 phút cho mọi bước. Ở bước cuối, nút "Hoàn Thành" hiện lời chúc rồi đóng màn hình.

## 8. Gợi ý món bằng AI

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant F as AiSuggestFragment
    participant V as AiSuggestViewModel
    participant E as SmartAiEngine
    participant G as Gemini API
    participant DB as Room
    U->>F: chọn chip, nhập thêm, nhập yêu cầu
    F->>V: generateAiSuggestion
    alt nguyên liệu rỗng
        V-->>F: thông báo yêu cầu nhập
    else
        V->>E: generateRecipeSuggestion
        E->>G: POST generateContent
        alt thành công
            G-->>E: JSON công thức
        else thiếu key, HTTP lỗi, parse lỗi
            E->>E: delay 250ms và chạy luật offline
        end
        E-->>V: AiRecipeSuggestion
        V-->>F: hiển thị kết quả
        V->>DB: insert ai_evaluation_logs
    end
    opt Chỉnh sửa
        U->>F: EditAiRecipeDialog
        F->>V: updateCurrentAiResult
    end
    opt Lưu
        U->>F: Xác nhận lưu
        F->>V: saveAiRecipeToDatabase
        V->>DB: insert recipes (isAiGenerated = true)
    end
```

Công thức AI được lưu với giá trị mặc định `authorId = 1` và `isPublic = true`, nên **hiện lên feed cộng đồng dưới tài khoản admin**, không phải người đang đăng nhập.

`addMissingIngredientsToShoppingList` đã viết nhưng không nút nào gọi.

## 9. Chatbot

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant C as AiChatbotActivity
    participant E as SmartAiEngine
    participant G as Gemini API
    U->>C: gửi câu hỏi
    C->>E: chatWithAi(text)
    E->>G: POST generateContent
    G-->>E: văn bản
    E-->>C: ChatbotReply
    C-->>U: hiển thị
```

Mỗi câu hỏi gửi độc lập, không kèm lịch sử. Tin nhắn không được lưu. `recipeToSave` luôn null nên nút lưu công thức không bao giờ hiện.

## 10. Cộng đồng

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant F as CommunityFragment
    participant R as CommunityRepository
    participant L as LikeDao
    participant RD as RecipeDao
    participant C as CommentDao
    U->>F: Thả tim
    F->>R: toggleLike(recipeId, userId)
    R->>L: hasUserLiked
    alt đã thích
        R->>L: deleteLike
        R->>RD: updateLikeCount(-1)
    else chưa thích
        R->>L: insertLike
        R->>RD: updateLikeCount(+1)
    end
    R-->>F: trạng thái mới
    U->>F: mở bình luận và gửi
    F->>R: addComment
    R->>C: insertComment
    C-->>F: Flow cập nhật danh sách
```

Xoá bài: `deleteRecipeIfAuthor` (tác giả hoặc ADMIN).

## 11. Hồ sơ cá nhân

Hiển thị thông tin từ session và danh sách `getRecipesByAuthor(userId)`. Đổi ảnh đại diện chỉ ghi vào SharedPreferences, không ghi vào `users`, nên mất khi đăng xuất.

## 12. Quản trị

```mermaid
sequenceDiagram
    actor A as Admin
    participant S as AdminActivity
    participant R as UserRepository
    participant DB as users
    DB-->>S: Flow danh sách người dùng
    A->>S: Khóa TK / Mở khóa
    S->>R: toggleUserLock(id, isLocked)
    R->>DB: UPDATE isLocked
    DB-->>S: danh sách mới
```

Khoá chỉ có hiệu lực ở lần đăng nhập sau. Code không ngăn admin tự khoá chính mình.

## 13. Luồng có code nhưng người dùng không tới được

| Luồng | Thành phần | Hành vi theo code |
|---|---|---|
| Danh sách mua sắm | `ShoppingFragment` | Thêm, tick, xoá, xoá món đã mua, thanh tiến độ |
| Benchmark AI | `AiEvaluationFragment` | Chạy 4 kịch bản, ghi log, tính trung bình độ trễ và % khớp, xoá log |
| Kế hoạch bữa ăn | `MealPlanEntity/Dao/Repository` | Chỉ có tầng dữ liệu, không có UI |
