package com.example.newsapp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.newsapp.data.entity.Favorite;
import java.util.List;

@Dao
public interface FavoriteDao {
    @Insert
    void insertFavorite(Favorite favorite);

    @Query("DELETE FROM favorites WHERE userId = :userId AND newsId = :newsId")
    void deleteFavorite(int userId, String newsId);

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND newsId = :newsId)")
    boolean isFavorited(int userId, String newsId);

    @Query("SELECT * FROM favorites WHERE userId = :userId")
    List<Favorite> getFavoritesByUser(int userId);
}

