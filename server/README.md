# VPlayer 在线片源服务器

零依赖 Python 3 脚本，给 App 的「在线」页提供视频列表和视频流。

## 运行

```bash
cd server
python serve.py          # 默认端口 8000
python serve.py 9000     # 指定端口
```

看到 `VPlayer server on http://0.0.0.0:8000` 即启动成功。`Ctrl+C` 停止。

## 准备片源

- 视频：把视频文件放进 `server/videos/`（支持 `.mp4 .mkv .webm .mov .avi .flv .ts .m4v`）。
- 封面（可选）：在 `server/covers/` 放**同名**图片，例如 `a.mp4` 对应 `a.jpg`。没有封面时 App 用视频首帧/占位图。

## 演示步骤

1. 电脑和手机连**同一个热点 / WiFi**。
2. 电脑跑 `python serve.py`。
3. 查电脑局域网 IP（Windows：`ipconfig` 看无线局域网适配器 IPv4；Mac：`ifconfig`）。
4. App → 设置 → 在线服务器地址 → 填 `http://<电脑IP>:8000`。
5. 首页切到「在线」→ 看到列表 → 点视频观看。
6. 返回历史，点刚看过的在线视频，验证可重播。

## 接口

| 路径 | 说明 |
|---|---|
| `GET /api/videos` | 视频列表 JSON（`url`/`cover` 按请求 Host 自动拼接，换 IP/端口不用改） |
| `GET /videos/<file>` | 视频文件，支持 HTTP `Range`（ExoPlayer 拖动必需），支持 `HEAD` |
| `GET /covers/<file>` | 封面图片 |

## 验证（可选）

```bash
curl -s http://127.0.0.1:8000/api/videos
curl -s -o /dev/null -D - -H "Range: bytes=0-99" http://127.0.0.1:8000/videos/<文件名>
```

第二条应返回 `206` 且带 `Content-Range: bytes 0-99/<总大小>`。