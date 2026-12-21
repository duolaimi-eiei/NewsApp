# 🔌 API_INTERFACE：A/B 模块接口说明

> NewsApp 课程项目 · A（用户与收藏）与 B（新闻业务）接口契约

## 1. 文档说明

- **适用仓库**：[duolaimi-eiei/NewsApp](https://github.com/duolaimi-eiei/NewsApp)
- **文档依据**：`refactor/kotlin-migration` 分支当前代码（基于 `main` 提交 `1ac1cbb`，A 模块已完成 Kotlin 迁移）以及 [README.md](../README.md)。B 的 News 模块尚未提交到仓库。
- **状态标记**：

  | 标记 | 含义 |
  | --- | --- |
  | ✅ 已有接口 | 代码已在当前仓库分支中，方法签名和行为可直接从当前源码核对 |
  | 🧩 建议接口 | **尚未实现**，仅为双方约定建议；需确认并由 A 实现、合并后才能调用 |
  | ⚠️ 现有实现限制 | 代码已存在，但当前行为不完整，不能直接按理想方式使用 |

- **语言现状**：A 部分已全部从 Java 11 迁移为 Kotlin。当前使用 **AGP 9.3.0 内置 Kotlin**（KGP 2.2.10，JVM target 11），Room 2.6.1 使用 **KSP 2.3.16** 处理注解；业务与测试源文件均为 `.kt`，仓库中已没有 Java 业务源文件。本文的“已有接口”均以当前 Kotlin 源码为准，Kotlin 调用约定见[第 8 节](#8-kotlin-调用约定)。
- **调用原则**：
  - B 只通过 A 提供的 ViewModel 公共方法和 `LiveData` 交互，不直接创建 `UserRepository`、`FavoriteRepository`，也不直接使用 DAO 或修改 A 的数据库代码。
  - 所有异步结果通过主线程的 `LiveData` 回调返回；B 不应该在主线程直接访问数据库。
  - A 不修改 B 的 News 模块；B 不修改 A 的 User、Favorite 模块。确需修改对方文件时，先在 Issue 或 PR 中说明。
  - 不直接向 `main` 提交；共享文件的修改规则见[第 2.3、2.4 节](#23-文件归属与共同维护文件)。

## 2. 职责边界

### 2.1 A 负责

- `User`、`Favorite` 的 Entity 与 DAO。
- `UserRepository`、`FavoriteRepository`。
- `UserViewModel`、`FavoriteViewModel`。
- 用户注册、登录页面及基础交互。
- 收藏列表、添加收藏、取消收藏。
- `AppDatabase` 的统一维护。
- `AndroidManifest.xml`、Gradle 等公共配置协调。
- GitHub 仓库管理及分支整合。

### 2.2 B 负责

- `News` 的 Entity 与 DAO。
- `NewsRepository`、`NewsViewModel`。
- 新闻列表、新闻详情页面。
- 新闻搜索、分类筛选。
- 本地新闻 CRUD。
- 个人中心页面。
- 新闻模块相关测试。

### 2.3 文件归属与共同维护文件

| 文件/目录 | 归属 | 约定 |
| --- | --- | --- |
| `data/entity/User.kt`、`Favorite.kt` | A | B 只读；字段或表结构变更由 A 负责并通知 B |
| `data/dao/UserDao.kt`、`FavoriteDao.kt` | A | B 不直接调用 DAO |
| `data/repository/UserRepository.kt`、`FavoriteRepository.kt` | A | A 模块内部实现；B 通过 ViewModel 调用 |
| `viewmodel/UserViewModel.kt`、`FavoriteViewModel.kt` | A | 对外契约；接口变更需双方确认并同步本文档 |
| `LoginActivity`、`RegisterActivity`、`FavoriteActivity` 及对应布局 | A | B 不修改；需要调整时向 A 提 Issue 或 PR |
| `data/entity/News.kt`、`dao/NewsDao.kt`、`repository/NewsRepository.kt`、`viewmodel/NewsViewModel.kt` | B | A 只读；News 模块同样使用 Kotlin，完成后由 A 接入 `AppDatabase` |
| 新闻列表、新闻详情、个人中心页面及 Adapter、布局、资源 | B | 建议资源名使用 `news_`、`profile_` 等前缀；A 不修改 |
| `data/AppDatabase.kt` | A 维护，B 参与 | **唯一写入者为 A**；B 新增 News 实体/DAO 时向 A 提交需求；不得双方同时修改 |
| `AndroidManifest.xml` | A 统筹，B 提出 | B 提供新 Activity 的类名、`exported`、`launchMode` 等需求，由 A 统一合并 |
| `build.gradle`、`app/build.gradle`、`gradle/libs.versions.toml`、`settings.gradle`、`gradle.properties`、Gradle Wrapper | A 统筹，B 提出 | 新增依赖、KSP/Kotlin 编译选项、SDK 配置等由 A 统一提交，避免冲突 |
| `res/values/strings.xml`、`colors.xml`、`themes.xml`、`values-night/themes.xml` | 双方共同维护 | 只做增量修改，资源名加模块前缀；合并由 A 负责 |
| `MainActivity.kt`、`res/layout/activity_main.xml` | 共享入口，当前由 A 占位 | 目前仅提供进入「我的收藏」的入口；新闻列表、个人中心入口方案需双方确认后再改 |
| `README.md`、`docs/**` | 双方共同维护 | 修改前先同步；本文档是接口契约，签名变化需 A、B 确认后更新 |
| `.gitignore`、`gradlew*`、`gradle/wrapper/*` | A | 保持工程配置稳定，B 不单独修改 |

**特别提醒：`AppDatabase.kt` 是冲突高发文件。** 当前 `@Database` 只包含 `User`、`Favorite`，版本为 1。B 新增 `News` 实体后，必须由 A 统一完成以下变更（见[第 9 节](#9-待确认问题)）：

1. 将 `News::class` 加入 `entities`。
2. 增加 `abstract fun newsDao(): NewsDao`。
3. 提升数据库版本，并确定迁移策略（`Migration` 还是开发阶段的其他方案）。
4. 视需要增加唯一索引、外键等约束。

### 2.4 Git 协作约定

- 不直接向 `main` 提交。功能分支建议使用 `feature/a-*`、`feature/b-*`，文档分支使用 `docs/*`。
- 一个分支只做一件事，一个 PR 尽量只包含一个模块的改动；跨模块联调（例如同时改 `AppDatabase` 和 News 实体）需提前说明。
- 涉及共享文件（`AppDatabase.kt`、`AndroidManifest.xml`、Gradle、公共资源）时，先同步再修改，由 A 统一合并；不要双方同时修改同一个文件。
- 合并前先与最新 `main` 对齐（rebase 或 merge），不要强推 `main`，不要提交 `build/`、`.gradle/`、`local.properties` 等本地文件。
- 接口签名一旦变更，先更新本文档，再改代码；未确认的接口不得按“已有接口”调用。

## 3. 数据模型与关系

### 3.1 当前已存在的实体

| 实体 | 表名 | 字段 | 说明 |
| --- | --- | --- | --- |
| `User` | `users` | `id: Int`（主键，自增）、`username: String?`、`password: String?` | 当前没有昵称、头像、邮箱等字段；没有 `@Index` 唯一约束；密码当前为明文存储 |
| `Favorite` | `favorites` | `id: Int`（主键，自增）、`userId: Int`、`newsId: String?` | 收藏记录；`newsId` 为可空字符串；没有唯一索引、没有外键 |

上述字段与当前 `data/entity/User.kt`、`data/entity/Favorite.kt` 一致，并使用 `@JvmField` 保留原有的 public 字段访问方式。B **不要**基于这两个实体擅自增加字段；需要扩展时应先与 A 确认并同步迁移。为保证 Room schema 不变，`username`、`password`、`newsId` 在 Kotlin 中按可空类型保留，数据库层的可空性等价于迁移前的生成结果。

### 3.2 News（B 负责，当前不存在）

当前仓库**没有** `News` 实体、`NewsDao`、`NewsRepository`、`NewsViewModel` 或相关页面。因此：

- 本文不定义 `News` 的具体字段，也不把任何 News 字段当作已确认结构。
- 为了与 `Favorite.newsId: String` 对接，**建议** News 的标识使用 `String` 类型（例如主键 `id` 为 `String`）；最终主键类型和字段由 B 提出、双方确认。
- 如果 B 使用非 `String` 的新闻主键，调用收藏接口时必须转换为 `String`，并保证转换结果唯一、稳定。
- `NewsDao`、`NewsRepository`、`NewsViewModel` 属于 B 模块，接口由 B 设计；B 完成后再与 A 约定是否存在“按新闻 ID 查询”等反向接口（见[第 9 节](#9-待确认问题)）。

### 3.3 User、Favorite、News 的关系

```text
User (id: Int)                 Favorite (id: Int)                News (id: 建议 String，当前未实现)
    1  ─────────── N   userId ────────     N  ─────────── 1
```

| 关系 | 关联字段 | 当前是否由数据库强制 |
| --- | --- | --- |
| 一个 User 可以有多条 Favorite | `Favorite.userId` 对应 `User.id` | ❌ 无外键，仅逻辑关联 |
| 一条 Favorite 指向一条 News | `Favorite.newsId` 对应 News 的标识 | ❌ News 尚未实现，无外键 |
| 同一用户对同一新闻（`userId + newsId`） | 应最多一条收藏记录 | ❌ 当前表没有唯一索引，仅靠 `toggleFavorite` 内部先查后写 |

**由上述关系带来的注意点：**

- `Favorite` 只保存 `userId` 和 `newsId`，不保存新闻标题、正文等快照。展示收藏列表时，需要用 `newsId` 再查询 News。
- 当前没有物理外键或级联删除。删除新闻或用户时，对应收藏不会自动清理，可能产生“指向不存在新闻”的收藏记录。删除逻辑与清理责任需要双方确认。
- `FavoriteDao.insertFavorite` 本身不检查重复；**B 不要直接调用 DAO 插入**，应使用 `FavoriteViewModel.toggleFavorite`。
- `User` 没有删除功能，`Favorite` 也没有按新闻删除的批量接口；这些属于后续可能扩展项，不应假定已存在。

## 4. A 向 B 提供的接口总览

### 4.1 对外接口（B 通过 ViewModel 调用）

| 序号 | 功能 | 接口 | 状态 | 说明 |
| --- | --- | --- | --- | --- |
| 1 | 登录 | `UserViewModel.login(username: String, password: String)` + `loginResult` | ✅ 已有 | 异步，结果在 `loginResult` |
| 2 | 注册 | `UserViewModel.register(username: String, password: String)` + `registerResult` | ✅ 已有 | 异步，结果在 `registerResult` |
| 3 | 设置当前用户 | `UserViewModel.setCurrentUser(user: User?)` | ✅ 已有 | 登录成功后由 A 的登录页调用；B 通常不需要调用 |
| 4 | 获取当前用户 | `UserViewModel.getCurrentUser()` + `currentUser` | ✅ 已有 / ⚠️ 跨页面不可用 | 仅当前 ViewModel 实例内有效，见 5.3、5.5 |
| 5 | 退出登录 | `UserViewModel.logout()` | 🧩 建议接口 | **尚未实现**，见 5.4 |
| 6 | 添加 / 取消收藏 | `FavoriteViewModel.toggleFavorite(userId: Int, newsId: String)` + `toggleResult` | ✅ 已有 | 当前添加与取消共用切换接口，见 6.1 |
| 7 | 查询收藏列表 | `FavoriteViewModel.getFavorites(userId: Int)` + `favoritesList` | ✅ 已有 | 只返回收藏记录，不包含 News 内容，见 6.2 |
| 8 | 判断是否已收藏 | `FavoriteViewModel.checkFavorite(userId: Int, newsId: String)` + `favoriteStatus` | 🧩 建议接口 | ViewModel 层**尚未提供**；DAO 层已有 `isFavorited`，见 6.3 |
| 9 | 当前用户跨页面共享 | 保持现有 `UserViewModel` 接口不变，内部共享会话 | 🧩 建议改造 | **尚未实现**，见 5.5 |

### 4.2 A 模块内部实现（仅供参考，B 不直接调用）

- `UserRepository`、`FavoriteRepository`：A 的 ViewModel 内部使用；B 不应直接创建。
- `UserDao`、`FavoriteDao`：由 Repository 在后台线程调用；B 不应直接调用。
- `AppDatabase`：由 A 统一维护；B 不应自行修改或直接获取 DAO。

具体方法签名见[附录 A](#附录-a-a-模块内部接口参考只读)。

## 5. 用户模块接口

### 5.1 登录

**状态**：✅ 已有接口

**所在类**：`com.example.newsapp.viewmodel.UserViewModel`

**签名**

```kotlin
fun login(username: String, password: String)

@JvmField
var loginResult: MutableLiveData<User?>
```

**参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `username` | `String` | 是 | 用户名 |
| `password` | `String` | 是 | 密码 |

**返回 / 结果**

- 方法返回类型：`Unit`。
- 异步结果：观察 `loginResult`（`MutableLiveData<User?>`）。
  - 成功：`User` 非空。
  - 失败：`User` 为 `null`（用户名或密码不匹配）。

**功能说明**：在 `users` 表中按 `username` 和 `password` 精确查询一条记录。查询由 `UserRepository` 的单线程 `ExecutorService` 执行，结果通过 `Handler` 切回主线程后写入 `loginResult`。当前不区分“用户不存在”和“密码错误”，也不提供错误码。

**调用示例**

```kotlin
val userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)

userViewModel.loginResult.observe(this) { user ->
    if (user != null) {
        // 登录成功：保存当前用户，并按 A 的登录流程跳转
        userViewModel.setCurrentUser(user)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    } else {
        // 登录失败
        Toast.makeText(this, "用户名或密码错误", Toast.LENGTH_SHORT).show()
    }
}

userViewModel.login(username, password)
```

**注意**

- 用户名、密码的空字符串校验目前由 `LoginActivity` 完成，`UserViewModel.login` 本身不校验；调用前请先判断非空。
- `loginResult` 是 `MutableLiveData`，配置变更或重新注册观察者时可能收到上一次的结果；B 若在非登录页面使用，需自行处理重复回调。
- 密码在数据库中为明文，仅适用于课程项目；不应在 B 的页面、日志或接口文档示例中展示密码。

### 5.2 注册

**状态**：✅ 已有接口

**所在类**：`com.example.newsapp.viewmodel.UserViewModel`

**签名**

```kotlin
fun register(username: String, password: String)

@JvmField
var registerResult: MutableLiveData<Boolean>
```

**参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `username` | `String` | 是 | 用户名 |
| `password` | `String` | 是 | 密码 |

**返回 / 结果**

- 方法返回类型：`Unit`。
- 异步结果：观察 `registerResult`（`MutableLiveData<Boolean>`）。
  - `true`：注册成功。
  - `false`：用户名已存在。
- 注册成功后不会自动登录，也不会自动跳转；由调用方决定后续操作（当前 `RegisterActivity` 会关闭注册页回到登录页）。

**功能说明**：先按用户名查询是否已存在；不存在则插入新用户。查询和插入均在后台线程完成，结果切回主线程。

**调用示例**

```kotlin
val userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)

userViewModel.registerResult.observe(this) { success ->
    if (success == true) {
        Toast.makeText(this, "注册成功", Toast.LENGTH_SHORT).show()
        finish() // 当前 A 的注册页在成功后返回登录页
    } else {
        Toast.makeText(this, "注册失败：用户名已存在", Toast.LENGTH_SHORT).show()
    }
}

userViewModel.register(username, password)
```

**注意**

- 空字符串校验由 `RegisterActivity` 完成，`UserViewModel.register` 不校验。
- 当前只把“用户名已存在”作为失败结果，没有区分其他错误。
- `users.username` 没有唯一索引；重复注册的判断依赖先查后插，理论上存在并发重复的风险（当前课程项目规模下影响较小）。

### 5.3 获取当前用户（现有实现与限制）

**状态**：✅ 方法已实现 / ⚠️ 跨 Activity 不可用

**所在类**：`com.example.newsapp.viewmodel.UserViewModel`

**签名**

```kotlin
@JvmField
var currentUser: MutableLiveData<User?>

fun getCurrentUser(): User?
fun setCurrentUser(user: User?)
```

**返回 / 结果**

| 接口 | 返回类型 | 说明 |
| --- | --- | --- |
| `getCurrentUser()` | `User?` | 同步读取当前 ViewModel 实例中的当前用户，可能为 `null` |
| `currentUser` | `MutableLiveData<User?>` | 可观察当前用户变化；初始值未设置，可能为 `null` |
| `setCurrentUser(user: User?)` | `Unit` | 写入当前用户；当前仅供 A 的登录流程调用 |

**功能说明**：登录成功后，`LoginActivity` 在同一个 `UserViewModel` 实例中调用 `setCurrentUser(user)`。`FavoriteActivity` 中可以看到预期用法：获取 `UserViewModel`，若 `getCurrentUser()` 非空则取 `user.id`，否则当前代码会退回使用 `userId = 1` 进行测试。

**当前限制（重要）**

- `UserViewModel` 通过 `ViewModelProvider(this).get(UserViewModel::class.java)` 获取，作用域是**当前 Activity**。每个 Activity 会得到不同的 `UserViewModel` 实例。
- `LoginActivity` 在 `finish()` 之后，其 ViewModel 随之销毁；`MainActivity`、`NewsDetailActivity`、个人中心等新页面再获取 `UserViewModel` 时，`getCurrentUser()` 会得到 `null`。
- 当前代码中的 `FavoriteActivity` 已经体现了这个问题（拿不到当前用户时默认使用 `userId = 1`）。**这个兜底只用于演示，不能作为 B 模块的实现依据。**
- 当前没有把当前用户持久化到 `SharedPreferences`、数据库或应用级单例；应用重启也会丢失登录状态。

**调用示例（仅限同一 ViewModel 实例内）**

```kotlin
val userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)

userViewModel.currentUser.observe(this) { user ->
    if (user == null) {
        // 未登录或已退出
        return@observe
    }
    // 仅使用展示所需的字段，不要展示 password
    textUsername.setText(user.username)
}

val currentUser = userViewModel.getCurrentUser() // 可能为 null，必须判空
if (currentUser == null) {
    // 跳转登录页
    return
}
val currentUserId = currentUser.id
```

**给 B 的约定**

- 必须按 `null` 处理 `getCurrentUser()`；不要写死 `userId = 1`，也不要在 B 的页面中自行构造 `User` 冒充当前用户。
- 新闻详情页、个人中心等**跨 Activity** 页面要获取当前用户，需等 A 完成 5.5 的共享会话改造后再使用；在此之前这些页面无法仅靠 A 的现有公开接口可靠拿到当前用户。
- B 不应在新闻页面自行调用 `setCurrentUser()`；当前用户只能由登录流程写入。

### 5.4 退出登录（建议接口，尚未实现）

**状态**：🧩 建议接口

**建议所在类**：`com.example.newsapp.viewmodel.UserViewModel`

**建议签名**

```kotlin
fun logout()
```

**参数**：无。

**返回 / 结果**：方法返回 `Unit`；执行后当前用户应被清空，`currentUser` 变为 `null`，已打开的页面通过 `currentUser` 的观察者收到空值。若后续加入登录持久化，还应同时清除本地保存的登录状态。

**功能说明（建议语义）**

- 清空当前登录用户状态；**不删除用户账号**，**不删除该用户的收藏和新闻数据**。
- 与 5.5 的共享会话配合：所有页面的 `UserViewModel` 都能看到当前用户变为 `null`。
- 退出后的页面跳转（返回登录页、清空返回栈）由调用方负责，不由 `logout()` 内部做跳转。
- 当前代码中**没有**退出登录实现；不能把 `setCurrentUser(null)` 当作正式退出接口使用（它只清当前 Activity 的 ViewModel，无法清理后续共享会话或其他状态）。

**调用示例（A 实现后才可编译、使用）**

```kotlin
// 🧩 建议接口：当前仓库尚未实现
userViewModel.logout()

val intent = Intent(this, LoginActivity::class.java)
intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
startActivity(intent)
```

### 5.5 跨页面共享当前用户（建议改造，尚未实现）

**状态**：🧩 建议改造（不新增 B 需要调用的方法）

**要解决的问题**：个人中心需要显示当前登录用户，新闻详情页需要 `userId` 调用收藏接口；当前用户状态只存在于单个 Activity 的 `UserViewModel` 中，无法跨页面使用。

**建议约定（待 A、B 确认）**

- 由 A 在内部引入应用进程级的会话状态（例如单例持有 `User` 与 `LiveData<User>`），并让所有 `UserViewModel` 实例共享它。
- **对外保持现有 API 不变**：B 继续使用 `userViewModel.getCurrentUser()`、`userViewModel.currentUser` 和待实现的 `userViewModel.logout()`，不需要新增 B 侧的会话类。
- 登录成功（A 的登录流程）写入共享当前用户；退出登录清空；所有观察者收到更新。
- 该改造默认只保证**进程内**跨页面共享；应用进程被杀后是否保持登录，取决于是否额外实现持久化（`SharedPreferences` / `DataStore` 等），属于待确认问题。
- `FavoriteActivity` 中“未拿到用户就默认 `userId = 1`”的代码应在改造后移除，改为跳转登录页。

**B 的调用方式（改造完成后）**：与 5.3 的示例一致，在个人中心使用 `currentUser.observe(...)` 或 `getCurrentUser()`，在新闻详情页取 `currentUser.id`。具体流程见 7.1、7.2。

**改造完成前的影响**：B 的新闻详情页、个人中心即使按本文示例编写，也可能拿到 `null`；联调应在 A 完成该改造之后进行。

## 6. 收藏模块接口

### 6.1 添加收藏 / 取消收藏（当前共用 `toggleFavorite`）

**状态**：✅ 已有接口（添加与取消共用切换接口；没有独立的 `addFavorite` / `removeFavorite`）

**所在类**：`com.example.newsapp.viewmodel.FavoriteViewModel`

**签名**

```kotlin
fun toggleFavorite(userId: Int, newsId: String)

@JvmField
var toggleResult: MutableLiveData<Boolean>
```

**参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `userId` | `Int` | 是 | 当前登录用户的 `User.id` |
| `newsId` | `String` | 是 | 新闻标识，必须与 News 的标识一致，并存入 `Favorite.newsId` |

**返回 / 结果**

- 方法返回类型：`Unit`。
- 异步结果：观察 `toggleResult`（`MutableLiveData<Boolean>`）。
  - `true`：本次操作后**已收藏**（新增成功）。
  - `false`：本次操作后**已取消收藏**（删除成功）。
  - `null`：尚未完成或尚未调用（`LiveData` 初始值未设置）。

**功能说明**

1. 在后台线程查询 `favorites` 表中是否已存在 `(userId, newsId)`。
2. 如果已存在：删除该收藏，回调 `false`。
3. 如果不存在：插入新的 `Favorite(userId, newsId)`，回调 `true`。
4. 回调通过 `Handler` 切回主线程后写入 `toggleResult`。

**添加与取消的调用方式**

- **添加收藏**：在未收藏状态下调用 `toggleFavorite(userId, newsId)`，结果应为 `true`。
- **取消收藏**：在已收藏状态下调用同一个方法，结果应为 `false`。
- 由于接口会自行判断当前状态，重复调用会在“已收藏 / 未收藏”之间切换；调用方必须先保证按钮显示的状态与数据库一致，否则会出现“点一次添加、再点一次取消”的预期行为被错误理解。
- 当前没有幂等的 `addFavorite(userId: Int, newsId: String)` 或 `removeFavorite(userId: Int, newsId: String)`；如需这类接口，需另行确认（见[第 9 节](#9-待确认问题)）。

**调用示例**

```kotlin
val favoriteViewModel = ViewModelProvider(this).get(FavoriteViewModel::class.java)

favoriteViewModel.toggleResult.observe(this) { isFavorited ->
    if (isFavorited == null) {
        return@observe
    }
    if (isFavorited) {
        // 已添加收藏
        Toast.makeText(this, "已收藏", Toast.LENGTH_SHORT).show()
    } else {
        // 已取消收藏
        Toast.makeText(this, "已取消收藏", Toast.LENGTH_SHORT).show()
    }
}

// 添加或取消收藏都调用同一个方法
favoriteViewModel.toggleFavorite(currentUserId, newsId)
```

**注意**

- `toggleResult` 只表示本次切换后的最终状态，不区分“用户是否重复添加”等业务错误；当前也没有失败回调或异常回调。
- `favorites` 表没有 `(userId, newsId)` 唯一索引。当前 `toggleFavorite` 在同一 Repository 实例中是串行执行的，但不同页面可能创建不同的 `FavoriteViewModel`/`FavoriteRepository`，因此高并发操作仍可能产生重复记录；确保同一页面只触发一次切换。是否增加唯一索引需 A、B 确认。
- 收藏操作不会校验 `userId` 是否为当前登录用户，也不会校验 `newsId` 是否存在于 News 表；**调用方必须传入当前登录用户的 `id` 和有效的新闻标识**。

### 6.2 查询收藏列表

**状态**：✅ 已有接口

**所在类**：`com.example.newsapp.viewmodel.FavoriteViewModel`

**签名**

```kotlin
fun getFavorites(userId: Int)

@JvmField
var favoritesList: MutableLiveData<List<Favorite>>
```

**参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `userId` | `Int` | 是 | 要查询收藏的用户 ID，通常为当前登录用户的 `id` |

**返回 / 结果**

- 方法返回类型：`Unit`。
- 异步结果：观察 `favoritesList`（`MutableLiveData<List<Favorite>>`）。
  - 查询完成后得到 `List<Favorite>`，可能为空列表。
  - 列表中的每个元素只有 `id`、`userId`、`newsId`，**不包含新闻标题、正文、分类等 News 信息**。
- 查询结果不保证顺序：当前 `FavoriteDao` 的 SQL 为 `SELECT * FROM favorites WHERE userId = :userId`，没有 `ORDER BY`，也没有收藏时间字段。

**功能说明**：按 `userId` 查询该用户的全部收藏记录，后台线程执行，结果切回主线程。

**调用示例**

```kotlin
val favoriteViewModel = ViewModelProvider(this).get(FavoriteViewModel::class.java)

favoriteViewModel.favoritesList.observe(this) { favorites ->
    if (favorites == null || favorites.isEmpty()) {
        // 暂无收藏
        return@observe
    }
    for (favorite in favorites) {
        val newsId = favorite.newsId // 再用 newsId 查询 B 的 News 数据
    }
}

favoriteViewModel.getFavorites(currentUserId)
```

**注意**

- 需要展示新闻标题、摘要等时，A 的收藏接口只提供 `newsId`，B 需要用自己的 News 数据源按 `newsId` 解析；解析方式见[第 9 节](#9-待确认问题)。
- 当前收藏列表页面 `FavoriteActivity` 仍由 A 负责，且列表 Adapter 尚未接入；B 不应修改该页面。
- `getFavorites` 每次调用都会重新查询全量列表；取消收藏后如需刷新列表，应再次调用 `getFavorites(userId)`，或在本地列表上做同步更新（当前没有增量通知）。

### 6.3 判断是否已收藏（建议接口，尚未实现）

**状态**：🧩 建议接口

**现状说明**：`FavoriteDao.isFavorited(userId: Int, newsId: String?): Boolean` 已经存在，但 `FavoriteRepository` 和 `FavoriteViewModel` **没有把它暴露为公共接口**。B 不应绕过 ViewModel 直接使用 DAO；因此需要在 A 的 ViewModel 中补充下列建议接口，供新闻详情页初始化收藏按钮状态。

**建议所在类**：`com.example.newsapp.viewmodel.FavoriteViewModel`

**建议签名**

```kotlin
fun checkFavorite(userId: Int, newsId: String)

@JvmField
var favoriteStatus: MutableLiveData<Boolean>
```

**参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `userId` | `Int` | 是 | 当前登录用户 ID |
| `newsId` | `String` | 是 | 新闻标识，与 `Favorite.newsId` 一致 |

**返回 / 结果**

- 方法返回类型：`Unit`。
- 异步结果：观察 `favoriteStatus`（`MutableLiveData<Boolean>`）。
  - `true`：当前用户已收藏该新闻。
  - `false`：当前用户未收藏该新闻。
  - `null`：尚未查询或查询尚未完成。

**功能说明（建议语义）**：通过 `FavoriteDao.isFavorited(userId, newsId)` 查询当前收藏状态，后台线程执行，结果切回主线程后写入 `favoriteStatus`。它只查询、不修改收藏。

**调用示例（A 实现后才可编译、使用）**

```kotlin
// 🧩 建议接口：当前仓库尚未实现
favoriteViewModel.favoriteStatus.observe(this) { isFavorited ->
    if (isFavorited != null) {
        updateFavoriteButton(isFavorited)
    }
}

// 进入详情页时查询一次，用于初始化收藏按钮
favoriteViewModel.checkFavorite(currentUserId, newsId)
```

**待确认**

- 方法名、LiveData 名称（`checkFavorite` / `favoriteStatus`）以及是否改为回调形式，需 A、B 确认；本文档只给出一个与现有 LiveData 风格一致的建议。
- 在建议接口完成前，详情页无法通过 A 的公开接口查询初始收藏状态；B 不要直接调用 `FavoriteDao.isFavorited`。

## 7. B 的调用流程

### 7.1 新闻详情页调用收藏功能

**B 侧前置条件**

1. A 已完成[5.5 的跨页面共享当前用户](#55-跨页面共享当前用户建议改造尚未实现)，使新闻详情页能拿到 `User`。
2. A 已完成[6.3 的 `checkFavorite` 建议接口](#63-判断是否已收藏建议接口尚未实现)（用于初始化收藏按钮状态）。
3. B 的 News 标识为 `String`，或在传入 `FavoriteViewModel` 前转换为 `String`，并与 `Favorite.newsId` 保持一致。
4. B 的页面只通过 `UserViewModel`、`FavoriteViewModel` 与 A 交互，不直接访问 A 的 DAO 或数据库。

**调用步骤**

1. 获取 `UserViewModel` 和当前用户；为 `null` 时跳转登录页，不要写死 `userId`。
2. 获取 `FavoriteViewModel`，在进入详情页时调用 `checkFavorite(userId, newsId)` 初始化按钮（建议接口）。
3. 观察 `favoriteStatus` 更新按钮初始状态（建议接口）。
4. 用户点击收藏按钮时，调用 `toggleFavorite(userId, newsId)`；观察 `toggleResult` 获取最终状态并更新按钮。
5. 添加或取消都调用同一个 `toggleFavorite`，根据 `toggleResult` 的 `true/false` 显示“已收藏 / 未收藏”。

**目标调用示例（A 完成 5.5 和 6.3 后可用）**

```kotlin
// ⚠️ 跨页面获取当前用户：依赖 A 完成 5.5 的共享会话改造
val userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)
val currentUser = userViewModel.getCurrentUser()
if (currentUser == null) {
    startActivity(Intent(this, LoginActivity::class.java))
    finish()
    return
}

val currentUserId = currentUser.id
val newsId = "..." // 来自 B 的新闻数据；必须为 String，并与 Favorite.newsId 一致

val favoriteViewModel = ViewModelProvider(this).get(FavoriteViewModel::class.java)

// 🧩 建议接口：初始化收藏按钮状态（A 实现后可用）
favoriteViewModel.favoriteStatus.observe(this) { isFavorited ->
    if (isFavorited != null) {
        updateFavoriteButton(isFavorited)
    }
}
favoriteViewModel.checkFavorite(currentUserId, newsId)

// ✅ 已有接口：点击按钮切换收藏，并接收最终状态
favoriteViewModel.toggleResult.observe(this) { isFavorited ->
    if (isFavorited == null) {
        return@observe
    }
    updateFavoriteButton(isFavorited)
}

val btnFavorite = findViewById<Button>(R.id.btn_favorite) // B 自己的按钮 ID
btnFavorite.setOnClickListener {
    favoriteViewModel.toggleFavorite(currentUserId, newsId)
}
```

> 示例中的 `updateFavoriteButton(...)`、`btn_favorite` 是 B 侧页面的示意，不属于 A 的接口。

**当前仓库仅用已有接口时的限制**

- 如果 A 尚未完成 5.5，新闻详情页拿不到当前用户，无法正确调用 `toggleFavorite`。
- 如果 A 尚未完成 6.3，详情页无法通过公开接口判断初始是否已收藏；只能在点击后更新按钮，无法保证首次进入时的状态显示正确。
- 因此新闻详情页的完整联调应排在 A 完成 5.5、6.3 并合并之后；B 不应为了绕过限制而直接访问 DAO。

### 7.2 个人中心获取当前用户信息

**页面归属**：个人中心页面由 B 负责；A 只保证当前用户状态的来源。

**调用步骤**

1. 获取 `UserViewModel`。
2. 通过 `currentUser` 的 `observe` 监听用户变化，通过 `getCurrentUser()` 做同步判空。
3. 为 `null` 时视为未登录或已退出，跳转登录页。
4. 展示 `user.username` 等字段；`User` 当前只有 `id`、`username`、`password`，**不要展示或记录 `password`**。
5. 退出登录按钮调用待实现的 `userViewModel.logout()`（建议接口），随后跳转登录页并清空返回栈。

**目标调用示例（依赖 5.5 和 5.4 完成）**

```kotlin
val userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)

userViewModel.currentUser.observe(this) { user ->
    if (user == null) {
        // 未登录或已退出
        return@observe
    }
    textUsername.setText(user.username) // B 的个人中心控件
    // 当前 User 仅有 id、username、password，没有昵称/头像字段
}

val currentUser = userViewModel.getCurrentUser()
if (currentUser == null) {
    startActivity(Intent(this, LoginActivity::class.java))
    finish()
    return
}

// 🧩 建议接口：退出登录（A 实现后可用）
btnLogout.setOnClickListener {
    userViewModel.logout()
    val intent = Intent(this, LoginActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    startActivity(intent)
}
```

**说明**

- 如果 B 的个人中心只想展示“当前用户 ID / 用户名”，不需要新增 A 接口；使用 `getCurrentUser()` 或 `currentUser` 即可。
- 如果需要昵称、头像、邮箱、注册时间、收藏数等，当前 `User` 没有对应字段；需先与 A 确认是否扩展 `User` 及数据库（收藏数可以通过 `getFavorites(userId)` 取列表长度，但当前列表没有分页/计数接口）。
- 当前 `logout()` 尚未实现；在 A 完成前，B 不能用 `setCurrentUser(null)` 冒充退出登录，也不能自行清理 A 的数据库或会话。

### 7.3 我的收藏列表（A 页面）与 B 的边界

`FavoriteActivity` 及收藏列表展示由 A 负责，当前页面已经实现按用户查询并观察 `favoritesList`，但尚未接入 Adapter。B 不修改该页面。

需要展示新闻标题、摘要、分类时，A 的收藏接口只返回 `Favorite` 记录（含 `newsId`），新闻内容必须由 B 的 News 数据提供。可选方案（**均尚未约定**，见第 9 节）：

- **方案 1（建议）**：B 提供按 `newsId` 查询新闻的方法，A 的收藏列表按 `newsId` 获取并展示。
- **方案 2**：由 A 的 `FavoriteDao` 编写关联 News 表的查询；这会跨模块依赖 B 的表结构，需要双方确认表名和字段后再做，并可能需要在 `AppDatabase` 中统一维护 DAO。
- **方案 3**：只展示收藏的 `newsId`，不做新闻内容展示；不满足完整功能要求，仅作为过渡。

在方案确定前，B 不要修改 `FavoriteActivity`，也不要在 A 的 DAO 中直接写与 News 关联的查询。

## 8. Kotlin 调用约定

**当前状态**

- A 模块已全部迁移为 Kotlin；当前使用 **AGP 9.3.0 内置 Kotlin**（KGP 2.2.10，JVM target 11），Room 2.6.1 使用 **KSP 2.3.16** 处理注解。
- 仓库的 `src/main/java`、`src/test/java`、`src/androidTest/java` 下均不再有 Java 源文件。B 的 News 模块也应直接使用 Kotlin，无需再单独启用 Kotlin 插件或配置 KSP（共享构建配置已由 A 统一完成）。
- `User`、`Favorite` 的字段使用 `@JvmField` 保留 public 字段访问；`AppDatabase.getDatabase` 通过 `@JvmStatic` 保留 `AppDatabase.getDatabase(context)` 的调用方式。Kotlin 侧可按属性/方法调用，接口语义不变。

**Kotlin 调用示例**

```kotlin
val userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)
userViewModel.loginResult.observe(this) { user ->
    if (user != null) {
        userViewModel.setCurrentUser(user)
    }
}
userViewModel.login(username, password)

val favoriteViewModel = ViewModelProvider(this).get(FavoriteViewModel::class.java)
favoriteViewModel.toggleResult.observe(this) { isFavorited ->
    if (isFavorited != null) {
        updateFavoriteButton(isFavorited)
    }
}
favoriteViewModel.toggleFavorite(currentUserId, newsId)
```

**Kotlin 注意事项**

- `loginResult`、`currentUser` 的类型是 `MutableLiveData<User?>`；观察者中的 `user` 可能为 `null`，必须判空。`registerResult` 的类型是 `MutableLiveData<Boolean>`，但 LiveData 在设置前也可能为空，建议按 `success == true` 判断。
- `toggleResult` 为 `MutableLiveData<Boolean>`，观察者参数可能为 `null`；`favoritesList` 为 `MutableLiveData<List<Favorite>>`，列表项 `Favorite.newsId` 在实体中声明为 `String?`。调用收藏接口时仍需传入非空 `newsId: String`。
- `loginResult`、`toggleResult`、`favoritesList` 在 A 的 Kotlin 实现中通过 `@JvmField` 暴露；B 侧只应观察，不应调用 `setValue()` 修改 A 的状态。
- 如果后续修改了 A 的公开接口签名，必须同步更新本文档和调用方；当前 B 可以按 Kotlin 源码直接调用这些类。

## 9. 待确认问题

| 序号 | 待确认问题 | 影响 / 建议 | 需确认方 |
| --- | --- | --- | --- |
| 1 | 当前用户如何跨页面共享：进程级单例、共享 ViewModel，还是持久化到 `SharedPreferences` / `DataStore`？应用重启后是否保持登录？ | 关系到 5.5 的实现和 7.1、7.2 能否使用；建议先实现进程内共享，持久化另议。 | A、B |
| 2 | 退出登录接口的最终形式：是否采用 `UserViewModel.logout()`；只清内存还是同时清持久化；退出后 `currentUser` 是否置 `null`；跳转由哪个页面负责。 | `logout()` 目前未实现；影响个人中心。 | A、B |
| 3 | `checkFavorite` 建议接口是否采用 `checkFavorite(userId: Int, newsId: String)` + `favoriteStatus`，还是使用回调、其他命名？ | 影响新闻详情页初始化收藏按钮；A 实现后 B 才能完整联调。 | A、B |
| 4 | 是否需要独立的幂等 `addFavorite` / `removeFavorite`？还是保留现在的 `toggleFavorite` 切换模式？ | 当前只有 toggle；多页面并发时重复插入风险需通过唯一索引/接口约束解决。 | A、B |
| 5 | News 的主键类型与字段：是否采用 `String` 主键以匹配 `Favorite.newsId`；News 具体字段由 B 设计。 | 影响收藏关联、详情页传参和收藏列表解析。 | B 提出，A 确认 |
| 6 | 收藏列表的新闻内容如何获取：B 提供按 `newsId` 查询 News 的接口，还是 A 写关联查询？`FavoriteActivity` 的 Adapter 由谁完善？ | 当前 A 的收藏页只有 `newsId`，无法展示标题；涉及反向接口和模块边界。 | A、B |
| 7 | 删除新闻或用户时，收藏记录如何处理？是否增加外键/级联删除，还是手动调用取消收藏？ | 当前无外键、无级联，可能留下孤儿记录。 | A、B |
| 8 | `AppDatabase` 新增 News 后的版本与迁移策略：版本号如何递增，是否使用 `Migration`，是否允许开发阶段破坏性重建？`exportSchema` 当前为 `false`。 | 由 A 统一修改；迁移处理不当会导致已有用户/收藏数据丢失。 | A（B 提供 News 结构） |
| 9 | 是否为 `favorites(userId, newsId)` 增加唯一索引？是否为 `users.username` 增加唯一索引？ | 当前两处都没有唯一约束；可防止重复收藏、重复用户名。需版本迁移配合。 | A、B |
| 10 | 收藏列表是否需要收藏时间字段、是否需要固定排序（按时间倒序等）？ | 当前 `Favorite` 无时间字段，SQL 无 `ORDER BY`，顺序不确定。 | A、B |
| 11 | 个人中心展示哪些信息？当前 `User` 只有 `id`、`username`、`password`，没有昵称/头像/邮箱。 | 若需展示更多资料，A 需扩展实体和数据库；否则只能展示用户名。 | A、B |
| 12 | `MainActivity` 与导航入口归属：B 的新闻列表、个人中心是新增 Activity 还是 Fragment；底部导航/入口由谁改？ | 影响 `MainActivity`、`AndroidManifest.xml`、公共资源；当前 `MainActivity` 只是占位。 | A、B |
| 13 | 登录安全与登录态：密码是否加密存储、是否记住登录态、是否允许重复用户名？ | 当前密码明文、无登录持久化、无唯一索引；影响后续版本和数据迁移。 | A、B |

## 附录 A：A 模块内部接口参考（只读）

> 这些接口属于 A 模块内部实现，**B 不应直接调用**；列在这里是为了便于双方理解数据流和排查问题。

| 类 | 方法签名 | 返回类型 | 说明 |
| --- | --- | --- | --- |
| `UserRepository` | `UserRepository(context: Context)` | 构造方法 | 获取 `AppDatabase` 并初始化单线程执行器 |
| `UserRepository` | `login(username: String, password: String, callback: LoginCallback)` | `Unit` | 查询结果通过 `LoginCallback.onResult(user: User?)` 返回 |
| `UserRepository` | `register(user: User, callback: RegisterCallback)` | `Unit` | 结果通过 `RegisterCallback.onResult(success: Boolean)` 返回 |
| `FavoriteRepository` | `toggleFavorite(userId: Int, newsId: String, callback: ToggleCallback)` | `Unit` | 结果通过 `ToggleCallback.onResult(isNowFavorited: Boolean)` 返回 |
| `FavoriteRepository` | `getFavorites(userId: Int, callback: FavoritesCallback)` | `Unit` | 结果通过 `FavoritesCallback.onResult(list: List<Favorite>)` 返回 |
| `UserDao` | `insertUser(user: User)` | `Long` | 插入用户，返回行 ID |
| `UserDao` | `login(username: String?, password: String?)` | `User?` | 按用户名和密码查询 |
| `UserDao` | `findUserByUsername(username: String?)` | `User?` | 按用户名查询，用于注册查重 |
| `FavoriteDao` | `insertFavorite(favorite: Favorite)` | `Unit` | 直接插入收藏（不查重，B 不应调用） |
| `FavoriteDao` | `deleteFavorite(userId: Int, newsId: String?)` | `Unit` | 按用户和新闻删除收藏 |
| `FavoriteDao` | `isFavorited(userId: Int, newsId: String?)` | `Boolean` | 查询是否已收藏（ViewModel 层尚未暴露） |
| `FavoriteDao` | `getFavoritesByUser(userId: Int)` | `List<Favorite>` | 查询某用户的收藏 |
| `AppDatabase` | `getDatabase(context: Context)` | `AppDatabase` | 获取数据库单例（数据库名 `news_app_database`，当前版本 1；`@JvmStatic` 保留静态调用方式） |
| `AppDatabase` | `userDao()`、`favoriteDao()` | `UserDao`、`FavoriteDao` | 获取对应 DAO |

**说明**：Repository 负责把 DAO 操作放在后台线程执行，并通过主线程 `Handler` 回调；B 不需要、也不应该自己处理这些线程切换。

## 变更记录

| 版本 | 日期 | 说明 |
| --- | --- | --- |
| v1.0 | 2026-12-18 | 初版。基于 `main` 分支（提交 `34c619e`）现有 Java 代码整理 A/B 接口约定；明确标注尚未实现的建议接口。 |
| v1.1 | 2026-12-21 | 同步 A 模块 Kotlin 迁移：更新技术栈、文件归属、接口签名与调用示例；接口语义、建议接口和业务限制均保持不变。 |
