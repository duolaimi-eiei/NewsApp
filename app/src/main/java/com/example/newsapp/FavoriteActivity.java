package com.example.newsapp;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.newsapp.data.entity.Favorite;
import com.example.newsapp.viewmodel.FavoriteViewModel;
import com.example.newsapp.viewmodel.UserViewModel;

import java.util.ArrayList;
import java.util.List;

public class FavoriteActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FavoriteViewModel favoriteViewModel;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorite);

        recyclerView = findViewById(R.id.recyclerViewFavorites);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        favoriteViewModel = new ViewModelProvider(this).get(FavoriteViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // 获取当前登录用户的ID（这里为了测试，如果没拿到ID就假设是1）
        int currentUserId = 1;
        if (userViewModel.getCurrentUser() != null) {
            currentUserId = userViewModel.getCurrentUser().id;
        }

        // 监听收藏列表数据变化
        favoriteViewModel.favoritesList.observe(this, favorites -> {
            if (favorites == null || favorites.isEmpty()) {
                Toast.makeText(this, "你还没有收藏任何新闻", Toast.LENGTH_SHORT).show();
            } else {
                // 这里通常需要写一个 Adapter 来显示列表。
                // 为了极简演示，这里先弹个 Toast 告诉你查到了几条数据。
                Toast.makeText(this, "查到了 " + favorites.size() + " 条收藏", Toast.LENGTH_SHORT).show();

                // TODO: 后续把 favorites 传给 Adapter 显示在界面上
            }
        });

        // 触发查询
        favoriteViewModel.getFavorites(currentUserId);
    }
}