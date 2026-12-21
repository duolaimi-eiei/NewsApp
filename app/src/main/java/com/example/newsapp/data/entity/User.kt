package com.example.newsapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
class User(
    @field:PrimaryKey(autoGenerate = true)
    @JvmField
    var id: Int = 0,

    @JvmField
    var username: String? = null,

    @JvmField
    var password: String? = null
) {
    constructor(username: String?, password: String?) : this(0, username, password)
}
