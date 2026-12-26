package com.example.newsapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.newsapp.data.entity.NewsNote

@Dao
interface NewsNoteDao {
    @Insert
    fun insertNote(note: NewsNote)

    @Delete
    fun deleteNote(note: NewsNote)

    @Query("SELECT * FROM news_notes WHERE newsId = :newsId AND userId = :userId ORDER BY createTime DESC")
    fun getNotes(newsId: String, userId: Int): List<NewsNote>

    @Query("SELECT * FROM news_notes WHERE userId = :userId ORDER BY createTime DESC")
    fun getNotesByUser(userId: Int): List<NewsNote>

    @Query("SELECT COUNT(*) FROM news_notes WHERE userId = :userId")
    fun countByUser(userId: Int): Int

    /** 删除新闻时清理对应用户笔记 */
    @Query("DELETE FROM news_notes WHERE newsId = :newsId")
    fun deleteByNewsId(newsId: String)
}
