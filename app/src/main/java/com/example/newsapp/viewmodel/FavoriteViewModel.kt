package com.example.newsapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.newsapp.data.entity.Favorite
import com.example.newsapp.data.repository.FavoriteRepository

class FavoriteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FavoriteRepository(application)

    @JvmField
    var favoritesList: MutableLiveData<List<Favorite>> = MutableLiveData()

    @JvmField
    var toggleResult: MutableLiveData<Boolean> = MutableLiveData()

    fun toggleFavorite(userId: Int, newsId: String) {
        repository.toggleFavorite(userId, newsId) { isFav ->
            toggleResult.setValue(isFav)
        }
    }

    fun getFavorites(userId: Int) {
        repository.getFavorites(userId) { list ->
            favoritesList.setValue(list)
        }
    }
}
