package com.example.newsapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.newsapp.data.entity.Favorite

@Dao
interface FavoriteDao {
    @Insert
    fun insertFavorite(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE userId = :userId AND newsId = :newsId")
    fun deleteFavorite(userId: Int, newsId: String?)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND newsId = :newsId)")
    fun isFavorited(userId: Int, newsId: String?): Boolean

    @Query("SELECT * FROM favorites WHERE userId = :userId")
    fun getFavoritesByUser(userId: Int): List<Favorite>

    /** 删除新闻时清理对应收藏记录，避免孤儿数据 */
    @Query("DELETE FROM favorites WHERE newsId = :newsId")
    fun deleteByNewsId(newsId: String)
}
