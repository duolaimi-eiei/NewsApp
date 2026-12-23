package com.example.newsapp

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.adapter.NewsAdapter
import com.example.newsapp.viewmodel.InteractionViewModel
import com.example.newsapp.viewmodel.UserViewModel

/**
 * 我点赞的新闻页（B 模块）：展示当前用户点赞过的新闻，点击可进详情。
 */
class MyLikesActivity : AppCompatActivity() {

    private lateinit var interactionViewModel: InteractionViewModel
    private lateinit var newsAdapter: NewsAdapter
    private lateinit var tvEmpty: TextView
    private var userId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_likes)

        val userViewModel = ViewModelProvider(this)[UserViewModel::class.java]
        val user = userViewModel.getCurrentUser()
        if (user == null) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        userId = user.id

        tvEmpty = findViewById(R.id.tvLikedEmpty)
        val recycler = findViewById<RecyclerView>(R.id.recyclerLiked)

        interactionViewModel = ViewModelProvider(this)[InteractionViewModel::class.java]
        newsAdapter = NewsAdapter { news ->
            val intent = Intent(this, NewsDetailActivity::class.java)
            intent.putExtra(NewsListActivity.EXTRA_NEWS_ID, news.id)
            startActivity(intent)
        }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = newsAdapter

        interactionViewModel.likedNews.observe(this) { list ->
            newsAdapter.submitList(list ?: emptyList())
            tvEmpty.visibility = if (list.isNullOrEmpty()) TextView.VISIBLE else TextView.GONE
        }

        interactionViewModel.loadLikedNews(userId)
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0) interactionViewModel.loadLikedNews(userId)
    }
}
