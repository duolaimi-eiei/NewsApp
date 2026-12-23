package com.example.newsapp.data.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.newsapp.data.AppDatabase
import com.example.newsapp.data.entity.BrowseHistory
import com.example.newsapp.data.entity.NewsLike
import com.example.newsapp.data.entity.NewsNote
import java.util.concurrent.Executors

/**
 * 互动数据仓库（B 模块）：点赞、我的笔记、浏览历史与个人中心统计。
 * 全部本地 Room 存储、不联网；数据库操作在后台线程，结果切回主线程回调。
 */
class InteractionRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val noteDao = db.newsNoteDao()
    private val likeDao = db.newsLikeDao()
    private val historyDao = db.browseHistoryDao()
    private val favoriteDao = db.favoriteDao()
    private val newsDao = db.newsDao()
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    data class LikeState(val isLiked: Boolean, val count: Int)
    data class ProfileStats(val favorites: Int, val likes: Int, val notes: Int, val read: Int)

    /** 按用户查询点赞状态与点赞数 */
    fun getLikeState(newsId: String, userId: Int, callback: (LikeState) -> Unit) {
        executor.execute {
            val state = LikeState(likeDao.isLiked(newsId, userId), likeDao.countByNews(newsId))
            mainHandler.post { callback(state) }
        }
    }

    /** 切换点赞，返回切换后的状态 */
    fun toggleLike(newsId: String, userId: Int, callback: (LikeState) -> Unit) {
        executor.execute {
            if (likeDao.isLiked(newsId, userId)) {
                likeDao.deleteLike(newsId, userId)
            } else {
                likeDao.insertLike(NewsLike(0, newsId, userId, System.currentTimeMillis()))
            }
            val state = LikeState(likeDao.isLiked(newsId, userId), likeDao.countByNews(newsId))
            mainHandler.post { callback(state) }
        }
    }

    /** 查询某条新闻的笔记列表 */
    fun getNotes(newsId: String, userId: Int, callback: (List<NewsNote>) -> Unit) {
        executor.execute {
            val list = noteDao.getNotes(newsId, userId)
            mainHandler.post { callback(list) }
        }
    }

    /** 新增一条笔记 */
    fun addNote(newsId: String, userId: Int, content: String, callback: (() -> Unit)? = null) {
        executor.execute {
            noteDao.insertNote(NewsNote(0, newsId, userId, content, System.currentTimeMillis()))
            if (callback != null) mainHandler.post { callback() }
        }
    }

    /** 删除一条笔记 */
    fun deleteNote(note: NewsNote, callback: (() -> Unit)? = null) {
        executor.execute {
            noteDao.deleteNote(note)
            if (callback != null) mainHandler.post { callback() }
        }
    }

    /** 记录一次浏览 */
    fun recordView(newsId: String, userId: Int) {
        executor.execute {
            historyDao.insertHistory(BrowseHistory(0, newsId, userId, System.currentTimeMillis()))
        }
    }

    /** 查询最近阅读的新闻（按最近一次浏览时间倒序，去重） */
    fun getRecentNews(userId: Int, limit: Int, callback: (List<Pair<String, Long>>) -> Unit) {
        executor.execute {
            val list = historyDao.getRecentByUser(userId, limit).map { it.newsId to it.viewTime }
            mainHandler.post { callback(list) }
        }
    }

    /** 清空浏览历史 */
    fun clearHistory(userId: Int, callback: (() -> Unit)? = null) {
        executor.execute {
            historyDao.clearByUser(userId)
            if (callback != null) mainHandler.post { callback() }
        }
    }

    /** 个人中心统计：收藏数 / 点赞数 / 笔记数 / 已读篇数 */
    fun getProfileStats(userId: Int, callback: (ProfileStats) -> Unit) {
        executor.execute {
            val stats = ProfileStats(
                favorites = favoriteDao.getFavoritesByUser(userId).size,
                likes = likeDao.countByUser(userId),
                notes = noteDao.countByUser(userId),
                read = historyDao.countDistinctByUser(userId)
            )
            mainHandler.post { callback(stats) }
        }
    }

    /** 按新闻 ID 集合查询（最近阅读解析标题用） */
    fun getNewsByIds(ids: List<String>, callback: (List<com.example.newsapp.data.entity.News>) -> Unit) {
        executor.execute {
            val list = if (ids.isEmpty()) emptyList() else newsDao.getNewsByIds(ids)
            mainHandler.post { callback(list) }
        }
    }

    /** 我点赞过的新闻（按点赞时间倒序） */
    fun getLikedNews(userId: Int, callback: (List<com.example.newsapp.data.entity.News>) -> Unit) {
        executor.execute {
            val ids = likeDao.getLikesByUser(userId).map { it.newsId }
            val news = if (ids.isEmpty()) emptyList() else newsDao.getNewsByIds(ids)
            val byId = news.associateBy { it.id }
            val ordered = ids.mapNotNull { byId[it] }
            mainHandler.post { callback(ordered) }
        }
    }

    /** 我的全部笔记（按笔记时间倒序），附带关联新闻标题 */
    fun getAllNotes(userId: Int, callback: (List<Pair<NewsNote, String>>) -> Unit) {
        executor.execute {
            val notes = noteDao.getNotesByUser(userId)
            val ids = notes.map { it.newsId }.distinct()
            val news = if (ids.isEmpty()) emptyList() else newsDao.getNewsByIds(ids)
            val titleById = news.associate { it.id to it.title }
            val items = notes.map { it to (titleById[it.newsId] ?: "关联新闻已删除") }
            mainHandler.post { callback(items) }
        }
    }
}
