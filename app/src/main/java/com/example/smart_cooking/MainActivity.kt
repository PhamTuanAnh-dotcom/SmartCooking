package com.example.smart_cooking

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.smart_cooking.data.local.session.SessionManager
import com.example.smart_cooking.databinding.ActivityMainBinding
import com.example.smart_cooking.ui.ai.AiSuggestFragment
import com.example.smart_cooking.ui.auth.LoginActivity
import com.example.smart_cooking.ui.community.CommunityFragment
import com.example.smart_cooking.ui.profile.ProfileFragment
import com.example.smart_cooking.ui.recipe.RecipeListFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager

    // Dựng màn hình chính: header, nút đăng nhập và thanh điều hướng giữa các tab
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(applicationContext)

        // Ensure user is logged in
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        binding.btnLoginHeader.text = "👤 ${sessionManager.getFullName()}"

        if (savedInstanceState == null) {
            replaceFragment(RecipeListFragment())
        }

        binding.btnLoginHeader.setOnClickListener {
            replaceFragment(ProfileFragment())
            binding.bottomNavigation.selectedItemId = R.id.nav_profile
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_recipes -> {
                    replaceFragment(RecipeListFragment())
                    true
                }
                R.id.nav_ai -> {
                    replaceFragment(AiSuggestFragment())
                    true
                }
                R.id.nav_community -> {
                    replaceFragment(CommunityFragment())
                    true
                }
                R.id.nav_profile -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    // Đổi nội dung chính sang tab (fragment) được chọn
    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
