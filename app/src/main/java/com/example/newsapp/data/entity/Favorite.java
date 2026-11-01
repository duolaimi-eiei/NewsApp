package com.example.newsapp.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorites")
public class Favorite {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int userId;
    public String newsId;

    public Favorite(int userId, String newsId) {
        this.userId = userId;
        this.newsId = newsId;
    }
}