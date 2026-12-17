# Lỗi, rủi ro và code chưa dùng

Phát hiện khi đọc code, **chưa tái hiện bằng cách chạy app**.

## 1. Bảo mật

| Vấn đề | Vị trí |
|---|---|
| Mật khẩu lưu dạng chữ thường dù cột tên `passwordHash` | `RegisterActivity`, `UserRepository.login` |
| Tài khoản admin `admin/123456` seed sẵn, có nút đăng nhập nhanh | `SmartCookingDatabase`, `LoginActivity` |
| API key nhúng vào `BuildConfig`, có thể trích ra từ APK | `app/build.gradle.kts` |
| `allowBackup="true"` và file rule chưa cấu hình, nên database chứa mật khẩu có thể được sao lưu | `AndroidManifest.xml` |
| Khoá tài khoản không đăng xuất phiên đang mở | `LoginActivity` |

## 2. Lỗi chức năng

| # | Vấn đề | Vị trí |
|---|---|---|
| 1 | AI offline: "Trứng gà" khớp luật "gà", ra salad ức gà. Kịch bản benchmark 1 bị ảnh hưởng | `SmartAiEngine.kt:132` |
| 2 | Công thức AI bị gán cho admin (`authorId = 1`) và công khai. Người lưu không thấy trong hồ sơ, không xoá được nếu không phải admin | `AiSuggestViewModel.saveAiRecipeToDatabase` |
| 3 | `setCategory` và `setSearchQuery` mỗi lần gọi lại mở thêm một collector không huỷ. Collector cũ giữ tham số cũ, danh sách có thể hiển thị sai sau khi dữ liệu đổi | `RecipeViewModel` |
| 4 | Room sau destructive migration không gọi `onCreate`, nên nâng version sẽ mất dữ liệu và **không seed lại** tài khoản admin | `SmartCookingDatabase` |
| 5 | Ảnh lưu bằng URI từ `GetContent` mà không giữ quyền lâu dài, có thể không mở được sau khi khởi động lại | `AddEditRecipeActivity`, `ProfileFragment` |
| 6 | Avatar là ảnh thì `authorAvatar` là chuỗi URI, feed cộng đồng hiển thị nguyên chuỗi đó | `CommunityAdapter.bind` |
| 7 | Admin mở lại app vào `MainActivity`, muốn về trang quản trị phải đăng xuất rồi đăng nhập | `MainActivity` |
| 8 | Nút khẩu phần báo "đã quy đổi nguyên liệu" nhưng không quy đổi | `RecipeDetailActivity` |
| 9 | Thời gian lẻ bị mất 1 phút do chia đôi (15 → 7 + 7) | `AddEditRecipeActivity`, `EditAiRecipeDialog` |
| 10 | Category "Món nhanh" và category do Gemini tự đặt có thể không khớp chip lọc nào | `SmartAiEngine` |

## 3. Toàn vẹn dữ liệu

- Không có `ForeignKey`: xoá công thức để lại like, comment, meal plan mồ côi.
- Không unique `users.username` và `likes(recipeId, userId)`.
- `toggleLike` không nằm trong transaction, bấm nhanh có thể làm `likeCount` lệch.
- `isFavorite` và danh sách mua sắm dùng chung cho mọi tài khoản.
- Collector bình luận chạy trên `lifecycleScope` và không huỷ khi đóng dialog.

## 4. Code chưa dùng

- `ShoppingFragment`, `AiEvaluationFragment`: không nơi nào khởi tạo.
- `MealPlanEntity`, `MealPlanDao`, `MealPlanRepository`, `CommentRepository`.
- `addMissingIngredientsToShoppingList`, `ChatbotReply.recipeToSave`, `existingRecipes`, `expectedKeywords`.
- Các hàm đánh dấu ⚠ trong [04-api.md](04-api.md).

## 5. Số liệu đánh giá AI không phản ánh chất lượng

`matchPercentage` gán cứng theo nhánh (85–95) và `isApproved` luôn `true`. Chỉ `latencyMs` là số đo thật (nhánh offline gồm cả 250 ms delay và thời gian thử Gemini thất bại).
