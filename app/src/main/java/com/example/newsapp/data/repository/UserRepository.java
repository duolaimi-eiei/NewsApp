package com.example.newsapp.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.example.newsapp.data.AppDatabase;
import com.example.newsapp.data.dao.UserDao;
import com.example.newsapp.data.entity.User;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {
    private UserDao userDao;
    private ExecutorService executorService;
    private Handler mainHandler;

    public UserRepository(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        userDao = db.userDao();
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void login(String username, String password, LoginCallback callback) {
        executorService.execute(() -> {
            User user = userDao.login(username, password);
            mainHandler.post(() -> callback.onResult(user));
        });
    }

    public void register(User user, RegisterCallback callback) {
        executorService.execute(() -> {
            User existing = userDao.findUserByUsername(user.username);
            if (existing != null) {
                mainHandler.post(() -> callback.onResult(false));
            } else {
                userDao.insertUser(user);
                mainHandler.post(() -> callback.onResult(true));
            }
        });
    }

    public interface LoginCallback {
        void onResult(User user);
    }

    public interface RegisterCallback {
        void onResult(boolean success);
    }
}