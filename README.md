# VPlayer · 本地 + 在线视频播放器（三人课程项目）

> 本文档是项目总纲：技术选型、目录归属、共享规则、接口契约、Git 规范、模块 README 与工作记录。

---

## 1. 项目简介

模仿 MX Player / VLC / nPlayer 的**视频播放器**，本地、在线两类片源一体：

- **本地片源**：MediaStore 扫描、按文件夹分组、搜索/排序、播放进度、历史/收藏、播放队列。
- **在线片源（联网功能）**：首页切换「在线」，从自建局域网 HTTP 服务器拉取视频列表，用 ExoPlayer 播放 HTTP(S) 流（支持 Range 拖动）。

**应用名**：VPlayer
**包名**：`com.team.vplayer`
**仓库**：https://github.com/CYRENE11111/Vplayer.git

---

## 2. 技术栈

| 用途 | 选择 |
|---|---|
| 语言 | Kotlin |
| 最低版本 | minSdk 24（Android 7.0），targetSdk 36 |
| 播放内核 | AndroidX Media3 ExoPlayer |
| 数据持久化 | Room + Kotlin Coroutines / Flow |
| 图片加载 | Coil（本地缩略图 / 在线封面） |
| 网络层 | Retrofit + OkHttp（在线片源） |
| UI | ViewBinding + Material Components + RecyclerView |
| 架构 | MVVM（每模块一个 Repository + ViewModel） |
| 依赖注入 | 手写 `ServiceLocator`（不引入 Hilt/Koin） |

---

## 3. 功能清单（完整版）

**核心（本地）**
- 本地视频扫描（MediaStore）、按文件夹分组
- 视频列表（网格/列表两种视图）、搜索、排序（名称/时长/大小/时间）
- 播放页：播放/暂停、进度拖动、上/下一首、全屏
- 历史记录（续播）、收藏
- 播放队列与自动连播

**在线片源（联网功能）**
- 首页「本地 / 在线」切换；在线列表从局域网服务器拉取（Retrofit + OkHttp）
- HTTP(S) 流播放，支持 Range 拖动（服务器 `server/serve.py` 支持 Range）
- 在线视频同样支持历史 / 收藏 / 续播（负数 id，按 id 符号解析）
- 设置页配置「在线服务器地址」
- 在线封面走内存表（`OnlineRepository.coverFor(id)`），未命中回退视频首帧 / 占位图
- 在线列表只存内存，不写 Room

**交互增强**
- 手势：左侧滑调亮度、右侧滑调音量、横向滑快进/快退
- 倍速（0.5–3.0）、音调
- 字幕（SRT/ASS）：选择、样式、同步
- 锁定模式（防误触）
- 后台播放（通知栏控制、音频焦点）
- 定时关闭（15/30/60 分钟、播完停止）

**高级**
- 画中画（PIP）
- 悬浮窗播放（浮窗权限）
- 桌面小组件（最近播放）
- 夜间模式

---

## 4. 目录与归属（核心规则）

每个人的**工作目录**如下。只能在标明的目录内新建、修改、删除、移动文件。

