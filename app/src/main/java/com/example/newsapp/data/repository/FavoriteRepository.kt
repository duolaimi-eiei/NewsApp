package com.example.newsapp.data.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.newsapp.data.AppDatabase
import com.example.newsapp.data.dao.FavoriteDao
import com.example.newsapp.data.entity.Favorite
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class FavoriteRepository(context: Context) {
    private val favoriteDao: FavoriteDao
    private val executorService: ExecutorService
    private val mainHandler: Handler

    init {
        val db = AppDatabase.getDatabase(context)
        favoriteDao = db.favoriteDao()
        executorService = Executors.newSingleThreadExecutor()
        mainHandler = Handler(Looper.getMainLooper())
    }

    fun toggleFavorite(userId: Int, newsId: String, callback: ToggleCallback) {
        executorService.execute {
            val isFav = favoriteDao.isFavorited(userId, newsId)
            if (isFav) {
                favoriteDao.deleteFavorite(userId, newsId)
                mainHandler.post { callback.onResult(false) }
            } else {
                favoriteDao.insertFavorite(Favorite(userId, newsId))
                mainHandler.post { callback.onResult(true) }
            }
        }
    }

    fun getFavorites(userId: Int, callback: FavoritesCallback) {
        executorService.execute {
            val list = favoriteDao.getFavoritesByUser(userId)
            mainHandler.post { callback.onResult(list) }
        }
    }

    // 查询某条新闻是否已收藏（详情页进入时回显按钮状态用）
    fun checkFavorite(userId: Int, newsId: String, callback: CheckCallback) {
        executorService.execute {
            val isFav = favoriteDao.isFavorited(userId, newsId)
            mainHandler.post { callback.onResult(isFav) }
        }
    }

    fun interface CheckCallback {
        fun onResult(isFavorited: Boolean)
    }

    fun interface ToggleCallback {
        fun onResult(isNowFavorited: Boolean)
    }

    fun interface FavoritesCallback {
        fun onResult(list: List<Favorite>)
    }
}
