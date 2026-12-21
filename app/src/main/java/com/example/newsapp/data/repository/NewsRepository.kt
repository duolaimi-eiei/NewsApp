package com.example.newsapp.data.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.newsapp.data.AppDatabase
import com.example.newsapp.data.dao.NewsDao
import com.example.newsapp.data.entity.News
import java.util.UUID
import java.util.concurrent.Executors

/**
 * 新闻仓库（B 模块，Kotlin）。
 * 复用 AppDatabase 单例与 NewsDao，数据库操作放在后台线程，结果切回主线程回调。
 */
class NewsRepository(context: Context) {
    private val newsDao: NewsDao = AppDatabase.getDatabase(context).newsDao()
    private val executorService = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    /** 查询全部新闻 */
    fun getAllNews(callback: (List<News>) -> Unit) {
        executorService.execute {
            val list = newsDao.getAllNews()
            mainHandler.post { callback(list) }
        }
    }

    /** 按 ID 查询单条新闻 */
    fun getNewsById(id: String, callback: (News?) -> Unit) {
        executorService.execute {
            val news = newsDao.getNewsById(id)
            mainHandler.post { callback(news) }
        }
    }

    /** 关键词搜索（标题或正文） */
    fun searchNews(keyword: String, callback: (List<News>) -> Unit) {
        executorService.execute {
            val list = newsDao.searchNews(keyword)
            mainHandler.post { callback(list) }
        }
    }

    /** 分类筛选 */
    fun getNewsByCategory(category: String, callback: (List<News>) -> Unit) {
        executorService.execute {
            val list = newsDao.getNewsByCategory(category)
            mainHandler.post { callback(list) }
        }
    }

    /** 分类 + 关键词组合筛选 */
    fun searchNewsByCategory(category: String, keyword: String, callback: (List<News>) -> Unit) {
        executorService.execute {
            val list = newsDao.searchNewsByCategory(category, keyword)
            mainHandler.post { callback(list) }
        }
    }

    /** 获取所有分类 */
    fun getAllCategories(callback: (List<String>) -> Unit) {
        executorService.execute {
            val list = newsDao.getAllCategories()
            mainHandler.post { callback(list) }
        }
    }

    /** 按 ID 集合批量查询（收藏列表解析新闻内容用） */
    fun getNewsByIds(ids: List<String>, callback: (List<News>) -> Unit) {
        executorService.execute {
            val list = newsDao.getNewsByIds(ids)
            mainHandler.post { callback(list) }
        }
    }

    /** 新增新闻，生成 UUID 主键 */
    fun insertNews(news: News, callback: (Boolean) -> Unit) {
        executorService.execute {
            newsDao.insertNews(news.copy(id = UUID.randomUUID().toString()))
            mainHandler.post { callback(true) }
        }
    }

    /** 修改新闻 */
    fun updateNews(news: News, callback: (Boolean) -> Unit) {
        executorService.execute {
            newsDao.updateNews(news)
            mainHandler.post { callback(true) }
        }
    }

    /** 删除新闻 */
    fun deleteNews(news: News, callback: (Boolean) -> Unit) {
        executorService.execute {
            newsDao.deleteNews(news)
            mainHandler.post { callback(true) }
        }
    }

    /** 新闻条数 */
    fun getCount(callback: (Int) -> Unit) {
        executorService.execute {
            val count = newsDao.getCount()
            mainHandler.post { callback(count) }
        }
    }

    /** 首次启动时填充示例新闻（仅当表为空时） */
    fun ensureSeedData(onDone: (() -> Unit)? = null) {
        executorService.execute {
            if (newsDao.getCount() == 0) {
                val now = System.currentTimeMillis()
                val day = 24L * 60 * 60 * 1000
                newsDao.insertNews(
                    News(
                        "seed-tech-001", "移动应用开发进入 MVVM 时代",
                        "随着 Android 架构组件的普及，MVVM 配合 Room 数据库已成为本地数据驱动应用的主流选择。" +
                            "本文将结合 NewsApp 项目，讲解如何用 ViewModel 暴露 LiveData，让界面在数据变化时自动刷新。",
                        "科技", "课程组", now, ""
                    )
                )
                newsDao.insertNews(
                    News(
                        "seed-tech-002", "Room 数据库实战：从实体到 DAO",
                        "Room 是 Android 官方推荐的本地数据库框架，它在 SQLite 之上提供了编译期校验。" +
                            "通过 Entity 定义表结构，DAO 定义增删改查，Repository 统一封装数据源，层次清晰。",
                        "科技", "课程组", now - day, ""
                    )
                )
                newsDao.insertNews(
                    News(
                        "seed-campus-001", "校园新闻：图书馆延长开放时间",
                        "为满足同学们期末复习需求，图书馆自本周起将闭馆时间延长至晚上十一点。" +
                            "读者可通过移动端查询空余座位，并收藏感兴趣的通知。",
                        "校园", "校学生会", now - 2 * day, ""
                    )
                )
                newsDao.insertNews(
                    News(
                        "seed-campus-002", "移动应用开发课程大作业说明",
                        "本次大作业要求在原始 NewsApp 基础上完成重新实现，采用 MVVM 架构、Room 数据库与 Repository 层，" +
                            "并实现注册登录、新闻浏览、收藏与本地 CRUD 等功能。",
                        "校园", "授课教师", now - 3 * day, ""
                    )
                )
                newsDao.insertNews(
                    News(
                        "seed-life-001", "高效学习 Android 的五个习惯",
                        "第一，读懂官方文档；第二，坚持手写代码而非只复制；第三，善用 Logcat 定位问题；" +
                            "第四，理解生命周期；第五，养成提交 Git 的习惯。坚持下去，你会有明显进步。",
                        "生活", "学长寄语", now - 4 * day, ""
                    )
                )
                newsDao.insertNews(
                    News(
                        "seed-life-002", "从零理解 LiveData 与观察者模式",
                        "LiveData 是一种可观察的数据持有者，它遵循组件的生命周期，只在活跃状态下通知观察者，" +
                            "从而避免内存泄漏。在 MVVM 中，它常被用来把数据层的状态传递给界面。",
                        "生活", "技术博客", now - 5 * day, ""
                    )
                )
            }
            if (onDone != null) {
                mainHandler.post(onDone)
            }
        }
    }
}
