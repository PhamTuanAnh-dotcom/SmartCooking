package com.example.smart_cooking.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.smart_cooking.data.local.dao.*
import com.example.smart_cooking.data.local.entity.*

@Database(
    entities = [
        RecipeEntity::class,
        AiEvaluationLogEntity::class,
        UserEntity::class,
        CommentEntity::class,
        MealPlanEntity::class,
        LikeEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class SmartCookingDatabase : RoomDatabase() {

    // Truy cập bảng công thức
    abstract fun recipeDao(): RecipeDao
    // Truy cập bảng nhật ký đánh giá AI
    abstract fun aiEvaluationDao(): AiEvaluationDao
    // Truy cập bảng người dùng
    abstract fun userDao(): UserDao
    // Truy cập bảng bình luận
    abstract fun commentDao(): CommentDao
    // Truy cập bảng kế hoạch bữa ăn
    abstract fun mealPlanDao(): MealPlanDao
    // Truy cập bảng lượt thích
    abstract fun likeDao(): LikeDao

    companion object {
        @Volatile
        private var INSTANCE: SmartCookingDatabase? = null

        // Thêm ảnh phụ và video cho công thức, giữ nguyên dữ liệu cũ
        val MIGRATION_4_5 = object : Migration(4, 5) {
            // Nâng cấp 4 -> 5: thêm cột ảnh phụ, video và link video
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE recipes ADD COLUMN galleryImages TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE recipes ADD COLUMN videoUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE recipes ADD COLUMN videoUrl TEXT NOT NULL DEFAULT ''")
            }
        }

        // Nạp thêm bộ công thức mẫu cho máy đã cài từ trước
        val MIGRATION_5_6 = object : Migration(5, 6) {
            // Nâng cấp 5 -> 6: nạp bộ món mẫu và gắn ảnh
            override fun migrate(db: SupportSQLiteDatabase) {
                SeedRecipes.insertAll(db)
                SeedRecipes.attachPhotos(db)
            }
        }

        // Bỏ tính năng mua sắm: xóa bảng danh sách mua sắm không còn dùng
        val MIGRATION_6_7 = object : Migration(6, 7) {
            // Nâng cấp 6 -> 7: xóa bảng shopping_items
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS shopping_items")
            }
        }

        // Lấy database dùng chung cho cả app, tạo lần đầu nếu chưa có
        fun getDatabase(context: Context): SmartCookingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SmartCookingDatabase::class.java,
                    "smart_cooking_db"
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        // Chạy một lần khi database vừa được tạo: nạp dữ liệu mẫu
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            seedInitialData(db)
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        // Nạp tài khoản demo, công thức và bình luận mẫu ban đầu
        private fun seedInitialData(db: SupportSQLiteDatabase) {
            val now = System.currentTimeMillis()
            db.beginTransaction()
            try {
                // Seed Admin and Demo Users
                db.execSQL("""
                    INSERT INTO users (username, email, passwordHash, fullName, avatarUri, role, isLocked, createdAt)
                    VALUES ('admin', 'admin@smartcooking.com', '123456', 'Quản Trị Viên (Admin)', '👨‍🍳', 'ADMIN', 0, $now)
                """.trimIndent())

                db.execSQL("""
                    INSERT INTO users (username, email, passwordHash, fullName, avatarUri, role, isLocked, createdAt)
                    VALUES ('user', 'user@gmail.com', '123456', 'Nguyễn Văn Đầu Bếp', '🥗', 'USER', 0, $now)
                """.trimIndent())

                // Seed Initial Recipes with actual multiline breaks
                val r1Ingredients = "• 3 quả Trứng gà\n• 2 quả Cà chua\n• 2 nhánh Hành lá\n• 1 thìa Nước mắm\n• 1/2 thìa Hạt nêm\n• 2 thìa Dầu ăn"
                val r1Instructions = "Bước 1: Cà chua thái hạt lựu, hành lá cắt nhỏ.\nBước 2: Đánh tan trứng gà với 1 thìa nước mắm và hành lá.\nBước 3: Phi thơm đầu hành, cho cà chua vào xào mềm tạo sốt.\nBước 4: Đổ trứng vào chảo, đun lửa nhỏ cho chín tới rồi cuộn lại và thưởng thức."

                val r2Ingredients = "• 2 quả Trứng gà\n• 2 quả Cà chua\n• 500ml Nước dùng\n• Hành lá, Rau ngổ\n• Gia vị: Muối, Hạt nêm, Tiêu"
                val r2Instructions = "Bước 1: Cà chua bổ múi cau, hành lá thái nhỏ.\nBước 2: Đun sôi 500ml nước, cho cà chua vào nấu mềm.\nBước 3: Đánh tan trứng gà, từ từ đổ trứng vào nồi canh đang sôi đồng thời khuấy nhẹ theo một chiều để tạo đường mây đẹp mắt.\nBước 4: Nêm nếm vừa ăn, rắc hành lá và tiêu lên trên."

                val r3Ingredients = "• 400g Thịt ba chỉ\n• 2 củ Hành khô\n• 1 củ Tỏi\n• 2 thìa Nước mắm\n• 1 thìa Đường\n• Hành lá, Tiêu"
                val r3Instructions = "Bước 1: Thịt ba chỉ thái miếng vừa ăn, chần qua nước sôi.\nBước 2: Cho thịt vào chảo đảo đều cho mỡ tiết ra và xém vàng cháy cạnh.\nBước 3: Cho hành tỏi băm vào phi thơm, nêm nước mắm và đường đảo đều cho ngấm.\nBước 4: Rắc hành lá và tiêu xay, tắt bếp."

                val r4Ingredients = "• 200g Ức gà\n• 100g Xà lách hỗn hợp\n• 5 quả Cà chua bi\n• 1/2 quả Dưa chuột\n• 1 quả Chanh dây\n• 1 thìa Mật ong, Dầu olive"
                val r4Instructions = "Bước 1: Ức gà ướp chút muối tiêu, áp chảo chín vàng 2 mặt rồi thái lát.\nBước 2: Xà lách, cà chua bi, dưa chuột rửa sạch thái vừa ăn.\nBước 3: Pha sốt: Chanh dây lấy cốt + 1 thìa mật ong + 1 thìa dầu olive.\nBước 4: Trộn đều rau, xếp ức gà lên trên và rưới sốt chanh dây."

                db.execSQL("""
                    INSERT INTO recipes (title, description, category, prepTimeMinutes, cookTimeMinutes, servings, calories, difficulty, ingredients, instructions, iconEmoji, imageUrl, authorId, authorName, authorAvatar, isPublic, likeCount, isFavorite, isAiGenerated, createdAt)
                    VALUES ('Trứng Chiên Cà Chua', 'Món ăn quốc dân nhanh gọn, thơm ngon, đầy đủ dinh dưỡng cho ngày bận rộn.', 'Món chính', 5, 10, 2, 220, 'Dễ',
                    '${r1Ingredients.replace("'", "''")}', '${r1Instructions.replace("'", "''")}',
                    '🍳', '', 1, 'Admin Smart Cooking', '👨‍🍳', 1, 15, 1, 0, $now)
                """.trimIndent())

                db.execSQL("""
                    INSERT INTO recipes (title, description, category, prepTimeMinutes, cookTimeMinutes, servings, calories, difficulty, ingredients, instructions, iconEmoji, imageUrl, authorId, authorName, authorAvatar, isPublic, likeCount, isFavorite, isAiGenerated, createdAt)
                    VALUES ('Canh Trứng Cà Chua (Canh Mây)', 'Món canh thanh mát, thanh lọc cơ thể và cực kỳ dễ làm.', 'Món canh', 5, 8, 3, 150, 'Dễ',
                    '${r2Ingredients.replace("'", "''")}', '${r2Instructions.replace("'", "''")}',
                    '🍲', '', 2, 'Nguyễn Văn Đầu Bếp', '🥗', 1, 8, 0, 0, $now)
                """.trimIndent())

                db.execSQL("""
                    INSERT INTO recipes (title, description, category, prepTimeMinutes, cookTimeMinutes, servings, calories, difficulty, ingredients, instructions, iconEmoji, imageUrl, authorId, authorName, authorAvatar, isPublic, likeCount, isFavorite, isAiGenerated, createdAt)
                    VALUES ('Thịt Lợn Rang Cháy Cạnh', 'Món ăn đậm đà chuẩn vị cơm nhà Việt Nam, cực đưa cơm.', 'Món xào', 10, 15, 3, 380, 'Dễ',
                    '${r3Ingredients.replace("'", "''")}', '${r3Instructions.replace("'", "''")}',
                    '🥩', '', 1, 'Admin Smart Cooking', '👨‍🍳', 1, 24, 1, 0, $now)
                """.trimIndent())

                db.execSQL("""
                    INSERT INTO recipes (title, description, category, prepTimeMinutes, cookTimeMinutes, servings, calories, difficulty, ingredients, instructions, iconEmoji, imageUrl, authorId, authorName, authorAvatar, isPublic, likeCount, isFavorite, isAiGenerated, createdAt)
                    VALUES ('Salad Ức Gà Sốt Chanh Dây (Eat Clean)', 'Món ăn lành mạnh, giàu protein, hỗ trợ giảm cân và giữ dáng hiệu quả.', 'Ăn kiêng', 10, 12, 1, 280, 'Dễ',
                    '${r4Ingredients.replace("'", "''")}', '${r4Instructions.replace("'", "''")}',
                    '🥗', '', 2, 'Nguyễn Văn Đầu Bếp', '🥗', 1, 12, 0, 0, $now)
                """.trimIndent())

                // Bộ công thức mẫu, cũ hơn 4 món đầu một chút
                SeedRecipes.insertAll(db, now - 60_000L)
                SeedRecipes.attachPhotos(db)

                // Seed Initial Comments
                db.execSQL("""
                    INSERT INTO comments (recipeId, userName, commentText, ratingScore, createdAt)
                    VALUES (1, 'Trần Minh Anh', 'Món này làm nhanh mà ngon lắm luôn!', 5, $now)
                """.trimIndent())

                db.execSQL("""
                    INSERT INTO comments (recipeId, userName, commentText, ratingScore, createdAt)
                    VALUES (3, 'Lê Thị Thu', 'Thịt rang cháy cạnh thơm phức gia đình mình ai cũng thích!', 5, $now)
                """.trimIndent())

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }
}
