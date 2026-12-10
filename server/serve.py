#!/usr/bin/env python3
"""VPlayer 在线片源服务器（零依赖，支持 HTTP Range）。

用法:
    python serve.py [端口]        # 默认 8000

目录约定:
    server/videos/   放视频文件（.mp4/.mkv/.webm/...）
    server/covers/   放同名封面（如 a.mp4 -> a.jpg），可选

接口:
    GET /api/videos        返回视频列表 JSON（url/cover 按请求 Host 拼接）
    GET /videos/<file>     视频文件（支持 Range，ExoPlayer 需要）
    GET /covers/<file>     封面图片
"""
import json
import mimetypes
import os
import re
import sys
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import quote, unquote, urlparse

ROOT = os.path.dirname(os.path.abspath(__file__))
VIDEO_DIR = os.path.join(ROOT, "videos")
COVER_DIR = os.path.join(ROOT, "covers")
VIDEO_EXTS = {".mp4", ".mkv", ".webm", ".mov", ".avi", ".flv", ".ts", ".m4v"}
COVER_EXTS = {".jpg", ".jpeg", ".png", ".webp"}


def list_videos(host, port):
    items = []
    if not os.path.isdir(VIDEO_DIR):
        return items
    for name in sorted(os.listdir(VIDEO_DIR)):
        ext = os.path.splitext(name)[1].lower()
        if ext not in VIDEO_EXTS:
            continue
        stem = os.path.splitext(name)[0]
        cover = None
        for ce in COVER_EXTS:
            if os.path.isfile(os.path.join(COVER_DIR, stem + ce)):
                cover = "http://%s:%d/covers/%s" % (host, port, quote(stem + ce))
                break
        items.append({
            "id": stem,
            "title": stem,
            "url": "http://%s:%d/videos/%s" % (host, port, quote(name)),
            "cover": cover,
            "durationMs": None,
            "sizeBytes": os.path.getsize(os.path.join(VIDEO_DIR, name)),
        })
    return items


class Handler(BaseHTTPRequestHandler):
    server_version = "VPlayerServer/1.0"

    def log_message(self, fmt, *args):
        sys.stderr.write("%s - %s\n" % (self.address_string(), fmt % args))

    def _send(self, code, body=b"", ctype="text/plain; charset=utf-8", extra=None):
        self.send_response(code)
        self.send_header("Content-Type", ctype)
        self.send_header("Content-Length", str(len(body)))
        if extra:
            for k, v in extra.items():
                self.send_header(k, v)
        self.end_headers()
        if body:
            self.wfile.write(body)

    def _resolve(self, sub):
        path = os.path.normpath(os.path.join(ROOT, sub))
        if not path.startswith(ROOT):
            return None
        return path

    def do_HEAD(self):
        self._serve(head=True)

    def do_GET(self):
        self._serve(head=False)

    def _serve(self, head):
        parts = [unquote(p) for p in urlparse(self.path).path.split("/") if p]

        if parts == ["api", "videos"]:
            host = self.headers.get("Host", "127.0.0.1:8000")
            hostname = host.split(":")[0]
            try:
                port = int(host.split(":")[1]) if ":" in host else 8000
            except ValueError:
                port = 8000
            data = json.dumps(
                list_videos(hostname, port), ensure_ascii=False,
            ).encode("utf-8")
            self._send(200, data, "application/json; charset=utf-8")
            return

        if len(parts) == 2 and parts[0] in ("videos", "covers"):
            fpath = self._resolve(os.path.join(parts[0], parts[1]))
            if not fpath or not os.path.isfile(fpath):
                self._send(404, b"not found")
                return
            self._send_file(fpath, head)
            return

        self._send(404, b"not found")

    def _send_file(self, fpath, head):
        size = os.path.getsize(fpath)
        ctype = mimetypes.guess_type(fpath)[0] or "application/octet-stream"
        rng = self.headers.get("Range")
        m = re.match(r"bytes=(\d*)-(\d*)", rng) if rng else None

        if m and (m.group(1) or m.group(2)):
            start = int(m.group(1)) if m.group(1) else 0
            end = int(m.group(2)) if m.group(2) else size - 1
            end = min(end, size - 1)
            if start > end or start >= size:
                self._send(416, b"", ctype, {"Content-Range": "bytes */%d" % size})
                return
            length = end - start + 1
            self.send_response(206)
            self.send_header("Content-Type", ctype)
            self.send_header("Content-Range", "bytes %d-%d/%d" % (start, end, size))
            self.send_header("Accept-Ranges", "bytes")
            self.send_header("Content-Length", str(length))
            self.end_headers()
            if not head:
                with open(fpath, "rb") as f:
                    f.seek(start)
                    self.wfile.write(f.read(length))
            return

        self.send_response(200)
        self.send_header("Content-Type", ctype)
        self.send_header("Accept-Ranges", "bytes")
        self.send_header("Content-Length", str(size))
        self.end_headers()
        if not head:
            with open(fpath, "rb") as f:
                while True:
                    chunk = f.read(64 * 1024)
                    if not chunk:
                        break
                    self.wfile.write(chunk)


def main():
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 8000
    server = ThreadingHTTPServer(("0.0.0.0", port), Handler)
    print("VPlayer server on http://0.0.0.0:%d  (videos: %s)" % (port, VIDEO_DIR))
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass


if __name__ == "__main__":
    main()