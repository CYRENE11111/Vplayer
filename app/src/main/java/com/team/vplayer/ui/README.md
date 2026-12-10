# 界面模块（ui）· 成员 A

## 职责
- 首页视频列表、播放页、播放列表、历史/收藏、设置、画中画/悬浮/小组件界面
- 底部导航与页面跳转、主题与夜间模式
- 共享文件：`res/values`、`res/layout`、`res/drawable`、`AndroidManifest.xml`、`build.gradle*`

## 关键类
| 类 | 说明 |
|---|---|
| `ui/MainActivity` | 主界面，底部导航（首页/历史/设置） |
| `ui/home/HomeFragment` + `HomeViewModel` + `VideoAdapter` | 首页视频列表 |
| `ui/player/PlayerActivity` | 播放页 |
| `ui/player/GestureController` | 手势（亮度/音量/快进） |
| `ui/player/PlayerMenuPopup` | 倍速/定时/重复菜单 |
| `ui/playlist/PlayListFragment` + `QueueAdapter` | 播放列表 |
| `ui/history/HistoryFragment` + `HistoryViewModel` + `HistoryAdapter` | 历史/收藏 |
| `ui/settings/SettingsFragment` | 设置 |
| `ui/widget/RecentPlayWidget` | 桌面小组件 |
| `common/ServiceLocator` / `FormatUtils` / `ImageLoaderFactory` | 公共工具 |

## 用法
- 取数据：`ServiceLocator.repository`（成员 B 提供）
- 取播放器：`ServiceLocator.playback`（成员 C 的 `PlayerManager`）
- 播放页 `onDestroy` 只解绑（`playerView.player = null`），**不调 `release`**

## 工作记录
> 每次工作结束追加一条，随代码一起提交（老师要看的 README）。

### 第 1 次
- 做了什么：
- 改了哪些文件：
- 遇到的问题：
- 下次从哪继续：
- 提交：

### 联网功能（在线片源）
- 做了什么：
  - 首页新增「本地 / 在线」切换；在线模式从自建局域网服务器拉视频列表，用 ExoPlayer 播放 HTTP 流。
  - 在线视频支持历史 / 收藏 / 续播（负数 id，按 id 符号解析）。
  - 设置页可配置服务器地址。
  - 附带零依赖 Python 服务器 `server/serve.py`（支持 HTTP Range，ExoPlayer 拖动必需）。
- 改了哪些文件：
  - 新增 `common/network/{ServerUrlStore,ServerConfig,NetworkModule,OnlineVideoDto,OnlineVideoApi}.kt`
  - 新增 `ui/online/{OnlineVideoMapper,OnlineRepository}.kt`
  - 新增 `server/{serve.py,README.md}`
  - 修改 `ui/home/{HomeViewModel,HomeFragment,VideoAdapter}.kt`、`ui/settings/SettingsFragment.kt`、`ui/player/PlayerActivity.kt`、`ui/history/{HistoryAdapter,HistoryViewModel}.kt`
  - 修改 `res/layout/{fragment_home,fragment_settings}.xml`、`res/values/ui_strings.xml`
  - 修改 `AndroidManifest.xml`（INTERNET + 明文流量）、`app/build.gradle.kts`、`gradle/libs.versions.toml`
  - 新增单测 3 个：`ServerConfigTest` / `OnlineVideoMapperTest` / `OnlineRepositoryTest`
- 遇到的问题：`Video` 无 `cover` 字段（`data/**` 是 B 的只读区），改用 `OnlineRepository` 内存表按 id 存封面；服务器必须支持 Range，否则 ExoPlayer 无法拖动。
- 下次从哪继续：等 C 合并 `MediaItemFactory` 网络 URL 支持后做真机联调（C 的第 11 次脚本已备好）。
- 提交：`feat/a-ui`（由第 11 次脚本统一写入提交）