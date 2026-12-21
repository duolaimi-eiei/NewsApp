package com.example.newsapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.newsapp.viewmodel.UserViewModel

/**
 * 个人中心页（B 模块，Kotlin）。
 * 展示当前登录用户（不展示密码），提供收藏、新闻管理入口与退出登录。
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var userViewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        userViewModel = ViewModelProvider(this)[UserViewModel::class.java]

        // 未登录跳转登录页
        if (userViewModel.getCurrentUser() == null) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_profile)

        val tvUsername = findViewById<TextView>(R.id.tvProfileUsername)
        val tvUserId = findViewById<TextView>(R.id.tvProfileUserId)
        val btnMyFavorite = findViewById<Button>(R.id.btnMyFavorite)
        val btnMyNews = findViewById<Button>(R.id.btnMyNews)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        userViewModel.currentUser.observe(this) { user ->
            if (user == null) return@observe
            tvUsername.text = user.username
            tvUserId.text = "账号 ID：${user.id}"
        }

        btnMyFavorite.setOnClickListener {
            startActivity(Intent(this, FavoriteActivity::class.java))
        }
        btnMyNews.setOnClickListener {
            startActivity(Intent(this, NewsManageActivity::class.java))
        }
        btnLogout.setOnClickListener {
            userViewModel.logout()
            Toast.makeText(this, "已退出登录", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
