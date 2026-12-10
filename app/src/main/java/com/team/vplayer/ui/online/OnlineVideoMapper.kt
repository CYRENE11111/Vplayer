package com.team.vplayer.ui.online

import com.team.vplayer.common.network.OnlineVideoDto
import com.team.vplayer.data.model.Video

/** 在线视频：内部模型 + 服务器返回的封面 URL。**成员 A 拥有**（联网功能）。 */
data class OnlineVideo(val video: Video, val cover: String?)

/** DTO → [Video]。**成员 A 拥有**（联网功能）。 */
object OnlineVideoMapper {

    fun map(dto: OnlineVideoDto): OnlineVideo = OnlineVideo(
        video = Video(
            id = -(dto.url.hashCode().toLong()),
            path = dto.url,
            title = dto.title,
            durationMs = dto.durationMs ?: 0L,
            sizeBytes = dto.sizeBytes ?: 0L,
            width = 0,
            height = 0,
            folderName = "在线",
            addedAt = 0L,
        ),
        cover = dto.cover,
    )
}