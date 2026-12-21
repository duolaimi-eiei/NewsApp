package com.example.newsapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.viewmodel.FavoriteViewModel
import com.example.newsapp.viewmodel.UserViewModel

class FavoriteActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var favoriteViewModel: FavoriteViewModel
    private lateinit var userViewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorite)

        recyclerView = findViewById(R.id.recyclerViewFavorites)
        recyclerView.layoutManager = LinearLayoutManager(this)

        favoriteViewModel = ViewModelProvider(this).get(FavoriteViewModel::class.java)
        userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)

        // 获取当前登录用户的ID（这里为了测试，如果没拿到ID就假设是1）
        val currentUser = userViewModel.getCurrentUser()
        val currentUserId = currentUser?.id ?: 1

        // 监听收藏列表数据变化
        favoriteViewModel.favoritesList.observe(this) { favorites ->
            if (favorites == null || favorites.isEmpty()) {
                Toast.makeText(this, "你还没有收藏任何新闻", Toast.LENGTH_SHORT).show()
            } else {
                // 这里通常需要写一个 Adapter 来显示列表。
                // 为了极简演示，这里先弹个 Toast 告诉你查到了几条数据。
                Toast.makeText(this, "查到了 ${favorites.size} 条收藏", Toast.LENGTH_SHORT).show()

                // TODO: 后续把 favorites 传给 Adapter 显示在界面上
            }
        }

        // 触发查询
        favoriteViewModel.getFavorites(currentUserId)
    }
}
