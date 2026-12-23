package com.example.newsapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.newsapp.data.entity.News
import com.example.newsapp.data.entity.NewsNote
import com.example.newsapp.data.repository.InteractionRepository

/**
 * 互动 ViewModel（B 模块）：点赞、我的笔记、浏览历史与个人中心统计。
 */
class InteractionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = InteractionRepository(application)

    val likeState = MutableLiveData<InteractionRepository.LikeState>()
    val notes = MutableLiveData<List<NewsNote>>()
    val profileStats = MutableLiveData<InteractionRepository.ProfileStats>()
    val recentNews = MutableLiveData<List<News>>()
    val likedNews = MutableLiveData<List<News>>()
    val allNotes = MutableLiveData<List<Pair<NewsNote, String>>>()

    fun loadLikeState(newsId: String, userId: Int) {
        repository.getLikeState(newsId, userId) { likeState.value = it }
    }

    fun toggleLike(newsId: String, userId: Int) {
        repository.toggleLike(newsId, userId) { likeState.value = it }
    }

    fun loadNotes(newsId: String, userId: Int) {
        repository.getNotes(newsId, userId) { notes.value = it }
    }

    fun addNote(newsId: String, userId: Int, content: String, onDone: (() -> Unit)? = null) {
        repository.addNote(newsId, userId, content) {
            loadNotes(newsId, userId)
            onDone?.invoke()
        }
    }

    fun deleteNote(note: NewsNote, newsId: String, userId: Int) {
        repository.deleteNote(note) { loadNotes(newsId, userId) }
    }

    fun recordView(newsId: String, userId: Int) {
        repository.recordView(newsId, userId)
    }

    fun loadProfileStats(userId: Int) {
        repository.getProfileStats(userId) { profileStats.value = it }
    }

    fun loadRecentNews(userId: Int, limit: Int = 50) {
        repository.getRecentNews(userId, limit) { pairs ->
            val ids = pairs.map { it.first }
            repository.getNewsByIds(ids) { list ->
                val byId = list.associateBy { it.id }
                recentNews.value = ids.mapNotNull { byId[it] }
            }
        }
    }

    fun clearHistory(userId: Int, onDone: (() -> Unit)? = null) {
        repository.clearHistory(userId) {
            loadRecentNews(userId)
            onDone?.invoke()
        }
    }

    fun loadLikedNews(userId: Int) {
        repository.getLikedNews(userId) { likedNews.value = it }
    }

    fun loadAllNotes(userId: Int) {
        repository.getAllNotes(userId) { allNotes.value = it }
    }
}
