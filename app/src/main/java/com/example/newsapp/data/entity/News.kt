package com.example.newsapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 新闻实体（B 模块）。
 * 主键 id 使用 String，与 Favorite.newsId 保持一致，收藏对接无需类型转换。
 */
@Entity(tableName = "news")
data class News(
    @PrimaryKey
    val id: String,
    val title: String,
    val content: String,
    val category: String,
    val author: String,
    val publishTime: Long,
    val imageUrl: String
)