| 路径 | 负责人 | 说明 |
|---|---|---|
| `app/src/main/java/com/team/vplayer/ui/**` | **A** | 全部界面（首页/播放页/列表/历史/设置） |
| `app/src/main/java/com/team/vplayer/ui/online/**` | **A** | 在线片源（映射 / 仓库 / 状态） |
| `app/src/main/java/com/team/vplayer/ui/README.md` | **A** | 界面模块说明 + 工作记录 |
| `app/src/main/java/com/team/vplayer/data/**` | **B** | 数据层（实体/数据库/仓库/扫描/偏好） |
| `app/src/main/java/com/team/vplayer/data/README.md` | **B** | 数据模块说明 + 工作记录 |
| `app/src/main/java/com/team/vplayer/player/**` | **C** | 播放内核（ExoPlayer 封装/服务/字幕/PIP） |
| `app/src/main/java/com/team/vplayer/player/README.md` | **C** | 播放模块说明 + 工作记录 |
| `app/src/main/java/com/team/vplayer/common/**` | **A（共享）** | 公共工具、扩展函数、常量、`ServiceLocator`、**网络层** |
| `server/**` | **A** | 在线片源服务器脚本（零依赖 Python，支持 Range） |
| `app/src/main/res/values/colors.xml`、`dimens.xml`、`themes.xml`、`ui_strings.xml` | **A** | 主题、配色、度量、界面文案 |
| `app/src/main/res/values/data_strings.xml` | **B** | 数据相关文案 |
| `app/src/main/res/values/player_strings.xml` | **C** | 播放相关文案 |
| `app/src/main/res/values-night/**` | **A** | 夜间模式资源 |
| `app/src/main/res/xml/**` | **A** | 设置页 / 小组件配置等 XML |
| `app/src/main/res/layout/**` | **A** | 所有布局文件 |
| `app/src/main/res/drawable/**` | **A** | 图标、背景、形状 |
| `app/src/main/AndroidManifest.xml` | **A（共享）** | 统一注册权限/组件 |
| `app/build.gradle.kts`、`build.gradle.kts`、`settings.gradle.kts`、`gradle/libs.versions.toml` | **A（共享）** | 依赖与构建配置 |
| `docs/**`（根目录） | 各自 | 只建自己的文件；共享文档（本 README）由 A 维护 |

> 字符串按模块拆成三个文件，是为了避免三人同时改 `strings.xml` 产生冲突。
> 在线片源代码全部落在 A 的目录（`common/network/**`、`ui/online/**`、`server/**`），B/C 无需改动数据层与播放层接口。

---

## 5. 共享文件规则（避免冲突）

1. **共享文件只有负责人能改**：`common/`、共享 `res/values`、`AndroidManifest.xml`、`build.gradle*` 由 **A** 统一修改。
2. **需要改共享文件时走"需求清单"**：把要加的内容（依赖坐标、权限名、字符串 key、要注册的 Activity/Service）写进模块 README 的工作记录，并在群里提出；A 在**当次工作结束前**统一处理。
3. **允许 import，不允许改**：可以 `import` 别人目录里的接口和模型（如 `data.model.Video`），但绝不改它们的文件。
4. **第 1 次工作结束时**，A 必须把 B/C 需要的依赖和权限全部加好，否则后面会卡住。

---

## 6. 接口契约（第 1 次工作定稿，之后只改自己那份）

### 6.1 `VideoRepository`（B 拥有，A/C 调用）

```kotlin
// app/src/main/java/com/team/vplayer/data/VideoRepository.kt
interface VideoRepository {
    // 列表（Flow：Room 天然支持，A 的 ViewModel 直接收集）
    val videos: Flow<List<Video>>
    val folders: Flow<List<Folder>>
    suspend fun search(query: String): List<Video>
    suspend fun refresh()                       // 触发一次重新扫描
    // 历史 / 收藏
    val history: Flow<List<HistoryItem>>
    suspend fun clearHistory()
    suspend fun removeHistory(id: Long)
    suspend fun isFavorite(id: Long): Boolean
    suspend fun toggleFavorite(id: Long)
    // 进度
    suspend fun saveProgress(id: Long, positionMs: Long, durationMs: Long)
    suspend fun getProgress(id: Long): Progress?
    // 偏好（倍速/字幕/解码/主题等，读写 SharedPreferences）
    var playbackSpeed: Float
    var autoPlayNext: Boolean
    var subtitleEnabled: Boolean
    var hardwareDecode: Boolean
}
```

### 6.2 `PlaybackController`（C 拥有，A 调用）

```kotlin
// app/src/main/java/com/team/vplayer/player/PlaybackController.kt
interface PlaybackController {
    val state: StateFlow<PlaybackState>   // 播放/暂停/缓冲/结束 + 当前位置
    fun setItems(videos: List<Video>, startIndex: Int)
    fun play()
    fun pause()
    fun playPause()
    fun seekTo(positionMs: Long)
    fun seekBy(deltaMs: Long)             // 手势快进/快退
    fun next()
    fun previous()
    fun setSpeed(speed: Float)
    fun setRepeatMode(mode: RepeatMode)
    fun selectSubtitleTrack(index: Int)
    fun release()
    // PIP / 悬浮
    fun enterPip(activity: Activity)
    fun showFloatingWindow(activity: Activity)
}
```

