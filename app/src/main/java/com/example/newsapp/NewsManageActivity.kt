package com.example.newsapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.adapter.NewsAdapter
import com.example.newsapp.data.entity.News
import com.example.newsapp.viewmodel.NewsViewModel

/**
 * 本地新闻管理页（B 模块，Kotlin）。
 * 展示全部新闻，点击条目进入编辑页（可修改/删除），右上角新增。
 */
class NewsManageActivity : AppCompatActivity() {

    private lateinit var newsViewModel: NewsViewModel
    private lateinit var newsAdapter: NewsAdapter
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news_manage)

        tvEmpty = findViewById(R.id.tvManageEmpty)
        val recycler = findViewById<RecyclerView>(R.id.recyclerManage)
        val btnAdd = findViewById<Button>(R.id.btnAdd)

        newsViewModel = ViewModelProvider(this)[NewsViewModel::class.java]

        newsAdapter = NewsAdapter { news ->
            val intent = Intent(this, NewsEditActivity::class.java)
            intent.putExtra(EXTRA_EDIT_NEWS_ID, news.id)
            startActivity(intent)
        }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = newsAdapter

        newsViewModel.allNews.observe(this) { list ->
            newsAdapter.submitList(list ?: emptyList())
            tvEmpty.visibility = if (list.isNullOrEmpty()) TextView.VISIBLE else TextView.GONE
        }

        btnAdd.setOnClickListener {
            startActivity(Intent(this, NewsEditActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        newsViewModel.loadAllNews()
    }

    companion object {
        const val EXTRA_EDIT_NEWS_ID = "extra_edit_news_id"
    }
}
