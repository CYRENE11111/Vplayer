package com.team.vplayer.player.subtitle

import android.content.Context
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import java.io.File

/**
 * 字幕管理。**成员 C 拥有**。
 * 扫描与视频同名的字幕文件（srt / ass / ssa / vtt）。
 */
class SubtitleManager(private val context: Context) {

    fun subtitlesFor(videoPath: String): List<MediaItem.SubtitleConfiguration> {
        val base = videoPath.substringBeforeLast('.', "")
        if (base.isEmpty()) return emptyList()
        return listOf("srt", "ass", "ssa", "vtt").mapNotNull { ext ->
            val file = File("$base.$ext")
            if (file.exists()) buildSubtitle(file) else null
        }
    }

    private fun buildSubtitle(file: File): MediaItem.SubtitleConfiguration? {
        val mime = when (file.extension.lowercase()) {
            "srt" -> "application/x-subrip"
            "vtt" -> "text/vtt"
            "ass", "ssa" -> "application/x-ssa"
            else -> return null
        }
        return MediaItem.SubtitleConfiguration.Builder(Uri.fromFile(file))
            .setMimeType(mime)
            .setLanguage("zh")
            .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
            .build()
    }
}