> **`release()` 的约定**：A 的播放页 `onDestroy` **只解绑**（`playerView.player = null`），**不调 `release`**；
> 播放器由 C 的 `PlaybackService` 持有，退出页面后后台继续播；`release` 由 Service 销毁时调用。

### 6.3 依赖注入（手写 ServiceLocator）

不引入 Hilt/Koin，避免课程项目被构建配置卡住。

```kotlin
// app/src/main/java/com/team/vplayer/common/ServiceLocator.kt（A 拥有）
object ServiceLocator {
    @Volatile var videoRepository: VideoRepository? = null
    val playback: PlaybackController get() = PlayerManager  // C 的单例
    val online: OnlineRepository get() = ...               // A 的在线片源仓库
}
```

- C 的 `PlayerManager` 是单例，A 直接 `import` 使用。
- B 提供 `VideoRepository` 实现，并在 `App.onCreate`（A 写）里完成注册；或 B 提供 `DataManager.init(context)` 由 A 调用。
- 在线片源由 A 的 `OnlineRepository` 提供，同样在 `ServiceLocator` 注册。
- 三人只依赖接口，不互相 new 实现类。

### 6.4 共享模型（B 拥有，A/C 可读）

```kotlin
// app/src/main/java/com/team/vplayer/data/model/Video.kt
data class Video(
    val id: Long,
    val path: String,
    val title: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val folderName: String,
    val addedAt: Long,
)
```

### 6.5 在线片源约定（A 拥有）

- 在线视频 `id` 一律**负数**（`-(url.hashCode())`），本地 id 为正；入口按 **id 符号**判断在线。
- 在线 `path` = http(s) URL，`folderName = "在线"`，**不写 Room**（只存 `OnlineRepository` 内存）。
- `Video` 模型无 `cover` 字段 → 封面用 `OnlineRepository.coverFor(id)` 内存表。
- 服务器地址存 A 自己的 SharedPreferences（`OnlinePrefs`，文件名 `vplayer_online`）。
- 在线视频在历史 / 收藏 / 小组件等入口自动可用（按 id 符号解析，调用方无需传 source）。

```kotlin
// common/network/ServerUrlStore.kt
interface ServerUrlStore {
    fun get(): String
    fun set(url: String)
}

// common/network/OnlineVideoApi.kt
interface OnlineVideoApi {
    @GET("api/videos")
    suspend fun listVideos(): List<OnlineVideoDto>
}

// ui/online/OnlineRepository.kt
class OnlineRepository {
    val videos: StateFlow<List<Video>>       // 内存缓存，不进 Room
    val covers: StateFlow<Map<Long, String>> // id → 封面 URL
    val status: StateFlow<OnlineStatus>      // Idle / Loading / Success / Error / Empty
    suspend fun refresh()
    fun cachedById(id: Long): Video?
    fun coverFor(id: Long): String?
}
```

---

## 7. 在线片源（联网功能）

设计要点（定稿）：

- **网络层**：Retrofit + OkHttp（`HttpLoggingInterceptor` BASIC 日志 + connect 5s / read 15s 超时 + Gson 转换）；服务器地址可变，每次 `refresh()` 按当前地址构建。
- **服务器** `server/serve.py`：零依赖 Python 3，基于标准库 `http.server`。
  - `GET /api/videos`：视频列表 JSON（`url` / `cover` 按请求 `Host` 自动拼接，换 IP/端口不用改）。
  - `GET /videos/<file>`：视频文件，**支持 HTTP Range**（ExoPlayer 拖动必需），支持 `HEAD`。
  - `GET /covers/<file>`：封面图片。
  - 默认监听 `0.0.0.0:8000`，可命令行改端口；支持中文 / 空格文件名。
- **Manifest**：`INTERNET` 权限 + `usesCleartextTraffic="true"`（targetSdk 36 默认禁明文 HTTP）。
- **依赖**：`retrofit 2.11.0`、`converter-gson`、`okhttp 4.12.0`、`logging-interceptor`。

演示步骤：

