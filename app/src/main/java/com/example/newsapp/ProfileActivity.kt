package com.example.newsapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.newsapp.viewmodel.InteractionViewModel
import com.example.newsapp.viewmodel.UserViewModel

/**
 * 个人中心页（B 模块，Kotlin）。
 * 展示当前登录用户与互动统计（收藏/点赞/笔记/已读），四项统计均可点击查看对应列表。
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var userViewModel: UserViewModel
    private lateinit var interactionViewModel: InteractionViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        userViewModel = ViewModelProvider(this)[UserViewModel::class.java]

        val user = userViewModel.getCurrentUser()
        if (user == null) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_profile)

        val tvUsername = findViewById<TextView>(R.id.tvProfileUsername)
        val tvUserId = findViewById<TextView>(R.id.tvProfileUserId)
        val btnMyNews = findViewById<Button>(R.id.btnMyNews)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        interactionViewModel = ViewModelProvider(this)[InteractionViewModel::class.java]

        userViewModel.currentUser.observe(this) { u ->
            if (u == null) return@observe
            tvUsername.text = u.username
            tvUserId.text = "账号 ID：${u.id}"
            interactionViewModel.loadProfileStats(u.id)
        }

        interactionViewModel.profileStats.observe(this) { stats ->
            stats ?: return@observe
            findViewById<TextView>(R.id.tvStatFavorites).text = stats.favorites.toString()
            findViewById<TextView>(R.id.tvStatLikes).text = stats.likes.toString()
            findViewById<TextView>(R.id.tvStatNotes).text = stats.notes.toString()
            findViewById<TextView>(R.id.tvStatRead).text = stats.read.toString()
        }

        // 四个统计项均可点击查看对应列表
        findViewById<View>(R.id.statFavorites).setOnClickListener {
            startActivity(Intent(this, FavoriteActivity::class.java))
        }
        findViewById<View>(R.id.statLikes).setOnClickListener {
            startActivity(Intent(this, MyLikesActivity::class.java))
        }
        findViewById<View>(R.id.statNotes).setOnClickListener {
            startActivity(Intent(this, MyNotesActivity::class.java))
        }
        findViewById<View>(R.id.statRead).setOnClickListener {
            startActivity(Intent(this, RecentReadActivity::class.java))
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

    override fun onResume() {
        super.onResume()
        userViewModel.getCurrentUser()?.let { interactionViewModel.loadProfileStats(it.id) }
    }
}
