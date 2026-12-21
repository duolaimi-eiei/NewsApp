package com.example.newsapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.newsapp.data.entity.News

/**
 * 新闻 DAO（B 模块）。
 * 查询统一按发布时间倒序，保证列表顺序稳定。
 */
@Dao
interface NewsDao {
    @Insert
    fun insertNews(news: News)

    @Update
    fun updateNews(news: News)

    @Delete
    fun deleteNews(news: News)

    @Query("SELECT * FROM news ORDER BY publishTime DESC")
    fun getAllNews(): List<News>

    @Query("SELECT * FROM news WHERE id = :id LIMIT 1")
    fun getNewsById(id: String): News?

    @Query(
        "SELECT * FROM news WHERE title LIKE '%' || :keyword || '%' " +
            "OR content LIKE '%' || :keyword || '%' ORDER BY publishTime DESC"
    )
    fun searchNews(keyword: String): List<News>

    @Query("SELECT * FROM news WHERE category = :category ORDER BY publishTime DESC")
    fun getNewsByCategory(category: String): List<News>

    @Query(
        "SELECT * FROM news WHERE category = :category AND " +
            "(title LIKE '%' || :keyword || '%' OR content LIKE '%' || :keyword || '%') " +
            "ORDER BY publishTime DESC"
    )
    fun searchNewsByCategory(category: String, keyword: String): List<News>

    @Query("SELECT DISTINCT category FROM news WHERE category IS NOT NULL AND category != '' ORDER BY category")
    fun getAllCategories(): List<String>

    @Query("SELECT * FROM news WHERE id IN (:ids)")
    fun getNewsByIds(ids: List<String>): List<News>

    @Query("SELECT COUNT(*) FROM news")
    fun getCount(): Int
}
