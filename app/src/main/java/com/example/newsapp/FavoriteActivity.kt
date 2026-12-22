package com.example.newsapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.adapter.FavoriteAdapter
import com.example.newsapp.viewmodel.FavoriteViewModel
import com.example.newsapp.viewmodel.NewsViewModel
import com.example.newsapp.viewmodel.UserViewModel

class FavoriteActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var favoriteViewModel: FavoriteViewModel
    private lateinit var newsViewModel: NewsViewModel
    private lateinit var userViewModel: UserViewModel
    private lateinit var favoriteAdapter: FavoriteAdapter

    // 当前收藏对应的新闻 ID 顺序，用它把批量查询结果重新排回收藏顺序
    private var requestedNewsIds: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorite)

        recyclerView = findViewById(R.id.recyclerViewFavorites)
        recyclerView.layoutManager = LinearLayoutManager(this)
        favoriteAdapter = FavoriteAdapter()
        recyclerView.adapter = favoriteAdapter

        favoriteViewModel = ViewModelProvider(this).get(FavoriteViewModel::class.java)
        newsViewModel = ViewModelProvider(this).get(NewsViewModel::class.java)
        userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)

        // 获取当前登录用户的ID（这里为了测试，如果没拿到ID就假设是1）
        val currentUser = userViewModel.getCurrentUser()
        val currentUserId = currentUser?.id ?: 1

        // 收藏记录只有 newsId，批量查出新闻后再展示
        favoriteViewModel.favoritesList.observe(this) { favorites ->
            val ids = favorites.orEmpty()
                .mapNotNull { favorite -> favorite.newsId?.takeIf { it.isNotBlank() } }
                .distinct()
            requestedNewsIds = ids

            if (ids.isEmpty()) {
                favoriteAdapter.submitList(emptyList())
            } else {
                newsViewModel.loadNewsByIds(ids)
            }
        }

        // loadNewsByIds 在后台查库后通过 LiveData 回到主线程，按收藏顺序提交给 Adapter
        newsViewModel.searchResult.observe(this) { newsList ->
            if (requestedNewsIds.isEmpty()) return@observe
            val newsById = newsList.orEmpty().associateBy { it.id }
            favoriteAdapter.submitList(
                requestedNewsIds.mapNotNull { newsId -> newsById[newsId] }
            )
        }

        // 触发查询
        favoriteViewModel.getFavorites(currentUserId)
    }
}
