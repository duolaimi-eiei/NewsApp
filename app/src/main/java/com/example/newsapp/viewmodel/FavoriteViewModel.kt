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

    // 详情页进入时查询得到的收藏状态，用于回显按钮
    @JvmField
    var favoriteStatus: MutableLiveData<Boolean> = MutableLiveData()

    // 供 B 模块详情页调用：查询当前用户是否已收藏该新闻
    fun checkFavorite(userId: Int, newsId: String) {
        repository.checkFavorite(userId, newsId) { isFav ->
            favoriteStatus.setValue(isFav)
        }
    }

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