1. 视频放入 `server/videos/`（封面可选：`server/covers/` 放同名图片，如 `a.mp4` → `a.jpg`）。
2. 服务器 `cd server && python serve.py`。
3. 手机与服务器连**同一局域网**，查服务器局域网 IPv4（Windows：`ipconfig`）。
4. App → 设置 → 在线服务器地址 → 填 `http://<服务器IP>:8000`。
5. 首页切「在线」→ 点视频播放 → 返回历史可重播。

> 服务器日志出现 `ConnectionResetError [WinError 10054]` 是播放器主动断开连接，**不影响播放**。

---

## 8. Git 与提交规范（对应"每人 10 天 10 次提交"）

- 仓库分支：`main`（整合）+ `feat/a` / `feat/b` / `feat/c`（各自开发）。
- **每人 10 次工作 = 10 次提交，分 10 天完成**（大约每天 1 次）。
- **每次提交 = 本次的功能代码 + 对应模块 README 的更新**（在 README 的"工作记录"章节追加一条）。
- commit message 用约定式前缀，例如：
  - `feat(列表): 完成首页网格与排序`
  - `fix(播放): 修复拖动进度条跳帧`
  - `docs(界面): 追加第 3 次工作记录`
- 最终 `main` 上应能看到三人各约 10 次、共约 30 次提交。

---

## 9. 模块 README 与工作记录

每人维护**自己模块的 README**（也就是提交时要交的那份）：

| 文件 | 负责人 |
|---|---|
| `app/src/main/java/com/team/vplayer/ui/README.md` | A |
| `app/src/main/java/com/team/vplayer/data/README.md` | B |
| `app/src/main/java/com/team/vplayer/player/README.md` | C |

内容：模块职责、关键类、用法说明，最后留一个 **工作记录** 章节。每次工作结束追加一条：

```markdown
### 第 NN 次（日期）
- 做了什么：
- 改了哪些文件：
- 遇到的问题：
- 下次从哪继续：
- 提交：分支 / commit 短哈希 / 说明
```

---

## 10. 里程碑（与三人计划对齐）

| 时点 | 目标 |
|---|---|
| 第 1 次后 | 契约、目录规范、依赖与权限到位，App 能编译 |
| 第 3 次后 | 首页列表 + 播放页骨架（先接假数据） |
| 第 5 次后 | 真数据列表 + 基础播放控制 + 手势 |
| 第 7 次后 | 历史/收藏 + 队列连播闭环 |
| 第 8 次后 | 设置 + 高级功能（PIP/悬浮/小组件/定时）完成 |
| 第 9–10 次 | 联网功能：在线片源 + 服务器 |

---

## 11. 常见问题

- **在线列表拉不到**：先确认 `server/serve.py` 在跑、手机与服务器同网段、地址填的是服务器局域网 IP。
- **播放黑屏 / 无封面**：在线封面走内存表，未命中时回退视频首帧或占位图。
- **历史里在线条目点击没反应**：确认 `MediaItemFactory` 支持 http(s)（C 的播放内核）。
- **服务器日志报 `ConnectionResetError [WinError 10054]`**：播放器主动断开连接，属正常现象，不影响播放。

---

## 12. 风险与注意事项

- **共享文件冲突**：`AndroidManifest.xml`、`build.gradle`、共享 `res/values` 是冲突高发区，一律走"需求清单"。
- **进度不一致**：每 2–3 次工作开一次 10 分钟同步会，对齐接口。
- **模拟器解码差**：务必用真机测试播放效果，尤其是字幕和倍速。
- **ExoPlayer/Media3 版本**：三人统一用一个版本，由 A 写在 `libs.versions.toml`。
- **权限适配**：Android 13+ 用 `READ_MEDIA_VIDEO`，低版本用 `READ_EXTERNAL_STORAGE`；悬浮窗和 PIP 需要额外权限。
- **在线片源**：服务器必须支持 HTTP Range，否则 ExoPlayer 无法拖动；明文 HTTP 需显式开启 `usesCleartextTraffic`；演示依赖手机与服务器同网段。

---

## 13. 当前状态

- `Vplayer`：完整功能，真机验证通过（含在线播放）。
- 收藏列表 UI 尚未实现（数据层 `favorites` 已含在线条目，界面待补）。
