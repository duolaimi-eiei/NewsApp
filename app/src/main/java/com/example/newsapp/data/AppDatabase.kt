package com.example.newsapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.newsapp.data.dao.FavoriteDao
import com.example.newsapp.data.dao.NewsDao
import com.example.newsapp.data.dao.UserDao
import com.example.newsapp.data.entity.Favorite
import com.example.newsapp.data.entity.News
import com.example.newsapp.data.entity.User

@Database(entities = [User::class, Favorite::class, News::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun newsDao(): NewsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        @JvmStatic
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(AppDatabase::class.java) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "news_app_database"
                )
                    // B 模块加入 News 表后版本 1→2；课程项目无真实用户数据，开发期重建即可
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
