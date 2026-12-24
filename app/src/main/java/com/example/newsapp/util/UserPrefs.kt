package com.example.newsapp.util

import android.content.Context

/**
 * 登录态本地存储工具类。
 * 只保存当前登录用户的 ID，用户资料仍以 Room 数据库为准。
 */
object UserPrefs {
    private const val PREF_NAME = "news_app_user_prefs"
    private const val KEY_CURRENT_USER_ID = "current_user_id"

    fun saveCurrentUserId(context: Context, userId: Int) {
        context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_CURRENT_USER_ID, userId)
            .apply()
    }

    fun getCurrentUserId(context: Context): Int? {
        val userId = context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_CURRENT_USER_ID, 0)
        return userId.takeIf { it > 0 }
    }

    fun clear(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_CURRENT_USER_ID)
            .apply()
    }
}
