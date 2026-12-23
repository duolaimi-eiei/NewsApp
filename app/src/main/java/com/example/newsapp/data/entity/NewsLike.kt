package com.example.newsapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 点赞记录（B 模块）：记录某用户对某条新闻点过赞，用于本地点赞计数与状态回显。
 */
@Entity(tableName = "news_likes")
data class NewsLike(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val newsId: String,
    val userId: Int,
    val createTime: Long
)
