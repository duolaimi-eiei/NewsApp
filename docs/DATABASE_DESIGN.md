# 🗄️ DATABASE_DESIGN：NewsApp 数据库设计说明

> NewsApp 课程项目 · Room 本地数据库设计（A/B 共享）

## 1. 文档说明

- **适用仓库**：[duolaimi-eiei/NewsApp](https://github.com/duolaimi-eiei/NewsApp)
- **文档依据**：`refactor/kotlin-migration` 分支当前代码（基于 `main` 提交 `1ac1cbb`，A 模块已完成 Kotlin 迁移）以及 [README.md](../README.md)。本文只描述当前数据库实现和待协商的设计方案，不修改任何源代码。
- **状态标记**：

  | 标记 | 含义 |
  | --- | --- |
  | ✅ 现有实现 | 该对象或约束已在当前仓库代码中实现 |
  | 🧩 待协商设计 | 尚未实现，只是本文提出的建议；必须由 A、B 确认后再编码和迁移 |
  | ⚠️ 当前限制 | 现有实现存在缺口或风险 |

- **语言现状**：A 部分已从 Java 11 迁移为 Kotlin，实体、DAO、数据库与迁移类均使用 Kotlin 编写。当前通过 AGP 9.3.0 的**内置 Kotlin**（KGP 2.2.10，JVM target 11）编译，Room 2.6.1 使用 **KSP 2.3.16** 处理注解；业务与测试源文件均为 `.kt`，仓库中已没有 Java 业务源文件。[README.md](../README.md) 的技术栈已同步更新为 Kotlin。数据库名、版本号、表结构与 Room schema 均未改变。
- **News 模块现状**：当前仓库**没有** `News` 实体、`NewsDao`、`NewsRepository`、`NewsViewModel` 或对应数据表。本文中的 News 表字段全部标记为“待协商”，不代表已确定的设计。

## 2. 数据库基本信息

| 项目 | 当前值 | 依据 / 说明 |
| --- | --- | --- |
| 数据库名称 | `news_app_database` | `AppDatabase.getDatabase()` 中的 `databaseBuilder(..., "news_app_database")` |
| 当前版本号 | `1` | `@Database(entities = [User::class, Favorite::class], version = 1, exportSchema = false)` |
| 数据库类型 | Room（SQLite）本地数据库 | `Room.databaseBuilder` |
| Room 注解处理 | KSP 2.3.16（`ksp "androidx.room:room-compiler:2.6.1"`） | Kotlin 数据层使用 KSP 生成 Room 实现 |
| 当前已注册实体 | `User`、`Favorite` | `@Database.entities` |
| 当前已存在表 | `users`、`favorites` | `@Entity(tableName = "...")` |
| 当前 DAO | `UserDao`、`FavoriteDao` | `AppDatabase.userDao()`、`AppDatabase.favoriteDao()` |
| 数据库获取方式 | `AppDatabase.getDatabase(context: Context)` | Kotlin companion 中的 `@JvmStatic` 方法，静态单例，双重检查锁 |
| Schema 导出 | `exportSchema = false` | 当前不导出 schema JSON |
| 迁移配置 | 当前没有任何 `Migration` | `databaseBuilder(...).build()`，未调用 `addMigrations`，也未调用 `fallbackToDestructiveMigration` |
| 数据库文件路径 | 使用 Room 默认位置（应用私有目录） | 代码未自定义路径 |
| 数据来源 | 本地 Room 数据库 | 当前未接入网络新闻源 |

> 说明：当前数据库版本是 **1**。本文第 7 节提到的“版本 2”只是整合 News 后的升级建议，不是仓库现有值。

## 3. 数据表设计

### 3.1 User 用户表

- **实体类**：`com.example.newsapp.data.entity.User`
- **表名**：`users`
- **当前状态**：✅ 已实现
- **源码位置**：`app/src/main/java/com/example/newsapp/data/entity/User.kt`

| 字段 | Kotlin 类型 | Room / SQLite 约束 | 说明 | 状态 |
| --- | --- | --- | --- | --- |
| `id` | `Int` | `@PrimaryKey(autoGenerate = true)`，INTEGER 主键 | 用户主键，自增 | ✅ 现有 |
| `username` | `String?` | 无唯一约束、无索引；可空 TEXT | 用户名，用于登录和注册查重 | ✅ 现有 |
| `password` | `String?` | 无唯一约束、无索引；可空 TEXT | 密码；当前明文存储 | ✅ 现有 |

**当前实际约束**

- 主键只有 `id`，自增。
- `username` **没有唯一索引**；注册时依靠 `UserRepository.register` 先调用 `findUserByUsername` 再插入，属于应用层查重，不是数据库层保证。
- 没有外键、没有二级索引、没有 `@Index` 注解。
- `username`、`password` 在 Kotlin 中声明为 `String?`，对应生成的 `TEXT` 可空列；`id` 为非空 `Int`。迁移前后 Room schema 一致。
- 当前未定义昵称、头像、邮箱、注册时间等字段。

**可考虑的设计（均未实现，待商议）**

- 为 `username` 增加唯一索引，防止并发下重复用户名（需同时处理注册失败结果和存量重复数据）。
- 密码加密/哈希存储：当前 `password` 为明文，属于 ⚠️ 安全隐患；是否在本课程项目中处理需双方确认。
- 若个人中心需要昵称、头像等资料，需要扩展字段并升级数据库；当前 `User` 只有 `id`、`username`、`password`。

### 3.2 Favorite 收藏表

- **实体类**：`com.example.newsapp.data.entity.Favorite`
- **表名**：`favorites`
- **当前状态**：✅ 已实现
- **源码位置**：`app/src/main/java/com/example/newsapp/data/entity/Favorite.kt`

| 字段 | Kotlin 类型 | Room / SQLite 约束 | 说明 | 状态 |
| --- | --- | --- | --- | --- |
| `id` | `Int` | `@PrimaryKey(autoGenerate = true)`，INTEGER 主键 | 收藏记录主键，自增 | ✅ 现有 |
| `userId` | `Int` | 无外键、无索引；非空 INTEGER | 逻辑关联 `users.id` | ✅ 现有 |
| `newsId` | `String?` | 无外键、无索引；可空 TEXT | 逻辑关联 News 的标识；字符串类型 | ✅ 现有 |

**当前实际约束**

- 主键只有 `id`，自增。
- **没有** `(userId, newsId)` 唯一约束；同一用户对同一 `newsId` 在表结构上可以插入多条记录。
- **没有** 外键；`userId` 和 `newsId` 只是普通列。
- **没有** 二级索引。
- 当前没有收藏时间（`createdAt`）字段，也没有收藏状态等其他字段。
- 当前 `FavoriteRepository.toggleFavorite` 会在插入前调用 `isFavorited(userId, newsId)` 判断，已存在则删除、否则插入，这是应用层避免重复的逻辑；数据库本身并不阻止重复插入。

**可考虑的设计（均未实现，待商议）**

- 增加 `(userId, newsId)` 复合唯一索引，从数据库层保证“同一用户不能重复收藏同一条新闻”。
- 增加到 `users.id` 和 News 主键的外键及删除策略（级联或手动清理）。
- 如需要按收藏时间倒序展示，增加收藏时间字段（例如 `createdAt: Long`）并为查询增加 `ORDER BY`；当前没有该字段，排序不确定。

### 3.3 News 新闻表（待协商）

**当前状态**：🧩 待协商。当前仓库没有 `News` 实体、表或 DAO，以下内容全部是建议草案，**不是现有结构**。

- **建议实体类**：`com.example.newsapp.data.entity.News`（B 创建，具体包名由 B 确认）
- **建议表名**：`news`（待确认；也可由 B 按实体默认命名规则确定）
- **建议主键**：`id: String`，以便与现有 `Favorite.newsId: String` 直接对应。

| 建议字段 | 建议类型 | 建议约束 | 用途 | 状态 |
| --- | --- | --- | --- | --- |
| `id` | `String` | 主键 | 新闻唯一标识；需与 `Favorite.newsId` 类型、取值一致 | 🧩 待协商 |
| `title` | `String` | 非空 | 新闻列表、详情标题、搜索 | 🧩 待协商 |
| `content` | `String` | 非空 | 新闻详情正文、搜索 | 🧩 待协商 |
| `category` | `String` | 非空（或允许空串） | 分类筛选 | 🧩 待协商 |
| `author` | `String` | 可空 | 作者/来源展示 | 🧩 待协商 |
| `publishTime` | `Long` | 可空或非空 | 发布时间展示、列表排序 | 🧩 待协商 |
| `imageUrl` | `String` | 可空 | 列表/详情配图 | 🧩 待协商 |

**说明**

- 以上字段只覆盖“新闻列表、详情、搜索、分类筛选、本地 CRUD”所需的最小信息；是否增加摘要、来源、状态、更新时间等字段由 B 提出。
- `id` 的类型必须与 `Favorite.newsId` 兼容。当前 `Favorite.newsId` 是 `String`，**建议** News 主键也使用 `String`。如果 B 选择其他主键类型，`FavoriteViewModel` 接收到的 `newsId` 仍为 `String`，必须约定稳定的转换规则。
- 如需提升搜索性能，可考虑为 `category`、`publishTime` 建索引，或对标题/正文使用 Room FTS；当前未确定，不能视为已设计。
- News 的字段、表名、索引和主键必须在 B 提交实体与 DAO 前确认，再交给 A 接入 `AppDatabase`。

## 4. 表关系与 ER 图

### 4.1 当前实际关系

当前只有 `users` 和 `favorites` 两张表，关系是逻辑上的“一个用户拥有多条收藏记录”，**没有数据库外键**：

```mermaid
erDiagram
    USER ||--o{ FAVORITE : "userId（逻辑关联，无外键）"
    USER {
        int id PK "自增主键"
        string username "无唯一索引"
        string password "当前明文存储"
    }
    FAVORITE {
        int id PK "自增主键"
        int userId "逻辑关联 User.id，无外键"
        string newsId "逻辑关联 News 标识，无外键"
    }
```

- 一张 `favorites` 记录通过 `userId` 归属于一个用户；一个用户可拥有多条 `favorites` 记录。
- `newsId` 目前没有对应的 News 表可供约束；它只保存新闻标识，可能对应未来 News 的主键。
- 由于没有外键，删除用户或未来删除新闻时，收藏记录不会由数据库自动清理。

### 4.2 目标设计（包含待协商的 News 表）

下图展示引入 News 后建议的关系。**其中 News 实体、外键、级联和唯一索引都不是当前实现**，需要按第 9 节确认后再实现：

```mermaid
erDiagram
    USER ||--o{ FAVORITE : "拥有收藏（目标设计）"
    NEWS ||--o{ FAVORITE : "被收藏（目标设计）"
    USER {
        int id PK "现有主键"
        string username "建议唯一，待协商"
        string password "现有字段"
    }
    FAVORITE {
        int id PK "现有主键"
        int userId FK "建议外键，待协商"
        string newsId FK "建议外键，待协商"
    }
    NEWS {
        string id PK "建议主键，待协商"
        string title "建议字段，待协商"
        string content "建议字段，待协商"
        string category "建议字段，待协商"
        string author "建议可空，待协商"
        long publishTime "建议字段，待协商"
        string imageUrl "建议可空，待协商"
    }
```

**逻辑关系**：

| 关系 | 基数 | 实现方式（当前） | 建议（目标，待协商） |
| --- | --- | --- | --- |
| User — Favorite | 1 对多 | `Favorite.userId` 保存 `User.id`，无外键 | `userId` 外键指向 `users.id` |
| News — Favorite | 1 对多 | 无 News 表；`Favorite.newsId` 暂存字符串 | `newsId` 外键指向 News 主键（建议同为 String） |
| User — News | 多对多（通过 Favorite 间接实现） | 尚无完整实现 | 由 Favorite 作为关联表 |

**“一个用户可以收藏多条新闻”**：`favorites` 中同一个 `userId` 可以出现在多行，只要 `newsId` 不同；因此不能对 `userId` 单独建立唯一约束。

**“一条新闻可以被多个用户收藏”**：`favorites` 中同一个 `newsId` 可以出现在多行，只要 `userId` 不同；因此不能对 `newsId` 单独建立唯一约束。

**“同一用户不能重复收藏同一条新闻”**：需要约束的是 `(userId, newsId)` 这一组合，而不是单独的某一列。当前只有应用层“先查后插”逻辑，建议增加数据库复合唯一约束，见第 5、6 节。

## 5. 主键、外键、索引与唯一约束

### 5.1 约束现状与建议总表

| 对象 | 约束类型 | 当前状态 | 目标建议 | 状态 |
| --- | --- | --- | --- | --- |
| `users.id` | 主键 | INTEGER 主键，自增 | 保持 | ✅ 已有 |
| `favorites.id` | 主键 | INTEGER 主键，自增 | 保持（可继续使用代理主键） | ✅ 已有 |
| `favorites(userId, newsId)` | 复合唯一约束 | 无 | 增加复合唯一索引，防止重复收藏 | 🧩 待协商 |
| `favorites.userId` | 外键 → `users.id` | 无 | 建议增加；删除策略待定（建议 `CASCADE`） | 🧩 待协商 |
| `favorites.newsId` | 外键 → `news.id` | 无（News 未实现） | News 实现后再加；删除策略待定 | 🧩 待协商 |
| `favorites.userId` | 普通索引 | 无 | 复合唯一索引的最左列可覆盖按用户查询 | 🧩 随唯一索引一并实现 |
| `favorites.newsId` | 普通索引 | 无 | 若按新闻删除/反向查询，建议单独建索引 | 🧩 待协商 |
| `users.username` | 唯一约束 | 无 | 建议增加唯一索引，防止重复用户名 | 🧩 待协商 |
| `news.id` | 主键 | News 表不存在 | 建议 String 主键 | 🧩 待协商 |
| `news.category` | 普通索引 | News 表不存在 | 如按分类筛选量大可考虑 | 🧩 待协商 |
| `news.publishTime` | 普通索引 | News 表不存在 | 如按时间排序可考虑 | 🧩 待协商 |
| `news.title` / `news.content` | 搜索索引 / FTS | News 表不存在 | 当前未定；可先用 `LIKE`，量大再评估 FTS | 🧩 待协商 |

### 5.2 建议的 Favorite 约束写法（示意，不是现有代码）

如果双方确认要由数据库强制“同一用户不能重复收藏同一条新闻”，可参考下面的 Room 注解方向。它依赖 `News` 实体已经存在，且当前 `Favorite.kt` 中**没有**这些注解：

```kotlin
// 建议示意：待 News 实体字段、主键类型和删除策略确认后再实现，当前仓库不存在以下写法
@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = News::class,
            parentColumns = ["id"],
            childColumns = ["newsId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId", "newsId"], unique = true),
        Index(value = ["newsId"])
    ]
)
class Favorite {
    // 当前字段：id、userId、newsId
}
```

> 注意：外键要求父表（`news`）先存在，且 News 主键与 `Favorite.newsId` 类型一致。Room 要求在子表上为外键列建立索引；增加这些约束需要数据库迁移，不能只改实体注解。

### 5.3 收藏约束的专项结论

| 要求 | 设计结论 | 当前是否由数据库保证 |
| --- | --- | --- |
| 一个用户可以收藏多条新闻 | 不对 `userId` 单独加唯一约束；同一个 `userId` 可对应多个不同 `newsId` | ✅ 表结构允许（但当前 News 未接入） |
| 一条新闻可以被多个用户收藏 | 不对 `newsId` 单独加唯一约束；同一个 `newsId` 可对应多个不同 `userId` | ✅ 表结构允许（News 未接入） |
| 同一用户不能重复收藏同一条新闻 | 对 `(userId, newsId)` 增加复合唯一约束 | ❌ 当前只有 `FavoriteRepository.toggleFavorite` 的应用层判断；表结构未强制 |

**存量的重复数据处理**：如果直接对现有 `favorites` 增加唯一索引，而表中已经存在重复的 `(userId, newsId)`，迁移会失败。升级前需要先按 `(userId, newsId)` 去重（保留哪一条、`id` 如何处理需确认），再创建唯一索引。

## 6. AppDatabase 的统一整合方式

### 6.1 当前实现

- **文件**：`app/src/main/java/com/example/newsapp/data/AppDatabase.kt`
- **维护人**：A
- **当前注册实体**：`User`、`Favorite`
- **当前 DAO**：`UserDao`、`FavoriteDao`
- **当前版本**：`1`
- **获取方式**：`AppDatabase.getDatabase(context)`
- **单例实现**：`@Volatile private var INSTANCE` + `synchronized` + 双重检查；`@JvmStatic` 保留静态调用方式

当前代码的核心结构（节选）：

```kotlin
@Database(entities = [User::class, Favorite::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun favoriteDao(): FavoriteDao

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
                ).build().also { INSTANCE = it }
            }
        }
    }
}
```

A 的 `UserRepository` 和 `FavoriteRepository` 在构造时通过 `AppDatabase.getDatabase(context)` 获取数据库，再分别取得 `userDao()`、`favoriteDao()`。B 的 `NewsRepository` 完成后也应使用**同一个** `AppDatabase` 单例，不要另建一个数据库。

### 6.2 News 接入 AppDatabase 的流程（待执行）

**唯一写入者原则**：`AppDatabase.kt` 由 A 统一修改；B 负责提供 `News` 实体和 `NewsDao`，不直接修改 `AppDatabase.kt`。

建议流程：

1. **B 完成 News 实体与 DAO**：在 B 分支提交 `News.kt` 和 `NewsDao.kt`，明确表名、字段、主键、索引和约束，并通知 A。
2. **双方评审 News 结构**：确认第 3.3、第 5 节中的待协商项，尤其是主键类型、唯一索引和外键。
3. **A 修改 `AppDatabase`**：
   - 导入 `News`、`NewsDao`；
   - 将 `News::class` 加入 `@Database(entities = [...])`；
   - 增加 `abstract fun newsDao(): NewsDao`（命名沿用现有风格，建议 `newsDao()`，待确认）；
   - 更新 `version`；
   - 提供并注册对应迁移。
4. **B 的 `NewsRepository` 通过 `AppDatabase.getDatabase(context).newsDao()` 访问 News 数据**，使用与 A 相同的单例。
5. **A 联调与迁移测试**：验证旧版本用户/收藏数据保留、News 表创建成功、唯一约束生效。
6. **更新文档**：将本文中“待协商”的状态更新为“已实现”，并记录实际版本号和迁移。

**避免冲突**：B 提供 News 文件时不要同时修改 `AppDatabase.kt`；A 合并 News 接入时，相关改动应放在同一个联调分支/PR 中，并在提交说明中注明数据库版本变化。`AndroidManifest.xml`、Gradle 等公共文件也由 A 统筹，具体约定见 `docs/API_INTERFACE.md`。

## 7. Room 数据库升级与版本管理

### 7.1 当前状态

- 当前版本号为 `1`。
- 当前 `databaseBuilder(...).build()` **没有**调用 `addMigrations(...)`，也**没有**调用 `fallbackToDestructiveMigration()`。
- 当前 `exportSchema = false`，仓库中不保存 Room 生成的 schema JSON。
- 当前没有迁移测试。

**这意味着**：如果直接修改实体结构并提升版本号，而应用已经安装过旧版本（数据库版本 1），Room 找不到从 1 到新版本的迁移时会启动失败，不会自动重建表。不要只改 `version` 而不配置迁移。

### 7.2 版本管理规则

1. **任何会改变数据库结构的修改都要提升版本号**：包括新增/删除表、增删字段、改字段类型、改主键、增删索引、唯一约束、外键等。
2. **已发布/已安装的版本必须提供迁移路径**：例如从版本 1 到版本 2 使用 `Migration(1, 2)`，并通过 `databaseBuilder(...).addMigrations(MIGRATION_1_2)` 注册。
3. **不要在生产/提交版本中依赖破坏性迁移**：`fallbackToDestructiveMigration()` 会删除已有用户、收藏和新闻数据；开发阶段是否临时允许，需要 A、B 明确并记录。
4. **迁移前处理存量数据**：增加唯一索引前先去重；增加外键前确保子表没有孤儿数据；改变主键或增加外键可能需要重建表并复制数据（SQLite 对修改约束有限制，Room 迁移通常采用“建新表 → 复制数据 → 删除旧表 → 重命名”的方式）。
5. **建议开启 Schema 导出与迁移测试**：将 `exportSchema` 设为 `true` 并在 Gradle 中配置 schema 目录，使用 `MigrationTestHelper` 覆盖迁移测试；当前仓库均未实现，属于建议。
6. **A 统一维护版本**：每次版本变化由 A 负责修改 `AppDatabase` 并记录，B 提供 News 侧的结构变更需求，避免出现多个版本号或迁移冲突。

### 7.3 下一次升级的建议范围（待确认，当前未实现）

| 变更 | 建议动作 | 风险 / 注意事项 |
| --- | --- | --- |
| 新增 News 表 | 在 `@Database.entities` 加入 `News::class`，添加 `newsDao()`，版本 1 → 2 | News 字段与主键仍需 B 确认；需提供建表迁移 |
| `favorites` 增加 `(userId, newsId)` 唯一索引 | 先按组合去重，再创建唯一索引 | 存量重复数据会导致建索引失败；重复记录保留哪条需确认 |
| `favorites` 增加外键 | 待 News 表存在后，按 SQLite 要求重建表并复制数据 | 需要先确认删除策略（`CASCADE` 或手动清理） |
| `users.username` 增加唯一索引 | 先去重，再建唯一索引；注册逻辑处理冲突 | 存量重复用户名需处理 |
| 视需要增加 News 索引 | 按 B 的查询需求增加 `category`、`publishTime` 等索引 | 索引不是功能必需，但影响筛选/排序性能 |
| 收藏排序/时间字段 | 如增加 `createdAt`，同时调整查询 `ORDER BY` | 属于功能/结构扩展，需双方确认 |

> 上表的“版本 1 → 2”只是建议方案。实际是否升级到 2、一次性包含哪些变更，应由 A 在整合时确认并记录在提交说明中。

## 8. 语言、文档与任务背景状态

| 项目 | 当前情况 | 说明 |
| --- | --- | --- |
| 开发语言 | Kotlin（AGP 内置 Kotlin，KGP 2.2.10，JVM target 11） | A 模块 Java 业务代码与默认测试已全部迁移；Room 使用 KSP 2.3.16；仓库中无 Java 业务源文件 |
| 数据库版本 | 1 | 未变；升级建议见第 7 节 |
| News 表 | 不存在 | B 负责，尚未实现；所有 News 字段仍标记为待协商 |
| README | 已更新为 Kotlin/KSP 技术栈 | 与当前实现一致 |
| 接口文档 | `docs/API_INTERFACE.md` 已同步 Kotlin 签名与调用示例 | 接口语义和待确认项保持不变 |

## 9. 待 A、B 共同确认的问题

| 序号 | 待确认问题 | 影响 | 建议确认方 |
| --- | --- | --- | --- |
| 1 | News 的最终字段、字段类型、能否为空、表名和主键类型；是否采用 `String id` 以匹配 `Favorite.newsId`？ | 决定 News 表结构和 `AppDatabase` 注册内容 | B 提出，A 确认 |
| 2 | 是否给 `favorites` 增加 `(userId, newsId)` 唯一索引？重复数据如何清理？ | 这是“同一用户不能重复收藏同一条新闻”的数据库层保证；涉及迁移 | A、B |
| 3 | `Favorite.userId` 和 `Favorite.newsId` 是否增加数据库外键？删除 User/News 时采用 `CASCADE` 还是应用层手动清理？ | 影响数据一致性、删除逻辑和迁移复杂度 | A、B |
| 4 | `users.username` 是否增加唯一索引？现有重复用户名如何处理？注册失败时返回什么？ | 影响注册逻辑和迁移 | A、B |
| 5 | 收藏列表是否需要 `createdAt` 时间字段及固定排序？当前无时间字段、SQL 无 `ORDER BY`。 | 影响 Favorite 表结构、查询和迁移 | A、B |
| 6 | News 是否需要索引或 FTS 来做分类筛选、时间排序、关键词搜索？ | 影响 News 表索引/DAO 查询和性能 | B 提出，A 确认 |
| 7 | `AppDatabase` 的版本升级策略：是否允许开发阶段破坏性重建？是否开启 `exportSchema`、加入迁移测试？ | 决定旧数据是否保留和升级可靠性 | A（B 配合） |
| 8 | 是否需要在 `Favorite` 中增加收藏时间、新闻标题快照等冗余字段？ | 当前 Favorite 只保存 `userId`、`newsId`；增加字段可减少联表，但会引入数据一致性问题 | A、B |
| 9 | 现有字段是否补充更严格的非空约束（Kotlin 字段当前按 schema 保留可空类型）、密码是否加密存储、是否扩展个人资料字段？ | 涉及 User 表结构、安全性和迁移；当前均未实现 | A、B |

## 10. 变更记录

| 版本 | 日期 | 说明 |
| --- | --- | --- |
| v1.0 | 2026-12-18 | 初版。基于 `main` 分支（提交 `34c619e`）现有 `User`、`Favorite`、`AppDatabase`、DAO 与 Repository 代码整理；News 表字段和所有建议约束均标记为待协商。 |
| v1.1 | 2026-12-21 | 同步 A 模块 Kotlin 迁移后的代码与文档：更新字段类型、AppDatabase 示例和 KSP 注解处理说明；数据库版本、表结构、建议约束与待协商项未变。 |
