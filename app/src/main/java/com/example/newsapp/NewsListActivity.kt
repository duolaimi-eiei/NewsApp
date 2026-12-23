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
import com.example.newsapp.data.entity.News
import com.example.newsapp.viewmodel.NewsViewModel
import kotlin.random.Random

/**
 * 新闻列表页（B 模块，Kotlin）。
 * 支持：全部列表、关键词搜索、分类筛选、分类+关键词组合、换一批、上拉加载更多、跳转详情、进入管理页。
 */
class NewsListActivity : AppCompatActivity() {

    private lateinit var newsViewModel: NewsViewModel
    private lateinit var newsAdapter: NewsAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var etSearch: EditText
    private lateinit var tvEmpty: TextView
    private lateinit var tvLoadMore: TextView

    private var currentCategory = "全部"
    private var currentKeyword = ""
    private var currentSource: List<News> = emptyList()
    private var visibleCount = PAGE_SIZE
    private var isLoadingMore = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news_list)

        etSearch = findViewById(R.id.etSearch)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvLoadMore = findViewById(R.id.tvLoadMore)
        val recyclerNews = findViewById<RecyclerView>(R.id.recyclerNews)
        val recyclerCategories = findViewById<RecyclerView>(R.id.recyclerCategories)
        val btnManage = findViewById<Button>(R.id.btnManage)
        val btnShuffle = findViewById<Button>(R.id.btnShuffle)

        newsViewModel = ViewModelProvider(this)[NewsViewModel::class.java]

        newsAdapter = NewsAdapter { news ->
            val intent = Intent(this, NewsDetailActivity::class.java)
            intent.putExtra(EXTRA_NEWS_ID, news.id)
            startActivity(intent)
        }
        val layoutManager = LinearLayoutManager(this)
        recyclerNews.layoutManager = layoutManager
        recyclerNews.adapter = newsAdapter

        // 上拉加载更多
        recyclerNews.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy <= 0 || isLoadingMore) return
                val lastVisible = layoutManager.findLastVisibleItemPosition()
                if (lastVisible >= newsAdapter.itemCount - 3 && hasMore()) {
                    isLoadingMore = true
                    visibleCount += PAGE_SIZE
                    renderPage()
                    recyclerView.post { isLoadingMore = false }
                }
            }
        })

        categoryAdapter = CategoryAdapter { category ->
            currentCategory = category
            applyFilter()
        }
        recyclerCategories.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerCategories.adapter = categoryAdapter

        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentKeyword = s?.toString()?.trim() ?: ""
                applyFilter()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        newsViewModel.allNews.observe(this) { list -> onSourceLoaded(list ?: emptyList()) }
        newsViewModel.searchResult.observe(this) { list -> onSourceLoaded(list ?: emptyList()) }
        newsViewModel.categories.observe(this) { list ->
            categoryAdapter.submitList(list ?: emptyList())
        }

        btnManage.setOnClickListener {
            startActivity(Intent(this, NewsManageActivity::class.java))
        }

        btnShuffle.setOnClickListener {
            if (currentSource.isEmpty()) {
                Toast.makeText(this, "暂无新闻可换", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            currentSource = currentSource.shuffled(Random(System.currentTimeMillis()))
            visibleCount = PAGE_SIZE
            renderPage()
            Toast.makeText(this, "已为你换一批", Toast.LENGTH_SHORT).show()
        }

        newsViewModel.ensureSeedData {
            newsViewModel.loadAllNews()
            newsViewModel.loadCategories()
        }
    }

    override fun onResume() {
        super.onResume()
        applyFilter()
        newsViewModel.loadCategories()
    }

    private fun onSourceLoaded(list: List<News>) {
        currentSource = list
        visibleCount = PAGE_SIZE
        renderPage()
    }

    private fun renderPage() {
        val page = currentSource.take(visibleCount)
        newsAdapter.submitList(page)
        updateEmpty(page.isEmpty())
        tvLoadMore.text = if (hasMore()) "上拉加载更多（已显示 ${page.size}/${currentSource.size}）"
        else if (currentSource.isEmpty()) ""
        else "已加载全部 ${currentSource.size} 条"
    }

    private fun hasMore(): Boolean = visibleCount < currentSource.size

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
        private const val PAGE_SIZE = 8
    }
}
