package com.example.newsapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
class Favorite(
    @field:PrimaryKey(autoGenerate = true)
    @JvmField
    var id: Int = 0,

    @JvmField
    var userId: Int = 0,

    @JvmField
    var newsId: String? = null
) {
    constructor(userId: Int, newsId: String?) : this(0, userId, newsId)
}
