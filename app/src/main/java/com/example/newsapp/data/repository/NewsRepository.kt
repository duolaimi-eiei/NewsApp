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
    private val db = AppDatabase.getDatabase(context)
    private val newsDao: NewsDao = db.newsDao()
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

    /** 删除新闻，并级联清理该新闻的收藏、点赞、笔记与浏览记录，避免孤儿数据与统计不一致 */
    fun deleteNews(news: News, callback: (Boolean) -> Unit) {
        executorService.execute {
            db.favoriteDao().deleteByNewsId(news.id)
            db.newsLikeDao().deleteByNewsId(news.id)
            db.newsNoteDao().deleteByNewsId(news.id)
            db.browseHistoryDao().deleteByNewsId(news.id)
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
                for (seed in SEED_NEWS) {
                    newsDao.insertNews(
                        News(
                            seed.id,
                            seed.title,
                            seed.content,
                            seed.category,
                            seed.author,
                            now - seed.daysAgo * day,
                            ""
                        )
                    )
                }
            }
            if (onDone != null) {
                mainHandler.post(onDone)
            }
        }
    }

    private data class Seed(
        val id: String,
        val title: String,
        val content: String,
        val category: String,
        val author: String,
        val daysAgo: Int
    )

    /** 内置示例新闻（纯本地，不联网；封面按 id 映射到本地矢量图） */
    private val SEED_NEWS = listOf(
        Seed("seed-tech-001", "移动应用开发进入 MVVM 时代",
            "随着 Android 架构组件的普及，MVVM 配合 Room 数据库已成为本地数据驱动应用的主流选择。" +
                "本文将结合 NewsApp 项目，讲解如何用 ViewModel 暴露 LiveData，让界面在数据变化时自动刷新。",
            "科技", "课程组", 0),
        Seed("seed-tech-002", "Room 数据库实战：从实体到 DAO",
            "Room 是 Android 官方推荐的本地数据库框架，它在 SQLite 之上提供了编译期校验。" +
                "通过 Entity 定义表结构，DAO 定义增删改查，Repository 统一封装数据源，层次清晰。",
            "科技", "课程组", 1),
        Seed("seed-tech-003", "Jetpack Compose 与传统 View 模式如何选择",
            "对于课程项目而言，传统 View 配合 XML 布局上手更快、资料更多；" +
                "而 Compose 以声明式写法见长。理解两种模式的差异，有助于根据项目规模做出合适选择。",
            "科技", "技术周刊", 2),
        Seed("seed-tech-004", "Kotlin 协程入门：让异步代码更简洁",
            "协程是 Kotlin 提供的轻量级线程方案，配合 suspend 关键字可以用同步的写法写异步逻辑，" +
                "在处理数据库查询与网络请求时尤为方便，是当代 Android 开发的必备技能。",
            "科技", "开发者社区", 4),
        Seed("seed-tech-005", "理解 LiveData 的生命周期感知能力",
            "LiveData 只在组件处于活跃状态时分发数据，自动解除观察，避免内存泄漏。" +
                "在 MVVM 架构中，它是连接 ViewModel 与界面的理想桥梁。",
            "科技", "技术博客", 6),
        Seed("seed-campus-001", "校园新闻：图书馆延长开放时间",
            "为满足同学们期末复习需求，图书馆自本周起将闭馆时间延长至晚上十一点。" +
                "读者可通过移动端查询空余座位，并收藏感兴趣的通知。",
            "校园", "校学生会", 1),
        Seed("seed-campus-002", "移动应用开发课程大作业说明",
            "本次大作业要求在原始 NewsApp 基础上完成重新实现，采用 MVVM 架构、Room 数据库与 Repository 层，" +
                "并实现注册登录、新闻浏览、收藏与本地 CRUD 等功能。",
            "校园", "授课教师", 2),
        Seed("seed-campus-003", "校园程序设计竞赛报名启动",
            "一年一度的程序设计竞赛开始报名，比赛涵盖算法、数据结构与工程实践多个方向，" +
                "欢迎对编程感兴趣的同学组队参加，优秀队伍将获得推荐与奖励。",
            "校园", "信息学院", 3),
        Seed("seed-campus-004", "冬季运动会赛程公布",
            "本届冬季运动会增设趣味接力与团队协作项目，赛程已在本周公布。" +
                "请各班级体委及时组织报名，赛前做好热身与安全准备。",
            "校园", "体育部", 5),
        Seed("seed-campus-005", "期末复习周自习室安排出炉",
            "教务处统筹开放多间自习教室，并延长供电与空调开放时间。" +
                "建议同学们合理安排复习计划，错峰使用自习资源，保持良好作息。",
            "校园", "教务处", 7),
        Seed("seed-life-001", "高效学习 Android 的五个习惯",
            "第一，读懂官方文档；第二，坚持手写代码而非只复制；第三，善用 Logcat 定位问题；" +
                "第四，理解生命周期；第五，养成提交 Git 的习惯。坚持下去，你会有明显进步。",
            "生活", "学长寄语", 3),
        Seed("seed-life-002", "从零理解观察者模式",
            "观察者模式定义了一种一对多的依赖关系，当一个对象状态改变时，所有依赖者都会得到通知。" +
                "它是理解 LiveData、事件总线等机制的理论基础。",
            "生活", "技术博客", 4),
        Seed("seed-life-003", "程序员的桌面效率小技巧",
            "合理用快捷键、保持终端整洁、给常用脚本做别名，能把重复劳动降到最低。" +
                "效率不是一次到位，而是每天整理一点点累积出来的。",
            "生活", "效率手册", 6),
        Seed("seed-life-004", "冬日养生：给长时间伏案的你",
            "长时间对着屏幕容易肩颈僵硬，建议每工作一小时起身活动五分钟，" +
                "注意补水与眼部休息，规律作息比任何补品都更有效。",
            "生活", "健康贴士", 8),
        Seed("seed-life-005", "如何做好一份课程设计报告",
            "清晰的目录、准确的技术说明与真实的运行截图，是报告得分的关键。" +
                "别忘了在结尾说明每位成员的分工与 AI 辅助的使用范围。",
            "生活", "学习指南", 9),
        Seed("seed-sports-001", "校篮球队斩获联赛开门红",
            "在昨晚举行的校际篮球联赛中，主队以微弱优势险胜对手，取得新赛季首胜。" +
                "队员们在关键时刻展现了出色的团队配合与心理素质。",
            "体育", "体育通讯", 2),
        Seed("seed-sports-002", "慢跑：最适合学生的有氧运动",
            "慢跑对场地要求低、强度可控，是提升心肺功能的入门选择。" +
                "建议从每周三次、每次二十分钟开始，循序渐进并注意跑前拉伸。",
            "体育", "运动科学", 5),
        Seed("seed-sports-003", "羽毛球社团招新进行中",
            "羽毛球社团面向全校招新，每周固定组织训练与友谊赛，无论基础如何都欢迎加入，" +
                "在挥拍之间结识志同道合的朋友。",
            "体育", "社团联合会", 7),
        Seed("seed-finance-001", "大学生如何建立个人预算意识",
            "记账是理财的第一步。把每月收支分类记录，能清楚看到钱花在了哪里，" +
                "再为必要开销与弹性消费设定比例，逐步养成量入为出的习惯。",
            "财经", "财经观察", 3),
        Seed("seed-finance-002", "认识复利：时间是最宝贵的本金",
            "复利的意义在于让收益再产生收益，越早开始、时间越长，效果越明显。" +
                "对年轻人而言，投资自身能力与知识体系，往往是最稳健的复利。",
            "财经", "财经观察", 6),
        Seed("seed-culture-001", "校园读书节：与经典同行",
            "本届读书节设置了主题书展、读书分享会与征文比赛，推荐书目涵盖文学、历史与科技，" +
                "鼓励同学们在碎片化阅读之外，静下心读完一本好书。",
            "文化", "图书馆", 4),
        Seed("seed-culture-002", "传统工艺展走进校园",
            "剪纸、陶艺、木版年画等非遗展品近日在艺术中心展出，同学们还可现场体验制作，" +
                "近距离感受传统手工艺的温度与匠心。",
            "文化", "文化艺术中心", 8),
        Seed("seed-culture-003", "独立电影放映夜本周开启",
            "学生影迷协会将于本周五晚放映一部经典独立影片，映后设有自由交流环节，" +
                "欢迎对影像表达感兴趣的同学前来参与讨论。",
            "文化", "影迷协会", 10),
        Seed("seed-tech-006", "Git 协作开发：从 add 到 pull request",
            "掌握 git add、commit、pull、push 与分支管理，是团队协作开发的基本功。" +
                "提交前先拉取最新代码、写清楚提交说明，能显著减少合并冲突。",
            "科技", "课程组", 11),
        Seed("seed-campus-006", "创新创业训练计划项目立项公示",
            "本年度大学生创新创业训练计划立项名单已公示，多个与移动应用、人工智能相关的项目获批，" +
                "学校将为入选团队提供指导与经费支持。",
            "校园", "科研处", 12),
        Seed("seed-life-006", "给大一新生的十条建议",
            "尽早确立目标、多动手实践、主动请教老师同学、保持运动与阅读，" +
                "大学四年是试错成本最低的阶段，大胆尝试、认真积累，时间会给出答案。",
            "生活", "学长寄语", 13)
    )
}
