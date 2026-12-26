package com.example.newsapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.newsapp.data.entity.NewsLike

@Dao
interface NewsLikeDao {
    @Insert
    fun insertLike(like: NewsLike)

    @Query("DELETE FROM news_likes WHERE newsId = :newsId AND userId = :userId")
    fun deleteLike(newsId: String, userId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM news_likes WHERE newsId = :newsId AND userId = :userId)")
    fun isLiked(newsId: String, userId: Int): Boolean

    @Query("SELECT COUNT(*) FROM news_likes WHERE newsId = :newsId")
    fun countByNews(newsId: String): Int

    @Query("SELECT COUNT(*) FROM news_likes WHERE userId = :userId")
    fun countByUser(userId: Int): Int

    @Query("SELECT * FROM news_likes WHERE userId = :userId ORDER BY createTime DESC")
    fun getLikesByUser(userId: Int): List<NewsLike>

    /** 删除新闻时清理对应点赞记录 */
    @Query("DELETE FROM news_likes WHERE newsId = :newsId")
    fun deleteByNewsId(newsId: String)
}
