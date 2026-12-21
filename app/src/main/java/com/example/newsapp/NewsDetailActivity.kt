package com.example.newsapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.newsapp.data.entity.News
import com.example.newsapp.data.entity.User
import com.example.newsapp.viewmodel.FavoriteViewModel
import com.example.newsapp.viewmodel.NewsViewModel
import com.example.newsapp.viewmodel.UserViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 新闻详情页（B 模块，Kotlin）。
 * 收藏按钮通过 A 的 FavoriteViewModel 切换状态，通过 UserViewModel 获取当前用户。
 */
class NewsDetailActivity : AppCompatActivity() {

    private lateinit var newsViewModel: NewsViewModel
    private lateinit var favoriteViewModel: FavoriteViewModel
    private lateinit var userViewModel: UserViewModel

    private lateinit var btnFavorite: Button
    private var currentNews: News? = null
    private var currentUser: User? = null
    private var isFavorited = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news_detail)

        val newsId = intent.getStringExtra(NewsListActivity.EXTRA_NEWS_ID)
        if (newsId.isNullOrBlank()) {
            Toast.makeText(this, "新闻不存在", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        btnFavorite = findViewById(R.id.btnFavorite)

        newsViewModel = ViewModelProvider(this)[NewsViewModel::class.java]
        favoriteViewModel = ViewModelProvider(this)[FavoriteViewModel::class.java]
        userViewModel = ViewModelProvider(this)[UserViewModel::class.java]

        // 获取当前用户（跨页面共享），为 null 则跳转登录页
        currentUser = userViewModel.getCurrentUser()
        if (currentUser == null) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // 观察新闻内容
        newsViewModel.currentNews.observe(this) { news ->
            if (news == null) return@observe
            currentNews = news
            bindNews(news)
            // 拿到新闻后初始化收藏按钮状态（A 提供的 checkFavorite 接口）
            favoriteViewModel.checkFavorite(currentUser!!.id, news.id)
        }

        // 观察收藏状态（初始化）
        favoriteViewModel.favoriteStatus.observe(this) { status ->
            status?.let { updateFavoriteButton(it) }
        }

        // 观察收藏切换结果（点击后）
        favoriteViewModel.toggleResult.observe(this) { result ->
            if (result == null) return@observe
            updateFavoriteButton(result)
            Toast.makeText(
                this,
                if (result) "已收藏" else "已取消收藏",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnFavorite.setOnClickListener {
            val news = currentNews ?: return@setOnClickListener
            val user = currentUser ?: return@setOnClickListener
            favoriteViewModel.toggleFavorite(user.id, news.id)
        }

        newsViewModel.loadNewsById(newsId)
    }

    private fun bindNews(news: News) {
        findViewById<TextView>(R.id.tvDetailTitle).text = news.title
        findViewById<TextView>(R.id.tvDetailCategory).text = news.category.ifBlank { "未分类" }
        findViewById<TextView>(R.id.tvDetailAuthor).text = "来源：${news.author.ifBlank { "未知来源" }}"
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        findViewById<TextView>(R.id.tvDetailDate).text = dateFormat.format(Date(news.publishTime))
        findViewById<TextView>(R.id.tvDetailContent).text = news.content
    }

    private fun updateFavoriteButton(favorited: Boolean) {
        isFavorited = favorited
        btnFavorite.text = if (favorited) "已收藏 (点击取消)" else "收藏"
        btnFavorite.setBackgroundColor(
            resources.getColor(
                if (favorited) R.color.news_text_secondary else R.color.news_primary,
                theme
            )
        )
    }
}
