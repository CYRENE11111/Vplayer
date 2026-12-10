package com.team.vplayer.data.util

/** 视频文件判断。**成员 B 拥有**。 */
object VideoUtils {

    private val EXTENSIONS = setOf(
        "mp4", "mkv", "avi", "mov", "webm", "3gp", "flv", "ts", "m4v", "wmv", "mpg", "mpeg",
    )

    fun isVideoFile(path: String): Boolean =
        FilePathUtil.extension(path) in EXTENSIONS
}