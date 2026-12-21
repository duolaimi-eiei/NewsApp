# 📰 NewsApp

> Android 课程设计项目 · 本地新闻阅读与收藏应用

## 项目简介

NewsApp 是由两名同学共同开发的 Android 课程项目，计划围绕「新闻浏览 + 本地收藏」展开：用户可以注册、登录，在本地查看新闻列表与新闻详情，按关键词搜索或按分类筛选新闻，并将感兴趣的新闻加入收藏；同时支持在本地对新闻数据进行新增、修改、删除和查询（CRUD）。

当前仓库处于第一版开发阶段，已完成工程初始化、Room 数据库骨架，以及用户与收藏模块的数据层和基础页面；A 负责的用户与收藏模块已从 Java 迁移为 Kotlin，可使用 AGP 内置 Kotlin 与 KSP 构建。新闻业务模块尚未提交，具体进度见「开发进度」。

## 主要功能

> 以下为项目规划的功能范围，实际完成情况以「开发进度」为准。

| 模块 | 功能 |
| --- | --- |
| 用户 | 用户注册、登录 |
| 新闻 | 新闻列表展示、新闻详情展示 |
| 新闻 | 新闻搜索、新闻分类筛选 |
| 收藏 | 新闻收藏与取消收藏、我的收藏列表 |
| 个人 | 个人中心 |
| 本地数据 | 本地新闻数据的新增、修改、删除和查询（CRUD） |

## 技术栈

| 类别 | 当前选型 |
| --- | --- |
| 开发语言 | Kotlin（AGP 内置 Kotlin，KGP 2.2.10，JVM target 11） |
| 平台与 SDK | Android，`minSdk 24` / `targetSdk 37` / `compileSdk 37` |
| 界面 | XML 布局，AppCompat 1.6.1、Material Components 1.10.0、ConstraintLayout 2.1.4、Activity 1.8.0 |
| 架构组件 | ViewModel（`AndroidViewModel`）、LiveData |
| 本地存储 | Room 2.6.1（`room-runtime` + KSP `androidx.room:room-compiler`） |
| 构建工具 | Gradle 9.5.0、Android Gradle Plugin 9.3.0、AGP 内置 Kotlin、KSP 2.3.16，Groovy DSL + Version Catalog |
| 测试 | JUnit 4.13.2、AndroidX Test / Espresso 3.5.1（目前仅有工程默认模板测试，已迁移为 Kotlin） |
| 数据来源 | 本地 Room 数据库；当前未接入网络新闻源 |

说明：业务代码使用 Kotlin 编写，界面使用 XML 布局，未使用 Jetpack Compose；Room 注解处理使用 KSP。当前也未引入网络请求库或依赖注入框架。

## 项目架构

项目为单模块（`:app`）工程，当前采用如下分层：

```text
Activity（XML 界面，负责交互与展示）
    │  调用方法 / 观察 LiveData
    ▼
ViewModel（AndroidViewModel，持有界面状态）
    │
    ▼
Repository（ExecutorService 异步访问数据）
    │
    ▼
DAO（Room @Dao 接口）
    │
    ▼
SQLite 数据库（AppDatabase 单例）
```

- **表现层**：`LoginActivity`、`RegisterActivity`、`MainActivity`、`FavoriteActivity`，通过 `ViewModelProvider` 获取 ViewModel，并观察 `LiveData` 更新界面。
- **ViewModel 层**：`UserViewModel`、`FavoriteViewModel`，向界面暴露 `LiveData` 并转发业务调用。
- **Repository 层**：`UserRepository`、`FavoriteRepository`，使用单线程 `ExecutorService` 执行数据库操作，再通过 `Handler` 将结果切回主线程。
- **数据层**：`User`、`Favorite` 实体，`UserDao`、`FavoriteDao`，以及统一维护的 `AppDatabase`（数据库名 `news_app_database`，版本 1）。

当前仅用户与收藏链路已打通；新闻相关的 Entity、DAO、Repository、ViewModel 与页面尚在规划中，新增新闻表时需要同步更新 `AppDatabase`。

## 项目目录结构

```text
NewsApp/
├── app/
│   ├── build.gradle                        # app 模块配置与依赖
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml         # 组件注册（LoginActivity 为启动页）
│       │   ├── java/com/example/newsapp/
│       │   │   ├── LoginActivity.kt
│       │   │   ├── RegisterActivity.kt
│       │   │   ├── MainActivity.kt
│       │   │   ├── FavoriteActivity.kt
│       │   │   ├── data/
│       │   │   │   ├── AppDatabase.kt
│       │   │   │   ├── dao/
│       │   │   │   │   ├── UserDao.kt
│       │   │   │   │   └── FavoriteDao.kt
│       │   │   │   ├── entity/
│       │   │   │   │   ├── User.kt
│       │   │   │   │   └── Favorite.kt
│       │   │   │   └── repository/
│       │   │   │       ├── UserRepository.kt
│       │   │   │       └── FavoriteRepository.kt
│       │   │   └── viewmodel/
│       │   │       ├── UserViewModel.kt
│       │   │       └── FavoriteViewModel.kt
│       │   └── res/
│       │       ├── layout/                 # activity_login / register / main / favorite
│       │       ├── values/                 # 颜色、字符串、主题
│       │       ├── values-night/           # 深色主题
│       │       ├── drawable/               # 图标等资源
│       │       ├── mipmap-*/               # 应用图标
│       │       └── xml/                    # 备份与数据提取规则
│       ├── test/                           # 本地单元测试（当前为模板）
│       └── androidTest/                    # 仪器测试（当前为模板）
├── gradle/
│   ├── libs.versions.toml                  # 依赖版本目录
│   └── wrapper/                            # Gradle Wrapper
├── build.gradle                            # 根构建脚本
├── settings.gradle                         # 工程与仓库配置
├── gradle.properties                       # Gradle 属性
├── gradlew / gradlew.bat                   # Gradle 启动脚本
└── .gitignore
```

