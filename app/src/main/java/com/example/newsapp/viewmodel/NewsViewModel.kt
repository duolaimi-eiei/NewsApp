package com.example.newsapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.newsapp.data.entity.News
import com.example.newsapp.data.repository.NewsRepository

/**
 * 新闻 ViewModel（B 模块，Kotlin）。
 * 向界面暴露 LiveData，并转发业务调用到 NewsRepository。
 */
class NewsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NewsRepository(application)

    val allNews = MutableLiveData<List<News>>()
    val searchResult = MutableLiveData<List<News>>()
    val categories = MutableLiveData<List<String>>()
    val currentNews = MutableLiveData<News>()
    val operationResult = MutableLiveData<Boolean>()

    /** 首次启动时填充示例新闻 */
    fun ensureSeedData(onDone: (() -> Unit)? = null) {
        repository.ensureSeedData { onDone?.invoke() }
    }

    /** 查询全部新闻 */
    fun loadAllNews() {
        repository.getAllNews { allNews.value = it }
    }

    /** 关键词搜索 */
    fun searchNews(keyword: String) {
        repository.searchNews(keyword) { searchResult.value = it }
    }

    /** 分类筛选 */
    fun loadByCategory(category: String) {
        repository.getNewsByCategory(category) { searchResult.value = it }
    }

    /** 分类 + 关键词组合筛选 */
    fun searchByCategory(category: String, keyword: String) {
        repository.searchNewsByCategory(category, keyword) { searchResult.value = it }
    }

    /** 加载所有分类 */
    fun loadCategories() {
        repository.getAllCategories { categories.value = it }
    }

    /** 按 ID 查询新闻详情 */
    fun loadNewsById(id: String) {
        repository.getNewsById(id) { currentNews.value = it }
    }

    /** 按 ID 集合批量查询（供收藏列表解析内容） */
    fun loadNewsByIds(ids: List<String>) {
        repository.getNewsByIds(ids) { searchResult.value = it }
    }

    /** 新增新闻 */
    fun insertNews(news: News) {
        repository.insertNews(news) { operationResult.value = it }
    }

    /** 修改新闻 */
    fun updateNews(news: News) {
        repository.updateNews(news) { operationResult.value = it }
    }

    /** 删除新闻 */
    fun deleteNews(news: News) {
        repository.deleteNews(news) { operationResult.value = it }
    }
}
