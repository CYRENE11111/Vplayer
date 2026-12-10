package com.team.vplayer.data.util

import java.io.File

/** 路径工具。**成员 B 拥有**。 */
object FilePathUtil {

    fun folderName(path: String): String = File(path).parentFile?.name.orEmpty()

    fun parentPath(path: String): String = path.substringBeforeLast('/', "")

    fun baseName(path: String): String = File(path).nameWithoutExtension

    fun extension(path: String): String = path.substringAfterLast('.', "").lowercase()
}