以上为当前仓库的主要文件；Kotlin 源文件仍位于现有的 `app/src/main/java` 目录下，迁移没有调整源代码目录结构。当前 A 模块业务代码及默认测试均为 Kotlin；`News` 相关的实体、DAO、Repository、ViewModel 及新闻页面尚未提交。

## 团队分工

以下为初步分工，具体实现以实际代码和双方确认的接口约定为准。

### A 同学：用户与收藏模块

- 数据层：`User`、`Favorite` 的 Entity 与 DAO。
- 数据访问：`UserRepository`、`FavoriteRepository`。
- 状态管理：`UserViewModel`、`FavoriteViewModel`。
- 功能实现：登录与注册功能；收藏列表、收藏展示及取消收藏。
- 工程维护：`AppDatabase` 统一维护，`AndroidManifest.xml`、Gradle 等公共配置协调。
- 协作管理：GitHub 仓库管理及分支整合。

### B 同学：新闻业务模块

- 数据层：`News` 的 Entity 与 DAO，`NewsRepository`。
- 状态管理：`NewsViewModel`。
- 页面实现：新闻列表页面、新闻详情页面、个人中心页面。
- 功能实现：新闻搜索与分类筛选、收藏按钮页面交互、本地新闻 CRUD。
- 质量保障：新闻模块相关测试。

## 项目运行说明

### 环境要求

- Android Studio：需支持 Android Gradle Plugin 9.3.0。
- JDK：工程通过 `gradle-daemon-jvm.properties` 指定 Gradle 工具链 25，建议直接使用 Android Studio 自带的 JDK 25；AGP 9.3.0 的最低要求为 JDK 17。
- Android SDK Platform 37（对应 `compileSdk 37`）。
- 模拟器或真机：Android 7.0（API 24）及以上。

### 运行步骤

1. 克隆仓库：

   ```bash
   git clone https://github.com/duolaimi-eiei/NewsApp.git
   ```

2. 使用 Android Studio 打开项目根目录，等待 Gradle 同步完成。
   - `local.properties` 不纳入版本控制，由 Android Studio 根据本机 SDK 路径生成，或自行配置 `sdk.dir`。
3. 连接模拟器或真机，选择 `app` 运行配置并启动应用。
4. 应用启动后进入登录页：可先前往注册页创建本地账号，登录后进入主页，并可点击按钮进入「我的收藏」页。

### 命令行构建

```bash
# macOS / Linux
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

首次构建需联网下载依赖（Google Maven、Maven Central）。应用数据保存在本机 Room 数据库中，无需额外配置服务端。

## 开发进度

| 模块 | 内容 | 当前状态 |
| --- | --- | --- |
| 项目基础 | Gradle 工程、`AndroidManifest.xml`、基础资源 | ✅ 已完成 |
| Kotlin 迁移 | A 模块业务代码与默认测试由 Java 迁移为 Kotlin，Room 切换为 KSP | ✅ 已完成 |
| 数据库 | Room `AppDatabase`（当前包含 `users`、`favorites` 表） | ✅ 已完成 |
| 用户模块 | `User` Entity / DAO、`UserRepository`、`UserViewModel` | ✅ 已完成 |
| 用户模块 | 注册、登录页面 | ✅ 已实现基础流程 |
| 收藏模块 | `Favorite` Entity / DAO、`FavoriteRepository`、`FavoriteViewModel` | ✅ 已完成 |
| 收藏模块 | 我的收藏列表 | 🚧 已实现按用户查询收藏数据，列表 Adapter 与界面展示待完善 |
| 收藏模块 | 收藏 / 取消收藏 | 🚧 数据层切换逻辑已实现，待接入新闻详情页 |
| 主页 | 登录后的入口页面 | 🚧 当前为占位页面，仅提供进入「我的收藏」的入口 |
| 新闻模块 | `News` 数据层、新闻列表、新闻详情 | 📋 计划中，仓库尚未包含 |
| 新闻模块 | 新闻搜索、新闻分类筛选 | 📋 计划中 |
| 新闻模块 | 本地新闻 CRUD | 📋 计划中 |
| 个人中心 | 个人中心页面 | 📋 计划中 |
| 测试 | 单元测试与界面测试 | 🚧 当前仅有工程默认模板测试（已迁移为 Kotlin） |

## 后续开发计划

1. **完善收藏模块**：为收藏列表接入 Adapter 完成列表展示，补充取消收藏的界面交互。
2. **实现新闻业务**：新增 `News` 的 Entity、DAO、Repository、ViewModel，完成新闻列表、详情、搜索与分类筛选页面。
3. **实现本地 CRUD**：支持在应用内新增、修改、删除和查询本地新闻数据。
4. **实现个人中心**：完成个人中心页面及其入口。
5. **联调与测试**：统一新闻与收藏模块的接口约定，补充单元测试和界面测试，完成整体验收。
6. **持续改进**：评估密码加密存储等安全性改进，并根据课程要求完善文档。

## 待确认事项

- 新闻模块的数据字段、主键类型，以及 `News` 与收藏模块的关联方式尚未在仓库中体现，需双方确认后再统一接口。
- 新闻列表与详情页的页面结构、收藏按钮的状态回显方式尚未确定。
- 登录用户信息在页面间的共享方式（当前使用 `UserViewModel`）需结合后续页面结构进一步确认。
- 个人中心包含的具体功能项、最终应用名称与界面风格待定。
- 是否需要接入网络新闻源；当前实现方向为本地新闻数据。
