# B 模块交接说明（新闻模块）

> 作者：B（同学 B）
> 用途：说明 B 模块做了什么、哪些是开发时自行拍板的（需 A 确认）、改了 A 哪些文件。
> 本分支基于 A 的 Kotlin 版本（`refactor/kotlin-migration`）合并，已全量编译 + 单元测试 + 模拟器全流程验证通过。

---

## 一、B 模块完整功能

| 模块 | 文件 |
|---|---|
| 新闻数据层 | `data/entity/News.kt`、`data/dao/NewsDao.kt`、`data/repository/NewsRepository.kt`、`viewmodel/NewsViewModel.kt` |
| 新闻列表页 | `NewsListActivity.kt`（搜索 + 分类筛选 + 列表） |
| 新闻详情页 | `NewsDetailActivity.kt`（含收藏按钮） |
| 本地新闻管理 | `NewsManageActivity.kt`、`NewsEditActivity.kt`（增/删/改/查） |
| 个人中心 | `ProfileActivity.kt` |
| 适配器 | `adapter/NewsAdapter.kt`、`adapter/CategoryAdapter.kt` |
| 跨页面会话 | `data/UserSession.kt` |
| 单元测试 | `test/.../NewsModelUnitTest.kt` |

导航：主页"浏览新闻"→ 列表 → 详情；主页"个人中心"→ 收藏/新闻管理/退出登录。

## 二、需要 A 确认的「我自行拍板」事项

公约文档里标"待确认/待协商"、但我开发时自己定了的：

1. **News 表主键用 String**（对齐 `Favorite.newsId`，收藏对接不用转类型）。字段 7 个：`id/title/content/category/author/publishTime(Long)/imageUrl`，表名 `news`，新增时 id 用 UUID。
2. **数据库版本 1→2**，加了 `fallbackToDestructiveMigration()`（升级时清空旧数据重建）。理由：课程项目暂无真实用户数据。若 A 不想丢数据，需改正式 Migration。
3. **跨页面共享当前用户**：新增 `UserSession` 进程级单例，`UserViewModel.currentUser` 指向它。只存内存，进程被杀需重新登录，未做磁盘持久化。
4. **退出登录**：在 `UserViewModel` 加了 `logout()`，跳转登录页在个人中心页面做。
5. **判断是否已收藏**：在 `FavoriteRepository`/`FavoriteViewModel` 补了 `checkFavorite()` 和 `favoriteStatus`，详情页进入时回显按钮状态。
6. **示例新闻数据**：项目无网络新闻源，在 `NewsRepository` 内置 6 条示例新闻（科技/校园/生活），首次启动库为空时自动填充。分类筛选选项从这 6 条动态提取。
7. **个人中心只展示 username 和 id，不展示密码**（User 实体目前没有昵称/头像/邮箱字段）。
8. **全部用 Activity，未用 Fragment**；`MainActivity` 改成三入口主页（浏览新闻/我的收藏/个人中心）。

## 三、我按「维持现状」没做的（也请 A 知晓）

- `addFavorite`/`removeFavorite` 没做，只用现有 `toggleFavorite` 切换。
- 删除新闻/用户时没处理收藏记录，没加外键级联。
- 没加唯一索引（重复用户名、重复收藏仍可能发生）。
- 收藏没有时间字段、没有固定排序。
- 密码仍明文存储、没记住登录态。

## 四、我改过 A 的文件清单（请 A 留意合并冲突）

| 文件 | 改动 |
|---|---|
| `data/AppDatabase.kt` | 注册 News 表、newsDao()、版本 1→2、破坏性迁移 |
| `viewmodel/UserViewModel.kt` | currentUser 指向 UserSession + 加 logout() |
| `data/repository/FavoriteRepository.kt` | 加 checkFavorite() |
| `viewmodel/FavoriteViewModel.kt` | 加 checkFavorite() + favoriteStatus |
| `MainActivity.kt` | 改成三入口主页 |
| `AndroidManifest.xml` | 注册 5 个新页面 |
| `res/layout/activity_main.xml` | 主页布局 |
| `res/values/colors.xml` | 加统一 UI 配色 |
| `app/build.gradle` | 加 recyclerview/cardview/livedata 依赖（KSP 沿用 A 的配置） |

> 说明：`FavoriteActivity`（收藏列表页）仍属 A 负责，Adapter 未接入。B 提供了 `NewsDao.getNewsByIds()` / `NewsViewModel.loadNewsByIds()` 供 A 按 newsId 批量取新闻标题展示。
