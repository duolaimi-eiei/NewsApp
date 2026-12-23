package com.example.newsapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 我的笔记（B 模块）：用户对某条新闻记下的一句话，本地存储。
 */
@Entity(tableName = "news_notes")
data class NewsNote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val newsId: String,
    val userId: Int,
    val content: String,
    val createTime: Long
)
