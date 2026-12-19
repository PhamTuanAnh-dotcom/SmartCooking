package com.example.smart_cooking.ui.admin

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.repository.RecipeRepository
import com.example.smart_cooking.data.repository.UserRepository
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AdminActivity : AppCompatActivity() {

    // Mở trang quản trị: hiện danh sách người dùng, cho khóa hoặc mở khóa tài khoản
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        val toolbarAdmin: MaterialToolbar = findViewById(R.id.toolbarAdmin)
        val tvAdminTotalUsers: TextView = findViewById(R.id.tvAdminTotalUsers)
        val tvAdminTotalRecipes: TextView = findViewById(R.id.tvAdminTotalRecipes)
        val rvAdminUsers: RecyclerView = findViewById(R.id.rvAdminUsers)

        val db = SmartCookingDatabase.getDatabase(applicationContext)
        val userRepo = UserRepository(db.userDao())
        val recipeRepo = RecipeRepository(db.recipeDao())

        toolbarAdmin.setNavigationOnClickListener {
            finish()
        }

        val adapter = AdminUserAdapter { user ->
            lifecycleScope.launch {
                userRepo.toggleUserLock(user.id, user.isLocked)
                val statusStr = if (!user.isLocked) "đã bị khóa" else "đã được mở khóa"
                Toast.makeText(this@AdminActivity, "Tài khoản ${user.username} $statusStr!", Toast.LENGTH_SHORT).show()
            }
        }

        rvAdminUsers.layoutManager = LinearLayoutManager(this)
        rvAdminUsers.adapter = adapter

        lifecycleScope.launch {
            userRepo.allUsers.collectLatest { users ->
                adapter.submitList(users)
                tvAdminTotalUsers.text = "${users.size}"
            }
        }

        lifecycleScope.launch {
            recipeRepo.allRecipes.collectLatest { recipes ->
                tvAdminTotalRecipes.text = "${recipes.size}"
            }
        }
    }
}
