package com.example.newsapp.data.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.newsapp.data.AppDatabase
import com.example.newsapp.data.dao.UserDao
import com.example.newsapp.data.entity.User
import java.security.MessageDigest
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
            val user = userDao.login(username, hashPassword(password))
            mainHandler.post { callback.onResult(user) }
        }
    }

    fun register(user: User, callback: RegisterCallback) {
        executorService.execute {
            val existing = userDao.findUserByUsername(user.username)
            if (existing != null) {
                mainHandler.post { callback.onResult(false) }
            } else {
                val userToSave = User(user.id, user.username, hashPassword(user.password.orEmpty()))
                userDao.insertUser(userToSave)
                mainHandler.post { callback.onResult(true) }
            }
        }
    }

    fun getUserById(id: Int, callback: UserCallback) {
        executorService.execute {
            val user = userDao.findUserById(id)
            mainHandler.post { callback.onResult(user) }
        }
    }

    companion object {
        // 课程项目固定盐；登录与注册使用同一套拼接与哈希规则
        private const val PASSWORD_SALT = "NewsApp-CourseProject-2026"

        private fun hashPassword(password: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest((PASSWORD_SALT + password).toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { byte ->
                (byte.toInt() and 0xFF).toString(16).padStart(2, '0')
            }
        }
    }

    fun interface LoginCallback {
        fun onResult(user: User?)
    }

    fun interface RegisterCallback {
        fun onResult(success: Boolean)
    }

    fun interface UserCallback {
        fun onResult(user: User?)
    }
}
