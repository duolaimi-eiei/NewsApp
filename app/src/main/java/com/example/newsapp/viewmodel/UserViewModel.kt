package com.example.newsapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.newsapp.data.entity.User
import com.example.newsapp.data.repository.UserRepository

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserRepository(application)

    @JvmField
    var loginResult: MutableLiveData<User?> = MutableLiveData()

    @JvmField
    var registerResult: MutableLiveData<Boolean> = MutableLiveData()

    @JvmField
    var currentUser: MutableLiveData<User?> = MutableLiveData()

    fun login(username: String, password: String) {
        repository.login(username, password) { user ->
            loginResult.setValue(user)
        }
    }

    fun register(username: String, password: String) {
        val newUser = User(username, password)
        repository.register(newUser) { success ->
            registerResult.setValue(success)
        }
    }

    fun setCurrentUser(user: User?) {
        currentUser.setValue(user)
    }

    fun getCurrentUser(): User? = currentUser.value
}
