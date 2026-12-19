package com.example.smart_cooking.ui.auth

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.UserEntity
import com.example.smart_cooking.data.repository.UserRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    // Dựng màn đăng ký: kiểm tra dữ liệu nhập và tạo tài khoản mới
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etRegFullName: EditText = findViewById(R.id.etRegFullName)
        val etRegUsername: EditText = findViewById(R.id.etRegUsername)
        val etRegEmail: EditText = findViewById(R.id.etRegEmail)
        val etRegPassword: EditText = findViewById(R.id.etRegPassword)
        val btnRegister: MaterialButton = findViewById(R.id.btnRegister)

        val db = SmartCookingDatabase.getDatabase(applicationContext)
        val userRepo = UserRepository(db.userDao())

        btnRegister.setOnClickListener {
            val fullName = etRegFullName.text.toString().trim()
            val username = etRegUsername.text.toString().trim()
            val email = etRegEmail.text.toString().trim()
            val password = etRegPassword.text.toString().trim()

            if (fullName.isBlank() || username.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ các thông tin (*)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newUser = UserEntity(
                username = username,
                email = email.ifBlank { "$username@gmail.com" },
                passwordHash = password,
                fullName = fullName,
                avatarUri = "👨‍🍳",
                role = "USER",
                isLocked = false
            )

            lifecycleScope.launch {
                val success = userRepo.register(newUser)
                if (success) {
                    Toast.makeText(this@RegisterActivity, "Đăng ký thành công! Hãy đăng nhập.", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@RegisterActivity, "Username này đã được sử dụng!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
