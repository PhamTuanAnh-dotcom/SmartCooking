package com.example.smart_cooking.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smart_cooking.MainActivity
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.session.SessionManager
import com.example.smart_cooking.data.repository.UserRepository
import com.example.smart_cooking.ui.admin.AdminActivity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    // Dựng màn đăng nhập: kiểm tra tài khoản, đăng nhập nhanh tài khoản demo
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(applicationContext)

        // AUTO LOGIN CHECK: If user is already logged in on this device, skip Login screen!
        if (sessionManager.isLoggedIn()) {
            if (sessionManager.getRole() == "ADMIN") {
                startActivity(Intent(this, AdminActivity::class.java))
            } else {
                startActivity(Intent(this, MainActivity::class.java))
            }
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val etUsername: EditText = findViewById(R.id.etUsername)
        val etPassword: EditText = findViewById(R.id.etPassword)
        val btnLogin: MaterialButton = findViewById(R.id.btnLogin)
        val btnQuickDemoUser: MaterialButton = findViewById(R.id.btnQuickDemoUser)
        val btnQuickDemoAdmin: MaterialButton = findViewById(R.id.btnQuickDemoAdmin)
        val tvRegisterLink: TextView = findViewById(R.id.tvRegisterLink)

        val db = SmartCookingDatabase.getDatabase(applicationContext)
        val userRepo = UserRepository(db.userDao())

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ Username và Mật khẩu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = userRepo.login(username, password)
                if (user != null) {
                    if (user.isLocked) {
                        Toast.makeText(this@LoginActivity, "Tài khoản của bạn đã bị khóa bởi Admin!", Toast.LENGTH_LONG).show()
                        return@launch
                    }

                    // Save session state
                    sessionManager.saveUserSession(
                        userId = user.id,
                        username = user.username,
                        fullName = user.fullName,
                        email = user.email,
                        role = user.role,
                        avatarUri = user.avatarUri
                    )

                    Toast.makeText(this@LoginActivity, "Xin chào ${user.fullName}!", Toast.LENGTH_SHORT).show()

                    if (user.role == "ADMIN") {
                        startActivity(Intent(this@LoginActivity, AdminActivity::class.java))
                    } else {
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    }
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, "Sai thông tin đăng nhập!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnQuickDemoUser.setOnClickListener {
            etUsername.setText("user")
            etPassword.setText("123456")
            btnLogin.performClick()
        }

        btnQuickDemoAdmin.setOnClickListener {
            etUsername.setText("admin")
            etPassword.setText("123456")
            btnLogin.performClick()
        }

        tvRegisterLink.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}
