package com.example.newsapp.data.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.newsapp.data.AppDatabase
import com.example.newsapp.data.dao.UserDao
import com.example.newsapp.data.entity.User
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class UserRepository(context: Context) {
    private val userDao: UserDao
    private val executorService: ExecutorService
    private val mainHandler: Handler

    init {
        val db = AppDatabase.getDatabase(context)
        userDao = db.userDao()
        executorService = Executors.newSingleThreadExecutor()
        mainHandler = Handler(Looper.getMainLooper())
    }

    fun login(username: String, password: String, callback: LoginCallback) {
        executorService.execute {
            val user = userDao.login(username, password)
            mainHandler.post { callback.onResult(user) }
        }
    }

    fun register(user: User, callback: RegisterCallback) {
        executorService.execute {
            val existing = userDao.findUserByUsername(user.username)
            if (existing != null) {
                mainHandler.post { callback.onResult(false) }
            } else {
                userDao.insertUser(user)
                mainHandler.post { callback.onResult(true) }
            }
        }
    }

    fun interface LoginCallback {
        fun onResult(user: User?)
    }

    fun interface RegisterCallback {
        fun onResult(success: Boolean)
    }
}
