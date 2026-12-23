package com.example.newsapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 浏览历史（B 模块）：记录用户打开过的新闻，用于「最近阅读」与个人中心统计。
 */
@Entity(tableName = "browse_history")
data class BrowseHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val newsId: String,
    val userId: Int,
    val viewTime: Long
)
