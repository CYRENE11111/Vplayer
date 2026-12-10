package com.team.vplayer.player.core

import androidx.media3.common.PlaybackException

/** 把播放错误码转成中文提示。**成员 C 拥有**。 */
object PlayerErrorMapper {

    fun message(error: PlaybackException): String = when (error.errorCode) {
        PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> "文件不存在或已被移动"
        PlaybackException.ERROR_CODE_IO_NO_PERMISSION -> "没有读取该文件的权限"
        PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED -> "不支持的视频格式"
        PlaybackException.ERROR_CODE_DECODER_INIT_FAILED -> "解码器初始化失败"
        else -> error.message ?: "播放出错"
    }
}