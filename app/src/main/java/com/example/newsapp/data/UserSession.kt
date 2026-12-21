package com.example.newsapp.data

import androidx.lifecycle.MutableLiveData
import com.example.newsapp.data.entity.User

/**
 * 应用进程级会话单例（跨模块共享当前登录用户，Kotlin）。
 * 为解决 A 的 UserViewModel 只在单个 Activity 内有效的问题而引入：
 * 所有 UserViewModel 实例共享这里的 LiveData，登录一次，全应用可见。
 * 不持久化到磁盘；进程被杀后登录态清空。
 *
 * currentUser 类型为 MutableLiveData<User?>，与队友 Kotlin 版 UserViewModel 对齐。
 */
object UserSession {
    private val currentUserLiveData = MutableLiveData<User?>()

    @JvmStatic
    fun getCurrentUser(): MutableLiveData<User?> = currentUserLiveData

    @JvmStatic
    fun setCurrentUser(user: User?) {
        currentUserLiveData.value = user
    }

    @JvmStatic
    fun getUser(): User? = currentUserLiveData.value
}
