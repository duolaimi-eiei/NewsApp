package com.example.newsapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.newsapp.data.dao.BrowseHistoryDao
import com.example.newsapp.data.dao.FavoriteDao
import com.example.newsapp.data.dao.NewsDao
import com.example.newsapp.data.dao.NewsLikeDao
import com.example.newsapp.data.dao.NewsNoteDao
import com.example.newsapp.data.dao.UserDao
import com.example.newsapp.data.entity.BrowseHistory
import com.example.newsapp.data.entity.Favorite
import com.example.newsapp.data.entity.News
import com.example.newsapp.data.entity.NewsLike
import com.example.newsapp.data.entity.NewsNote
import com.example.newsapp.data.entity.User

@Database(
    entities = [User::class, Favorite::class, News::class, NewsNote::class, NewsLike::class, BrowseHistory::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun newsDao(): NewsDao
    abstract fun newsNoteDao(): NewsNoteDao
    abstract fun newsLikeDao(): NewsLikeDao
    abstract fun browseHistoryDao(): BrowseHistoryDao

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
                    // B 模块加入 News/笔记/点赞/浏览历史表后版本 1→3；课程项目无真实用户数据，开发期重建即可
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
