package com.example.newsapp.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.newsapp.data.entity.Favorite;
import com.example.newsapp.data.repository.FavoriteRepository;
import java.util.List;

public class FavoriteViewModel extends AndroidViewModel {
    private FavoriteRepository repository;

    public MutableLiveData<List<Favorite>> favoritesList = new MutableLiveData<>();
    public MutableLiveData<Boolean> toggleResult = new MutableLiveData<>();

    public FavoriteViewModel(@NonNull Application application) {
        super(application);
        repository = new FavoriteRepository(application);
    }

    public void toggleFavorite(int userId, String newsId) {
        repository.toggleFavorite(userId, newsId, isFav -> toggleResult.setValue(isFav));
    }

    public void getFavorites(int userId) {
        repository.getFavorites(userId, list -> favoritesList.setValue(list));
    }
}