package com.example.newsapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.adapter.CategoryAdapter
import com.example.newsapp.adapter.NewsAdapter
import com.example.newsapp.viewmodel.NewsViewModel

/**
 * 新闻列表页（B 模块，Kotlin）。
 * 支持：全部列表、关键词搜索、分类筛选、分类+关键词组合、跳转详情、进入管理页。
 */
class NewsListActivity : AppCompatActivity() {

    private lateinit var newsViewModel: NewsViewModel
    private lateinit var newsAdapter: NewsAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var etSearch: EditText
    private lateinit var tvEmpty: TextView

    private var currentCategory = "全部"
    private var currentKeyword = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news_list)

        etSearch = findViewById(R.id.etSearch)
        tvEmpty = findViewById(R.id.tvEmpty)
        val recyclerNews = findViewById<RecyclerView>(R.id.recyclerNews)
        val recyclerCategories = findViewById<RecyclerView>(R.id.recyclerCategories)
        val btnManage = findViewById<Button>(R.id.btnManage)

        newsViewModel = ViewModelProvider(this)[NewsViewModel::class.java]

        // 新闻列表 Adapter
        newsAdapter = NewsAdapter { news ->
            val intent = Intent(this, NewsDetailActivity::class.java)
            intent.putExtra(EXTRA_NEWS_ID, news.id)
            startActivity(intent)
        }
        recyclerNews.layoutManager = LinearLayoutManager(this)
        recyclerNews.adapter = newsAdapter

        // 分类 Adapter
        categoryAdapter = CategoryAdapter { category ->
            currentCategory = category
            applyFilter()
        }
        recyclerCategories.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerCategories.adapter = categoryAdapter

        // 搜索框：输入变化实时搜索
        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentKeyword = s?.toString()?.trim() ?: ""
                applyFilter()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // 观察数据
        newsViewModel.allNews.observe(this) { list ->
            newsAdapter.submitList(list ?: emptyList())
            updateEmpty(list.isNullOrEmpty())
        }
        newsViewModel.searchResult.observe(this) { list ->
            newsAdapter.submitList(list ?: emptyList())
            updateEmpty(list.isNullOrEmpty())
        }
        newsViewModel.categories.observe(this) { list ->
            categoryAdapter.submitList(list ?: emptyList())
        }

        // 进入新闻管理页
        btnManage.setOnClickListener {
            startActivity(Intent(this, NewsManageActivity::class.java))
        }

        // 首次填充示例数据后加载
        newsViewModel.ensureSeedData {
            newsViewModel.loadAllNews()
            newsViewModel.loadCategories()
        }
    }

    override fun onResume() {
        super.onResume()
        // 从详情页/管理页返回时，按当前筛选条件刷新，保持列表与分类选中态一致
        applyFilter()
        newsViewModel.loadCategories()
    }

    private fun applyFilter() {
        val hasKeyword = currentKeyword.isNotEmpty()
        val hasCategory = currentCategory != "全部"
        when {
            hasCategory && hasKeyword -> newsViewModel.searchByCategory(currentCategory, currentKeyword)
            hasCategory -> newsViewModel.loadByCategory(currentCategory)
            hasKeyword -> newsViewModel.searchNews(currentKeyword)
            else -> newsViewModel.loadAllNews()
        }
    }

    private fun updateEmpty(isEmpty: Boolean) {
        tvEmpty.visibility = if (isEmpty) TextView.VISIBLE else TextView.GONE
    }

    companion object {
        const val EXTRA_NEWS_ID = "extra_news_id"
    }
}
