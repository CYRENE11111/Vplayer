package com.team.vplayer.player.core

import android.net.Uri
import androidx.media3.common.MediaItem
import com.team.vplayer.data.model.Video
import java.io.File

/** 把 [Video] 转成 ExoPlayer 的 [MediaItem]。**成员 C 拥有**。 */
object MediaItemFactory {

    fun build(video: Video, subtitles: List<MediaItem.SubtitleConfiguration>): MediaItem {
        val uri = if (video.path.startsWith("http")) Uri.parse(video.path)
                  else Uri.fromFile(File(video.path))
        val builder = MediaItem.Builder().setUri(uri)
        if (subtitles.isNotEmpty()) builder.setSubtitleConfigurations(subtitles)
        return builder.build()
    }
}