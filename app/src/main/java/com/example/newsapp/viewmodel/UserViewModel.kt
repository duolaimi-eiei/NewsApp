package com.example.newsapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.newsapp.data.UserSession
import com.example.newsapp.data.entity.User
import com.example.newsapp.data.repository.UserRepository
import com.example.newsapp.util.UserPrefs

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserRepository(application)

    @JvmField
    var loginResult: MutableLiveData<User?> = MutableLiveData()

    @JvmField
    var registerResult: MutableLiveData<Boolean> = MutableLiveData()

    // 指向应用级会话单例，登录一次全应用可见（详情页收藏、个人中心都依赖它）
    @JvmField
    var currentUser: MutableLiveData<User?> = UserSession.getCurrentUser()

    // 根据本地保存的用户 ID 恢复登录态；user 为 null 表示记录已失效
    @JvmField
    var autoLoginResult: MutableLiveData<User?> = MutableLiveData()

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

    fun loadUserById(userId: Int) {
        repository.getUserById(userId) { user ->
            autoLoginResult.setValue(user)
        }
    }

    // 退出登录：清空本地登录态与跨页面共享的当前用户
    fun logout() {
        UserPrefs.clear(getApplication())
        UserSession.setCurrentUser(null)
    }
}
