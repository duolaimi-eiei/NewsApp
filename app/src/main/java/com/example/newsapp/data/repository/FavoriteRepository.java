package com.example.newsapp.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.example.newsapp.data.AppDatabase;
import com.example.newsapp.data.dao.FavoriteDao;
import com.example.newsapp.data.entity.Favorite;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FavoriteRepository {
    private FavoriteDao favoriteDao;
    private ExecutorService executorService;
    private Handler mainHandler;

    public FavoriteRepository(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        favoriteDao = db.favoriteDao();
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void toggleFavorite(int userId, String newsId, ToggleCallback callback) {
        executorService.execute(() -> {
            boolean isFav = favoriteDao.isFavorited(userId, newsId);
            if (isFav) {
                favoriteDao.deleteFavorite(userId, newsId);
                mainHandler.post(() -> callback.onResult(false));
            } else {
                favoriteDao.insertFavorite(new Favorite(userId, newsId));
                mainHandler.post(() -> callback.onResult(true));
            }
        });
    }

    public void getFavorites(int userId, FavoritesCallback callback) {
        executorService.execute(() -> {
            List<Favorite> list = favoriteDao.getFavoritesByUser(userId);
            mainHandler.post(() -> callback.onResult(list));
        });
    }

    public interface ToggleCallback {
        void onResult(boolean isNowFavorited);
    }

    public interface FavoritesCallback {
        void onResult(List<Favorite> list);
    }
}