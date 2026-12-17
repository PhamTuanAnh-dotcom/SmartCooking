# Smart Cooking – Tài liệu kỹ thuật

Tài liệu được trích từ source code trong `app/src/main`. Ứng dụng **chưa được build hay chạy** khi viết tài liệu, nên các mô tả hành vi đến từ việc đọc code.

## Mục lục

| File | Nội dung |
|---|---|
| README.md (file này) | Tổng quan, công nghệ, cách cấu hình |
| [01-kien-truc.md](01-kien-truc.md) | Kiến trúc, module, giao tiếp giữa các thành phần |
| [02-du-lieu.md](02-du-lieu.md) | ERD, toàn bộ entity, quan hệ, DAO, dữ liệu mẫu |
| [03-luong-nghiep-vu.md](03-luong-nghiep-vu.md) | Business flow và sequence diagram |
| [04-api.md](04-api.md) | Gemini API, AI offline, API nội bộ (Repository) |
| [05-uml.md](05-uml.md) | Use case, class, state diagram |
| [06-han-che.md](06-han-che.md) | Lỗi, rủi ro, code chưa dùng. **Người mới nên đọc** |

## 1. Hệ thống là gì

Ứng dụng Android (một module `:app`, package `com.example.smart_cooking`) về nấu ăn:

- Đăng ký, đăng nhập, phân vai `USER` / `ADMIN`
- Xem, tìm, lọc, thêm, xoá công thức và đánh dấu yêu thích
- Chế độ nấu từng bước có đồng hồ đếm ngược
- Gợi ý công thức bằng Gemini, có bộ luật offline dự phòng
- Chatbot hỏi đáp nấu ăn
- Cộng đồng: feed công khai, thả tim, bình luận
- Admin: khoá / mở khoá tài khoản, xem số người dùng và số công thức

**Không có backend riêng.** Dữ liệu nằm trong SQLite (Room) và SharedPreferences trên máy. Vì vậy "cộng đồng" chỉ gồm các tài khoản trên cùng một thiết bị. Dịch vụ ngoài duy nhất là Google Gemini API.

## 2. Công nghệ

| Hạng mục | Giá trị (`app/build.gradle.kts`, `gradle/libs.versions.toml`) |
|---|---|
| Ngôn ngữ | Kotlin, Java target 17 |
| SDK | minSdk 24, targetSdk 35, compileSdk 37 |
| Build | AGP 9.4.1, KSP 2.0.21-1.0.27 |
| UI | XML layout, ViewBinding và `findViewById`, Material 1.14.0 |
| Bất đồng bộ | Coroutines 1.8.0, Flow / StateFlow |
| Lưu trữ | Room 2.8.4, SharedPreferences |
| Mạng | `HttpURLConnection` + `org.json` |
| DI | Không dùng framework, khởi tạo thủ công |

Thư viện Navigation và LiveData có khai báo nhưng không thấy code Kotlin sử dụng.

## 3. Cấu hình để chạy

1. Mở dự án bằng Android Studio.
2. Thêm vào `local.properties` (đã nằm trong `.gitignore`):
   ```properties
   GEMINI_API_KEY=<khoá của bạn>
   ```
   Tại thời điểm viết, file này chỉ có `sdk.dir`. Nếu thiếu khoá, gợi ý món luôn dùng AI offline và chatbot báo chưa cấu hình.
3. Run module `app`.

Tài khoản mẫu: `admin` / `123456` (ADMIN) và `user` / `123456` (USER).

## 4. Bản đồ source code

```
app/src/main/java/com/example/smart_cooking/
├── MainActivity.kt          # Launcher, khung bottom navigation
├── ai/SmartAiEngine.kt      # Gemini + AI offline + chatbot
├── data/
│   ├── local/entity/        # 7 entity Room
│   ├── local/dao/           # 7 DAO
│   ├── local/database/      # SmartCookingDatabase (version 4) + seed
│   ├── local/session/       # SessionManager
│   └── repository/          # 7 repository
└── ui/
    ├── auth/  admin/  profile/
    ├── recipe/  cooking/  community/
    ├── ai/
    └── shopping/  evaluation/   # có code nhưng chưa gắn vào điều hướng
```

Thư mục test chỉ có `ExampleUnitTest.kt` và `ExampleInstrumentedTest.kt` (tên file mẫu của Android Studio).
